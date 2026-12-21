/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.UserDAO;
import com.mycompany.wishiserver.model.User;
import java.sql.SQLException;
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
    
}
