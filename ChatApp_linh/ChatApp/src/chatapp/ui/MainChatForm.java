package chatapp.ui;

import chatapp.client.ChatClient;
import chatapp.database.AppDatabase;
import chatapp.model.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class MainChatForm extends JFrame {

    // ── State ────────────────────────────────────────────────────────
    private final User       currentUser;
    private final ChatClient chatClient;
    private String  currentRoom        = "General";
    private String  currentPrivateUser = null;
    private boolean isPrivateMode      = false;

    // ── UI ───────────────────────────────────────────────────────────
    private JPanel      messagesPanel;
    private JScrollPane messagesScroll;
    private JTextField  txtInput;
    private JLabel      lblChatTitle, lblChatSub;
    private JPanel      roomListPanel, friendListPanel, memberListPanel;
    private JTextField  txtSearchSidebar;
    private Timer       refreshTimer;

    public MainChatForm(User user, ChatClient client) {
        super("ChatApp Terminal  //  " + user.getDisplayName().toUpperCase());
        this.currentUser = user;
        this.chatClient  = client;

        if (client != null && client.isConnected())
            client.login(user.getUsername(), user.getPassword());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        buildUI();
        loadRoomList();
        loadFriendList();
        loadMessages();
        loadMemberList();
        startAutoRefresh();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (refreshTimer != null) refreshTimer.cancel();
                if (client != null) client.logout();
                AppDatabase.get().updateStatus(user.getUsername(), "offline");
                new LoginForm().setVisible(true);
            }
        });
    }

    // ═══════════════════════════════════════════════════════════════
    //  BUILD UI
    // ═══════════════════════════════════════════════════════════════
    private void buildUI() {
        getContentPane().setBackground(UITheme.BG_DEEP);

        JSplitPane sp1 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSidebar(), buildChatArea());
        sp1.setDividerLocation(260); sp1.setDividerSize(1);
        sp1.setBorder(null); sp1.setBackground(UITheme.BORDER);

        JSplitPane sp2 = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sp1, buildMembersPanel());
        sp2.setDividerLocation(985); sp2.setDividerSize(1);
        sp2.setBorder(null); sp2.setBackground(UITheme.BORDER);

        setContentPane(sp2);
    }

    // ── SIDEBAR ────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_PANEL);
        p.setPreferredSize(new Dimension(260,0));
        p.setBorder(BorderFactory.createMatteBorder(0,0,0,1,UITheme.BORDER));

        // ── User bar ──
        JPanel userBar = new JPanel(new BorderLayout(8,0));
        userBar.setBackground(UITheme.BG_DEEP);
        userBar.setBorder(new EmptyBorder(10,12,10,12));

        // Avatar initials box
        String initials = currentUser.getDisplayName().substring(0,Math.min(2,currentUser.getDisplayName().length())).toUpperCase();
        JLabel avt = new JLabel(initials) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.AMBER_DIM); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UITheme.BG_DEEP); g2.setFont(getFont());
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
            @Override public Dimension getPreferredSize(){return new Dimension(36,36);}
        };
        avt.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 13));
        avt.setForeground(UITheme.BG_DEEP); avt.setOpaque(false);

        JPanel nameBox = new JPanel(); nameBox.setOpaque(false);
        nameBox.setLayout(new BoxLayout(nameBox, BoxLayout.Y_AXIS));
        JLabel n1 = new JLabel(currentUser.getDisplayName());
        n1.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 12)); n1.setForeground(UITheme.TXT_BRIGHT);
        JLabel n2 = new JLabel("@" + currentUser.getUsername() + " [ONLINE]");
        n2.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 10)); n2.setForeground(UITheme.SUCCESS);
        nameBox.add(n1); nameBox.add(n2);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0)); acts.setOpaque(false);
        JButton bSet = iconBtn("[⚙]"); bSet.addActionListener(e -> new UserManagerForm(this,currentUser).setVisible(true));
        JButton bOut = iconBtn("[x]"); bOut.addActionListener(e -> logout());
        acts.add(bSet); acts.add(bOut);

        userBar.add(avt, BorderLayout.WEST);
        userBar.add(nameBox, BorderLayout.CENTER);
        userBar.add(acts, BorderLayout.EAST);

        // ── Search ──
        JPanel searchRow = new JPanel(new BorderLayout(4,0));
        searchRow.setBackground(UITheme.BG_PANEL);
        searchRow.setBorder(new EmptyBorder(8,10,4,10));
        JLabel sico = new JLabel("> ");
        sico.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 12));
        sico.setForeground(UITheme.AMBER);
        txtSearchSidebar = new JTextField();
        txtSearchSidebar.setBackground(UITheme.BG_INPUT);
        txtSearchSidebar.setForeground(UITheme.TXT_BRIGHT);
        txtSearchSidebar.setCaretColor(UITheme.AMBER);
        txtSearchSidebar.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 12));
        txtSearchSidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1), new EmptyBorder(5,6,5,6)));
        txtSearchSidebar.setToolTipText("Search...");
        txtSearchSidebar.addActionListener(e -> doSearch());
        searchRow.add(sico, BorderLayout.WEST);
        searchRow.add(txtSearchSidebar, BorderLayout.CENTER);

        // ── Tabs ──
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_PANEL); tabs.setForeground(UITheme.TXT_MED);
        tabs.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        UIManager.put("TabbedPane.selected", UITheme.BG_SEL);

        roomListPanel = new JPanel(); roomListPanel.setLayout(new BoxLayout(roomListPanel, BoxLayout.Y_AXIS));
        roomListPanel.setBackground(UITheme.BG_PANEL);
        JScrollPane rs = new JScrollPane(roomListPanel);
        rs.setBorder(null); rs.getViewport().setBackground(UITheme.BG_PANEL);

        friendListPanel = new JPanel(); friendListPanel.setLayout(new BoxLayout(friendListPanel, BoxLayout.Y_AXIS));
        friendListPanel.setBackground(UITheme.BG_PANEL);
        JScrollPane fs = new JScrollPane(friendListPanel);
        fs.setBorder(null); fs.getViewport().setBackground(UITheme.BG_PANEL);

        tabs.addTab("/rooms", rs);
        tabs.addTab("/users", fs);

        // ── Add room ──
        JPanel addRow = new JPanel(new BorderLayout());
        addRow.setBackground(UITheme.BG_DEEP);
        addRow.setBorder(new EmptyBorder(6,10,6,10));
        JButton bAdd = new JButton("+ mkdir /room") {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getModel().isRollover() ? UITheme.AMBER_SOFT : UITheme.BG_DEEP);
                g.fillRect(0,0,getWidth(),getHeight());
                g.setFont(getFont()); g.setColor(UITheme.TXT_DIM);
                g.drawString(getText(), 0, g.getFontMetrics().getAscent()+4);
            }
        };
        bAdd.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        bAdd.setContentAreaFilled(false); bAdd.setBorderPainted(false); bAdd.setFocusPainted(false);
        bAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bAdd.addActionListener(e -> { new RoomManagerForm(this,currentUser).setVisible(true); loadRoomList(); });
        addRow.add(bAdd, BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout()); center.setBackground(UITheme.BG_PANEL);
        center.add(searchRow, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        center.add(addRow, BorderLayout.SOUTH);

        p.add(userBar, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // ── CHAT AREA ─────────────────────────────────────────────────
    private JPanel buildChatArea() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_MAIN);

        // ── Top bar ──
        JPanel topBar = new JPanel(new BorderLayout(10,0));
        topBar.setBackground(UITheme.BG_DEEP);
        topBar.setBorder(new EmptyBorder(0,16,0,16));
        topBar.setPreferredSize(new Dimension(0,48));

        // Amber accent line bên trái
        JPanel accentBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.AMBER); g.fillRect(0,8,3,getHeight()-16);
            }
        };
        accentBar.setOpaque(false); accentBar.setPreferredSize(new Dimension(10,0));

        JPanel titles = new JPanel(); titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        lblChatTitle = new JLabel("# General");
        lblChatTitle.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 14));
        lblChatTitle.setForeground(UITheme.AMBER);
        lblChatSub = new JLabel("Phong chat chung");
        lblChatSub.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 10));
        lblChatSub.setForeground(UITheme.TXT_DIM);
        titles.add(lblChatTitle); titles.add(lblChatSub);

        JPanel topActs = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); topActs.setOpaque(false);
        JButton bSearch = iconBtn("[search]"); bSearch.addActionListener(e -> searchInChat());
        JButton bManage = iconBtn("[manage]"); bManage.addActionListener(e -> { new RoomManagerForm(this,currentUser).setVisible(true); loadRoomList(); });
        topActs.add(bSearch); topActs.add(bManage);

        topBar.add(accentBar, BorderLayout.WEST);
        topBar.add(titles, BorderLayout.CENTER);
        topBar.add(topActs, BorderLayout.EAST);

        // ── Messages ──
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(UITheme.BG_MAIN);
        messagesPanel.setBorder(new EmptyBorder(10,14,10,14));
        messagesScroll = new JScrollPane(messagesPanel);
        messagesScroll.setBorder(null);
        messagesScroll.getViewport().setBackground(UITheme.BG_MAIN);
        messagesScroll.getVerticalScrollBar().setUnitIncrement(20);

        // ── Input area ──
        JPanel inputArea = new JPanel(new BorderLayout(8,0));
        inputArea.setBackground(UITheme.BG_DEEP);
        inputArea.setBorder(new EmptyBorder(10,16,10,16));

        // Prompt label
        JLabel prompt = new JLabel("> ");
        prompt.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 14));
        prompt.setForeground(UITheme.AMBER);

        txtInput = new JTextField();
        txtInput.setBackground(UITheme.BG_INPUT);
        txtInput.setForeground(UITheme.TXT_BRIGHT);
        txtInput.setCaretColor(UITheme.AMBER);
        txtInput.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 13));
        txtInput.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_LIT, 1),
            new EmptyBorder(7,10,7,10)));
        txtInput.addActionListener(e -> sendMessage());

        JButton bSend = new JButton("[SEND]") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setColor(getModel().isRollover() ? UITheme.AMBER : UITheme.AMBER_DIM);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UITheme.BG_DEEP); g2.setFont(getFont());
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        bSend.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 12));
        bSend.setContentAreaFilled(false); bSend.setBorderPainted(false); bSend.setFocusPainted(false);
        bSend.setPreferredSize(new Dimension(80,38));
        bSend.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bSend.addActionListener(e -> sendMessage());

        inputArea.add(prompt, BorderLayout.WEST);
        inputArea.add(txtInput, BorderLayout.CENTER);
        inputArea.add(bSend, BorderLayout.EAST);

        p.add(topBar, BorderLayout.NORTH);
        p.add(messagesScroll, BorderLayout.CENTER);
        p.add(inputArea, BorderLayout.SOUTH);
        return p;
    }

    // ── MEMBERS PANEL ─────────────────────────────────────────────
    private JPanel buildMembersPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_PANEL);
        p.setPreferredSize(new Dimension(195,0));
        p.setBorder(BorderFactory.createMatteBorder(0,1,0,0,UITheme.BORDER));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DEEP);
        header.setBorder(new EmptyBorder(12,12,10,12));
        JLabel t = new JLabel("/who");
        t.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 11));
        t.setForeground(UITheme.AMBER);
        header.add(t, BorderLayout.WEST);

        memberListPanel = new JPanel(); memberListPanel.setLayout(new BoxLayout(memberListPanel, BoxLayout.Y_AXIS));
        memberListPanel.setBackground(UITheme.BG_PANEL);
        JScrollPane sc = new JScrollPane(memberListPanel);
        sc.setBorder(null); sc.getViewport().setBackground(UITheme.BG_PANEL);

        p.add(header, BorderLayout.NORTH);
        p.add(sc, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  DATA LOADERS (giống cũ, chỉ style khác)
    // ═══════════════════════════════════════════════════════════════
    private void loadRoomList() {
        roomListPanel.removeAll();
        roomListPanel.add(UITheme.sectionLabel("CHANNELS"));
        List<Room> rooms = AppDatabase.get().getAllRooms();
        for (Room r : rooms) roomListPanel.add(roomItem(r));
        roomListPanel.add(Box.createVerticalGlue());
        roomListPanel.revalidate(); roomListPanel.repaint();
    }

    private void loadFriendList() {
        friendListPanel.removeAll();
        friendListPanel.add(UITheme.sectionLabel("ONLINE USERS"));
        List<User> users = AppDatabase.get().getAllUsers();
        for (User u : users)
            if (!u.getUsername().equals(currentUser.getUsername()))
                friendListPanel.add(friendItem(u));
        friendListPanel.add(Box.createVerticalGlue());
        friendListPanel.revalidate(); friendListPanel.repaint();
    }

    private void loadMessages() {
        List<Message> msgs = isPrivateMode
            ? AppDatabase.get().getPrivateMessages(currentUser.getUsername(), currentPrivateUser)
            : AppDatabase.get().getRoomMessages(currentRoom);

        messagesPanel.removeAll();
        for (Message m : msgs) renderBubble(m);
        messagesPanel.revalidate(); messagesPanel.repaint();
        scrollBottom();
    }

    private void loadMemberList() {
        memberListPanel.removeAll();
        List<User> users = AppDatabase.get().getAllUsers();
        for (User u : users) {
            JPanel item = new JPanel(new BorderLayout(6,0));
            item.setBackground(UITheme.BG_PANEL);
            item.setBorder(new EmptyBorder(5,12,5,12));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            // Status indicator
            boolean online = "online".equals(u.getStatus());
            boolean busy   = "busy".equals(u.getStatus());
            JLabel dot = new JLabel(online ? "●" : busy ? "◐" : "○");
            dot.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 10));
            dot.setForeground(UITheme.statusColor(u.getStatus()));

            JLabel name = new JLabel(u.getUsername());
            name.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
            name.setForeground(online ? UITheme.TXT_BRIGHT : UITheme.TXT_DIM);

            item.add(dot, BorderLayout.WEST);
            item.add(name, BorderLayout.CENTER);
            memberListPanel.add(item);
        }
        memberListPanel.revalidate(); memberListPanel.repaint();
    }

    // ═══════════════════════════════════════════════════════════════
    //  RENDER MESSAGE BUBBLE — kiểu terminal log
    // ═══════════════════════════════════════════════════════════════
    private void renderBubble(Message msg) {
        boolean self = currentUser.getUsername().equals(msg.getSenderUsername());
        String time  = msg.getSentAt()!=null ? new SimpleDateFormat("HH:mm:ss").format(msg.getSentAt()) : "??:??:??";
        String sender = msg.getSenderUsername()!=null ? msg.getSenderUsername() : "unknown";
        String display = msg.getSenderDisplayName()!=null ? msg.getSenderDisplayName() : sender;

        // Row toàn chiều rộng
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(self ? UITheme.BUBBLE_SELF : UITheme.BUBBLE_OTHER);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,self?3:0,0,self?0:3,
                self ? UITheme.AMBER : UITheme.BORDER_LIT),
            new EmptyBorder(6,10,6,10)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Header: [HH:mm:ss] <username>
        JLabel header = new JLabel(
            "[" + time + "] " +
            (self ? "<" + sender + ">" : " " + sender) +
            (self ? " (you)" : "")
        );
        header.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 10));
        header.setForeground(self ? UITheme.AMBER : UITheme.TXT_DIM);
        header.setAlignmentX(LEFT_ALIGNMENT);

        // Nội dung: > text
        JTextArea content = new JTextArea((self ? "  " : "  ") + msg.getContent());
        content.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 13));
        content.setForeground(self ? UITheme.TXT_BRIGHT : new Color(0xCCC0A0));
        content.setBackground(self ? UITheme.BUBBLE_SELF : UITheme.BUBBLE_OTHER);
        content.setLineWrap(true); content.setWrapStyleWord(true);
        content.setEditable(false); content.setOpaque(false);
        content.setBorder(null);
        content.setAlignmentX(LEFT_ALIGNMENT);

        row.add(header);
        row.add(Box.createVerticalStrut(2));
        row.add(content);

        // Context menu
        MouseAdapter ctx = new MouseAdapter() {
            public void mousePressed(MouseEvent e)  { if(e.isPopupTrigger()) showCtx(e,msg); }
            public void mouseReleased(MouseEvent e) { if(e.isPopupTrigger()) showCtx(e,msg); }
        };
        row.addMouseListener(ctx); content.addMouseListener(ctx);

        // Separator line
        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BORDER); g.drawLine(0,0,getWidth(),0);
            }
        };
        sep.setOpaque(false); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        sep.setPreferredSize(new Dimension(0,1));

        messagesPanel.add(row);
        messagesPanel.add(sep);
        messagesPanel.add(Box.createVerticalStrut(1));
    }

    private void showCtx(MouseEvent e, Message msg) {
        JPopupMenu m = new JPopupMenu();
        m.setBackground(UITheme.BG_PANEL);
        if (currentUser.getUsername().equals(msg.getSenderUsername())) {
            JMenuItem edit = new JMenuItem("[edit] Sua tin nhan");
            edit.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
            edit.addActionListener(ae -> {
                String nc = JOptionPane.showInputDialog(this,"Noi dung moi:",msg.getContent());
                if (nc!=null&&!nc.trim().isEmpty())
                    if (AppDatabase.get().editMessage(msg.getId(),nc.trim(),currentUser.getUsername()))
                        loadMessages();
            });
            JMenuItem del = new JMenuItem("[del] Xoa tin nhan");
            del.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
            del.addActionListener(ae -> {
                if (JOptionPane.showConfirmDialog(this,"Xac nhan xoa?","",JOptionPane.YES_NO_OPTION)==0)
                    if (AppDatabase.get().deleteMessage(msg.getId(),currentUser.getUsername()))
                        loadMessages();
            });
            m.add(edit); m.add(del); m.addSeparator();
        }
        JMenuItem copy = new JMenuItem("[cp] Sao chep");
        copy.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        copy.addActionListener(ae -> Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new java.awt.datatransfer.StringSelection(msg.getContent()),null));
        m.add(copy);
        m.show(e.getComponent(), e.getX(), e.getY());
    }

    // ═══════════════════════════════════════════════════════════════
    //  ACTIONS (giống hoàn toàn bản cũ)
    // ═══════════════════════════════════════════════════════════════
    private void sendMessage() {
        String text = txtInput.getText().trim();
        if (text.isEmpty()) return;

        Message msg = new Message(currentUser.getUsername(), currentUser.getDisplayName(),
                                  isPrivateMode ? null : currentRoom, text);
        if (isPrivateMode) msg.setReceiverUsername(currentPrivateUser);

        AppDatabase.get().sendMessage(msg);

        if (chatClient!=null && chatClient.isConnected()) {
            if (isPrivateMode) chatClient.sendPrivate(currentPrivateUser, text);
            else chatClient.sendRoom(currentRoom, text);
        }

        txtInput.setText("");
        loadMessages();
    }

    private void searchInChat() {
        String kw = JOptionPane.showInputDialog(this,"Search keyword:","");
        if (kw==null||kw.trim().isEmpty()) return;
        List<Message> found = AppDatabase.get().searchMessages(kw.trim(), currentRoom);
        if (found.isEmpty()) { JOptionPane.showMessageDialog(this,">> No results for: "+kw); return; }
        messagesPanel.removeAll();
        for (Message m : found) renderBubble(m);
        messagesPanel.revalidate(); messagesPanel.repaint();
        lblChatSub.setText(">> search: \""+kw+"\" — "+found.size()+" results");
    }

    private void doSearch() {
        String kw = txtSearchSidebar.getText().trim();
        if (kw.isEmpty()) { loadRoomList(); loadFriendList(); return; }
        friendListPanel.removeAll();
        friendListPanel.add(UITheme.sectionLabel("RESULTS"));
        AppDatabase.get().searchUsers(kw).forEach(u -> friendListPanel.add(friendItem(u)));
        friendListPanel.revalidate(); friendListPanel.repaint();
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this,"Dang xuat?","",JOptionPane.YES_NO_OPTION)==0) {
            if (refreshTimer!=null) refreshTimer.cancel();
            if (chatClient!=null) chatClient.logout();
            AppDatabase.get().updateStatus(currentUser.getUsername(),"offline");
            dispose();
            new LoginForm().setVisible(true);
        }
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask(){
            public void run() { SwingUtilities.invokeLater(()-> loadMemberList()); }
        }, 5000, 5000);
    }

    // ═══════════════════════════════════════════════════════════════
    //  SIDEBAR ITEMS
    // ═══════════════════════════════════════════════════════════════
    private JPanel roomItem(Room r) {
        boolean sel = !isPrivateMode && r.getRoomName().equals(currentRoom);
        JPanel p = new JPanel(new BorderLayout(4,0));
        p.setBackground(sel ? UITheme.BG_SEL : UITheme.BG_PANEL);
        p.setBorder(new EmptyBorder(6,10,6,10));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        if (sel) {
            // Accent left border
            p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,3,0,0,UITheme.AMBER),
                new EmptyBorder(6,8,6,8)));
        }

        JLabel prefix = new JLabel("#");
        prefix.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 12));
        prefix.setForeground(sel ? UITheme.AMBER : UITheme.TXT_DIM);

        JLabel lbl = new JLabel(" " + r.getRoomName());
        lbl.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 12));
        lbl.setForeground(sel ? UITheme.TXT_BRIGHT : UITheme.TXT_MED);

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        inner.setOpaque(false); inner.add(prefix); inner.add(lbl);
        p.add(inner, BorderLayout.CENTER);

        p.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                isPrivateMode=false; currentRoom=r.getRoomName();
                lblChatTitle.setText("# " + r.getRoomName());
                lblChatSub.setText(r.getDescription()!=null?r.getDescription():"channel");
                loadMessages(); loadRoomList(); loadMemberList();
            }
            public void mouseEntered(MouseEvent e) { if(!sel){ p.setBackground(UITheme.BG_HOVER); p.repaint(); } }
            public void mouseExited(MouseEvent e)  { if(!sel){ p.setBackground(UITheme.BG_PANEL); p.repaint(); } }
        });
        return p;
    }

    private JPanel friendItem(User u) {
        JPanel p = new JPanel(new BorderLayout(6,0));
        p.setBackground(UITheme.BG_PANEL);
        p.setBorder(new EmptyBorder(5,10,5,10));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        boolean on = "online".equals(u.getStatus());
        JLabel dot = new JLabel(on?"●":"○");
        dot.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 9));
        dot.setForeground(UITheme.statusColor(u.getStatus()));

        JLabel name = new JLabel(" " + u.getUsername());
        name.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 12));
        name.setForeground(on ? UITheme.TXT_BRIGHT : UITheme.TXT_DIM);

        p.add(dot, BorderLayout.WEST);
        p.add(name, BorderLayout.CENTER);

        p.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e) {
                isPrivateMode=true; currentPrivateUser=u.getUsername();
                lblChatTitle.setText("@" + u.getUsername());
                lblChatSub.setText("private  |  " + u.getDisplayName() + "  |  " + u.getStatus());
                loadMessages();
                memberListPanel.removeAll(); memberListPanel.revalidate();
            }
            public void mouseEntered(MouseEvent e) { p.setBackground(UITheme.BG_HOVER); }
            public void mouseExited(MouseEvent e)  { p.setBackground(UITheme.BG_PANEL); }
        });
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════
    private JButton iconBtn(String label) {
        JButton b = new JButton(label);
        b.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 10));
        b.setForeground(UITheme.TXT_DIM);
        b.setBackground(null); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setForeground(UITheme.AMBER); }
            public void mouseExited(MouseEvent e) { b.setForeground(UITheme.TXT_DIM); }
        });
        return b;
    }

    private void scrollBottom() {
        SwingUtilities.invokeLater(()->
            messagesScroll.getVerticalScrollBar().setValue(messagesScroll.getVerticalScrollBar().getMaximum()));
    }
}
