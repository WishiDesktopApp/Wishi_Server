package com.mycompany.wishiserver.model;

import java.util.List;

public class ChatTargetsData {

    private List<User> friends;
    private List<ChatRoomSummary> contributedWishes;

    public ChatTargetsData() {
    }

    public ChatTargetsData(List<User> friends, List<ChatRoomSummary> contributedWishes) {
        this.friends = friends;
        this.contributedWishes = contributedWishes;
    }

    public List<User> getFriends() {
        return friends;
    }

    public void setFriends(List<User> friends) {
        this.friends = friends;
    }

    public List<ChatRoomSummary> getContributedWishes() {
        return contributedWishes;
    }

    public void setContributedWishes(List<ChatRoomSummary> contributedWishes) {
        this.contributedWishes = contributedWishes;
    }
}
