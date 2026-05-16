package com.hotelbooker.view.hotel;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.awt.BasicStroke;

public class CalendarDatePicker extends JPanel {

    private static final Color C_WHITE = Color.WHITE;
    private static final Color C_BORDER = new Color(226, 232, 240);
    private static final Color C_SEL_BG = new Color(59, 130, 246);
    private static final Color C_TODAY_BG = new Color(59, 130, 246);
    private static final Color C_HOVER = new Color(219, 234, 254);
    private static final Color C_TEXT = new Color(30, 41, 59);
    private static final Color C_MUTED = new Color(148, 163, 184);
    private static final Color C_NAV_BG = new Color(241, 245, 249);
    private static final Color C_NAV_FG = new Color(71, 85, 105);

    private static final int CELL_W = 40;
    private static final int CELL_H = 38;
    private static final int POPUP_W = 324;
    private static final int PAD = 16;

    private Calendar selected;
    private Calendar viewMonth;
    private final SimpleDateFormat fmt = new SimpleDateFormat("MMM dd, yyyy");

    private final JButton triggerBtn;
    private JWindow popup;
    private AWTEventListener outsideClickListener;

    /** Called whenever the user picks a new date. */
    private Runnable onDateChanged;

    public CalendarDatePicker() {
        selected = Calendar.getInstance();
        viewMonth = (Calendar) selected.clone();

        setLayout(new BorderLayout());
        setOpaque(false);

        triggerBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hovered = getModel().isRollover() || getModel().isPressed();
                g2.setColor(hovered ? C_SEL_BG : C_BORDER);
                g2.setStroke(new BasicStroke(hovered ? 2f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                g2.dispose();
            }
        };
        triggerBtn.setHorizontalAlignment(SwingConstants.LEFT);
        triggerBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        triggerBtn.setBackground(new Color(248, 250, 252));
        triggerBtn.setForeground(new Color(30, 41, 59));
        triggerBtn.setOpaque(false);
        triggerBtn.setContentAreaFilled(false);
        triggerBtn.setBorderPainted(false);
        triggerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        triggerBtn.setFocusPainted(false);
        triggerBtn.setRolloverEnabled(true);
        triggerBtn.addActionListener(e -> togglePopup());
        add(triggerBtn, BorderLayout.CENTER);

        updateText();
    }

    // ── public API — date ─────────────────────────────────────────────────────
    public Date getDate() {
        return selected.getTime();
    }

    public void setDate(Date d) {
        selected = Calendar.getInstance();
        selected.setTime(d);
        viewMonth = (Calendar) selected.clone();
        updateText();
    }

    /** Register a callback fired whenever the user selects a date. */
    public void setOnDateChanged(Runnable callback) {
        this.onDateChanged = callback;
    }

    // ── public API — styling delegates ───────────────────────────────────────
    public void setPickerFont(Font f) {
        triggerBtn.setFont(f);
    }

    public void setPickerBackground(Color c) {
        triggerBtn.setBackground(c);
    }

    public void setPickerForeground(Color c) {
        triggerBtn.setForeground(c);
    }

    public void setPickerFocusPainted(boolean b) {
        triggerBtn.setFocusPainted(b);
    }

    public void setPickerBorder(Border b) {
        triggerBtn.setBorder(b);
    }

    public void setPickerHorizontalAlignment(int align) {
        triggerBtn.setHorizontalAlignment(align);
    }

    // ── popup lifecycle ───────────────────────────────────────────────────────
    private void togglePopup() {
        if (popup != null && popup.isVisible())
            closePopup();
        else
            openPopup();
    }

    private void openPopup() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        popup = new JWindow(owner);
        popup.setFocusableWindowState(true);
        popup.setBackground(C_WHITE);

