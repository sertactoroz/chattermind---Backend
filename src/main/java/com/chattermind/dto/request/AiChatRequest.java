package com.chattermind.dto.request;

import jakarta.validation.constraints.NotBlank;

public class AiChatRequest {
    @NotBlank
    private String chatId;

    @NotBlank
    private String content;

    private String userId;

    private String characterId;

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCharacterId() { return characterId; }
    public void setCharacterId(String characterId) { this.characterId = characterId; }
}
