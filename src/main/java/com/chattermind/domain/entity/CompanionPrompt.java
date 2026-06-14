package com.chattermind.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "companion_prompts")
public class CompanionPrompt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "companion_id", nullable = false)
    private Companion companion;

    @Column(name = "prompt_key", unique = true, nullable = false)
    private String promptKey;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String systemPrompt;

    public CompanionPrompt() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    @JsonIgnore
    public Companion getCompanion() { return companion; }
    public void setCompanion(Companion companion) { this.companion = companion; }
    public String getPromptKey() { return promptKey; }
    public void setPromptKey(String promptKey) { this.promptKey = promptKey; }
    public String getSystemPrompt() { return systemPrompt; }
    public void setSystemPrompt(String systemPrompt) { this.systemPrompt = systemPrompt; }
}
