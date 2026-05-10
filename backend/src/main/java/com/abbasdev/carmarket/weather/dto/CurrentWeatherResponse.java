package com.abbasdev.carmarket.weather.dto;

public record CurrentWeatherResponse(
        String city,
        double temperature,
        String description,
        String icon,
        int humidity,
        double windSpeed
) {
    public static CurrentWeatherResponse from(OpenWeatherCurrentDto dto) {
        OpenWeatherCurrentDto.Weather firstWeather =
                dto.weather() != null && !dto.weather().isEmpty()
                        ? dto.weather().get(0)
                        : null;

        return new CurrentWeatherResponse(
                dto.name(),
                dto.main() != null ? dto.main().temp() : 0.0,
                firstWeather != null ? firstWeather.description() : "",
                firstWeather != null ? firstWeather.icon() : "",
                dto.main() != null ? dto.main().humidity() : 0,
                dto.wind() != null ? dto.wind().speed() : 0.0
        );
    }
}
