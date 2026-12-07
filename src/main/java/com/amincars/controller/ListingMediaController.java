package com.amincars.controller;

import com.amincars.domain.listing.ListingMedia;
import com.amincars.domain.listing.MediaType;
import com.amincars.service.ListingMediaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Media endpoints for the Listing aggregate.
 *
 * <p>Media is owned by a Listing (the sellable advertisement), never by a Vehicle.
 * All operations require authentication and are restricted to the listing seller.</p>
 */
@RestController
@RequestMapping("/api/v1/listings/{listingId}/media")
public class ListingMediaController {

    private final ListingMediaService mediaService;

    public ListingMediaController(ListingMediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping
    public ResponseEntity<ListingMedia> upload(Authentication auth, @PathVariable Long listingId,
                                               @RequestParam("file") MultipartFile file,
                                               @RequestParam("type") MediaType type) {
        return ResponseEntity.ok(mediaService.upload(auth.getName(), listingId, file, type));
    }

    @GetMapping
    public ResponseEntity<List<ListingMedia>> list(Authentication auth, @PathVariable Long listingId) {
        return ResponseEntity.ok(mediaService.list(auth.getName(), listingId));
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long listingId,
                                       @PathVariable Long mediaId) {
        mediaService.delete(auth.getName(), listingId, mediaId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{mediaId}/primary")
    public ResponseEntity<ListingMedia> primary(Authentication auth, @PathVariable Long listingId,
                                                @PathVariable Long mediaId) {
        return ResponseEntity.ok(mediaService.setPrimary(auth.getName(), listingId, mediaId));
    }
}