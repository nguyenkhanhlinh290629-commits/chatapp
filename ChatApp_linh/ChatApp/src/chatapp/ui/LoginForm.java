package chatapp.ui;

import chatapp.client.ChatClient;
import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginForm extends JFrame {

    private JTextField     txtUser;
    private JPasswordField txtPass;
    private JLabel         lblStatus;
    private JButton        btnLogin;
    private int            cursorTick = 0;
    private Timer          blinkTimer;

    public LoginForm() {
        super("ChatApp Terminal v2.0");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                // Nền gradient đậm dần từ trên xuống
                g2.setPaint(new GradientPaint(0,0,UITheme.BG_PANEL,0,getHeight(),UITheme.BG_DEEP));
                g2.fillRect(0,0,getWidth(),getHeight());
                // Scanline effect nhẹ
                g2.setColor(new Color(0,0,0,20));
                for (int y=0; y<getHeight(); y+=4) g2.drawLine(0,y,getWidth(),y);
            }
        };
        root.setBorder(new EmptyBorder(40,60,40,60));

        // ── Header ASCII ──────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        // ASCII box border
        JLabel ascii1 = monoLabel("┌─────────────────────────────────────────┐");
        JLabel ascii2 = monoLabel("│   ██████╗██╗  ██╗ █████╗ ████████╗     │");
        JLabel ascii3 = monoLabel("│  ██╔════╝██║  ██║██╔══██╗╚══██╔══╝     │");
        JLabel ascii4 = monoLabel("│  ██║     ███████║███████║   ██║         │");
        JLabel ascii5 = monoLabel("│  ██║     ██╔══██║██╔══██║   ██║         │");
        JLabel ascii6 = monoLabel("│  ╚██████╗██║  ██║██║  ██║   ██║  APP   │");
        JLabel ascii7 = monoLabel("│   ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝       │");
        JLabel ascii8 = monoLabel("└─────────────────────────────────────────┘");
        for (JLabel l : new JLabel[]{ascii1,ascii2,ascii3,ascii4,ascii5,ascii6,ascii7,ascii8}) {
            l.setAlignmentX(CENTER_ALIGNMENT);
            header.add(l);
        }
        header.add(Box.createVerticalStrut(6));
        JLabel ver = monoLabel("[ Messaging System v2.0 — Secure Terminal Login ]");
        ver.setForeground(UITheme.TXT_DIM); ver.setAlignmentX(CENTER_ALIGNMENT);
        header.add(ver);

        // ── Form ─────────────────────────────────────────────────────
        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setOpaque(false);
        formWrap.setBorder(new EmptyBorder(20,0,0,0));

        JPanel form = new JPanel();
        form.setBackground(UITheme.BG_PANEL);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_LIT, 1),
            new EmptyBorder(20,30,20,30)));

        JLabel prompt = monoLabel("$ AUTHENTICATE USER");
        prompt.setForeground(UITheme.AMBER); prompt.setAlignmentX(CENTER_ALIGNMENT);
        form.add(prompt); form.add(Box.createVerticalStrut(16));

        form.add(termLabel("LOGIN:")); form.add(Box.createVerticalStrut(4));
        txtUser = termField(38); form.add(txtUser);
        form.add(Box.createVerticalStrut(10));

        form.add(termLabel("PASSWORD:")); form.add(Box.createVerticalStrut(4));
        txtPass = new JPasswordField();
        txtPass.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 13));
        txtPass.setBackground(UITheme.BG_INPUT); txtPass.setForeground(UITheme.AMBER);
        txtPass.setCaretColor(UITheme.AMBER); txtPass.setEchoChar('█');
        txtPass.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            new EmptyBorder(5,10,5,10)));
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(txtPass);
        form.add(Box.createVerticalStrut(16));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        lblStatus.setForeground(UITheme.DANGER); lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        form.add(lblStatus); form.add(Box.createVerticalStrut(8));

        btnLogin = UITheme.primaryBtn("[ ENTER SYSTEM ]");
        form.add(btnLogin); form.add(Box.createVerticalStrut(8));

        JButton btnReg = new JButton("[ REGISTER NEW USER ]") {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getModel().isRollover() ? UITheme.AMBER_SOFT : UITheme.BG_PANEL);
                g.fillRect(0,0,getWidth(),getHeight());
                ((Graphics2D)g).setColor(UITheme.TXT_DIM);
                ((Graphics2D)g).drawRect(0,0,getWidth()-1,getHeight()-1);
                g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.setColor(getModel().isRollover() ? UITheme.AMBER : UITheme.TXT_MED);
                g.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        btnReg.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 11));
        btnReg.setContentAreaFilled(false); btnReg.setBorderPainted(false); btnReg.setFocusPainted(false);
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE,36)); btnReg.setAlignmentX(LEFT_ALIGNMENT);
        btnReg.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(btnReg);
        form.add(Box.createVerticalStrut(12));

        boolean demo = !AppDatabase.get().isUsingRealDB();
        JLabel modeLabel = monoLabel(demo ? ">> MODE: IN-MEMORY DEMO  [SQL Server: OFFLINE]"
                                          : ">> MODE: SQL SERVER CONNECTED  [STATUS: OK]");
        modeLabel.setForeground(demo ? UITheme.WARNING : UITheme.SUCCESS);
        modeLabel.setAlignmentX(CENTER_ALIGNMENT);
        form.add(modeLabel);

        formWrap.add(form);

        root.add(header, BorderLayout.NORTH);
        root.add(formWrap, BorderLayout.CENTER);
        setContentPane(root);

        // Events
        btnLogin.addActionListener(e -> doLogin());
        btnReg.addActionListener(e -> new RegisterForm(this).setVisible(true));
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) doLogin(); }
        };
        txtUser.addKeyListener(enter); txtPass.addKeyListener(enter);

        // Blink cursor effect cho status label
        blinkTimer = new Timer(800, e -> {
            cursorTick++;
            if (lblStatus.getText().equals(" "))
                lblStatus.setText(cursorTick%2==0 ? "▌" : " ");
        });
        blinkTimer.start();
    }

    private JLabel monoLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 12));
        l.setForeground(UITheme.AMBER);
        return l;
    }

    private JLabel termLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 11));
        l.setForeground(UITheme.TXT_MED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField termField(int h) {
        JTextField tf = new JTextField();
        tf.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 13));
        tf.setBackground(UITheme.BG_INPUT); tf.setForeground(UITheme.AMBER);
        tf.setCaretColor(UITheme.AMBER);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1), new EmptyBorder(5,10,5,10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private void doLogin() {
        blinkTimer.stop();
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword()).trim();
        if (u.isEmpty()||p.isEmpty()) { lblStatus.setText(">> ERROR: Missing credentials"); return; }
        btnLogin.setEnabled(false);
        lblStatus.setText(">> Authenticating...");
        lblStatus.setForeground(UITheme.AMBER);

        new SwingWorker<User,Void>() {
            @Override protected User doInBackground() { return AppDatabase.get().login(u,p); }
            @Override protected void done() {
                try {
                    User usr = get();
                    if (usr==null) {
                        lblStatus.setText(">> ACCESS DENIED: Invalid credentials");
                        lblStatus.setForeground(UITheme.DANGER);
                        btnLogin.setEnabled(true);
                    } else {
                        lblStatus.setText(">> ACCESS GRANTED. Loading...");
                        lblStatus.setForeground(UITheme.SUCCESS);
                        ChatClient client = new ChatClient(null);
                        client.connect();
                        new MainChatForm(usr, client).setVisible(true);
                        dispose();
                    }
                } catch (Exception ex) {
                    lblStatus.setText(">> SYSTEM ERROR: "+ex.getMessage());
                    lblStatus.setForeground(UITheme.DANGER);
                    btnLogin.setEnabled(true);
                }
            }
        }.execute();
    }
}
