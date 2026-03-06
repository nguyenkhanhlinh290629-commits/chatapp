package chatapp.database;

import chatapp.model.Message;
import chatapp.model.Room;
import chatapp.model.User;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * AppDatabase - Quản lý dữ liệu thống nhất.
 *
 * Tự động kết nối SQL Server nếu có.
 * Nếu không, dùng In-Memory Demo (không cần cài gì).
 *
 * ── CẤU HÌNH SQL SERVER ──
 *  Sửa SQL_SERVER, SQL_PORT, SQL_DB, SQL_USER, SQL_PASS
 * ─────────────────────────
 */
public class AppDatabase {

    // ===== SQL SERVER CONFIG =====
    private static final String SQL_SERVER = "ADMIN-PC\\SQLEXPRESS";
    private static final String SQL_PORT   = "1433";
    private static final String SQL_DB     = "ChatAppDB";
    private static final String SQL_USER   = "sa";
    private static final String SQL_PASS   = "12345"; // <-- đổi mật khẩu ở đây
    // ==============================

    private static AppDatabase instance;
    private Connection conn;
    private boolean usingRealDB = false;

    // In-memory stores (luôn dùng song song để hiển thị ngay)
    private final List<User>    memUsers    = new CopyOnWriteArrayList<>();
    private final List<Room>    memRooms    = new CopyOnWriteArrayList<>();
    private final List<Message> memMessages = new CopyOnWriteArrayList<>();
    private int userIdSeq = 10, roomIdSeq = 10, msgIdSeq = 100;

    private AppDatabase() {
        tryConnectSqlServer();
        if (!usingRealDB) seedMemory();
    }

    public static synchronized AppDatabase get() {
        if (instance == null) instance = new AppDatabase();
        return instance;
    }

    public boolean isUsingRealDB() { return usingRealDB; }

