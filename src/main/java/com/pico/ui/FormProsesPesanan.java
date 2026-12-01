package com.pico.ui;

import com.pico.model.CartItem;
import com.pico.model.Pesanan;
import com.pico.model.Profile;
import com.pico.model.Stand;
import com.pico.status.StatusPesanan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * FORM 5: Proses Pesanan & Riwayat Penjual (Tema PICO Navy-Cream-Amber).
 */
public class FormProsesPesanan extends JFrame {

    private final AppContext ctx;
    private final Profile penjual;
    private final int standId;
    private Integer selectedPesananId = null;
    private final Runnable refreshListener = this::refreshData;

    private JLabel lblKpiMenunggu = new JLabel("0");
    private JLabel lblKpiProses   = new JLabel("0");
    private JLabel lblKpiSelesai  = new JLabel("0");

    private JComboBox<String> cbFilter;
    private DefaultTableModel tableModel;
    private JTable tblPesanan;
    private JTextArea txtDetail;
    private PicoTheme.ModernButton btnLanjut;
    private PicoTheme.ModernButton btnBatal;
    private JPanel statusStepperHolder;

    public FormProsesPesanan(AppContext ctx, Profile penjual) {
        this.ctx = ctx;
        this.penjual = penjual;
        this.standId = penjual.getStandId() == null ? 1 : penjual.getStandId();

        Stand s = ctx.getMenuService().getStandById(standId);
        String namaStand = s == null ? "Stand" : s.getNama();

        setTitle("PICO - Form 5: Proses Pesanan (" + namaStand + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PicoTheme.BG_WINDOW);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(namaStand), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(PicoTheme.BG_WINDOW);
        body.setBorder(new EmptyBorder(16, 18, 18, 18));

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(PicoTheme.createStatCard("Menunggu Konfirmasi", lblKpiMenunggu, PicoTheme.WARNING));
        kpiRow.add(PicoTheme.createStatCard("Diproses / Siap Diambil", lblKpiProses, PicoTheme.ORANGE));
        kpiRow.add(PicoTheme.createStatCard("Pesanan Selesai", lblKpiSelesai, PicoTheme.SUCCESS));
        body.add(kpiRow, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildListCard(), buildDetailCard());
        split.setDividerLocation(590);
        split.setResizeWeight(0.56);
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

    private JPanel buildHeader(String namaStand) {
        PicoTheme.GradientHeaderPanel top = new PicoTheme.GradientHeaderPanel();

        JPanel titleBox = new JPanel(new BorderLayout(2, 2));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Proses Pesanan — " + namaStand);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(PicoTheme.FONT_TITLE);
        JLabel lblSub = new JLabel("Form 5: Antrean Pesanan Masuk, Update Status & Pembatalan");
        lblSub.setForeground(PicoTheme.GOLD);
        lblSub.setFont(PicoTheme.FONT_SUBTITLE);
        titleBox.add(lblTitle, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        top.add(titleBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        PicoTheme.ModernButton btnKeMenu = PicoTheme.headerButton("Form 2: Menu & Stand");
        btnKeMenu.addActionListener(e -> {
            new FormMenuPenjual(ctx, penjual).setVisible(true);
            dispose();
        });

        PicoTheme.ModernButton btnRefresh = PicoTheme.headerButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());

        PicoTheme.ModernButton btnLogout = PicoTheme.headerButton("Logout");
        btnLogout.addActionListener(e -> {
            new FormLoginDaftar(ctx).setVisible(true);
            dispose();
        });

        right.add(btnKeMenu);
        right.add(btnRefresh);
        right.add(btnLogout);
        top.add(right, BorderLayout.EAST);

        JPanel stepperWrap = new JPanel(new BorderLayout());
        stepperWrap.setBackground(PicoTheme.NAVY);
        stepperWrap.add(new FlowStepper(4), BorderLayout.CENTER);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setBackground(PicoTheme.NAVY);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(stepperWrap, BorderLayout.SOUTH);
        return northWrap;
    }

    private JPanel buildListCard() {
        PicoTheme.CardPanel card = PicoTheme.lightCard();

        JPanel northWrap = new JPanel(new BorderLayout(6, 6));
        northWrap.setOpaque(false);
        northWrap.add(PicoTheme.sectionTitle("Antrean & Riwayat Pesanan (Dari Form 4 Pelanggan)"), BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBar.setOpaque(false);
        JLabel lblFilter = PicoTheme.microLabel("FILTER STATUS");
        cbFilter = new JComboBox<>(new String[]{"semua", "menunggu", "diproses", "siap", "selesai", "batal"});
        PicoTheme.styleCombo(cbFilter);
        cbFilter.addActionListener(e -> refreshData());
        filterBar.add(lblFilter);
        filterBar.add(cbFilter);
        northWrap.add(filterBar, BorderLayout.SOUTH);
        card.add(northWrap, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Pelanggan", "Layanan", "Total", "Status"}, 0) {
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
        card.add(PicoTheme.sectionTitle("Detail Pesanan & Aksi Status"), BorderLayout.NORTH);

        txtDetail = new JTextArea();
        txtDetail.setEditable(false);
        txtDetail.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtDetail.setForeground(PicoTheme.TEXT_PRIMARY);
        txtDetail.setBackground(PicoTheme.SURFACE_MUTED);
        txtDetail.setCaretColor(PicoTheme.TEXT_PRIMARY);
        txtDetail.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane sp = new JScrollPane(txtDetail);
        PicoTheme.styleScrollPane(sp);

        statusStepperHolder = new JPanel(new BorderLayout());
        statusStepperHolder.setOpaque(false);

        JPanel centerWrap = new JPanel(new BorderLayout(8, 8));
        centerWrap.setOpaque(false);
        centerWrap.add(statusStepperHolder, BorderLayout.NORTH);
        centerWrap.add(sp, BorderLayout.CENTER);
        card.add(centerWrap, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setOpaque(false);

        btnBatal = PicoTheme.dangerButton("Batalkan (Kembalikan Stok)");
        btnBatal.addActionListener(e -> batalkanPesanan());

        btnLanjut = PicoTheme.primaryButton("Lanjutkan Status \u2192");
        btnLanjut.addActionListener(e -> lanjutkanStatus());

        btnPanel.add(btnBatal);
        btnPanel.add(btnLanjut);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    private void refreshData() {
        List<Pesanan> allStandOrders = ctx.getPesananService().getPesananByStand(standId, "semua");
        int cMenunggu = 0, cProses = 0, cSelesai = 0;
        for (Pesanan p : allStandOrders) {
            StatusPesanan st = StatusPesanan.fromKode(p.getStatus());
            if (st == StatusPesanan.MENUNGGU) {
                cMenunggu++;
            } else if (st == StatusPesanan.DIPROSES || st == StatusPesanan.SIAP) {
                cProses++;
            } else if (st == StatusPesanan.SELESAI) {
                cSelesai++;
            }
        }
        lblKpiMenunggu.setText(String.valueOf(cMenunggu));
        lblKpiProses.setText(String.valueOf(cProses));
        lblKpiSelesai.setText(String.valueOf(cSelesai));

        String filter = (String) cbFilter.getSelectedItem();
        tableModel.setRowCount(0);
        List<Pesanan> list = ctx.getPesananService().getPesananByStand(standId, filter);
        int rowToSelect = -1;

        for (int i = 0; i < list.size(); i++) {
            Pesanan p = list.get(i);
            Profile pel = ctx.getAuthService().getProfileById(p.getPelangganId());
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getKode(),
                    pel == null ? "-" : pel.getNama(),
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
            selectedPesananId = null;
            txtDetail.setText("Belum ada pesanan masuk pada filter ini.\n\n"
                    + "Pesanan muncul otomatis setelah pelanggan mengunggah bukti bayar di Form 4.");
            statusStepperHolder.removeAll();
            statusStepperHolder.revalidate();
            statusStepperHolder.repaint();
            btnLanjut.setEnabled(false);
            btnBatal.setEnabled(false);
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
        Profile pel = ctx.getAuthService().getProfileById(p.getPelangganId());

        statusStepperHolder.removeAll();
        statusStepperHolder.add(new StatusStepper(StatusPesanan.fromKode(p.getStatus())), BorderLayout.CENTER);
        statusStepperHolder.revalidate();
        statusStepperHolder.repaint();

        StringBuilder sb = new StringBuilder();
        sb.append("Kode Pesanan : ").append(p.getKode()).append("\n");
        sb.append("Waktu        : ").append(p.getWaktu()).append("\n");
        sb.append("Pelanggan    : ").append(pel == null ? "-" : pel.getNama() + " (" + pel.getNoHp() + ")").append("\n");
        sb.append("Layanan      : ").append("dine_in".equals(p.getLayanan()) ? "Dine In" : "Take Away").append("\n");
        sb.append("Status       : ").append(StatusPesanan.fromKode(p.getStatus()).getLabel()).append("\n");
        sb.append("Bukti QRIS   : ").append(p.getBuktiPath()).append("\n");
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

        StatusPesanan current = StatusPesanan.fromKode(p.getStatus());
        StatusPesanan next = current.next();
        btnLanjut.setEnabled(next != null);
        btnLanjut.setText(next != null ? current.labelTombolLanjut() : "Status Final");
        btnBatal.setEnabled(current.bisaDibatalkan());
    }

    private void lanjutkanStatus() {
        if (selectedPesananId == null) {
            return;
        }
        Pesanan p = ctx.getPesananService().getPesananById(selectedPesananId);
        if (p == null) {
            return;
        }
        StatusPesanan current = StatusPesanan.fromKode(p.getStatus());
        StatusPesanan next = current.next();
        if (next != null) {
            ctx.getPesananService().ubahStatusPesanan(p.getId(), next.getKode());
            JOptionPane.showMessageDialog(this,
                    "Status pesanan " + p.getKode() + " diubah menjadi: " + next.getLabel()
                            + "\nPerubahan langsung terpantau di Form 4 (Pelanggan).",
                    "Status Diperbarui", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }

    private void batalkanPesanan() {
        if (selectedPesananId == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan ini? Stok menu akan otomatis dikembalikan ke Form 2.",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            ctx.getPesananService().ubahStatusPesanan(selectedPesananId, StatusPesanan.BATAL.getKode());
            JOptionPane.showMessageDialog(this,
                    "Pesanan dibatalkan dan stok telah dikembalikan ke Form 2 (Menu Penjual).",
                    "Pesanan Dibatalkan", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        }
    }
}