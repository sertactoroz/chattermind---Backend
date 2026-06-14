package com.chattermind.controller;

import com.chattermind.domain.entity.Companion;
import com.chattermind.domain.entity.CompanionPrompt;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.exception.NotFoundException;
import com.chattermind.exception.ValidationException;
import com.chattermind.repository.CompanionPromptRepository;
import com.chattermind.repository.CompanionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/companions")
public class UserCompanionController {

    private final CompanionRepository companionRepository;
    private final CompanionPromptRepository companionPromptRepository;

    public UserCompanionController(CompanionRepository companionRepository,
                                   CompanionPromptRepository companionPromptRepository) {
        this.companionRepository = companionRepository;
        this.companionPromptRepository = companionPromptRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Companion>>> listMyCompanions(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.ok(companionRepository.findByUserId(userId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createCompanion(
            @RequestBody Map<String, String> body,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();

        String name = body.get("name");
        String role = body.get("role");
        String avatar = body.get("avatar");
        String description = body.get("description");
        String language = body.get("language");
        String systemPrompt = body.get("systemPrompt");

        if (name == null || name.isBlank()) throw new ValidationException("Name is required");
        if (role == null || role.isBlank()) throw new ValidationException("Role is required");
        if (systemPrompt == null || systemPrompt.isBlank()) throw new ValidationException("System prompt is required");

        String id = "user_" + userId.substring(0, Math.min(8, userId.length())) + "_" + UUID.randomUUID().toString().substring(0, 8);

        Companion companion = new Companion();
        companion.setId(id);
        companion.setName(name);
        companion.setRole(role);
        companion.setAvatar(avatar);
        companion.setDescription(description);
        companion.setLanguage(language);
        companion.setUserId(userId);
        companion = companionRepository.save(companion);

        String promptKey = id.toUpperCase().replaceAll("[^A-Z0-9]", "_") + "_PROMPT";
        CompanionPrompt prompt = new CompanionPrompt();
        prompt.setCompanion(companion);
        prompt.setPromptKey(promptKey);
        prompt.setSystemPrompt(systemPrompt);
        companionPromptRepository.save(prompt);

        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "id", companion.getId(),
                "name", companion.getName(),
                "role", companion.getRole(),
                "avatar", companion.getAvatar() != null ? companion.getAvatar() : "",
                "description", companion.getDescription() != null ? companion.getDescription() : "",
                "language", companion.getLanguage() != null ? companion.getLanguage() : "",
                "promptKey", promptKey,
                "systemPrompt", systemPrompt,
                "userId", userId
        )));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCompanion(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();

        Companion companion = companionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Companion not found"));

        if (!userId.equals(companion.getUserId())) {
            throw new ValidationException("You can only edit your own companions");
        }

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

        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "id", companion.getId(),
                "name", companion.getName(),
                "role", companion.getRole(),
                "avatar", companion.getAvatar() != null ? companion.getAvatar() : "",
                "description", companion.getDescription() != null ? companion.getDescription() : "",
                "language", companion.getLanguage() != null ? companion.getLanguage() : "",
                "promptKey", prompt != null ? prompt.getPromptKey() : "",
                "systemPrompt", prompt != null ? prompt.getSystemPrompt() : ""
        )));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCompanion(
            @PathVariable String id,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();

        Companion companion = companionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Companion not found"));

        if (!userId.equals(companion.getUserId())) {
            throw new ValidationException("You can only delete your own companions");
        }

        companionRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("Companion deleted"));
    }
}