    // ─── Kết nối SQL Server ───────────────────────────────────────────────────
    private void tryConnectSqlServer() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String url = "jdbc:sqlserver://" + SQL_SERVER + ":" + SQL_PORT
                       + ";databaseName=" + SQL_DB
                       + ";encrypt=false;trustServerCertificate=true;loginTimeout=3";
            conn = DriverManager.getConnection(url, SQL_USER, SQL_PASS);
            usingRealDB = true;
            System.out.println("[DB] Ket noi SQL Server thanh cong!");
        } catch (Exception e) {
            System.out.println("[DB] Khong ket noi SQL Server -> dung In-Memory Demo");
            usingRealDB = false;
        }
    }

    // ─── Dữ liệu mẫu ─────────────────────────────────────────────────────────
    private void seedMemory() {
        User admin   = new User(1, "admin",   "Quan Tri Vien",      "online");  admin.setPassword("admin123");
        User alice   = new User(2, "alice",   "Nguyen Thi Alice",   "online");  alice.setPassword("alice123");
        User bob     = new User(3, "bob",     "Tran Van Bob",        "offline"); bob.setPassword("bob123");
        User charlie = new User(4, "charlie", "Le Van Charlie",      "busy");    charlie.setPassword("charlie123");
        memUsers.addAll(Arrays.asList(admin, alice, bob, charlie));

        Room r1 = new Room(1, "General",   "Phong chat chung");   r1.setCreatedBy("admin");
        Room r2 = new Room(2, "Tech Talk", "Thao luan ky thuat"); r2.setCreatedBy("admin");
        Room r3 = new Room(3, "Hoc tap",   "Hoi dap bai tap");    r3.setCreatedBy("alice");
        memRooms.addAll(Arrays.asList(r1, r2, r3));

        addSeedMsg("admin",   "Quan Tri Vien",    "General",   "Chao mung tat ca moi nguoi!");
        addSeedMsg("alice",   "Nguyen Thi Alice", "General",   "Xin chao anh admin!");
        addSeedMsg("bob",     "Tran Van Bob",     "General",   "Hi moi nguoi!");
        addSeedMsg("admin",   "Quan Tri Vien",    "Tech Talk", "Hom nay hoc ve Socket TCP!");
        addSeedMsg("charlie", "Le Van Charlie",   "Tech Talk", "Em bi loi ket noi, anh giup em!");
        addSeedMsg("alice",   "Nguyen Thi Alice", "Tech Talk", "Ban can kiem tra firewall khong?");
    }

    private void addSeedMsg(String sender, String display, String room, String content) {
        Message m = new Message(sender, display, room, content);
        m.setId(msgIdSeq++);
        memMessages.add(m);
    }

    // ═════════════════════════════════════════════════════════════════
    //  AUTH
    // ═════════════════════════════════════════════════════════════════
    public User login(String username, String password) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM Users WHERE username=? AND password=? AND is_active=1");
                ps.setString(1, username); ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    User u = mapUserSQL(rs);
                    // Sync vào mem để status tracking hoạt động
                    memUsers.removeIf(x -> x.getUsername().equals(username));
                    memUsers.add(u);
                    return u;
                }
                return null;
            } catch (SQLException e) { e.printStackTrace(); return null; }
        }
        return memUsers.stream()
            .filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
            .findFirst().orElse(null);
    }

    // ═════════════════════════════════════════════════════════════════
    //  USERS
    // ═════════════════════════════════════════════════════════════════
    public List<User> getAllUsers() {
        if (usingRealDB) {
            try {
                return mapUsersRS(conn.createStatement().executeQuery(
                    "SELECT * FROM Users WHERE is_active=1 ORDER BY full_name"));
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return new ArrayList<>(memUsers);
    }

    public List<User> searchUsers(String kw) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM Users WHERE is_active=1 AND (username LIKE ? OR full_name LIKE ? OR email LIKE ?)");
                String w = "%" + kw + "%";
                ps.setString(1, w); ps.setString(2, w); ps.setString(3, w);
                return mapUsersRS(ps.executeQuery());
            } catch (SQLException e) { e.printStackTrace(); }
        }
        String k = kw.toLowerCase();
        List<User> res = new ArrayList<>();
        for (User u : memUsers)
            if (u.getUsername().toLowerCase().contains(k) || u.getDisplayName().toLowerCase().contains(k))
                res.add(u);
        return res;
    }

    public boolean addUser(User user) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Users(username,password,full_name,email) VALUES(?,?,?,?)");
                ps.setString(1, user.getUsername()); ps.setString(2, user.getPassword());
                ps.setString(3, user.getDisplayName());
                if (user.getEmail() != null && !user.getEmail().isEmpty())
                    ps.setString(4, user.getEmail());
                else
                    ps.setNull(4, Types.NVARCHAR);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        if (memUsers.stream().anyMatch(u -> u.getUsername().equals(user.getUsername()))) return false;
        user.setId(++userIdSeq); user.setStatus("offline");
        memUsers.add(user); return true;
    }

    public boolean updateUser(User user) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Users SET full_name=?,email=?,password=? WHERE user_id=?");
                ps.setString(1, user.getDisplayName());
                if (user.getEmail() != null && !user.getEmail().isEmpty())
                    ps.setString(2, user.getEmail());
                else
                    ps.setNull(2, Types.NVARCHAR);
                ps.setString(3, user.getPassword()); ps.setInt(4, user.getId());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        for (int i = 0; i < memUsers.size(); i++) {
            if (memUsers.get(i).getId() == user.getId()) { memUsers.set(i, user); return true; }
        }
        return false;
    }

    public boolean deleteUser(int id) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("UPDATE Users SET is_active=0 WHERE user_id=?");
                ps.setInt(1, id); return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        return memUsers.removeIf(u -> u.getId() == id);
    }

    public boolean usernameExists(String username) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM Users WHERE username=?");
                ps.setString(1, username); return ps.executeQuery().next();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return memUsers.stream().anyMatch(u -> u.getUsername().equals(username));
    }

    public void updateStatus(String username, String status) {
        memUsers.stream().filter(u -> u.getUsername().equals(username))
                         .forEach(u -> u.setStatus(status));
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("UPDATE Users SET status=? WHERE username=?");
                ps.setString(1, status); ps.setString(2, username); ps.executeUpdate();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  ROOMS
    // ═════════════════════════════════════════════════════════════════
    public List<Room> getAllRooms() {
        if (usingRealDB) {
            try {
                return mapRoomsRS(conn.createStatement().executeQuery("SELECT * FROM Rooms ORDER BY room_name"));
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return new ArrayList<>(memRooms);
    }

    public boolean addRoom(Room room) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Rooms(room_name,description,created_by) VALUES(?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, room.getRoomName()); ps.setString(2, room.getDescription());
                ps.setString(3, room.getCreatedBy());
                int rows = ps.executeUpdate();
                if (rows > 0) { ResultSet k = ps.getGeneratedKeys(); if (k.next()) room.setId(k.getInt(1)); }
                return rows > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        if (memRooms.stream().anyMatch(r -> r.getRoomName().equalsIgnoreCase(room.getRoomName()))) return false;
        room.setId(++roomIdSeq); memRooms.add(room); return true;
    }

    public boolean updateRoom(Room room) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Rooms SET room_name=?,description=? WHERE room_id=?");
                ps.setString(1, room.getRoomName()); ps.setString(2, room.getDescription());
                ps.setInt(3, room.getId()); return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        for (int i = 0; i < memRooms.size(); i++) {
            if (memRooms.get(i).getId() == room.getId()) { memRooms.set(i, room); return true; }
        }
        return false;
    }

    public boolean deleteRoom(int id) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Rooms WHERE room_id=?");
                ps.setInt(1, id); return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); return false; }
        }
        return memRooms.removeIf(r -> r.getId() == id);
    }

    // ═════════════════════════════════════════════════════════════════
    //  MESSAGES  (phần quan trọng - đã sửa đầy đủ)
    // ═════════════════════════════════════════════════════════════════

    /**
     * Gửi tin nhắn.
     * - Luôn lưu vào memMessages để hiển thị ngay lập tức
     * - Nếu đang dùng SQL Server thì cũng INSERT vào DB
     */
    public Message sendMessage(Message msg) {
        msg.setId(++msgIdSeq);
        if (msg.getSentAt() == null) msg.setSentAt(new java.util.Date());

        if (usingRealDB) {
            try {
                int senderId = findUserId(msg.getSenderUsername());
                if (senderId > 0) {
                    if (msg.getRoomName() != null) {
                        // Tin nhắn phòng
                        int roomId = findRoomId(msg.getRoomName());
                        if (roomId > 0) {
                            PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Messages(sender_id,room_id,content,msg_type) VALUES(?,?,?,?)");
                            ps.setInt(1, senderId); ps.setInt(2, roomId);
                            ps.setString(3, msg.getContent()); ps.setString(4, "text");
                            ps.executeUpdate();
                        }
                    } else if (msg.getReceiverUsername() != null) {
                        // Tin nhắn riêng
                        int receiverId = findUserId(msg.getReceiverUsername());
                        if (receiverId > 0) {
                            PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Messages(sender_id,receiver_id,content,msg_type) VALUES(?,?,?,?)");
                            ps.setInt(1, senderId); ps.setInt(2, receiverId);
                            ps.setString(3, msg.getContent()); ps.setString(4, "text");
                            ps.executeUpdate();
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        // LUÔN thêm vào bộ nhớ — đây là nguồn hiển thị chính
        memMessages.add(msg);
        return msg;
    }

    /**
     * Lấy tin nhắn phòng.
     * Nếu dùng SQL Server: đọc từ DB rồi merge với tin nhắn mới trong mem
     * Nếu dùng mem: lọc trực tiếp
     */
    public List<Message> getRoomMessages(String roomName) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT TOP 60 m.message_id, m.content, m.sent_at, m.is_deleted," +
                    " u.username AS su, u.full_name AS sd, r.room_name AS rn" +
                    " FROM Messages m" +
                    " JOIN Users u ON m.sender_id = u.user_id" +
                    " JOIN Rooms r ON m.room_id   = r.room_id" +
                    " WHERE r.room_name=? AND m.is_deleted=0" +
                    " ORDER BY m.sent_at DESC");
                ps.setString(1, roomName);
                List<Message> dbList = mapRoomMsgs(ps.executeQuery());
                Collections.reverse(dbList);

                // Thêm các tin nhắn mới gửi trong phiên (chưa có trong DB query vừa rồi)
                Set<Integer> seen = new HashSet<>();
                for (Message m : dbList) seen.add(m.getId());
                for (Message m : memMessages) {
                    if (!m.isDeleted() && roomName.equals(m.getRoomName()) && !seen.contains(m.getId())) {
                        dbList.add(m);
                    }
                }
                return dbList;
            } catch (SQLException e) {
                e.printStackTrace();
                // Nếu DB lỗi, fallback về mem
            }
        }

        // In-memory mode
        List<Message> res = new ArrayList<>();
        for (Message m : memMessages)
            if (!m.isDeleted() && roomName.equals(m.getRoomName()))
                res.add(m);
        int start = Math.max(0, res.size() - 60);
        return new ArrayList<>(res.subList(start, res.size()));
    }

    /**
     * Lấy tin nhắn riêng tư giữa 2 user
     */
    public List<Message> getPrivateMessages(String u1, String u2) {
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT TOP 60 m.message_id, m.content, m.sent_at, m.is_deleted," +
                    " su.username AS su, su.full_name AS sd, ru.username AS ru2" +
                    " FROM Messages m" +
                    " JOIN Users su ON m.sender_id   = su.user_id" +
                    " JOIN Users ru ON m.receiver_id = ru.user_id" +
                    " WHERE m.room_id IS NULL AND m.is_deleted=0 AND (" +
                    "   (su.username=? AND ru.username=?) OR (su.username=? AND ru.username=?)" +
                    " ) ORDER BY m.sent_at DESC");
                ps.setString(1, u1); ps.setString(2, u2);
                ps.setString(3, u2); ps.setString(4, u1);
                List<Message> dbList = mapPrivateMsgs(ps.executeQuery());
                Collections.reverse(dbList);

                Set<Integer> seen = new HashSet<>();
                for (Message m : dbList) seen.add(m.getId());
                for (Message m : memMessages) {
                    if (!m.isDeleted() && m.getRoomName() == null && !seen.contains(m.getId()) &&
                        ((u1.equals(m.getSenderUsername()) && u2.equals(m.getReceiverUsername())) ||
                         (u2.equals(m.getSenderUsername()) && u1.equals(m.getReceiverUsername()))))
                        dbList.add(m);
                }
                return dbList;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        List<Message> res = new ArrayList<>();
        for (Message m : memMessages) {
            if (!m.isDeleted() && m.getRoomName() == null &&
                ((u1.equals(m.getSenderUsername()) && u2.equals(m.getReceiverUsername())) ||
                 (u2.equals(m.getSenderUsername()) && u1.equals(m.getReceiverUsername()))))
                res.add(m);
        }
        int start = Math.max(0, res.size() - 60);
        return new ArrayList<>(res.subList(start, res.size()));
    }

    /**
     * Xóa tin nhắn (soft delete)
     */
    public boolean deleteMessage(int id, String senderUsername) {
        boolean found = false;
        for (Message m : memMessages) {
            if (m.getId() == id && senderUsername.equals(m.getSenderUsername())) {
                m.setDeleted(true); found = true;
            }
        }
        if (usingRealDB) {
            try {
                int sid = findUserId(senderUsername);
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Messages SET is_deleted=1 WHERE message_id=? AND sender_id=?");
                ps.setInt(1, id); ps.setInt(2, sid);
                int rows = ps.executeUpdate();
                return rows > 0 || found;
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return found;
    }

    /**
     * Sửa nội dung tin nhắn
     */
    public boolean editMessage(int id, String newContent, String senderUsername) {
        boolean found = false;
        for (Message m : memMessages) {
            if (m.getId() == id && senderUsername.equals(m.getSenderUsername())) {
                m.setContent(newContent); found = true;
            }
        }
        if (usingRealDB) {
            try {
                int sid = findUserId(senderUsername);
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Messages SET content=? WHERE message_id=? AND sender_id=?");
                ps.setString(1, newContent); ps.setInt(2, id); ps.setInt(3, sid);
                int rows = ps.executeUpdate();
                return rows > 0 || found;
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return found;
    }

    /**
     * Tìm kiếm tin nhắn trong phòng
     */
    public List<Message> searchMessages(String keyword, String roomName) {
        String k = keyword.toLowerCase();
        List<Message> res = new ArrayList<>();
        for (Message m : memMessages)
            if (!m.isDeleted() && roomName.equals(m.getRoomName())
                    && m.getContent().toLowerCase().contains(k))
                res.add(m);

        if (res.isEmpty() && usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT TOP 30 m.message_id, m.content, m.sent_at, m.is_deleted," +
                    " u.username AS su, u.full_name AS sd, r.room_name AS rn" +
                    " FROM Messages m" +
                    " JOIN Users u ON m.sender_id = u.user_id" +
                    " JOIN Rooms r ON m.room_id   = r.room_id" +
                    " WHERE r.room_name=? AND m.is_deleted=0 AND m.content LIKE ?" +
                    " ORDER BY m.sent_at DESC");
                ps.setString(1, roomName); ps.setString(2, "%" + keyword + "%");
                return mapRoomMsgs(ps.executeQuery());
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return res;
    }

    // ═════════════════════════════════════════════════════════════════
    //  SQL HELPERS
    // ═════════════════════════════════════════════════════════════════

    private int findUserId(String username) {
        if (username == null) return -1;
        // Thử tìm trong mem trước (nhanh hơn)
        for (User u : memUsers)
            if (u.getUsername().equals(username)) return u.getId();
        // Nếu không có, query DB
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM Users WHERE username=?");
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return -1;
    }

    private int findRoomId(String roomName) {
        if (roomName == null) return -1;
        for (Room r : memRooms)
            if (r.getRoomName().equals(roomName)) return r.getId();
        if (usingRealDB) {
            try {
                PreparedStatement ps = conn.prepareStatement("SELECT room_id FROM Rooms WHERE room_name=?");
                ps.setString(1, roomName);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return -1;
    }

    // ─── Mappers ────────────────────────────────────────────────────

    private List<User> mapUsersRS(ResultSet rs) throws SQLException {
        List<User> list = new ArrayList<>();
        while (rs.next()) list.add(mapUserSQL(rs));
        return list;
    }

    private User mapUserSQL(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setDisplayName(rs.getString("full_name"));
        try { u.setEmail(rs.getString("email")); } catch (Exception ignored) {}
        u.setStatus(rs.getString("status"));
        return u;
    }

    private List<Room> mapRoomsRS(ResultSet rs) throws SQLException {
        List<Room> list = new ArrayList<>();
        while (rs.next()) {
            Room r = new Room();
            r.setId(rs.getInt("room_id"));
            r.setRoomName(rs.getString("room_name"));
            r.setDescription(rs.getString("description"));
            try { r.setCreatedBy(rs.getString("created_by")); } catch (Exception ignored) {}
            list.add(r);
        }
        return list;
    }

    /** Map kết quả query tin nhắn phòng (có alias su, sd, rn) */
    private List<Message> mapRoomMsgs(ResultSet rs) throws SQLException {
        List<Message> list = new ArrayList<>();
        while (rs.next()) {
            Message m = new Message();
            m.setId(rs.getInt("message_id"));
            m.setContent(rs.getString("content"));
            m.setSentAt(rs.getTimestamp("sent_at"));
            m.setDeleted(rs.getBoolean("is_deleted"));
            m.setSenderUsername(rs.getString("su"));
            m.setSenderDisplayName(rs.getString("sd"));
            m.setRoomName(rs.getString("rn"));
            list.add(m);
        }
        return list;
    }

    /** Map kết quả query tin nhắn riêng (có alias su, sd, ru2) */
    private List<Message> mapPrivateMsgs(ResultSet rs) throws SQLException {
        List<Message> list = new ArrayList<>();
        while (rs.next()) {
            Message m = new Message();
            m.setId(rs.getInt("message_id"));
            m.setContent(rs.getString("content"));
            m.setSentAt(rs.getTimestamp("sent_at"));
            m.setDeleted(rs.getBoolean("is_deleted"));
            m.setSenderUsername(rs.getString("su"));
            m.setSenderDisplayName(rs.getString("sd"));
            m.setReceiverUsername(rs.getString("ru2"));
            list.add(m);
        }
        return list;
    }
}
