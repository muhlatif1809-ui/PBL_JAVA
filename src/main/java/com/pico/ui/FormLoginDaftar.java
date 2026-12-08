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
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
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
 * FORM 1: Pilih Peran, Login (Pembeli / Penjual), Daftar Pelanggan, dan Lupa Password.
 * Mempertahankan kerangka Split Navy-Cream & Floating White Card, dengan alur dan tombol
 * menyerupai aplikasi PICO asli (Role Picker -> Masuk sesuai peran -> Daftar / Lupa Password).
 */
public class FormLoginDaftar extends JFrame {

    private static final String CARD_ROLE   = "role";
    private static final String CARD_LOGIN  = "login";
    private static final String CARD_DAFTAR = "daftar";
    private static final String CARD_LUPA   = "lupa";

    private final AppContext ctx;
    private CardLayout cardLayout;
    private JPanel formHolder;

    // Peran aktif ("pelanggan" = Pembeli, "penjual" = Penjual)
    private String selectedRole = "pelanggan";

    // Komponen dinamis pada kartu Login
    private JLabel lblLoginTitle;
    private JLabel lblLoginSubtitle;
    private JLabel lblUserLoginCaption;
    private JTextField txtUserLogin;
    private JPasswordField txtPassLogin;
    private JPanel loginBottomSwitchHolder;
    private CardLayout loginBottomSwitchLayout;

    // Komponen Daftar Pelanggan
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

    // Komponen Lupa Password
    private JLabel lblLupaRoleInfo;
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
        showCard(CARD_ROLE);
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
        hero.setBorder(new EmptyBorder(28, 34, 16, 34));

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

