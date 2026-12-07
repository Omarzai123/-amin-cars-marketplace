package com.amincars.controller;

import com.amincars.domain.user.UserAccount;
import com.amincars.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<UserView>> users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page index cannot be negative.");
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE + " (default: " + DEFAULT_PAGE_SIZE + ")."
            );
        }

        Page<UserView> result = userService.listUsers(page, size)
                .map(this::toView);

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserView> status(
            @PathVariable Long id,
            @Valid @RequestBody StatusReq req) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("User ID must be positive.");
        }

        UserAccount updatedUser = userService.changeStatus(id, req.status());

        return ResponseEntity.ok(toView(updatedUser));
    }

    private UserView toView(UserAccount user) {
        return new UserView(
                user.getId(),
                user.getPublicId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAccountStatus().name()
        );
    }

    public record StatusReq(
            @NotBlank(message = "Status is required.")
            @Pattern(
                    regexp = "ACTIVE|INACTIVE|SUSPENDED|PENDING",
                    message = "Invalid account status."
            )
            String status
    ) {}

    public record UserView(
            Long id,
            String publicId,
            String fullName,
            String email,
            String phone,
            String status
    ) {}
}