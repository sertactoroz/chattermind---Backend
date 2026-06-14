package com.chattermind.service;

import com.chattermind.domain.entity.Companion;
import com.chattermind.exception.NotFoundException;
import com.chattermind.repository.CompanionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanionService {

    private final CompanionRepository companionRepository;

    public CompanionService(CompanionRepository companionRepository) {
        this.companionRepository = companionRepository;
    }

    public List<Companion> listCompanions() {
        return companionRepository.findAll();
    }

    public List<Companion> listCompanionsForUser(String userId) {
        return companionRepository.findSystemOrByUserId(userId);
    }

    public List<Companion> listUserCompanions(String userId) {
        return companionRepository.findByUserId(userId);
    }

    public Companion getCompanion(String id) {
        return companionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Companion not found: " + id));
    }
}
