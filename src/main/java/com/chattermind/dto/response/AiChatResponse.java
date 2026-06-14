package com.chattermind.dto.response;

public class AiChatResponse {
    private String ai;
    private String warning;

    public AiChatResponse() {}

    public AiChatResponse(String ai, String warning) {
        this.ai = ai;
        this.warning = warning;
    }

    public String getAi() { return ai; }
    public void setAi(String ai) { this.ai = ai; }
    public String getWarning() { return warning; }
    public void setWarning(String warning) { this.warning = warning; }
}
