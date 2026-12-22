package com.mycompany.wishiserver.model;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.handler.CatalogActionHandler;
import com.mycompany.wishiserver.handler.WishActionHandler;
import com.mycompany.wishiserver.network.Actions;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.UserService;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Vector;
import javafx.application.Platform;

public class Server extends Thread {

    public static final int PORT = 5005;
    private static Server instance;
    private static Runnable onStateChanged;

    private ServerSocket serverSocket;
    private boolean running = true;

    public static void setOnStateChanged(Runnable callback) {
        onStateChanged = callback;
    }

    private static void notifyStateChanged() {
        Runnable callback = onStateChanged;
        if (callback != null) {
            Platform.runLater(callback);
        }
    }

    public static synchronized void startServer() {
        if (instance == null || !instance.isAlive()) {
            instance = new Server();
            instance.setDaemon(true);
            instance.start();
        }
    }

    public static synchronized void stopRunningServer() {
        if (instance != null) {
            instance.stopServer();
            instance = null;
        }
    }

    public static synchronized boolean toggleServer() {
        if (isServerRunning()) {
            stopRunningServer();
            return false;
        }
        startServer();
        return true;
    }

    public static synchronized boolean isServerRunning() {
        return instance != null && instance.running;
    }

    public static int getConnectedClientsCount() {
        return ClientHandler.clientsVector.size();
    }

    private static synchronized void clearFailedInstance(Server failed) {
        if (instance == failed) {
            instance = null;
        }
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(PORT));
            ServerLogger.log("SERVER", "Server started on port " + PORT + ".");
            notifyStateChanged();

            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    new ClientHandler(socket, Server::notifyStateChanged);
                } catch (IOException ex) {
                    if (running) {
                        ServerLogger.log("ERROR", "Error accepting client: " + ex.getMessage());
                        System.getLogger(Server.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
            }
        } catch (IOException ex) {
            running = false;
            clearFailedInstance(this);
            ServerLogger.log("ERROR", "Failed to start server on port " + PORT + ": " + ex.getMessage());
            System.getLogger(Server.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            notifyStateChanged();
        }
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close(); // unblocks serverSocket.accept()
            }
        } catch (IOException ex) {
            System.getLogger(Server.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        // Disconnect all active clients on shutdown
        synchronized (ClientHandler.clientsVector) {
            for (ClientHandler client : new Vector<>(ClientHandler.clientsVector)) {
                client.cleanup();
            }
        }
        ServerLogger.log("SERVER", "Server stopped gracefully.");
        notifyStateChanged();
    }
}

class ClientHandler extends Thread {

    private static final Jsonb JSONB = JsonbBuilder.create();
    static final Vector<ClientHandler> clientsVector = new Vector<>();

    private final Socket clientSocket;
    private final Runnable onClientsChanged;
    private final UserService userService = new UserService();
    private final WishActionHandler wishHandler = new WishActionHandler();
    private PrintWriter out;
    private BufferedReader in;
    private Integer loggedInUserId;
    
    private final CatalogActionHandler catalogHandler = new CatalogActionHandler();

    public ClientHandler(Socket clientSocket, Runnable onClientsChanged) {
        this.clientSocket = clientSocket;
        this.onClientsChanged = onClientsChanged;
        try {
            out = new PrintWriter(
                    new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8),
                    true);
            in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));

            clientsVector.add(this);
            ServerLogger.log("CLIENT", "Client connected: " + clientSocket.getRemoteSocketAddress());
            if (onClientsChanged != null) {
                onClientsChanged.run();
            }
            start();
        } catch (IOException ex) {
            ServerLogger.log("ERROR", "Client connection setup failed: " + ex.getMessage());
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            cleanup();
        }
    }

    @Override
    public void run() {
        try {
            String requestLine;
            while ((requestLine = in.readLine()) != null) {
                Response response = processLine(requestLine);
                out.println(JSONB.toJson(response));
            }
        } catch (IOException ex) {
            // Client disconnected or stream closed
        } finally {
            cleanup();
        }
    }

    private Response processLine(String requestLine) {
        try {
            Request request = JSONB.fromJson(requestLine, Request.class);
            if (request == null || request.getAction() == null || request.getAction().isBlank()) {
                return new Response(false, "Invalid request.", null);
            }
            return handleRequest(request);
        } catch (JsonbException ex) {
            ServerLogger.log("ERROR", "Malformed JSON request from " + clientSocket.getRemoteSocketAddress());
            return new Response(false, "Invalid JSON format.", null);
        }
    }

    private Response handleRequest(Request request) {
        String action = request.getAction().trim().toUpperCase();
        ServerLogger.log("CLIENT", "Request from " + clientSocket.getRemoteSocketAddress() + ": " + action);

        switch (action) {
            case Actions.LOGIN:
                return handleLogin(request.getData());
            case Actions.REGISTER:
                return handleRegister(request.getData());
            case Actions.GET_RANDOM_WISH:
                return handleGetRandomWish(request);
                
            case Actions.GET_CATALOG:
                return handleGetCatalog(request);
            default:
                return new Response(false, "Unknown action: " + action, null);
        }
    }

    private Response handleLogin(String dataJson) {
        User credentials;
        try {
            credentials = parseAuthUser(dataJson, 1);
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

    private Response handleRegister(String dataJson) {
        User newUser;
        try {
            newUser = parseAuthUser(dataJson, 8);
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
            user = JSONB.fromJson(dataJson, User.class);
        } catch (JsonbException ex) {
            throw new IllegalArgumentException("Invalid request payload.");
        }
        if (user == null || user.getName() == null || user.getName().isBlank()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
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
        this.loggedInUserId = user.getUserId();
        if (onClientsChanged != null) {
            onClientsChanged.run();
        }
        return new Response(true, message, JSONB.toJson(user));
    }

    private Response handleGetRandomWish(Request request) {
        try {
            return wishHandler.getRandomWish(request);
        } catch (SQLException | RuntimeException ex) {
            ServerLogger.log("ERROR", "Failed to load wish: " + ex.getMessage());
            return new Response(false, "Could not load wish.", null);
        }
    }

    void cleanup() {
        if (loggedInUserId != null) {
            userService.setOffline(loggedInUserId);
            loggedInUserId = null;
        }
        if (clientsVector.remove(this)) {
            ServerLogger.log("CLIENT", "Client disconnected: " + clientSocket.getRemoteSocketAddress());
            if (onClientsChanged != null) {
                onClientsChanged.run();
            }
        }
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        if (out != null) {
            out.close();
        }
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    private Response handleGetCatalog(Request request) {
        try {
            return catalogHandler.getCatalog(request);
        }catch (SQLException | RuntimeException ex) {
        ServerLogger.log("ERROR", "Failed to load products: " + ex.getMessage());
        return new Response(false, "Could not load products.", null);
    }
  } 
}
