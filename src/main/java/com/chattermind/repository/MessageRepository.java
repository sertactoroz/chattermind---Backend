package com.chattermind.repository;

import com.chattermind.domain.entity.Message;
import com.chattermind.domain.enums.SenderType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, String> {
    List<Message> findByChatIdOrderByCreatedAtAsc(String chatId);
    List<Message> findTop50ByChatIdOrderByCreatedAtAsc(String chatId);
    void deleteByChatId(String chatId);
}
