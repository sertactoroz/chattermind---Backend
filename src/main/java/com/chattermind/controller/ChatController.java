package com.chattermind.controller;

import com.chattermind.domain.entity.Chat;
import com.chattermind.domain.entity.Message;
import com.chattermind.domain.enums.SenderType;
import com.chattermind.dto.request.AddMessageRequest;
import com.chattermind.dto.request.AiChatRequest;
import com.chattermind.dto.request.CreateChatRequest;
import com.chattermind.dto.response.ApiResponse;
import com.chattermind.dto.response.AiChatResponse;
import com.chattermind.exception.ValidationException;
import com.chattermind.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Chat>> createChat(
            @RequestBody CreateChatRequest request,
            Authentication auth) {
        String userId = resolveUserId(auth, request.getUserId());
        request.setUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(chatService.createChat(request)));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<Chat>>> listChats(
            @RequestParam String userId,
            Authentication auth) {
        String effectiveUserId = resolveUserId(auth, userId);
        return ResponseEntity.ok(ApiResponse.ok(chatService.listChats(effectiveUserId)));
    }

    @PostMapping("/message")
    public ResponseEntity<ApiResponse<Message>> addMessage(
            @Valid @RequestBody AddMessageRequest request,
            Authentication auth) {
        String userId = resolveUserId(auth, request.getUserId());
        Chat chat = chatService.getChatOrThrow(request.getChatId());
        chatService.verifyOwnership(chat, userId);

        SenderType senderType;
        try {
            senderType = SenderType.valueOf(request.getSender().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("sender must be 'user' or 'ai'");
        }

        Message message = chatService.addMessage(request.getChatId(), senderType, request.getContent(), request.getMetadata());
        return ResponseEntity.ok(ApiResponse.ok(message));
    }

    @GetMapping("/messages")
    public ResponseEntity<ApiResponse<List<Message>>> listMessages(
            @RequestParam String chatId,
            @RequestParam(required = false) String userId,
            Authentication auth) {
        String effectiveUserId = resolveUserId(auth, userId);
        Chat chat = chatService.getChatOrThrow(chatId);
        chatService.verifyOwnership(chat, effectiveUserId);
        return ResponseEntity.ok(ApiResponse.ok(chatService.listMessages(chatId)));
    }

    @PostMapping("/ai")
    public ResponseEntity<ApiResponse<AiChatResponse>> sendAiMessage(
            @Valid @RequestBody AiChatRequest request,
            Authentication auth) {
        String userId = resolveUserId(auth, request.getUserId());
        request.setUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(chatService.sendAiMessage(request, userId)));
    }

    @DeleteMapping("/{chatId}")
    public ResponseEntity<ApiResponse<String>> deleteChat(
            @PathVariable String chatId,
            Authentication auth) {
        String userId = resolveUserId(auth, null);
        Chat chat = chatService.getChatOrThrow(chatId);
        chatService.verifyOwnership(chat, userId);
        chatService.deleteChat(chatId);
        return ResponseEntity.ok(ApiResponse.ok("Chat deleted"));
    }

    @GetMapping("/{chatId}/export")
    public ResponseEntity<String> exportChat(
            @PathVariable String chatId,
            @RequestParam(defaultValue = "txt") String format,
            Authentication auth) {
        Chat chat = chatService.getChatOrThrow(chatId);
        String userId = resolveUserId(auth, null);
        chatService.verifyOwnership(chat, userId);

        List<Message> messages = chatService.listMessages(chatId);

        String content;
        String contentType;
        String filename;

        if ("json".equalsIgnoreCase(format)) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\n  \"chatId\": \"").append(chatId).append("\",\n");
            sb.append("  \"title\": \"").append(chat.getTitle()).append("\",\n");
            sb.append("  \"messages\": [\n");
            for (int i = 0; i < messages.size(); i++) {
                Message m = messages.get(i);
                sb.append("    {\"sender\": \"").append(m.getSender()).append("\", ");
                sb.append("\"content\": \"").append(escapeJson(m.getContent())).append("\", ");
                sb.append("\"createdAt\": \"").append(m.getCreatedAt()).append("\"}");
                if (i < messages.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ]\n}");
            content = sb.toString();
            contentType = "application/json";
            filename = "chat-" + chatId + ".json";
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Chat: ").append(chat.getTitle()).append("\n");
            sb.append("Date: ").append(chat.getCreatedAt()).append("\n");
            sb.append("=" .repeat(40)).append("\n\n");
            for (Message m : messages) {
                String sender = m.getSender() == SenderType.USER ? "You" : "AI";
                sb.append("[").append(m.getCreatedAt()).append("] ").append(sender).append(":\n");
                sb.append(m.getContent()).append("\n\n");
            }
            content = sb.toString();
            contentType = "text/plain";
            filename = "chat-" + chatId + ".txt";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(content);
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private String resolveUserId(Authentication auth, String fallback) {
        if (auth != null && auth.getPrincipal() != null) {
            return (String) auth.getPrincipal();
        }
        if (fallback != null && !fallback.isBlank()) {
            return fallback;
        }
        throw new ValidationException("userId is required");
    }
}
