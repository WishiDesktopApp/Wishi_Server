/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.Notification;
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
 *
 * @author mohme
 */
public class NotificationDAO {
    
     private static final String INSERT_NOTIFICATION = "INSERT INTO NOTIFICATION "
            + "(type, message, video_url, is_read, user_id, wish_id) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

         private static final String SELECT_BY_USER = "SELECT notification_id, type, message, video_url, "
            + "is_read, created_at, user_id, wish_id "
            + "FROM NOTIFICATION "
            + "WHERE user_id = ? "
            + "ORDER BY created_at DESC";

    private static final String COUNT_UNREAD = "SELECT COUNT(*) AS unread_count "
            + "FROM NOTIFICATION "
            + "WHERE user_id = ? AND is_read = 0";

    private static final String MARK_READ = "UPDATE NOTIFICATION "
            + "SET is_read = 1 "
            + "WHERE notification_id = ? AND user_id = ?";

    private static final String MARK_ALL_READ = "UPDATE NOTIFICATION "
            + "SET is_read = 1 "
            + "WHERE user_id = ? AND is_read = 0";

    public List<Notification> getNotificationsByUserId(int userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapNotification(rs));
                }
            }
        }
        return notifications;
    }

    public int getUnreadCount(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(COUNT_UNREAD)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("unread_count");
                }
            }
        }
        return 0;
    }

    public boolean markAsRead(int userId, int notificationId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(MARK_READ)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int markAllAsRead(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(MARK_ALL_READ)) {
            ps.setInt(1, userId);
            return ps.executeUpdate();
        }
    }

    private Notification mapNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getInt("notification_id"));
        notification.setType(rs.getString("type"));
        notification.setMessage(rs.getString("message"));
        notification.setVideoUrl(rs.getString("video_url"));
        notification.setIsRead(rs.getInt("is_read") == 1);

        Timestamp createdAt = rs.getTimestamp("created_at");
        notification.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());

        notification.setUserId(rs.getInt("user_id"));

        int wishId = rs.getInt("wish_id");
        notification.setWishId(rs.wasNull() ? null : wishId);
        return notification;
    }

    /** Saves one notification on the caller's transaction and returns it with its new id. */
    public Notification insertNotification(
            Connection con,
            int userId,
            Integer wishId,
            String type,
            String message) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(
                INSERT_NOTIFICATION, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, type);
            ps.setString(2, message);
            ps.setNull(3, Types.VARCHAR);
            ps.setInt(4, 0); // IS_READ is a SMALLINT
            ps.setInt(5, userId);

            if (wishId == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, wishId);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Failed to save notification.");
                }
                return new Notification(keys.getInt(1), type, message, null,
                        false, LocalDateTime.now(), userId, wishId);
            }
        }
    }

    public List<Notification> insertNotifications(
            Connection con,
            List<Integer> userIds,
            Integer wishId,
            String type,
            String message) throws SQLException {

        List<Notification> created = new ArrayList<>();
        if (userIds == null) {
            return created;
        }
        for (int userId : userIds) {
            created.add(insertNotification(con, userId, wishId, type, message));
        }
        return created;
    }

    
}
