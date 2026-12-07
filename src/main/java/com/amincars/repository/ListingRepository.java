package com.amincars.repository;

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {

    boolean existsByVehicleIdAndStatusIn(Long vehicleId, List<ListingStatus> statuses);
}