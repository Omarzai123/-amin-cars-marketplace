package com.amincars.dto.listing;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ListingRequest(
        @NotNull(message = "vehicleId is required.")
        Long vehicleId,

        @NotBlank(message = "Title is required.")
        @Size(max = 255, message = "Title must not exceed 255 characters.")
        String title,

        @Size(max = 5000, message = "Description must not exceed 5000 characters.")
        String description,

        @DecimalMin(value = "0.0", message = "Price must be zero or positive.")
        BigDecimal priceAmount,

        @Size(min = 3, max = 3, message = "Currency must be a 3-letter code.")
        String currency,

        Boolean negotiable,

        @Size(max = 128, message = "Province must not exceed 128 characters.")
        String province,

        @Size(max = 128, message = "District must not exceed 128 characters.")
        String district,

        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90.")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90.")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180.")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180.")
        BigDecimal longitude
) {
}