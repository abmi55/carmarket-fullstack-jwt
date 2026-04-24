package com.abbasdev.carmarket.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class EnumLayerTests {

    @Test
    void roleValuesAreDefinedInExpectedOrder() {
        assertArrayEquals(new Role[]{Role.USER, Role.ADMIN}, Role.values());
    }

    @Test
    void statusValuesAreDefinedInExpectedOrder() {
        assertArrayEquals(new Status[]{Status.ACTIVE, Status.SOLD, Status.REMOVED}, Status.values());
    }

    @Test
    void fuelTypeValuesAreDefinedInExpectedOrder() {
        assertArrayEquals(new FuelType[]{FuelType.BENSIN, FuelType.DIESEL, FuelType.HYBRID, FuelType.EL}, FuelType.values());
    }

    @Test
    void gearboxValuesAreDefinedInExpectedOrder() {
        assertArrayEquals(new Gearbox[]{Gearbox.MANUELL, Gearbox.AUTOMAT}, Gearbox.values());
    }
}
