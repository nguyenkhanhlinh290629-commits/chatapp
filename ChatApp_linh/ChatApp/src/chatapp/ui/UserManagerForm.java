package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class UserManagerForm extends JDialog {

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtUser, txtName, txtEmail, txtPass, txtSearch;
    private JLabel            lblStatus;
    private List<User>        data;
    private final User        me;

    public UserManagerForm(JFrame parent, User me) {
        super(parent, "[ USER MANAGEMENT CONSOLE ]", true);
        this.me = me;
        setSize(940, 580); setLocationRelativeTo(parent);
        build(); load();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBackground(UITheme.BG_MAIN); root.setBorder(new EmptyBorder(14,14,14,14));

        // ── Top bar ──
        JPanel top = new JPanel(new BorderLayout(10,0)); top.setBackground(UITheme.BG_MAIN);
        JLabel title = new JLabel("> USER MANAGEMENT");
        title.setFont(new Font(UITheme.FONT_MONO, Font.BOLD, 16)); title.setForeground(UITheme.AMBER);
        JPanel sRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); sRow.setBackground(UITheme.BG_MAIN);
        txtSearch = new JTextField(18);
        txtSearch.setBackground(UITheme.BG_INPUT); txtSearch.setForeground(UITheme.TXT_BRIGHT);
        txtSearch.setCaretColor(UITheme.AMBER); txtSearch.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER,1), new EmptyBorder(4,8,4,8)));
        JButton bS = UITheme.solidBtn("[search]", UITheme.AMBER_DIM);
        JButton bR = UITheme.solidBtn("[reset]",  UITheme.TXT_DIM);
        bS.addActionListener(e->search()); bR.addActionListener(e->{ txtSearch.setText(""); load(); });
        sRow.add(new JLabel("$") {{ setFont(new Font(UITheme.FONT_MONO,Font.BOLD,13)); setForeground(UITheme.AMBER); }});
        sRow.add(txtSearch); sRow.add(bS); sRow.add(bR);
        top.add(title,BorderLayout.WEST); top.add(sRow,BorderLayout.EAST);

        // ── Table ──
        model = new DefaultTableModel(new String[]{"ID","username","display_name","email","status"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        table.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        table.setBackground(UITheme.BG_PANEL); table.setForeground(UITheme.TXT_BRIGHT);
        table.setGridColor(UITheme.BORDER); table.setRowHeight(26);
        table.setSelectionBackground(UITheme.BG_SEL); table.setSelectionForeground(UITheme.AMBER);
        table.getTableHeader().setFont(new Font(UITheme.FONT_MONO,Font.BOLD,11));
        table.getTableHeader().setBackground(UITheme.BG_DEEP);
        table.getTableHeader().setForeground(UITheme.AMBER);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_LIT));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow();
            if(r>=0&&data!=null&&r<data.size()) fill(data.get(r));
        });
        JScrollPane sc = new JScrollPane(table);
        sc.setBorder(BorderFactory.createLineBorder(UITheme.BORDER,1));
        sc.getViewport().setBackground(UITheme.BG_PANEL);

        // ── Form panel ──
        JPanel form = new JPanel(); form.setBackground(UITheme.BG_PANEL);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_LIT,1), new EmptyBorder(14,14,14,14)));
        form.setPreferredSize(new Dimension(260,0));

        JLabel fl = new JLabel("// EDIT RECORD");
        fl.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,11)); fl.setForeground(UITheme.AMBER);
        fl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(fl); form.add(Box.createVerticalStrut(12));

        form.add(fLabel("username *")); txtUser=fField(); form.add(txtUser); form.add(Box.createVerticalStrut(7));
        form.add(fLabel("display_name *")); txtName=fField(); form.add(txtName); form.add(Box.createVerticalStrut(7));
        form.add(fLabel("email")); txtEmail=fField(); form.add(txtEmail); form.add(Box.createVerticalStrut(7));
        form.add(fLabel("password (blank=keep)")); txtPass=fField(); form.add(txtPass);
        form.add(Box.createVerticalGlue());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sc, form);
        split.setDividerLocation(610); split.setBorder(null);
        split.setBackground(UITheme.BORDER);

        // ── Buttons ──
        JPanel bRow = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); bRow.setBackground(UITheme.BG_MAIN);
        JButton bAdd  = UITheme.solidBtn("[+] Them",    UITheme.SUCCESS);
        JButton bSave = UITheme.solidBtn("[w] Luu",     UITheme.AMBER_DIM);
        JButton bDel  = UITheme.solidBtn("[d] Xoa",     UITheme.DANGER);
        JButton bClr  = UITheme.solidBtn("[c] Xoa form",UITheme.TXT_DIM);
        bAdd.addActionListener(e->{ clear(); txtUser.requestFocus(); });
        bSave.addActionListener(e->save());
        bDel.addActionListener(e->delete());
        bClr.addActionListener(e->clear());
        bRow.add(bAdd); bRow.add(bSave); bRow.add(bDel); bRow.add(bClr);

        lblStatus = new JLabel(">> ready");
        lblStatus.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,11));
        lblStatus.setForeground(UITheme.TXT_DIM);
        JPanel bot = new JPanel(new BorderLayout()); bot.setBackground(UITheme.BG_MAIN);
        bot.add(bRow,BorderLayout.WEST); bot.add(lblStatus,BorderLayout.EAST);

        root.add(top,BorderLayout.NORTH); root.add(split,BorderLayout.CENTER); root.add(bot,BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void load() {
        data=AppDatabase.get().getAllUsers(); model.setRowCount(0);
        for(User u:data) model.addRow(new Object[]{u.getId(),u.getUsername(),u.getDisplayName(),u.getEmail(),u.getStatus()});
        status(">> "+data.size()+" records loaded", UITheme.TXT_DIM);
    }

    private void search() {
        String kw=txtSearch.getText().trim(); if(kw.isEmpty()){load();return;}
        data=AppDatabase.get().searchUsers(kw); model.setRowCount(0);
        for(User u:data) model.addRow(new Object[]{u.getId(),u.getUsername(),u.getDisplayName(),u.getEmail(),u.getStatus()});
        status(">> "+data.size()+" results for \""+kw+"\"", UITheme.AMBER);
    }

    private void fill(User u){
        txtUser.setText(u.getUsername()); txtName.setText(u.getDisplayName());
        txtEmail.setText(u.getEmail()!=null?u.getEmail():""); txtPass.setText("");
    }

    private void save(){
        String user=txtUser.getText().trim(), name=txtName.getText().trim();
        if(user.isEmpty()||name.isEmpty()){status(">> ERROR: username and name required",UITheme.DANGER);return;}
        int row=table.getSelectedRow();
        if(row>=0&&data!=null&&row<data.size()){
            User u=data.get(row); u.setDisplayName(name); u.setEmail(txtEmail.getText().trim());
            if(!txtPass.getText().trim().isEmpty()) u.setPassword(txtPass.getText().trim());
            if(AppDatabase.get().updateUser(u)){status(">> UPDATED: "+user,UITheme.SUCCESS);load();}
        } else {
            if(AppDatabase.get().usernameExists(user)){status(">> ERROR: username exists",UITheme.DANGER);return;}
            User u=new User(); u.setUsername(user); u.setDisplayName(name);
            u.setEmail(txtEmail.getText().trim());
            u.setPassword(txtPass.getText().trim().isEmpty()?"123456":txtPass.getText().trim());
            if(AppDatabase.get().addUser(u)){status(">> CREATED: "+user,UITheme.SUCCESS);load();clear();}
        }
    }

    private void delete(){
        int row=table.getSelectedRow();
        if(row<0){status(">> ERROR: select a record first",UITheme.DANGER);return;}
        User u=data.get(row);
        if(u.getUsername().equals(me.getUsername())){status(">> ERROR: cannot delete own account",UITheme.DANGER);return;}
        if(JOptionPane.showConfirmDialog(this,"rm -rf user/"+u.getUsername()+"?","Confirm",JOptionPane.YES_NO_OPTION)==0)
            if(AppDatabase.get().deleteUser(u.getId())){status(">> DELETED: "+u.getUsername(),UITheme.SUCCESS);load();clear();}
    }

    private void clear(){txtUser.setText("");txtName.setText("");txtEmail.setText("");txtPass.setText("");table.clearSelection();}
    private void status(String t,Color c){lblStatus.setText(t);lblStatus.setForeground(c);}

    private JLabel fLabel(String t){
        JLabel l=new JLabel(t); l.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,10));
        l.setForeground(UITheme.TXT_MED); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private JTextField fField(){
        JTextField tf=new JTextField();
        tf.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        tf.setBackground(UITheme.BG_INPUT); tf.setForeground(UITheme.TXT_BRIGHT); tf.setCaretColor(UITheme.AMBER);
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER,1),new EmptyBorder(4,8,4,8)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE,32)); tf.setAlignmentX(LEFT_ALIGNMENT);
        return tf;
    }
}
