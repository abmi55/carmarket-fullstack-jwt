package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.security.JwtTokenProvider;
import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.weather.controller.WeatherController;
import com.abbasdev.carmarket.weather.dto.CurrentWeatherResponse;
import com.abbasdev.carmarket.weather.dto.DailyForecast;
import com.abbasdev.carmarket.weather.dto.ForecastResponse;
import com.abbasdev.carmarket.weather.dto.HourlyWeather;
import com.abbasdev.carmarket.weather.exception.CityNotFoundException;
import com.abbasdev.carmarket.weather.exception.WeatherProviderUnavailableException;
import com.abbasdev.carmarket.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WeatherController.class)
@Import(SecurityConfig.class)
class WeatherControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getCurrentWeatherReturnsOkForPublicEndpoint() throws Exception {
        when(weatherService.getCurrentWeather("Stockholm"))
                .thenReturn(new CurrentWeatherResponse("Stockholm", 15.0, "soligt", "01d", 45, 3.2));

        mockMvc.perform(get("/api/weather").param("city", "Stockholm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Stockholm"))
                .andExpect(jsonPath("$.temperature").value(15.0))
                .andExpect(jsonPath("$.description").value("soligt"));
    }

    @Test
    void getCurrentWeatherWithoutCityUsesDefaultUppsala() throws Exception {
        when(weatherService.getCurrentWeather("Uppsala"))
                .thenReturn(new CurrentWeatherResponse("Uppsala", 11.0, "klart", "01d", 55, 2.5));

        mockMvc.perform(get("/api/weather"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Uppsala"));

        verify(weatherService).getCurrentWeather("Uppsala");
    }

    @Test
    void getForecastReturnsOkForPublicEndpoint() throws Exception {
        when(weatherService.getForecast("Uppsala"))
                .thenReturn(new ForecastResponse(
                        "Uppsala",
                        List.of(new DailyForecast(
                                "2026-05-09",
                                "fredag",
                                4.0,
                                11.0,
                                "04d",
                                List.of(new HourlyWeather("12:00", 10.0, "molnigt", "04d"))
                        ))
                ));

        mockMvc.perform(get("/api/weather/forecast").param("city", "Uppsala"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Uppsala"))
                .andExpect(jsonPath("$.days[0].dayName").value("fredag"))
                .andExpect(jsonPath("$.days[0].hourly[0].time").value("12:00"));
    }

    @Test
    void getCurrentWeatherReturns404WhenCityNotFound() throws Exception {
        when(weatherService.getCurrentWeather("Nope"))
                .thenThrow(new CityNotFoundException("Nope"));

        mockMvc.perform(get("/api/weather").param("city", "Nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Staden hittades inte: Nope"));
    }

    @Test
    void getForecastReturns503WhenProviderUnavailable() throws Exception {
        when(weatherService.getForecast("Uppsala"))
                .thenThrow(new WeatherProviderUnavailableException());

        mockMvc.perform(get("/api/weather/forecast").param("city", "Uppsala"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("V\u00e4dertj\u00e4nsten \u00e4r inte tillg\u00e4nglig just nu."));
    }
}
