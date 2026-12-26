package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.dao.FriendshipDAO;
import com.mycompany.wishiserver.model.User;
import com.mycompany.wishiserver.network.Actions;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.PushManager;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.FriendService;
import com.mycompany.wishiserver.service.UserService;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FriendActionHandler {

    private final FriendService friendService = new FriendService();
    private final UserService userService = new UserService();

    public Response handle(Request request) {
        if (request == null || request.getData() == null) {
            return new Response(false, "Friendship request data is required.", null);
        }

        FriendRequestData data;
        try {
            data = parseRequestData(request.getData());
        } catch (JsonException | ArithmeticException ex) {
            ServerLogger.log("ERROR", "Invalid friendship request data: " + ex.getMessage());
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

                    boolean sent = friendService.sendFriendRequest(
                            data.requesterId,
                            data.receiverId);

                    if (sent) {
                        Response pushResponse = new Response(
                                Actions.FRIEND_REQUEST_RECEIVED,
                                true,
                                "You have received a new friend request.",
                                null);

                        PushManager.pushToUsers(
                                List.of(data.receiverId),
                                data.requesterId,
                                pushResponse);
                    }

                    return result(
                            sent,
                            "Friend request sent.",
                            "Could not send friend request.");
                            
                case Actions.GET_RECEIVED_REQUESTS:
                    Integer receiverId = data.userId != null ? data.userId : data.receiverId;
                    if (receiverId == null) {
                        return invalidFields();
                    }
                    return success("Received requests loaded.",
                            friendService.getReceivedRequests(receiverId));

                case Actions.GET_SENT_REQUESTS:
                    Integer requesterId = data.userId != null ? data.userId : data.requesterId;
                    if (requesterId == null) {
                        return invalidFields();
                    }
                    return success("Sent requests loaded.",
                            friendService.getSentRequests(requesterId));

                case Actions.UPDATE_REQUEST_STATUS:
                case Actions.ACCEPT_FRIEND_REQUEST:
                case Actions.DECLINE_FRIEND_REQUEST:
                    String status = requestStatus(request.getAction(), data.status);
                    if (!hasIds(data.requesterId, data.receiverId) || !isRequestStatus(status)) {
                        return invalidFields();
                    }

                    boolean updated = friendService.updateRequestStatus(
                            data.requesterId, data.receiverId, status);

                    if (updated
                            && FriendshipDAO.STATUS_ACCEPTED.equalsIgnoreCase(status)) {
                        Response pushResponse = new Response(
                                Actions.FRIEND_REQUEST_ACCEPTED,
                                true,
                                "Your friend request was accepted.",
                                null);

                        PushManager.pushToUsers(
                                List.of(data.requesterId),
                                data.receiverId,
                                pushResponse);
                    }

                    return result(updated,
                            "Friend request status updated.", "Friend request was not updated.");

                case Actions.GET_FRIENDS:
                    if (data.userId == null) {
                        return invalidFields();
                    }
                    return successJson("Friends loaded.",
                            friendProfilesJson(friendService.getFriends(data.userId)));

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

                    boolean removed = friendService.removeFriend(data.userId, data.friendId);

                    if (removed) {
                        Response pushResponse = new Response(
                                Actions.FRIEND_REMOVED,
                                true,
                                "A friend removed you.",
                                null);

                        PushManager.pushToUsers(
                                List.of(data.friendId),
                                data.userId,
                                pushResponse);
                    }

                    return result(removed,
                            "Friend removed.", "Accepted friendship was not found.");

                case Actions.SEARCH_USERS:
                    if (data.userId == null) {
                        return invalidFields();
                    }
                    return successJson("Users loaded.",
                            friendProfilesJson(searchUsers(data.userId, data.name)));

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

    private FriendRequestData parseRequestData(String json) {
        try (JsonReader reader = Json.createReader(new StringReader(json))) {
            JsonObject object = reader.readObject();
            FriendRequestData data = new FriendRequestData();
            data.requesterId = getInteger(object, "requesterId");
            data.receiverId = getInteger(object, "receiverId");
            data.userId = getInteger(object, "userId");
            data.friendId = getInteger(object, "friendId");
            data.status = getString(object, "status");
            data.name = getString(object, "name");
            return data;
        }
    }

    private List<User> searchUsers(int currentUserId, String name) throws SQLException {
        String query = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        List<User> matches = new ArrayList<>();
        for (User user : userService.loadUsers()) {
            if (user.getUserId() != currentUserId
                    && (query.isEmpty() || user.getName() != null
                            && user.getName().toLowerCase(Locale.ROOT).contains(query))) {
                matches.add(user);
            }
        }
        return matches;
    }

    private Integer getInteger(JsonObject object, String key) {
        JsonValue value = object.get(key);
        if (value == null || value.getValueType() == JsonValue.ValueType.NULL) {
            return null;
        }
        if (value.getValueType() != JsonValue.ValueType.NUMBER) {
            throw new JsonException("Expected numeric field: " + key);
        }
        return object.getJsonNumber(key).intValueExact();
    }

    private String getString(JsonObject object, String key) {
        JsonValue value = object.get(key);
        if (value == null || value.getValueType() == JsonValue.ValueType.NULL) {
            return null;
        }
        if (value.getValueType() != JsonValue.ValueType.STRING) {
            throw new JsonException("Expected string field: " + key);
        }
        return ((JsonString) value).getString();
    }

    private boolean isRequestStatus(String status) {
        if (status == null) {
            return false;
        }
        String normalizedStatus = status.trim().toUpperCase();
        return FriendshipDAO.STATUS_ACCEPTED.equals(normalizedStatus)
                || FriendshipDAO.STATUS_DECLINED.equals(normalizedStatus);
    }

    private String requestStatus(String action, String requestedStatus) {
        if (requestedStatus != null && !requestedStatus.isBlank()) {
            return requestedStatus;
        }
        if (Actions.ACCEPT_FRIEND_REQUEST.equalsIgnoreCase(action)) {
            return FriendshipDAO.STATUS_ACCEPTED;
        }
        if (Actions.DECLINE_FRIEND_REQUEST.equalsIgnoreCase(action)) {
            return FriendshipDAO.STATUS_DECLINED;
        }
        return null;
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

    private Response successJson(String message, String dataJson) {
        return new Response(true, message, dataJson);
    }

    private String friendProfilesJson(List<User> friends) {
        JsonArrayBuilder profiles = Json.createArrayBuilder();
        for (User friend : friends) {
            JsonObjectBuilder profile = Json.createObjectBuilder()
                    .add("userId", friend.getUserId())
                    .add("status", friend.getStatus());
            if (friend.getName() == null) {
                profile.addNull("name");
            } else {
                profile.add("name", friend.getName());
            }
            profiles.add(profile);
        }
        return profiles.build().toString();
    }

    public static class FriendRequestData {
        private Integer requesterId;
        private Integer receiverId;
        private Integer userId;
        private Integer friendId;
        private String status;
        private String name;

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

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
