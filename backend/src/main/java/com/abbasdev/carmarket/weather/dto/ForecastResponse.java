package com.abbasdev.carmarket.weather.dto;

import java.util.List;

public record ForecastResponse(
        String city,
        List<DailyForecast> days
) {
}
