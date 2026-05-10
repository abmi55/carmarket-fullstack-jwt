package com.abbasdev.carmarket.weather.dto;

public record HourlyWeather(
        String time,
        double temperature,
        String description,
        String icon
) {
}
