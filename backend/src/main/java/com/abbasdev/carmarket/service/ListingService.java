package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.request.CreateListingRequest;
import com.abbasdev.carmarket.dto.request.UpdateListingRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.exception.DuplicateRegistrationNumberException;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ListingService {

    private static final Logger log = LoggerFactory.getLogger(ListingService.class);

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final ListingImageService listingImageService;

    public ListingService(
            ListingRepository listingRepository,
            UserRepository userRepository,
            CarRepository carRepository,
            ListingImageService listingImageService
    ) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.listingImageService = listingImageService;
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> getAllListings() {
        log.info("ListingService.getAllListings started");
        List<ListingResponse> results = listingRepository.findByStatus(Status.ACTIVE)
                .stream()
                .map(ListingResponse::from)
                .toList();
        log.info("ListingService.getAllListings completed results={}", results.size());
        return results;
    }

    @Transactional(readOnly = true)
    public ListingResponse getListingById(Long id) {
        log.info("ListingService.getListingById started listingId={}", id);
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("ListingService.getListingById listing not found listingId={}", id);
                    return new ResourceNotFoundException("Listing not found with id: " + id);
                });
        log.info("ListingService.getListingById completed listingId={}", id);
        return ListingResponse.from(listing);
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> searchListings(
            String brand,
            String model,
            Integer minPrice,
            Integer maxPrice,
            Integer year,
            String fuelType
    ) {
        log.info("ListingService.searchListings started brand={} model={} minPrice={} maxPrice={} year={} fuelType={}",
                brand, model, minPrice, maxPrice, year, fuelType);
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

        List<ListingResponse> results = listingRepository.findAll(spec)
                .stream()
                .map(ListingResponse::from)
                .toList();
        log.info("ListingService.searchListings completed results={}", results.size());
        return results;
    }

    @Transactional
    public ListingResponse createListing(CreateListingRequest request, String username) {
        log.info("ListingService.createListing started username={} title={} brand={} model={}", username, request.title(), request.brand(), request.model());
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("ListingService.createListing user not found username={}", username);
                    return new ResourceNotFoundException("User not found: " + username);
                });
        String normalizedRegistrationNumber = normalizeRegistrationNumber(request.registrationNumber());
        if (listingRepository.existsByRegistrationNumberAndListingActive(normalizedRegistrationNumber)) {
            log.warn("ListingService.createListing duplicate registration number username={} registrationNumber={}",
                    username, normalizedRegistrationNumber);
            throw new DuplicateRegistrationNumberException(duplicateRegistrationMessage(normalizedRegistrationNumber));
        }

        Car car = Car.builder()
                .brand(request.brand())
                .model(request.model())
                .year(request.year())
                .mileage(request.mileage())
                .registrationNumber(normalizedRegistrationNumber)
                .fuelType(request.fuelType())
                .gearbox(request.gearbox())
                .build();
        Car savedCar;
        try {
            savedCar = carRepository.save(car);
        } catch (DataIntegrityViolationException ex) {
            log.warn("ListingService.createListing duplicate registration number on save username={} registrationNumber={}",
                    username, normalizedRegistrationNumber);
            throw new DuplicateRegistrationNumberException(duplicateRegistrationMessage(normalizedRegistrationNumber));
        }

        Listing listing = Listing.builder()
                .title(request.title())
                .description(request.description())
                .price(request.price())
                .status(Status.ACTIVE)
                .user(user)
                .car(savedCar)
                .build();

        Listing saved = listingRepository.save(listing);
        log.info("ListingService.createListing completed username={} listingId={}", username, saved.getId());
        return ListingResponse.from(saved);
    }

    @Transactional
    public ListingResponse updateListing(Long id, UpdateListingRequest request, String username) {
        log.info("ListingService.updateListing started listingId={} username={} title={}", id, username, request.title());
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("ListingService.updateListing listing not found listingId={}", id);
                    return new ResourceNotFoundException("Listing not found with id: " + id);
                });
        User actor = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("ListingService.updateListing actor not found username={}", username);
                    return new ResourceNotFoundException("User not found: " + username);
                });

        boolean isOwner = listing.getUser().getUsername().equals(username);
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            log.warn("ListingService.updateListing forbidden listingId={} username={}", id, username);
            throw new UnauthorizedException("You are not allowed to update this listing");
        }

        String normalizedRegistrationNumber = normalizeRegistrationNumber(request.registrationNumber());
        if (listingRepository.existsByRegistrationNumberAndListingActiveAndIdNot(normalizedRegistrationNumber, id)) {
            log.warn("ListingService.updateListing duplicate registration number listingId={} username={} registrationNumber={}",
                    id, username, normalizedRegistrationNumber);
            throw new DuplicateRegistrationNumberException(duplicateRegistrationMessage(normalizedRegistrationNumber));
        }

        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setPrice(request.price());
        listing.getCar().setRegistrationNumber(normalizedRegistrationNumber);
        Listing saved;
        try {
            saved = listingRepository.saveAndFlush(listing);
        } catch (DataIntegrityViolationException ex) {
            log.warn("ListingService.updateListing duplicate registration number on save listingId={} username={} registrationNumber={}",
                    id, username, normalizedRegistrationNumber);
            throw new DuplicateRegistrationNumberException(duplicateRegistrationMessage(normalizedRegistrationNumber));
        }
        log.info("ListingService.updateListing completed listingId={} username={}", id, username);
        return ListingResponse.from(saved);
    }

    @Transactional
    public void deleteListing(Long id, String username) {
        log.info("ListingService.deleteListing started listingId={} username={}", id, username);
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("ListingService.deleteListing listing not found listingId={}", id);
                    return new ResourceNotFoundException("Listing not found with id: " + id);
                });
        User actor = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("ListingService.deleteListing actor not found username={}", username);
                    return new ResourceNotFoundException("User not found: " + username);
                });

        boolean isOwner = listing.getUser().getUsername().equals(username);
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            log.warn("ListingService.deleteListing forbidden listingId={} username={}", id, username);
            throw new UnauthorizedException("You are not allowed to delete this listing");
        }

        listingImageService.deleteAllImagesForListing(id);
        Car car = listing.getCar();
        listing.setStatus(Status.REMOVED);
        if (car != null) {
            car.setRegistrationNumber(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT));
        }
        listingRepository.saveAndFlush(listing);

        log.info("ListingService.deleteListing completed listingId={} username={}", id, username);
    }

    @Transactional(readOnly = true)
    public List<ListingResponse> getMyListings(String username) {
        log.info("ListingService.getMyListings started username={}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("ListingService.getMyListings user not found username={}", username);
                    return new ResourceNotFoundException("User not found: " + username);
                });
        List<ListingResponse> results = listingRepository.findByUserId(user.getId())
                .stream()
                .map(ListingResponse::from)
                .toList();
        log.info("ListingService.getMyListings completed username={} results={}", username, results.size());
        return results;
    }

    private FuelType parseFuelType(String value) {
        if (value == null || value.isBlank()) {
            log.warn("ListingService.parseFuelType failed: empty value");
            throw new IllegalArgumentException("Fuel type is required");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return FuelType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            log.warn("ListingService.parseFuelType invalid value={}", normalized);
            throw ex;
        }
    }

    private Gearbox parseGearbox(String value) {
        if (value == null || value.isBlank()) {
            log.warn("ListingService.parseGearbox failed: empty value");
            throw new IllegalArgumentException("Gearbox is required");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return Gearbox.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            log.warn("ListingService.parseGearbox invalid value={}", normalized);
            throw ex;
        }
    }

    private String normalizeRegistrationNumber(String registrationNumber) {
        String compact = registrationNumber.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        if (compact.length() == 6) {
            return compact.substring(0, 3) + " " + compact.substring(3);
        }
        return compact;
    }

    private String duplicateRegistrationMessage(String registrationNumber) {
        return String.format("Car with registration number %s already exists", registrationNumber);
    }
}
