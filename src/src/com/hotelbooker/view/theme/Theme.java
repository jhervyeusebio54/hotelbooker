package com.hotelbooker.view.theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Theme {
    public static final Color C_BG = Color.decode("#f9fafb");
    public static final Color C_WHITE = Color.WHITE;
    public static final Color C_BLUE = Color.decode("#2563eb");
    public static final Color C_BLUE_DARK = Color.decode("#1d4ed8");
    public static final Color C_BLUE_LIGHT = Color.decode("#eff6ff");
    public static final Color C_GRAY_100 = Color.decode("#f3f4f6");
    public static final Color C_GRAY_200 = Color.decode("#e5e7eb");
    public static final Color C_GRAY_400 = Color.decode("#9ca3af");
    public static final Color C_GRAY_600 = Color.decode("#4b5563");
    public static final Color C_GRAY_700 = Color.decode("#374151");
    public static final Color C_GRAY_900 = Color.decode("#111827");
    public static final Color C_GREEN = Color.decode("#16a34a");
    public static final Color C_GREEN_LIGHT = Color.decode("#dcfce7");
    public static final Color C_RED = Color.decode("#dc2626");
    public static final Color C_RED_LIGHT = Color.decode("#fee2e2");
    public static final Color C_PURPLE = Color.decode("#7c3aed");
    public static final Color C_PURPLE_LIGHT = Color.decode("#ede9fe");
    public static final Color C_ORANGE = Color.decode("#ea580c");
    public static final Color C_ORANGE_LIGHT = Color.decode("#ffedd5");
    public static final Color C_YELLOW = Color.decode("#d97706");
    public static final Color C_YELLOW_LIGHT = Color.decode("#fef3c7");
    public static final Color C_SIDEBAR = Color.decode("#1e293b");

    public static JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(C_GRAY_700);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public static JPanel labeled2(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(C_GRAY_700);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.add(l);
        p.add(Box.createVerticalStrut(3));
        p.add(field);
        return p;
    }

    public static JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(C_GRAY_600);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static void addTitle(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(12));
    }

    public static JButton blueButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                g.setColor(getForeground()); g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(getText(),
                        (getWidth()  - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        b.setBackground(C_BLUE); b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setOpaque(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_BLUE_DARK); b.repaint(); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_BLUE);      b.repaint(); }
        });
        return b;
    }

    public static JButton outlineButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                g.setColor(getForeground()); g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(getText(),
                        (getWidth()  - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BLUE); g2.setStroke(new java.awt.BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        b.setBackground(C_WHITE); b.setForeground(C_BLUE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setOpaque(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C_BLUE_LIGHT); b.repaint(); }
            public void mouseExited (MouseEvent e) { b.setBackground(C_WHITE);       b.repaint(); }
        });
        return b;
    }

    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setForeground(C_BLUE);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel pill(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text);
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setBorder(new EmptyBorder(2, 7, 2, 7));
        return l;
    }

    public static JPanel roundedCard() {
        JPanel p = new JPanel();
        p.setBackground(C_WHITE);
        p.setBorder(new CompoundBorder(
                new LineBorder(C_GRAY_200, 1, true),
                new EmptyBorder(16, 16, 16, 16)));
        return p;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.getTableHeader().setBackground(C_GRAY_100);
        t.getTableHeader().setForeground(C_GRAY_600);
        t.setSelectionBackground(C_BLUE_LIGHT);
        t.setSelectionForeground(C_GRAY_900);
        t.setBackground(C_WHITE);
    }

    public static TableCellRenderer statusRenderer() {
        return (t, v, sel, foc, r, c) -> {
            JLabel l = (JLabel) new DefaultTableCellRenderer().getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v.toString().toLowerCase();
            if (s.contains("confirm")) {
                l.setForeground(C_BLUE);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
            } else if (s.contains("check")) {
                l.setForeground(C_GREEN);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
            } else if (s.contains("pend")) {
                l.setForeground(C_YELLOW);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
            } else if (s.contains("complet")) {
                l.setForeground(C_GRAY_600);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
            }
            return l;
        };
    }
}