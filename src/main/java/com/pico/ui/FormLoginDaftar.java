package com.pico.ui;

import com.pico.model.Profile;
import com.pico.service.AuthService;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.io.File;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * FORM 1: Login, Daftar Pelanggan, dan Lupa Password (Pelanggan, Penjual &
 * Admin).
 * Desain mengikuti tampilan modern PICO: Split Navy-Cream Background, Ornamen
 * Geometris,
 * Floating White Card, Segmented Tab Bar, Pil Role Selector, Focus-Glow Inputs,
 * dan Demo Chips.
 */
public class FormLoginDaftar extends JFrame {

    private static final String CARD_LOGIN = "login";
    private static final String CARD_DAFTAR = "daftar";
    private static final String CARD_LUPA = "lupa";

    private final AppContext ctx;
    private CardLayout cardLayout;
    private JPanel formHolder;

    // Tab buttons
    private TabButton tabLogin;
    private TabButton tabDaftar;
    private TabButton tabLupa;

    // Login state
    private String selectedRoleLogin = "pelanggan";
    private RolePillButton btnRolePelanggan;
    private RolePillButton btnRolePenjual;
    private RolePillButton btnRoleAdmin;
    private JTextField txtUserLogin;
    private JPasswordField txtPassLogin;

    // Daftar state
    private JRadioButton rbPolinema;
    private JRadioButton rbUmum;
    private JPanel polinemaSection;
    private JTextField txtDaftarNim;
    private JTextField txtKtmPath;
    private JButton btnPilihKtm;
    private JTextField txtDaftarNama;
    private JTextField txtDaftarUser;
    private JTextField txtDaftarHp;
    private JTextField txtDaftarEmail;
    private JPasswordField txtDaftarPass;
    private JPasswordField txtDaftarKonf;

    // Lupa password state
    private String selectedRoleLupa = "pelanggan";
    private RolePillButton btnLupaPelanggan;
    private RolePillButton btnLupaPenjual;
    private JTextField txtLupaUser;
    private JTextField txtLupaHp;
    private JPasswordField txtLupaPassBaru;
    private JPasswordField txtLupaKonf;

