package com.pico.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.Locale;
import java.util.function.Predicate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DocumentFilter;

/**
 * Tema & komponen UI modern PICO (Deep Navy, Warm Amber/Orange, Cream Canvas &
 * Floating White Card).
 * Murni presentasi (SRP): tidak mengandung logika bisnis.
 */
public class PicoTheme {

    // ==================== PALET BRAND PICO ====================
    /** Latar utama hero header & pil peran aktif (Deep Navy). */
    public static final Color NAVY = new Color(0x14, 0x20, 0x47);
    /** Navy pekat untuk teks utama & bayangan halus. */
    public static final Color NAVY_DARK = new Color(0x0E, 0x17, 0x35);
    /** Navy lebih terang untuk gradasi header & hover gelap. */
    public static final Color NAVY_SOFT = new Color(0x1F, 0x30, 0x64);
    /** Aksen utama oranye amber (CTA, tab aktif, titik logo, fokus input). */
    public static final Color ORANGE = new Color(0xE8, 0x99, 0x40);
    /** Oranye lebih gelap untuk efek hover & aksen teks harga. */
    public static final Color ORANGE_DARK = new Color(0xD4, 0x82, 0x2A);
    /** Kuning keemasan untuk teks eyebrow & cincin dekoratif. */
    public static final Color GOLD = new Color(0xF4, 0xB7, 0x5E);
    /** Latar kanvas bawah krem hangat (Warm Off-White). */
    public static final Color BG_WINDOW = new Color(0xEE, 0xEB, 0xE7);
    /** Permukaan kartu putih bersih. */
    public static final Color BG_CARD = new Color(0xFE, 0xFE, 0xFE);
    /** Permukaan lembut untuk input pasif & sub-panel. */
    public static final Color SURFACE_MUTED = new Color(0xFB, 0xFA, 0xF8);
    /** Latar track navigasi tab tersegmentasi. */
    public static final Color TAB_TRACK = new Color(0xEF, 0xED, 0xE2);
    /** Latar chip akun demo (Soft Peach/Cream). */
    public static final Color CHIP_BG = new Color(0xFC, 0xF2, 0xE1);
    /** Hover chip akun demo. */
    public static final Color CHIP_HOVER = new Color(0xF7, 0xE3, 0xC2);

    // Konstanta kompatibilitas nama lama
    public static final Color BLUE_DARK = NAVY;
    public static final Color BLUE_PRIMARY = ORANGE;
    public static final Color BLUE_ACCENT = ORANGE;
    public static final Color BLUE_LIGHT = new Color(0xC7, 0xD2, 0xEC);
    public static final Color BORDER_CARD = new Color(0xE5, 0xE2, 0xDC);
    public static final Color BORDER_INPUT = new Color(0xD8, 0xD4, 0xCC);
    public static final Color TEXT_PRIMARY = new Color(0x14, 0x1F, 0x48);
    public static final Color TEXT_ON_DARK = Color.WHITE;
    public static final Color TEXT_MUTED = new Color(0x6B, 0x72, 0x80);

