package com.amincars.controller;

import com.amincars.domain.vehicle.Favorite;
import com.amincars.service.FavoriteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{listingId}")
    public ResponseEntity<Favorite> add(Authentication auth, @PathVariable Long listingId) {
        return ResponseEntity.ok(favoriteService.add(auth.getName(), listingId));
    }

    @DeleteMapping("/{listingId}")
    public ResponseEntity<Void> remove(Authentication auth, @PathVariable Long listingId) {
        favoriteService.remove(auth.getName(), listingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<Favorite>> list(Authentication auth,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(favoriteService.list(auth.getName(), PageRequest.of(page, size)));
    }

    @GetMapping("/{listingId}/status")
    public ResponseEntity<Boolean> status(Authentication auth, @PathVariable Long listingId) {
        return ResponseEntity.ok(favoriteService.isFavorite(auth.getName(), listingId));
    }
}