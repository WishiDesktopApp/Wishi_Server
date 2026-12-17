/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.time.LocalDateTime;

/**
 *
 * @author Abo Alkhair
 */
public class Message {
    private int roomId;
    private int messageId;
    private String content;
    private LocalDateTime sentAt;
    private int senderId;

    public Message() {
    }

    public Message(int roomId, int messageId, String content, LocalDateTime sentAt, int senderId) {
        this.roomId = roomId;
        this.messageId = messageId;
        this.content = content;
        this.sentAt = sentAt;
        this.senderId = senderId;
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

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }
    
}
