package com.mycompany.wishiserver.model;

import java.time.LocalDateTime;

public class ChatMessageData {

    private int roomId;
    private int messageId;
    private int senderId;
    private String senderName;
    private String content;
    private LocalDateTime sentAt;

    public ChatMessageData() {
    }

    public ChatMessageData(int roomId, int messageId, int senderId, String senderName,
            String content, LocalDateTime sentAt) {
        this.roomId = roomId;
        this.messageId = messageId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.content = content;
        this.sentAt = sentAt;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
