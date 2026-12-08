package com.pico.ui;

import com.pico.model.CartItem;
import com.pico.model.Pesanan;
import com.pico.model.Profile;
import com.pico.model.Stand;
import com.pico.status.StatusPesanan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * FORM 4: Pembayaran QRIS & Pemantauan Status Pesanan Pelanggan (Tema PICO
 * Navy-Cream-Amber).
 */
public class FormPembayaranStatus extends JFrame {

    private final AppContext ctx;
    private final Profile pelanggan;
    private Integer selectedPesananId;
    private final Runnable refreshListener = this::refreshData;

    private DefaultTableModel tableModel;
    private JTable tblPesanan;
    private PicoTheme.QrisVisualPanel qrisVisual;
    private JLabel lblQrisInfo;
    private JTextArea txtDetail;
    private JTextField txtBuktiPath;
    private PicoTheme.ModernButton btnPilihBukti;
    private PicoTheme.ModernButton btnKirimBukti;
    private JPanel statusStepperHolder;

    public FormPembayaranStatus(AppContext ctx, Profile pelanggan, Integer focusPesananId) {
        this.ctx = ctx;
        this.pelanggan = pelanggan;
        this.selectedPesananId = focusPesananId;

        setTitle("PICO - Form 4: Pembayaran QRIS & Status (" + pelanggan.getNama() + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PicoTheme.BG_WINDOW);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(PicoTheme.BG_WINDOW);
        body.setBorder(new EmptyBorder(16, 18, 18, 18));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildListCard(), buildDetailCard());
        split.setDividerLocation(560);
        split.setResizeWeight(0.52);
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
        JLabel lblTitle = new JLabel("Pembayaran QRIS & Status Pesanan");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(PicoTheme.FONT_TITLE);
        JLabel lblSub = new JLabel("Form 4 — Pelanggan: " + pelanggan.getNama());
        lblSub.setForeground(PicoTheme.GOLD);
        lblSub.setFont(PicoTheme.FONT_SUBTITLE);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        top.add(titleBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        PicoTheme.ModernButton btnKembali = PicoTheme.headerButton("Form 3: Pemesanan");
        btnKembali.addActionListener(e -> {
            new FormPemesanan(ctx, pelanggan).setVisible(true);
            dispose();
        });

        PicoTheme.ModernButton btnRefresh = PicoTheme.headerButton("Refresh Status");
        btnRefresh.addActionListener(e -> refreshData());

        PicoTheme.ModernButton btnLogout = PicoTheme.headerButton("Logout");
        btnLogout.addActionListener(e -> {
            new FormLoginDaftar(ctx).setVisible(true);
            dispose();
        });

        right.add(btnKembali);
        right.add(btnRefresh);
        right.add(btnLogout);
        top.add(right, BorderLayout.EAST);

        JPanel stepperWrap = new JPanel(new BorderLayout());
        stepperWrap.setBackground(PicoTheme.NAVY);
        stepperWrap.add(new FlowStepper(3), BorderLayout.CENTER);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setBackground(PicoTheme.NAVY);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(stepperWrap, BorderLayout.SOUTH);
        return northWrap;
    }

    private JPanel buildListCard() {
        PicoTheme.CardPanel card = PicoTheme.lightCard();
        card.add(PicoTheme.sectionTitle("Daftar Pesanan & Riwayat (Update Real-time dari Form 5)"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[] { "ID", "Kode", "Stand", "Layanan", "Total", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblPesanan = new JTable(tableModel);
        PicoTheme.styleTable(tblPesanan);
        tblPesanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPesanan.getColumnModel().getColumn(0).setPreferredWidth(38);
        tblPesanan.getColumnModel().getColumn(5).setCellRenderer(PicoTheme.statusBadgeRenderer());
        tblPesanan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblPesanan.getSelectedRow();
                if (row >= 0) {
                    selectedPesananId = (int) tableModel.getValueAt(row, 0);
                    tampilkanDetail();
                }
            }
        });

        JScrollPane sp = new JScrollPane(tblPesanan);
        PicoTheme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildDetailCard() {
        PicoTheme.CardPanel card = PicoTheme.lightCard();
        card.add(PicoTheme.sectionTitle("Kartu QRIS Stand & Upload Bukti Bayar"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);

        JPanel qrisCard = new JPanel(new BorderLayout(12, 0));
        qrisCard.setBackground(PicoTheme.SURFACE_MUTED);
        qrisCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PicoTheme.BORDER_CARD, 1),
                new EmptyBorder(10, 12, 10, 12)));

