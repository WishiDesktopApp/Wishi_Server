package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.Friendship;
import com.mycompany.wishiserver.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class FriendshipDAO {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_DECLINED = "DECLINED";

    private static final String INSERT_REQUEST = "INSERT INTO FRIENDSHIP (requester_id, receiver_id, status) VALUES (?, ?, ?)";

    private static final String SELECT_RECEIVED_REQUESTS = "SELECT f.requester_id, f.receiver_id, requester_user.name AS requester_name, "
            + "receiver_user.name AS receiver_name, f.status, f.requested_at "
            + "FROM FRIENDSHIP f "
            + "JOIN USERS requester_user ON requester_user.user_id = f.requester_id "
            + "JOIN USERS receiver_user ON receiver_user.user_id = f.receiver_id "
            + "WHERE f.receiver_id = ? AND f.status = 'PENDING' "
            + "ORDER BY f.requested_at DESC";

    private static final String SELECT_SENT_REQUESTS = "SELECT f.requester_id, f.receiver_id, requester_user.name AS requester_name, "
            + "receiver_user.name AS receiver_name, f.status, f.requested_at "
            + "FROM FRIENDSHIP f "
            + "JOIN USERS requester_user ON requester_user.user_id = f.requester_id "
            + "JOIN USERS receiver_user ON receiver_user.user_id = f.receiver_id "
            + "WHERE f.requester_id = ? AND f.status = 'PENDING' "
            + "ORDER BY f.requested_at DESC";

    private static final String UPDATE_REQUEST_STATUS = "UPDATE FRIENDSHIP SET status = ? "
            + "WHERE requester_id = ? AND receiver_id = ?";

    private static final String SELECT_FRIENDS = "SELECT u.user_id, u.name, u.password, u.birth_date, u.status "
            + "FROM FRIENDSHIP f "
            + "JOIN USERS u ON u.user_id = "
            + "CASE WHEN f.requester_id = ? THEN f.receiver_id ELSE f.requester_id END "
            + "WHERE (f.requester_id = ? OR f.receiver_id = ?) "
            + "AND f.status = 'ACCEPTED' "
            + "ORDER BY u.name";

    private static final String CHECK_EXISTING_REQUEST = "SELECT 1 FROM FRIENDSHIP "
            + "WHERE ((requester_id = ? AND receiver_id = ?) "
            + "OR (requester_id = ? AND receiver_id = ?)) "
            + "AND status IN ('PENDING', 'ACCEPTED')";

    private static final String REMOVE_FRIEND = "DELETE FROM FRIENDSHIP "
            + "WHERE status = 'ACCEPTED' "
            + "AND ((requester_id = ? AND receiver_id = ?) "
            + "OR (requester_id = ? AND receiver_id = ?))";

    private static final String CHECK_ACCEPTED_FRIENDSHIP = "SELECT 1 FROM FRIENDSHIP "
            + "WHERE status = 'ACCEPTED' "
            + "AND ((requester_id = ? AND receiver_id = ?) "
            + "OR (requester_id = ? AND receiver_id = ?))";

    public boolean sendFriendRequest(int requesterId, int receiverId) throws SQLException {

        if (requesterId == receiverId) {
            return false;
        }

        if (checkExistingRequest(requesterId, receiverId)) {
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            // Check if a previous declined request exists
            String updateSql = "UPDATE FRIENDSHIP SET status = ? "
                    + "WHERE requester_id = ? AND receiver_id = ? "
                    + "AND status = 'DECLINED'";

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setString(1, STATUS_PENDING);
                ps.setInt(2, requesterId);
                ps.setInt(3, receiverId);

                if (ps.executeUpdate() > 0) {
                    return true;
                }
            }

            // No previous request in this direction, insert a new one
            try (PreparedStatement ps = con.prepareStatement(INSERT_REQUEST)) {
                ps.setInt(1, requesterId);
                ps.setInt(2, receiverId);
                ps.setString(3, STATUS_PENDING);

                return ps.executeUpdate() > 0;
            }
        }
    }

    public List<Friendship> getReceivedRequests(int userId) throws SQLException {
        List<Friendship> requests = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_RECEIVED_REQUESTS)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapFriendship(rs));
                }
            }
        }
        return requests;
    }

    public List<Friendship> getSentRequests(int userId) throws SQLException {
        List<Friendship> requests = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_SENT_REQUESTS)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapFriendship(rs));
                }
            }
        }
        return requests;
    }

    public boolean updateRequestStatus(int requesterId, int receiverId, String status)
            throws SQLException {
        if (status == null) {
            return false;
        }

        String normalizedStatus = status.trim().toUpperCase();
        if (!STATUS_ACCEPTED.equals(normalizedStatus)
                && !STATUS_DECLINED.equals(normalizedStatus)
                && !STATUS_PENDING.equals(normalizedStatus)) {
            return false;
        }

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_REQUEST_STATUS)) {
            ps.setString(1, normalizedStatus);
            ps.setInt(2, requesterId);
            ps.setInt(3, receiverId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<User> getFriends(int userId) throws SQLException {
        List<User> friends = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_FRIENDS)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    friends.add(mapUser(rs));
                }
            }
        }
        return friends;
    }

    public boolean checkExistingRequest(int requesterId, int receiverId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(CHECK_EXISTING_REQUEST)) {
            ps.setInt(1, requesterId);
            ps.setInt(2, receiverId);
            ps.setInt(3, receiverId);
            ps.setInt(4, requesterId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean removeFriend(int userId, int friendId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(REMOVE_FRIEND)) {
            ps.setInt(1, userId);
            ps.setInt(2, friendId);
            ps.setInt(3, friendId);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean areFriends(int firstUserId, int secondUserId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(CHECK_ACCEPTED_FRIENDSHIP)) {
            ps.setInt(1, firstUserId);
            ps.setInt(2, secondUserId);
            ps.setInt(3, secondUserId);
            ps.setInt(4, firstUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Friendship mapFriendship(ResultSet rs) throws SQLException {
        Friendship friendship = new Friendship();
        friendship.setRequesterId(rs.getInt("requester_id"));
        friendship.setReceiverId(rs.getInt("receiver_id"));
        friendship.setRequesterName(rs.getString("requester_name"));
        friendship.setReceiverName(rs.getString("receiver_name"));
        friendship.setStatus(rs.getString("status"));

        Timestamp requestedAt = rs.getTimestamp("requested_at");
        if (requestedAt != null) {
            friendship.setRequestedAt(requestedAt.toLocalDateTime());
        }
        return friendship;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setPassword(rs.getString("password"));

        java.sql.Date birthDate = rs.getDate("birth_date");
        if (birthDate != null) {
            user.setBirthDate(birthDate.toLocalDate());
        }
        user.setStatus(rs.getInt("status"));
        return user;
    }

    public boolean areAcceptedFriends(int userId1, int userId2)
            throws SQLException {

        String sql = "SELECT COUNT(*) "
                + "FROM FRIENDSHIP "
                + "WHERE status = 'ACCEPTED' "
                + "AND ((requester_id = ? AND receiver_id = ?) "
                + "OR (requester_id = ? AND receiver_id = ?))";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId1);
            ps.setInt(2, userId2);
            ps.setInt(3, userId2);
            ps.setInt(4, userId1);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
