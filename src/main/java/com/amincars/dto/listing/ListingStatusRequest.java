package com.amincars.dto.listing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ListingStatusRequest(
        @NotBlank(message = "Status is required.")
        @Pattern(
                regexp = "DRAFT|PENDING_REVIEW|PUBLISHED|PAUSED|RESERVED|SOLD|EXPIRED|ARCHIVED|REJECTED|DELETED",
                message = "Invalid listing status."
        )
        String status
) {
}