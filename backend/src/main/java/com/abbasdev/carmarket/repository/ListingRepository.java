package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

    List<Listing> findByStatus(Status status);

    List<Listing> findByUserId(Long userId);

    @Query("SELECT COUNT(l) > 0 FROM Listing l WHERE l.car.registrationNumber = :regNr AND l.status = 'ACTIVE'")
    boolean existsByRegistrationNumberAndListingActive(@Param("regNr") String regNr);
}
