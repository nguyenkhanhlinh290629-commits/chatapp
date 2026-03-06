package chatapp.server;

import chatapp.database.AppDatabase;
import chatapp.model.Message;
import chatapp.model.User;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private String displayName;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            String line;
            while ((line = in.readLine()) != null) {
                handle(line.trim());
            }
        } catch (IOException ignored) {
        } finally {
            if (username != null) server.unregister(username);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void handle(String cmd) {
        if (cmd.isEmpty()) return;
        String[] p = cmd.split("\\|", 3);
        switch (p[0]) {
            case "LOGIN":
                if (p.length < 3) { send("LOGIN_FAIL|Thiếu thông tin"); return; }
                User u = AppDatabase.get().login(p[1], p[2]);
                if (u != null) {
                    this.username    = u.getUsername();
                    this.displayName = u.getDisplayName();
                    server.register(username, this);
                    send("LOGIN_OK|" + u.getId() + "|" + u.getDisplayName() + "|" + username);
                } else {
                    send("LOGIN_FAIL|Sai tên đăng nhập hoặc mật khẩu");
                }
                break;

            case "MSG_ROOM":
                if (username==null || p.length<3) return;
                Message rm = new Message(username, displayName, p[1], p[2]);
                AppDatabase.get().sendMessage(rm);
                String roomBc = "MSG_ROOM|" + p[1] + "|" + username + "|" + displayName + "|" + p[2] + "|" + System.currentTimeMillis();
                server.broadcastRoom(p[1], roomBc, null); // include self
                break;

            case "MSG_PRIVATE":
                if (username==null || p.length<3) return;
                Message pm = new Message(username, displayName, null, p[2]);
                pm.setReceiverUsername(p[1]);
                AppDatabase.get().sendMessage(pm);
                String privMsg = "MSG_PRIVATE|" + username + "|" + displayName + "|" + p[2] + "|" + System.currentTimeMillis();
                server.sendTo(p[1], privMsg);
                send(privMsg); // echo to self
                break;

            case "STATUS":
                if (username==null || p.length<2) return;
                AppDatabase.get().updateStatus(username, p[1]);
                server.broadcastAll("STATUS|" + username + "|" + p[1], null);
                break;

            case "LOGOUT":
                if (username!=null) server.unregister(username);
                break;
        }
    }

    public void send(String msg) {
        if (out != null) out.println(msg);
    }
}
