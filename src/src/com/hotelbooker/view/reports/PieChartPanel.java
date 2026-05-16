package com.hotelbooker.view.reports;

import static com.hotelbooker.view.theme.Theme.*;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class PieChartPanel extends JPanel {
    private String[] labels;
    private int[] vals;
    private Color[] colors;

    public PieChartPanel(String[] labels, int[] vals, Color[] colors) {
        this.labels = labels;
        this.vals = vals;
        this.colors = colors;
        setOpaque(false);
        setPreferredSize(new Dimension(0, 220));
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int total = Arrays.stream(vals).sum();
        int size = Math.min(w, h) - 60;
        int x = (w - size) / 2, y = 10;
        double start = 0;
        for (int i = 0; i < vals.length; i++) {
            double arc = 360.0 * vals[i] / total;
            g2.setColor(colors[i]);
            g2.fillArc(x, y, size, size, (int) start, (int) arc);
            g2.setColor(C_WHITE);
            g2.drawArc(x, y, size, size, (int) start, (int) arc);
            start += arc;
        }
        int ly = y + size + 8;
        int lx = 10;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int i = 0; i < labels.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRect(lx, ly, 12, 12);
            g2.setColor(C_GRAY_700);
            int pct = (int) (100.0 * vals[i] / total);
            g2.drawString(labels[i] + " (" + pct + "%)", lx + 16, ly + 11);
            lx += g2.getFontMetrics().stringWidth(labels[i] + " (" + pct + "%)") + 30;
        }
    }
}
