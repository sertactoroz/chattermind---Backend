package com.chattermind.controller;

import com.chattermind.domain.entity.User;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.exception.ValidationException;
import com.chattermind.repository.UserRepository;
import com.chattermind.security.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));

        Map<String, Object> profile = Map.of(
                "id", user.getId(),
                "email", user.getEmail() != null ? user.getEmail() : "",
                "displayName", user.getDisplayName() != null ? user.getDisplayName() : "",
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "",
                "isGuest", user.getEmail() != null && user.getEmail().endsWith("@guest.local"),
                "isAdmin", user.isAdmin()
        );

        return ResponseEntity.ok(ApiResponse.ok(profile));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateProfile(
            @RequestBody Map<String, String> request,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));

        if (request.containsKey("displayName") && !request.get("displayName").isBlank()) {
            user.setDisplayName(request.get("displayName"));
        }
        if (request.containsKey("avatarUrl")) {
            user.setAvatarUrl(request.get("avatarUrl"));
        }

        user = userRepository.save(user);

        Map<String, Object> profile = Map.of(
                "id", user.getId(),
                "email", user.getEmail() != null ? user.getEmail() : "",
                "displayName", user.getDisplayName() != null ? user.getDisplayName() : "",
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "",
                "isGuest", user.getEmail() != null && user.getEmail().endsWith("@guest.local"),
                "isAdmin", user.isAdmin()
        );

        return ResponseEntity.ok(ApiResponse.ok(profile));
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody Map<String, String> request,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));

        if (user.getEmail() != null && user.getEmail().endsWith("@guest.local")) {
            throw new ValidationException("Guest users cannot change password");
        }

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || newPassword == null) {
            throw new ValidationException("Current and new password are required");
        }
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }
        if (newPassword.length() < 6) {
            throw new ValidationException("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully"));
    }
}
