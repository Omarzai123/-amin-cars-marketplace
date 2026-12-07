package com.amincars.dto.listing;

public record SellerSummary(
        String publicId,
        String fullName,
        boolean dealerVerified
) {
}