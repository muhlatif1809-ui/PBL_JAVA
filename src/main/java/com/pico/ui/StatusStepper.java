package com.pico.ui;

import com.pico.status.StatusPesanan;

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
 * Stepper visual status pesanan di atas kartu putih:
 * Belum Bayar -> Menunggu -> Diproses -> Siap -> Selesai.
 * Bila pesanan dibatalkan, seluruh tahapan ditandai merah.
 * Murni presentasi (SRP).
 */
public class StatusStepper extends JPanel {

    private static final String[] TAHAP = {
            "Belum Bayar", "Menunggu", "Diproses", "Siap", "Selesai"
    };

    private final StatusPesanan status;

    public StatusStepper(StatusPesanan status) {
        this.status = status == null ? StatusPesanan.BELUM_BAYAR : status;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        setBorder(new EmptyBorder(6, 4, 6, 4));
        build();
    }

    private int activeIndex() {
        switch (status) {
            case BELUM_BAYAR: return 0;
            case MENUNGGU:    return 1;
            case DIPROSES:    return 2;
            case SIAP:        return 3;
            case SELESAI:     return 4;
            default:          return -1;
        }
    }

    private void build() {
        int active = activeIndex();
        for (int i = 0; i < TAHAP.length; i++) {
            boolean batal = status == StatusPesanan.BATAL;
            boolean done = !batal && i < active;
            boolean current = !batal && i == active;
            add(new Node(i + 1, TAHAP[i], done, current, batal));
            if (i < TAHAP.length - 1) {
                add(new Link(!batal && i < active, batal));
            }
        }
    }

    private static class Node extends JComponent {
        private final int number;
        private final String label;
        private final boolean done;
        private final boolean current;
        private final boolean batal;

        Node(int number, String label, boolean done, boolean current, boolean batal) {
            this.number = number;
            this.label = label;
            this.done = done;
            this.current = current;
            this.batal = batal;
            setPreferredSize(new Dimension(82, 54));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int d = 28;
            int cx = getWidth() / 2;
            int cy = 16;

            Color fill;
            Color numColor;
            if (batal) {
                fill = PicoTheme.DANGER;
                numColor = Color.WHITE;
            } else if (done) {
                fill = PicoTheme.SUCCESS;
                numColor = Color.WHITE;
            } else if (current) {
                fill = PicoTheme.ORANGE;
                numColor = PicoTheme.TEXT_PRIMARY;
            } else {
                fill = PicoTheme.TAB_TRACK;
                numColor = PicoTheme.TEXT_MUTED;
            }

            g2.setColor(fill);
            g2.fillOval(cx - d / 2, cy - d / 2, d, d);

            g2.setColor(numColor);
            g2.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 12));
            String txt = done ? "\u2713" : String.valueOf(number);
            int tw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, cx - tw / 2, cy + 5);

            Color labelColor;
            if (batal) {
                labelColor = PicoTheme.DANGER;
            } else if (done || current) {
                labelColor = PicoTheme.TEXT_PRIMARY;
            } else {
                labelColor = PicoTheme.TEXT_MUTED;
            }

            g2.setColor(labelColor);
            g2.setFont(new Font(PicoTheme.FONT_FAMILY, (current || batal) ? Font.BOLD : Font.PLAIN, 11));
            int lw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, cx - lw / 2, 46);
            g2.dispose();
        }
    }

    private static class Link extends JComponent {
        private final boolean done;
        private final boolean batal;

        Link(boolean done, boolean batal) {
            this.done = done;
            this.batal = batal;
            setPreferredSize(new Dimension(24, 54));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(batal ? PicoTheme.DANGER : (done ? PicoTheme.SUCCESS : PicoTheme.BORDER_INPUT));
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(0, 16, getWidth(), 16);
            g2.dispose();
        }
    }
}