        qrisVisual = new PicoTheme.QrisVisualPanel();
        lblQrisInfo = new JLabel("<html><b>Pilih pesanan</b> di tabel untuk melihat QRIS stand.</html>");
        lblQrisInfo.setFont(PicoTheme.FONT_BODY);
        lblQrisInfo.setForeground(PicoTheme.TEXT_PRIMARY);
        qrisCard.add(qrisVisual, BorderLayout.WEST);
        qrisCard.add(lblQrisInfo, BorderLayout.CENTER);
        content.add(qrisCard, BorderLayout.NORTH);

        statusStepperHolder = new JPanel(new BorderLayout());
        statusStepperHolder.setOpaque(false);

        txtDetail = new JTextArea();
        txtDetail.setEditable(false);
        txtDetail.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtDetail.setForeground(PicoTheme.TEXT_PRIMARY);
        txtDetail.setBackground(PicoTheme.SURFACE_MUTED);
        txtDetail.setCaretColor(PicoTheme.TEXT_PRIMARY);
        txtDetail.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane spDetail = new JScrollPane(txtDetail);
        PicoTheme.styleScrollPane(spDetail);

        JPanel centerWrap = new JPanel(new BorderLayout(8, 8));
        centerWrap.setOpaque(false);
        centerWrap.add(statusStepperHolder, BorderLayout.NORTH);
        centerWrap.add(spDetail, BorderLayout.CENTER);
        content.add(centerWrap, BorderLayout.CENTER);

