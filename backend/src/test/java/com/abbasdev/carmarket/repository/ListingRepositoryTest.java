package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class ListingRepositoryTest {

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByStatusReturnsOnlyRequestedStatus() {
        User user = persistUser("user-a", "user-a@example.com");
        persistListing(user, "Toyota", FuelType.HYBRID, 2020, 200000, Status.ACTIVE);
        persistListing(user, "Volvo", FuelType.DIESEL, 2018, 170000, Status.SOLD);
        persistListing(user, "Saab", FuelType.BENSIN, 2015, 90000, Status.ACTIVE);

        List<Listing> activeListings = listingRepository.findByStatus(Status.ACTIVE);

        assertEquals(2, activeListings.size());
        assertEquals(Status.ACTIVE, activeListings.get(0).getStatus());
        assertEquals(Status.ACTIVE, activeListings.get(1).getStatus());
    }

    @Test
    void findByUserIdReturnsOnlyUsersListings() {
        User owner = persistUser("owner", "owner@example.com");
        User other = persistUser("other", "other@example.com");
        persistListing(owner, "Toyota", FuelType.HYBRID, 2021, 190000, Status.ACTIVE);
        persistListing(owner, "Volvo", FuelType.DIESEL, 2019, 180000, Status.ACTIVE);
        persistListing(other, "BMW", FuelType.BENSIN, 2017, 120000, Status.ACTIVE);

        List<Listing> ownersListings = listingRepository.findByUserId(owner.getId());

        assertEquals(2, ownersListings.size());
        assertEquals(owner.getId(), ownersListings.get(0).getUser().getId());
        assertEquals(owner.getId(), ownersListings.get(1).getUser().getId());
    }

    @Test
    void specificationFiltersBySingleCriterionBrand() {
        User user = persistUser("single-filter", "single-filter@example.com");
        persistListing(user, "Toyota", FuelType.HYBRID, 2020, 210000, Status.ACTIVE);
        persistListing(user, "Volvo", FuelType.DIESEL, 2020, 210000, Status.ACTIVE);

        Specification<Listing> byBrand = (root, query, cb) ->
                cb.equal(cb.lower(root.get("car").get("brand")), "toyota");

        List<Listing> result = listingRepository.findAll(byBrand);

        assertEquals(1, result.size());
        assertEquals("Toyota", result.get(0).getCar().getBrand());
    }

    @Test
    void specificationFiltersByCombinedCriteriaBrandFuelTypeYearAndPrice() {
        User user = persistUser("combined-filter", "combined-filter@example.com");
        persistListing(user, "Toyota", FuelType.HYBRID, 2021, 199000, Status.ACTIVE);
        persistListing(user, "Toyota", FuelType.DIESEL, 2021, 199000, Status.ACTIVE);
        persistListing(user, "Toyota", FuelType.HYBRID, 2020, 199000, Status.ACTIVE);
        persistListing(user, "Toyota", FuelType.HYBRID, 2021, 250000, Status.ACTIVE);
        persistListing(user, "Volvo", FuelType.HYBRID, 2021, 199000, Status.ACTIVE);

        Specification<Listing> combined = (root, query, cb) -> cb.and(
                cb.equal(cb.lower(root.get("car").get("brand")), "toyota"),
                cb.equal(root.get("car").get("fuelType"), FuelType.HYBRID),
                cb.equal(root.get("car").get("year"), 2021),
                cb.equal(root.get("price"), 199000)
        );

        List<Listing> result = listingRepository.findAll(combined);

        assertEquals(1, result.size());
        assertEquals("Toyota", result.get(0).getCar().getBrand());
        assertEquals(FuelType.HYBRID, result.get(0).getCar().getFuelType());
        assertEquals(2021, result.get(0).getCar().getYear());
        assertEquals(199000, result.get(0).getPrice());
    }

    private User persistUser(String username, String email) {
        User user = User.builder()
                .username(username)
                .email(email)
                .password("hashed-password")
                .role(Role.USER)
                .build();
        return entityManager.persistAndFlush(user);
    }

    private void persistListing(User user, String brand, FuelType fuelType, int year, int price, Status status) {
        String registrationNumber = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Car car = Car.builder()
                .brand(brand)
                .model("Model-" + brand)
                .year(year)
                .mileage(10000)
                .registrationNumber(registrationNumber)
                .fuelType(fuelType)
                .gearbox(Gearbox.AUTOMAT)
                .color("Blue")
                .build();

        Listing listing = Listing.builder()
                .title(brand + " listing")
                .description("description")
                .price(price)
                .status(status)
                .user(user)
                .car(car)
                .build();

        entityManager.persistAndFlush(listing);
    }
}