        JPanel shell = buildCalendarPanel();
        shell.setPreferredSize(new Dimension(POPUP_W, shell.getPreferredSize().height));
        shell.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(PAD, PAD, PAD, PAD)));
        popup.add(shell);
        popup.pack();

        Point pt = triggerBtn.getLocationOnScreen();
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        int px = Math.min(pt.x, sc.width - popup.getWidth() - 8);
        popup.setLocation(px, pt.y + triggerBtn.getHeight() + 4);
        popup.setVisible(true);

        outsideClickListener = evt -> {
            if (!(evt instanceof MouseEvent me))
                return;
            if (me.getID() != MouseEvent.MOUSE_PRESSED)
                return;
            if (popup == null)
                return;
            Rectangle r = popup.getBounds();
            if (r == null || !r.contains(me.getLocationOnScreen()))
                closePopup();
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(
                outsideClickListener, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void closePopup() {
        if (outsideClickListener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(outsideClickListener);
            outsideClickListener = null;
        }
        if (popup != null) {
            popup.dispose();
            popup = null;
        }
    }

    // ── calendar panel ────────────────────────────────────────────────────────
    private JPanel buildCalendarPanel() {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(C_WHITE);
        root.setOpaque(true);

        JLabel monthLbl = new JLabel("", SwingConstants.CENTER);
        monthLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        monthLbl.setForeground(C_TEXT);
        refreshMonthLabel(monthLbl);

        JButton prev = buildArrowButton(false);
        JButton next = buildArrowButton(true);

        prev.addActionListener(e -> {
            viewMonth.add(Calendar.MONTH, -1);
            refreshMonthLabel(monthLbl);
            root.remove(root.getComponent(1));
            root.add(buildDayGrid(), BorderLayout.CENTER);
            root.revalidate();
            root.repaint();
            if (popup != null)
                popup.pack();
        });
        next.addActionListener(e -> {
            viewMonth.add(Calendar.MONTH, 1);
            refreshMonthLabel(monthLbl);
            root.remove(root.getComponent(1));
            root.add(buildDayGrid(), BorderLayout.CENTER);
            root.revalidate();
            root.repaint();
            if (popup != null)
                popup.pack();
        });

        JPanel nav = new JPanel(new BorderLayout(0, 0));
        nav.setBackground(C_WHITE);
        nav.setOpaque(true);
        nav.add(prev, BorderLayout.WEST);
        nav.add(monthLbl, BorderLayout.CENTER);
        nav.add(next, BorderLayout.EAST);

        root.add(nav, BorderLayout.NORTH);
        root.add(buildDayGrid(), BorderLayout.CENTER);
        return root;
    }

    private JButton buildArrowButton(boolean pointRight) {
        JButton b = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(C_NAV_BG);
                    int dia = Math.min(w, h) - 2;
                    g2.fillOval((w - dia) / 2, (h - dia) / 2, dia, dia);
                }
                g2.setColor(C_NAV_FG);
                int ah = 10, aw = 6;
                int cx = w / 2, cy = h / 2;
                int[] xs, ys;
                if (pointRight) {
                    xs = new int[] { cx - aw / 2, cx - aw / 2, cx + aw / 2 };
                    ys = new int[] { cy - ah / 2, cy + ah / 2, cy };
                } else {
                    xs = new int[] { cx + aw / 2, cx + aw / 2, cx - aw / 2 };
                    ys = new int[] { cy - ah / 2, cy + ah / 2, cy };
                }
                g2.fillPolygon(xs, ys, 3);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(32, 32));
        b.setMinimumSize(new Dimension(32, 32));
        b.setMaximumSize(new Dimension(32, 32));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── day grid ──────────────────────────────────────────────────────────────
    private JPanel buildDayGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setBackground(C_WHITE);
        grid.setOpaque(true);

        String[] dow = { "SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT" };
        for (String d : dow) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 9));
            lbl.setForeground(C_MUTED);
            lbl.setPreferredSize(new Dimension(CELL_W, 20));
            lbl.setOpaque(false);
            grid.add(lbl);
        }

        Calendar today = Calendar.getInstance();
        Calendar c = (Calendar) viewMonth.clone();
        c.set(Calendar.DAY_OF_MONTH, 1);
        int offset = c.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < offset; i++) {
            JLabel blank = new JLabel();
            blank.setPreferredSize(new Dimension(CELL_W, CELL_H));
            blank.setOpaque(false);
            grid.add(blank);
        }

        for (int day = 1; day <= daysInMonth; day++) {
            final int d = day;
            final boolean isSel = isSameDay(selected, viewMonth, day);
            final boolean isToday = isSameDay(today, viewMonth, day);
            final boolean isPast = isPastDay(viewMonth, day, today);

            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    int w = getWidth(), h = getHeight();

                    g2.setColor(C_WHITE);
                    g2.fillRect(0, 0, w, h);

                    int dia = Math.min(w, h) - 4;
                    int ox = (w - dia) / 2;
                    int oy = (h - dia) / 2;

                    if (isSel) {
                        g2.setColor(C_SEL_BG);
                        g2.fillOval(ox, oy, dia, dia);
                    } else if (isToday) {
                        g2.setColor(C_TODAY_BG);
                        g2.fillOval(ox, oy, dia, dia);
                    } else if (getModel().isRollover() && !isPast) {
                        g2.setColor(C_HOVER);
                        g2.fillOval(ox, oy, dia, dia);
                    }

                    Color textColor = (isSel || isToday) ? C_WHITE
                            : isPast ? C_MUTED
                                    : C_TEXT;
                    g2.setColor(textColor);
                    Font f = new Font("SansSerif",
                            (isSel || isToday) ? Font.BOLD : Font.PLAIN, 13);
                    g2.setFont(f);
                    FontMetrics fm = g2.getFontMetrics();
                    String txt = String.valueOf(d);
                    int tx = (w - fm.stringWidth(txt)) / 2;
                    int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(txt, tx, ty);
                    g2.dispose();
                }
            };

            btn.setPreferredSize(new Dimension(CELL_W, CELL_H));
            btn.setMinimumSize(new Dimension(CELL_W, CELL_H));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);
            btn.setRolloverEnabled(true);
            btn.setCursor(isPast ? Cursor.getDefaultCursor()
                    : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            if (!isPast) {
                btn.addActionListener(e -> {
                    selected = (Calendar) viewMonth.clone();
                    selected.set(Calendar.DAY_OF_MONTH, d);
                    updateText();
                    closePopup();
                    // fire callback
                    if (onDateChanged != null)
                        onDateChanged.run();
                });
            }
            grid.add(btn);
        }
        return grid;
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    private void refreshMonthLabel(JLabel lbl) {
        String[] months = {
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        };
        lbl.setText(months[viewMonth.get(Calendar.MONTH)]
                + "  " + viewMonth.get(Calendar.YEAR));
    }

    private boolean isSameDay(Calendar a, Calendar b, int day) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.MONTH) == b.get(Calendar.MONTH)
                && a.get(Calendar.DAY_OF_MONTH) == day;
    }

    private boolean isPastDay(Calendar month, int day, Calendar today) {
        Calendar d = (Calendar) month.clone();
        d.set(Calendar.DAY_OF_MONTH, day);
        d.set(Calendar.HOUR_OF_DAY, 0);
        d.set(Calendar.MINUTE, 0);
        d.set(Calendar.SECOND, 0);
        d.set(Calendar.MILLISECOND, 0);
        Calendar t = (Calendar) today.clone();
        t.set(Calendar.HOUR_OF_DAY, 0);
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        return d.before(t);
    }

    private void updateText() {
        if (triggerBtn != null)
            triggerBtn.setText("📅  " + fmt.format(selected.getTime()));
    }
}