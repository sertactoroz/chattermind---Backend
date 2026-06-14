package com.chattermind.service;

import com.chattermind.domain.entity.User;
import com.chattermind.dto.request.LoginRequest;
import com.chattermind.dto.request.RegisterRequest;
import com.chattermind.dto.response.AuthResponse;
import com.chattermind.dto.response.GoogleAuthResponse;
import com.chattermind.exception.ExternalServiceException;
import com.chattermind.exception.ValidationException;
import com.chattermind.repository.UserRepository;
import com.chattermind.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${google.client-id}")
    private String googleClientId;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .displayName(request.getDisplayName())
                .build();

        user = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.isAdmin());
        return new AuthResponse(token, user.getId(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ValidationException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ValidationException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.isAdmin());
        return new AuthResponse(token, user.getId(), user.getEmail());
    }

    public GoogleAuthResponse authenticateWithGoogle(String accessToken) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.googleapis.com/oauth2/v3/userinfo"))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String userInfoJson = response.body();

            String googleId = extractField(userInfoJson, "sub");
            String email = extractField(userInfoJson, "email");

            if (googleId == null || email == null) {
                throw new ValidationException("Invalid Google access token");
            }
            String displayName = extractField(userInfoJson, "name");
            final String finalAvatarUrl = decodeEscapes(extractField(userInfoJson, "picture"));
            final String finalDisplayName = displayName != null ? displayName : email;

            User user = userRepository.findByEmail(email)
                    .orElseGet(() -> userRepository.save(User.builder()
                            .email(email)
                            .password(passwordEncoder.encode(cryptoRandomHex(32)))
                            .displayName(finalDisplayName)
                            .avatarUrl(finalAvatarUrl)
                            .googleId(googleId)
                            .build()));

            if (user.getGoogleId() == null) {
                user.setGoogleId(googleId);
            }
            if (finalAvatarUrl != null && !finalAvatarUrl.equals(user.getAvatarUrl())) {
                user.setAvatarUrl(finalAvatarUrl);
            }
            user = userRepository.save(user);

            String jwt = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.isAdmin());
            return new GoogleAuthResponse(jwt, user.getId(), user.getEmail(), user.getDisplayName(), user.getAvatarUrl());

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalServiceException("Google OAuth", e.getMessage());
        }
    }

    private String extractField(String json, String field) {
        String key = "\"" + field + "\"";
        int start = json.indexOf(key);
        if (start < 0) return null;
        start += key.length();
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == ':')) {
            start++;
        }
        if (start >= json.length() || json.charAt(start) != '"') return null;
        start++;
        int end = json.indexOf("\"", start);
        return end > start ? json.substring(start, end) : null;
    }

    private String decodeEscapes(String s) {
        if (s == null) return null;
        return s.replace("\\u003d", "=").replace("\\u003c", "<").replace("\\u003e", ">");
    }

    public AuthResponse loginAsGuest(String displayName) {
        String guestEmail = "guest_" + cryptoRandomHex(8) + "@guest.local";
        User user = User.builder()
                .email(guestEmail)
                .password(passwordEncoder.encode(cryptoRandomHex(32)))
                .displayName(displayName)
                .build();

        user = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.isAdmin());
        return new AuthResponse(token, user.getId(), guestEmail);
    }

    private String cryptoRandomHex(int length) {
        byte[] bytes = new byte[length];
        new java.security.SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
