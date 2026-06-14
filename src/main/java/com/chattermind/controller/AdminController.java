package com.chattermind.controller;

import com.chattermind.domain.entity.Companion;
import com.chattermind.domain.entity.CompanionPrompt;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.exception.NotFoundException;
import com.chattermind.exception.ValidationException;
import com.chattermind.repository.CompanionPromptRepository;
import com.chattermind.repository.CompanionRepository;
import com.chattermind.repository.UserRepository;
import com.chattermind.security.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CompanionRepository companionRepository;
    private final CompanionPromptRepository companionPromptRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AdminController(CompanionRepository companionRepository,
                           CompanionPromptRepository companionPromptRepository,
                           UserRepository userRepository,
                           JwtTokenProvider jwtTokenProvider) {
        this.companionRepository = companionRepository;
        this.companionPromptRepository = companionPromptRepository;
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    private void requireAdmin(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (!user.isAdmin()) {
            throw new ValidationException("Admin access required");
        }
    }

    @GetMapping("/companions")
    public ResponseEntity<ApiResponse<List<Companion>>> listCompanions(Authentication auth) {
        requireAdmin(auth);
        return ResponseEntity.ok(ApiResponse.ok(companionRepository.findAll()));
    }

    @PostMapping("/companions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createCompanion(
            @RequestBody Map<String, String> body,
            Authentication auth) {
        requireAdmin(auth);

        String id = body.get("id");
        String name = body.get("name");
        String role = body.get("role");
        String avatar = body.get("avatar");
        String description = body.get("description");
        String language = body.get("language");
        String systemPrompt = body.get("systemPrompt");

        if (id == null || id.isBlank()) throw new ValidationException("Companion ID is required");
        if (name == null || name.isBlank()) throw new ValidationException("Name is required");
        if (role == null || role.isBlank()) throw new ValidationException("Role is required");
        if (systemPrompt == null || systemPrompt.isBlank()) throw new ValidationException("System prompt is required");

        if (companionRepository.existsById(id)) {
            throw new ValidationException("Companion ID already exists: " + id);
        }

        Companion companion = new Companion();
        companion.setId(id);
        companion.setName(name);
        companion.setRole(role);
        companion.setAvatar(avatar);
        companion.setDescription(description);
        companion.setLanguage(language);
        companion = companionRepository.save(companion);

        String promptKey = id.toUpperCase().replaceAll("[^A-Z0-9]", "_") + "_PROMPT";
        CompanionPrompt prompt = new CompanionPrompt();
        prompt.setCompanion(companion);
        prompt.setPromptKey(promptKey);
        prompt.setSystemPrompt(systemPrompt);
        companionPromptRepository.save(prompt);

        return ResponseEntity.ok(ApiResponse.ok(buildCompanionMap(companion, prompt)));
    }

    @PutMapping("/companions/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCompanion(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        requireAdmin(auth);

        Companion companion = companionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Companion not found: " + id));

        if (body.containsKey("name")) companion.setName(body.get("name"));
        if (body.containsKey("role")) companion.setRole(body.get("role"));
        if (body.containsKey("avatar")) companion.setAvatar(body.get("avatar"));
        if (body.containsKey("description")) companion.setDescription(body.get("description"));
        if (body.containsKey("language")) companion.setLanguage(body.get("language"));

        companion = companionRepository.save(companion);

        CompanionPrompt prompt = companionPromptRepository.findByCompanionId(id).orElse(null);

        if (body.containsKey("systemPrompt") && prompt != null) {
            prompt.setSystemPrompt(body.get("systemPrompt"));
            companionPromptRepository.save(prompt);
        }

        return ResponseEntity.ok(ApiResponse.ok(buildCompanionMap(companion, prompt)));
    }

    @DeleteMapping("/companions/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCompanion(
            @PathVariable String id,
            Authentication auth) {
        requireAdmin(auth);

        if (!companionRepository.existsById(id)) {
            throw new NotFoundException("Companion not found: " + id);
        }

        companionRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("Companion deleted: " + id));
    }

    @GetMapping("/companions/{id}/prompt")
    public ResponseEntity<ApiResponse<Map<String, String>>> getPrompt(
            @PathVariable String id,
            Authentication auth) {
        requireAdmin(auth);

        CompanionPrompt prompt = companionPromptRepository.findByCompanionId(id)
                .orElseThrow(() -> new NotFoundException("Prompt not found for companion: " + id));

        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "promptKey", prompt.getPromptKey(),
                "systemPrompt", prompt.getSystemPrompt()
        )));
    }

    private Map<String, Object> buildCompanionMap(Companion companion, CompanionPrompt prompt) {
        return Map.of(
                "id", companion.getId(),
                "name", companion.getName(),
                "role", companion.getRole(),
                "avatar", companion.getAvatar() != null ? companion.getAvatar() : "",
                "description", companion.getDescription() != null ? companion.getDescription() : "",
                "language", companion.getLanguage() != null ? companion.getLanguage() : "",
                "promptKey", prompt != null ? prompt.getPromptKey() : "",
                "systemPrompt", prompt != null ? prompt.getSystemPrompt() : ""
        );
    }
}
