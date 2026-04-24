package com.abbasdev.carmarket.controller;

import com.abbasdev.carmarket.dto.request.CreateListingRequest;
import com.abbasdev.carmarket.dto.request.UpdateListingRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        return ResponseEntity.ok(listingService.getAllListings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable Long id) {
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
        return ResponseEntity.ok(listingService.searchListings(brand, model, minPrice, maxPrice, year, fuelType));
    }

    @PostMapping
    public ResponseEntity<ListingResponse> createListing(@Valid @RequestBody CreateListingRequest request) {
        String username = currentUsername();
        return ResponseEntity.status(HttpStatus.CREATED).body(listingService.createListing(request, username));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingResponse> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingRequest request
    ) {
        String username = currentUsername();
        return ResponseEntity.ok(listingService.updateListing(id, request, username));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteListing(@PathVariable Long id) {
        String username = currentUsername();
        listingService.deleteListing(id, username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-listings")
    public ResponseEntity<List<ListingResponse>> getMyListings() {
        String username = currentUsername();
        return ResponseEntity.ok(listingService.getMyListings(username));
    }

    private String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
