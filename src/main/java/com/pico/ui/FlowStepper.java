package com.pico.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Stepper alur aplikasi PICO (Form 1-5) untuk memperjelas navigasi antar form.
 * Murni presentasi (SRP): tampil di dalam strip Deep Navy di bawah header.
 */
public class FlowStepper extends JPanel {

    public static final String[] TAHAPAN = {
            "Login", "Menu", "Pesanan", "Bayar", "Proses"
    };

    private final int activeIndex;

    public FlowStepper(int activeIndex) {
        this.activeIndex = activeIndex;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        setBorder(new EmptyBorder(8, 20, 12, 20));
        build();
    }

    private void build() {
        for (int i = 0; i < TAHAPAN.length; i++) {
            boolean done = i < activeIndex;
            boolean active = i == activeIndex;
            add(new StepNode(i + 1, TAHAPAN[i], done, active));
            if (i < TAHAPAN.length - 1) {
                add(new Connector(i < activeIndex));
            }
        }
    }

    /** Bulatan bernomor + label tahapan. */
    private static class StepNode extends JComponent {
        private final int number;
        private final String label;
        private final boolean done;
        private final boolean active;

        StepNode(int number, String label, boolean done, boolean active) {
            this.number = number;
            this.label = label;
            this.done = done;
            this.active = active;
            setPreferredSize(new Dimension(96, 52));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int d = 30;
            int cx = getWidth() / 2;
            int cy = 17;
            Color fill;
            Color ring;
            Color numColor;
            if (done) {
                fill = PicoTheme.SUCCESS;
                ring = PicoTheme.SUCCESS;
                numColor = Color.WHITE;
            } else if (active) {
                fill = PicoTheme.ORANGE;
                ring = PicoTheme.GOLD;
                numColor = PicoTheme.TEXT_PRIMARY;
            } else {
                fill = new Color(255, 255, 255, 24);
                ring = new Color(255, 255, 255, 85);
                numColor = Color.WHITE;
            }

            g2.setColor(fill);
            g2.fillOval(cx - d / 2, cy - d / 2, d, d);
            g2.setColor(ring);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - d / 2, cy - d / 2, d, d);

            g2.setColor(numColor);
            g2.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 13));
            String txt = done ? "\u2713" : String.valueOf(number);
            int tw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, cx - tw / 2, cy + 5);

            g2.setFont(new Font(PicoTheme.FONT_FAMILY, active ? Font.BOLD : Font.PLAIN, 11));
            g2.setColor(active ? PicoTheme.GOLD : (done ? Color.WHITE : PicoTheme.BLUE_LIGHT));
            int lw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, cx - lw / 2, 46);
            g2.dispose();
        }
    }

    /** Garis penghubung antar tahapan. */
    private static class Connector extends JComponent {
        private final boolean done;

        Connector(boolean done) {
            this.done = done;
            setPreferredSize(new Dimension(40, 52));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(done ? PicoTheme.SUCCESS : new Color(255, 255, 255, 55));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(0, 17, getWidth(), 17);
            g2.dispose();
        }
    }
}