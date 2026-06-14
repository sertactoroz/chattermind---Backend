package com.chattermind.repository;

import com.chattermind.domain.entity.CompanionPrompt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanionPromptRepository extends JpaRepository<CompanionPrompt, String> {
    Optional<CompanionPrompt> findByCompanionId(String companionId);
    Optional<CompanionPrompt> findByPromptKey(String promptKey);
}
