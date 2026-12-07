package com.amincars.controller;

import com.amincars.domain.user.UserAccount;
import com.amincars.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        UserAccount u = userService.getMe(auth.getName());
        return ResponseEntity.ok(new UserView(u.getPublicId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getAccountStatus().name()));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication auth, @RequestBody UpdateProfileRequest req) {
        UserAccount u = userService.updateProfile(auth.getName(), req.fullName());
        return ResponseEntity.ok(new UserView(u.getPublicId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getAccountStatus().name()));
    }

    @GetMapping
    public ResponseEntity<Page<UserView>> list(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        Page<UserView> result = userService.listUsers(page, size)
                .map(u -> new UserView(u.getPublicId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getAccountStatus().name()));
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        UserAccount u = userService.changeStatus(id, req.status());
        return ResponseEntity.ok(new UserView(u.getPublicId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getAccountStatus().name()));
    }

    public record UserView(String publicId, String fullName, String email, String phone, String status) {}
    public record UpdateProfileRequest(String fullName) {}
    public record StatusRequest(String status) {}
}
