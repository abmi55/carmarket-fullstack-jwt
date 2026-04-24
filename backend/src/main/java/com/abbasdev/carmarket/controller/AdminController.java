package com.abbasdev.carmarket.controller;

import com.abbasdev.carmarket.dto.request.UpdateListingStatusRequest;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.dto.response.UserResponse;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.service.AdminService;
import jakarta.validation.Valid;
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

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/listings")
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        return ResponseEntity.ok(adminService.getAllListingsAdmin());
    }

    @DeleteMapping("/listings/{id}")
    public ResponseEntity<Void> permanentDeleteListing(@PathVariable Long id) {
        adminService.permanentDeleteListing(id);
        return ResponseEntity.status(OK).build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.status(OK).build();
    }

    @PutMapping("/listings/{id}/status")
    public ResponseEntity<ListingResponse> updateListingStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingStatusRequest request
    ) {
        Status status;
        try {
            status = Status.valueOf(request.status().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid status: " + request.status());
        }
        return ResponseEntity.ok(adminService.updateListingStatus(id, status));
    }
}
