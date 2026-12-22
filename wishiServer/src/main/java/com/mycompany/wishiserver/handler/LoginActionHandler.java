package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.User;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.UserService;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;

public class LoginActionHandler {

    private final UserService userService = new UserService();
    private Integer loggedInUserId;

    public Response login(Request request) {
        User credentials;
        try {
            credentials = JsonUtil.fromJson(request.getData(), User.class);
        } catch (JsonbException ex) {
            return new Response(false, "Invalid login payload.", null);
        }

        if (credentials == null
                || credentials.getName() == null
                || credentials.getName().isBlank()
                || credentials.getPassword() == null
                || credentials.getPassword().isEmpty()) {
            return new Response(false, "Username and password are required.", null);
        }

        try {
            User user = userService.login(
                    credentials.getName().trim(),
                    credentials.getPassword());
            if (user == null) {
                return new Response(false, "Invalid username or password.", null);
            }
            loggedInUserId = user.getUserId();
            return new Response(true, "Login successful.", JsonUtil.toJson(user));
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Login DB error: " + ex.getMessage());
            return new Response(false, "Database error while logging in.", null);
        }
    }

    public void logout() {
        if (loggedInUserId != null) {
            userService.setOffline(loggedInUserId);
            loggedInUserId = null;
        }
    }
}
