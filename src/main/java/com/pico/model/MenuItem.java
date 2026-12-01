package com.pico.model;

/**
 * Entitas menu yang dijual pada sebuah stand.
 */
public class MenuItem {

    private int id;
    private int standId;
    private int kategoriId;
    private String nama;
    private int harga;
    private int stok;
    private boolean tersedia;
    private String fotoPath;

    public MenuItem() {
    }

    public MenuItem(int id, int standId, int kategoriId, String nama, int harga, int stok,
                    boolean tersedia, String fotoPath) {
        this.id = id;
        this.standId = standId;
        this.kategoriId = kategoriId;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.tersedia = tersedia;
        this.fotoPath = fotoPath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStandId() {
        return standId;
    }

    public void setStandId(int standId) {
        this.standId = standId;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }
}
