package com.pico.ui;

import com.pico.model.Kategori;
import com.pico.model.MenuItem;
import com.pico.model.Profile;
import com.pico.model.Stand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * FORM 2: Manajemen Menu & Status Stand Penjual (Tema Biru Modern).
 */
public class FormMenuPenjual extends JFrame {

    private final AppContext ctx;
    private final Profile penjual;
    private final int standId;
    private final Runnable refreshListener = this::refreshData;

    private JLabel lblStandTitle;
    private JLabel lblStandSub;
    private PicoTheme.ModernButton btnToggleStand;

    private JLabel lblKpiMenu = new JLabel("0");
    private JLabel lblKpiStok = new JLabel("0");
    private JLabel lblKpiStatus = new JLabel("BUKA");

    private DefaultTableModel tableModel;
    private JTable tblMenu;

    private Integer selectedMenuId = null;
    private JTextField txtNama;
    private JComboBox<Kategori> cbKategori;
    private JTextField txtHarga;
    private JSpinner spStok;
    private JCheckBox chkTersedia;
    private JTextField txtFoto;

    public FormMenuPenjual(AppContext ctx, Profile penjual) {
        this.ctx = ctx;
        this.penjual = penjual;
        this.standId = penjual.getStandId() == null ? 1 : penjual.getStandId();

        setTitle("PICO - Form 2: Manajemen Menu & Stand (" + penjual.getNama() + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 640);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PicoTheme.BG_WINDOW);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setBackground(PicoTheme.BG_WINDOW);
        body.setBorder(new EmptyBorder(14, 16, 16, 16));

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(PicoTheme.createStatCard("Total Menu Stand", lblKpiMenu, PicoTheme.BLUE_PRIMARY));
        kpiRow.add(PicoTheme.createStatCard("Total Stok Tersedia", lblKpiStok, PicoTheme.BLUE_ACCENT));
        kpiRow.add(PicoTheme.createStatCard("Status Operasional", lblKpiStatus, PicoTheme.SUCCESS));
        body.add(kpiRow, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildTableCard(), buildFormCard());
        split.setDividerLocation(630);
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        ctx.getNotifier().addChangeListener(refreshListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ctx.getNotifier().removeChangeListener(refreshListener);
            }
        });

        refreshData();
    }

    private JPanel buildHeader() {
        PicoTheme.GradientHeaderPanel top = new PicoTheme.GradientHeaderPanel();

        JPanel titleBox = new JPanel(new BorderLayout(2, 2));
        titleBox.setOpaque(false);
        lblStandTitle = new JLabel("Manajemen Menu & Stand");
        lblStandTitle.setForeground(Color.WHITE);
        lblStandTitle.setFont(PicoTheme.FONT_TITLE);
        lblStandSub = new JLabel("Form 2 — Penjual: " + penjual.getNama());
        lblStandSub.setForeground(PicoTheme.BLUE_LIGHT);
        lblStandSub.setFont(PicoTheme.FONT_SUBTITLE);
        titleBox.add(lblStandTitle, BorderLayout.NORTH);
        titleBox.add(lblStandSub, BorderLayout.SOUTH);
        top.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);

        btnToggleStand = PicoTheme.dangerButton("Tutup Stand");
        btnToggleStand.addActionListener(e -> toggleStand());

        PicoTheme.ModernButton btnKePesanan = PicoTheme.headerButton("Form 5: Proses Pesanan");
        btnKePesanan.addActionListener(e -> {
            new FormProsesPesanan(ctx, penjual).setVisible(true);
            dispose();
        });

        PicoTheme.ModernButton btnLogout = PicoTheme.headerButton("Logout");
        btnLogout.addActionListener(e -> {
            new FormLoginDaftar(ctx).setVisible(true);
            dispose();
        });

        actions.add(btnToggleStand);
        actions.add(btnKePesanan);
        actions.add(btnLogout);
        top.add(actions, BorderLayout.EAST);

        JPanel stepperWrap = new JPanel(new BorderLayout());
        stepperWrap.setBackground(PicoTheme.NAVY);
        stepperWrap.add(new FlowStepper(1), BorderLayout.CENTER);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setBackground(PicoTheme.NAVY);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(stepperWrap, BorderLayout.SOUTH);
        return northWrap;
    }

    private JPanel buildTableCard() {
        PicoTheme.CardPanel card = new PicoTheme.CardPanel();
        card.add(PicoTheme.sectionTitle("Daftar Menu Stand (Sinkron dengan Form 3 Pelanggan)"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Menu", "Kategori", "Harga", "Stok", "Tersedia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblMenu = new JTable(tableModel);
        PicoTheme.styleTable(tblMenu);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMenu.getColumnModel().getColumn(0).setPreferredWidth(42);
        tblMenu.getColumnModel().getColumn(5).setCellRenderer(PicoTheme.statusBadgeRenderer());
        tblMenu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        JScrollPane sp = new JScrollPane(tblMenu);
        PicoTheme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormCard() {
        PicoTheme.CardPanel card = new PicoTheme.CardPanel();
        card.add(PicoTheme.sectionTitle("Input & Edit Data Menu"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtNama = new JTextField(16);
        PicoTheme.styleField(txtNama);

        cbKategori = new JComboBox<>();
        for (Kategori k : ctx.getMenuService().getAllKategori()) {
            cbKategori.addItem(k);
        }
        PicoTheme.styleCombo(cbKategori);

        txtHarga = new JTextField(16);
        PicoTheme.styleField(txtHarga);

        spStok = new JSpinner(new SpinnerNumberModel(10, 0, 999, 1));
        PicoTheme.styleSpinner(spStok);

        chkTersedia = new JCheckBox("Tersedia untuk dipesan", true);
        chkTersedia.setOpaque(false);
        chkTersedia.setForeground(Color.WHITE);
        chkTersedia.setFont(PicoTheme.FONT_BODY);

        txtFoto = new JTextField(10);
        txtFoto.setEditable(false);
        PicoTheme.styleField(txtFoto);
        PicoTheme.ModernButton btnFoto = PicoTheme.secondaryButton("Pilih...");
        btnFoto.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                txtFoto.setText(f.getName());
            }
        });
        JPanel fotoPanel = new JPanel(new BorderLayout(6, 0));
        fotoPanel.setOpaque(false);
        fotoPanel.add(txtFoto, BorderLayout.CENTER);
        fotoPanel.add(btnFoto, BorderLayout.EAST);

        addRow(form, gc, 0, "Nama Menu:", txtNama);
        addRow(form, gc, 1, "Kategori:", cbKategori);
        addRow(form, gc, 2, "Harga (Rp):", txtHarga);
        addRow(form, gc, 3, "Stok:", spStok);
        addRow(form, gc, 4, "Foto Menu:", fotoPanel);
        addRow(form, gc, 5, "Status:", chkTersedia);

        JPanel btnPanel1 = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel1.setOpaque(false);
        PicoTheme.ModernButton btnTambah = PicoTheme.primaryButton("+ Tambah Baru");
        btnTambah.addActionListener(e -> tambahMenu());
        PicoTheme.ModernButton btnSimpan = PicoTheme.secondaryButton("Simpan Edit");
        btnSimpan.addActionListener(e -> simpanEditMenu());
        btnPanel1.add(btnTambah);
        btnPanel1.add(btnSimpan);

        JPanel btnPanel2 = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel2.setOpaque(false);
        PicoTheme.ModernButton btnToggleMenu = PicoTheme.warningButton("Toggle");
        btnToggleMenu.addActionListener(e -> toggleMenuTersedia());
        PicoTheme.ModernButton btnHapus = PicoTheme.dangerButton("Hapus");
        btnHapus.addActionListener(e -> hapusMenu());
        PicoTheme.ModernButton btnReset = PicoTheme.secondaryButton("Reset");
        btnReset.addActionListener(e -> resetForm());
        btnPanel2.add(btnToggleMenu);
        btnPanel2.add(btnHapus);
        btnPanel2.add(btnReset);

        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.gridy = 6;
        gc.insets = new Insets(14, 4, 6, 4);
        form.add(btnPanel1, gc);

        gc.gridy = 7;
        gc.insets = new Insets(4, 4, 4, 4);
        form.add(btnPanel2, gc);

        card.add(form, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(380, 440));
        return card;
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(PicoTheme.FONT_BOLD);
        lbl.setForeground(Color.WHITE);
        gc.gridwidth = 1;
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0.34;
        p.add(lbl, gc);
        gc.gridx = 1;
        gc.weightx = 0.66;
        p.add(comp, gc);
    }

    private void refreshData() {
        Stand stand = ctx.getMenuService().getStandById(standId);
        if (stand != null) {
            String st = stand.isBuka() ? "BUKA" : "TUTUP";
            lblStandTitle.setText(stand.getNama() + " (Kios " + stand.getNoKios() + ")");
            lblStandSub.setText("Form 2: Manajemen Menu & Stand — " + stand.getLokasi()
                    + " | Penjual: " + penjual.getNama());
            lblKpiStatus.setText(st);
            lblKpiStatus.setForeground(stand.isBuka() ? PicoTheme.SUCCESS : PicoTheme.DANGER);
            btnToggleStand.setText(stand.isBuka() ? "Tutup Stand" : "Buka Stand");
            btnToggleStand.setColors(stand.isBuka() ? PicoTheme.DANGER : PicoTheme.SUCCESS, Color.WHITE);
        }

        tableModel.setRowCount(0);
        List<MenuItem> list = ctx.getMenuService().getMenuByStand(standId);
        int totalStok = 0;
        for (MenuItem m : list) {
            totalStok += m.getStok();
            tableModel.addRow(new Object[]{
                    m.getId(),
                    m.getNama(),
                    ctx.getMenuService().getNamaKategori(m.getKategoriId()),
                    PicoTheme.formatRupiah(m.getHarga()),
                    m.getStok(),
                    m.isTersedia() ? "Ya" : "Tidak"
            });
        }
        lblKpiMenu.setText(String.valueOf(list.size()));
        lblKpiStok.setText(String.valueOf(totalStok));
    }

    private void toggleStand() {
        Stand stand = ctx.getMenuService().getStandById(standId);
        if (stand != null && stand.isBuka()) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Tutup stand sekarang? Pelanggan tidak bisa memesan sampai dibuka lagi.",
                    "Konfirmasi Tutup Stand", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
        }
        ctx.getMenuService().toggleStandBuka(standId);
    }

    private void isiFormDariTabel() {
        int row = tblMenu.getSelectedRow();
        if (row < 0) {
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        MenuItem m = ctx.getMenuService().getMenuById(id);
        if (m == null) {
            return;
        }
        selectedMenuId = m.getId();
        txtNama.setText(m.getNama());
        txtHarga.setText(String.valueOf(m.getHarga()));
        spStok.setValue(m.getStok());
        chkTersedia.setSelected(m.isTersedia());
        txtFoto.setText(m.getFotoPath());
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getId() == m.getKategoriId()) {
                cbKategori.setSelectedIndex(i);
                break;
            }
        }
    }

    private void tambahMenu() {
        int harga = parseHarga();
        if (harga < 0 || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama menu dan harga valid wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Kategori kat = (Kategori) cbKategori.getSelectedItem();
        ctx.getMenuService().tambahMenu(standId, kat.getId(), txtNama.getText(), harga,
                (int) spStok.getValue(), chkTersedia.isSelected(), txtFoto.getText());
        resetForm();
    }

    private void simpanEditMenu() {
        if (selectedMenuId == null) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu menu di tabel terlebih dahulu.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int harga = parseHarga();
        if (harga < 0 || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama menu dan harga valid wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Kategori kat = (Kategori) cbKategori.getSelectedItem();
        ctx.getMenuService().updateMenu(selectedMenuId, kat.getId(), txtNama.getText(), harga,
                (int) spStok.getValue(), chkTersedia.isSelected(), txtFoto.getText());
        resetForm();
    }

    private void toggleMenuTersedia() {
        if (selectedMenuId == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        ctx.getMenuService().toggleMenuTersedia(selectedMenuId);
    }

    private void hapusMenu() {
        if (selectedMenuId == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus menu ini? Tindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            ctx.getMenuService().hapusMenu(selectedMenuId);
            resetForm();
        }
    }

    private void resetForm() {
        selectedMenuId = null;
        txtNama.setText("");
        txtHarga.setText("");
        spStok.setValue(10);
        chkTersedia.setSelected(true);
        txtFoto.setText("");
        tblMenu.clearSelection();
    }

    private int parseHarga() {
        try {
            int val = Integer.parseInt(txtHarga.getText().trim());
            return val >= 0 ? val : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
