package com.hotelbooker.view.admin;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.view.guest.GuestsManagementPanel;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdminLayoutPanel extends JPanel {
    public HotelBookerApp app;
    public CardLayout contentLayout = new CardLayout();
    public JPanel contentArea = new JPanel(contentLayout);
    private String[] sections = { "dashboard", "hotels", "bookings", "guests", "settings" };
    private String[] labels = { "Dashboard", "Hotels", "Bookings", "Guests", "Settings" };
    private String[] icons = { "📊", "🏨", "📅", "👥", "⚙️" };
    private JButton[] navBtns;
    private String active = "dashboard";

    private AdminDashboardPanel dashPanel;
    private HotelManagementPanel hotelsPanel;
    private BookingsManagementPanel bookingsPanel;
    private GuestsManagementPanel guestsPanel;
    private AdminSettingsPanel settingsPanel;

    public AdminLayoutPanel(HotelBookerApp app) {
        this.app = app;
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(C_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel logoPanel = new JPanel(new BorderLayout(0, 2));
        logoPanel.setBackground(C_SIDEBAR);
        logoPanel.setBorder(new EmptyBorder(22, 20, 18, 20));
        JLabel logoLabel = new JLabel("HotelManager");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        logoLabel.setForeground(Color.WHITE);
        JLabel subLabel = new JLabel("Admin Portal");
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLabel.setForeground(new Color(148, 163, 184));
        logoPanel.add(logoLabel, BorderLayout.NORTH);
        logoPanel.add(subLabel, BorderLayout.CENTER);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(C_SIDEBAR);
        nav.setBorder(new EmptyBorder(8, 12, 8, 12));
        navBtns = new JButton[sections.length];
        for (int i = 0; i < sections.length; i++) {
            final String sec = sections[i];
            JButton btn = new JButton(icons[i] + "  " + labels[i]);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            btn.setForeground(new Color(203, 213, 225));
            btn.setBackground(C_SIDEBAR);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(10, 12, 10, 12));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> showSection(sec));
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (!sec.equals(active))
                        btn.setBackground(new Color(30, 55, 80));
                }

                public void mouseExited(MouseEvent e) {
                    if (!sec.equals(active))
                        btn.setBackground(C_SIDEBAR);
                }
            });
            navBtns[i] = btn;
            nav.add(btn);
            nav.add(Box.createVerticalStrut(2));
        }
        sidebar.add(nav, BorderLayout.CENTER);

        JPanel userPane = new JPanel(new BorderLayout(0, 6));
        userPane.setBackground(C_SIDEBAR);
        userPane.setBorder(new EmptyBorder(10, 14, 14, 14));
        JPanel userCard = new JPanel(new BorderLayout(0, 2));
        userCard.setBackground(new Color(30, 42, 60));
        userCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel uName = new JLabel("Admin User");
        uName.setFont(new Font("SansSerif", Font.BOLD, 12));
        uName.setForeground(Color.WHITE);
        JLabel uEmail = new JLabel("admin@hotelmanager.com");
        uEmail.setFont(new Font("SansSerif", Font.PLAIN, 10));
        uEmail.setForeground(new Color(148, 163, 184));
        userCard.add(uName, BorderLayout.NORTH);
        userCard.add(uEmail, BorderLayout.CENTER);
        userPane.add(userCard, BorderLayout.NORTH);
        sidebar.add(userPane, BorderLayout.SOUTH);

        dashPanel = new AdminDashboardPanel(app, this);
        hotelsPanel = new HotelManagementPanel(app);
        bookingsPanel = new BookingsManagementPanel(app);
        guestsPanel = new GuestsManagementPanel(app);
        settingsPanel = new AdminSettingsPanel();

        contentArea.add(dashPanel, "dashboard");
        contentArea.add(hotelsPanel, "hotels");
        contentArea.add(bookingsPanel, "bookings");
        contentArea.add(guestsPanel, "guests");
        contentArea.add(settingsPanel, "settings");
        contentArea.setBackground(C_BG);

        add(sidebar, BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);
    }

    public void showSection(String sec) {
        active = sec;
        for (int i = 0; i < sections.length; i++) {
            boolean on = sections[i].equals(sec);
            navBtns[i].setBackground(on ? C_BLUE : C_SIDEBAR);
            navBtns[i].setForeground(on ? Color.WHITE : new Color(203, 213, 225));
        }
        if ("hotels".equals(sec))
            hotelsPanel.refresh();
        contentLayout.show(contentArea, sec);
    }
}
