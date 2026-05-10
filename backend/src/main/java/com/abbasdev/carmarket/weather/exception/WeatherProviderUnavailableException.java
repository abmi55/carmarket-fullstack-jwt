package com.abbasdev.carmarket.weather.exception;

public class WeatherProviderUnavailableException extends RuntimeException {

    public WeatherProviderUnavailableException() {
        super("V\u00e4dertj\u00e4nsten \u00e4r inte tillg\u00e4nglig just nu.");
    }
}
