package com.edulearn.auth.controller;

import com.edulearn.auth.dto.*;
import com.edulearn.auth.entity.User;
import com.edulearn.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            @AuthenticationPrincipal String email) {
        User user = authService.getUserByEmail(email);
        return ResponseEntity.ok(UserProfileResponse.from(user));
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @PathVariable Long userId,
            @RequestBody User updatedUser,
            @AuthenticationPrincipal String email) {
        User caller = authService.getUserByEmail(email);
        if (!caller.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own profile");
        }
        User updated = authService.updateProfile(userId, updatedUser);
        return ResponseEntity.ok(UserProfileResponse.from(updated));
    }

    @PutMapping("/password/{userId}")
    public ResponseEntity<String> changePassword(
            @PathVariable Long userId,
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal String email) {
        User caller = authService.getUserByEmail(email);
        if (!caller.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change your own password");
        }
        authService.changePassword(userId, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok("Password changed successfully!");
    }

    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<String> deleteAccount(
            @PathVariable Long userId,
            @AuthenticationPrincipal String email) {
        User caller = authService.getUserByEmail(email);
        if (!caller.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own account");
        }
        authService.deleteAccount(userId);
        return ResponseEntity.ok("Account deleted successfully!");
    }
}