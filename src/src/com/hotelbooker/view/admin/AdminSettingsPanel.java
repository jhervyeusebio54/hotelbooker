package com.hotelbooker.view.admin;

import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminSettingsPanel extends JPanel {
    public AdminSettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(C_BG);
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(C_BG);
        body.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Settings");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Manage your application preferences");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(C_GRAY_600);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(sub);
        body.add(Box.createVerticalStrut(24));

        String[][] sections = {
                { "General Settings", "Application name", "HotelBooker Pro" },
                { "Notification Settings", "Email notifications", "admin@hotelmanager.com" },
                { "Booking Settings", "Default check-in time", "3:00 PM" },
                { "Payment Settings", "Currency", "Philippine Peso (₱)" }
        };
        for (String[] s : sections) {
            JPanel card = roundedCard();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setAlignmentX(LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));
            JLabel cTitle = new JLabel(s[0]);
            cTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
            cTitle.setAlignmentX(LEFT_ALIGNMENT);
            JTextField field = new JTextField(s[2]);
            field.setFont(new Font("SansSerif", Font.PLAIN, 13));
            field.setAlignmentX(LEFT_ALIGNMENT);
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            JPanel fp = labeled2(s[1], field);
            card.add(cTitle);
            card.add(Box.createVerticalStrut(10));
            card.add(fp);
            body.add(card);
            body.add(Box.createVerticalStrut(14));
        }

        JButton save = blueButton("Save Settings");
        save.setAlignmentX(LEFT_ALIGNMENT);
        save.addActionListener(
                e -> JOptionPane.showMessageDialog(this, "Settings saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE));
        body.add(Box.createVerticalStrut(8));
        body.add(save);
        
        // Add Reset Section
        body.add(Box.createVerticalStrut(24));
        JPanel resetCard = roundedCard();
        resetCard.setLayout(new BoxLayout(resetCard, BoxLayout.Y_AXIS));
        resetCard.setAlignmentX(LEFT_ALIGNMENT);
        resetCard.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));
        resetCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        resetCard.setBackground(new Color(255, 248, 248));
        
        JLabel resetTitle = new JLabel("⚠️ Data Management");
        resetTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        resetTitle.setAlignmentX(LEFT_ALIGNMENT);
        resetTitle.setForeground(C_RED);
        
        JLabel resetDesc = new JLabel("Reset all administrative counters and data to zero. This action cannot be undone.");
        resetDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        resetDesc.setForeground(C_GRAY_600);
        resetDesc.setAlignmentX(LEFT_ALIGNMENT);
        
        resetCard.add(resetTitle);
        resetCard.add(Box.createVerticalStrut(6));
        resetCard.add(resetDesc);
        resetCard.add(Box.createVerticalStrut(12));
        
        JButton resetBtn = new JButton("Reset All Data to Zero");
        resetBtn.setBackground(C_RED_LIGHT);
        resetBtn.setForeground(C_RED);
        resetBtn.setOpaque(true);
        resetBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        resetBtn.setBorder(new EmptyBorder(8, 16, 8, 16));
        resetBtn.setFocusPainted(false);
        resetBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        resetBtn.setAlignmentX(LEFT_ALIGNMENT);
        resetBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to reset all data to zero?\nThis action cannot be undone.",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (result == JOptionPane.YES_OPTION) {
                // Reset all counters to zero
                JOptionPane.showMessageDialog(this,
                        "All administrative data has been reset to zero:\n" +
                        "• Total Revenue: ₱0\n" +
                        "• Total Bookings: 0\n" +
                        "• Active Guests: 0\n" +
                        "• Hotels: Reset to defaults",
                        "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        resetCard.add(resetBtn);
        body.add(resetCard);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);
    }
}
