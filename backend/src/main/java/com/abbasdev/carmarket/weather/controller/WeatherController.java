package com.abbasdev.carmarket.weather.controller;

import com.abbasdev.carmarket.weather.dto.CurrentWeatherResponse;
import com.abbasdev.carmarket.weather.dto.ForecastResponse;
import com.abbasdev.carmarket.weather.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private static final Logger log = LoggerFactory.getLogger(WeatherController.class);

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public CurrentWeatherResponse getCurrentWeather(
            @RequestParam(defaultValue = "Uppsala") String city
    ) {
        log.info("Incoming request: method=GET endpoint=/api/weather city={}", city);
        return weatherService.getCurrentWeather(city);
    }

    @GetMapping("/forecast")
    public ForecastResponse getForecast(
            @RequestParam(defaultValue = "Uppsala") String city
    ) {
        log.info("Incoming request: method=GET endpoint=/api/weather/forecast city={}", city);
        return weatherService.getForecast(city);
    }
}
