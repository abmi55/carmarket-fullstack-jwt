package com.abbasdev.carmarket.exception;

public class DuplicateRegistrationNumberException extends RuntimeException {

    public DuplicateRegistrationNumberException(String message) {
        super(message);
    }
}
