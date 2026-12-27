/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.dao.UserDAO;
import com.mycompany.wishiserver.model.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 *
 * @author mohme
 */
public class UserService {
    
    private static final ExecutorService DB_EXECUTOR = 
            Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "user-db-thread");
        thread.setDaemon(true);
        return thread;
    });

    private final UserDAO userDAO = new UserDAO();

    public List<User> loadUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    /**
     
     * The returned future completes with the users, or fails with the SQLException.
     * 
     */
    public CompletableFuture<List<User>> loadUsersAsync() { // (run it background)
        return CompletableFuture.supplyAsync(() -> {
            try {
                return loadUsers();
            } catch (SQLException ex) {
                throw new CompletionException(ex);
            }
        }, DB_EXECUTOR);
    }
    
    public boolean deleteUser(int userId) throws SQLException {
        return userDAO.deleteUser(userId);
    }

    
    public CompletableFuture<Boolean> deleteUserAsync(int userId) { // (run it background)
        return CompletableFuture.supplyAsync(() -> {
            try {
                return deleteUser(userId);
            } catch (SQLException ex) {
                throw new CompletionException(ex);
            }
        }, DB_EXECUTOR);
    }

    public User login(String name, String password) throws SQLException {
        return userDAO.login(name, password);
    }

    public User register(User newUser) throws SQLException {
        return userDAO.register(newUser);
    }

    public User updateProfile(int userId, String name, LocalDate birthDate) throws SQLException {
        return userDAO.updateProfile(userId, name, birthDate);
    }

    public void setOffline(int userId) {
        try {
            userDAO.updateUserStatus(userId, User.STATUS_OFFLINE);
            ServerLogger.log("DB", "User #" + userId + " set offline.");
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to set user #" + userId + " offline: " + ex.getMessage());
        }
    }

    public void setAllOffline() {
        try {
            userDAO.setAllOffline();
        } catch (SQLException ex) {
            ServerLogger.log("ERROR", "Failed to reset users offline: " + ex.getMessage());
        }
    }
    
}
