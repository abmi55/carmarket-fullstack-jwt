package com.abbasdev.carmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateListingRequest(
        @NotBlank String title,
        String description,
        @Positive int price
) {
}
