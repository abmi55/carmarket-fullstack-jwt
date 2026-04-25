package com.abbasdev.carmarket.dto.request;

import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z]{3}\\s?[A-Za-z0-9]{3}$",
                message = "registrationNumber must match format ABC123 or ABC 123"
        )
        String registrationNumber,
        @NotNull FuelType fuelType,
        @NotNull Gearbox gearbox
) {
}
