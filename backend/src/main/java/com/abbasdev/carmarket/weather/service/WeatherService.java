package com.abbasdev.carmarket.weather.service;

import com.abbasdev.carmarket.weather.dto.CurrentWeatherResponse;
import com.abbasdev.carmarket.weather.dto.DailyForecast;
import com.abbasdev.carmarket.weather.dto.ForecastResponse;
import com.abbasdev.carmarket.weather.dto.HourlyWeather;
import com.abbasdev.carmarket.weather.dto.OpenWeatherCurrentDto;
import com.abbasdev.carmarket.weather.dto.OpenWeatherForecastDto;
import com.abbasdev.carmarket.weather.exception.CityNotFoundException;
import com.abbasdev.carmarket.weather.exception.WeatherProviderUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private static final String DEFAULT_CITY = "Uppsala";
    private static final Locale SWEDISH_LOCALE = Locale.forLanguageTag("sv-SE");
    private static final List<String> ALLOWED_TIMES = List.of("06:00", "09:00", "12:00", "15:00", "18:00", "21:00");

    private final RestClient weatherRestClient;
    private final String apiKey;

    public WeatherService(
            RestClient weatherRestClient,
            @Value("${openweather.api.key}") String apiKey
    ) {
        this.weatherRestClient = weatherRestClient;
        this.apiKey = apiKey;
    }

    public CurrentWeatherResponse getCurrentWeather(String city) {
        String normalizedCity = normalizeCity(city);
        log.info("WeatherService.getCurrentWeather started city={}", normalizedCity);

        try {
            OpenWeatherCurrentDto dto = weatherRestClient.get()
                    .uri("/weather?q={city}&units=metric&lang=sv&appid={key}", normalizedCity, apiKey)
                    .retrieve()
                    .body(OpenWeatherCurrentDto.class);

            CurrentWeatherResponse response = CurrentWeatherResponse.from(dto == null
                    ? new OpenWeatherCurrentDto(null, null, null, null)
                    : dto);
            log.info("WeatherService.getCurrentWeather completed city={}", normalizedCity);
            return response;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("WeatherService.getCurrentWeather city not found city={}", normalizedCity);
            throw new CityNotFoundException(normalizedCity);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden ex) {
            log.warn("WeatherService.getCurrentWeather provider authorization failed city={}", normalizedCity);
            throw new WeatherProviderUnavailableException();
        } catch (RestClientException ex) {
            log.error("WeatherService.getCurrentWeather provider request failed city={}", normalizedCity, ex);
            throw new WeatherProviderUnavailableException();
        }
    }

    public ForecastResponse getForecast(String city) {
        String normalizedCity = normalizeCity(city);
        log.info("WeatherService.getForecast started city={}", normalizedCity);

        try {
            OpenWeatherForecastDto dto = weatherRestClient.get()
                    .uri("/forecast?q={city}&units=metric&lang=sv&appid={key}", normalizedCity, apiKey)
                    .retrieve()
                    .body(OpenWeatherForecastDto.class);

            Map<String, List<OpenWeatherForecastDto.ForecastItem>> groupedByDate = (dto == null || dto.list() == null
                    ? List.<OpenWeatherForecastDto.ForecastItem>of()
                    : dto.list()).stream()
                    .filter(item -> item != null && item.dt_txt() != null && item.dt_txt().length() >= 16)
                    .collect(Collectors.groupingBy(
                            item -> item.dt_txt().substring(0, 10),
                            LinkedHashMap::new,
                            Collectors.toList()
                    ));

            String today = LocalDate.now().toString();

            List<DailyForecast> days = groupedByDate.entrySet().stream()
                    .filter(entry -> !entry.getKey().equals(today))
                    .limit(3)
                    .map(entry -> toDailyForecast(entry.getKey(), entry.getValue()))
                    .toList();

            ForecastResponse response = new ForecastResponse(
                    dto != null && dto.city() != null ? dto.city().name() : normalizedCity,
                    days
            );
            log.info("WeatherService.getForecast completed city={} days={}", normalizedCity, days.size());
            return response;
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("WeatherService.getForecast city not found city={}", normalizedCity);
            throw new CityNotFoundException(normalizedCity);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden ex) {
            log.warn("WeatherService.getForecast provider authorization failed city={}", normalizedCity);
            throw new WeatherProviderUnavailableException();
        } catch (RestClientException ex) {
            log.error("WeatherService.getForecast provider request failed city={}", normalizedCity, ex);
            throw new WeatherProviderUnavailableException();
        }
    }

    private String normalizeCity(String city) {
        if (city == null) {
            return DEFAULT_CITY;
        }

        String trimmed = city.trim();
        if (trimmed.isEmpty()) {
            return DEFAULT_CITY;
        }

        return trimmed;
    }

    private DailyForecast toDailyForecast(String date, List<OpenWeatherForecastDto.ForecastItem> items) {
        List<HourlyWeather> hourly = items.stream()
                .filter(item -> item.dt_txt() != null && item.dt_txt().length() >= 16)
                .filter(item -> ALLOWED_TIMES.contains(item.dt_txt().substring(11, 16)))
                .map(this::toHourlyWeather)
                .toList();

        double minTemp = items.stream()
                .map(OpenWeatherForecastDto.ForecastItem::main)
                .filter(main -> main != null)
                .map(OpenWeatherForecastDto.Main::temp_min)
                .min(Double::compareTo)
                .orElse(0.0);

        double maxTemp = items.stream()
                .map(OpenWeatherForecastDto.ForecastItem::main)
                .filter(main -> main != null)
                .map(OpenWeatherForecastDto.Main::temp_max)
                .max(Double::compareTo)
                .orElse(0.0);

        String icon = items.stream()
                .filter(item -> item.dt_txt() != null && item.dt_txt().length() >= 16)
                .filter(item -> item.dt_txt().substring(11, 16).equals("12:00"))
                .map(this::extractIcon)
                .filter(iconValue -> !iconValue.isBlank())
                .findFirst()
                .orElseGet(() -> items.stream()
                        .map(this::extractIcon)
                        .filter(iconValue -> !iconValue.isBlank())
                        .findFirst()
                        .orElse(""));

        return new DailyForecast(
                date,
                toDayName(date),
                minTemp,
                maxTemp,
                icon,
                hourly
        );
    }

    private HourlyWeather toHourlyWeather(OpenWeatherForecastDto.ForecastItem item) {
        OpenWeatherForecastDto.Weather firstWeather =
                item.weather() != null && !item.weather().isEmpty()
                        ? item.weather().get(0)
                        : null;

        return new HourlyWeather(
                item.dt_txt().substring(11, 16),
                item.main() != null ? item.main().temp() : 0.0,
                firstWeather != null ? firstWeather.description() : "",
                firstWeather != null ? firstWeather.icon() : ""
        );
    }

    private String toDayName(String date) {
        return LocalDate.parse(date)
                .getDayOfWeek()
                .getDisplayName(TextStyle.FULL, SWEDISH_LOCALE);
    }

    private String extractIcon(OpenWeatherForecastDto.ForecastItem item) {
        if (item.weather() == null || item.weather().isEmpty() || item.weather().get(0) == null) {
            return "";
        }
        return item.weather().get(0).icon() == null ? "" : item.weather().get(0).icon();
    }
}
