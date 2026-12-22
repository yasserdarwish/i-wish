package com.iwish.models;

public class ChatMessage {

    private final String type;
    private final String conversationId;
    private final String sender;
    private final String message;

    public ChatMessage(String type, String conversationId,
                       String sender, String message) {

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
}