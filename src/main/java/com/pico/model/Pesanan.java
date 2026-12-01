package com.pico.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entitas pesanan yang dibuat pelanggan untuk sebuah stand.
 * Status disimpan sebagai kode agar mudah dipetakan ke enum StatusPesanan.
 */
public class Pesanan {

    private int id;
    private String kode;
    private int pelangganId;
    private int standId;
    private String layanan;   // "dine_in" atau "take_away"
    private int total;
    private String status;    // kode status (lihat StatusPesanan)
    private String buktiPath;
    private String waktu;
    private List<CartItem> items = new ArrayList<>();

    public Pesanan() {
    }

    public Pesanan(int id, String kode, int pelangganId, int standId, String layanan,
                   int total, String status, String buktiPath, String waktu, List<CartItem> items) {
        this.id = id;
        this.kode = kode;
        this.pelangganId = pelangganId;
        this.standId = standId;
        this.layanan = layanan;
        this.total = total;
        this.status = status;
        this.buktiPath = buktiPath;
        this.waktu = waktu;
        this.items = items == null ? new ArrayList<>() : items;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public int getStandId() {
        return standId;
    }

    public void setStandId(int standId) {
        this.standId = standId;
    }

    public String getLayanan() {
        return layanan;
    }

    public void setLayanan(String layanan) {
        this.layanan = layanan;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBuktiPath() {
        return buktiPath;
    }

    public void setBuktiPath(String buktiPath) {
        this.buktiPath = buktiPath;
    }

    public String getWaktu() {
        return waktu;
    }

    public void setWaktu(String waktu) {
        this.waktu = waktu;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items == null ? new ArrayList<>() : items;
    }
}
