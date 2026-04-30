package com.abbasdev.carmarket.repository;

import com.abbasdev.carmarket.model.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingImageRepository extends JpaRepository<ListingImage, Long> {

    List<ListingImage> findByListingIdOrderBySortOrderAsc(Long listingId);

    List<ListingImage> findAllByListingId(Long listingId);

    long countByListingId(Long listingId);
}
