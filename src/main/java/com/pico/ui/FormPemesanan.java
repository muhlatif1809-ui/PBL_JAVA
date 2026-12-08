package com.pico.ui;

import com.pico.model.CartItem;
import com.pico.model.MenuItem;
import com.pico.model.Pesanan;
import com.pico.model.Profile;
import com.pico.model.Stand;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * FORM 3: Pemesanan & Keranjang Pelanggan (Tema PICO Navy-Cream-Amber).
 */
public class FormPemesanan extends JFrame {

    private final AppContext ctx;
    private final Profile pelanggan;
    private final List<CartItem> cart = new ArrayList<>();
    private final Runnable refreshListener = this::refreshCatalog;

    private JTextField txtCari;
    private Timer searchDebounceTimer;
    private JPanel catalogGrid;
    private JScrollPane catalogScroll;
    private int selectedMenuId = -1;
    private JSpinner spQty;
    private JTextField txtCatatan;

    private DefaultTableModel cartModel;
    private JTable tblCart;
    private JRadioButton rbDineIn;
    private JRadioButton rbTakeAway;
    private JLabel lblTotal;

    public FormPemesanan(AppContext ctx, Profile pelanggan) {
        this.ctx = ctx;
        this.pelanggan = pelanggan;

        setTitle("PICO - Form 3: Pemesanan & Keranjang (" + pelanggan.getNama() + ")");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PicoTheme.BG_WINDOW);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setBackground(PicoTheme.BG_WINDOW);
        body.setBorder(new EmptyBorder(16, 18, 18, 18));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildCatalogCard(), buildCartCard());
        split.setDividerLocation(640);
        split.setResizeWeight(0.58);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        ctx.getNotifier().addChangeListener(refreshListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (searchDebounceTimer != null) {
                    searchDebounceTimer.stop();
                }
                ctx.getNotifier().removeChangeListener(refreshListener);
            }
        });

        refreshCatalog();
        refreshCart();
    }

    private JPanel buildHeader() {
        PicoTheme.GradientHeaderPanel top = new PicoTheme.GradientHeaderPanel();

        JPanel titleBox = new JPanel(new BorderLayout(2, 2));
        titleBox.setOpaque(false);
        JLabel lblUser = new JLabel("Halo, " + pelanggan.getNama());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(PicoTheme.FONT_TITLE);
        JLabel lblSub = new JLabel("Form 3: Pilih Menu, Atur Keranjang & Checkout");
        lblSub.setForeground(PicoTheme.GOLD);
        lblSub.setFont(PicoTheme.FONT_SUBTITLE);
        titleBox.add(lblUser, BorderLayout.NORTH);
        titleBox.add(lblSub, BorderLayout.SOUTH);
        top.add(titleBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        PicoTheme.ModernButton btnStatus = PicoTheme.headerButton("Form 4: Bayar QRIS & Status");
        btnStatus.addActionListener(e -> {
            new FormPembayaranStatus(ctx, pelanggan, null).setVisible(true);
            dispose();
        });

        PicoTheme.ModernButton btnLogout = PicoTheme.headerButton("Logout");
        btnLogout.addActionListener(e -> {
            new FormLoginDaftar(ctx).setVisible(true);
            dispose();
        });

        right.add(btnStatus);
        right.add(btnLogout);
        top.add(right, BorderLayout.EAST);

        JPanel stepperWrap = new JPanel(new BorderLayout());
        stepperWrap.setBackground(PicoTheme.NAVY);
        stepperWrap.add(new FlowStepper(2), BorderLayout.CENTER);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setBackground(PicoTheme.NAVY);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(stepperWrap, BorderLayout.SOUTH);
        return northWrap;
    }

    private JPanel buildCatalogCard() {
        PicoTheme.CardPanel card = PicoTheme.lightCard();

        JPanel northWrap = new JPanel(new BorderLayout(6, 8));
        northWrap.setOpaque(false);
        northWrap.add(PicoTheme.sectionTitle("Katalog Menu Tersedia (Dari Form 2 Penjual)"), BorderLayout.NORTH);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        txtCari = new JTextField();
        PicoTheme.styleField(txtCari);
        // Live Search: Timer debounce 180 ms + DocumentListener agar katalog langsung tersaring tanpa tekan Enter
        searchDebounceTimer = new Timer(180, e -> refreshCatalog());
        searchDebounceTimer.setRepeats(false);
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                // Restart timer setiap ada huruf baru yang diketik
                searchDebounceTimer.restart();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                // Restart timer setiap ada huruf yang dihapus
                searchDebounceTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchDebounceTimer.restart();
            }
        });
        txtCari.addActionListener(e -> {
            searchDebounceTimer.stop();
            refreshCatalog();
        });
        PicoTheme.ModernButton btnCari = PicoTheme.navyButton("Cari");
        btnCari.addActionListener(e -> {
            searchDebounceTimer.stop();
            refreshCatalog();
        });
        JLabel lblCari = PicoTheme.microLabel("CARI STAND / MENU");
        searchBar.add(lblCari, BorderLayout.WEST);
        searchBar.add(txtCari, BorderLayout.CENTER);
        searchBar.add(btnCari, BorderLayout.EAST);
        northWrap.add(searchBar, BorderLayout.SOUTH);

        card.add(northWrap, BorderLayout.NORTH);

        catalogGrid = new JPanel(new GridLayout(0, 3, 10, 10));
        catalogGrid.setBackground(PicoTheme.SURFACE_MUTED);
        catalogGrid.setBorder(new EmptyBorder(8, 8, 8, 8));
        catalogScroll = new JScrollPane(catalogGrid);
        PicoTheme.styleScrollPane(catalogScroll);
        catalogScroll.getViewport().setBackground(PicoTheme.SURFACE_MUTED);
        catalogScroll.getVerticalScrollBar().setUnitIncrement(16);
        catalogScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(catalogScroll, BorderLayout.CENTER);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        addBar.setBackground(PicoTheme.SURFACE_MUTED);
        addBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PicoTheme.BORDER_CARD, 1),
                new EmptyBorder(6, 10, 6, 10)));

        spQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spQty.setPreferredSize(new Dimension(62, 34));
        PicoTheme.styleSpinner(spQty);
        txtCatatan = new JTextField(15);
        PicoTheme.styleField(txtCatatan);
        PicoTheme.ModernButton btnTambah = PicoTheme.primaryButton("+ Keranjang");
        btnTambah.addActionListener(e -> tambahKeKeranjang());

        JLabel lblQty = PicoTheme.microLabel("QTY");
        JLabel lblCatatan = PicoTheme.microLabel("CATATAN");
        addBar.add(lblQty);
        addBar.add(spQty);
        addBar.add(lblCatatan);
        addBar.add(txtCatatan);
        addBar.add(btnTambah);
        card.add(addBar, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildCartCard() {
        PicoTheme.CardPanel card = PicoTheme.lightCard();
        card.add(PicoTheme.sectionTitle("Keranjang Belanja & Opsi Layanan"), BorderLayout.NORTH);

        cartModel = new DefaultTableModel(
                new Object[]{"Menu", "Qty", "Catatan", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblCart = new JTable(cartModel);
        PicoTheme.styleTable(tblCart);
        tblCart.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(tblCart);
        PicoTheme.styleScrollPane(sp);
        card.add(sp, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 10));
        south.setOpaque(false);

        JPanel qtyBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        qtyBar.setOpaque(false);
        PicoTheme.ModernButton btnPlus = PicoTheme.chipButton("+1");
        btnPlus.addActionListener(e -> ubahQtyKeranjang(1));
        PicoTheme.ModernButton btnMinus = PicoTheme.chipButton("-1");
        btnMinus.addActionListener(e -> ubahQtyKeranjang(-1));
        PicoTheme.ModernButton btnHapus = PicoTheme.dangerButton("Hapus Item");
        btnHapus.addActionListener(e -> hapusItemKeranjang());
        qtyBar.add(btnPlus);
        qtyBar.add(btnMinus);
        qtyBar.add(btnHapus);
        south.add(qtyBar, BorderLayout.NORTH);

        JPanel summaryBox = new JPanel(new BorderLayout(6, 8));
        summaryBox.setBackground(PicoTheme.SURFACE_MUTED);
        summaryBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PicoTheme.BORDER_CARD, 1),
                new EmptyBorder(10, 12, 10, 12)));

        rbDineIn = new JRadioButton("Dine In (Makan di tempat)", true);
        rbTakeAway = new JRadioButton("Take Away (Bawa pulang)");
        rbDineIn.setOpaque(false);
        rbTakeAway.setOpaque(false);
        rbDineIn.setForeground(PicoTheme.TEXT_PRIMARY);
        rbTakeAway.setForeground(PicoTheme.TEXT_PRIMARY);
        rbDineIn.setFont(PicoTheme.FONT_BODY);
        rbTakeAway.setFont(PicoTheme.FONT_BODY);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbDineIn);
        bg.add(rbTakeAway);
        JPanel radioRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioRow.setOpaque(false);
        radioRow.add(rbDineIn);
        radioRow.add(rbTakeAway);

        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font(PicoTheme.FONT_FAMILY, Font.BOLD, 18));
        lblTotal.setForeground(PicoTheme.ORANGE_DARK);

        summaryBox.add(radioRow, BorderLayout.NORTH);
        summaryBox.add(lblTotal, BorderLayout.SOUTH);
        south.add(summaryBox, BorderLayout.CENTER);

        PicoTheme.ModernButton btnCheckout = PicoTheme.primaryButton("Buat Pesanan & Lanjut Bayar \u2192");
        btnCheckout.setPreferredSize(new Dimension(240, 44));
        btnCheckout.addActionListener(e -> prosesCheckout());
        south.add(btnCheckout, BorderLayout.SOUTH);

        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void refreshCatalog() {
        catalogGrid.removeAll();
        selectedMenuId = -1;
        List<MenuItem> list = ctx.getMenuService().getAvailableMenusForCustomer(txtCari.getText());
        for (MenuItem m : list) {
            Stand s = ctx.getMenuService().getStandById(m.getStandId());
            String standNama = s == null ? "-" : s.getNama();
            String kategori = ctx.getMenuService().getNamaKategori(m.getKategoriId());
            final int menuId = m.getId();
            JPanel card = PicoTheme.createMenuCard(
                    m.getNama(), standNama, kategori, m.getHarga(), m.getStok(),
                    () -> pilihMenu(menuId));
            catalogGrid.add(card);
        }
        if (list.isEmpty()) {
            JLabel kosong = new JLabel("Tidak ada menu yang cocok dengan pencarian.");
            kosong.setForeground(PicoTheme.TEXT_MUTED);
            kosong.setFont(PicoTheme.FONT_BODY);
            catalogGrid.setLayout(new FlowLayout(FlowLayout.LEFT));
            catalogGrid.add(kosong);
        } else {
            catalogGrid.setLayout(new GridLayout(0, 3, 10, 10));
        }
        catalogGrid.revalidate();
        catalogGrid.repaint();
    }

    /** Dipilih dari tombol kartu menu: simpan id, lalu tambahkan ke keranjang. */
    private void pilihMenu(int menuId) {
        this.selectedMenuId = menuId;
        tambahKeKeranjang();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        int total = 0;
        for (CartItem ci : cart) {
            total += ci.getSubtotal();
            cartModel.addRow(new Object[]{
                    ci.getNamaMenu(),
                    ci.getQty(),
                    ci.getCatatan(),
                    PicoTheme.formatRupiah(ci.getSubtotal())
            });
        }
        lblTotal.setText("Total: " + PicoTheme.formatRupiah(total));
    }

    private void tambahKeKeranjang() {
        if (selectedMenuId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu dari katalog terlebih dahulu.");
            return;
        }
        int menuId = selectedMenuId;
        MenuItem m = ctx.getMenuService().getMenuById(menuId);
        if (m == null) {
            return;
        }
        int qty = (int) spQty.getValue();
        String catatan = txtCatatan.getText().trim();

        if (!cart.isEmpty() && cart.get(0).getStandId() != m.getStandId()) {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Keranjang berisi menu dari stand lain. Ganti keranjang dengan menu dari stand ini?",
                    "Ganti Stand", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            cart.clear();
        }

        for (CartItem ci : cart) {
            if (ci.getMenuId() == m.getId()) {
                if (ci.getQty() + qty > m.getStok()) {
                    JOptionPane.showMessageDialog(this, "Jumlah melebihi stok tersedia (" + m.getStok() + ").");
                    return;
                }
                ci.setQty(ci.getQty() + qty);
                if (!catatan.isEmpty()) {
                    ci.setCatatan(catatan);
                }
                refreshCart();
                txtCatatan.setText("");
                spQty.setValue(1);
                return;
            }
        }

        if (qty > m.getStok()) {
            JOptionPane.showMessageDialog(this, "Jumlah melebihi stok tersedia (" + m.getStok() + ").");
            return;
        }

        cart.add(new CartItem(m.getId(), m.getStandId(), m.getNama(), m.getHarga(), qty, catatan));
        txtCatatan.setText("");
        spQty.setValue(1);
        refreshCart();
    }

    private void ubahQtyKeranjang(int delta) {
        int row = tblCart.getSelectedRow();
        if (row < 0 || row >= cart.size()) {
            return;
        }
        CartItem ci = cart.get(row);
        MenuItem m = ctx.getMenuService().getMenuById(ci.getMenuId());
        int baru = ci.getQty() + delta;
        if (baru <= 0) {
            cart.remove(row);
        } else if (m != null && baru > m.getStok()) {
            JOptionPane.showMessageDialog(this, "Maksimal stok: " + m.getStok());
        } else {
            ci.setQty(baru);
        }
        refreshCart();
    }

    private void hapusItemKeranjang() {
        int row = tblCart.getSelectedRow();
        if (row >= 0 && row < cart.size()) {
            cart.remove(row);
            refreshCart();
        }
    }

    private void prosesCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
            return;
        }
        int standId = cart.get(0).getStandId();
        String layanan = rbDineIn.isSelected() ? "dine_in" : "take_away";
        try {
            Pesanan pesanan = ctx.getPesananService().buatPesanan(pelanggan, standId, layanan, cart);
            cart.clear();
            JOptionPane.showMessageDialog(this,
                    "Pesanan " + pesanan.getKode() + " berhasil dibuat! Stok menu otomatis berkurang.\n"
                            + "Silakan lanjutkan upload bukti pembayaran QRIS di Form 4.",
                    "Pesanan Dibuat", JOptionPane.INFORMATION_MESSAGE);
            new FormPembayaranStatus(ctx, pelanggan, pesanan.getId()).setVisible(true);
            dispose();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Checkout", JOptionPane.ERROR_MESSAGE);
        }
    }
}