package com.mycompany.wishiserver.network;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.handler.CatalogActionHandler;
import com.mycompany.wishiserver.handler.FriendActionHandler;
import com.mycompany.wishiserver.handler.LoginActionHandler;
import com.mycompany.wishiserver.handler.WishActionHandler;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;

public class RequestHandler {

    private static final Jsonb JSONB = JsonbBuilder.create();

    private final LoginActionHandler loginHandler;
    private final WishActionHandler wishHandler;
    private final FriendActionHandler friendHandler;
    private final CatalogActionHandler catalogHandler = new CatalogActionHandler();

    public RequestHandler() {
        this(new LoginActionHandler(), new WishActionHandler(), new FriendActionHandler());
    }

    public RequestHandler(LoginActionHandler loginHandler, WishActionHandler wishHandler) {
        this(loginHandler, wishHandler, new FriendActionHandler());
    }

    public RequestHandler(
            LoginActionHandler loginHandler,
            WishActionHandler wishHandler,
            FriendActionHandler friendHandler) {
        this.loginHandler = loginHandler;
        this.wishHandler = wishHandler;
        this.friendHandler = friendHandler;
    }

    public Response processLine(String requestLine, String clientAddress) {
        try {
            Request request = JSONB.fromJson(requestLine, Request.class);
            if (request == null
                    || request.getAction() == null
                    || request.getAction().isBlank()) {
                return new Response(false, "Invalid request.", null);
            }
            return handleRequest(request, clientAddress);
        } catch (JsonbException ex) {
            ServerLogger.log("ERROR", "Malformed JSON request from " + clientAddress);
            return new Response(false, "Invalid JSON format.", null);
        }
    }

    private Response handleRequest(Request request, String clientAddress) {
        String action = request.getAction().trim().toUpperCase();
        ServerLogger.log("CLIENT", "Request from " + clientAddress + ": " + action);

        switch (action) {
            case Actions.LOGIN:
                return loginHandler.login(request);
            case Actions.REGISTER:
                return loginHandler.register(request);
            case Actions.GET_RANDOM_WISH:
                try {
                    return wishHandler.getRandomWish(request);
                } catch (SQLException | RuntimeException ex) {
                    ServerLogger.log("ERROR", "Failed to load wish: " + ex.getMessage());
                    return new Response(false, "Could not load wish.", null);
                }
            case Actions.GET_CATALOG:
                return handleGetCatalog(request);
            case Actions.SEND_FRIEND_REQUEST:
            case Actions.GET_RECEIVED_REQUESTS:
            case Actions.GET_SENT_REQUESTS:
            case Actions.UPDATE_REQUEST_STATUS:
            case Actions.ACCEPT_FRIEND_REQUEST:
            case Actions.DECLINE_FRIEND_REQUEST:
            case Actions.GET_FRIENDS:
            case Actions.CHECK_EXISTING_REQUEST:
            case Actions.REMOVE_FRIEND:
            case Actions.SEARCH_USERS:
                return friendHandler.handle(request);
            default:
                return new Response(false, "Unknown action: " + action, null);
        }
    }

    private Response handleGetCatalog(Request request) {
        try {
            return catalogHandler.getCatalog(request);
        } catch (SQLException | RuntimeException ex) {
            ServerLogger.log("ERROR", "Failed to load products: " + ex.getMessage());
            return new Response(false, "Could not load products.", null);
        }
    }

    private Response handleGetRandomWish(Request request) {
        try {
            return wishHandler.getRandomWish(request);
        } catch (SQLException | RuntimeException ex) {
            ServerLogger.log("ERROR", "Failed to load wish: " + ex.getMessage());
            return new Response(false, "Could not load wish.", null);
        }
    }

}
