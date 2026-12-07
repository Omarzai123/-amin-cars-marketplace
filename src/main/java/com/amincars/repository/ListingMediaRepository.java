package com.amincars.repository;

import com.amincars.domain.listing.ListingMedia;
import com.amincars.domain.listing.MediaType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ListingMediaRepository extends JpaRepository<ListingMedia, Long> {

    List<ListingMedia> findByListingIdOrderBySortOrderAsc(Long listingId);

    long countByListingIdAndMediaType(Long listingId, MediaType mediaType);
}