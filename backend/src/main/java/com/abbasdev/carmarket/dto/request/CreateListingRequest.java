package com.abbasdev.carmarket.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateListingRequest(
        @NotBlank String title,
        String description,
        @Positive int price,
        @NotBlank String brand,
        @NotBlank String model,
        @Min(1900) @Max(2030) int year,
        @PositiveOrZero int mileage,
        String fuelType,
        String gearbox
) {
}
