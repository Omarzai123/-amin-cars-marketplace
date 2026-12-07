package com.amincars.controller;

import com.amincars.domain.user.SellerProfile;
import com.amincars.service.DealerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dealers")
public class DealerController {

    private final DealerService dealerService;

    public DealerController(DealerService dealerService) {
        this.dealerService = dealerService;
    }

    @PostMapping
    public ResponseEntity<SellerProfile> create(Authentication auth) {
        return ResponseEntity.ok(dealerService.create(auth.getName()));
    }

    @GetMapping("/me")
    public ResponseEntity<SellerProfile> me(Authentication auth) {
        return ResponseEntity.ok(dealerService.getMe(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerProfile> get(@PathVariable Long id) {
        return ResponseEntity.ok(dealerService.get(id));
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<SellerProfile> verify(@PathVariable Long id) {
        return ResponseEntity.ok(dealerService.verify(id));
    }
}