    public static final Color SUCCESS = new Color(0x05, 0x96, 0x69);
    public static final Color SUCCESS_SOFT = new Color(0xD1, 0xFA, 0xE5);
    public static final Color WARNING = new Color(0xB4, 0x53, 0x09);
    public static final Color WARNING_SOFT = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xE2, 0xE2);

    public static final String FONT_FAMILY = "Segoe UI";

    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_MICRO = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_KPI_VAL = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_KPI_LBL = new Font(FONT_FAMILY, Font.PLAIN, 13);

    private PicoTheme() {
    }

    /** Memformat angka menjadi rupiah, mis. 15000 -> "Rp 15.000". */
    public static String formatRupiah(int amount) {
        return "Rp " + String.format("%,d", amount).replace(',', '.');
    }

    /**
     * Header Deep Navy dengan ornamen lingkaran oranye & cincin emas tumpang tindih
     * di sudut kanan atas
     * (senada dengan halaman Login PICO).
     */
    public static class GradientHeaderPanel extends JPanel {
        public GradientHeaderPanel() {
            setLayout(new BorderLayout(12, 6));
            setBorder(new EmptyBorder(16, 22, 14, 22));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            GradientPaint gp = new GradientPaint(0, 0, NAVY, w, h, NAVY_SOFT);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            // Ornamen lingkaran solid oranye di pojok kanan atas
            g2.setColor(ORANGE);
            int solidD = Math.max(150, (int) (h * 1.9));
            g2.fill(new Ellipse2D.Double(w - solidD * 0.65, -solidD * 0.48, solidD, solidD));

            // Ornamen cincin berongga kuning keemasan yang berpotongan
            g2.setColor(new Color(GOLD.getRed(), GOLD.getGreen(), GOLD.getBlue(), 195));
            g2.setStroke(new BasicStroke(8f));
            int ringD = Math.max(82, (int) (h * 1.05));
            g2.draw(new Ellipse2D.Double(w - solidD * 0.85, h * 0.12, ringD, ringD));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Panel kartu putih mengambang dengan sudut membulat besar & bayangan lembut.
     */
    public static class CardPanel extends JPanel {
        private final int radius;
        private final boolean dark;

        public CardPanel() {
            this(20, false);
        }

        public CardPanel(int radius) {
            this(radius, false);
        }

        public CardPanel(int radius, boolean dark) {
            this.radius = radius;
            this.dark = dark;
            setOpaque(false);
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // Bayangan ambient lembut bertingkat
            g2.setColor(new Color(20, 32, 71, 10));
            g2.fillRoundRect(4, 6, w - 8, h - 7, radius, radius);
            g2.setColor(new Color(20, 32, 71, 16));
            g2.fillRoundRect(2, 3, w - 4, h - 4, radius, radius);

            // Permukaan kartu
            g2.setColor(dark ? NAVY : BG_CARD);
            g2.fillRoundRect(0, 0, w - 2, h - 4, radius, radius);

            // Garis tepi halus
            g2.setColor(dark ? NAVY_SOFT : BORDER_CARD);
            g2.drawRoundRect(0, 0, w - 2, h - 4, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static CardPanel darkCard() {
        return new CardPanel(20, true);
    }

    public static CardPanel lightCard() {
        return new CardPanel(24, false);
    }

    /**
     * Tombol modern bersudut membulat dengan opsi border & drop shadow berwarna.
     */
    public static class ModernButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private Color textColor;
        private Color borderColor;
        private Color shadowColor;
        private int radius = 14;
        private boolean hovered = false;

        public ModernButton(String text, Color baseColor, Color textColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = darken(baseColor, 0.90f);
            this.textColor = textColor;
            setFont(FONT_BOLD);
            setForeground(textColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setColors(Color base, Color fg) {
            this.baseColor = base;
            this.hoverColor = darken(base, 0.90f);
            this.textColor = fg;
            setForeground(fg);
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setShadowColor(Color shadowColor) {
            this.shadowColor = shadowColor;
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        private static Color darken(Color c, float factor) {
            if (c.getAlpha() < 255) {
                return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.min(255, c.getAlpha() + 30));
            }
            return new Color(
                    Math.max(0, (int) (c.getRed() * factor)),
                    Math.max(0, (int) (c.getGreen() * factor)),
                    Math.max(0, (int) (c.getBlue() * factor)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int padBottom = shadowColor != null ? 4 : 0;

            if (shadowColor != null && isEnabled()) {
                g2.setColor(shadowColor);
                g2.fillRoundRect(3, 4, w - 6, h - 4, radius, radius);
            }

            Color fill = !isEnabled() ? new Color(0xCB, 0xD5, 0xE1) : (hovered ? hoverColor : baseColor);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - padBottom - 1, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - padBottom - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol aksi utama oranye amber dengan teks navy pekat & bayangan hangat
     * (seperti tombol Login).
     */
    public static ModernButton primaryButton(String text) {
        ModernButton btn = new ModernButton(text, ORANGE, TEXT_PRIMARY);
        btn.setShadowColor(new Color(0xE8, 0x99, 0x40, 72));
        return btn;
    }

    /** Tombol sekunder putih/krem dengan garis tepi halus & teks navy. */
    public static ModernButton secondaryButton(String text) {
        ModernButton btn = new ModernButton(text, BG_CARD, TEXT_PRIMARY);
        btn.setBorderColor(BORDER_INPUT);
        return btn;
    }

    /** Tombol navy pekat dengan teks putih. */
    public static ModernButton navyButton(String text) {
        return new ModernButton(text, NAVY, Color.WHITE);
    }

    /** Tombol transparan terang untuk bar header navy. */
    public static ModernButton headerButton(String text) {
        ModernButton btn = new ModernButton(text, new Color(255, 255, 255, 34), Color.WHITE);
        btn.setBorderColor(new Color(255, 255, 255, 70));
        btn.setRadius(12);
        return btn;
    }

    /** Chip pil krem persik untuk pintasan akun demo / quick actions. */
    public static ModernButton chipButton(String text) {
        ModernButton btn = new ModernButton(text, CHIP_BG, TEXT_PRIMARY);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        btn.setRadius(20);
        btn.setMargin(new Insets(6, 14, 6, 14));
        return btn;
    }

    public static ModernButton successButton(String text) {
        return new ModernButton(text, SUCCESS, Color.WHITE);
    }

    public static ModernButton dangerButton(String text) {
        return new ModernButton(text, DANGER, Color.WHITE);
    }

    public static ModernButton warningButton(String text) {
        return new ModernButton(text, ORANGE_DARK, Color.WHITE);
    }

    /** Label mikro huruf kapital tebal seperti "MASUK SEBAGAI", "PASSWORD". */
    public static JLabel microLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(FONT_MICRO);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /** Kartu KPI putih bersih dengan garis aksen warna di sisi kiri. */
    public static JPanel createStatCard(String label, JLabel valueLabel, Color accentColor) {
        CardPanel card = new CardPanel(16, false);
        card.setBorder(new EmptyBorder(12, 16, 14, 16));

        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 4, 4);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(5, 38));

        JPanel textWrap = new JPanel(new BorderLayout(2, 2));
        textWrap.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_KPI_LBL);
        lbl.setForeground(TEXT_MUTED);
        valueLabel.setFont(FONT_KPI_VAL);
        valueLabel.setForeground(TEXT_PRIMARY);
        textWrap.add(lbl, BorderLayout.NORTH);
        textWrap.add(valueLabel, BorderLayout.CENTER);

        card.add(bar, BorderLayout.WEST);
        card.add(textWrap, BorderLayout.CENTER);
        return card;
    }

    public static JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));
        return lbl;
    }

    /**
     * Kartu menu untuk katalog pelanggan (Form 3) bergaya kartu putih bersih.
     */
    public static JPanel createMenuCard(String nama, String stand, String kategori,
            int harga, int stok, Runnable onPilih) {
        CardPanel card = new CardPanel(16, false);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(new EmptyBorder(14, 14, 16, 14));

        JLabel lblNama = new JLabel("<html><b>" + nama + "</b></html>");
        lblNama.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        lblNama.setForeground(TEXT_PRIMARY);
        JLabel lblStand = new JLabel(stand);
        lblStand.setFont(FONT_KPI_LBL);
        lblStand.setForeground(TEXT_MUTED);

        JPanel titleBox = new JPanel(new BorderLayout(2, 2));
        titleBox.setOpaque(false);
        titleBox.add(lblNama, BorderLayout.NORTH);
        titleBox.add(lblStand, BorderLayout.SOUTH);
        card.add(titleBox, BorderLayout.NORTH);

        JLabel lblKategori = new JLabel(kategori);
        lblKategori.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lblKategori.setForeground(ORANGE_DARK);
        lblKategori.setOpaque(true);
        lblKategori.setBackground(CHIP_BG);
        lblKategori.setBorder(new EmptyBorder(3, 8, 3, 8));
        JPanel katWrap = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        katWrap.setOpaque(false);
        katWrap.add(lblKategori);
        card.add(katWrap, BorderLayout.CENTER);

        JLabel lblHarga = new JLabel(formatRupiah(harga));
        lblHarga.setFont(new Font(FONT_FAMILY, Font.BOLD, 15));
        lblHarga.setForeground(TEXT_PRIMARY);

        boolean habis = stok <= 0;
        JLabel lblStok = new JLabel(habis ? "Habis" : "Stok: " + stok);
        lblStok.setFont(FONT_KPI_LBL);
        lblStok.setForeground(habis ? DANGER : SUCCESS);

        JPanel infoBar = new JPanel(new BorderLayout(6, 0));
        infoBar.setOpaque(false);
        infoBar.add(lblHarga, BorderLayout.WEST);
        infoBar.add(lblStok, BorderLayout.EAST);

        ModernButton btnPilih = primaryButton("+ Keranjang");
        btnPilih.setEnabled(!habis);
        btnPilih.addActionListener(e -> onPilih.run());

        JPanel south = new JPanel(new BorderLayout(6, 6));
        south.setOpaque(false);
        south.add(infoBar, BorderLayout.NORTH);
        south.add(btnPilih, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Border membulat dengan efek pendaran (glow) oranye saat kolom input fokus.
     */
    public static class FocusGlowBorder extends AbstractBorder {
        private final int radius;
        private boolean focused;

        public FocusGlowBorder(int radius) {
            this.radius = radius;
        }

        public void setFocused(boolean focused) {
            this.focused = focused;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (focused) {
                g2.setColor(new Color(ORANGE.getRed(), ORANGE.getGreen(), ORANGE.getBlue(), 60));
                g2.setStroke(new BasicStroke(4f));
                g2.draw(new RoundRectangle2D.Double(x + 2, y + 2, width - 5, height - 5, radius, radius));

                g2.setColor(ORANGE);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new RoundRectangle2D.Double(x + 2.5, y + 2.5, width - 6, height - 6, radius, radius));
            } else {
                g2.setColor(BORDER_INPUT);
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(new RoundRectangle2D.Double(x + 2.5, y + 2.5, width - 6, height - 6, radius, radius));
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(10, 14, 10, 14);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(10, 14, 10, 14);
            return insets;
        }
    }

    /**
     * Menerapkan gaya input membulat dengan efek focus glow oranye (seperti desain
     * Login PICO).
     */
    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBackground(SURFACE_MUTED);
        field.setOpaque(true);

        FocusGlowBorder border = new FocusGlowBorder(14);
        field.setBorder(border);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                border.setFocused(true);
                field.setBackground(Color.WHITE);
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                border.setFocused(false);
                field.setBackground(SURFACE_MUTED);
                field.repaint();
            }
        });
    }

    public static void stylePasswordField(JPasswordField field) {
        styleField(field);
    }

    /**
     * Label kecil untuk pesan validasi real-time (merah saat salah, hijau saat
     * valid).
     */
    public static JLabel validationHintLabel() {
        JLabel lbl = new JLabel(" ");
        lbl.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    /**
     * Memasang event KeyListener (keyTyped) untuk menolak karakter non-angka secara
     * instan
     * sekaligus memicu umpan balik pada hintLabel, dilengkapi filter paste
     * (DocumentFilter).
     */
    public static void attachNumericKeyEvent(JTextField field, int maxLength,
            JLabel hintLabel, String nonDigitMsg) {
        // Lapis 1 (DocumentFilter): menyaring huruf jika user melakukan copy-paste
        // (Ctrl+V)
        applyDigitsOnly(field, maxLength);
        // Lapis 2 (Event KeyAdapter): berjalan setiap kali tombol keyboard ditekan
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                // Abaikan tombol kontrol seperti Backspace, Delete, dan Enter agar tetap
                // berfungsi
                if (Character.isISOControl(c)) {
                    return;
                }
                if (!Character.isDigit(c)) {
                    // e.consume() membatalkan event ketikan sehingga huruf/simbol tidak masuk ke
                    // field
                    e.consume();
                    if (hintLabel != null && nonDigitMsg != null) {
                        hintLabel.setForeground(DANGER);
                        hintLabel.setText(nonDigitMsg);
                    }
                } else if (field.getSelectedText() == null && field.getText().length() >= maxLength) {
                    // Batasi jumlah digit maksimal agar tidak melebihi batas kolom database
                    e.consume();
                }
            }
        });
    }

    /**
     * Memasang event DocumentListener & FocusListener agar validasi format berjalan
     * real-time
     * saat mengetik maupun saat kursor berpindah kolom.
     */
    public static void attachLiveValidation(JTextField field, Predicate<String> validator,
            JLabel hintLabel, String invalidMsg, String validMsg) {
        // Logic pengecekan: kosong -> bersihkan pesan; valid -> hijau (✓); belum valid
        // -> merah
        Runnable updateHint = () -> {
            String value = field.getText().trim();
            if (value.isEmpty()) {
                hintLabel.setText(" ");
                hintLabel.setForeground(TEXT_MUTED);
            } else if (validator.test(value)) {
                hintLabel.setForeground(SUCCESS);
                hintLabel.setText("\u2713 " + validMsg);
            } else {
                hintLabel.setForeground(DANGER);
                hintLabel.setText(invalidMsg);
            }
        };

        // Event DocumentListener: otomatis terpanggil setiap ada huruf ditambah atau
        // dihapus
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateHint.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateHint.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateHint.run();
            }
        });

        // Event FocusAdapter: memastikan status validasi diperbarui saat kursor keluar
        // dari kolom
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                updateHint.run();
            }
        });
    }

    /**
     * Membungkus JTextField nomor HP dengan badge prefix "+62" bergaya PICO di sisi
     * kiri (Opsi B).
     */
    public static JPanel wrapPhonePrefixField(JTextField field) {
        JPanel wrap = new JPanel(new BorderLayout(6, 0));
        wrap.setOpaque(false);

        JLabel badge = new JLabel("+62", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(NAVY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(54, 42));

        wrap.add(badge, BorderLayout.WEST);
        wrap.add(field, BorderLayout.CENTER);
        return wrap;
    }

    /**
     * Event khusus nomor HP Indonesia dengan badge "+62" adaptif:
     * - Mengetik 08xxx / 628xxx / +628xxx otomatis disesuaikan menjadi 8xxx (tidak
     * dobel 0 atau 62).
     * - Angka 8 TIDAK dikunci, tetapi langsung terdeteksi valid/tidak secara
     * real-time.
     * - Ketikan huruf/simbol ditolak oleh KeyAdapter (e.consume()).
     */
    public static void attachIndonesianPhoneEvent(JTextField field, JLabel hintLabel) {
        final int maxDigitsAfter62 = 13; // 8 + maksimal 12 digit
        if (field.getDocument() instanceof AbstractDocument) {
            ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                        throws BadLocationException {
                    replace(fb, offset, 0, string, attr);
                }

                @Override
                public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                        throws BadLocationException {
                    String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String inserted = text == null ? "" : text;
                    String combined = current.substring(0, offset) + inserted + current.substring(offset + length);

                    // Ambil hanya angka
                    StringBuilder sb = new StringBuilder(combined.length());
                    for (int i = 0; i < combined.length(); i++) {
                        char c = combined.charAt(i);
                        if (c >= '0' && c <= '9') {
                            sb.append(c);
                        }
                    }
                    String normalized = sb.toString();

                    // Auto-adaptasi prefix +62: hapus awalan '62' (jika lanjut 8/0) dan awalan '0'
                    // agar tidak dobel
                    if (normalized.startsWith("628") || normalized.startsWith("620")) { // adaptasi nomer
                        normalized = normalized.substring(2);
                    }
                    while (normalized.startsWith("0")) {
                        normalized = normalized.substring(1);
                    }
                    if (normalized.length() > maxDigitsAfter62) {
                        normalized = normalized.substring(0, maxDigitsAfter62);
                    }
                    super.replace(fb, 0, fb.getDocument().getLength(), normalized, attrs);
                }
            });
        }

        // Event KeyAdapter: tolak huruf/simbol saat mengetik (kecuali '+' di awal agar
        // tidak mengganggu saat ketik +62)
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (Character.isISOControl(c)) {
                    return;
                }
                if (c == '+' && field.getCaretPosition() == 0) {
                    e.consume();
                    return;
                }
                if (!Character.isDigit(c)) {
                    e.consume();
                    if (hintLabel != null) {
                        hintLabel.setForeground(DANGER);
                        hintLabel.setText("No. HP hanya boleh berisi angka.");
                    }
                }
            }
        });

        // Event DocumentListener & FocusAdapter: deteksi awalan '8' dan panjang 9-13
        // digit tanpa mengunci angka '8'
        Runnable updatePhoneHint = () -> {
            if (hintLabel == null) {
                return;
            }
            String value = field.getText().trim();
            if (value.isEmpty()) {
                hintLabel.setText(" ");
                hintLabel.setForeground(TEXT_MUTED);
            } else if (!value.startsWith("8")) {
                hintLabel.setForeground(DANGER);
                hintLabel.setText("No. HP Indonesia wajib diawali angka 8 setelah +62 (contoh: 812xxxx).");
            } else if (value.length() < 9 || value.length() > maxDigitsAfter62) {
                hintLabel.setForeground(DANGER);
                hintLabel.setText("Panjang nomor setelah +62 wajib 9–13 digit (contoh: 81234567890).");
            } else {
                hintLabel.setForeground(SUCCESS);
                hintLabel.setText("\u2713 Format No. HP valid (+62" + value + ")");
            }
        };

        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePhoneHint.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePhoneHint.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePhoneHint.run();
            }
        });

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                updatePhoneHint.run();
            }
        });
    }

    /**
     * Membatasi JTextField agar hanya dapat menerima karakter angka (0-9) hingga
     * panjang maksimal tertentu.
     */
    public static void applyDigitsOnly(JTextField field, int maxLength) {
        if (!(field.getDocument() instanceof AbstractDocument)) {
            return;
        }
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (string == null) {
                    return;
                }
                String digits = extractDigits(string);
                int allowed = maxLength - fb.getDocument().getLength();
                if (allowed > 0 && !digits.isEmpty()) {
                    super.insertString(fb, offset,
                            digits.substring(0, Math.min(digits.length(), allowed)), attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String digits = text == null ? "" : extractDigits(text);
                int currentLen = fb.getDocument().getLength() - length;
                int allowed = maxLength - currentLen;
                if (allowed < 0) {
                    return;
                }
                String clipped = digits.substring(0, Math.min(digits.length(), allowed));
                if (!clipped.isEmpty() || (text == null || text.isEmpty())) {
                    super.replace(fb, offset, length, clipped, attrs);
                }
            }

            private String extractDigits(String input) {
                StringBuilder sb = new StringBuilder(input.length());
                for (int i = 0; i < input.length(); i++) {
                    char c = input.charAt(i);
                    if (c >= '0' && c <= '9') {
                        sb.append(c);
                    }
                }
                return sb.toString();
            }
        });
    }

    /**
     * Membuka dialog pemilihan berkas yang hanya mengizinkan format file gambar
     * bukan pdf (.jpg, .jpeg, .png, .webp).
     */
    public static File chooseImageFile(Component parent, String dialogTitle) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(dialogTitle);
        // Nonaktifkan opsi "All Files" agar file non-gambar `(.pdf, .exe, .txt)
        // disembunyikan
        fc.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter imageFilter = new FileNameExtensionFilter(
                "File Gambar (*.jpg, *.jpeg, *.png, *.webp)",
                "jpg", "jpeg", "png", "webp");
        fc.setFileFilter(imageFilter);

        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File selected = fc.getSelectedFile();
        // Validasi ulang ekstensi file untuk berjaga jika user mengetik paksa nama file
        // non-gambar
        if (selected == null || !selected.isFile() || !hasImageExtension(selected.getName())) {
            JOptionPane.showMessageDialog(parent,
                    "File yang dipilih tidak valid.\nHarap pilih file gambar berformat .jpg, .jpeg, .png, atau .webp.",
                    "Format File Tidak Didukung", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return selected;
    }

    private static boolean hasImageExtension(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        if (dot <= 0 || dot == lower.length() - 1) {
            return false;
        }
        String ext = lower.substring(dot + 1);
        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext);
    }

    public static void styleCombo(JComboBox<?> cb) {
        cb.setFont(FONT_BODY);
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_PRIMARY);
    }

    // qty hsnys binya bisa angka
    public static void styleSpinner(JSpinner sp) {
        sp.setFont(FONT_BODY);
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(FONT_BODY);
            tf.setForeground(TEXT_PRIMARY);
            tf.setBackground(Color.WHITE);
            // Kunci formatter JSpinner agar tidak menerima karakter non-angka (termasuk
            // saat paste)
            if (tf.getFormatter() instanceof DefaultFormatter) {
                DefaultFormatter formatter = (DefaultFormatter) tf.getFormatter();
                formatter.setAllowsInvalid(false);
                formatter.setCommitsOnValidEdit(true);
            }
            // Event KeyAdapter: langsung tolak huruf/simbol saat diketik di QTY & Stok
            tf.addKeyListener(new KeyAdapter() {
                @Override
                public void keyTyped(KeyEvent e) {
                    char c = e.getKeyChar();
                    if (!Character.isISOControl(c) && !Character.isDigit(c)) { // is digit biar bisa angka hihu!!
                        e.consume();
                    }
                }
            });
        }
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CARD, 1));
        sp.getViewport().setBackground(BG_CARD);
        sp.setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
    }

    /** Styling tabel modern terang & bersih di atas kartu putih. */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xED, 0xEA, 0xE4));
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(CHIP_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_MICRO);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setBackground(TAB_TRACK);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(FONT_BOLD);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? BG_CARD : SURFACE_MUTED);
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    lbl.setBackground(CHIP_BG);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });
    }

    /** Renderer warna badge untuk kolom Status / Ketersediaan. */
    public static DefaultTableCellRenderer statusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(FONT_BOLD);
                String text = value == null ? "" : value.toString().toLowerCase();
                if (!isSelected) {
                    if (text.contains("selesai") || text.equals("ya") || text.contains("buka")) {
                        lbl.setBackground(SUCCESS_SOFT);
                        lbl.setForeground(SUCCESS);
                    } else if (text.contains("siap")) {
                        lbl.setBackground(new Color(0xDB, 0xEA, 0xFE));
                        lbl.setForeground(NAVY);
                    } else if (text.contains("menunggu") || text.contains("diproses") || text.contains("belum")) {
                        lbl.setBackground(WARNING_SOFT);
                        lbl.setForeground(WARNING);
                    } else if (text.contains("batal") || text.equals("tidak") || text.contains("tutup")) {
                        lbl.setBackground(DANGER_SOFT);
                        lbl.setForeground(DANGER);
                    } else {
                        lbl.setBackground(TAB_TRACK);
                        lbl.setForeground(TEXT_PRIMARY);
                    }
                }
                return lbl;
            }
        };
    }

    /** Visualisasi kotak QRIS simulasi yang digambar dengan Java2D. */
    public static class QrisVisualPanel extends JPanel {
        private String seedText = "PICO-QRIS";

        public QrisVisualPanel() {
            setPreferredSize(new Dimension(112, 112));
            setMinimumSize(new Dimension(112, 112));
            setOpaque(false);
        }

        public void setSeedText(String seedText) {
            this.seedText = (seedText == null || seedText.isEmpty()) ? "PICO-QRIS" : seedText;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight());
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, size - 1, size - 1, 14, 14);
            g2.setColor(ORANGE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, size - 3, size - 3, 14, 14);

            int pad = 11;
            int grid = 11;
            int cell = (size - pad * 2) / grid;
            int hash = seedText.hashCode();

            g2.setColor(NAVY);
            for (int r = 0; r < grid; r++) {
                for (int c = 0; c < grid; c++) {
                    boolean finder = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3);
                    boolean fill;
                    if (finder) {
                        int lr = r < 3 ? r : r - (grid - 3);
                        int lc = c < 3 ? c : c - (grid - 3);
                        fill = !(lr == 1 && lc == 1);
                    } else {
                        fill = (((hash >>> ((r * 3 + c) % 24)) ^ (r * 7 + c * 13)) & 1) == 1;
                    }
                    if (fill) {
                        g2.fillRect(pad + c * cell, pad + r * cell, cell - 1, cell - 1);
                    }
                }
            }
            g2.dispose();
        }
    }
}