package com.pico.ui;

import com.pico.model.MenuItem;
import com.pico.model.Profile;
import com.pico.model.Stand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
    private PicoTheme.ModernButton btnEditMenu;
    private PicoTheme.ModernButton btnToggleMenu;
    private PicoTheme.ModernButton btnHapusMenu;

    public FormMenuPenjual(AppContext ctx, Profile penjual) {
        this.ctx = ctx;
        this.penjual = penjual;
        this.standId = penjual.getStandId() == null ? 1 : penjual.getStandId();

        setTitle("PICO - Form 2: Manajemen Menu & Stand (" + penjual.getNama() + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new Dimension(980, 640));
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
        JPanel header = new JPanel(new BorderLayout(8, 12));
        header.setOpaque(false);

        JPanel title = new JPanel(new BorderLayout(2, 4));
        title.setOpaque(false);
        title.add(PicoTheme.sectionTitle("Daftar Makanan Stand"), BorderLayout.NORTH);
        JLabel hint = new JLabel("Menu di sini akan tampil di katalog pelanggan saat tersedia.");
        hint.setFont(PicoTheme.FONT_BODY);
        hint.setForeground(PicoTheme.TEXT_MUTED);
        title.add(hint, BorderLayout.CENTER);

        JPanel toolbar = new JPanel(new BorderLayout(8, 8));
        toolbar.setOpaque(false);
        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setOpaque(false);
        txtCariMenu = new JTextField(14);
        PicoTheme.styleField(txtCariMenu);
        txtCariMenu.setToolTipText("Ketik untuk mencari menu secara langsung");
        txtCariMenu.setPreferredSize(new Dimension(190, 38));
        search.add(PicoTheme.microLabel("CARI"), BorderLayout.WEST);
        search.add(txtCariMenu, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        PicoTheme.ModernButton btnTambah = PicoTheme.primaryButton("+ Tambah Makanan");
        btnTambah.setMargin(new Insets(7, 12, 7, 12));
        btnTambah.addActionListener(e -> tambahMenu());
        btnEditMenu = PicoTheme.secondaryButton("Edit");
        btnEditMenu.setMargin(new Insets(7, 12, 7, 12));
        btnEditMenu.addActionListener(e -> editMenu());
        btnToggleMenu = PicoTheme.warningButton("Ubah Status");
        btnToggleMenu.setMargin(new Insets(7, 12, 7, 12));
        btnToggleMenu.addActionListener(e -> toggleMenuTersedia());
        btnHapusMenu = PicoTheme.dangerButton("Hapus");
        btnHapusMenu.setMargin(new Insets(7, 12, 7, 12));
        btnHapusMenu.addActionListener(e -> hapusMenu());
        actions.add(btnTambah);
        actions.add(btnEditMenu);
        actions.add(btnToggleMenu);
        actions.add(btnHapusMenu);
        toolbar.add(search, BorderLayout.NORTH);
        toolbar.add(actions, BorderLayout.SOUTH);

        header.add(title, BorderLayout.NORTH);
        header.add(toolbar, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);
        updateMenuActionState();

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama Makanan", "Kategori", "Harga", "Stok", "Tersedia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Live Search tabel penjual: TableRowSorter + DocumentListener menyaring baris otomatis saat mengetik
        tblMenu = new JTable(tableModel);
        tblMenu.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateMenuActionState();
            }
        });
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
        tblMenu.getColumnModel().getColumn(1).setPreferredWidth(240);
        tblMenu.getColumnModel().getColumn(2).setPreferredWidth(150);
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
        updateMenuActionState();
    }

    private void updateMenuActionState() {
        boolean hasSelection = tblMenu != null && tblMenu.getSelectedRow() >= 0;
        if (btnEditMenu != null) {
            btnEditMenu.setEnabled(hasSelection);
        }
        if (btnToggleMenu != null) {
            btnToggleMenu.setEnabled(hasSelection);
        }
        if (btnHapusMenu != null) {
            btnHapusMenu.setEnabled(hasSelection);
        }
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