    public FormLoginDaftar(AppContext ctx) {
        this.ctx = ctx;

        setTitle("PICO — Masuk ke Aplikasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 720);
        setMinimumSize(new Dimension(460, 650));
        setLocationRelativeTo(null);

        SplitHeroRootPanel root = new SplitHeroRootPanel();
        root.setLayout(new BorderLayout());

        root.add(buildHeroBranding(), BorderLayout.NORTH);
        root.add(buildFloatingCardWrapper(), BorderLayout.CENTER);

        setContentPane(root);
        selectTab(CARD_LOGIN);
    }

    /**
     * Latar split: Deep Navy di bagian atas + ornamen lingkaran/cincin kanan atas,
     * Cream di bagian bawah.
     */
    private static class SplitHeroRootPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int splitY = Math.min(235, (int) (h * 0.34));

            // Latar bawah krem hangat
            g2.setColor(PicoTheme.BG_WINDOW);
            g2.fillRect(0, 0, w, h);

            // Latar atas Deep Navy
            g2.setColor(PicoTheme.NAVY);
            g2.fillRect(0, 0, w, splitY);

            // Ornamen lingkaran solid oranye kanan atas (bleeding off-canvas)
            g2.setColor(PicoTheme.ORANGE);
            g2.fill(new Ellipse2D.Double(w - 175, -55, 225, 225));

            // Ornamen cincin kuning keemasan saling berpotongan
            g2.setColor(new Color(PicoTheme.GOLD.getRed(), PicoTheme.GOLD.getGreen(), PicoTheme.GOLD.getBlue(), 215));
            g2.setStroke(new BasicStroke(11f));
            g2.draw(new Ellipse2D.Double(w - 200, 75, 118, 118));

            g2.dispose();
        }
    }

    /** Bagian branding kiri atas: SELAMAT DATANG, PICO., dan tagline 2 baris. */
    private JPanel buildHeroBranding() {
        JPanel hero = new JPanel();
        hero.setOpaque(false);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(30, 34, 18, 34));

        JLabel lblWelcome = new JLabel("S E L A M A T   D A T A N G");
        lblWelcome.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 11));
        lblWelcome.setForeground(PicoTheme.GOLD);
        lblWelcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblBrand = new JLabel("<html><span style='color:#FFFFFF;'>PICO</span>"
                + "<span style='color:#E89940;'>.</span></html>");
        lblBrand.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 42));
        lblBrand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html><div style='color:#E2E8F0;line-height:1.35;'>"
                + "Pesan dulu, makan tanpa antre di<br>Kantin AX Polinema.</div></html>");
        lblTagline.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 14));
        lblTagline.setAlignmentX(LEFT_ALIGNMENT);

        hero.add(lblWelcome);
        hero.add(Box.createVerticalStrut(4));
        hero.add(lblBrand);
        hero.add(Box.createVerticalStrut(6));
        hero.add(lblTagline);
        return hero;
    }

    /** Kartu putih mengambang yang menumpuk tepat di batas navy & krem. */
    private JPanel buildFloatingCardWrapper() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(4, 24, 24, 24));

        PicoTheme.CardPanel card = new PicoTheme.CardPanel(26, false);
        card.setBorder(new EmptyBorder(20, 22, 22, 22));
        card.setLayout(new BorderLayout(0, 16));

        card.add(buildSegmentedTabs(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        formHolder = new JPanel(cardLayout);
        formHolder.setOpaque(false);
        formHolder.add(buildLoginPanel(), CARD_LOGIN);
        formHolder.add(wrapScrollable(buildDaftarPanel()), CARD_DAFTAR);
        formHolder.add(wrapScrollable(buildLupaPanel()), CARD_LUPA);

        card.add(formHolder, BorderLayout.CENTER);
        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    private JScrollPane wrapScrollable(JPanel content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    /**
     * Bar tab tersegmentasi (Login | Daftar Pelanggan | Lupa Password) di dalam
     * track krem.
     */
    private JPanel buildSegmentedTabs() {
        JPanel track = new JPanel(new GridLayout(1, 3, 4, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PicoTheme.TAB_TRACK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        track.setOpaque(false);
        track.setBorder(new EmptyBorder(5, 5, 5, 5));
        track.setPreferredSize(new Dimension(0, 48));

        tabLogin = new TabButton("Login");
        tabDaftar = new TabButton("Daftar Pelanggan");
        tabLupa = new TabButton("Lupa Password");

        tabLogin.addActionListener(e -> selectTab(CARD_LOGIN));
        tabDaftar.addActionListener(e -> selectTab(CARD_DAFTAR));
        tabLupa.addActionListener(e -> selectTab(CARD_LUPA));

        track.add(tabLogin);
        track.add(tabDaftar);
        track.add(tabLupa);
        return track;
    }

    private void selectTab(String cardName) {
        tabLogin.setActive(CARD_LOGIN.equals(cardName));
        tabDaftar.setActive(CARD_DAFTAR.equals(cardName));
        tabLupa.setActive(CARD_LUPA.equals(cardName));
        cardLayout.show(formHolder, cardName);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;

        // 1. MASUK SEBAGAI + 3 Role Pills
        gc.gridy = 0;
        gc.insets = new Insets(2, 0, 6, 0);
        panel.add(PicoTheme.microLabel("MASUK SEBAGAI"), gc);

        JPanel roleRow = new JPanel(new GridLayout(1, 3, 10, 0));
        roleRow.setOpaque(false);
        roleRow.setPreferredSize(new Dimension(0, 42));

        btnRolePelanggan = new RolePillButton("Pelanggan");
        btnRolePenjual = new RolePillButton("Penjual");
        btnRoleAdmin = new RolePillButton("Admin");

        btnRolePelanggan.addActionListener(e -> selectRoleLogin("pelanggan"));
        btnRolePenjual.addActionListener(e -> selectRoleLogin("penjual"));
        btnRoleAdmin.addActionListener(e -> selectRoleLogin("admin"));

        roleRow.add(btnRolePelanggan);
        roleRow.add(btnRolePenjual);
        roleRow.add(btnRoleAdmin);
        selectRoleLogin("pelanggan");

        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(roleRow, gc);

        // 2. USERNAME / EMAIL / NIM
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 6, 0);
        panel.add(PicoTheme.microLabel("USERNAME / EMAIL / NIM"), gc);

        txtUserLogin = new JTextField();
        PicoTheme.styleField(txtUserLogin);
        txtUserLogin.setPreferredSize(new Dimension(0, 46));
        txtUserLogin.addActionListener(e -> txtPassLogin.requestFocusInWindow());

        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(txtUserLogin, gc);

        // 3. PASSWORD
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 6, 0);
        panel.add(PicoTheme.microLabel("PASSWORD"), gc);

        txtPassLogin = new JPasswordField();
        PicoTheme.stylePasswordField(txtPassLogin);
        txtPassLogin.setPreferredSize(new Dimension(0, 46));
        txtPassLogin.addActionListener(e -> prosesLogin());

        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 18, 0);
        panel.add(txtPassLogin, gc);

        // 4. Primary CTA Button
        PicoTheme.ModernButton btnLogin = PicoTheme.primaryButton("Masuk ke Aplikasi \u2192");
        btnLogin.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 15));
        btnLogin.setPreferredSize(new Dimension(0, 52));
        btnLogin.setRadius(16);
        btnLogin.addActionListener(e -> prosesLogin());

        gc.gridy = 6;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(btnLogin, gc);

        // 5. Akun Demo Quick-Fill Chips
        JLabel lblDemo = new JLabel("Akun demo (klik untuk isi otomatis)", SwingConstants.CENTER);
        lblDemo.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblDemo.setForeground(PicoTheme.TEXT_MUTED);

        gc.gridy = 7;
        gc.insets = new Insets(2, 0, 8, 0);
        panel.add(lblDemo, gc);

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        chipRow.setOpaque(false);

        PicoTheme.ModernButton chipPenjual1 = PicoTheme.chipButton("Penjual 1");
        chipPenjual1.addActionListener(e -> isiDemo("penjual", "penjual1", "123456"));

        PicoTheme.ModernButton chipPenjual2 = PicoTheme.chipButton("Penjual 2");
        chipPenjual2.addActionListener(e -> isiDemo("penjual", "penjual2", "123456"));

        PicoTheme.ModernButton chipPelanggan = PicoTheme.chipButton("Pelanggan");
        chipPelanggan.addActionListener(e -> isiDemo("pelanggan", "pelanggan1", "123456"));

        chipRow.add(chipPenjual1);
        chipRow.add(chipPenjual2);
        chipRow.add(chipPelanggan);

        gc.gridy = 8;
        gc.insets = new Insets(0, 0, 4, 0);
        panel.add(chipRow, gc);

        // Filler agar semua elemen rata atas
        gc.gridy = 9;
        gc.weighty = 1.0;
        panel.add(Box.createGlue(), gc);

        return panel;
    }

    private void selectRoleLogin(String role) {
        this.selectedRoleLogin = role;
        btnRolePelanggan.setSelectedRole("pelanggan".equals(role));
        btnRolePenjual.setSelectedRole("penjual".equals(role));
        btnRoleAdmin.setSelectedRole("admin".equals(role));
    }

    private void isiDemo(String role, String user, String pass) {
        selectRoleLogin(role);
        txtUserLogin.setText(user);
        txtPassLogin.setText(pass);
        txtUserLogin.requestFocusInWindow();
    }

    private JPanel buildDaftarPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 2, 10, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        // Status radio
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 4, 0);
        panel.add(PicoTheme.microLabel("STATUS PELANGGAN"), gc);

        rbPolinema = new JRadioButton("Mahasiswa Polinema", true);
        rbUmum = new JRadioButton("Umum");
        rbPolinema.setOpaque(false);
        rbUmum.setOpaque(false);
        rbPolinema.setForeground(PicoTheme.TEXT_PRIMARY);
        rbUmum.setForeground(PicoTheme.TEXT_PRIMARY);
        rbPolinema.setFont(PicoTheme.FONT_BODY);
        rbUmum.setFont(PicoTheme.FONT_BODY);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbPolinema);
        bg.add(rbUmum);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(rbPolinema);
        statusPanel.add(rbUmum);

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 10, 0);
        panel.add(statusPanel, gc);

        // Seksi khusus Mahasiswa Polinema (NIM + Foto KTM) — disembunyikan otomatis
        // saat pilih Umum
        polinemaSection = new JPanel(new GridBagLayout());
        polinemaSection.setOpaque(false);
        GridBagConstraints pgc = new GridBagConstraints();
        pgc.gridx = 0;
        pgc.weightx = 1.0;
        pgc.fill = GridBagConstraints.HORIZONTAL;
        int pRow = 0;

        // Event NIM: hanya terima angka (KeyAdapter) + cek panjang 12 digit real-time
        // (DocumentListener)
        txtDaftarNim = createStyledField();
        JLabel lblNimHint = PicoTheme.validationHintLabel();
        PicoTheme.attachNumericKeyEvent(txtDaftarNim, 12, lblNimHint,
                "NIM hanya boleh berisi angka.");
        PicoTheme.attachLiveValidation(txtDaftarNim, AuthService::isValidNim, lblNimHint,
                "NIM wajib 12 digit angka.", "Format NIM valid");
        pRow = addStackedField(polinemaSection, pgc, pRow, "NIM MAHASISWA (HANYA ANGKA)",
                txtDaftarNim, lblNimHint);

        pgc.gridy = pRow++;
        pgc.insets = new Insets(0, 0, 4, 0);
        polinemaSection.add(PicoTheme.microLabel("FOTO KTM"), pgc);

        txtKtmPath = new JTextField();
        txtKtmPath.setEditable(false);
        PicoTheme.styleField(txtKtmPath);
        btnPilihKtm = PicoTheme.secondaryButton("Pilih KTM...");
        btnPilihKtm.addActionListener(e -> pilihFileKtm());

        JPanel ktmPanel = new JPanel(new BorderLayout(8, 0));
        ktmPanel.setOpaque(false);
        ktmPanel.add(txtKtmPath, BorderLayout.CENTER);
        ktmPanel.add(btnPilihKtm, BorderLayout.EAST);

        pgc.gridy = pRow;
        pgc.insets = new Insets(0, 0, 10, 0);
        polinemaSection.add(ktmPanel, pgc);

        // Event ActionListener pada radio status: tampilkan NIM & KTM untuk Polinema,
        // sembunyikan untuk Umum
        rbPolinema.addActionListener(e -> {
            polinemaSection.setVisible(true);
            panel.revalidate();
            panel.repaint();
        });
        rbUmum.addActionListener(e -> {
            polinemaSection.setVisible(false);
            txtDaftarNim.setText("");
            lblNimHint.setText(" ");
            txtKtmPath.setText("");
            panel.revalidate();
            panel.repaint();
        });

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 0, 0);
        panel.add(polinemaSection, gc);

        txtDaftarNama = createStyledField();
        txtDaftarUser = createStyledField();
        // Event No. HP Indonesia (+62 adaptif): 08xxx/628xxx otomatis -> 8xxx, angka 8
        // tidak dikunci tapi terdeteksi live
        txtDaftarHp = createStyledField();
        JLabel lblHpHint = PicoTheme.validationHintLabel();
        PicoTheme.attachIndonesianPhoneEvent(txtDaftarHp, lblHpHint);

        // Event Email: cek format '@' dan domain (misal .com / .ac.id) real-time saat
        // mengetik
        txtDaftarEmail = createStyledField();
        JLabel lblEmailHint = PicoTheme.validationHintLabel();
        PicoTheme.attachLiveValidation(txtDaftarEmail, AuthService::isValidEmail, lblEmailHint,
                "Format email belum valid (contoh: nama@gmail.com)", "Format email valid");

        txtDaftarPass = createStyledPasswordField();
        txtDaftarKonf = createStyledPasswordField();

        row = addStackedField(panel, gc, row, "NAMA LENGKAP", txtDaftarNama);
        row = addStackedField(panel, gc, row, "USERNAME", txtDaftarUser);
        row = addStackedField(panel, gc, row, "NO. HANDPHONE (INDONESIA)",
                PicoTheme.wrapPhonePrefixField(txtDaftarHp), lblHpHint);
        row = addStackedField(panel, gc, row, "EMAIL", txtDaftarEmail, lblEmailHint);
        row = addStackedField(panel, gc, row, "PASSWORD (MIN. 6 KARAKTER)", txtDaftarPass);
        row = addStackedField(panel, gc, row, "KONFIRMASI PASSWORD", txtDaftarKonf);

        PicoTheme.ModernButton btnDaftar = PicoTheme.primaryButton("Daftar Akun Pelanggan \u2192");
        btnDaftar.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 14));
        btnDaftar.setPreferredSize(new Dimension(0, 48));
        btnDaftar.setRadius(16);
        btnDaftar.addActionListener(e -> prosesDaftar());

        gc.gridy = row;
        gc.insets = new Insets(10, 0, 4, 0);
        panel.add(btnDaftar, gc);

        return panel;
    }

    private JPanel buildLupaPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 2, 10, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 6, 0);
        panel.add(PicoTheme.microLabel("ROLE AKUN"), gc);

        JPanel roleRow = new JPanel(new GridLayout(1, 2, 10, 0));
        roleRow.setOpaque(false);
        roleRow.setPreferredSize(new Dimension(0, 40));

        btnLupaPelanggan = new RolePillButton("Pelanggan");
        btnLupaPenjual = new RolePillButton("Penjual");
        btnLupaPelanggan.addActionListener(e -> selectRoleLupa("pelanggan"));
        btnLupaPenjual.addActionListener(e -> selectRoleLupa("penjual"));
        roleRow.add(btnLupaPelanggan);
        roleRow.add(btnLupaPenjual);
        selectRoleLupa("pelanggan");

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 12, 0);
        panel.add(roleRow, gc);

        txtLupaUser = createStyledField();
        txtLupaHp = createStyledField();
        JLabel lblLupaHpHint = PicoTheme.validationHintLabel();
        PicoTheme.attachIndonesianPhoneEvent(txtLupaHp, lblLupaHpHint);
        txtLupaPassBaru = createStyledPasswordField();
        txtLupaKonf = createStyledPasswordField();

        row = addStackedField(panel, gc, row, "USERNAME / EMAIL / NIM", txtLupaUser);
        row = addStackedField(panel, gc, row, "NO. HP TERDAFTAR (INDONESIA)",
                PicoTheme.wrapPhonePrefixField(txtLupaHp), lblLupaHpHint);
        row = addStackedField(panel, gc, row, "PASSWORD BARU", txtLupaPassBaru);
        row = addStackedField(panel, gc, row, "KONFIRMASI PASSWORD BARU", txtLupaKonf);

        PicoTheme.ModernButton btnReset = PicoTheme.primaryButton("Reset Password \u2192");
        btnReset.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 14));
        btnReset.setPreferredSize(new Dimension(0, 48));
        btnReset.setRadius(16);
        btnReset.addActionListener(e -> prosesResetPassword());

        gc.gridy = row++;
        gc.insets = new Insets(10, 0, 4, 0);
        panel.add(btnReset, gc);

        gc.gridy = row;
        gc.weighty = 1.0;
        panel.add(Box.createGlue(), gc);

        return panel;
    }

    private void selectRoleLupa(String role) {
        this.selectedRoleLupa = role;
        btnLupaPelanggan.setSelectedRole("pelanggan".equals(role));
        btnLupaPenjual.setSelectedRole("penjual".equals(role));
    }

    private JTextField createStyledField() {
        JTextField tf = new JTextField();
        PicoTheme.styleField(tf);
        tf.setPreferredSize(new Dimension(0, 42));
        return tf;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField();
        PicoTheme.stylePasswordField(pf);
        pf.setPreferredSize(new Dimension(0, 42));
        return pf;
    }

    private int addStackedField(JPanel panel, GridBagConstraints gc, int row, String label, JComponent field) {
        return addStackedField(panel, gc, row, label, field, null);
    }

    private int addStackedField(JPanel panel, GridBagConstraints gc, int row, String label,
            JComponent field, JLabel hintLabel) {
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 4, 0);
        panel.add(PicoTheme.microLabel(label), gc);

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, hintLabel == null ? 10 : 2, 0);
        panel.add(field, gc);

        if (hintLabel != null) {
            gc.gridy = row++;
            gc.insets = new Insets(0, 2, 8, 0);
            panel.add(hintLabel, gc);
        }
        return row;
    }

    /**
     * Tombol tab tersegmentasi: oranye solid saat aktif, transparan dengan teks
     * abu-abu saat pasif.
     */
    private static class TabButton extends JButton {
        private boolean active;

        TabButton(String text) {
            super(text);
            setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? PicoTheme.TEXT_PRIMARY : PicoTheme.TEXT_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PicoTheme.ORANGE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    /**
     * Tombol pil pemilihan peran: Navy solid teks putih saat aktif, putih bergaris
     * tepi saat pasif.
     */
    private static class RolePillButton extends JButton {
        private boolean selectedRole;

        RolePillButton(String text) {
            super(text);
            setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setSelectedRole(boolean selectedRole) {
            this.selectedRole = selectedRole;
            setForeground(selectedRole ? Color.WHITE : PicoTheme.TEXT_PRIMARY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (selectedRole) {
                g2.setColor(PicoTheme.NAVY);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            } else {
                g2.setColor(PicoTheme.BG_CARD);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.setColor(PicoTheme.BORDER_INPUT);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void pilihFileKtm() {
        File f = PicoTheme.chooseImageFile(this, "Pilih Foto KTM Polinema");
        if (f != null) {
            txtKtmPath.setText(f.getName());
        }
    }

    private void prosesLogin() {
        String role = selectedRoleLogin;
        String user = txtUserLogin.getText();
        String pass = new String(txtPassLogin.getPassword());

        try {
            Profile profile = ctx.getAuthService().login(user, pass, role);
            if (profile == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Cek kembali role, username/email/NIM, dan password.",
                        "Gagal Masuk", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (profile.isPenjual()) {
                new FormMenuPenjual(ctx, profile).setVisible(true);
            } else {
                new FormPemesanan(ctx, profile).setVisible(true);
            }
            dispose();
        } catch (RuntimeException ex) {
            tampilkanErrorSistem("Gagal memproses login", ex);
        }
    }

    private void prosesDaftar() {
        String status = rbPolinema.isSelected() ? "polinema" : "umum";
        try {
            String err = ctx.getAuthService().daftarPelanggan(
                    status,
                    txtDaftarNim.getText(),
                    txtKtmPath.getText(),
                    txtDaftarNama.getText(),
                    txtDaftarUser.getText(),
                    txtDaftarHp.getText(),
                    txtDaftarEmail.getText(),
                    new String(txtDaftarPass.getPassword()),
                    new String(txtDaftarKonf.getPassword()));

            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Validasi Pendaftaran", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Pendaftaran berhasil! Silakan login menggunakan username, email, atau NIM yang baru dibuat.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            txtUserLogin.setText(txtDaftarUser.getText().trim());
            selectRoleLogin("pelanggan");
            selectTab(CARD_LOGIN);
        } catch (RuntimeException ex) {
            tampilkanErrorSistem("Gagal menyimpan pendaftaran", ex);
        }
    }

    private void prosesResetPassword() {
        try {
            String err = ctx.getAuthService().resetPassword(
                    txtLupaUser.getText(),
                    txtLupaHp.getText(),
                    new String(txtLupaPassBaru.getPassword()),
                    new String(txtLupaKonf.getPassword()),
                    selectedRoleLupa);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Gagal Reset", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Password berhasil diubah. Silakan login kembali.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            selectTab(CARD_LOGIN);
        } catch (RuntimeException ex) {
            tampilkanErrorSistem("Gagal mereset password", ex);
        }
    }

    private void tampilkanErrorSistem(String judul, RuntimeException ex) {
        String detail = ex.getCause() != null && ex.getCause().getMessage() != null
                ? ex.getCause().getMessage()
                : ex.getMessage();
        JOptionPane.showMessageDialog(this,
                judul + ":\n" + detail,
                "Kesalahan Koneksi / Database", JOptionPane.ERROR_MESSAGE);
    }
}