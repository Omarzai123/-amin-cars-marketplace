package com.amincars.dto.listing;

public record MediaView(
        Long id,
        String publicId,
        String mediaType,
        String contentType,
        int sortOrder,
        boolean primary
) {
}