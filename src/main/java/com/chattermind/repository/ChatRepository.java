package com.chattermind.repository;

import com.chattermind.domain.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, String> {
    List<Chat> findByUserIdOrderByCreatedAtDesc(String userId);
}
