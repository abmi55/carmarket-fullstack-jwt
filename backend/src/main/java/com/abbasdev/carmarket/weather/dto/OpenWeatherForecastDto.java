package com.abbasdev.carmarket.weather.dto;

import java.util.List;

public record OpenWeatherForecastDto(
        City city,
        List<ForecastItem> list
) {
    public record City(
            String name
    ) {
    }

    public record ForecastItem(
            String dt_txt,
            Main main,
            List<Weather> weather
    ) {
    }

    public record Main(
            double temp,
            double temp_min,
            double temp_max
    ) {
    }

    public record Weather(
            String description,
            String icon
    ) {
    }
}
