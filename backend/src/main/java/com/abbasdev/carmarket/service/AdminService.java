package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.dto.response.UserResponse;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public AdminService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    public List<ListingResponse> getAllListingsAdmin() {
        log.info("AdminService.getAllListingsAdmin started");
        List<ListingResponse> results = listingRepository.findAll()
                .stream()
                .map(ListingResponse::from)
                .toList();
        log.info("AdminService.getAllListingsAdmin completed results={}", results.size());
        return results;
    }

    @Transactional
    public void permanentDeleteListing(Long id) {
        log.info("AdminService.permanentDeleteListing started listingId={}", id);
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("AdminService.permanentDeleteListing listing not found listingId={}", id);
                    return new ResourceNotFoundException("Listing not found with id: " + id);
                });
        listingRepository.delete(listing);
        log.info("AdminService.permanentDeleteListing completed listingId={}", id);
    }

    public List<UserResponse> getAllUsers() {
        log.info("AdminService.getAllUsers started");
        List<UserResponse> results = userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
        log.info("AdminService.getAllUsers completed results={}", results.size());
        return results;
    }

    @Transactional
    public void deleteUser(Long id) {
        log.info("AdminService.deleteUser started userId={}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("AdminService.deleteUser user not found userId={}", id);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
        userRepository.delete(user);
        log.info("AdminService.deleteUser completed userId={}", id);
    }

    @Transactional
    public ListingResponse updateListingStatus(Long id, Status status) {
        log.info("AdminService.updateListingStatus started listingId={} status={}", id, status);
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("AdminService.updateListingStatus listing not found listingId={}", id);
                    return new ResourceNotFoundException("Listing not found with id: " + id);
                });
        listing.setStatus(status);
        Listing saved = listingRepository.save(listing);
        log.info("AdminService.updateListingStatus completed listingId={} status={}", id, status);
        return ListingResponse.from(saved);
    }
}
