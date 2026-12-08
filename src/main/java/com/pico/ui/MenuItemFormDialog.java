package com.pico.ui;

import com.pico.model.Kategori;
import com.pico.model.MenuItem;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;

final class MenuItemFormDialog extends JDialog {

    private final int standId;
    private final MenuItem originalMenu;
    private final JTextField txtNama = new JTextField(22);
    private final JTextField txtHarga = new JTextField(22);
    private final JLabel lblHargaHint = PicoTheme.validationHintLabel();
    private final JTextField txtFoto = new JTextField(22);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JSpinner spStok = new JSpinner(new SpinnerNumberModel(10, 0, 999, 1));
    private final JCheckBox chkTersedia = new JCheckBox("Tersedia untuk dipesan", true);
    private MenuItem menuItem;
    private boolean deleteRequested;

    MenuItemFormDialog(FormMenuPenjual owner, int standId, List<Kategori> categories,
                       MenuItem originalMenu) {
        super(owner, originalMenu == null ? "Tambah Makanan" : "Edit Makanan", true);
        this.standId = standId;
        this.originalMenu = originalMenu;

        for (Kategori category : categories) {
            cbKategori.addItem(category);
        }
        initializeFields();
        buildContent();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        pack();
        Dimension packedSize = getSize();
        setSize(Math.max(500, packedSize.width), packedSize.height);
        setMinimumSize(getSize());
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    MenuItem getMenuItem() {
        return menuItem;
    }

    boolean isDeleteRequested() {
        return deleteRequested;
    }

    private void initializeFields() {
        PicoTheme.styleField(txtNama);
        PicoTheme.styleField(txtHarga);
        // Event Harga: tolak ketikan huruf/simbol (KeyAdapter) + pastikan nominal > 0 real-time (DocumentListener)
        PicoTheme.attachNumericKeyEvent(txtHarga, 9, lblHargaHint,
                "Harga hanya boleh berisi angka.");
        PicoTheme.attachLiveValidation(txtHarga, value -> {
            try {
                return Integer.parseInt(value) > 0;
            } catch (NumberFormatException ex) {
                return false;
            }
        }, lblHargaHint, "Harga harus lebih dari 0.", "Format harga valid");
        PicoTheme.styleField(txtFoto);
        txtFoto.setEditable(false);
        PicoTheme.styleCombo(cbKategori);
        PicoTheme.styleSpinner(spStok);

        chkTersedia.setOpaque(false);
        chkTersedia.setForeground(PicoTheme.TEXT_PRIMARY);
        chkTersedia.setFont(PicoTheme.FONT_BODY);

        if (originalMenu != null) {
            txtNama.setText(originalMenu.getNama());
            txtHarga.setText(Integer.toString(originalMenu.getHarga()));
            txtFoto.setText(originalMenu.getFotoPath());
            spStok.setValue(originalMenu.getStok());
            chkTersedia.setSelected(originalMenu.isTersedia());
            for (int i = 0; i < cbKategori.getItemCount(); i++) {
                if (cbKategori.getItemAt(i).getId() == originalMenu.getKategoriId()) {
                    cbKategori.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(PicoTheme.BG_WINDOW);
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = PicoTheme.sectionTitle(
                originalMenu == null ? "Tambah Makanan" : "Edit Makanan");
        JLabel hint = new JLabel(originalMenu == null
                ? "Isi detail makanan agar pelanggan bisa menemukannya."
                : "Perbarui informasi makanan yang dijual di stand.");
        hint.setFont(PicoTheme.FONT_BODY);
        hint.setForeground(PicoTheme.TEXT_MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(hint, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(PicoTheme.BG_CARD);
        fields.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 5, 7, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 0.35;

        addField(fields, gc, 0, "Nama makanan", txtNama);
        JPanel hargaWrap = new JPanel(new BorderLayout(0, 2));
        hargaWrap.setOpaque(false);
        hargaWrap.add(txtHarga, BorderLayout.CENTER);
        hargaWrap.add(lblHargaHint, BorderLayout.SOUTH);
        addField(fields, gc, 1, "Harga (Rp)", hargaWrap);
        addField(fields, gc, 2, "Kategori", cbKategori);
        addField(fields, gc, 3, "Stok", spStok);

        JPanel photoRow = new JPanel(new BorderLayout(8, 0));
        photoRow.setOpaque(false);
        photoRow.add(txtFoto, BorderLayout.CENTER);
        PicoTheme.ModernButton choosePhoto = PicoTheme.secondaryButton("Pilih...");
        choosePhoto.addActionListener(event -> choosePhoto());
        photoRow.add(choosePhoto, BorderLayout.EAST);
        addField(fields, gc, 4, "Foto menu", photoRow);
        addField(fields, gc, 5, "Status", chkTersedia);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        PicoTheme.ModernButton cancel = PicoTheme.secondaryButton("Batal");
        cancel.addActionListener(event -> dispose());
        actions.add(cancel);

        if (originalMenu != null) {
            PicoTheme.ModernButton delete = PicoTheme.dangerButton("Hapus");
            delete.addActionListener(event -> requestDelete());
            actions.add(delete);
        }

        PicoTheme.ModernButton save = PicoTheme.primaryButton(
                originalMenu == null ? "Simpan Makanan" : "Simpan Perubahan");
        save.addActionListener(event -> saveMenu());
        actions.add(save);

        root.add(header, BorderLayout.NORTH);
        root.add(fields, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addField(JPanel panel, GridBagConstraints gc, int row,
                          String label, java.awt.Component input) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0.35;
        JLabel fieldLabel = PicoTheme.microLabel(label);
        panel.add(fieldLabel, gc);

        gc.gridx = 1;
        gc.weightx = 0.65;
        panel.add(input, gc);
    }

    private void choosePhoto() {
        File selectedFile = PicoTheme.chooseImageFile(this, "Pilih Foto Menu");
        if (selectedFile != null) {
            txtFoto.setText(selectedFile.getName());
        }
    }

    private void saveMenu() {
        String name = txtNama.getText().trim();
        String priceText = txtHarga.getText().trim();
        Kategori category = (Kategori) cbKategori.getSelectedItem();
        if (name.isEmpty() || priceText.isEmpty() || category == null) {
            showValidationError("Nama makanan, harga, dan kategori wajib diisi.");
            return;
        }
        if (name.length() > 100) {
            showValidationError("Nama makanan maksimal 100 karakter.");
            txtNama.requestFocusInWindow();
            return;
        }

        int price;
        try {
            price = Integer.parseInt(priceText);
        } catch (NumberFormatException exception) {
            showValidationError("Harga harus berupa angka bulat.");
            txtHarga.requestFocusInWindow();
            return;
        }
        if (price < 0) {
            showValidationError("Harga tidak boleh bernilai negatif.");
            txtHarga.requestFocusInWindow();
            return;
        }

        int id = originalMenu == null ? 0 : originalMenu.getId();
        menuItem = new MenuItem(id, standId, category.getId(), name, price,
                (Integer) spStok.getValue(), chkTersedia.isSelected(), txtFoto.getText().trim());
        dispose();
    }

    private void requestDelete() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Hapus menu \"" + originalMenu.getNama() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            deleteRequested = true;
            dispose();
        }
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Data belum valid",
                JOptionPane.WARNING_MESSAGE);
    }
}
