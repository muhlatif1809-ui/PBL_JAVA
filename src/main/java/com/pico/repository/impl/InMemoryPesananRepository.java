package com.pico.repository.impl;

import com.pico.model.CartItem;
import com.pico.model.Pesanan;
import com.pico.repository.PesananRepository;
import com.pico.status.StatusPesanan;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory untuk PesananRepository (dipakai saat mode tanpa database).
 */
public class InMemoryPesananRepository implements PesananRepository {

    private final List<Pesanan> pesanans = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Pesanan findById(int pesananId) {
        for (Pesanan p : pesanans) {
            if (p.getId() == pesananId) {
                return p;
            }
        }
        return null;
    }

    @Override
    public List<Pesanan> findByPelanggan(int pelangganId) {
        List<Pesanan> res = new ArrayList<>();
        for (Pesanan p : pesanans) {
            if (p.getPelangganId() == pelangganId) {
                res.add(p);
            }
        }
        return res;
    }

    @Override
    public List<Pesanan> findByStand(int standId, String filterStatus) {
        List<Pesanan> res = new ArrayList<>();
        for (Pesanan p : pesanans) {
            if (p.getStandId() != standId) {
                continue;
            }
            StatusPesanan status = StatusPesanan.fromKode(p.getStatus());
            if (!status.tampilDiAntreanPenjual()) {
                continue;
            }
            if (filterStatus == null || "semua".equals(filterStatus) || p.getStatus().equals(filterStatus)) {
                res.add(p);
            }
        }
        return res;
    }

    @Override
    public Pesanan save(Pesanan pesanan) {
        pesanan.setId(nextId++);
        if (pesanan.getKode() == null || pesanan.getKode().isEmpty()) {
            pesanan.setKode(String.format("PICO-%04d", pesanan.getId()));
        }
        List<CartItem> copied = new ArrayList<>();
        for (CartItem ci : pesanan.getItems()) {
            copied.add(new CartItem(ci.getMenuId(), ci.getStandId(), ci.getNamaMenu(),
                    ci.getHarga(), ci.getQty(), ci.getCatatan()));
        }
        pesanan.setItems(copied);
        pesanans.add(0, pesanan);
        return pesanan;
    }

    @Override
    public void updateStatusDanBukti(int pesananId, String status, String buktiPath) {
        Pesanan p = findById(pesananId);
        if (p != null) {
            if (status != null) {
                p.setStatus(status);
            }
            if (buktiPath != null) {
                p.setBuktiPath(buktiPath);
            }
        }
    }
}
