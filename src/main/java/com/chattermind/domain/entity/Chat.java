package com.chattermind.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "chats")
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "companion_id", nullable = false)
    private String characterId;

    @Column
    private String title;

    @Column(name = "last_message")
    private String lastMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public Chat() {}

    private Chat(Builder builder) {
        this.userId = builder.userId;
        this.characterId = builder.characterId;
        this.title = builder.title;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCharacterId() { return characterId; }
    public void setCharacterId(String characterId) { this.characterId = characterId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }
    public Instant getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String userId;
        private String characterId;
        private String title;

        public Builder userId(String userId) { this.userId = userId; return this; }
        public Builder characterId(String characterId) { this.characterId = characterId; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Chat build() { return new Chat(this); }
    }
}
