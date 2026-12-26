package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.ChatMessageData;
import com.mycompany.wishiserver.model.ChatRequestData;
import com.mycompany.wishiserver.model.ChatRoomSummary;
import com.mycompany.wishiserver.model.ChatTargetsData;
import com.mycompany.wishiserver.network.Actions;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.PushManager;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.ChatService;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles all chat-related client requests and triggers real-time server pushes.
 */
public class ChatActionHandler {

    private final LoginActionHandler loginHandler;
    private final ChatService chatService;

    public ChatActionHandler(LoginActionHandler loginHandler) {
        this(loginHandler, new ChatService());
    }

    public ChatActionHandler(LoginActionHandler loginHandler, ChatService chatService) {
        this.loginHandler = loginHandler;
        this.chatService = chatService;
    }

    public Response handle(Request request) {
        Integer userId = loginHandler != null ? loginHandler.getLoggedInUserId() : null;
        if (userId == null) {
            return new Response(false, "Please login first.", null);
        }

        String action = request.getAction().trim().toUpperCase();
        ChatRequestData data;
        try {
            data = parseRequestData(request);
        } catch (JsonbException ex) {
            return new Response(false, "Invalid chat request data.", null);
        }

        try {
            switch (action) {
                case Actions.OPEN_DIRECT_CHAT:
                    if (data.getTargetUserId() <= 0) {
                        return new Response(false, "Target friend ID is required.", null);
                    }
                    ChatRoomSummary directRoom = chatService.openOrCreateDirectRoom(userId, data.getTargetUserId());
                    ServerLogger.log("DATABASE", "User #" + userId + " opened direct chat room #" + directRoom.getRoomId());
                    return new Response(true, "Direct chat ready.", JsonUtil.toJson(directRoom));

                case Actions.OPEN_WISH_CHAT:
                    if (data.getWishId() <= 0) {
                        return new Response(false, "Wish ID is required.", null);
                    }
                    ChatRoomSummary wishRoom = chatService.openOrJoinWishRoom(userId, data.getWishId());
                    ServerLogger.log("DATABASE", "User #" + userId + " opened secret wish chat room #" + wishRoom.getRoomId());
                    return new Response(true, "Secret wish chat ready.", JsonUtil.toJson(wishRoom));

                case Actions.GET_MY_CHAT_ROOMS:
                    List<ChatRoomSummary> rooms = chatService.getUserRooms(userId);
                    return new Response(true, "Chat rooms loaded.", JsonUtil.toJson(rooms));

                case Actions.GET_CHAT_MESSAGES:
                    if (data.getRoomId() <= 0) {
                        return new Response(false, "Room ID is required.", null);
                    }
                    List<ChatMessageData> messages = chatService.getMessages(data.getRoomId(), userId);
                    return new Response(true, "Messages loaded.", JsonUtil.toJson(messages));

                case Actions.SEND_CHAT_MESSAGE:
                    if (data.getRoomId() <= 0) {
                        return new Response(false, "Room ID is required.", null);
                    }
                    ChatMessageData sentMessage = chatService.sendMessage(
                            data.getRoomId(), userId, data.getContent());
                    ServerLogger.log("DATABASE",
                            "User #" + userId + " sent message #" + sentMessage.getMessageId()
                                    + " in room #" + sentMessage.getRoomId());

                    List<Integer> participantIds = chatService.getParticipantIds(sentMessage.getRoomId());
                    Response pushResponse = new Response(
                            Actions.NEW_CHAT_MESSAGE,
                            true,
                            "New chat message.",
                            JsonUtil.toJson(sentMessage));
                    PushManager.pushToUsers(participantIds, userId, pushResponse);

                    return new Response(true, "Message sent.", JsonUtil.toJson(sentMessage));

                case Actions.MARK_CHAT_READ:
                    if (data.getRoomId() <= 0) {
                        return new Response(false, "Room ID is required.", null);
                    }
                    chatService.markRoomAsRead(data.getRoomId(), userId);
                    return new Response(true, "Chat marked as read.", null);

                case Actions.GET_UNREAD_CHAT_COUNT:
                    int unreadCount = chatService.getUnreadChatsCount(userId);
                    return new Response(true, "Unread chat count loaded.", JsonUtil.toJson(unreadCount));

                case Actions.GET_CHAT_TARGETS:
                    ChatTargetsData targets = chatService.getAvailableTargets(userId);
                    return new Response(true, "Chat targets loaded.", JsonUtil.toJson(targets));

                default:
                    return new Response(false, "Unknown chat action: " + action, null);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return new Response(false, ex.getMessage(), null);
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Chat database error on " + action + ": " + ex.getMessage());
            return new Response(false, "Could not process chat request.", null);
        }
    }

    private ChatRequestData parseRequestData(Request request) {
        if (request == null || request.getData() == null || request.getData().isBlank()) {
            return new ChatRequestData();
        }
        ChatRequestData parsed = JsonUtil.fromJson(request.getData(), ChatRequestData.class);
        return parsed != null ? parsed : new ChatRequestData();
    }
}