        JPanel uploadPanel = new JPanel(new BorderLayout(8, 8));
        uploadPanel.setBackground(PicoTheme.SURFACE_MUTED);
        uploadPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PicoTheme.BORDER_CARD, 1),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel lblUp = PicoTheme.microLabel("BUKTI PEMBAYARAN QRIS");

        txtBuktiPath = new JTextField();
        txtBuktiPath.setEditable(false);
        PicoTheme.styleField(txtBuktiPath);
        btnPilihBukti = PicoTheme.secondaryButton("Pilih File...");
        btnPilihBukti.addActionListener(e -> pilihBukti());

        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.setOpaque(false);
        fileRow.add(txtBuktiPath, BorderLayout.CENTER);
        fileRow.add(btnPilihBukti, BorderLayout.EAST);

        btnKirimBukti = PicoTheme.primaryButton("Kirim Bukti Bayar ke Penjual \u2192");
        btnKirimBukti.setPreferredSize(new Dimension(220, 42));
        btnKirimBukti.addActionListener(e -> kirimBukti());

        uploadPanel.add(lblUp, BorderLayout.NORTH);
        uploadPanel.add(fileRow, BorderLayout.CENTER);
        uploadPanel.add(btnKirimBukti, BorderLayout.SOUTH);
        content.add(uploadPanel, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void refreshData() {
        tableModel.setRowCount(0);
        List<Pesanan> list = ctx.getPesananService().getPesananByPelanggan(pelanggan.getId());
        int rowToSelect = -1;

        for (int i = 0; i < list.size(); i++) {
            Pesanan p = list.get(i);
            Stand s = ctx.getMenuService().getStandById(p.getStandId());
            tableModel.addRow(new Object[] {
                    p.getId(),
                    p.getKode(),
                    s == null ? "-" : s.getNama(),
                    "dine_in".equals(p.getLayanan()) ? "Dine In" : "Take Away",
                    PicoTheme.formatRupiah(p.getTotal()),
                    StatusPesanan.fromKode(p.getStatus()).getLabel()
            });
            if (selectedPesananId != null && p.getId() == selectedPesananId) {
                rowToSelect = i;
            }
        }

        if (rowToSelect >= 0) {
            tblPesanan.setRowSelectionInterval(rowToSelect, rowToSelect);
            tampilkanDetail();
        } else if (!list.isEmpty()) {
            selectedPesananId = list.get(0).getId();
            tblPesanan.setRowSelectionInterval(0, 0);
            tampilkanDetail();
        } else {
            txtDetail.setText("Belum ada pesanan. Buat pesanan dulu di Form 3.");
            btnPilihBukti.setEnabled(false);
            btnKirimBukti.setEnabled(false);
        }
    }

    private void tampilkanDetail() {
        if (selectedPesananId == null) {
            return;
        }
        Pesanan p = ctx.getPesananService().getPesananById(selectedPesananId);
        if (p == null) {
            return;
        }
        Stand s = ctx.getMenuService().getStandById(p.getStandId());
        String qrisText = s == null ? "QRIS Stand" : s.getQrisInfo();
        qrisVisual.setSeedText(qrisText + "-" + p.getKode());

        statusStepperHolder.removeAll();
        statusStepperHolder.add(new StatusStepper(StatusPesanan.fromKode(p.getStatus())), BorderLayout.CENTER);
        statusStepperHolder.revalidate();
        statusStepperHolder.repaint();

        lblQrisInfo.setText("<html><div style='line-height:1.45;color:#141F48;'>"
                + "<b>" + qrisText + "</b><br>"
                + "Total Bayar: <span style='color:#D4822A;font-size:14px;'><b>"
                + PicoTheme.formatRupiah(p.getTotal()) + "</b></span><br>"
                + "Status: <b>" + StatusPesanan.fromKode(p.getStatus()).getLabel() + "</b>"
                + "</div></html>");

        StringBuilder sb = new StringBuilder();
        sb.append("Kode Pesanan : ").append(p.getKode()).append("\n");
        sb.append("Waktu        : ").append(p.getWaktu()).append("\n");
        sb.append("Stand        : ").append(s == null ? "-" : s.getNama()).append("\n");
        sb.append("Layanan      : ").append("dine_in".equals(p.getLayanan()) ? "Dine In" : "Take Away").append("\n");
        sb.append("Status       : ").append(StatusPesanan.fromKode(p.getStatus()).getLabel()).append("\n");
        sb.append("Bukti Bayar  : ").append(p.getBuktiPath().isEmpty() ? "(belum diunggah)" : p.getBuktiPath())
                .append("\n");
        sb.append("----------------------------------------\n");
        for (CartItem ci : p.getItems()) {
            sb.append(String.format("%dx %-22s %s\n", ci.getQty(), ci.getNamaMenu(),
                    PicoTheme.formatRupiah(ci.getSubtotal())));
            if (!ci.getCatatan().isEmpty()) {
                sb.append("   Catatan: ").append(ci.getCatatan()).append("\n");
            }
        }
        sb.append("----------------------------------------\n");
        sb.append("TOTAL        : ").append(PicoTheme.formatRupiah(p.getTotal())).append("\n");
        txtDetail.setText(sb.toString());

        boolean bisaUpload = StatusPesanan.fromKode(p.getStatus()) == StatusPesanan.BELUM_BAYAR;
        btnPilihBukti.setEnabled(bisaUpload);
        btnKirimBukti.setEnabled(bisaUpload);
        txtBuktiPath.setText(p.getBuktiPath());
    }

    // Event ActionListener tombol Pilih Bukti: hanya mengizinkan file gambar (.jpg/.jpeg/.png/.webp)
    private void pilihBukti() {
        File f = PicoTheme.chooseImageFile(this, "Pilih Gambar Bukti Pembayaran QRIS");
        if (f != null) {
            txtBuktiPath.setText(f.getName());
        }
    }

    private void kirimBukti() {
        if (selectedPesananId == null) {
            return;
        }
        String bukti = txtBuktiPath.getText().trim();
        if (bukti.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih file bukti bayar terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ctx.getPesananService().uploadBuktiQris(selectedPesananId, bukti);
            JOptionPane.showMessageDialog(this,
                    "Bukti pembayaran berhasil dikirim!\nPesanan sekarang masuk ke antrean Form 5 (Penjual).",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi Bukti Pembayaran", JOptionPane.WARNING_MESSAGE);
        }
    }
}