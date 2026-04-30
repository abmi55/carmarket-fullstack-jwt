package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.ListingImage;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class ListingImageRepositoryTest {

    @Autowired
    private ListingImageRepository listingImageRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByListingIdOrderBySortOrderAscReturnsImagesInOrder() {
        Listing listing = persistListing("ordered-owner", "ordered-owner@example.com");
        persistImage(listing, "image-3.jpg", 3);
        persistImage(listing, "image-1.jpg", 1);
        persistImage(listing, "image-2.jpg", 2);

        List<ListingImage> images = listingImageRepository.findByListingIdOrderBySortOrderAsc(listing.getId());

        assertEquals(3, images.size());
        assertEquals(1, images.get(0).getSortOrder());
        assertEquals(2, images.get(1).getSortOrder());
        assertEquals(3, images.get(2).getSortOrder());
    }

    @Test
    void findAllByListingIdReturnsAllImagesForListing() {
        Listing listing = persistListing("all-images-owner", "all-images-owner@example.com");
        persistImage(listing, "first.jpg", 1);
        persistImage(listing, "second.jpg", 2);
        Listing otherListing = persistListing("other-owner", "other-owner@example.com");
        persistImage(otherListing, "other.jpg", 1);

        List<ListingImage> images = listingImageRepository.findAllByListingId(listing.getId());

        assertEquals(2, images.size());
        assertEquals(listing.getId(), images.get(0).getListing().getId());
        assertEquals(listing.getId(), images.get(1).getListing().getId());
    }

    @Test
    void countByListingIdReturnsCorrectNumberOfImages() {
        Listing listing = persistListing("count-owner", "count-owner@example.com");
        persistImage(listing, "first.jpg", 1);
        persistImage(listing, "second.jpg", 2);
        persistImage(listing, "third.jpg", 3);

        long count = listingImageRepository.countByListingId(listing.getId());

        assertEquals(3L, count);
    }

    @Test
    void orphanRemovalDeletesImagesWhenListingIsDeleted() {
        Listing listing = persistListing("delete-owner", "delete-owner@example.com");
        persistImage(listing, "first.jpg", 1);
        persistImage(listing, "second.jpg", 2);

        Listing managedListing = listingRepository.findById(listing.getId()).orElseThrow();
        listingRepository.delete(managedListing);
        entityManager.flush();

        long remainingImages = listingImageRepository.countByListingId(listing.getId());

        assertEquals(0L, remainingImages);
    }

    private Listing persistListing(String username, String email) {
        User user = entityManager.persistAndFlush(User.builder()
                .username(username)
                .email(email)
                .password("hashed-password")
                .role(Role.USER)
                .build());

        Car car = Car.builder()
                .brand("Volvo")
                .model("V70")
                .year(2020)
                .mileage(10000)
                .registrationNumber(uniqueRegistrationNumber())
                .fuelType(FuelType.DIESEL)
                .gearbox(Gearbox.AUTOMAT)
                .color("Black")
                .build();

        Listing listing = Listing.builder()
                .title("Listing " + username)
                .description("description")
                .price(100000)
                .status(Status.ACTIVE)
                .user(user)
                .car(car)
                .build();

        return entityManager.persistAndFlush(listing);
    }

    private ListingImage persistImage(Listing listing, String fileName, int sortOrder) {
        ListingImage image = ListingImage.builder()
                .fileName(fileName)
                .storedFileName(UUID.randomUUID() + "_" + fileName)
                .contentType("image/jpeg")
                .size(1024L)
                .sortOrder(sortOrder)
                .storagePath("uploads/" + fileName)
                .listing(listing)
                .build();
        listing.getImages().add(image);
        return entityManager.persistAndFlush(image);
    }

    private String uniqueRegistrationNumber() {
        String raw = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return raw.substring(0, 3) + " " + raw.substring(3, 6);
    }
}
