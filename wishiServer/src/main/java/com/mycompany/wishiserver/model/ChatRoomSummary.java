package com.mycompany.wishiserver.model;

public class ChatRoomSummary {

    private int roomId;
    private String roomType;
    private Integer wishId;
    private String title;
    private String ownerName;
    private String participantsText;
    private String lastMessage;
    private int unreadCount;

    public ChatRoomSummary() {
    }

    public ChatRoomSummary(int roomId, String roomType, Integer wishId, String title,
            String ownerName, String participantsText, String lastMessage, int unreadCount) {
        this.roomId = roomId;
        this.roomType = roomType;
        this.wishId = wishId;
        this.title = title;
        this.ownerName = ownerName;
        this.participantsText = participantsText;
        this.lastMessage = lastMessage;
        this.unreadCount = unreadCount;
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

    public Integer getWishId() {
        return wishId;
    }

    public void setWishId(Integer wishId) {
        this.wishId = wishId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getParticipantsText() {
        return participantsText;
    }

    public void setParticipantsText(String participantsText) {
        this.participantsText = participantsText;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
}
