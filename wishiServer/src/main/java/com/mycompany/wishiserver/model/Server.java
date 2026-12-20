/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import com.mycompany.wishiserver.Utils.ServerLogger;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;

public class Server extends Thread {

    public static final int PORT = 5005;
    private static Server instance;

    private ServerSocket serverSocket;
    private boolean running = true;

    public static synchronized void startServer() {
        if (instance == null || !instance.isAlive()) { //isAlive() is a function related to thread class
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

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(PORT);
            ServerLogger.log("SERVER", "Server started on port " + PORT + ".");

            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    new ClientHandler(socket);
                } catch (IOException ex) {
                    if (running) {
                        ServerLogger.log("ERROR", "Error accepting client: " + ex.getMessage());
                        System.getLogger(Server.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
                    }
                }
            }
        } catch (IOException ex) {
            running = false;
            ServerLogger.log("ERROR", "Failed to start server on port " + PORT + ": " + ex.getMessage());
            System.getLogger(Server.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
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
    }
}

class ClientHandler extends Thread {

    private final Socket clientSocket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    static final Vector<ClientHandler> clientsVector = new Vector<>();

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
        try {
            // IMPORTANT: After Searching Always create ObjectOutputStream BEFORE ObjectInputStream
            // We can change it later to the tybe that will be good for handling the requests
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(clientSocket.getInputStream());

            clientsVector.add(this);
            ServerLogger.log("CLIENT", "Client connected: " + clientSocket.getRemoteSocketAddress());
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
            Object request;
            while ((request = in.readObject()) != null) {
                Object response = handleRequest(request);
                out.writeObject(response);
                out.flush();
            }
        } catch (IOException | ClassNotFoundException ex) {
            // Client disconnected or stream closed
        } finally {
            cleanup();
        }
    }

    private Object handleRequest(Object request) {
        ServerLogger.log("CLIENT", "Request received from " + clientSocket.getRemoteSocketAddress()
                + ": " + request.getClass().getSimpleName());
        // Here you will check the request from the client,
        // call your database/DAO methods (using your teammate's mapped classes),
        // and return the result object (User, List<Wish>, boolean, etc.)
        return null;
    }

    void cleanup() {
        if (clientsVector.remove(this)) {
            ServerLogger.log("CLIENT", "Client disconnected: " + clientSocket.getRemoteSocketAddress());
        }
        try {
            if (in != null)
                in.close();
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        try {
            if (out != null)
                out.close();
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException ex) {
            System.getLogger(ClientHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}