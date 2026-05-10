package com.abbasdev.carmarket.weather.dto;

import java.util.List;

public record OpenWeatherCurrentDto(
        String name,
        Main main,
        List<Weather> weather,
        Wind wind
) {
    public record Main(
            double temp,
            int humidity
    ) {
    }

    public record Weather(
            String description,
            String icon
    ) {
    }

    public record Wind(
            double speed
    ) {
    }
}
