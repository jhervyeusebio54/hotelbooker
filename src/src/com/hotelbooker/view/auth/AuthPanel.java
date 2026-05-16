package com.hotelbooker.view.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.User;
import com.hotelbooker.util.UserManager;
import com.hotelbooker.view.theme.Theme;

public class AuthPanel extends JPanel {

    private static final int W = 900, H = 520, BRAND = 280;
    private final HotelBookerApp app;

    private CardLayout rightCL;
    private JPanel rightHost;

    public AuthPanel(HotelBookerApp app) {
        this.app = app;
        setPreferredSize(new Dimension(W, H));
        setMinimumSize(new Dimension(W, H));
        setLayout(new BorderLayout());
        add(brandPanel(), BorderLayout.WEST);
        add(rightPanel(), BorderLayout.CENTER);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Window win = SwingUtilities.getWindowAncestor(this);
        if (win == null) return;
        win.pack();
        Insets i = win.getInsets();
        Dimension d = new Dimension(W + i.left + i.right, H + i.top + i.bottom);
        win.setSize(d); win.setMinimumSize(d); win.setMaximumSize(d);
        if (win instanceof JDialog dlg) dlg.setResizable(false);
    }

    private JPanel rightPanel() {
        CardLayout cl = new CardLayout();
        JPanel host = new JPanel(cl);
        host.setBackground(Theme.C_WHITE);
        this.rightCL = cl;
        this.rightHost = host;

        host.add(loginForm(cl, host),  "login");
        host.add(signupForm(cl, host), "signup");

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.C_WHITE);
        p.add(host, BorderLayout.CENTER);
        return p;
    }

    // ── Login form ────────────────────────────────────────────────────────────
    private JPanel loginForm(CardLayout cl, JPanel host) {
        JPanel p = vbox(new EmptyBorder(22, 32, 28, 32));
        p.add(title("Welcome back")); p.add(gap(3));
        p.add(sub("Sign in to manage your reservations")); p.add(gap(18));

        JTextField username = field();
        String rem = UserManager.getRememberedEmail();
        if (rem != null && !rem.isEmpty()) username.setText(rem);
        p.add(labeled("USERNAME", username)); p.add(gap(12));  // ← FIXED label

        JPasswordField pw = password();
        p.add(labeled("PASSWORD", eyeWrap(pw))); p.add(gap(10));

        JCheckBox remember = new JCheckBox("Remember me");
        remember.setOpaque(false);
        remember.setFont(new Font("SansSerif", Font.PLAIN, 12));
        remember.setForeground(Theme.C_GRAY_600);

        JLabel forgot = link("Forgot password?");
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false); row.setAlignmentX(0);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        row.add(remember, BorderLayout.WEST); row.add(forgot, BorderLayout.EAST);
        p.add(row); p.add(gap(16));

        JButton btn = blueBtn("Sign In \u2192");
        p.add(btn); p.add(gap(14)); p.add(sep()); p.add(gap(12));
        JLabel sl = link("Sign Up");
        p.add(switchRow("Don't have an account?", sl));
        sl.addMouseListener(click(() -> switchTo("signup", cl, host)));

        forgot.addMouseListener(click(() -> {
            String e = JOptionPane.showInputDialog(this, "Enter your registered username:", "Forgot Password", JOptionPane.PLAIN_MESSAGE);
            if (e != null && !e.isBlank()) {
                String msg = UserManager.resetPassword(e.trim(), "newtemp123")
                        ? "Temporary password set to: newtemp123. Please log in and update it."
                        : "Username not found.";
                JOptionPane.showMessageDialog(this, msg);
            }
        }));

        btn.addActionListener(e -> {
            String u = username.getText().trim(), pw2 = new String(pw.getPassword());
            if (u.isEmpty()) { warn("Username is required"); return; }
            if (pw2.isEmpty()) { warn("Password is required"); return; }
            User user = UserManager.login(u, pw2);
            if (user == null) { JOptionPane.showMessageDialog(this, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE); return; }
            UserManager.setRememberedEmail(remember.isSelected() ? u : "");
            app.handleLogin(user);
            Window win = SwingUtilities.getWindowAncestor(this);
            if (win instanceof JDialog d) d.dispose();
        });
        return p;
    }

    // ── Signup form ───────────────────────────────────────────────────────────
    private JPanel signupForm(CardLayout cl, JPanel host) {
        JPanel inner = vbox(new EmptyBorder(22, 32, 28, 32));
        inner.add(title("Create account")); inner.add(gap(3));
        inner.add(sub("Fill in your details to get started")); inner.add(gap(18));

        JTextField name = field(), email = field();
        JPasswordField pw = password(), pw2 = password();

        inner.add(labeled("FULL NAME",        name));  inner.add(gap(12));
        inner.add(labeled("EMAIL ADDRESS",    email)); inner.add(gap(12));
        inner.add(labeled("PASSWORD",         eyeWrap(pw)));
        JLabel hint = new JLabel("Must be at least 8 characters");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(Theme.C_GRAY_400); hint.setAlignmentX(0);
        inner.add(gap(3)); inner.add(hint); inner.add(gap(12));
        inner.add(labeled("CONFIRM PASSWORD", eyeWrap(pw2))); inner.add(gap(20));

        JButton btn = blueBtn("Create Account \u2192");
        inner.add(btn); inner.add(gap(14)); inner.add(sep()); inner.add(gap(12));
        JLabel sl = link("Sign in");
        inner.add(switchRow("Already have an account?", sl));
        sl.addMouseListener(click(() -> switchTo("login", cl, host)));

        btn.addActionListener(e -> {
            String n = name.getText().trim(), u = email.getText().trim();
            String p = new String(pw.getPassword()), c = new String(pw2.getPassword());
            if (n.isEmpty())  { warn("Full name is required"); return; }
            if (u.isEmpty())  { warn("Email is required"); return; }
            if (!u.matches("^[A-Za-z0-9+_.-]+@.+$")) { warn("Invalid email address"); return; }
            if (p.isEmpty())  { warn("Password is required"); return; }
            if (c.isEmpty())  { warn("Please confirm your password"); return; }
            if (p.length()<8) { warn("Password must be at least 8 characters"); return; }
            if (!p.equals(c)) { warn("Passwords do not match"); return; }
            if (!UserManager.register(new User(n, u, p, "guest"))) { warn("Email already registered"); return; }
            JOptionPane.showMessageDialog(this, "Account created! Please sign in.");
            switchTo("login", cl, host);
        });

        JScrollPane scroll = new JScrollPane(inner, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.C_WHITE);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.C_WHITE);
        wrap.add(scroll);
        return wrap;
    }

    // ── Brand panel ───────────────────────────────────────────────────────────
    private JPanel brandPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, Theme.C_SIDEBAR, getWidth(), getHeight(), new Color(0x0f172a)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(37, 99, 235, 30)); g2.fillOval(getWidth()-100,-60,200,200);
                g2.setColor(new Color(37, 99, 235, 20)); g2.fillOval(-60,getHeight()-100,200,200);
                g2.setColor(new Color(255,255,255,8)); g2.setStroke(new BasicStroke(1f));
                for (int x=0;x<getWidth();x+=32) g2.drawLine(x,0,x,getHeight());
                for (int y=0;y<getHeight();y+=32) g2.drawLine(0,y,getWidth(),y);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(30, 24, 30, 24));
        p.setPreferredSize(new Dimension(BRAND, H));
        p.setMinimumSize (new Dimension(BRAND, H));
        p.setMaximumSize (new Dimension(BRAND, Integer.MAX_VALUE));

        p.add(Box.createVerticalGlue());

        p.add(new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.C_BLUE); g2.fillRoundRect(0,0,46,46,12,12);
                g2.setColor(Color.WHITE); g2.setFont(new Font("SansSerif",Font.BOLD,24));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("H",(46-fm.stringWidth("H"))/2,(46+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            { setPreferredSize(new Dimension(46,46)); setMinimumSize(new Dimension(46,46)); setMaximumSize(new Dimension(46,46)); setAlignmentX(0); }
        });

        p.add(gap(14));
        JLabel name = new JLabel("HotelBooker");
        name.setFont(new Font("SansSerif",Font.BOLD,18)); name.setForeground(Color.WHITE); name.setAlignmentX(0);
        p.add(name); p.add(gap(8));

        JLabel tag = new JLabel("<html><body style='width:200px'>Your gateway to seamless hotel reservations.</body></html>");
        tag.setFont(new Font("SansSerif",Font.PLAIN,11)); tag.setForeground(new Color(148,163,184)); tag.setAlignmentX(0);
        p.add(tag); p.add(gap(26));

        for (String f : new String[]{"Instant reservations","Manage bookings easily","Secure & private"}) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
            row.setOpaque(false); row.setAlignmentX(0); row.setMaximumSize(new Dimension(Integer.MAX_VALUE,22));
            JLabel ck = new JLabel("\u2713"); ck.setFont(new Font("SansSerif",Font.BOLD,10)); ck.setForeground(Theme.C_BLUE);
            JLabel tx = new JLabel(f);        tx.setFont(new Font("SansSerif",Font.PLAIN,11)); tx.setForeground(new Color(203,213,225));
            row.add(ck); row.add(tx); p.add(row); p.add(gap(6));
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    // ── Reusable builders ─────────────────────────────────────────────────────
    private JPanel vbox(EmptyBorder border) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.C_WHITE); p.setBorder(border); return p;
    }

    private JTextField field() {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8); g2.dispose(); super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner()?Theme.C_BLUE:Theme.C_GRAY_200); g2.setStroke(new BasicStroke(isFocusOwner()?1.8f:1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8); g2.dispose();
            }
        };
        f.setOpaque(false); f.setBackground(Theme.C_GRAY_100); f.setForeground(Theme.C_GRAY_900);
        f.setFont(new Font("SansSerif",Font.PLAIN,13)); f.setBorder(new EmptyBorder(8,12,8,12));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        f.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){f.setBackground(Theme.C_BLUE_LIGHT);f.repaint();}
            public void focusLost  (FocusEvent e){f.setBackground(Theme.C_GRAY_100);  f.repaint();}
        });
        return f;
    }

    private JPasswordField password() {
        JPasswordField f = new JPasswordField();
        f.setOpaque(false); f.setBackground(Theme.C_GRAY_100); f.setForeground(Theme.C_GRAY_900);
        f.setFont(new Font("SansSerif",Font.PLAIN,13)); f.setBorder(new EmptyBorder(8,12,8,4));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,40)); return f;
    }

    private JPanel eyeWrap(JPasswordField pf) {
        final boolean[] show = {false};
        JButton eye = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.C_GRAY_400); g2.setStroke(new BasicStroke(1.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                int cx=getWidth()/2, cy=getHeight()/2;
                if(!show[0]){ int[]xp={cx-9,cx,cx+9,cx},yp={cy,cy-5,cy,cy+5}; g2.drawPolygon(xp,yp,4);
                    g2.setColor(pf.getBackground()); g2.fillOval(cx-3,cy-3,6,6);
                    g2.setColor(Theme.C_GRAY_400);   g2.drawOval(cx-3,cy-3,6,6);
                } else { g2.drawArc(cx-9,cy-3,18,12,0,180);
                    g2.drawLine(cx-6,cy+2,cx-7,cy+6); g2.drawLine(cx,cy+3,cx,cy+7); g2.drawLine(cx+6,cy+2,cx+7,cy+6); }
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        eye.setPreferredSize(new Dimension(36,40)); eye.setContentAreaFilled(false); eye.setFocusPainted(false);
        eye.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        eye.addActionListener(e -> { show[0]=!show[0]; pf.setEchoChar(show[0]?(char)0:'\u2022'); eye.repaint(); });

        JPanel wrap = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pf.getBackground()); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8); g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean foc=pf.isFocusOwner(); g2.setColor(foc?Theme.C_BLUE:Theme.C_GRAY_200); g2.setStroke(new BasicStroke(foc?1.8f:1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8); g2.dispose();
            }
        };
        wrap.setOpaque(false); wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE,40)); wrap.setAlignmentX(0);
        pf.setBorder(new EmptyBorder(8,12,8,4)); pf.setOpaque(false);
        pf.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){pf.setBackground(Theme.C_BLUE_LIGHT);wrap.repaint();}
            public void focusLost  (FocusEvent e){pf.setBackground(Theme.C_GRAY_100);  wrap.repaint();}
        });
        wrap.add(pf, BorderLayout.CENTER); wrap.add(eye, BorderLayout.EAST);
        return wrap;
    }

    private JPanel labeled(String lbl, JComponent field) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false); p.setAlignmentX(0);
        JLabel l = new JLabel(lbl); l.setFont(new Font("SansSerif",Font.BOLD,10)); l.setForeground(Theme.C_GRAY_700); l.setAlignmentX(0);
        field.setAlignmentX(0); p.add(l); p.add(gap(4)); p.add(field); return p;
    }

    private JLabel title(String t) { JLabel l=new JLabel(t); l.setFont(new Font("SansSerif",Font.BOLD,20)); l.setForeground(Theme.C_GRAY_900); l.setAlignmentX(0); return l; }
    private JLabel sub(String t)   { JLabel l=new JLabel(t); l.setFont(new Font("SansSerif",Font.PLAIN,12)); l.setForeground(Theme.C_GRAY_400); l.setAlignmentX(0); return l; }
    private JLabel link(String t)  { JLabel l=new JLabel("<HTML><U>"+t+"</U></HTML>"); l.setFont(new Font("SansSerif",Font.BOLD,12)); l.setForeground(Theme.C_BLUE); l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return l; }
    private Component gap(int n)   { return Box.createVerticalStrut(n); }

    private JPanel switchRow(String prefix, JLabel linkLabel) {
        JLabel pre = new JLabel(prefix+" "); pre.setFont(new Font("SansSerif",Font.PLAIN,12)); pre.setForeground(Theme.C_GRAY_600);
        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); inner.setOpaque(false); inner.add(pre); inner.add(linkLabel);
        JPanel row = new JPanel(); row.setLayout(new BoxLayout(row,BoxLayout.X_AXIS)); row.setOpaque(false); row.setAlignmentX(0); row.add(inner); return row;
    }

    private JSeparator sep() { JSeparator s=new JSeparator(); s.setForeground(Theme.C_GRAY_200); s.setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); return s; }

    private JButton blueBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); g2.dispose();
                g.setColor(getForeground()); g.setFont(getFont()); FontMetrics fm=g.getFontMetrics();
                g.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        b.setBackground(Theme.C_BLUE); b.setForeground(Color.WHITE); b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setOpaque(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE,42)); b.setAlignmentX(0);
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e) {b.setBackground(Theme.C_BLUE_DARK); b.repaint();}
            public void mouseExited (MouseEvent e) {b.setBackground(Theme.C_BLUE);      b.repaint();}
            public void mousePressed(MouseEvent e) {b.setBackground(new Color(0x1e40af));b.repaint();}
            public void mouseReleased(MouseEvent e){b.setBackground(Theme.C_BLUE_DARK); b.repaint();}
        });
        return b;
    }

    private void switchTo(String card, CardLayout cl, JPanel host) { cl.show(host, card); }
    private MouseAdapter click(Runnable r) { return new MouseAdapter(){ public void mouseClicked(MouseEvent e){ r.run(); } }; }
    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE); }

    public void showLogin()  { if (rightCL != null && rightHost != null) switchTo("login",  rightCL, rightHost); }
    public void showSignup() { if (rightCL != null && rightHost != null) switchTo("signup", rightCL, rightHost); }
}