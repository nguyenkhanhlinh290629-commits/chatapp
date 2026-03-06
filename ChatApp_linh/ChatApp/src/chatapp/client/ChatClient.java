package chatapp.client;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int    PORT = 9999;

    private Socket socket;
    private PrintWriter out;
    private volatile boolean connected = false;
    private final Consumer<String> onMessage;

    public ChatClient(Consumer<String> onMessage) {
        this.onMessage = onMessage;
    }

    public boolean connect() {
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(HOST, PORT), 2000);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            connected = true;
            new Thread(this::listen, "ChatClient-Reader").start();
            return true;
        } catch (IOException e) {
            System.err.println("[Client] Không kết nối được server: " + e.getMessage());
            return false;
        }
    }

    private void listen() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"))) {
            String line;
            while (connected && (line = br.readLine()) != null) {
                final String msg = line;
                if (onMessage != null) onMessage.accept(msg);
            }
        } catch (IOException e) {
            if (connected && onMessage != null) onMessage.accept("DISCONNECTED");
        } finally {
            connected = false;
        }
    }

    public void login(String u, String p)          { send("LOGIN|" + u + "|" + p); }
    public void sendRoom(String room, String text)  { send("MSG_ROOM|" + room + "|" + text); }
    public void sendPrivate(String to, String text) { send("MSG_PRIVATE|" + to + "|" + text); }
    public void setStatus(String s)                { send("STATUS|" + s); }
    public void logout()                           { send("LOGOUT"); disconnect(); }

    private void send(String msg) { if (connected && out != null) out.println(msg); }

    public void disconnect() {
        connected = false;
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    public boolean isConnected() { return connected; }
}
