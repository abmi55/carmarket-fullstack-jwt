package com.abbasdev.carmarket.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateListingStatusRequest(
        @NotNull String status
) {
}
