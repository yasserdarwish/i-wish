package com.iwish.models;

public class ChatMessage {

    private final String type;
    private final String conversationId;
    private final String sender;
    private final String message;
    private final int messageId;
    private final Long sentAt;

    public ChatMessage(String type, String conversationId,
            String sender, String message) {

        this(0, type, conversationId, sender, message, null);
    }

    public ChatMessage(int messageId, String type,
            String conversationId, String sender, String message) {

        this(messageId, type, conversationId, sender, message, null);
    }

    public ChatMessage(int messageId, String type,
            String conversationId, String sender,
            String message, Long sentAt) {

        this.messageId = messageId;
        this.type = type;
        this.conversationId = conversationId;
        this.sender = sender;
        this.message = message;
        this.sentAt = sentAt;
    }

    public String getType() {
        return type;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }

    public int getMessageId() {
        return messageId;
    }

    public Long getSentAt() {
        return sentAt;
    }
}