package com.pico.ui;

import com.pico.model.MenuItem;
import com.pico.model.Profile;
import com.pico.model.Stand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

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
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField txtCariMenu;
    private JTable tblMenu;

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

        body.add(buildTableCard(), BorderLayout.CENTER);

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
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);
        header.add(PicoTheme.sectionTitle("Daftar Menu Stand (Sinkron dengan Form 3 Pelanggan)"),
                BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        txtCariMenu = new JTextField(14);
        PicoTheme.styleField(txtCariMenu);
        txtCariMenu.setToolTipText("Ketik untuk mencari menu secara langsung");
        PicoTheme.ModernButton btnTambah = PicoTheme.primaryButton("+ Tambah Menu");
        btnTambah.addActionListener(e -> tambahMenu());
        PicoTheme.ModernButton btnEdit = PicoTheme.secondaryButton("Edit Menu");
        btnEdit.addActionListener(e -> editMenu());
        PicoTheme.ModernButton btnToggle = PicoTheme.warningButton("Toggle Tersedia");
        btnToggle.addActionListener(e -> toggleMenuTersedia());
        PicoTheme.ModernButton btnHapus = PicoTheme.dangerButton("Hapus Menu");
        btnHapus.addActionListener(e -> hapusMenu());
        actions.add(PicoTheme.microLabel("CARI:"));
        actions.add(txtCariMenu);
        actions.add(btnTambah);
        actions.add(btnEdit);
        actions.add(btnToggle);
        actions.add(btnHapus);
        header.add(actions, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Menu", "Kategori", "Harga", "Stok", "Tersedia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblMenu = new JTable(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        tblMenu.setRowSorter(rowSorter);
        txtCariMenu.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTabelMenu();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTabelMenu();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTabelMenu();
            }
        });
        PicoTheme.styleTable(tblMenu);
        tblMenu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblMenu.getColumnModel().getColumn(0).setPreferredWidth(42);
        tblMenu.getColumnModel().getColumn(5).setCellRenderer(PicoTheme.statusBadgeRenderer());

        JScrollPane sp = new JScrollPane(tblMenu);
        PicoTheme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);
        return card;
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

    private void filterTabelMenu() {
        String keyword = txtCariMenu == null ? "" : txtCariMenu.getText().trim();
        if (keyword.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(keyword)));
        }
    }

    private void tambahMenu() {
        MenuItemFormDialog dialog = new MenuItemFormDialog(
                this, standId, ctx.getMenuService().getAllKategori(), null);
        dialog.setVisible(true);
        MenuItem menu = dialog.getMenuItem();
        if (menu != null) {
            try {
                ctx.getMenuService().tambahMenu(standId, menu.getKategoriId(), menu.getNama(),
                        menu.getHarga(), menu.getStok(), menu.isTersedia(), menu.getFotoPath());
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Gagal Menambah Menu", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void editMenu() {
        MenuItem selected = getSelectedMenu();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin diedit terlebih dahulu.",
                    "Menu belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MenuItemFormDialog dialog = new MenuItemFormDialog(
                this, standId, ctx.getMenuService().getAllKategori(), selected);
        dialog.setVisible(true);
        try {
            if (dialog.isDeleteRequested()) {
                ctx.getMenuService().hapusMenu(selected.getId());
                return;
            }
            MenuItem updated = dialog.getMenuItem();
            if (updated != null) {
                ctx.getMenuService().updateMenu(selected.getId(), updated.getKategoriId(),
                        updated.getNama(), updated.getHarga(), updated.getStok(),
                        updated.isTersedia(), updated.getFotoPath());
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Peringatan Menu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void toggleMenuTersedia() {
        MenuItem selected = getSelectedMenu();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        ctx.getMenuService().toggleMenuTersedia(selected.getId());
    }

    private void hapusMenu() {
        MenuItem selected = getSelectedMenu();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih menu yang ingin dihapus terlebih dahulu.",
                    "Menu belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus menu \"" + selected.getNama() + "\"? Tindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                ctx.getMenuService().hapusMenu(selected.getId());
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Tidak Dapat Menghapus Menu", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private MenuItem getSelectedMenu() {
        int selectedRow = tblMenu.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        int modelRow = tblMenu.convertRowIndexToModel(selectedRow);
        int menuId = (Integer) tableModel.getValueAt(modelRow, 0);
        return ctx.getMenuService().getMenuById(menuId);
    }
}
