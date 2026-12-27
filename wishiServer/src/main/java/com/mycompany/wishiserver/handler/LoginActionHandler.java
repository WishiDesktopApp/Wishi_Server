package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.User;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.UserService;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;
import java.time.LocalDate;

public class LoginActionHandler {

    private final UserService userService = new UserService();
    private final Runnable onAuthChanged;
    private Integer loggedInUserId;

    public LoginActionHandler() {
        this(null);
    }

    public LoginActionHandler(Runnable onAuthChanged) {
        this.onAuthChanged = onAuthChanged;
    }
     public Integer getLoggedInUserId() {
        return loggedInUserId;
    }

    public Response login(Request request) {
        User credentials;
        try {
            credentials = parseAuthUser(request.getData(), 1);
        } catch (IllegalArgumentException ex) {
            return new Response(false, ex.getMessage(), null);
        }

        try {
            User user = userService.login(credentials.getName(), credentials.getPassword());
            if (user == null) {
                return new Response(false, "Invalid username or password.", null);
            }
            return completeAuth(user, "Login successful.");
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Login DB error: " + ex.getMessage());
            return new Response(false, "Database error while logging in.", null);
        }
    }

    public Response register(Request request) {
        User newUser;
        try {
            newUser = parseAuthUser(request.getData(), 8);
        } catch (IllegalArgumentException ex) {
            return new Response(false, ex.getMessage(), null);
        }

        try {
            User createdUser = userService.register(newUser);
            if (createdUser == null) {
                return new Response(false, "Username already exists.", null);
            }
            return completeAuth(createdUser, "Account created successfully.");
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Register DB error: " + ex.getMessage());
            return new Response(false, "Database error while creating account.", null);
        }
    }

    private User parseAuthUser(String dataJson, int minPasswordLength) {
        User user;
        try {
            user = JsonUtil.fromJson(dataJson, User.class);
        } catch (JsonbException ex) {
            throw new IllegalArgumentException("Invalid request payload.");
        }
        if (user == null
                || user.getName() == null
                || user.getName().isBlank()
                || user.getPassword() == null
                || user.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        if (user.getPassword().length() < minPasswordLength) {
            throw new IllegalArgumentException("Password must be at least " + minPasswordLength + " characters.");
        }
        user.setName(user.getName().trim());
        return user;
    }

    private Response completeAuth(User user, String message) {
        if (loggedInUserId != null && loggedInUserId != user.getUserId()) {
            userService.setOffline(loggedInUserId);
        }
        loggedInUserId = user.getUserId();
        if (onAuthChanged != null) {
            onAuthChanged.run();
        }
        return new Response(true, message, JsonUtil.toJson(user));
    }

    public Response updateProfile(int userId, Request request) {
        User profile;
        try {
            profile = JsonUtil.fromJson(request == null ? null : request.getData(), User.class);
        } catch (JsonbException ex) {
            return new Response(false, "Invalid profile data.", null);
        }

        if (profile == null || profile.getName() == null || profile.getName().isBlank()) {
            return new Response(false, "Display name cannot be empty.", null);
        }

        String trimmedName = profile.getName().trim();
        if (trimmedName.length() > 100) {
            return new Response(false, "Display name must be at most 100 characters.", null);
        }

        LocalDate birthDate = profile.getBirthDate();
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            return new Response(false, "Birth date cannot be in the future.", null);
        }

        try {
            User updatedUser = userService.updateProfile(userId, trimmedName, birthDate);
            if (updatedUser == null) {
                return new Response(false, "Username already exists.", null);
            }
            if (onAuthChanged != null) {
                onAuthChanged.run();
            }
            return new Response(true, "Profile updated successfully.", JsonUtil.toJson(updatedUser));
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Update profile DB error for user #" + userId + ": " + ex.getMessage());
            return new Response(false, "Database error while updating profile.", null);
        }
    }

    public void logout() {
        if (loggedInUserId != null) {
            userService.setOffline(loggedInUserId);
            loggedInUserId = null;
        }
    }
}
