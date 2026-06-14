package com.chattermind.controller;

import com.chattermind.dto.request.GoogleAuthRequest;
import com.chattermind.dto.request.GuestAuthRequest;
import com.chattermind.dto.request.LoginRequest;
import com.chattermind.dto.request.RegisterRequest;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.dto.response.AuthResponse;
import com.chattermind.dto.response.GoogleAuthResponse;
import com.chattermind.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<GoogleAuthResponse>> googleAuth(@RequestBody GoogleAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.authenticateWithGoogle(request.getAccessToken())));
    }

    @PostMapping("/guest")
    public ResponseEntity<ApiResponse<AuthResponse>> guestLogin(@RequestBody GuestAuthRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.loginAsGuest(request.getDisplayName())));
    }
}
