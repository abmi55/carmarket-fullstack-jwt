package com.abbasdev.carmarket.weather.dto;

import java.util.List;

public record DailyForecast(
        String date,
        String dayName,
        double minTemp,
        double maxTemp,
        String icon,
        List<HourlyWeather> hourly
) {
}
