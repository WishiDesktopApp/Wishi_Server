/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.network;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.Notification;
import java.util.List;

/**
 *
 * @author mohme
 */
public class NotificationPusher {
    
     // nobody is skipped
    private static final int EXCLUDE_NOBODY = 0;

    private NotificationPusher() {
    }

    public static void push(List<Notification> notifications) {
        for (Notification notification : notifications) {
            try {
                Response response = new Response(
                        Actions.NEW_NOTIFICATION,
                        true,
                        "New notification.",
                        JsonUtil.toJson(notification));
                PushManager.pushToUsers(List.of(notification.getUserId()), EXCLUDE_NOBODY, response);
                ServerLogger.log("SERVER", "Notification #" + notification.getNotificationId()
                        + " (" + notification.getType() + ") for user #" + notification.getUserId());
            } catch (RuntimeException ex) {
                // the contribution is already saved, a failed push must not fail it
                ServerLogger.log("ERROR", "Failed to push notification #"
                        + notification.getNotificationId() + ": " + ex.getMessage());
            }
        }
    }
    
    
}
