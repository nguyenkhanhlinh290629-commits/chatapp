package chatapp.server;

import chatapp.database.AppDatabase;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {

    public static final int PORT = 9999;
    private ServerSocket serverSocket;
    private volatile boolean running = false;
    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            log("Server đã khởi động trên port " + PORT);
            while (running) {
                try {
                    Socket s = serverSocket.accept();
                    new Thread(new ClientHandler(s, this)).start();
                } catch (IOException e) {
                    if (running) log("Accept error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            log("Lỗi start server: " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        log("Server đã dừng.");
    }

    public void register(String username, ClientHandler h) {
        clients.put(username, h);
        AppDatabase.get().updateStatus(username, "online");
        broadcastAll("STATUS|" + username + "|online", username);
        log("+ " + username + " kết nối. Tổng: " + clients.size());
    }

    public void unregister(String username) {
        clients.remove(username);
        AppDatabase.get().updateStatus(username, "offline");
        broadcastAll("STATUS|" + username + "|offline", username);
        log("- " + username + " thoát. Tổng: " + clients.size());
    }

    public void sendTo(String username, String msg) {
        ClientHandler h = clients.get(username);
        if (h != null) h.send(msg);
    }

    public void broadcastAll(String msg, String excludeUser) {
        for (Map.Entry<String, ClientHandler> e : clients.entrySet())
            if (!e.getKey().equals(excludeUser)) e.getValue().send(msg);
    }

    public void broadcastRoom(String roomName, String msg, String excludeUser) {
        // Gửi cho tất cả đang online (đơn giản hóa)
        broadcastAll(msg, excludeUser);
    }

    public Map<String, ClientHandler> getClients() { return clients; }

    private void log(String s) { System.out.println("[Server] " + s); }
}
