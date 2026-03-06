package chatapp.ui;

import chatapp.server.ChatServer;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ServerAdminForm extends JFrame {

    private JTextArea  logArea;
    private JButton    btnStart, btnStop;
    private JLabel     lblStatus, lblCount;
    private ChatServer server;
    private javax.swing.Timer statTimer;

    public ServerAdminForm() {
        super("[ CHATAPP SERVER — CONTROL TERMINAL ]");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 560); setLocationRelativeTo(null);
        build();
        log("ChatApp Server Control Terminal v2.0");
        log("Press [START SERVER] to begin accepting connections.");
        log("Demo accounts: admin/admin123  alice/alice123  bob/bob123");
        log("─────────────────────────────────────────────────────────────");
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DEEP);

        // Top
        JPanel top = new JPanel(new BorderLayout(12,0));
        top.setBackground(UITheme.BG_PANEL);
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_LIT),
            new EmptyBorder(10,16,10,16)));
        JLabel ico = new JLabel("█ ChatApp Server");
        ico.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,16)); ico.setForeground(UITheme.AMBER);
        JPanel sr = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT,14,0)); sr.setOpaque(false);
        lblCount  = new JLabel("connections: 0");
        lblCount.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,11)); lblCount.setForeground(UITheme.TXT_DIM);
        lblStatus = new JLabel("● OFFLINE");
        lblStatus.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,12)); lblStatus.setForeground(UITheme.DANGER);
        sr.add(lblCount); sr.add(lblStatus);
        top.add(ico,BorderLayout.WEST); top.add(sr,BorderLayout.EAST);

        JPanel infoStrip = new JPanel(new GridLayout(1,3,1,0));
        infoStrip.setBackground(UITheme.BORDER);
        infoStrip.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER));
        infoStrip.add(infoCard("HOST","localhost"));
        infoStrip.add(infoCard("PORT",String.valueOf(ChatServer.PORT)));
        infoStrip.add(infoCard("PROTOCOL","TCP Socket"));
        JPanel topSec = new JPanel(new BorderLayout());
        topSec.add(top,BorderLayout.NORTH); topSec.add(infoStrip,BorderLayout.SOUTH);

        // Log
        logArea = new JTextArea();
        logArea.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        logArea.setBackground(UITheme.BG_DEEP); logArea.setForeground(UITheme.AMBER);
        logArea.setCaretColor(UITheme.AMBER); logArea.setEditable(false); logArea.setLineWrap(true);
        logArea.setBorder(new EmptyBorder(10,14,10,14));
        JScrollPane sc = new JScrollPane(logArea);
        sc.setBorder(null); sc.getViewport().setBackground(UITheme.BG_DEEP);

        // Controls
        JPanel ctrl = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER,10,10));
        ctrl.setBackground(UITheme.BG_PANEL);
        ctrl.setBorder(BorderFactory.createMatteBorder(1,0,0,0,UITheme.BORDER_LIT));
        btnStart = ctrlBtn("[ START SERVER ]",UITheme.SUCCESS);
        btnStop  = ctrlBtn("[ STOP SERVER  ]",UITheme.DANGER);
        JButton bClr   = ctrlBtn("[ CLEAR LOG    ]",UITheme.TXT_DIM);
        JButton bLogin = ctrlBtn("[ OPEN CLIENT  ]",UITheme.AMBER_DIM);
        btnStop.setEnabled(false);
        btnStart.addActionListener(e->startServer());
        btnStop.addActionListener(e->stopServer());
        bClr.addActionListener(e->logArea.setText(""));
        bLogin.addActionListener(e->new LoginForm().setVisible(true));
        ctrl.add(btnStart); ctrl.add(btnStop); ctrl.add(bClr); ctrl.add(bLogin);

        root.add(topSec,BorderLayout.NORTH);
        root.add(sc,BorderLayout.CENTER);
        root.add(ctrl,BorderLayout.SOUTH);
        setContentPane(root);

        statTimer = new javax.swing.Timer(2000,e->{ if(server!=null) lblCount.setText("connections: "+server.getClients().size()); });
        statTimer.start();
    }

    private void startServer() {
        server = new ChatServer();
        new Thread(()->server.start(),"Server").start();
        btnStart.setEnabled(false); btnStop.setEnabled(true);
        lblStatus.setText("● ONLINE"); lblStatus.setForeground(UITheme.SUCCESS);
        log(">> Server started on port "+ChatServer.PORT);
    }

    private void stopServer() {
        if(server!=null) server.stop();
        btnStart.setEnabled(true); btnStop.setEnabled(false);
        lblStatus.setText("● OFFLINE"); lblStatus.setForeground(UITheme.DANGER);
        log(">> Server stopped.");
    }

    private void log(String s) {
        SwingUtilities.invokeLater(()->{
            logArea.append("["+new SimpleDateFormat("HH:mm:ss").format(new Date())+"] "+s+"\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private JPanel infoCard(String label, String value) {
        JPanel c=new JPanel(new GridLayout(2,1,0,2));
        c.setBackground(UITheme.BG_PANEL); c.setBorder(new EmptyBorder(8,14,8,14));
        JLabel l=new JLabel(label); l.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,9)); l.setForeground(UITheme.TXT_DIM);
        JLabel v=new JLabel(value); v.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,12)); v.setForeground(UITheme.TXT_BRIGHT);
        c.add(l); c.add(v); return c;
    }

    private JButton ctrlBtn(String t, Color fg) {
        JButton b=new JButton(t){
            @Override protected void paintComponent(Graphics g){
                g.setColor(getModel().isRollover()?UITheme.BG_HOVER:UITheme.BG_PANEL);
                g.fillRect(0,0,getWidth(),getHeight());
                Graphics2D g2=(Graphics2D)g;
                g2.setColor(getModel().isEnabled()?UITheme.BORDER_LIT:UITheme.BORDER);
                g2.drawRect(0,0,getWidth()-1,getHeight()-1);
                g.setFont(getFont()); g.setColor(getModel().isEnabled()?fg:UITheme.TXT_DIM);
                FontMetrics fm=g.getFontMetrics();
                g.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,12)); b.setForeground(fg);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(160,38));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
