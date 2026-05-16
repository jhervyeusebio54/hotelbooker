package com.hotelbooker.view.booking;

import com.hotelbooker.HotelBookerApp;
import com.hotelbooker.model.BookingData;
import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class ConfirmationPanel extends JPanel {
    private HotelBookerApp app;

    public ConfirmationPanel(HotelBookerApp app) {
        this.app = app;
        setBackground(C_BG);
        setLayout(new BorderLayout());
    }

    public void load(BookingData bd) {
        removeAll();
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        header.setBackground(C_WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_GRAY_200));
        JButton backBtn = linkButton("← Back to Search");
        backBtn.addActionListener(e -> app.showSearch());
        header.add(backBtn);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(30, 60, 40, 60));

        JPanel banner = new JPanel(new BorderLayout(0, 6));
        banner.setOpaque(false);
        banner.setAlignmentX(CENTER_ALIGNMENT);
        JLabel icon = new JLabel("✅", SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 52));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title = new JLabel("Booking Confirmed!", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Thank you for your reservation, " + bd.getFirstName() + "!", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(C_GRAY_600);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        body.add(icon);
        body.add(Box.createVerticalStrut(6));
        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(sub);
        body.add(Box.createVerticalStrut(24));

        JPanel card = roundedCard();
        card.setAlignmentX(CENTER_ALIGNMENT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(720, Integer.MAX_VALUE));

        JPanel confRow = new JPanel(new BorderLayout());
        confRow.setOpaque(false);
        JPanel confLeft = new JPanel(new BorderLayout(0, 2));
        confLeft.setOpaque(false);
        JLabel confLabel = new JLabel("Confirmation Number");
        confLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        confLabel.setForeground(C_GRAY_600);
        JLabel confNum = new JLabel(bd.getConfirmationNumber());
        confNum.setFont(new Font("SansSerif", Font.BOLD, 22));
        confNum.setForeground(C_BLUE);
        confLeft.add(confLabel, BorderLayout.NORTH);
        confLeft.add(confNum, BorderLayout.CENTER);
        JPanel confRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        confRight.setOpaque(false);
        confRight.add(pill("✓ Confirmed", C_GREEN_LIGHT, C_GREEN));
        confRow.add(confLeft, BorderLayout.WEST);
        confRow.add(confRight, BorderLayout.EAST);
        card.add(confRow);
        card.add(Box.createVerticalStrut(12));
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(LEFT_ALIGNMENT);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(14));

        JPanel cols = new JPanel(new GridLayout(1, 2, 20, 0));
        cols.setOpaque(false);
        JPanel col1 = new JPanel();
        col1.setLayout(new BoxLayout(col1, BoxLayout.Y_AXIS));
        col1.setOpaque(false);
        JPanel col2 = new JPanel();
        col2.setLayout(new BoxLayout(col2, BoxLayout.Y_AXIS));
        col2.setOpaque(false);

        addBoldLabel(col1, "Hotel Information");
        col1.add(Box.createVerticalStrut(8));
        addInfoRow(col1, "🏨 Hotel", bd.getHotel().getName());
        addInfoRow(col1, "📍 Location", bd.getHotel().getLocation());
        addInfoRow(col1, "📅 Check-in", bd.getCheckIn() + " (After 3:00 PM)");
        addInfoRow(col1, "📅 Check-out", bd.getCheckOut() + " (Before 11:00 AM)");

        addBoldLabel(col2, "Booking Details");
        col2.add(Box.createVerticalStrut(8));
        addInfoRow(col2, "Room", bd.getRoom().getName());
        addInfoRow(col2, "Guest", bd.getFirstName() + " " + bd.getLastName());
        addInfoRow(col2, "Email", bd.getEmail());
        addInfoRow(col2, "Phone", bd.getPhone());

        cols.add(col1);
        cols.add(col2);
        card.add(cols);
        card.add(Box.createVerticalStrut(14));

        JSeparator sep2 = new JSeparator();
        sep2.setAlignmentX(LEFT_ALIGNMENT);
        sep2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep2);
        card.add(Box.createVerticalStrut(12));

        addBoldLabel(card, "Price Summary");
        card.add(Box.createVerticalStrut(6));
        int nights = 1;
        double sub2 = bd.getRoom().getPrice() * nights;
        double tax = sub2 * 0.1;
        double tot = sub2 + tax;
        addInfoRow(card, "₱" + bd.getRoom().getPrice() + " × " + nights + " night", "₱" + String.format("%.2f", sub2));
        addInfoRow(card, "Taxes & fees", "₱" + String.format("%.2f", tax));
        JLabel totalRow = new JLabel("Total Paid:  ₱" + String.format("%.2f", tot));
        totalRow.setFont(new Font("SansSerif", Font.BOLD, 15));
        totalRow.setForeground(C_BLUE);
        totalRow.setAlignmentX(LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(6));
        card.add(totalRow);

        body.add(card);
        body.add(Box.createVerticalStrut(16));

        JPanel emailBox = new JPanel(new BorderLayout(10, 0));
        emailBox.setBackground(C_BLUE_LIGHT);
        emailBox.setBorder(new CompoundBorder(new LineBorder(C_BLUE, 1, true), new EmptyBorder(12, 14, 12, 14)));
        emailBox.setMaximumSize(new Dimension(720, Integer.MAX_VALUE));
        emailBox.setAlignmentX(CENTER_ALIGNMENT);
        JLabel mailIcon = new JLabel("✉️");
        mailIcon.setFont(new Font("SansSerif", Font.PLAIN, 22));
        JLabel mailMsg = new JLabel("<html>A confirmation email has been sent to <b>" + bd.getEmail()
                + "</b>. Please keep it for your records.</html>");
        mailMsg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        emailBox.add(mailIcon, BorderLayout.WEST);
        emailBox.add(mailMsg, BorderLayout.CENTER);
        body.add(emailBox);
        body.add(Box.createVerticalStrut(16));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(CENTER_ALIGNMENT);
        JButton newSearch = blueButton("Book Another Hotel");
        JButton print = outlineButton("Print Confirmation");
        print.addActionListener(
                e -> JOptionPane.showMessageDialog(this, "Printing...", "Print", JOptionPane.INFORMATION_MESSAGE));
        newSearch.addActionListener(e -> app.showSearch());
        btns.add(print);
        btns.add(newSearch);
        body.add(btns);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void addInfoRow(JPanel p, String label, String value) {
        JLabel row = new JLabel("<html><span style='color:#6b7280'>" + label + ":</span>  " + value + "</html>");
        row.setFont(new Font("SansSerif", Font.PLAIN, 12));
        row.setAlignmentX(LEFT_ALIGNMENT);
        p.add(row);
        p.add(Box.createVerticalStrut(4));
    }

    private void addBoldLabel(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l);
    }
}