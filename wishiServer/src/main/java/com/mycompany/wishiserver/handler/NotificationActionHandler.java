/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.NotificationService;
import java.sql.SQLException;

/**
 *
 * @author mohme
 */
public class NotificationActionHandler {
     private final NotificationService notificationService = new NotificationService();

    public Response getNotifications(int userId) {
        try {
            return new Response(true, "Notifications loaded.",
                    JsonUtil.toJson(notificationService.getUserNotifications(userId)));
        } catch (SQLException ex) {
            return failure("Could not load notifications.", ex);
        }
    }

    public Response getUnreadCount(int userId) {
        try {
            return new Response(true, "Unread notification count loaded.",
                    JsonUtil.toJson(notificationService.getUnreadCount(userId)));
        } catch (SQLException ex) {
            return failure("Could not count notifications.", ex);
        }
    }

    // The request data is the notification id as a plain number
    public Response markAsRead(int userId, Request request) {
        try {
            int notificationId = Integer.parseInt(String.valueOf(request.getData()).trim());
            boolean marked = notificationService.markAsRead(userId, notificationId);
            return new Response(marked, marked ? "Notification marked as read." : "Notification not found.", null);
        } catch (IllegalArgumentException ex) {
            return new Response(false, "Invalid notification.", null);
        } catch (SQLException ex) {
            return failure("Could not update the notification.", ex);
        }
    }

    public Response markAllAsRead(int userId) {
        try {
            notificationService.markAllAsRead(userId);
            return new Response(true, "All notifications marked as read.", null);
        } catch (SQLException ex) {
            return failure("Could not update notifications.", ex);
        }
    }

    private Response failure(String message, SQLException ex) {
        ServerLogger.log("ERROR", message + " " + ex.getMessage());
        return new Response(false, message, null);
    }

}
