package com.chattermind.dto.request;

import jakarta.validation.constraints.NotBlank;

public class CreateChatRequest {
    private String userId;

    @NotBlank
    private String characterId;

    private String title = "New chat";

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCharacterId() { return characterId; }
    public void setCharacterId(String characterId) { this.characterId = characterId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}
