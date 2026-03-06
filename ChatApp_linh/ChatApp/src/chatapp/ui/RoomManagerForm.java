package chatapp.ui;

import chatapp.database.AppDatabase;
import chatapp.model.Room;
import chatapp.model.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class RoomManagerForm extends JDialog {

    private JTable            table;
    private DefaultTableModel model;
    private JTextField        txtName, txtDesc, txtSearch;
    private JLabel            lblStatus;
    private List<Room>        data;
    private final User        currentUser;

    public RoomManagerForm(JFrame parent, User user) {
        super(parent, "[ CHANNEL MANAGER ]", true);
        this.currentUser = user;
        setSize(820, 500); setLocationRelativeTo(parent);
        build(); load();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBackground(UITheme.BG_MAIN); root.setBorder(new EmptyBorder(14,14,14,14));

        // Top
        JPanel top = new JPanel(new BorderLayout(10,0)); top.setBackground(UITheme.BG_MAIN);
        JLabel title = new JLabel("> CHANNEL MANAGEMENT");
        title.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,16)); title.setForeground(UITheme.AMBER);
        JPanel sRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); sRow.setBackground(UITheme.BG_MAIN);
        txtSearch = new JTextField(16);
        txtSearch.setBackground(UITheme.BG_INPUT); txtSearch.setForeground(UITheme.TXT_BRIGHT);
        txtSearch.setCaretColor(UITheme.AMBER); txtSearch.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER,1),new EmptyBorder(4,8,4,8)));
        JButton bS=UITheme.solidBtn("[search]",UITheme.AMBER_DIM);
        JButton bR=UITheme.solidBtn("[reset]",UITheme.TXT_DIM);
        bS.addActionListener(e->search()); bR.addActionListener(e->{txtSearch.setText("");load();});
        sRow.add(txtSearch); sRow.add(bS); sRow.add(bR);
        top.add(title,BorderLayout.WEST); top.add(sRow,BorderLayout.EAST);

        // Table
        model = new DefaultTableModel(new String[]{"ID","room_name","description","created_by"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        table.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,12));
        table.setBackground(UITheme.BG_PANEL); table.setForeground(UITheme.TXT_BRIGHT);
        table.setGridColor(UITheme.BORDER); table.setRowHeight(26);
        table.setSelectionBackground(UITheme.BG_SEL); table.setSelectionForeground(UITheme.AMBER);
        table.getTableHeader().setFont(new Font(UITheme.FONT_MONO,Font.BOLD,11));
        table.getTableHeader().setBackground(UITheme.BG_DEEP); table.getTableHeader().setForeground(UITheme.AMBER);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_LIT));
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getSelectionModel().addListSelectionListener(e->{
            int r=table.getSelectedRow();
            if(r>=0&&data!=null&&r<data.size()){Room rm=data.get(r);txtName.setText(rm.getRoomName());txtDesc.setText(rm.getDescription()!=null?rm.getDescription():"");}
        });
        JScrollPane sc=new JScrollPane(table);
        sc.setBorder(BorderFactory.createLineBorder(UITheme.BORDER,1));
        sc.getViewport().setBackground(UITheme.BG_PANEL);

        // Form
        JPanel form = new JPanel(); form.setBackground(UITheme.BG_PANEL);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_LIT,1),new EmptyBorder(14,14,14,14)));
        form.setPreferredSize(new Dimension(230,0));
        JLabel fl = new JLabel("// EDIT CHANNEL");
        fl.setFont(new Font(UITheme.FONT_MONO,Font.BOLD,11)); fl.setForeground(UITheme.AMBER); fl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(fl); form.add(Box.createVerticalStrut(12));
        form.add(fLabel("room_name *")); txtName=fField(); form.add(txtName); form.add(Box.createVerticalStrut(8));
        form.add(fLabel("description")); txtDesc=fField(); form.add(txtDesc); form.add(Box.createVerticalGlue());

        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,sc,form);
        split.setDividerLocation(545); split.setBorder(null); split.setBackground(UITheme.BORDER);

        // Buttons
        JPanel bRow=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); bRow.setBackground(UITheme.BG_MAIN);
        JButton bAdd  = UITheme.solidBtn("[+] Them",    UITheme.SUCCESS);
        JButton bSave = UITheme.solidBtn("[w] Luu",     UITheme.AMBER_DIM);
        JButton bDel  = UITheme.solidBtn("[d] Xoa",     UITheme.DANGER);
        JButton bClr  = UITheme.solidBtn("[c] Xoa form",UITheme.TXT_DIM);
        bAdd.addActionListener(e->{clear();txtName.requestFocus();});
        bSave.addActionListener(e->save());
        bDel.addActionListener(e->delete());
        bClr.addActionListener(e->clear());
        bRow.add(bAdd); bRow.add(bSave); bRow.add(bDel); bRow.add(bClr);

        lblStatus=new JLabel(">> ready");
        lblStatus.setFont(new Font(UITheme.FONT_MONO,Font.PLAIN,11)); lblStatus.setForeground(UITheme.TXT_DIM);
        JPanel bot=new JPanel(new BorderLayout()); bot.setBackground(UITheme.BG_MAIN);
        bot.add(bRow,BorderLayout.WEST); bot.add(lblStatus,BorderLayout.EAST);

        root.add(top,BorderLayout.NORTH); root.add(split,BorderLayout.CENTER); root.add(bot,BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void load(){
        data=AppDatabase.get().getAllRooms(); model.setRowCount(0);
        for(Room r:data) model.addRow(new Object[]{r.getId(),r.getRoomName(),r.getDescription(),r.getCreatedBy()});
        status(">> "+data.size()+" channels",UITheme.TXT_DIM);
    }

    private void search(){
        String kw=txtSearch.getText().trim().toLowerCase(); model.setRowCount(0);
        for(Room r:data) if(r.getRoomName().toLowerCase().contains(kw)||(r.getDescription()!=null&&r.getDescription().toLowerCase().contains(kw)))
            model.addRow(new Object[]{r.getId(),r.getRoomName(),r.getDescription(),r.getCreatedBy()});
        status(">> "+model.getRowCount()+" results",UITheme.AMBER);
    }

    private void save(){
        String name=txtName.getText().trim();
        if(name.isEmpty()){status(">> ERROR: room_name required",UITheme.DANGER);return;}
        int row=table.getSelectedRow();
        if(row>=0&&data!=null&&row<data.size()){
            Room r=data.get(row); r.setRoomName(name); r.setDescription(txtDesc.getText().trim());
            if(AppDatabase.get().updateRoom(r)){status(">> UPDATED: #"+name,UITheme.SUCCESS);load();}
        } else {
            Room r=new Room(); r.setRoomName(name); r.setDescription(txtDesc.getText().trim()); r.setCreatedBy(currentUser.getUsername());
            if(AppDatabase.get().addRoom(r)){status(">> CREATED: #"+name,UITheme.SUCCESS);load();clear();}
            else status(">> ERROR: name already exists",UITheme.DANGER);
        }
    }

    private void delete(){
        int row=table.getSelectedRow();
        if(row<0){status(">> ERROR: select a channel",UITheme.DANGER);return;}
        Room r=data.get(row);
        if(JOptionPane.showConfirmDialog(this,"rmdir #"+r.getRoomName()+"?","Confirm",JOptionPane.YES_NO_OPTION)==0)
            if(AppDatabase.get().deleteRoom(r.getId())){status(">> DELETED: #"+r.getRoomName(),UITheme.SUCCESS);load();clear();}
    }

    private void clear(){txtName.setText("");txtDesc.setText("");table.clearSelection();}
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
