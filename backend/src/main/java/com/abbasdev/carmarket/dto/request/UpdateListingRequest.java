package com.abbasdev.carmarket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record UpdateListingRequest(
        @NotBlank String title,
        String description,
        @Positive int price,
        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z]{3}\\s?[A-Za-z0-9]{3}$",
                message = "registrationNumber must match format ABC123 or ABC 123"
        )
        String registrationNumber
) {
}
