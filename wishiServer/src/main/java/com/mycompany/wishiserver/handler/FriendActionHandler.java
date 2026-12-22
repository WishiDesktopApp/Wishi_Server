package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.dao.FriendshipDAO;
import com.mycompany.wishiserver.model.User;
import com.mycompany.wishiserver.network.Actions;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.FriendService;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FriendActionHandler {

    private final FriendService friendService = new FriendService();

    public Response handle(Request request) {
        if (request == null || request.getData() == null) {
            return new Response(false, "Friendship request data is required.", null);
        }

        FriendRequestData data;
        try {
            data = JsonUtil.fromJson(request.getData(), FriendRequestData.class);
        } catch (JsonbException ex) {
            return new Response(false, "Invalid friendship request data.", null);
        }

        if (data == null) {
            return new Response(false, "Friendship request data is required.", null);
        }

        try {
            switch (request.getAction().trim().toUpperCase()) {
                case Actions.SEND_FRIEND_REQUEST:
                    if (!hasIds(data.requesterId, data.receiverId)) {
                        return invalidFields();
                    }
                    return result(friendService.sendFriendRequest(
                            data.requesterId, data.receiverId),
                            "Friend request sent.", "Could not send friend request.");

                case Actions.GET_RECEIVED_REQUESTS:
                    if (data.userId == null) {
                        return invalidFields();
                    }
                    return success("Received requests loaded.",
                            friendService.getReceivedRequests(data.userId));

                case Actions.GET_SENT_REQUESTS:
                    if (data.userId == null) {
                        return invalidFields();
                    }
                    return success("Sent requests loaded.",
                            friendService.getSentRequests(data.userId));

                case Actions.UPDATE_REQUEST_STATUS:
                    if (!hasIds(data.requesterId, data.receiverId)
                            || !isRequestStatus(data.status)) {
                        return invalidFields();
                    }
                    return result(friendService.updateRequestStatus(
                            data.requesterId, data.receiverId, data.status),
                            "Friend request status updated.", "Friend request was not updated.");

                case Actions.GET_FRIENDS:
                    if (data.userId == null) {
                        return invalidFields();
                    }
                    return success("Friends loaded.", toFriendProfiles(
                            friendService.getFriends(data.userId)));

                case Actions.CHECK_EXISTING_REQUEST:
                    if (!hasIds(data.requesterId, data.receiverId)) {
                        return invalidFields();
                    }
                    return success("Friend request check completed.",
                            friendService.checkExistingRequest(
                                    data.requesterId, data.receiverId));

                case Actions.REMOVE_FRIEND:
                    if (!hasIds(data.userId, data.friendId)) {
                        return invalidFields();
                    }
                    return result(friendService.removeFriend(data.userId, data.friendId),
                            "Friend removed.", "Accepted friendship was not found.");

                default:
                    return new Response(false, "Unknown friendship action.", null);
            }
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Friend action failed: " + ex.getMessage());
            return new Response(false, "Database error while processing friend action.", null);
        }
    }

    private boolean hasIds(Integer firstId, Integer secondId) {
        return firstId != null && secondId != null;
    }

    private boolean isRequestStatus(String status) {
        if (status == null) {
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase();
        return FriendshipDAO.STATUS_ACCEPTED.equals(normalizedStatus)
                || FriendshipDAO.STATUS_DECLINED.equals(normalizedStatus);
    }

    private Response invalidFields() {
        return new Response(false, "Required friendship fields are missing.", null);
    }

    private Response result(boolean success, String successMessage, String failureMessage) {
        return new Response(success, success ? successMessage : failureMessage, null);
    }

    private Response success(String message, Object data) {
        return new Response(true, message, JsonUtil.toJson(data));
    }

    private List<FriendProfile> toFriendProfiles(List<User> friends) {
        List<FriendProfile> profiles = new ArrayList<>(friends.size());
        for (User friend : friends) {
            profiles.add(new FriendProfile(friend.getUserId(), friend.getName(), friend.getStatus()));
        }
        return profiles;
    }

    public static class FriendRequestData {
        private Integer requesterId;
        private Integer receiverId;
        private Integer userId;
        private Integer friendId;
        private String status;

        public Integer getRequesterId() {
            return requesterId;
        }

        public void setRequesterId(Integer requesterId) {
            this.requesterId = requesterId;
        }

        public Integer getReceiverId() {
            return receiverId;
        }

        public void setReceiverId(Integer receiverId) {
            this.receiverId = receiverId;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public Integer getFriendId() {
            return friendId;
        }

        public void setFriendId(Integer friendId) {
            this.friendId = friendId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class FriendProfile {
        private int userId;
        private String name;
        private int status;

        public FriendProfile() {
        }

        public FriendProfile(int userId, String name, int status) {
            this.userId = userId;
            this.name = name;
            this.status = status;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }
    }
}
