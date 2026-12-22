package com.mycompany.wishiserver.service;

import com.mycompany.wishiserver.dao.FriendshipDAO;
import com.mycompany.wishiserver.model.Friendship;
import com.mycompany.wishiserver.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FriendService {

    private static final ExecutorService DB_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "friend-db-thread");
                thread.setDaemon(true);
                return thread;
            });

    private final FriendshipDAO friendshipDAO = new FriendshipDAO();

    public boolean sendFriendRequest(int requesterId, int receiverId) throws SQLException {
        return friendshipDAO.sendFriendRequest(requesterId, receiverId);
    }

    public CompletableFuture<Boolean> sendFriendRequestAsync(int requesterId, int receiverId) {
        return supplyAsync(() -> sendFriendRequest(requesterId, receiverId));
    }

    public List<Friendship> getReceivedRequests(int userId) throws SQLException {
        return friendshipDAO.getReceivedRequests(userId);
    }

    public CompletableFuture<List<Friendship>> getReceivedRequestsAsync(int userId) {
        return supplyAsync(() -> getReceivedRequests(userId));
    }

    public List<Friendship> getSentRequests(int userId) throws SQLException {
        return friendshipDAO.getSentRequests(userId);
    }

    public CompletableFuture<List<Friendship>> getSentRequestsAsync(int userId) {
        return supplyAsync(() -> getSentRequests(userId));
    }

    public boolean updateRequestStatus(int requesterId, int receiverId, String status)
            throws SQLException {
        return friendshipDAO.updateRequestStatus(requesterId, receiverId, status);
    }

    public CompletableFuture<Boolean> updateRequestStatusAsync(
            int requesterId, int receiverId, String status) {
        return supplyAsync(() -> updateRequestStatus(requesterId, receiverId, status));
    }

    public List<User> getFriends(int userId) throws SQLException {
        return friendshipDAO.getFriends(userId);
    }

    public CompletableFuture<List<User>> getFriendsAsync(int userId) {
        return supplyAsync(() -> getFriends(userId));
    }

    public boolean checkExistingRequest(int requesterId, int receiverId) throws SQLException {
        return friendshipDAO.checkExistingRequest(requesterId, receiverId);
    }

    public CompletableFuture<Boolean> checkExistingRequestAsync(
            int requesterId, int receiverId) {
        return supplyAsync(() -> checkExistingRequest(requesterId, receiverId));
    }

    public boolean removeFriend(int userId, int friendId) throws SQLException {
        return friendshipDAO.removeFriend(userId, friendId);
    }

    public CompletableFuture<Boolean> removeFriendAsync(int userId, int friendId) {
        return supplyAsync(() -> removeFriend(userId, friendId));
    }

    private <T> CompletableFuture<T> supplyAsync(DbOperation<T> operation) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return operation.run();
            } catch (SQLException ex) {
                throw new CompletionException(ex);
            }
        }, DB_EXECUTOR);
    }

    @FunctionalInterface
    private interface DbOperation<T> {
        T run() throws SQLException;
    }
}
