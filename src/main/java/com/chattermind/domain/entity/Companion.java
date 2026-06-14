package com.chattermind.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "companions")
public class Companion {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String role;

    @Column
    private String avatar;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToOne(mappedBy = "companion", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private CompanionPrompt prompt;

    @Column
    private String language;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic = false;

    public Companion() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    @JsonIgnore
    public CompanionPrompt getPrompt() { return prompt; }
    public void setPrompt(CompanionPrompt prompt) { this.prompt = prompt; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    @JsonIgnore
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean aPublic) { isPublic = aPublic; }
}
