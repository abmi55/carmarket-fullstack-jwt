package com.abbasdev.carmarket.dto.response;

public record ErrorResponse(
        int status,
        String error,
        String message,
        String timestamp
) {
}
