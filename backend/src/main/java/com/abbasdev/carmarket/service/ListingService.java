package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.request.CreateListingRequest;
import com.abbasdev.carmarket.dto.request.UpdateListingRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.CarRepository;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    public ListingService(ListingRepository listingRepository, UserRepository userRepository, CarRepository carRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
    }

    public List<ListingResponse> getAllListings() {
        return listingRepository.findByStatus(Status.ACTIVE)
                .stream()
                .map(ListingResponse::from)
                .toList();
    }

    public ListingResponse getListingById(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        return ListingResponse.from(listing);
    }

    public List<ListingResponse> searchListings(
            String brand,
            String model,
            Integer minPrice,
            Integer maxPrice,
            Integer year,
            String fuelType
    ) {
        Specification<Listing> spec = Specification.where((root, query, cb) -> cb.equal(root.get("status"), Status.ACTIVE));

        if (brand != null && !brand.isBlank()) {
            String value = brand.trim().toLowerCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("car").get("brand")), "%" + value + "%"));
        }
        if (model != null && !model.isBlank()) {
            String value = model.trim().toLowerCase(Locale.ROOT);
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("car").get("model")), "%" + value + "%"));
        }
        if (minPrice != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }
        if (year != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("car").get("year"), year));
        }
        if (fuelType != null && !fuelType.isBlank()) {
            FuelType parsed = parseFuelType(fuelType);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("car").get("fuelType"), parsed));
        }

        return listingRepository.findAll(spec)
                .stream()
                .map(ListingResponse::from)
                .toList();
    }

    @Transactional
    public ListingResponse createListing(CreateListingRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Car car = Car.builder()
                .brand(request.brand())
                .model(request.model())
                .year(request.year())
                .mileage(request.mileage())
                .fuelType(parseFuelType(request.fuelType()))
                .gearbox(parseGearbox(request.gearbox()))
                .build();
        Car savedCar = carRepository.save(car);

        Listing listing = Listing.builder()
                .title(request.title())
                .description(request.description())
                .price(request.price())
                .status(Status.ACTIVE)
                .user(user)
                .car(savedCar)
                .build();

        Listing saved = listingRepository.save(listing);
        return ListingResponse.from(saved);
    }

    @Transactional
    public ListingResponse updateListing(Long id, UpdateListingRequest request, String username) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        User actor = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isOwner = listing.getUser().getUsername().equals(username);
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to update this listing");
        }

        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setPrice(request.price());
        return ListingResponse.from(listingRepository.save(listing));
    }

    @Transactional
    public void deleteListing(Long id, String username) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        User actor = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isOwner = listing.getUser().getUsername().equals(username);
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to delete this listing");
        }

        listing.setStatus(Status.REMOVED);
        listingRepository.save(listing);
    }

    public List<ListingResponse> getMyListings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return listingRepository.findByUserId(user.getId())
                .stream()
                .map(ListingResponse::from)
                .toList();
    }

    private FuelType parseFuelType(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Fuel type is required");
        }
        return FuelType.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    private Gearbox parseGearbox(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Gearbox is required");
        }
        return Gearbox.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
