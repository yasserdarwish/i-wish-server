package com.iwish.model;

public class ChatMessage {

    private final int messageId;
    private final String sender;
    private final String message;

    public ChatMessage(int messageId, String sender, String message) {
        this.messageId = messageId;
        this.sender = sender;
        this.message = message;
    }

    public int getMessageId() {
        return messageId;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }
}