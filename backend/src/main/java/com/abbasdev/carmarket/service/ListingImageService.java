package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.request.UpdateListingImagesRequest;
import com.abbasdev.carmarket.dto.response.ListingImageResponse;
import com.abbasdev.carmarket.exception.ImageStorageException;
import com.abbasdev.carmarket.exception.InvalidImageException;
import com.abbasdev.carmarket.exception.ListingImageNotFoundException;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.ListingImage;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingImageRepository;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ListingImageService {

    private static final Logger log = LoggerFactory.getLogger(ListingImageService.class);
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_IMAGES_PER_LISTING = 6;

    private final ListingRepository listingRepository;
    private final ListingImageRepository listingImageRepository;
    private final UserRepository userRepository;
    private final Path uploadDirectory;

    public ListingImageService(
            ListingRepository listingRepository,
            ListingImageRepository listingImageRepository,
            UserRepository userRepository,
            @Value("${app.upload.dir}") String uploadDirectory
    ) {
        this.listingRepository = listingRepository;
        this.listingImageRepository = listingImageRepository;
        this.userRepository = userRepository;
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
    }

    @Transactional
    public List<ListingImageResponse> addImages(Long listingId, List<MultipartFile> files, String username) {
        log.info("ListingImageService.addImages started listingId={} username={} files={}",
                listingId, username, files == null ? 0 : files.size());
        if (files == null || files.isEmpty()) {
            throw new InvalidImageException("At least one image is required");
        }

        Listing listing = getAuthorizedListing(listingId, username);
        long currentCount = listingImageRepository.countByListingId(listingId);
        if (currentCount + files.size() > MAX_IMAGES_PER_LISTING) {
            throw new InvalidImageException("A listing can have at most 6 images");
        }

        ensureUploadDirectoryExists();
        List<Path> storedPaths = new ArrayList<>();
        List<ListingImage> imagesToSave = new ArrayList<>();
        int nextSortOrder = Math.toIntExact(currentCount) + 1;

        try {
            for (MultipartFile file : files) {
                validateFile(file);

                String originalFileName = sanitizeOriginalFilename(file.getOriginalFilename());
                String storedFileName = UUID.randomUUID() + "_" + originalFileName;
                Path targetPath = uploadDirectory.resolve(storedFileName);
                file.transferTo(targetPath);
                storedPaths.add(targetPath);

                ListingImage image = ListingImage.builder()
                        .fileName(originalFileName)
                        .storedFileName(storedFileName)
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .sortOrder(nextSortOrder++)
                        .storagePath(targetPath.toString())
                        .listing(listing)
                        .build();
                listing.getImages().add(image);
                imagesToSave.add(image);
            }
        } catch (IOException ex) {
            cleanupStoredFiles(storedPaths);
            throw new ImageStorageException("Failed to store listing images", ex);
        } catch (RuntimeException ex) {
            cleanupStoredFiles(storedPaths);
            throw ex;
        }

        List<ListingImageResponse> responses = listingImageRepository.saveAll(imagesToSave).stream()
                .map(ListingImageResponse::from)
                .toList();
        log.info("ListingImageService.addImages completed listingId={} username={} saved={}",
                listingId, username, responses.size());
        return responses;
    }

    @Transactional(readOnly = true)
    public ListingImage getImage(Long listingId, Long imageId) {
        log.info("ListingImageService.getImage started listingId={} imageId={}", listingId, imageId);
        ListingImage image = listingImageRepository.findById(imageId)
                .orElseThrow(() -> new ListingImageNotFoundException("Image not found with id: " + imageId));
        if (!Objects.equals(image.getListing().getId(), listingId)) {
            throw new ListingImageNotFoundException("Image not found with id: " + imageId + " for listing: " + listingId);
        }
        log.info("ListingImageService.getImage completed listingId={} imageId={}", listingId, imageId);
        return image;
    }

    @Transactional
    public void deleteImage(Long listingId, Long imageId, String username) {
        log.info("ListingImageService.deleteImage started listingId={} imageId={} username={}", listingId, imageId, username);
        Listing listing = getAuthorizedListing(listingId, username);
        ListingImage image = listingImageRepository.findById(imageId)
                .orElseThrow(() -> new ListingImageNotFoundException("Image not found with id: " + imageId));
        if (!Objects.equals(image.getListing().getId(), listingId)) {
            throw new ListingImageNotFoundException("Image not found with id: " + imageId + " for listing: " + listingId);
        }

        deletePhysicalFile(Paths.get(image.getStoragePath()));
        listing.getImages().removeIf(existing -> Objects.equals(existing.getId(), imageId));
        listingImageRepository.delete(image);
        log.info("ListingImageService.deleteImage completed listingId={} imageId={} username={}", listingId, imageId, username);
    }

    @Transactional
    public void deleteAllImagesForListing(Long listingId) {
        log.info("ListingImageService.deleteAllImagesForListing started listingId={}", listingId);
        List<ListingImage> images = listingImageRepository.findAllByListingId(listingId);
        if (images.isEmpty()) {
            log.info("ListingImageService.deleteAllImagesForListing completed listingId={} deleted=0", listingId);
            return;
        }

        images.forEach(image -> deletePhysicalFile(Paths.get(image.getStoragePath())));
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));
        listing.getImages().clear();
        log.info("ListingImageService.deleteAllImagesForListing completed listingId={} deleted={}", listingId, images.size());
    }

    @Transactional
    public List<ListingImageResponse> reorderImages(Long listingId, UpdateListingImagesRequest request, String username) {
        log.info("ListingImageService.reorderImages started listingId={} username={}", listingId, username);
        if (request == null || request.imageIds() == null || request.imageIds().isEmpty()) {
            throw new InvalidImageException("Image order must contain at least one image id");
        }

        Listing listing = getAuthorizedListing(listingId, username);
        List<ListingImage> existingImages = new ArrayList<>(listingImageRepository.findByListingIdOrderBySortOrderAsc(listingId));
        if (existingImages.size() != request.imageIds().size()) {
            throw new InvalidImageException("Image order must include all listing images exactly once");
        }

        List<Long> requestedIds = request.imageIds();
        long distinctCount = requestedIds.stream().distinct().count();
        if (distinctCount != requestedIds.size()) {
            throw new InvalidImageException("Image order cannot contain duplicate image ids");
        }

        for (Long requestedId : requestedIds) {
            if (existingImages.stream().noneMatch(image -> Objects.equals(image.getId(), requestedId))) {
                throw new InvalidImageException("Image order contains image id not linked to this listing: " + requestedId);
            }
        }

        for (int index = 0; index < requestedIds.size(); index++) {
            Long imageId = requestedIds.get(index);
            ListingImage image = existingImages.stream()
                    .filter(existing -> Objects.equals(existing.getId(), imageId))
                    .findFirst()
                    .orElseThrow(() -> new InvalidImageException("Image order contains image id not linked to this listing: " + imageId));
            image.setSortOrder(index + 1);
        }

        List<ListingImageResponse> responses = listingImageRepository.saveAll(existingImages).stream()
                .sorted(Comparator.comparing(ListingImage::getSortOrder))
                .map(ListingImageResponse::from)
                .toList();
        listing.setImages(existingImages);
        log.info("ListingImageService.reorderImages completed listingId={} username={} reordered={}", listingId, username, responses.size());
        return responses;
    }

    private Listing getAuthorizedListing(Long listingId, String username) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));
        User actor = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isOwner = listing.getUser().getUsername().equals(username);
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to manage images for this listing");
        }
        return listing;
    }

    private void validateFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidImageException("Unsupported image type: " + contentType);
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new InvalidImageException("Image exceeds max size of 5MB");
        }
    }

    private void ensureUploadDirectoryExists() {
        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException ex) {
            throw new ImageStorageException("Failed to create upload directory", ex);
        }
    }

    private String sanitizeOriginalFilename(String originalFilename) {
        String fallbackName = "image";
        if (originalFilename == null || originalFilename.isBlank()) {
            return fallbackName;
        }
        String fileNameOnly = Paths.get(originalFilename).getFileName().toString();
        String sanitized = fileNameOnly.replaceAll("[^A-Za-z0-9._-]", "_");
        return sanitized.isBlank() ? fallbackName : sanitized;
    }

    private void cleanupStoredFiles(List<Path> storedPaths) {
        storedPaths.forEach(this::deletePhysicalFileQuietly);
    }

    private void deletePhysicalFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new ImageStorageException("Failed to delete image file: " + path, ex);
        }
    }

    private void deletePhysicalFileQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            log.warn("Failed to clean up image file {}", path, ex);
        }
    }
}
