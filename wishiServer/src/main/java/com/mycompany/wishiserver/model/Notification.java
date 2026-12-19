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
public class Notification {
    private int notificationId;
    private String type;
    private String message;
    private String videoUrl;
    private boolean isRead;
    private LocalDateTime createdAt;
    private int userId;
    private Integer wishId;

    public Notification() {
    }

    public Notification(int notificationId, String type, String message, String videoUrl, boolean isRead, LocalDateTime createdAt, int userId, Integer wishId) {
        this.notificationId = notificationId;
        this.type = type;
        this.message = message;
        this.videoUrl = videoUrl;
        this.isRead = isRead;
        this.createdAt = createdAt;
        this.userId = userId;
        this.wishId = wishId;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public boolean isIsRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getWishId() {
        return wishId;
    }

    public void setWishId(Integer wishId) {
        this.wishId = wishId;
    }
    
}
