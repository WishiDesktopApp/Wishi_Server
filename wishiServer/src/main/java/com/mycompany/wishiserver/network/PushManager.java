package com.mycompany.wishiserver.network;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks active authenticated client sockets so real-time chat messages can be pushed immediately.
 */
public final class PushManager {

    private static final ConcurrentHashMap<Integer, CopyOnWriteArrayList<ClientHandler>> ONLINE_CLIENTS =
            new ConcurrentHashMap<>();

    private PushManager() {
    }

    public static void register(int userId, ClientHandler handler) {
        if (handler == null) {
            return;
        }
        ONLINE_CLIENTS
                .computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>())
                .addIfAbsent(handler);
    }

    public static void unregister(int userId, ClientHandler handler) {
        if (handler == null) {
            return;
        }
        ONLINE_CLIENTS.computeIfPresent(userId, (id, handlers) -> {
            handlers.remove(handler);
            return handlers.isEmpty() ? null : handlers;
        });
    }

    public static void pushToUsers(List<Integer> userIds, int excludeUserId, Response response) {
        if (userIds == null || response == null) {
            return;
        }
        for (Integer userId : userIds) {
            if (userId == null || userId == excludeUserId) {
                continue;
            }
            CopyOnWriteArrayList<ClientHandler> handlers = ONLINE_CLIENTS.get(userId);
            if (handlers != null) {
                for (ClientHandler handler : handlers) {
                    handler.sendResponse(response);
                }
            }
        }
    }
}
