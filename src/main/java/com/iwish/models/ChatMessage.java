package com.iwish.models;

public class ChatMessage {

    private final String type;
    private final String conversationId;
    private final String sender;
    private final String message;
    private final int messageId;

    public ChatMessage(String type, String conversationId,
            String sender, String message) {

        this(0, type, conversationId, sender, message);
    }

    public ChatMessage(int messageId, String type,
            String conversationId,
            String sender, String message) {

        this.messageId = messageId;
        this.type = type;
        this.conversationId = conversationId;
        this.sender = sender;
        this.message = message;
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
}
