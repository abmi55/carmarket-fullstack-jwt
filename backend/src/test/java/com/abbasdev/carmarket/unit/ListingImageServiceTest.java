package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.dto.request.UpdateListingImagesRequest;
import com.abbasdev.carmarket.exception.InvalidImageException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.ListingImage;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingImageRepository;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import com.abbasdev.carmarket.service.ListingImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingImageServiceTest {

    @TempDir
    Path tempDir;

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private ListingImageRepository listingImageRepository;

    @Mock
    private UserRepository userRepository;

    private ListingImageService listingImageService;

    @BeforeEach
    void setUp() {
        listingImageService = new ListingImageService(
                listingRepository,
                listingImageRepository,
                userRepository,
                tempDir.toString()
        );
    }

    @Test
    void addImagesStoresValidImageWithNextSortOrder() {
        Listing listing = listing(1L, "owner", Role.USER);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.countByListingId(1L)).thenReturn(2L);
        when(listingImageRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        MockMultipartFile file = new MockMultipartFile("files", "folder/car photo.png", "image/png", "png".getBytes());

        var response = listingImageService.addImages(1L, List.of(file), "owner");

        assertEquals(1, response.size());
        assertEquals(3, response.get(0).sortOrder());
        assertEquals("car_photo.png", response.get(0).fileName());
        assertTrue(Files.exists(tempDir.resolve(listing.getImages().getFirst().getStoredFileName())));
    }

    @Test
    void addImagesThrowsWhenFileTypeIsInvalid() {
        Listing listing = listing(1L, "owner", Role.USER);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.countByListingId(1L)).thenReturn(0L);

        MockMultipartFile file = new MockMultipartFile("files", "car.gif", "image/gif", "gif".getBytes());

        assertThrows(InvalidImageException.class, () -> listingImageService.addImages(1L, List.of(file), "owner"));
        verify(listingImageRepository, never()).saveAll(any());
    }

    @Test
    void addImagesThrowsWhenListingAlreadyHasSixImages() {
        Listing listing = listing(1L, "owner", Role.USER);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.countByListingId(1L)).thenReturn(6L);

        MockMultipartFile file = new MockMultipartFile("files", "car.png", "image/png", "png".getBytes());

        assertThrows(InvalidImageException.class, () -> listingImageService.addImages(1L, List.of(file), "owner"));
        verify(listingImageRepository, never()).saveAll(any());
    }

    @Test
    void addImagesThrowsWhenFileExceedsFiveMegabytes() {
        Listing listing = listing(1L, "owner", Role.USER);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.countByListingId(1L)).thenReturn(0L);

        MockMultipartFile file = new MockMultipartFile("files", "car.png", "image/png", new byte[(5 * 1024 * 1024) + 1]);

        assertThrows(InvalidImageException.class, () -> listingImageService.addImages(1L, List.of(file), "owner"));
        verify(listingImageRepository, never()).saveAll(any());
    }

    @Test
    void deleteImageThrowsWhenUserIsNotAllowed() {
        Listing listing = listing(1L, "owner", Role.USER);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("other")).thenReturn(Optional.of(user("other", Role.USER)));

        assertThrows(UnauthorizedException.class, () -> listingImageService.deleteImage(1L, 10L, "other"));
    }

    @Test
    void deleteImageRemovesPhysicalFileAndDatabaseEntity() throws Exception {
        Listing listing = listing(1L, "owner", Role.USER);
        ListingImage image = listingImage(10L, listing, createStoredFile("car.png"), 1);
        listing.getImages().add(image);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.findById(10L)).thenReturn(Optional.of(image));

        listingImageService.deleteImage(1L, 10L, "owner");

        assertFalse(Files.exists(Path.of(image.getStoragePath())));
        verify(listingImageRepository).delete(image);
    }

    @Test
    void deleteAllImagesForListingRemovesPhysicalFiles() throws Exception {
        Listing listing = listing(1L, "owner", Role.USER);
        ListingImage first = listingImage(10L, listing, createStoredFile("first.png"), 1);
        ListingImage second = listingImage(11L, listing, createStoredFile("second.png"), 2);
        listing.setImages(new ArrayList<>(List.of(first, second)));
        when(listingImageRepository.findAllByListingId(1L)).thenReturn(List.of(first, second));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        listingImageService.deleteAllImagesForListing(1L);

        assertFalse(Files.exists(Path.of(first.getStoragePath())));
        assertFalse(Files.exists(Path.of(second.getStoragePath())));
        assertTrue(listing.getImages().isEmpty());
    }

    @Test
    void reorderImagesUpdatesSortOrderAccordingToRequest() {
        Listing listing = listing(1L, "owner", Role.USER);
        ListingImage first = listingImage(10L, listing, tempDir.resolve("first.png"), 1);
        ListingImage second = listingImage(11L, listing, tempDir.resolve("second.png"), 2);
        listing.setImages(new ArrayList<>(List.of(first, second)));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.findByListingIdOrderBySortOrderAsc(1L)).thenReturn(List.of(first, second));
        when(listingImageRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = listingImageService.reorderImages(1L, new UpdateListingImagesRequest(List.of(11L, 10L)), "owner");

        assertEquals(2, response.size());
        assertEquals(11L, response.get(0).id());
        assertEquals(1, response.get(0).sortOrder());
        assertEquals(10L, response.get(1).id());
        assertEquals(2, response.get(1).sortOrder());
    }

    @Test
    void reorderImagesThrowsWhenRequestDoesNotContainAllImages() {
        Listing listing = listing(1L, "owner", Role.USER);
        ListingImage first = listingImage(10L, listing, tempDir.resolve("first.png"), 1);
        ListingImage second = listingImage(11L, listing, tempDir.resolve("second.png"), 2);
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user("owner", Role.USER)));
        when(listingImageRepository.findByListingIdOrderBySortOrderAsc(anyLong())).thenReturn(List.of(first, second));

        assertThrows(
                InvalidImageException.class,
                () -> listingImageService.reorderImages(1L, new UpdateListingImagesRequest(List.of(10L)), "owner")
        );
        verify(listingImageRepository, never()).saveAll(any());
    }

    private Listing listing(Long id, String ownerUsername, Role ownerRole) {
        User owner = user(ownerUsername, ownerRole);
        Car car = Car.builder()
                .id(1L)
                .brand("Volvo")
                .model("V70")
                .year(2019)
                .mileage(10000)
                .registrationNumber("ABC 123")
                .fuelType(FuelType.DIESEL)
                .gearbox(Gearbox.AUTOMAT)
                .build();
        return Listing.builder()
                .id(id)
                .title("title")
                .description("desc")
                .price(100000)
                .status(Status.ACTIVE)
                .user(owner)
                .car(car)
                .images(new ArrayList<>())
                .build();
    }

    private User user(String username, Role role) {
        return User.builder()
                .id(1L)
                .username(username)
                .email(username + "@example.com")
                .password("pw")
                .role(role)
                .build();
    }

    private ListingImage listingImage(Long id, Listing listing, Path filePath, int sortOrder) {
        return ListingImage.builder()
                .id(id)
                .fileName(filePath.getFileName().toString())
                .storedFileName(filePath.getFileName().toString())
                .contentType("image/png")
                .size(3L)
                .sortOrder(sortOrder)
                .storagePath(filePath.toString())
                .listing(listing)
                .build();
    }

    private Path createStoredFile(String fileName) throws Exception {
        Path filePath = tempDir.resolve(fileName);
        Files.writeString(filePath, "img");
        return filePath;
    }
}
