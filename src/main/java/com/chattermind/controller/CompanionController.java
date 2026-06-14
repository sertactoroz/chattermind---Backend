package com.chattermind.controller;

import com.chattermind.domain.entity.Companion;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.service.CompanionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CompanionController {

    private final CompanionService companionService;

    public CompanionController(CompanionService companionService) {
        this.companionService = companionService;
    }

    @GetMapping("/companions")
    public ResponseEntity<ApiResponse<List<Companion>>> listCompanions(Authentication auth) {
        if (auth != null && auth.getPrincipal() != null) {
            String userId = (String) auth.getPrincipal();
            return ResponseEntity.ok(ApiResponse.ok(companionService.listCompanionsForUser(userId)));
        }
        return ResponseEntity.ok(ApiResponse.ok(companionService.listCompanions()));
    }

    @GetMapping("/companion/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompanion(@PathVariable String id) {
        Companion companion = companionService.getCompanion(id);
        Map<String, Object> data = Map.of(
                "companion", Map.of(
                        "id", companion.getId(),
                        "name", companion.getName(),
                        "description", companion.getDescription() != null ? companion.getDescription() : "",
                        "language", companion.getLanguage() != null ? companion.getLanguage() : ""
                )
        );
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @PostMapping("/companion/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompanionByPost(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body) {
        String companionId = id;
        if (body != null && body.containsKey("companionId")) {
            companionId = body.get("companionId");
        }
        Companion companion = companionService.getCompanion(companionId);
        Map<String, Object> data = Map.of(
                "companion", Map.of(
                        "id", companion.getId(),
                        "name", companion.getName(),
                        "description", companion.getDescription() != null ? companion.getDescription() : "",
                        "language", companion.getLanguage() != null ? companion.getLanguage() : ""
                )
        );
        return ResponseEntity.ok(ApiResponse.ok(data));
    }
}
