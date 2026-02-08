package de.javamark.chatbot.entity;

import java.time.Instant;

public record ChatMessage(
        MessageSender sender,
        String content,
        Instant timestamp,
        MessageStatus status
) {

    public static final int MAX_USER_CONTENT_LENGTH = 4000;

    public ChatMessage {
        if (sender == MessageSender.USER) {
            if (content == null || content.isBlank()) {
                throw new IllegalArgumentException("User message content must not be empty");
            }
            if (content.length() > MAX_USER_CONTENT_LENGTH) {
                throw new IllegalArgumentException(
                        "User message content must not exceed " + MAX_USER_CONTENT_LENGTH + " characters");
            }
        }
        if (timestamp == null) {
            timestamp = Instant.now();
        }
    }

    public static ChatMessage userMessage(String content) {
        return new ChatMessage(MessageSender.USER, content, Instant.now(), MessageStatus.SENDING);
    }

    public static ChatMessage assistantStreaming() {
        return new ChatMessage(MessageSender.ASSISTANT, "", Instant.now(), MessageStatus.STREAMING);
    }
}
