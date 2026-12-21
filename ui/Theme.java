package com.quiz.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.prefs.Preferences;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Màu sắc, font và các thành phần giao diện dùng chung cho toàn bộ chương trình. */
public final class Theme {
    public static Color BG, CARD, SOFT, HOVER_SOFT, HEADER_BG, DISABLED_BG;
    public static Color PRIMARY, PRIMARY_BTN, PRIMARY_BTN_HOVER, PRIMARY_SOFT, PRIMARY_SOFT_HOVER;
    public static Color TEXT, MUTED, BORDER;
    public static Color SUCCESS, SUCCESS_SOFT, SUCCESS_BTN, SUCCESS_BTN_HOVER;
    public static Color WARNING, WARNING_SOFT;
    public static Color DANGER, DANGER_SOFT, DANGER_HOVER;

    private static boolean dark;

    static {
        dark = loadDark();
        applyPalette();
    }

    private static boolean loadDark() {
        try {
            return Preferences.userNodeForPackage(Theme.class).getBoolean("dark", false);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isDark() {
        return dark;
    }

    /** Đổi chế độ sáng/tối và ghi nhớ lựa chọn. Cửa sổ nào tạo SAU lệnh này sẽ dùng bảng màu mới. */
    public static void setDark(boolean value) {
        dark = value;
        try {
            Preferences.userNodeForPackage(Theme.class).putBoolean("dark", value);
        } catch (Exception ignored) {
            // không lưu được thì thôi
        }
        applyPalette();
        applyUiDefaults();
    }

    private static void applyPalette() {
        if (dark) {
            BG = new Color(0x14171C);
            CARD = new Color(0x1E2229);
            SOFT = new Color(0x2A2F38);
            HOVER_SOFT = new Color(0x252A32);
            HEADER_BG = new Color(0x191C22);
            DISABLED_BG = new Color(0x2A2F38);
            PRIMARY = new Color(0x8BA0FF);
            PRIMARY_BTN = new Color(0x5B73F0);
            PRIMARY_BTN_HOVER = new Color(0x7088FF);
            PRIMARY_SOFT = new Color(0x27315C);
            PRIMARY_SOFT_HOVER = new Color(0x36417A);
            TEXT = new Color(0xE6E9EF);
            MUTED = new Color(0x9AA3B2);
            BORDER = new Color(0x343A46);
            SUCCESS = new Color(0x4ADE80);
            SUCCESS_SOFT = new Color(0x163A2A);
            SUCCESS_BTN = new Color(0x1F9D55);
            SUCCESS_BTN_HOVER = new Color(0x27B866);
            WARNING = new Color(0xFBBF24);
            WARNING_SOFT = new Color(0x3A2F12);
            DANGER = new Color(0xF87171);
            DANGER_SOFT = new Color(0x3F1D1F);
            DANGER_HOVER = new Color(0x5A2629);
        } else {
            BG = new Color(0xF3F5F9);
            CARD = Color.WHITE;
            SOFT = new Color(0xEEF1F7);
            HOVER_SOFT = new Color(0xF8F9FC);
            HEADER_BG = new Color(0xF8F9FC);
            PRIMARY = new Color(0x4F6BED);
            PRIMARY_BTN = new Color(0x4F6BED);
            PRIMARY_BTN_HOVER = new Color(0x3F58D4);
            PRIMARY_SOFT = new Color(0xE8ECFF);
            PRIMARY_SOFT_HOVER = new Color(0xD7DEFF);
            TEXT = new Color(0x1F2937);
            MUTED = new Color(0x6B7280);
            BORDER = new Color(0xE2E6EE);
            SUCCESS = new Color(0x16A34A);
            SUCCESS_SOFT = new Color(0xDCFCE7);
            SUCCESS_BTN = new Color(0x16A34A);
            SUCCESS_BTN_HOVER = new Color(0x15803D);
            WARNING = new Color(0xD97706);
            WARNING_SOFT = new Color(0xFEF3C7);
            DANGER = new Color(0xDC2626);
            DANGER_SOFT = new Color(0xFEE2E2);
            DANGER_HOVER = new Color(0xFECACA);
        }
    }

    private static final String FAMILY = pickFamily();

    private Theme() {
    }

    private static String pickFamily() {
        String[] preferred = { "Segoe UI", "SF Pro Text", "Helvetica Neue", "Noto Sans", "Arial" };
        Set<String> have = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String p : preferred) {
            if (have.contains(p)) {
                return p;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) {
        return new Font(FAMILY, Font.PLAIN, 12).deriveFont(style, size);
    }

    /** Gọi một lần trước khi tạo cửa sổ đầu tiên. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // dùng giao diện mặc định
        }
        Font f = font(Font.PLAIN, 14);
        String[] keys = { "Label.font", "Button.font", "ToggleButton.font", "TextField.font", "ComboBox.font",
                "Spinner.font", "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont", "TextArea.font" };
        for (String k : keys) {
            UIManager.put(k, f);
        }
        applyUiDefaults();
    }

    /** Màu mặc định cho các thành phần chuẩn của Swing (hộp thoại, ô nhập, combobox, thanh cuộn...). */
    private static void applyUiDefaults() {
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.disabledText", MUTED);
        UIManager.put("Button.background", SOFT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.select", BORDER);
        for (String k : new String[] { "TextField", "TextArea", "FormattedTextField", "PasswordField" }) {
            UIManager.put(k + ".background", CARD);
            UIManager.put(k + ".foreground", TEXT);
            UIManager.put(k + ".caretForeground", TEXT);
            UIManager.put(k + ".selectionBackground", PRIMARY_SOFT);
            UIManager.put(k + ".selectionForeground", TEXT);
        }
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_SOFT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.buttonBackground", SOFT);
        UIManager.put("Spinner.background", CARD);
        UIManager.put("Spinner.foreground", TEXT);
        UIManager.put("ScrollBar.background", BG);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ScrollBar.trackHighlight", BG);
        UIManager.put("ScrollBar.thumb", BORDER);
        UIManager.put("ScrollBar.thumbShadow", BORDER);
        UIManager.put("ScrollBar.thumbHighlight", BORDER);
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);
    }

    public static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    /** Nhãn nhỏ bo tròn (loại câu hỏi, chủ đề, độ khó...). */
    public static JLabel chip(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(fg);
        l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    public static JLabel difficultyChip(String d) {
        if ("Dễ".equals(d)) {
            return chip(d, SUCCESS_SOFT, SUCCESS);
        }
        if ("Vừa".equals(d)) {
            return chip(d, WARNING_SOFT, WARNING);
        }
        if ("Khó".equals(d)) {
            return chip(d, DANGER_SOFT, DANGER);
        }
        return chip(d == null ? "" : d, SOFT, MUTED);
    }

    public static JTextField styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setForeground(TEXT);
        f.setBackground(CARD);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1), BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        return f;
    }

    /** Thẻ thống kê: số lớn phía trên, mô tả nhỏ phía dưới. */
    public static RoundedPanel statCard(String caption, JLabel value) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 2), CARD, BORDER, 16);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        value.setFont(font(Font.BOLD, 26));
        value.setForeground(PRIMARY);
        card.add(value, BorderLayout.CENTER);
        card.add(label(caption, Font.PLAIN, 13, MUTED), BorderLayout.SOUTH);
        return card;
    }

    /** Bảng phẳng, hiện đại; trả về JScrollPane đã bọc sẵn bảng. */
    public static JScrollPane styleTable(JTable t) {
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(font(Font.PLAIN, 14));
        t.setForeground(TEXT);
        t.setBackground(CARD);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new CellRenderer());

        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 40));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus,
                    int row, int col) {
                super.getTableCellRendererComponent(table, value, false, false, row, col);
                setBackground(HEADER_BG);
                setForeground(MUTED);
                setFont(font(Font.BOLD, 13));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(CARD);
        return sp;
    }

    /** Ô bảng có đệm hai bên. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus,
                int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            if (!sel) {
                setForeground(TEXT);
            }
            return this;
        }
    }

    /** Panel nền bo tròn, có viền mảnh. */
    public static class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color fill;
        private final Color line;
        private final int arc;

        public RoundedPanel(LayoutManager layout, Color fill, Color line, int arc) {
            super(layout);
            this.fill = fill;
            this.line = line;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (line != null) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Nút bo tròn có hiệu ứng khi rê chuột. */
    public static class RoundButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color base;
        private final Color hover;
        private final Color line;
        private boolean over;

        public RoundButton(String text, Color base, Color hover, Color fg, Color line) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.line = line;
            setForeground(fg);
            setFont(font(Font.BOLD, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 22));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!isEnabled() ? new Color(0xEEF0F4) : over ? hover : base);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            if (line != null && isEnabled()) {
                g2.setColor(line);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundButton primary(String text) {
        return new RoundButton(text, PRIMARY_BTN, PRIMARY_BTN_HOVER, Color.WHITE, null);
    }

    public static RoundButton secondary(String text) {
        return new RoundButton(text, CARD, SOFT, TEXT, BORDER);
    }

    public static RoundButton danger(String text) {
        return new RoundButton(text, DANGER_SOFT, DANGER_HOVER, DANGER, null);
    }

    public static RoundButton success(String text) {
        return new RoundButton(text, SUCCESS_BTN, SUCCESS_BTN_HOVER, Color.WHITE, null);
    }
}
