package com.abbasdev.carmarket.dto.response;

import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.ListingImage;

import java.util.Comparator;
import java.util.List;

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
        Integer mileage,
        String registrationNumber,
        List<ListingImageResponse> images
) {
    public static ListingResponse from(Listing listing) {
        List<ListingImageResponse> imageResponses = listing.getImages() == null
                ? List.of()
                : listing.getImages().stream()
                .sorted(Comparator.comparing(ListingImage::getSortOrder, Comparator.nullsLast(Integer::compareTo)))
                .map(ListingImageResponse::from)
                .toList();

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
                listing.getCar().getMileage(),
                listing.getCar().getRegistrationNumber(),
                imageResponses
        );
    }
}
