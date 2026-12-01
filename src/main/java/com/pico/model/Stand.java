package com.pico.model;

/**
 * Entitas stand/kios penjual di kantin.
 */
public class Stand {

    private int id;
    private String nama;
    private int noKios;
    private String lokasi;
    private boolean buka;
    private String qrisInfo;

    public Stand() {
    }

    public Stand(int id, String nama, int noKios, String lokasi, boolean buka, String qrisInfo) {
        this.id = id;
        this.nama = nama;
        this.noKios = noKios;
        this.lokasi = lokasi;
        this.buka = buka;
        this.qrisInfo = qrisInfo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getNoKios() {
        return noKios;
    }

    public void setNoKios(int noKios) {
        this.noKios = noKios;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public boolean isBuka() {
        return buka;
    }

    public void setBuka(boolean buka) {
        this.buka = buka;
    }

    public String getQrisInfo() {
        return qrisInfo;
    }

    public void setQrisInfo(String qrisInfo) {
        this.qrisInfo = qrisInfo;
    }
}
