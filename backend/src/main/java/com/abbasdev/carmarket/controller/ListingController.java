package com.abbasdev.carmarket.controller;

import com.abbasdev.carmarket.dto.request.UpdateListingImagesRequest;
import com.abbasdev.carmarket.dto.response.ListingImageResponse;
import com.abbasdev.carmarket.dto.request.CreateListingRequest;
import com.abbasdev.carmarket.dto.request.UpdateListingRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.exception.ImageStorageException;
import com.abbasdev.carmarket.model.ListingImage;
import com.abbasdev.carmarket.service.ListingImageService;
import com.abbasdev.carmarket.service.ListingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private static final Logger log = LoggerFactory.getLogger(ListingController.class);

    private final ListingService listingService;
    private final ListingImageService listingImageService;

    public ListingController(ListingService listingService, ListingImageService listingImageService) {
        this.listingService = listingService;
        this.listingImageService = listingImageService;
    }

    @GetMapping
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        log.info("Incoming request: method=GET endpoint=/api/listings");
        return ResponseEntity.ok(listingService.getAllListings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable Long id) {
        log.info("Incoming request: method=GET endpoint=/api/listings/{} listingId={}", id, id);
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ListingResponse>> searchListings(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String fuelType
    ) {
        log.info(
                "Incoming request: method=GET endpoint=/api/listings/search brand={} model={} minPrice={} maxPrice={} year={} fuelType={}",
                brand, model, minPrice, maxPrice, year, fuelType
        );
        return ResponseEntity.ok(listingService.searchListings(brand, model, minPrice, maxPrice, year, fuelType));
    }

    @PostMapping
    public ResponseEntity<ListingResponse> createListing(@Valid @RequestBody CreateListingRequest request) {
        String username = currentUsername();
        log.info("Incoming request: method=POST endpoint=/api/listings username={} title={} brand={} model={}", username, request.title(), request.brand(), request.model());
        return ResponseEntity.status(HttpStatus.CREATED).body(listingService.createListing(request, username));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingResponse> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingRequest request
    ) {
        String username = currentUsername();
        log.info("Incoming request: method=PUT endpoint=/api/listings/{} listingId={} username={} title={}", id, id, username, request.title());
        return ResponseEntity.ok(listingService.updateListing(id, request, username));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteListing(@PathVariable Long id) {
        String username = currentUsername();
        log.info("Incoming request: method=DELETE endpoint=/api/listings/{} listingId={} username={}", id, id, username);
        listingService.deleteListing(id, username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-listings")
    public ResponseEntity<List<ListingResponse>> getMyListings() {
        String username = currentUsername();
        log.info("Incoming request: method=GET endpoint=/api/listings/my-listings username={}", username);
        return ResponseEntity.ok(listingService.getMyListings(username));
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<List<ListingImageResponse>> addImages(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files
    ) {
        String username = currentUsername();
        log.info("Incoming request: method=POST endpoint=/api/listings/{}/images listingId={} username={} files={}",
                id, id, username, files == null ? 0 : files.size());
        return ResponseEntity.ok(listingImageService.addImages(id, files, username));
    }

    @GetMapping("/{listingId}/images/{imageId}")
    public ResponseEntity<Resource> getImage(@PathVariable Long listingId, @PathVariable Long imageId) {
        log.info("Incoming request: method=GET endpoint=/api/listings/{}/images/{} listingId={} imageId={}",
                listingId, imageId, listingId, imageId);
        ListingImage image = listingImageService.getImage(listingId, imageId);
        Path imagePath = Path.of(image.getStoragePath());
        if (!imagePath.toFile().exists()) {
            throw new ImageStorageException("Image file not found on disk: " + image.getStoredFileName(), null);
        }

        MediaType mediaType = MediaType.parseMediaType(image.getContentType());
        Resource resource = new FileSystemResource(imagePath);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(image.getSize())
                .body(resource);
    }

    @DeleteMapping("/{listingId}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long listingId, @PathVariable Long imageId) {
        String username = currentUsername();
        log.info("Incoming request: method=DELETE endpoint=/api/listings/{}/images/{} listingId={} imageId={} username={}",
                listingId, imageId, listingId, imageId, username);
        listingImageService.deleteImage(listingId, imageId, username);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{listingId}/images/order")
    public ResponseEntity<List<ListingImageResponse>> reorderImages(
            @PathVariable Long listingId,
            @Valid @RequestBody UpdateListingImagesRequest request
    ) {
        String username = currentUsername();
        log.info("Incoming request: method=PUT endpoint=/api/listings/{}/images/order listingId={} username={} imageIds={}",
                listingId, listingId, username, request.imageIds());
        return ResponseEntity.ok(listingImageService.reorderImages(listingId, request, username));
    }

    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
