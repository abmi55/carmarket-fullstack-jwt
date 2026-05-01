package com.abbasdev.carmarket.dto.response;

import com.abbasdev.carmarket.model.ListingImage;

public record ListingImageResponse(
        Long id,
        String fileName,
        String contentType,
        Long size,
        String url,
        Integer sortOrder
) {
    public static ListingImageResponse from(ListingImage image) {
        return new ListingImageResponse(
                image.getId(),
                image.getFileName(),
                image.getContentType(),
                image.getSize(),
                "/api/listings/" + image.getListing().getId() + "/images/" + image.getId(),
                image.getSortOrder()
        );
    }
}
