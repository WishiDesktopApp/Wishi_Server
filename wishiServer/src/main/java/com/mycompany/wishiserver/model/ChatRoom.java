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
public class ChatRoom {
    private int roomId;
    private String roomType;
    private String logFilePath;
    private LocalDateTime createdAt;
    private Integer wishId;

    public ChatRoom() {
    }

    public ChatRoom(int roomId, String roomType, String logFilePath, LocalDateTime createdAt, Integer wishId) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.logFilePath = logFilePath;
        this.createdAt = createdAt;
        this.wishId = wishId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getLogFilePath() {
        return logFilePath;
    }

    public void setLogFilePath(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getWishId() {
        return wishId;
    }

    public void setWishId(Integer wishId) {
        this.wishId = wishId;
    }
    
}
