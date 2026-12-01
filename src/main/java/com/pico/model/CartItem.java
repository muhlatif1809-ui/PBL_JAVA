package com.pico.model;

/**
 * Satu baris item di dalam keranjang belanja pelanggan.
 */
public class CartItem {

    private int menuId;
    private int standId;
    private String namaMenu;
    private int harga;
    private int qty;
    private String catatan;

    public CartItem() {
    }

    public CartItem(int menuId, int standId, String namaMenu, int harga, int qty, String catatan) {
        this.menuId = menuId;
        this.standId = standId;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.qty = qty;
        this.catatan = catatan == null ? "" : catatan;
    }

    public int getSubtotal() {
        return harga * qty;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public int getStandId() {
        return standId;
    }

    public void setStandId(int standId) {
        this.standId = standId;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan;
    }
}
