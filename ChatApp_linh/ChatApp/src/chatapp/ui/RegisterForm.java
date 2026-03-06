package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class RegisterForm extends JDialog {

    private JTextField     txtUser, txtName, txtEmail;
    private JPasswordField txtPass, txtConfirm;
    private JLabel         lblStatus;

    public RegisterForm(JFrame owner) {
        super(owner, "[ REGISTER NEW USER ]", true);
        setSize(420, 500);
        setLocationRelativeTo(owner);
        setResizable(false);
        build();
    }

    private void build() {
        JPanel root = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BG_PANEL); g.fillRect(0,0,getWidth(),getHeight());
                // scanlines
                g.setColor(new Color(0,0,0,15));
                for (int y=0; y<getHeight(); y+=4) g.drawLine(0,y,getWidth(),y);
            }
        };
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(20,30,20,30));

        JLabel header = new JLabel("┌── CREATE ACCOUNT ──────────────────────┐");
        header.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        header.setForeground(UITheme.BORDER_LIT); header.setAlignmentX(CENTER_ALIGNMENT);
        root.add(header);

        JLabel title = new JLabel("  $ REGISTER NEW USER SESSION");
        title.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 13));
        title.setForeground(UITheme.AMBER); title.setAlignmentX(CENTER_ALIGNMENT);
        root.add(title); root.add(Box.createVerticalStrut(16));

        txtName    = addRow(root, "DISPLAY NAME *");
        txtUser    = addRow(root, "USERNAME *");
        txtEmail   = addRow(root, "EMAIL (optional)");
        txtPass    = addPassRow(root, "PASSWORD *");
        txtConfirm = addPassRow(root, "CONFIRM PASSWORD *");

        root.add(Box.createVerticalStrut(10));
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        lblStatus.setForeground(UITheme.DANGER); lblStatus.setAlignmentX(CENTER_ALIGNMENT);
        root.add(lblStatus); root.add(Box.createVerticalStrut(8));

        JButton btnOk = UITheme.primaryBtn("[ CONFIRM REGISTRATION ]");
        btnOk.addActionListener(e -> doRegister());
        root.add(btnOk);
        root.add(Box.createVerticalStrut(4));

        JLabel footer = new JLabel("└────────────────────────────────────────┘");
        footer.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 11));
        footer.setForeground(UITheme.BORDER_LIT); footer.setAlignmentX(CENTER_ALIGNMENT);
        root.add(footer);

        setContentPane(root);
    }

    private JTextField addRow(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 10));
        l.setForeground(UITheme.TXT_MED); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tf = UITheme.roundedField(34);
        tf.setBackground(UITheme.BG_INPUT); tf.setForeground(UITheme.AMBER);
        tf.setCaretColor(UITheme.AMBER);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(tf); p.add(Box.createVerticalStrut(9));
        return tf;
    }

    private JPasswordField addPassRow(JPanel p, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 10));
        l.setForeground(UITheme.TXT_MED); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField pf = new JPasswordField();
        pf.setFont(new Font(UITheme.FONT_MONO, Font.PLAIN, 13));
        pf.setBackground(UITheme.BG_INPUT); pf.setForeground(UITheme.AMBER);
        pf.setCaretColor(UITheme.AMBER); pf.setEchoChar('█');
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1), new EmptyBorder(5,10,5,10)));
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(3)); p.add(pf); p.add(Box.createVerticalStrut(9));
        return pf;
    }

    private void doRegister() {
        String name = txtName.getText().trim();
        String user = txtUser.getText().trim();
        String mail = txtEmail.getText().trim();
        String pass = new String(txtPass.getPassword());
        String conf = new String(txtConfirm.getPassword());

        if (name.isEmpty()||user.isEmpty()||pass.isEmpty()) {
            setStatus(">> ERROR: Fill required fields (*)", UITheme.DANGER); return;
        }
        if (!pass.equals(conf)) {
            setStatus(">> ERROR: Passwords do not match", UITheme.DANGER); return;
        }
        if (pass.length()<4) {
            setStatus(">> ERROR: Password min 4 chars", UITheme.DANGER); return;
        }
        if (AppDatabase.get().usernameExists(user)) {
            setStatus(">> ERROR: Username already taken", UITheme.DANGER); return;
        }

        User u = new User();
        u.setUsername(user); u.setPassword(pass);
        u.setDisplayName(name); u.setEmail(mail.isEmpty()?null:mail);

        if (AppDatabase.get().addUser(u)) {
            JOptionPane.showMessageDialog(this,
                ">> REGISTRATION SUCCESSFUL\n>> Username: " + user,
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            setStatus(">> ERROR: Registration failed", UITheme.DANGER);
        }
    }

    private void setStatus(String t, Color c) { lblStatus.setText(t); lblStatus.setForeground(c); }
}
