/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.NotificationDAO;
import com.mycompany.wishiserver.model.Notification;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author mohme
 */
public class NotificationService {
    
    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
    }

    public List<Notification> getUserNotifications(int userId) throws SQLException {
        validateUserId(userId);
        return notificationDAO.getNotificationsByUserId(userId);
    }

    public int getUnreadCount(int userId) throws SQLException {
        validateUserId(userId);
        return notificationDAO.getUnreadCount(userId);
    }

    public boolean markAsRead(int userId, int notificationId) throws SQLException {
        validateUserId(userId);
        if (notificationId <= 0) {
            throw new IllegalArgumentException("Invalid notification ID.");
        }
        return notificationDAO.markAsRead(userId, notificationId);
    }

    public int markAllAsRead(int userId) throws SQLException {
        validateUserId(userId);
        return notificationDAO.markAllAsRead(userId);
    }

    private void validateUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }
    
}
