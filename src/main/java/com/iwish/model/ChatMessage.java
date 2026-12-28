package com.iwish.model;

public class ChatMessage {

    private final int messageId;
    private final String sender;
    private final String message;
    private final Long sentAt;

    public ChatMessage(int messageId, String sender, String message) {
        this(messageId, sender, message, null);
    }

    public ChatMessage(int messageId, String sender,
                       String message, Long sentAt) {
        this.messageId = messageId;
        this.sender = sender;
        this.message = message;
        this.sentAt = sentAt;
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

    public Long getSentAt() {
        return sentAt;
    }
}