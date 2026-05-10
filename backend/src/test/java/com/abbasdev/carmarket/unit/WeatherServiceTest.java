package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.weather.dto.OpenWeatherCurrentDto;
import com.abbasdev.carmarket.weather.dto.OpenWeatherForecastDto;
import com.abbasdev.carmarket.weather.exception.CityNotFoundException;
import com.abbasdev.carmarket.weather.exception.WeatherProviderUnavailableException;
import com.abbasdev.carmarket.weather.service.WeatherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    private static final Locale SWEDISH_LOCALE = Locale.forLanguageTag("sv-SE");

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private RestClient weatherRestClient;

    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(weatherRestClient, "test-key");
    }

    @Test
    void getCurrentWeatherReturnsMappedResponseForTrimmedCity() {
        OpenWeatherCurrentDto dto = new OpenWeatherCurrentDto(
                "Stockholm",
                new OpenWeatherCurrentDto.Main(14.5, 72),
                List.of(new OpenWeatherCurrentDto.Weather("l\u00e4tt regn", "10d")),
                new OpenWeatherCurrentDto.Wind(5.4)
        );

        when(weatherRestClient.get()
                .uri("/weather?q={city}&units=metric&lang=sv&appid={key}", "Stockholm", "test-key")
                .retrieve()
                .body(OpenWeatherCurrentDto.class))
                .thenReturn(dto);

        var response = weatherService.getCurrentWeather("  Stockholm  ");

        assertEquals("Stockholm", response.city());
        assertEquals(14.5, response.temperature());
        assertEquals("l\u00e4tt regn", response.description());
        assertEquals("10d", response.icon());
        assertEquals(72, response.humidity());
        assertEquals(5.4, response.windSpeed());
    }

    @Test
    void getCurrentWeatherUsesDefaultCityWhenBlank() {
        OpenWeatherCurrentDto dto = new OpenWeatherCurrentDto(
                "Uppsala",
                new OpenWeatherCurrentDto.Main(11.0, 60),
                List.of(new OpenWeatherCurrentDto.Weather("klart", "01d")),
                new OpenWeatherCurrentDto.Wind(2.0)
        );

        when(weatherRestClient.get()
                .uri("/weather?q={city}&units=metric&lang=sv&appid={key}", "Uppsala", "test-key")
                .retrieve()
                .body(OpenWeatherCurrentDto.class))
                .thenReturn(dto);

        var response = weatherService.getCurrentWeather("   ");

        assertEquals("Uppsala", response.city());
        assertEquals(11.0, response.temperature());
    }

    @Test
    void getCurrentWeatherThrowsCityNotFoundWhenProviderReturns404() {
        when(weatherRestClient.get()
                .uri("/weather?q={city}&units=metric&lang=sv&appid={key}", "InvalidCity", "test-key")
                .retrieve()
                .body(OpenWeatherCurrentDto.class))
                .thenThrow(httpClientError(HttpStatus.NOT_FOUND));

        CityNotFoundException exception = assertThrows(
                CityNotFoundException.class,
                () -> weatherService.getCurrentWeather("InvalidCity")
        );

        assertEquals("Staden hittades inte: InvalidCity", exception.getMessage());
    }

    @Test
    void getForecastBuildsThreeUpcomingDaysAndFiltersHourlyEntries() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.plusDays(1);
        LocalDate secondDay = today.plusDays(2);
        LocalDate thirdDay = today.plusDays(3);
        LocalDate fourthDay = today.plusDays(4);

        OpenWeatherForecastDto dto = new OpenWeatherForecastDto(
                new OpenWeatherForecastDto.City("Uppsala"),
                List.of(
                        forecastItem(today.toString(), "12:00", 8.0, 7.5, 8.5, "dagens", "01d"),

                        forecastItem(firstDay.toString(), "03:00", 5.0, 4.0, 6.0, "natt", "01n"),
                        forecastItem(firstDay.toString(), "06:00", 6.0, 5.5, 6.5, "morgon", "02d"),
                        forecastItem(firstDay.toString(), "12:00", 10.0, 9.0, 11.0, "middag", "04d"),
                        forecastItem(firstDay.toString(), "18:00", 8.0, 7.0, 8.5, "kv\u00e4ll", "10d"),

                        forecastItem(secondDay.toString(), "06:00", 3.0, 2.0, 4.0, "kallt", "13d"),
                        forecastItem(secondDay.toString(), "18:00", 7.0, 6.0, 8.0, "mildare", "03d"),

                        forecastItem(thirdDay.toString(), "09:00", 9.0, 8.0, 10.0, "molnigt", "03d"),
                        forecastItem(thirdDay.toString(), "21:00", 4.0, 3.0, 5.0, "sent", "04n"),

                        forecastItem(fourthDay.toString(), "12:00", 12.0, 11.0, 13.0, "ska hoppas \u00f6ver", "01d")
                )
        );

        when(weatherRestClient.get()
                .uri("/forecast?q={city}&units=metric&lang=sv&appid={key}", "Uppsala", "test-key")
                .retrieve()
                .body(OpenWeatherForecastDto.class))
                .thenReturn(dto);

        var response = weatherService.getForecast(null);

        assertEquals("Uppsala", response.city());
        assertEquals(3, response.days().size());

        var first = response.days().get(0);
        assertEquals(firstDay.toString(), first.date());
        assertEquals(firstDay.getDayOfWeek().getDisplayName(TextStyle.FULL, SWEDISH_LOCALE), first.dayName());
        assertEquals(4.0, first.minTemp());
        assertEquals(11.0, first.maxTemp());
        assertEquals("04d", first.icon());
        assertEquals(List.of("06:00", "12:00", "18:00"), first.hourly().stream().map(hour -> hour.time()).toList());

        var second = response.days().get(1);
        assertEquals(secondDay.toString(), second.date());
        assertEquals("13d", second.icon());
        assertEquals(List.of("06:00", "18:00"), second.hourly().stream().map(hour -> hour.time()).toList());

        var third = response.days().get(2);
        assertEquals(thirdDay.toString(), third.date());
        assertEquals(List.of("09:00", "21:00"), third.hourly().stream().map(hour -> hour.time()).toList());
    }

    @Test
    void getForecastThrowsWeatherProviderUnavailableWhenProviderFails() {
        when(weatherRestClient.get()
                .uri("/forecast?q={city}&units=metric&lang=sv&appid={key}", "Uppsala", "test-key")
                .retrieve()
                .body(OpenWeatherForecastDto.class))
                .thenThrow(new RestClientException("boom"));

        assertThrows(WeatherProviderUnavailableException.class, () -> weatherService.getForecast("Uppsala"));
    }

    private OpenWeatherForecastDto.ForecastItem forecastItem(
            String date,
            String time,
            double temp,
            double minTemp,
            double maxTemp,
            String description,
            String icon
    ) {
        return new OpenWeatherForecastDto.ForecastItem(
                date + " " + time + ":00",
                new OpenWeatherForecastDto.Main(temp, minTemp, maxTemp),
                List.of(new OpenWeatherForecastDto.Weather(description, icon))
        );
    }

    private HttpClientErrorException httpClientError(HttpStatus status) {
        return HttpClientErrorException.create(
                status,
                status.getReasonPhrase(),
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8
        );
    }
}
