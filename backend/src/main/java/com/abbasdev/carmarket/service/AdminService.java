package com.abbasdev.carmarket.service;

import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.dto.response.UserResponse;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public AdminService(ListingRepository listingRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    public List<ListingResponse> getAllListingsAdmin() {
        return listingRepository.findAll()
                .stream()
                .map(ListingResponse::from)
                .toList();
    }

    @Transactional
    public void permanentDeleteListing(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        listingRepository.delete(listing);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }

    @Transactional
    public ListingResponse updateListingStatus(Long id, Status status) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        listing.setStatus(status);
        Listing saved = listingRepository.save(listing);
        return ListingResponse.from(saved);
    }
}
