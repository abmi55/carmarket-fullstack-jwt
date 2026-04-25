package com.abbasdev.carmarket.controller;

import com.abbasdev.carmarket.dto.request.UpdateListingStatusRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.dto.response.UserResponse;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.service.AdminService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/listings")
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        log.info("Incoming request: method=GET endpoint=/api/admin/listings");
        return ResponseEntity.ok(adminService.getAllListingsAdmin());
    }

    @DeleteMapping("/listings/{id}")
    public ResponseEntity<Void> permanentDeleteListing(@PathVariable Long id) {
        log.info("Incoming request: method=DELETE endpoint=/api/admin/listings/{id} listingId={}", id);
        adminService.permanentDeleteListing(id);
        return ResponseEntity.status(OK).build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("Incoming request: method=GET endpoint=/api/admin/users");
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("Incoming request: method=DELETE endpoint=/api/admin/users/{id} userId={}", id);
        adminService.deleteUser(id);
        return ResponseEntity.status(OK).build();
    }

    @PutMapping("/listings/{id}/status")
    public ResponseEntity<ListingResponse> updateListingStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingStatusRequest request
    ) {
        log.info("Incoming request: method=PUT endpoint=/api/admin/listings/{}/status listingId={} requestedStatus={}", id, id, request.status());
        Status status;
        try {
            status = Status.valueOf(request.status().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid status: " + request.status());
        }
        return ResponseEntity.ok(adminService.updateListingStatus(id, status));
    }
}
