package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.ChatMessageData;
import com.mycompany.wishiserver.model.ChatRoomSummary;
import com.mycompany.wishiserver.model.ChatTargetsData;
import com.mycompany.wishiserver.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC operations for private 1-to-1 friend chats and secret wish-item group chats.
 */
public class ChatDAO {

    public static final String ROOM_DIRECT = "DIRECT";
    public static final String ROOM_WISH_GROUP = "WISH_GROUP";
    // Secret wish chat stays hidden and locked until more than 2 distinct contributors chip in.
    private static final int MIN_SECRET_CHAT_CONTRIBUTORS = 3;
    private static final String ELIGIBLE_WISH_ROOM_SQL
            = "(r.wish_id IS NULL OR ("
            + "wl.user_id <> ? "
            + "AND (SELECT COUNT(DISTINCT co.contributor_id) "
            + "     FROM CONTRIBUTION co "
            + "     WHERE co.wish_id = r.wish_id AND co.contributor_id <> wl.user_id) >= ?"
            + "))";

    private static final Object MESSAGE_INSERT_LOCK = new Object();
    private static volatile boolean schemaChecked = false;

    private final FriendshipDAO friendshipDAO = new FriendshipDAO();

    public ChatRoomSummary openOrCreateDirectRoom(int userId, int friendId) throws SQLException {
        if (userId == friendId) {
            throw new IllegalArgumentException("You cannot open a private chat with yourself.");
        }

        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            if (!areFriends(con, userId, friendId)) {
                throw new IllegalStateException("Private chat is only available between accepted friends.");
            }

            Integer existingRoomId = findDirectRoomId(con, userId, friendId);
            if (existingRoomId != null) {
                return buildRoomSummary(con, existingRoomId, userId);
            }

            con.setAutoCommit(false);
            try {
                existingRoomId = findDirectRoomId(con, userId, friendId);
                if (existingRoomId == null) {
                    int roomId = insertChatRoom(con, ROOM_DIRECT, null);
                    insertParticipant(con, roomId, userId);
                    insertParticipant(con, roomId, friendId);
                    existingRoomId = roomId;
                }
                con.commit();
                return buildRoomSummary(con, existingRoomId, userId);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public ChatRoomSummary openOrJoinWishRoom(int userId, int wishId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            Integer ownerId = getWishOwnerId(con, wishId);
            if (ownerId == null) {
                throw new IllegalArgumentException("Wish not found.");
            }
            if (ownerId == userId) {
                throw new IllegalStateException("The wish owner cannot access this secret chat.");
            }
            if (!hasContribution(con, wishId, userId)) {
                throw new IllegalStateException("You must contribute to this wish before joining its secret chat.");
            }
            if (getDistinctContributorCount(con, wishId, ownerId) < MIN_SECRET_CHAT_CONTRIBUTORS) {
                throw new IllegalStateException(
                        "Secret chat unlocks only when more than 2 different users contribute to this wish.");
            }

            con.setAutoCommit(false);
            try {
                Integer roomId = findWishRoomId(con, wishId);
                if (roomId == null) {
                    try {
                        roomId = insertChatRoom(con, ROOM_WISH_GROUP, wishId);
                    } catch (SQLException ex) {
                        if ("23505".equals(ex.getSQLState())) {
                            roomId = findWishRoomId(con, wishId);
                        } else {
                            throw ex;
                        }
                    }
                }
                if (roomId == null) {
                    throw new SQLException("Failed to create secret wish chat room.");
                }

                syncContributorsIntoRoom(con, roomId, wishId, ownerId);
                con.commit();
                return buildRoomSummary(con, roomId, userId);
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<ChatRoomSummary> getUserRooms(int userId) throws SQLException {
        List<ChatRoomSummary> rooms = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            syncWishParticipantsForUser(con, userId);

            String sql = "SELECT r.room_id, "
                    + "COALESCE((SELECT MAX(m.sent_at) FROM MESSAGE m WHERE m.room_id = r.room_id), r.created_at) AS last_activity "
                    + "FROM CHAT_PARTICIPANT cp "
                    + "JOIN CHAT_ROOM r ON r.room_id = cp.room_id "
                    + "LEFT JOIN WISH w ON w.wish_id = r.wish_id "
                    + "LEFT JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                    + "WHERE cp.user_id = ? "
                    + "AND " + ELIGIBLE_WISH_ROOM_SQL + " "
                    + "ORDER BY last_activity DESC";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, userId);
                ps.setInt(3, MIN_SECRET_CHAT_CONTRIBUTORS);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ChatRoomSummary summary = buildRoomSummary(con, rs.getInt("room_id"), userId);
                        if (summary != null) {
                            rooms.add(summary);
                        }
                    }
                }
            }
        }
        return rooms;
    }

    public int getUnreadChatsCount(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            syncWishParticipantsForUser(con, userId);

            String sql = "SELECT COUNT(DISTINCT cp.room_id) "
                    + "FROM CHAT_PARTICIPANT cp "
                    + "JOIN CHAT_ROOM r ON r.room_id = cp.room_id "
                    + "LEFT JOIN WISH w ON w.wish_id = r.wish_id "
                    + "LEFT JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                    + "WHERE cp.user_id = ? "
                    + "AND " + ELIGIBLE_WISH_ROOM_SQL + " "
                    + "AND EXISTS ("
                    + "    SELECT 1 FROM MESSAGE m "
                    + "    WHERE m.room_id = cp.room_id "
                    + "      AND m.message_id > cp.last_read_message_id "
                    + "      AND m.sender_id <> cp.user_id"
                    + ")";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, userId);
                ps.setInt(3, MIN_SECRET_CHAT_CONTRIBUTORS);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }

    public List<ChatMessageData> getMessages(int roomId, int userId) throws SQLException {
        List<ChatMessageData> messages = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            requireRoomAccess(con, roomId, userId, false);

            String sql = "SELECT m.room_id, m.message_id, m.sender_id, u.name AS sender_name, m.content, m.sent_at "
                    + "FROM MESSAGE m "
                    + "JOIN USERS u ON u.user_id = m.sender_id "
                    + "WHERE m.room_id = ? "
                    + "ORDER BY m.message_id ASC";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, roomId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        messages.add(mapMessage(rs));
                    }
                }
            }

            markRoomAsRead(con, roomId, userId);
        }
        return messages;
    }

    public ChatMessageData sendMessage(int roomId, int senderId, String content) throws SQLException {
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (trimmed.length() > 2000) {
            trimmed = trimmed.substring(0, 2000);
        }

        synchronized (MESSAGE_INSERT_LOCK) {
            try (Connection con = DBConnection.getConnection()) {
                ensureLastReadColumn(con);
                requireRoomAccess(con, roomId, senderId, true);

                con.setAutoCommit(false);
                try {
                    int nextMessageId = getNextMessageId(con, roomId);

                    String insertSql = "INSERT INTO MESSAGE (room_id, message_id, content, sender_id) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                        ps.setInt(1, roomId);
                        ps.setInt(2, nextMessageId);
                        ps.setString(3, trimmed);
                        ps.setInt(4, senderId);
                        ps.executeUpdate();
                    }

                    updateLastReadMessageId(con, roomId, senderId, nextMessageId);
                    con.commit();

                    return findMessageById(con, roomId, nextMessageId);
                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
            }
        }
    }

    public void markRoomAsRead(int roomId, int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            requireRoomAccess(con, roomId, userId, false);
            markRoomAsRead(con, roomId, userId);
        }
    }

    public List<Integer> getParticipantIds(int roomId) throws SQLException {
        List<Integer> userIds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            String sql = "SELECT cp.user_id "
                    + "FROM CHAT_PARTICIPANT cp "
                    + "JOIN CHAT_ROOM r ON r.room_id = cp.room_id "
                    + "LEFT JOIN WISH w ON w.wish_id = r.wish_id "
                    + "LEFT JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                    + "WHERE cp.room_id = ? "
                    + "AND (r.wish_id IS NULL OR ("
                    + "    wl.user_id <> cp.user_id "
                    + "    AND (SELECT COUNT(DISTINCT co.contributor_id) "
                    + "         FROM CONTRIBUTION co "
                    + "         WHERE co.wish_id = r.wish_id AND co.contributor_id <> wl.user_id) >= ?"
                    + "))";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, roomId);
                ps.setInt(2, MIN_SECRET_CHAT_CONTRIBUTORS);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        userIds.add(rs.getInt("user_id"));
                    }
                }
            }
        }
        return userIds;
    }

    public ChatTargetsData getAvailableTargets(int userId) throws SQLException {
        List<User> friends = friendshipDAO.getFriends(userId);
        List<ChatRoomSummary> contributedWishes = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {
            ensureLastReadColumn(con);
            String sql = "SELECT DISTINCT w.wish_id, i.name AS item_name, owner.name AS owner_name, r.room_id "
                    + "FROM CONTRIBUTION co "
                    + "JOIN WISH w ON w.wish_id = co.wish_id "
                    + "JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                    + "JOIN USERS owner ON owner.user_id = wl.user_id "
                    + "JOIN ITEM i ON i.item_id = w.item_id "
                    + "LEFT JOIN CHAT_ROOM r ON r.wish_id = w.wish_id "
                    + "WHERE co.contributor_id = ? AND wl.user_id <> ? "
                    + "AND (SELECT COUNT(DISTINCT co2.contributor_id) "
                    + "     FROM CONTRIBUTION co2 "
                    + "     WHERE co2.wish_id = w.wish_id AND co2.contributor_id <> wl.user_id) >= ? "
                    + "ORDER BY owner.name, i.name";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, userId);
                ps.setInt(3, MIN_SECRET_CHAT_CONTRIBUTORS);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int existingRoomId = rs.getObject("room_id") != null ? rs.getInt("room_id") : 0;
                        contributedWishes.add(new ChatRoomSummary(
                                existingRoomId,
                                ROOM_WISH_GROUP,
                                rs.getInt("wish_id"),
                                rs.getString("item_name"),
                                rs.getString("owner_name"),
                                null,
                                "",
                                0
                        ));
                    }
                }
            }
        }

        return new ChatTargetsData(friends, contributedWishes);
    }

    private static synchronized void ensureLastReadColumn(Connection con) throws SQLException {
        if (schemaChecked) {
            return;
        }
        try (ResultSet rs = con.getMetaData().getColumns(null, null, "CHAT_PARTICIPANT", "LAST_READ_MESSAGE_ID")) {
            if (!rs.next()) {
                try (Statement st = con.createStatement()) {
                    st.executeUpdate("ALTER TABLE CHAT_PARTICIPANT ADD COLUMN last_read_message_id INT DEFAULT 0 NOT NULL");
                }
            }
        }
        schemaChecked = true;
    }

    private boolean areFriends(Connection con, int userA, int userB) throws SQLException {
        String sql = "SELECT 1 FROM FRIENDSHIP "
                + "WHERE status = ? "
                + "AND ((requester_id = ? AND receiver_id = ?) OR (requester_id = ? AND receiver_id = ?))";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, FriendshipDAO.STATUS_ACCEPTED);
            ps.setInt(2, userA);
            ps.setInt(3, userB);
            ps.setInt(4, userB);
            ps.setInt(5, userA);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Integer findDirectRoomId(Connection con, int userA, int userB) throws SQLException {
        String sql = "SELECT r.room_id "
                + "FROM CHAT_ROOM r "
                + "JOIN CHAT_PARTICIPANT cp1 ON cp1.room_id = r.room_id AND cp1.user_id = ? "
                + "JOIN CHAT_PARTICIPANT cp2 ON cp2.room_id = r.room_id AND cp2.user_id = ? "
                + "WHERE r.room_type = ? AND r.wish_id IS NULL";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userA);
            ps.setInt(2, userB);
            ps.setString(3, ROOM_DIRECT);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("room_id") : null;
            }
        }
    }

    private Integer findWishRoomId(Connection con, int wishId) throws SQLException {
        String sql = "SELECT room_id FROM CHAT_ROOM WHERE wish_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("room_id") : null;
            }
        }
    }

    private int insertChatRoom(Connection con, String roomType, Integer wishId) throws SQLException {
        String sql = "INSERT INTO CHAT_ROOM (room_type, wish_id) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, roomType);
            if (wishId == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, wishId);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to obtain generated room_id.");
    }

    private void insertParticipant(Connection con, int roomId, int userId) throws SQLException {
        String sql = "INSERT INTO CHAT_PARTICIPANT (room_id, user_id, last_read_message_id) VALUES (?, ?, 0)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private boolean isParticipant(Connection con, int roomId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM CHAT_PARTICIPANT WHERE room_id = ? AND user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Integer getWishOwnerId(Connection con, int wishId) throws SQLException {
        String sql = "SELECT wl.user_id "
                + "FROM WISH w "
                + "JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                + "WHERE w.wish_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : null;
            }
        }
    }

    private int getDistinctContributorCount(Connection con, int wishId, int ownerId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT contributor_id) FROM CONTRIBUTION WHERE wish_id = ? AND contributor_id <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            ps.setInt(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private boolean hasContribution(Connection con, int wishId, int userId) throws SQLException {
        String sql = "SELECT 1 FROM CONTRIBUTION WHERE wish_id = ? AND contributor_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void syncContributorsIntoRoom(Connection con, int roomId, int wishId, int ownerId) throws SQLException {
        List<Integer> contributorIds = new ArrayList<>();
        String sql = "SELECT DISTINCT contributor_id FROM CONTRIBUTION WHERE wish_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contributorIds.add(rs.getInt("contributor_id"));
                }
            }
        }
        for (Integer contributorId : contributorIds) {
            if (contributorId != ownerId && !isParticipant(con, roomId, contributorId)) {
                insertParticipant(con, roomId, contributorId);
            }
        }
    }

    private void syncWishParticipantsForUser(Connection con, int userId) throws SQLException {
        List<Integer> missingRoomIds = new ArrayList<>();
        String sql = "SELECT DISTINCT r.room_id "
                + "FROM CHAT_ROOM r "
                + "JOIN CONTRIBUTION co ON co.wish_id = r.wish_id AND co.contributor_id = ? "
                + "JOIN WISH w ON w.wish_id = r.wish_id "
                + "JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                + "WHERE r.room_type = ? "
                + "AND wl.user_id <> ? "
                + "AND (SELECT COUNT(DISTINCT co2.contributor_id) "
                + "     FROM CONTRIBUTION co2 "
                + "     WHERE co2.wish_id = r.wish_id AND co2.contributor_id <> wl.user_id) >= ? "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM CHAT_PARTICIPANT cp "
                + "    WHERE cp.room_id = r.room_id AND cp.user_id = ?"
                + ")";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, ROOM_WISH_GROUP);
            ps.setInt(3, userId);
            ps.setInt(4, MIN_SECRET_CHAT_CONTRIBUTORS);
            ps.setInt(5, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    missingRoomIds.add(rs.getInt("room_id"));
                }
            }
        }
        for (Integer roomId : missingRoomIds) {
            insertParticipant(con, roomId, userId);
        }
    }

    private void requireRoomAccess(Connection con, int roomId, int userId, boolean enforceActiveRelation)
            throws SQLException {
        String roomSql = "SELECT room_type, wish_id FROM CHAT_ROOM WHERE room_id = ?";
        String roomType;
        Integer wishId;
        try (PreparedStatement ps = con.prepareStatement(roomSql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Chat room not found.");
                }
                roomType = rs.getString("room_type");
                wishId = rs.getObject("wish_id") != null ? rs.getInt("wish_id") : null;
            }
        }

        if (!isParticipant(con, roomId, userId)) {
            throw new IllegalStateException("You are not a participant in this chat room.");
        }

        if (ROOM_WISH_GROUP.equals(roomType) && wishId != null) {
            Integer ownerId = getWishOwnerId(con, wishId);
            if (ownerId != null && ownerId == userId) {
                throw new IllegalStateException("The wish owner cannot access this secret chat.");
            }
            int effectiveOwnerId = ownerId != null ? ownerId : -1;
            if (getDistinctContributorCount(con, wishId, effectiveOwnerId) < MIN_SECRET_CHAT_CONTRIBUTORS) {
                throw new IllegalStateException(
                        "Secret chat unlocks only when more than 2 different users contribute to this wish.");
            }
            if (enforceActiveRelation && !hasContribution(con, wishId, userId)) {
                throw new IllegalStateException("Only contributors can send messages in this secret chat.");
            }
        } else if (ROOM_DIRECT.equals(roomType) && enforceActiveRelation) {
            Integer otherUserId = findOtherParticipantId(con, roomId, userId);
            if (otherUserId == null || !areFriends(con, userId, otherUserId)) {
                throw new IllegalStateException("You can only message accepted friends in a private chat.");
            }
        }
    }

    private Integer findOtherParticipantId(Connection con, int roomId, int userId) throws SQLException {
        String sql = "SELECT user_id FROM CHAT_PARTICIPANT WHERE room_id = ? AND user_id <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("user_id") : null;
            }
        }
    }

    private ChatRoomSummary buildRoomSummary(Connection con, int roomId, int viewerUserId) throws SQLException {
        String sql = "SELECT r.room_id, r.room_type, r.wish_id, cp.last_read_message_id, "
                + "i.name AS item_name, owner.name AS owner_name "
                + "FROM CHAT_ROOM r "
                + "JOIN CHAT_PARTICIPANT cp ON cp.room_id = r.room_id AND cp.user_id = ? "
                + "LEFT JOIN WISH w ON w.wish_id = r.wish_id "
                + "LEFT JOIN WISH_LIST wl ON wl.wish_list_id = w.wish_list_id "
                + "LEFT JOIN USERS owner ON owner.user_id = wl.user_id "
                + "LEFT JOIN ITEM i ON i.item_id = w.item_id "
                + "WHERE r.room_id = ?";

        String roomType;
        Integer wishId;
        int lastReadMessageId;
        String itemName;
        String ownerName;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, viewerUserId);
            ps.setInt(2, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                roomType = rs.getString("room_type");
                wishId = rs.getObject("wish_id") != null ? rs.getInt("wish_id") : null;
                lastReadMessageId = rs.getInt("last_read_message_id");
                itemName = rs.getString("item_name");
                ownerName = rs.getString("owner_name");
            }
        }

        List<String> participantNames = getParticipantNames(con, roomId);
        String participantsText = String.join(", ", participantNames);
        String title = ROOM_DIRECT.equals(roomType)
                ? getDirectRoomTitle(con, roomId, viewerUserId)
                : (itemName != null ? itemName : "Secret Wish Chat");
        String lastMessage = getLatestMessageContent(con, roomId);
        int unreadCount = countUnreadMessages(con, roomId, viewerUserId, lastReadMessageId);

        return new ChatRoomSummary(
                roomId,
                roomType,
                wishId,
                title,
                ROOM_DIRECT.equals(roomType) ? null : ownerName,
                participantsText,
                lastMessage,
                unreadCount
        );
    }

    private List<String> getParticipantNames(Connection con, int roomId) throws SQLException {
        List<String> names = new ArrayList<>();
        String sql = "SELECT u.name "
                + "FROM CHAT_PARTICIPANT cp "
                + "JOIN USERS u ON u.user_id = cp.user_id "
                + "WHERE cp.room_id = ? "
                + "ORDER BY u.name";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("name"));
                }
            }
        }
        return names;
    }

    private String getDirectRoomTitle(Connection con, int roomId, int viewerUserId) throws SQLException {
        String sql = "SELECT u.name "
                + "FROM CHAT_PARTICIPANT cp "
                + "JOIN USERS u ON u.user_id = cp.user_id "
                + "WHERE cp.room_id = ? AND cp.user_id <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, viewerUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("name") : "Private Chat";
            }
        }
    }

    private String getLatestMessageContent(Connection con, int roomId) throws SQLException {
        String sql = "SELECT content FROM MESSAGE WHERE room_id = ? ORDER BY message_id DESC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setMaxRows(1);
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("content") : "";
            }
        }
    }

    private int countUnreadMessages(Connection con, int roomId, int viewerUserId, int lastReadMessageId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM MESSAGE "
                + "WHERE room_id = ? AND message_id > ? AND sender_id <> ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, lastReadMessageId);
            ps.setInt(3, viewerUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int getNextMessageId(Connection con, int roomId) throws SQLException {
        String sql = "SELECT COALESCE(MAX(message_id), 0) + 1 FROM MESSAGE WHERE room_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        }
    }

    private void markRoomAsRead(Connection con, int roomId, int userId) throws SQLException {
        String maxSql = "SELECT COALESCE(MAX(message_id), 0) FROM MESSAGE WHERE room_id = ?";
        int maxMessageId = 0;
        try (PreparedStatement ps = con.prepareStatement(maxSql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maxMessageId = rs.getInt(1);
                }
            }
        }
        if (maxMessageId > 0) {
            updateLastReadMessageId(con, roomId, userId, maxMessageId);
        }
    }

    private void updateLastReadMessageId(Connection con, int roomId, int userId, int messageId) throws SQLException {
        String sql = "UPDATE CHAT_PARTICIPANT "
                + "SET last_read_message_id = ? "
                + "WHERE room_id = ? AND user_id = ? AND last_read_message_id < ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, messageId);
            ps.setInt(2, roomId);
            ps.setInt(3, userId);
            ps.setInt(4, messageId);
            ps.executeUpdate();
        }
    }

    private ChatMessageData findMessageById(Connection con, int roomId, int messageId) throws SQLException {
        String sql = "SELECT m.room_id, m.message_id, m.sender_id, u.name AS sender_name, m.content, m.sent_at "
                + "FROM MESSAGE m "
                + "JOIN USERS u ON u.user_id = m.sender_id "
                + "WHERE m.room_id = ? AND m.message_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, messageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMessage(rs);
                }
            }
        }
        throw new SQLException("Inserted message could not be loaded.");
    }

    private ChatMessageData mapMessage(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("sent_at");
        LocalDateTime sentAt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new ChatMessageData(
                rs.getInt("room_id"),
                rs.getInt("message_id"),
                rs.getInt("sender_id"),
                rs.getString("sender_name"),
                rs.getString("content"),
                sentAt
        );
    }
}
