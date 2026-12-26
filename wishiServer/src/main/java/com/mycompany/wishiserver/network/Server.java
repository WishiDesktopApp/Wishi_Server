package com.mycompany.wishiserver.network;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.service.UserService;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Enumeration;
import java.util.Locale;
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

    /**
     * Detects the machine's active LAN IPv4 address (cross-platform: Windows, Linux, macOS).
     */
    public static String getLocalIpAddress() {
        String fallbackAddress = null;
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface == null || !iface.isUp() || iface.isLoopback()
                        || iface.isVirtual() || isVirtualOrTunnelInterface(iface)) {
                    continue;
                }
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (!(addr instanceof Inet4Address)
                            || addr.isLoopbackAddress()
                            || addr.isLinkLocalAddress()) {
                        continue;
                    }
                    if (addr.isSiteLocalAddress()) {
                        return addr.getHostAddress();
                    }
                    if (fallbackAddress == null) {
                        fallbackAddress = addr.getHostAddress();
                    }
                }
            }
        } catch (IOException ex) {
            // Fall back to loopback if network interfaces cannot be queried
        }
        return fallbackAddress != null ? fallbackAddress : "127.0.0.1";
    }

    public static String getLocalEndpoint() {
        return getLocalIpAddress() + ":" + PORT;
    }

    private static boolean isVirtualOrTunnelInterface(NetworkInterface iface) {
        String combined = ((iface.getName() != null ? iface.getName() : "") + " "
                + (iface.getDisplayName() != null ? iface.getDisplayName() : ""))
                .toLowerCase(Locale.ROOT);
        return combined.contains("vethernet")
                || combined.contains("wsl")
                || combined.contains("virtualbox")
                || combined.contains("vbox")
                || combined.contains("vmware")
                || combined.contains("docker")
                || combined.contains("hyper-v")
                || combined.contains("virbr")
                || combined.contains("tun")
                || combined.contains("tap")
                || combined.contains("hamachi")
                || combined.contains("zerotier")
                || combined.contains("tailscale");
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
            new UserService().setAllOffline();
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
        new UserService().setAllOffline();
        ServerLogger.log("SERVER", "Server stopped gracefully.");
        notifyStateChanged();
    }
}

