package com.mycompany.wishiserver.network;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.handler.CatalogActionHandler;
import com.mycompany.wishiserver.handler.ChatActionHandler;
import com.mycompany.wishiserver.handler.ContributionActionHandler;
import com.mycompany.wishiserver.handler.FriendActionHandler;
import com.mycompany.wishiserver.handler.LoginActionHandler;
import com.mycompany.wishiserver.handler.NotificationActionHandler;
import com.mycompany.wishiserver.handler.WishActionHandler;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.sql.SQLException;
import java.util.function.IntFunction;

public class RequestHandler {

    private static final Jsonb JSONB = JsonbBuilder.create();

    private final LoginActionHandler loginHandler;
    private final WishActionHandler wishHandler;
    private final FriendActionHandler friendHandler;
    private final CatalogActionHandler catalogHandler;
    private final ChatActionHandler chatHandler;
    private final ContributionActionHandler contributionActionHandler;
    private final NotificationActionHandler notificationHandler = new NotificationActionHandler();

    public RequestHandler() {
        this(
                new LoginActionHandler(),
                new WishActionHandler(),
                new FriendActionHandler(),
                new CatalogActionHandler(),
                new ContributionActionHandler());
    }

    public RequestHandler(
            LoginActionHandler loginHandler,
            WishActionHandler wishHandler) {
        this(
                loginHandler,
                wishHandler,
                new FriendActionHandler(),
                new CatalogActionHandler(),
                new ContributionActionHandler());
    }

    public RequestHandler(
            LoginActionHandler loginHandler,
            WishActionHandler wishHandler,
            FriendActionHandler friendHandler,
            CatalogActionHandler catalogHandler,
            ContributionActionHandler contributionActionHandler) {
        this.loginHandler = loginHandler;
        this.wishHandler = wishHandler;
        this.friendHandler = friendHandler;
        this.catalogHandler = catalogHandler;
        this.chatHandler = new ChatActionHandler(loginHandler);
        this.contributionActionHandler = contributionActionHandler;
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

        Response response = routeAction(request, action);
        if (response != null && response.getAction() == null) {
            response.setAction(action);
        }
        return response;
    }

    private Response routeAction(Request request, String action) {
        switch (action) {
            case Actions.LOGIN:
                return loginHandler.login(request);

            case Actions.REGISTER:
                return loginHandler.register(request);

            case Actions.UPDATE_PROFILE:
                return forLoggedInUser(userId -> loginHandler.updateProfile(userId, request));

            case Actions.GET_MY_WISH:
                return forLoggedInUser(wishHandler::getMyWishes);

            case Actions.ADD_WISH:
                return forLoggedInUser(userId -> wishHandler.addWish(userId, request));

            case Actions.GET_FRIEND_WISHES:
            case Actions.GET_FRIEND_WISH:
                return forLoggedInUser(userId -> wishHandler.getFriendWishes(userId, request));

            case Actions.GET_CATALOG:
                return forLoggedInUser(catalogHandler::getCatalog);

            case Actions.REMOVE_WISH:
                return forLoggedInUser(userId -> wishHandler.removeWish(userId, request));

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
            case Actions.GET_MY_CHAT_ROOMS:
            case Actions.OPEN_DIRECT_CHAT:
            case Actions.OPEN_WISH_CHAT:
            case Actions.GET_CHAT_MESSAGES:
            case Actions.SEND_CHAT_MESSAGE:
            case Actions.MARK_CHAT_READ:
            case Actions.GET_UNREAD_CHAT_COUNT:
            case Actions.GET_CHAT_TARGETS:
                return chatHandler.handle(request);
            case Actions.ADD_CONTRIBUTION:
                return forLoggedInUser(
                        userId -> contributionActionHandler.addContribution(
                                request,
                                userId));

            case Actions.GET_NOTIFICATIONS:
                return forLoggedInUser(notificationHandler::getNotifications);
            case Actions.GET_UNREAD_NOTIFICATION_COUNT:
                return forLoggedInUser(notificationHandler::getUnreadCount);
            case Actions.MARK_NOTIFICATION_READ:
                return forLoggedInUser(userId -> notificationHandler.markAsRead(userId, request));
            case Actions.MARK_ALL_NOTIFICATIONS_READ:
                return forLoggedInUser(notificationHandler::markAllAsRead);
            case Actions.GET_WISH_CONTRIBUTIONS:
                return forLoggedInUser(
                        userId -> contributionActionHandler.getWishContributions(
                                request,
                                userId));
            default:
                return new Response(false, "Unknown action: " + action, null);
        }
    }

    // user id always comes from the server session,
    private Response forLoggedInUser(IntFunction<Response> action) {
        Integer userId = loginHandler.getLoggedInUserId();
        if (userId == null) {
            return new Response(false, "Please log in first.", null);
        }
        return action.apply(userId);
    }
}
