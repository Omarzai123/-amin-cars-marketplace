package com.amincars.dto.listing;

public record VehicleView(
        Long id,
        String publicId,
        Long makeId,
        Long modelId,
        short year,
        String engine,
        String transmission,
        String fuelType,
        int mileageKm,
        String color,
        String vin
) {
}