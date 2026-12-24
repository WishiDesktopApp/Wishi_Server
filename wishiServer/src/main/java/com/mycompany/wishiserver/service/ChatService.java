package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.ChatDAO;
import com.mycompany.wishiserver.model.ChatMessageData;
import com.mycompany.wishiserver.model.ChatRoomSummary;
import com.mycompany.wishiserver.model.ChatTargetsData;
import java.sql.SQLException;
import java.util.List;

/**
 * Business-layer facade delegating chat operations to ChatDAO.
 */
public class ChatService {

    private final ChatDAO chatDAO = new ChatDAO();

    public ChatRoomSummary openOrCreateDirectRoom(int userId, int friendId) throws SQLException {
        return chatDAO.openOrCreateDirectRoom(userId, friendId);
    }

    public ChatRoomSummary openOrJoinWishRoom(int userId, int wishId) throws SQLException {
        return chatDAO.openOrJoinWishRoom(userId, wishId);
    }

    public List<ChatRoomSummary> getUserRooms(int userId) throws SQLException {
        return chatDAO.getUserRooms(userId);
    }

    public int getUnreadChatsCount(int userId) throws SQLException {
        return chatDAO.getUnreadChatsCount(userId);
    }

    public List<ChatMessageData> getMessages(int roomId, int userId) throws SQLException {
        return chatDAO.getMessages(roomId, userId);
    }

    public ChatMessageData sendMessage(int roomId, int senderId, String content) throws SQLException {
        return chatDAO.sendMessage(roomId, senderId, content);
    }

    public void markRoomAsRead(int roomId, int userId) throws SQLException {
        chatDAO.markRoomAsRead(roomId, userId);
    }

    public List<Integer> getParticipantIds(int roomId) throws SQLException {
        return chatDAO.getParticipantIds(roomId);
    }

    public ChatTargetsData getAvailableTargets(int userId) throws SQLException {
        return chatDAO.getAvailableTargets(userId);
    }
}
