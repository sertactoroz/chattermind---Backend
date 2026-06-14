package com.chattermind.domain.entity;

import com.chattermind.domain.enums.SenderType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "chat_id", nullable = false)
    private String chatId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SenderType sender;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public Message() {}

    private Message(Builder builder) {
        this.chatId = builder.chatId;
        this.sender = builder.sender;
        this.content = builder.content;
        this.metadata = builder.metadata;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public SenderType getSender() { return sender; }
    public void setSender(SenderType sender) { this.sender = sender; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    public Instant getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String chatId;
        private SenderType sender;
        private String content;
        private String metadata;

        public Builder chatId(String chatId) { this.chatId = chatId; return this; }
        public Builder sender(SenderType sender) { this.sender = sender; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder metadata(String metadata) { this.metadata = metadata; return this; }
        public Message build() { return new Message(this); }
    }
}
