package com.abbasdev.carmarket.weather.exception;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String city) {
        super("Staden hittades inte: " + city);
    }
}
