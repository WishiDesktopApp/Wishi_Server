package com.mycompany.wishiserver.network;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.handler.CatalogActionHandler;
import com.mycompany.wishiserver.handler.LoginActionHandler;
import com.mycompany.wishiserver.handler.WishActionHandler;
import com.mycompany.wishiserver.service.UserService;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Vector;

class ClientHandler extends Thread {

    private static final Jsonb JSONB = JsonbBuilder.create();
    static final Vector<ClientHandler> clientsVector = new Vector<>();

    private final Socket clientSocket;
    private final Runnable onClientsChanged;
    private final LoginActionHandler loginHandler;
    private final RequestHandler requestHandler;
    private PrintWriter out;
    private BufferedReader in;
    private final UserService userService = new UserService();
    private Integer registeredUserId;

    public ClientHandler(Socket clientSocket, Runnable onClientsChanged) {
        this.clientSocket = clientSocket;
        this.onClientsChanged = onClientsChanged;
        this.loginHandler = new LoginActionHandler(() -> {
            syncPushRegistration();
            if (onClientsChanged != null) {
                onClientsChanged.run();
            }
        });
        this.requestHandler = new RequestHandler(loginHandler, new WishActionHandler());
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
            setDaemon(true);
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
                Response response = requestHandler.processLine(
                        requestLine,
                        String.valueOf(clientSocket.getRemoteSocketAddress()));
                sendResponse(response);
            }
        } catch (IOException ex) {
            // Client disconnected or stream closed
        } finally {
            cleanup();
        }
    }

    synchronized void sendResponse(Response response) {
        if (out != null && response != null && clientSocket != null && !clientSocket.isClosed()) {
            out.println(JSONB.toJson(response));
        }
    }

    private void syncPushRegistration() {
        Integer newUserId = loginHandler.getLoggedInUserId();
        if (registeredUserId != null && !registeredUserId.equals(newUserId)) {
            PushManager.unregister(registeredUserId, this);
            registeredUserId = null;
        }
        if (newUserId != null && !newUserId.equals(registeredUserId)) {
            PushManager.register(newUserId, this);
            registeredUserId = newUserId;
        }
    }

    private void unregisterPush() {
        if (registeredUserId != null) {
            PushManager.unregister(registeredUserId, this);
            registeredUserId = null;
        }
    }

    private void closeSocket() {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    synchronized void cleanup() {
        // Close socket first so in.readLine() unblocks without deadlocking on BufferedReader's lock.
        closeSocket();
        unregisterPush();
        loginHandler.logout();
        if (clientsVector.remove(this)) {
            ServerLogger.log("CLIENT", "Client disconnected: " + clientSocket.getRemoteSocketAddress());
            if (onClientsChanged != null) {
                onClientsChanged.run();
            }
        }
        if (out != null) {
            out.close();
            out = null;
        }
        if (Thread.currentThread() == this && in != null) {
            try {
                in.close();
            } catch (IOException ex) {
                System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
            in = null;
        }
    }
}

