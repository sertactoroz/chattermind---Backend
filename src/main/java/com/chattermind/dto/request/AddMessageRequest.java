package com.chattermind.dto.request;

import jakarta.validation.constraints.NotBlank;

public class AddMessageRequest {
    @NotBlank
    private String chatId;

    @NotBlank
    private String sender;

    @NotBlank
    private String content;

    private String metadata;

    private String userId;

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
