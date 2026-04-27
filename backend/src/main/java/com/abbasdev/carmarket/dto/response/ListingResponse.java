package com.abbasdev.carmarket.dto.response;

import com.abbasdev.carmarket.model.Listing;

public record ListingResponse(
        Long id,
        String title,
        String description,
        int price,
        String status,
        String username,
        String brand,
        String model,
        int year,
        Integer mileage
) {
    public static ListingResponse from(Listing listing) {
        return new ListingResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPrice(),
                listing.getStatus().name(),
                listing.getUser().getUsername(),
                listing.getCar().getBrand(),
                listing.getCar().getModel(),
                listing.getCar().getYear(),
                listing.getCar().getMileage()
        );
    }
}
