package com.chattermind.dto.request;

import jakarta.validation.constraints.NotBlank;

public class GuestAuthRequest {
    @NotBlank
    private String displayName;

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
}
