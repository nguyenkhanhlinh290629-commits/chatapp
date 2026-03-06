package chatapp.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * UITheme — Warm Retro Terminal
 * Phong cách: Nền đất sét tối + Amber vàng + Monospace
 * Cảm hứng: Terminal cổ điển, editor Vim, màn hình amber CRT
 */
public final class UITheme {

    // ── Nền ─────────────────────────────────────────────────────────
    public static final Color BG_DEEP    = new Color(0x1C1A15); // nền sâu nhất
    public static final Color BG_MAIN    = new Color(0x242018); // nền chính
    public static final Color BG_PANEL   = new Color(0x2C2820); // panel
    public static final Color BG_INPUT   = new Color(0x1C1A15); // input
    public static final Color BG_HOVER   = new Color(0x38332A); // hover
    public static final Color BG_SEL     = new Color(0x4A3F2A); // selected

    // ── Amber / Gold accent ─────────────────────────────────────────
    public static final Color AMBER      = new Color(0xE8A230); // amber chính
    public static final Color AMBER_DIM  = new Color(0xB07820); // amber tối
    public static final Color AMBER_SOFT = new Color(0x3D2E10); // amber nền nhẹ
    public static final Color GOLD       = new Color(0xF0C040); // vàng highlight

    // ── Text ────────────────────────────────────────────────────────
    public static final Color TXT_BRIGHT = new Color(0xE8DFC0); // text sáng chính
    public static final Color TXT_MED    = new Color(0xA89870); // text trung
    public static final Color TXT_DIM    = new Color(0x6A5E40); // text mờ
    public static final Color WHITE      = Color.WHITE;

    // ── Màu chức năng ───────────────────────────────────────────────
    public static final Color SUCCESS    = new Color(0x78B060); // xanh lá retro
    public static final Color DANGER     = new Color(0xC05040); // đỏ retro
    public static final Color WARNING    = new Color(0xD08830); // cam
    public static final Color INFO       = new Color(0x5898C0); // xanh dương nhạt

    // ── Bubble ──────────────────────────────────────────────────────
    public static final Color BUBBLE_SELF  = new Color(0x3A3020); // bong bóng mình
    public static final Color BUBBLE_OTHER = new Color(0x252018); // bong bóng người khác
    public static final Color BUBBLE_SELF_BORDER  = AMBER_DIM;
    public static final Color BUBBLE_OTHER_BORDER = new Color(0x504530);

    // ── Viền ────────────────────────────────────────────────────────
    public static final Color BORDER     = new Color(0x40382A);
    public static final Color BORDER_LIT = new Color(0x584C30);

    // Font monospace — trái tim của phong cách retro
    public static final String FONT_MONO = "Consolas";
    public static final String FONT_UI   = "Segoe UI";

    private UITheme() {}

    // ── Nút chính (amber) ────────────────────────────────────────────
    public static JButton primaryBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hot = getModel().isRollover() || getModel().isPressed();
                // Nền
                g2.setColor(hot ? AMBER : AMBER_DIM);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Viền sáng trên / trái (hiệu ứng bevel retro)
                g2.setColor(new Color(255,255,255,40));
                g2.drawLine(0,0,getWidth()-1,0);
                g2.drawLine(0,0,0,getHeight()-1);
                // Viền tối dưới / phải
                g2.setColor(new Color(0,0,0,60));
                g2.drawLine(0,getHeight()-1,getWidth()-1,getHeight()-1);
                g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight()-1);
                // Text
                g2.setColor(BG_DEEP);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font(FONT_MONO, Font.BOLD, 12));
        b.setForeground(BG_DEEP);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(200, 38));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Nút solid màu ────────────────────────────────────────────────
    public static JButton solidBtn(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(0,0,0,50));
                g2.drawRect(0,0,getWidth()-1,getHeight()-1);
                g2.setColor(BG_DEEP); g2.setFont(getFont());
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font(FONT_MONO, Font.BOLD, 11));
        b.setForeground(BG_DEEP);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(5,10,5,10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Text field phong cách terminal ───────────────────────────────
    public static JTextField roundedField(int height) {
        JTextField tf = new JTextField();
        tf.setFont(new Font(FONT_MONO, Font.PLAIN, 13));
        tf.setBackground(BG_INPUT);
        tf.setForeground(TXT_BRIGHT);
        tf.setCaretColor(AMBER);
        tf.setSelectionColor(AMBER_SOFT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(5, 10, 5, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        tf.setPreferredSize(new Dimension(200, height));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    // ── Label nhãn section ───────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel("── " + text.toUpperCase() + " ──");
        l.setFont(new Font(FONT_MONO, Font.PLAIN, 9));
        l.setForeground(TXT_DIM);
        l.setBorder(new EmptyBorder(10, 8, 4, 8));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return l;
    }

    // ── Màu trạng thái ──────────────────────────────────────────────
    public static Color statusColor(String s) {
        if ("online".equals(s)) return SUCCESS;
        if ("busy".equals(s))   return WARNING;
        return TXT_DIM;
    }

    // ── Viền đơn giản ───────────────────────────────────────────────
    public static class RoundBorder extends AbstractBorder {
        private final int r; private final Color c;
        public RoundBorder(int r, Color c) { this.r=r; this.c=c; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c); g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x,y,w-1,h-1,r,r);
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4,8,4,8); }
    }
}