    /** Kartu putih mengambang yang menampung 4 layar alur PICO asli via CardLayout. */
    private JPanel buildFloatingCardWrapper() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(4, 24, 24, 24));

        PicoTheme.CardPanel card = new PicoTheme.CardPanel(26, false);
        card.setBorder(new EmptyBorder(22, 24, 20, 24));
        card.setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        formHolder = new JPanel(cardLayout);
        formHolder.setOpaque(false);

        formHolder.add(buildRolePickerPanel(), CARD_ROLE);
        formHolder.add(wrapScrollable(buildLoginPanel()), CARD_LOGIN);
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

    private void showCard(String cardName) {
        cardLayout.show(formHolder, cardName);
    }

    // ==================== 1. LAYAR PILIH PERAN (ROLE PICKER) ====================

    private JPanel buildRolePickerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        int row = 0;

        JLabel lblTitle = new JLabel("Mau masuk sebagai apa?");
        lblTitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 21));
        lblTitle.setForeground(PicoTheme.TEXT_PRIMARY);
        gc.gridy = row++;
        gc.insets = new Insets(4, 2, 4, 2);
        panel.add(lblTitle, gc);

        JLabel lblSub = new JLabel("Pilih sesuai peranmu di Kantin AX");
        lblSub.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 13));
        lblSub.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row++;
        gc.insets = new Insets(0, 2, 18, 2);
        panel.add(lblSub, gc);

        // Opsi 1: Saya Pembeli
        RoleOptionCard cardPembeli = new RoleOptionCard(
                false,
                "Saya Pembeli",
                "Pesan makanan dari stand kantin",
                () -> bukaLoginUntukRole("pelanggan"));
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 12, 0);
        panel.add(cardPembeli, gc);

        // Opsi 2: Saya Penjual
        RoleOptionCard cardPenjual = new RoleOptionCard(
                true,
                "Saya Penjual",
                "Kelola pesanan dan menu stand",
                () -> bukaLoginUntukRole("penjual"));
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 20, 0);
        panel.add(cardPenjual, gc);

        // Chip Akun Demo di bawah 2 opsi peran
        JLabel lblDemo = new JLabel("Akun demo (klik untuk isi otomatis)", SwingConstants.CENTER);
        lblDemo.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblDemo.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 8, 0);
        panel.add(lblDemo, gc);

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        chipRow.setOpaque(false);

        PicoTheme.ModernButton chipPelanggan = PicoTheme.chipButton("Pembeli Demo");
        chipPelanggan.addActionListener(e -> isiDemo("pelanggan", "pelanggan1", "123456"));

        PicoTheme.ModernButton chipPenjual1 = PicoTheme.chipButton("Penjual 1");
        chipPenjual1.addActionListener(e -> isiDemo("penjual", "penjual1", "123456"));

        PicoTheme.ModernButton chipPenjual2 = PicoTheme.chipButton("Penjual 2");
        chipPenjual2.addActionListener(e -> isiDemo("penjual", "penjual2", "123456"));

        chipRow.add(chipPelanggan);
        chipRow.add(chipPenjual1);
        chipRow.add(chipPenjual2);

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 12, 0);
        panel.add(chipRow, gc);

        // Spacer pendorong footer ke bawah kartu
        gc.gridy = row++;
        gc.weighty = 1.0;
        panel.add(Box.createGlue(), gc);

        JLabel lblFooter = new JLabel("Kantin AX \u00B7 Politeknik Negeri Malang", SwingConstants.CENTER);
        lblFooter.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblFooter.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row;
        gc.weighty = 0;
        gc.insets = new Insets(6, 0, 2, 0);
        panel.add(lblFooter, gc);

        return panel;
    }

    private void bukaLoginUntukRole(String role) {
        this.selectedRole = role;
        boolean penjual = "penjual".equalsIgnoreCase(role);

        lblLoginTitle.setText(penjual ? "Masuk sebagai Penjual" : "Masuk sebagai Pembeli");
        lblLoginSubtitle.setText("Pesan makanan Kantin AX tanpa antre");
        lblUserLoginCaption.setText(penjual ? "USERNAME ATAU EMAIL" : "USERNAME / EMAIL / NIM");
        loginBottomSwitchLayout.show(loginBottomSwitchHolder, penjual ? "penjual" : "pelanggan");

        txtUserLogin.setText("");
        txtPassLogin.setText("");
        showCard(CARD_LOGIN);
        txtUserLogin.requestFocusInWindow();
    }

    private void isiDemo(String role, String user, String pass) {
        bukaLoginUntukRole(role);
        txtUserLogin.setText(user);
        txtPassLogin.setText(pass);
    }

    // ==================== 2. LAYAR LOGIN (PEMBELI / PENJUAL) ====================

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 2, 8, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;
        int row = 0;

        lblLoginTitle = new JLabel("Masuk sebagai Pembeli");
        lblLoginTitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 22));
        lblLoginTitle.setForeground(PicoTheme.TEXT_PRIMARY);
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 4, 0);
        panel.add(lblLoginTitle, gc);

        lblLoginSubtitle = new JLabel("Pesan makanan Kantin AX tanpa antre");
        lblLoginSubtitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 13));
        lblLoginSubtitle.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 18, 0);
        panel.add(lblLoginSubtitle, gc);

        // Input Username / Email / NIM (label tetap di atas kotak)
        lblUserLoginCaption = PicoTheme.microLabel("USERNAME / EMAIL / NIM");
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 6, 0);
        panel.add(lblUserLoginCaption, gc);

        txtUserLogin = new JTextField();
        PicoTheme.styleField(txtUserLogin);
        txtUserLogin.setPreferredSize(new Dimension(0, 46));
        txtUserLogin.addActionListener(e -> txtPassLogin.requestFocusInWindow());
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(txtUserLogin, gc);

        // Input Password + tombol ikon mata (lihat/sembunyikan password)
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 6, 0);
        panel.add(PicoTheme.microLabel("PASSWORD"), gc);

        txtPassLogin = new JPasswordField();
        PicoTheme.stylePasswordField(txtPassLogin);
        txtPassLogin.setPreferredSize(new Dimension(0, 46));
        txtPassLogin.addActionListener(e -> prosesLogin());
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 6, 0);
        panel.add(wrapPasswordWithEye(txtPassLogin, 46), gc);

        // Link kanan: "Lupa password?"
        JPanel forgotRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotRow.setOpaque(false);
        JButton btnLupaLink = createLinkButton("Lupa password?");
        btnLupaLink.addActionListener(e -> bukaLupaPassword());
        forgotRow.add(btnLupaLink);

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(forgotRow, gc);

        // Tombol utama oranye: "Masuk"
        PicoTheme.ModernButton btnLogin = PicoTheme.primaryButton("Masuk");
        btnLogin.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 15));
        btnLogin.setPreferredSize(new Dimension(0, 50));
        btnLogin.setRadius(16);
        btnLogin.addActionListener(e -> prosesLogin());
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(btnLogin, gc);

        // Bagian bawah dinamis: Pembeli ("Belum punya akun? Daftar") vs Penjual (kotak info biru)
        loginBottomSwitchLayout = new CardLayout();
        loginBottomSwitchHolder = new JPanel(loginBottomSwitchLayout);
        loginBottomSwitchHolder.setOpaque(false);

        JPanel pembeliPrompt = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 4));
        pembeliPrompt.setOpaque(false);
        JLabel lblBelum = new JLabel("Belum punya akun?");
        lblBelum.setFont(PicoTheme.FONT_BODY);
        lblBelum.setForeground(PicoTheme.TEXT_MUTED);
        JButton btnKeDaftar = createLinkButton("Daftar");
        btnKeDaftar.addActionListener(e -> showCard(CARD_DAFTAR));
        pembeliPrompt.add(lblBelum);
        pembeliPrompt.add(btnKeDaftar);

        JPanel penjualInfo = buildSellerInfoBanner();

        loginBottomSwitchHolder.add(pembeliPrompt, "pelanggan");
        loginBottomSwitchHolder.add(penjualInfo, "penjual");

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 10, 0);
        panel.add(loginBottomSwitchHolder, gc);

        // Link "<- Ganti peran"
        JPanel backRoleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        backRoleRow.setOpaque(false);
        JButton btnGantiPeran = createLinkButton("\u2190 Ganti peran");
        btnGantiPeran.addActionListener(e -> showCard(CARD_ROLE));
        backRoleRow.add(btnGantiPeran);

        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 4, 0);
        panel.add(backRoleRow, gc);

        gc.gridy = row;
        gc.weighty = 1.0;
        panel.add(Box.createGlue(), gc);

        return panel;
    }

    /** Kotak info biru lembut khusus halaman Masuk sebagai Penjual (seperti PICO asli). */
    private JPanel buildSellerInfoBanner() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xEA, 0xF2, 0xFF));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(11, 14, 11, 14));

        JLabel lblInfo = new JLabel("<html><div style='line-height:1.35;'>"
                + "Akun penjual dibuat oleh admin kantin.<br>"
                + "Hubungi admin jika belum punya akun.</div></html>");
        lblInfo.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 12));
        lblInfo.setForeground(new Color(0x1E, 0x3A, 0x8A));
        banner.add(lblInfo, BorderLayout.CENTER);
        return banner;
    }

    // ==================== 3. LAYAR DAFTAR PEMBELI ====================

    private JPanel buildDaftarPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(2, 2, 10, 6));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        JLabel lblTitle = new JLabel("Daftar sebagai Pembeli");
        lblTitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 21));
        lblTitle.setForeground(PicoTheme.TEXT_PRIMARY);
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 3, 0);
        panel.add(lblTitle, gc);

        JLabel lblSub = new JLabel("Lengkapi biodata akun untuk memesan di Kantin AX");
        lblSub.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 13));
        lblSub.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 14, 0);
        panel.add(lblSub, gc);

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

        // Seksi khusus Mahasiswa Polinema (NIM + Foto KTM) — disembunyikan otomatis saat pilih Umum
        polinemaSection = new JPanel(new GridBagLayout());
        polinemaSection.setOpaque(false);
        GridBagConstraints pgc = new GridBagConstraints();
        pgc.gridx = 0;
        pgc.weightx = 1.0;
        pgc.fill = GridBagConstraints.HORIZONTAL;
        int pRow = 0;

        // Event NIM: hanya terima angka (KeyAdapter) + cek panjang 12 digit real-time (DocumentListener)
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

        // Event ActionListener pada radio status: tampilkan NIM & KTM untuk Polinema, sembunyikan untuk Umum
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
        // Event No. HP Indonesia (+62 adaptif): 08xxx/628xxx otomatis -> 8xxx, angka 8 tidak dikunci tapi terdeteksi live
        txtDaftarHp = createStyledField();
        JLabel lblHpHint = PicoTheme.validationHintLabel();
        PicoTheme.attachIndonesianPhoneEvent(txtDaftarHp, lblHpHint);

        // Event Email: cek format '@' dan domain (misal .com / .ac.id) real-time saat mengetik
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
        row = addStackedField(panel, gc, row, "PASSWORD (MIN. 6 KARAKTER)",
                wrapPasswordWithEye(txtDaftarPass, 42));
        row = addStackedField(panel, gc, row, "KONFIRMASI PASSWORD",
                wrapPasswordWithEye(txtDaftarKonf, 42));

        PicoTheme.ModernButton btnDaftar = PicoTheme.primaryButton("Daftar");
        btnDaftar.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 15));
        btnDaftar.setPreferredSize(new Dimension(0, 48));
        btnDaftar.setRadius(16);
        btnDaftar.addActionListener(e -> prosesDaftar());

        gc.gridy = row++;
        gc.insets = new Insets(8, 0, 10, 0);
        panel.add(btnDaftar, gc);

        JPanel backLoginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        backLoginRow.setOpaque(false);
        JButton btnKembaliMasuk = createLinkButton("\u2190 Kembali ke Masuk");
        btnKembaliMasuk.addActionListener(e -> showCard(CARD_LOGIN));
        backLoginRow.add(btnKembaliMasuk);

        gc.gridy = row;
        gc.insets = new Insets(2, 0, 4, 0);
        panel.add(backLoginRow, gc);

        return panel;
    }

    // ==================== 4. LAYAR LUPA PASSWORD ====================

    private void bukaLupaPassword() {
        boolean penjual = "penjual".equalsIgnoreCase(selectedRole);
        lblLupaRoleInfo.setText("Verifikasi data akun "
                + (penjual ? "Penjual" : "Pembeli")
                + " untuk membuat password baru");
        txtLupaUser.setText("");
        txtLupaHp.setText("");
        txtLupaPassBaru.setText("");
        txtLupaKonf.setText("");
        showCard(CARD_LUPA);
        txtLupaUser.requestFocusInWindow();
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

        JLabel lblTitle = new JLabel("Lupa Password");
        lblTitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 22));
        lblTitle.setForeground(PicoTheme.TEXT_PRIMARY);
        gc.gridy = row++;
        gc.insets = new Insets(2, 0, 4, 0);
        panel.add(lblTitle, gc);

        lblLupaRoleInfo = new JLabel("Verifikasi data akun untuk membuat password baru");
        lblLupaRoleInfo.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 13));
        lblLupaRoleInfo.setForeground(PicoTheme.TEXT_MUTED);
        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 16, 0);
        panel.add(lblLupaRoleInfo, gc);

        txtLupaUser = createStyledField();
        txtLupaHp = createStyledField();
        JLabel lblLupaHpHint = PicoTheme.validationHintLabel();
        PicoTheme.attachIndonesianPhoneEvent(txtLupaHp, lblLupaHpHint);
        txtLupaPassBaru = createStyledPasswordField();
        txtLupaKonf = createStyledPasswordField();

        row = addStackedField(panel, gc, row, "USERNAME / EMAIL / NIM", txtLupaUser);
        row = addStackedField(panel, gc, row, "NO. HANDPHONE TERDAFTAR (INDONESIA)",
                PicoTheme.wrapPhonePrefixField(txtLupaHp), lblLupaHpHint);
        row = addStackedField(panel, gc, row, "PASSWORD BARU (MIN. 6 KARAKTER)",
                wrapPasswordWithEye(txtLupaPassBaru, 42));
        row = addStackedField(panel, gc, row, "KONFIRMASI PASSWORD BARU",
                wrapPasswordWithEye(txtLupaKonf, 42));

        PicoTheme.ModernButton btnReset = PicoTheme.primaryButton("Simpan Password Baru");
        btnReset.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 15));
        btnReset.setPreferredSize(new Dimension(0, 48));
        btnReset.setRadius(16);
        btnReset.addActionListener(e -> prosesResetPassword());

        gc.gridy = row++;
        gc.insets = new Insets(8, 0, 12, 0);
        panel.add(btnReset, gc);

        JPanel backLoginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        backLoginRow.setOpaque(false);
        JButton btnKembali = createLinkButton("\u2190 Kembali ke Masuk");
        btnKembali.addActionListener(e -> showCard(CARD_LOGIN));
        backLoginRow.add(btnKembali);

        gc.gridy = row++;
        gc.insets = new Insets(0, 0, 4, 0);
        panel.add(backLoginRow, gc);

        gc.gridy = row;
        gc.weighty = 1.0;
        panel.add(Box.createGlue(), gc);

        return panel;
    }

    // ==================== HELPER KOMPONEN UI ====================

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

    /** Tombol teks link oranye (seperti "Lupa password?", "Daftar", "<- Ganti peran"). */
    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 13));
        btn.setForeground(PicoTheme.ORANGE_DARK);
        btn.setBorder(new EmptyBorder(2, 2, 2, 2));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(PicoTheme.NAVY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(PicoTheme.ORANGE_DARK);
            }
        });
        return btn;
    }

    /** Membungkus JPasswordField dengan tombol ikon mata untuk melihat/menyembunyikan password. */
    private JPanel wrapPasswordWithEye(JPasswordField pf, int height) {
        JPanel wrap = new JPanel(new BorderLayout(6, 0));
        wrap.setOpaque(false);
        wrap.add(pf, BorderLayout.CENTER);

        final char defaultEcho = pf.getEchoChar();
        EyeToggleButton eyeBtn = new EyeToggleButton(height);
        eyeBtn.addActionListener(e -> {
            boolean showing = eyeBtn.toggleShowing();
            pf.setEchoChar(showing ? (char) 0 : defaultEcho);
        });
        wrap.add(eyeBtn, BorderLayout.EAST);
        return wrap;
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
     * Kartu pilihan peran bergaya PICO asli ("Saya Pembeli" / "Saya Penjual")
     * dengan kotak ikon di kiri, judul + deskripsi di tengah, dan panah chevron di kanan.
     */
    private static class RoleOptionCard extends JPanel {
        private boolean hovered;

        RoleOptionCard(boolean sellerIcon, String title, String subtitle, Runnable onClick) {
            setOpaque(false);
            setLayout(new BorderLayout(14, 0));
            setBorder(new EmptyBorder(14, 16, 14, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            RoleIconBadge iconBadge = new RoleIconBadge(sellerIcon);
            add(iconBadge, BorderLayout.WEST);

            JPanel textBox = new JPanel();
            textBox.setOpaque(false);
            textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 15));
            lblTitle.setForeground(PicoTheme.TEXT_PRIMARY);

            JLabel lblSub = new JLabel(subtitle);
            lblSub.setFont(new Font(PicoTheme.FONT_FAMILY, Font.PLAIN, 12));
            lblSub.setForeground(PicoTheme.TEXT_MUTED);

            textBox.add(lblTitle);
            textBox.add(Box.createVerticalStrut(3));
            textBox.add(lblSub);
            add(textBox, BorderLayout.CENTER);

            JComponent chevron = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(hovered ? PicoTheme.ORANGE_DARK : PicoTheme.TEXT_PRIMARY);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cy = getHeight() / 2;
                    int cx = getWidth() / 2;
                    g2.drawLine(cx - 3, cy - 5, cx + 3, cy);
                    g2.drawLine(cx + 3, cy, cx - 3, cy + 5);
                    g2.dispose();
                }
            };
            chevron.setPreferredSize(new Dimension(18, 44));
            chevron.setOpaque(false);
            add(chevron, BorderLayout.EAST);

            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
            };
            addMouseListener(mouseHandler);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(hovered ? new Color(0xFF, 0xFA, 0xF2) : PicoTheme.BG_CARD);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18));
            g2.setColor(hovered ? PicoTheme.ORANGE : PicoTheme.BORDER_CARD);
            g2.setStroke(new BasicStroke(hovered ? 1.6f : 1.1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Ikon tas belanja (Pembeli) atau kios/toko (Penjual) yang digambar vektor agar tajam di semua OS. */
    private static class RoleIconBadge extends JComponent {
        private final boolean sellerIcon;

        RoleIconBadge(boolean sellerIcon) {
            this.sellerIcon = sellerIcon;
            setPreferredSize(new Dimension(46, 46));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0xF1, 0xF5, 0xF9));
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            g2.setColor(PicoTheme.NAVY);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2;
            int cy = h / 2;

            if (!sellerIcon) {
                // Ikon tas belanja (Saya Pembeli)
                Path2D bag = new Path2D.Double();
                bag.moveTo(cx - 7, cy - 3);
                bag.lineTo(cx + 7, cy - 3);
                bag.lineTo(cx + 8, cy + 9);
                bag.lineTo(cx - 8, cy + 9);
                bag.closePath();
                g2.draw(bag);
                g2.draw(new Arc2D.Double(cx - 4, cy - 8, 8, 9, 0, 180, Arc2D.OPEN));
            } else {
                // Ikon kios/stand (Saya Penjual)
                g2.drawRect(cx - 7, cy - 1, 14, 10);
                g2.drawRect(cx - 2, cy + 3, 4, 6);
                Path2D roof = new Path2D.Double();
                roof.moveTo(cx - 9, cy - 1);
                roof.lineTo(cx - 7, cy - 7);
                roof.lineTo(cx + 7, cy - 7);
                roof.lineTo(cx + 9, cy - 1);
                roof.closePath();
                g2.draw(roof);
            }
            g2.dispose();
        }
    }

    /** Tombol ikon mata vektor untuk toggle lihat/sembunyikan password. */
    private static class EyeToggleButton extends JButton {
        private boolean showing;
        private boolean hovered;

        EyeToggleButton(int height) {
            setPreferredSize(new Dimension(44, height));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setToolTipText("Tampilkan / sembunyikan password");
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        boolean toggleShowing() {
            showing = !showing;
            repaint();
            return showing;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(hovered ? Color.WHITE : PicoTheme.SURFACE_MUTED);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setColor(showing ? PicoTheme.ORANGE : PicoTheme.BORDER_INPUT);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            int cx = w / 2;
            int cy = h / 2;
            g2.setColor(showing ? PicoTheme.ORANGE_DARK : PicoTheme.TEXT_PRIMARY);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D eye = new Path2D.Double();
            eye.moveTo(cx - 9, cy);
            eye.quadTo(cx, cy - 7, cx + 9, cy);
            eye.quadTo(cx, cy + 7, cx - 9, cy);
            g2.draw(eye);
            g2.fillOval(cx - 2, cy - 2, 5, 5);

            if (!showing) {
                g2.drawLine(cx - 7, cy + 6, cx + 7, cy - 6);
            }
            g2.dispose();
        }
    }

    // ==================== AKSI BISNIS & NAVIGASI ====================

    private void pilihFileKtm() {
        File f = PicoTheme.chooseImageFile(this, "Pilih Foto KTM Polinema");
        if (f != null) {
            txtKtmPath.setText(f.getName());
        }
    }

    private void prosesLogin() {
        String role = selectedRole;
        String user = txtUserLogin.getText();
        String pass = new String(txtPassLogin.getPassword());

        try {
            Profile profile = ctx.getAuthService().login(user, pass, role);
            if (profile == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Cek kembali peran, username/email/NIM, dan password.",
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
            String registeredUser = txtDaftarUser.getText().trim();
            bukaLoginUntukRole("pelanggan");
            txtUserLogin.setText(registeredUser);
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
                    selectedRole);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Gagal Reset", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Password berhasil diubah. Silakan login kembali.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            showCard(CARD_LOGIN);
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
