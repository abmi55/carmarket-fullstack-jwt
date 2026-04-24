package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

    List<Listing> findByStatus(Status status);

    List<Listing> findByUserId(Long userId);
}
