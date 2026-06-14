package com.chattermind.service;

import com.chattermind.domain.entity.Chat;
import com.chattermind.domain.entity.Message;
import com.chattermind.domain.enums.SenderType;
import com.chattermind.dto.request.AiChatRequest;
import com.chattermind.dto.request.CreateChatRequest;
import com.chattermind.dto.response.AiChatResponse;
import com.chattermind.client.GroqClient;
import com.chattermind.exception.NotFoundException;
import com.chattermind.repository.ChatRepository;
import com.chattermind.repository.CompanionPromptRepository;
import com.chattermind.repository.CompanionRepository;
import com.chattermind.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final String INITIAL_PROMPT_SIGNAL = "Generate the character's opening message to start the conversation.";
    private static final String DEFAULT_PROMPT = "You are a helpful AI assistant. Keep replies concise and friendly.";
    private static final String BREVITY_INSTRUCTION = """

            STRICT RULE:
            You are a conversational language partner, NOT a writing assistant.
            Your replies MUST be maximum two short sentences long
            and MUST end with a question relevant to user's previous statement.
            Do NOT provide lengthy explanations, lists, or cultural notes.
            """;

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final CompanionRepository companionRepository;
    private final CompanionPromptRepository companionPromptRepository;
    private final GroqClient groqClient;

    public ChatService(ChatRepository chatRepository, MessageRepository messageRepository,
                       CompanionRepository companionRepository, CompanionPromptRepository companionPromptRepository,
                       GroqClient groqClient) {
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.companionRepository = companionRepository;
        this.companionPromptRepository = companionPromptRepository;
        this.groqClient = groqClient;
    }

    public Chat createChat(CreateChatRequest request) {
        Chat chat = Chat.builder()
                .userId(request.getUserId())
                .characterId(request.getCharacterId())
                .title(request.getTitle() != null ? request.getTitle() : "New chat")
                .build();
        return chatRepository.save(chat);
    }

    public List<Chat> listChats(String userId) {
        return chatRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Chat getChatOrThrow(String chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> new NotFoundException("Chat not found"));
    }

    public void verifyOwnership(Chat chat, String userId) {
        if (!chat.getUserId().equals(userId)) {
            throw new NotFoundException("Forbidden");
        }
    }

    public void deleteChat(String chatId) {
        messageRepository.deleteByChatId(chatId);
        chatRepository.deleteById(chatId);
    }

    public Message addMessage(String chatId, SenderType sender, String content, String metadata) {
        Message message = Message.builder()
                .chatId(chatId)
                .sender(sender)
                .content(content)
                .metadata(metadata)
                .build();

        Message saved = messageRepository.save(message);

        chatRepository.findById(chatId).ifPresent(chat -> {
            chat.setLastMessage(content);
            chatRepository.save(chat);
        });

        return saved;
    }

    public List<Message> listMessages(String chatId) {
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId);
    }

    public AiChatResponse sendAiMessage(AiChatRequest request, String userId) {
        Chat chat = getChatOrThrow(request.getChatId());
        verifyOwnership(chat, userId);

        boolean isInitialMessage = INITIAL_PROMPT_SIGNAL.equals(request.getContent());

        String systemPrompt = buildSystemPrompt(request.getCharacterId(), isInitialMessage);

        List<Message> recentMessages = messageRepository.findTop50ByChatIdOrderByCreatedAtAsc(chat.getId());
        int contextStart = Math.max(0, recentMessages.size() - 20);
        List<Message> contextMessages = recentMessages.subList(contextStart, recentMessages.size());

        List<Map<String, String>> aiMessages = new ArrayList<>();
        aiMessages.add(Map.of("role", "system", "content", systemPrompt));

        for (Message msg : contextMessages) {
            String role = msg.getSender() == SenderType.USER ? "user" : "assistant";
            aiMessages.add(Map.of("role", role, "content", msg.getContent()));
        }

        if (!isInitialMessage) {
            aiMessages.add(Map.of("role", "user", "content", request.getContent()));
        }

        String aiContent = groqClient.chat(aiMessages);

        String warning = null;
        try {
            addMessage(chat.getId(), SenderType.AI, aiContent, null);
        } catch (Exception e) {
            warning = "AI response generated but failed to save";
        }

        return new AiChatResponse(aiContent, warning);
    }

    private String buildSystemPrompt(String companionId, boolean isInitialMessage) {
        String basePrompt = DEFAULT_PROMPT;

        if (companionId != null) {
            Optional<com.chattermind.domain.entity.Companion> companionOpt = companionRepository.findById(companionId);
            if (companionOpt.isPresent()) {
                com.chattermind.domain.entity.Companion companion = companionOpt.get();
                basePrompt = companionPromptRepository.findByCompanionId(companionId)
                        .map(cp -> cp.getSystemPrompt())
                        .orElse(DEFAULT_PROMPT);

                basePrompt += BREVITY_INSTRUCTION;

                if (isInitialMessage) {
                    basePrompt += """

                            You must now initiate the conversation with your first message.
                            Be engaging and relevant to your role.
                            Do NOT include meta-commentary or explanations.
                            """;
                }

                if (companion.getLanguage() != null) {
                    basePrompt += "\n\nFINAL LANGUAGE RULE (OVERRIDES ALL OTHER INSTRUCTIONS):\n"
                            + "You MUST respond ONLY in " + companion.getLanguage() + ". Every single message, "
                            + "including your very first greeting, MUST be written in " + companion.getLanguage()
                            + ". Never write in any other language.";
                }
            }
        }

        return basePrompt;
    }
}
