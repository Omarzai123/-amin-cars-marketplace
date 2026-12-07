package com.amincars.controller;

import com.amincars.domain.listing.ListingStatus;
import com.amincars.dto.listing.ListingRequest;
import com.amincars.dto.listing.ListingStatusRequest;
import com.amincars.dto.listing.ListingView;
import com.amincars.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/listings")
public class ListingController {

    private static final int MAX_PAGE_SIZE = 100;

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    public ResponseEntity<ListingView> create(Authentication auth,
                                              @Valid @RequestBody ListingRequest req) {
        return ResponseEntity.ok(listingService.create(auth.getName(), req));
    }

    @GetMapping
    public ResponseEntity<Page<ListingView>> search(
            @RequestParam(required = false) Long makeId,
            @RequestParam(required = false) Long modelId,
            @RequestParam(required = false) String fuelType,
            @RequestParam(required = false) String transmission,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Integer minYear,
            @RequestParam(required = false) Integer maxYear,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) ListingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "publishedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(size <= 0 ? 20 : size, MAX_PAGE_SIZE), sort);
        return ResponseEntity.ok(listingService.search(makeId, modelId, fuelType, transmission, color,
                minYear, maxYear, minPrice, maxPrice, province, status, pageable));
    }

    @GetMapping("/my-listings")
    public ResponseEntity<Page<ListingView>> myListings(Authentication auth,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size,
                                                        @RequestParam(defaultValue = "createdAt") String sortBy,
                                                        @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(size <= 0 ? 20 : size, MAX_PAGE_SIZE), sort);
        return ResponseEntity.ok(listingService.myListings(auth.getName(), pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingView> get(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getPublic(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingView> update(Authentication auth, @PathVariable Long id,
                                              @Valid @RequestBody ListingRequest req) {
        return ResponseEntity.ok(listingService.update(auth.getName(), id, req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ListingView> changeStatus(Authentication auth, @PathVariable Long id,
                                                    @Valid @RequestBody ListingStatusRequest req) {
        return ResponseEntity.ok(listingService.changeStatus(auth.getName(), id, ListingStatus.valueOf(req.status())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        listingService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/duplicate")
    public ResponseEntity<ListingView> duplicate(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(listingService.duplicate(auth.getName(), id));
    }
}