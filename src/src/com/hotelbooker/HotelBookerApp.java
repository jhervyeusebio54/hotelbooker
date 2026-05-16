package com.hotelbooker;

import com.hotelbooker.model.BookingData;
import com.hotelbooker.model.Hotel;
import com.hotelbooker.model.Room;
import com.hotelbooker.model.User;
import com.hotelbooker.util.UserManager;
import com.hotelbooker.view.auth.AuthDialog;
import com.hotelbooker.view.hotel.HotelSearchPanel;
import com.hotelbooker.view.hotel.HotelDetailPanel;
import com.hotelbooker.view.booking.BookingFormPanel;
import com.hotelbooker.view.booking.ConfirmationPanel;
import com.hotelbooker.view.admin.AdminLayoutPanel;

import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HotelBookerApp extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private HotelSearchPanel searchPanel;
    private HotelDetailPanel detailPanel;
    private BookingFormPanel bookingPanel;
    private ConfirmationPanel confirmPanel;
    private AdminLayoutPanel adminPanel;

    private Hotel selectedHotel;
    private Room selectedRoom;
    private BookingData bookingData;
    private String mode = "customer";

    private User currentUser;
    private JPanel authButtonsPanel;
    private JButton loginBtn, signupBtn, logoutBtn;
    private JLabel userLabel;

    private BookingData pendingBooking;

    public HotelBookerApp() {
        super("HotelBooker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 820);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);

        searchPanel = new HotelSearchPanel(this);
        detailPanel = new HotelDetailPanel(this);
        bookingPanel = new BookingFormPanel(this);
        confirmPanel = new ConfirmationPanel(this);
        adminPanel = new AdminLayoutPanel(this);

        mainPanel.add(searchPanel, "search");
        mainPanel.add(detailPanel, "detail");
        mainPanel.add(bookingPanel, "booking");
        mainPanel.add(confirmPanel, "confirm");
        mainPanel.add(adminPanel, "admin");

        setLayout(new BorderLayout());
        add(buildNavbar(), BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        showSearch();
    }

    // ── Single global navbar ─────────────────────────────────────────────────
    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(C_WHITE);
        nav.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, C_GRAY_200),
                new EmptyBorder(10, 24, 10, 24)));

        // Brand — left
        JLabel brand = new JLabel("HotelBooker");
        brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        brand.setForeground(C_BLUE);
        nav.add(brand, BorderLayout.WEST);

        // Auth buttons slot — right
        authButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        authButtonsPanel.setOpaque(false);
        nav.add(authButtonsPanel, BorderLayout.EAST);

        // Build reusable buttons
        loginBtn = navSolidBtn("Log In");
        signupBtn = navOutlineBtn("Sign Up");
        logoutBtn = navSolidBtn("Log Out");

        userLabel = new JLabel();
        userLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        userLabel.setForeground(C_GRAY_700);

        loginBtn.addActionListener(e -> {
            new AuthDialog(this).showLogin();
        });
        signupBtn.addActionListener(e -> {
            new AuthDialog(this).showSignup();
        });
        logoutBtn.addActionListener(e -> {
            UserManager.logout();
            currentUser = null;
            mode = "customer";
            updateHeader();
            SwingUtilities.invokeLater(this::showSearch);
        });

        updateHeader();
        return nav;
    }

    private void updateHeader() {
        if (authButtonsPanel == null)
            return;
        authButtonsPanel.removeAll();
        if (currentUser == null) {
            authButtonsPanel.add(loginBtn);
            authButtonsPanel.add(signupBtn);
        } else {
            userLabel.setText("Welcome, " + currentUser.getFullName());
            authButtonsPanel.add(userLabel);
            authButtonsPanel.add(logoutBtn);
        }
        authButtonsPanel.revalidate();
        authButtonsPanel.repaint();
    }

    // ── Solid blue button ────────────────────────────────────────────────────
    private JButton navSolidBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                g.setColor(getForeground());
                g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }

            @Override
            protected void paintBorder(Graphics g) {
            }
        };
        b.setBackground(C_BLUE);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(90, 34));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(C_BLUE_DARK);
                b.repaint();
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(C_BLUE);
                b.repaint();
            }
        });
        return b;
    }

    // ── Outline button ───────────────────────────────────────────────────────
    private JButton navOutlineBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                g.setColor(getForeground());
                g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BLUE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        b.setBackground(C_WHITE);
        b.setForeground(C_BLUE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(90, 34));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(C_BLUE_LIGHT);
                b.repaint();
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(C_WHITE);
                b.repaint();
            }
        });
        return b;
    }

    public void handleLogin(User u) {
        this.currentUser = u;
        updateHeader();
        if ("admin".equalsIgnoreCase(u.getRole())) {
            mode = "admin";
            adminPanel.showSection("dashboard");
            cardLayout.show(mainPanel, "admin");
            return;
        }
        if (pendingBooking != null) {
            bookingData = pendingBooking;
            pendingBooking = null;
            showBooking();
            return;
        }
        showSearch();
    }

    public void requestBooking(BookingData bd) {
        if (UserManager.getCurrentUser() == null) {
            pendingBooking = bd;
            JOptionPane.showMessageDialog(this,
                    "Please log in or sign up to complete your booking",
                    "Authentication Required", JOptionPane.INFORMATION_MESSAGE);
            new AuthDialog(this).showLogin();
            return;
        }
        this.bookingData = bd;
        showBooking();
    }

    public Hotel getSelectedHotel() {
        return selectedHotel;
    }

    public void setSelectedHotel(Hotel h) {
        this.selectedHotel = h;
    }

    public Room getSelectedRoom() {
        return selectedRoom;
    }

    public void setSelectedRoom(Room r) {
        this.selectedRoom = r;
    }

    public BookingData getBookingData() {
        return bookingData;
    }

    public void setBookingData(BookingData b) {
        this.bookingData = b;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public RepositoryAdapter getHotelRepository() {
        return new RepositoryAdapter();
    }

    public void showSearch() {
        searchPanel.refresh();
        cardLayout.show(mainPanel, "search");
    }

    public void showDetail() {
        detailPanel.load(selectedHotel);
        cardLayout.show(mainPanel, "detail");
    }

    public void showBooking() {
        bookingPanel.load(selectedHotel, selectedRoom);
        cardLayout.show(mainPanel, "booking");
    }

    public void showConfirm() {
        confirmPanel.load(bookingData);
        cardLayout.show(mainPanel, "confirm");
    }
}