package com.amincars.dto.listing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ListingView(
        Long id,
        String publicId,
        String title,
        String description,
        BigDecimal priceAmount,
        String currency,
        boolean negotiable,
        String province,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        String status,
        String moderationStatus,
        Instant expiresAt,
        Instant publishedAt,
        Instant createdAt,
        VehicleView vehicle,
        List<MediaView> images,
        MediaView primaryImage,
        SellerSummary seller
) {
}