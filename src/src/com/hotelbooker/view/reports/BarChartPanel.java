package com.hotelbooker.view.reports;

import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class BarChartPanel extends JPanel {
    private String[] labels;
    private int[] vals1, vals2;

    public BarChartPanel(String[] labels, int[] vals1, int[] vals2) {
        this.labels = labels;
        this.vals1 = vals1;
        this.vals2 = vals2;
        setOpaque(false);
        setPreferredSize(new Dimension(0, 220));
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight(), pad = 36, barW = 18, gap = 8;
        int n = labels.length;
        int maxV = Arrays.stream(vals1).max().getAsInt();
        int slotW = (w - 2 * pad) / n;

        g2.setColor(C_GRAY_200);
        for (int i = 0; i <= 4; i++) {
            int y = pad + (h - 2 * pad) * i / 4;
            g2.drawLine(pad, y, w - pad, y);
        }

        for (int i = 0; i < n; i++) {
            int cx = pad + slotW * i + slotW / 2;
            int bh1 = (int) ((double) vals1[i] / maxV * (h - 2 * pad - 10));
            g2.setColor(C_BLUE);
            g2.fillRoundRect(cx - barW - gap / 2, h - pad - bh1, barW, bh1, 4, 4);
            int bh2 = (int) ((double) vals2[i] / vals2[n - 1] * (h - 2 * pad - 10) * 0.7);
            g2.setColor(C_GREEN);
            g2.fillRoundRect(cx + gap / 2, h - pad - bh2, barW, bh2, 4, 4);
            g2.setColor(C_GRAY_600);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(labels[i], cx - fm.stringWidth(labels[i]) / 2, h - pad + 12);
        }
        g2.setColor(C_BLUE);
        g2.fillRect(pad, h - 14, 10, 10);
        g2.setColor(C_GRAY_700);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString("Revenue", pad + 14, h - 5);
        g2.setColor(C_GREEN);
        g2.fillRect(pad + 70, h - 14, 10, 10);
        g2.setColor(C_GRAY_700);
        g2.drawString("Bookings", pad + 84, h - 5);
    }
}
