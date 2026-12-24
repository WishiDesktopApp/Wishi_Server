package com.mycompany.wishiserver.model;

public class ChatRequestData {

    private int targetUserId;
    private int wishId;
    private int roomId;
    private String content;

    public ChatRequestData() {
    }

    public ChatRequestData(int targetUserId, int wishId, int roomId, String content) {
        this.targetUserId = targetUserId;
        this.wishId = wishId;
        this.roomId = roomId;
        this.content = content;
    }

    public int getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(int targetUserId) {
        this.targetUserId = targetUserId;
    }

    public int getWishId() {
        return wishId;
    }

    public void setWishId(int wishId) {
        this.wishId = wishId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
