package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);
}
