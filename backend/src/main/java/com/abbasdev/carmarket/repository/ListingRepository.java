package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Optional;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

    @Override
    @EntityGraph(attributePaths = {"user", "car", "images"})
    Optional<Listing> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"user", "car", "images"})
    List<Listing> findAll(@Nullable org.springframework.data.jpa.domain.Specification<Listing> spec);

    @EntityGraph(attributePaths = {"user", "car", "images"})
    List<Listing> findByStatus(Status status);

    @EntityGraph(attributePaths = {"user", "car", "images"})
    List<Listing> findByUserId(Long userId);

    @Query("SELECT COUNT(l) > 0 FROM Listing l WHERE l.car.registrationNumber = :regNr AND l.status = 'ACTIVE'")
    boolean existsByRegistrationNumberAndListingActive(@Param("regNr") String regNr);

    @Query("""
            SELECT COUNT(l) > 0
            FROM Listing l
            WHERE l.car.registrationNumber = :regNr
              AND l.status = 'ACTIVE'
              AND l.id <> :listingId
            """)
    boolean existsByRegistrationNumberAndListingActiveAndIdNot(@Param("regNr") String regNr, @Param("listingId") Long listingId);
}
