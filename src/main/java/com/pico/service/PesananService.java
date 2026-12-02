package com.pico.service;

import com.pico.model.CartItem;
import com.pico.model.MenuItem;
import com.pico.model.Pesanan;
import com.pico.model.Profile;
import com.pico.model.Stand;
import com.pico.repository.MenuRepository;
import com.pico.repository.PesananRepository;
import com.pico.repository.StandRepository;
import com.pico.status.StatusPesanan;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Logika bisnis pesanan: checkout, upload bukti bayar, dan perubahan status.
 * Menjaga keterkaitan stok menu dengan siklus hidup pesanan.
 */
public class PesananService {

    private final PesananRepository pesananRepository;
    private final MenuRepository menuRepository;
    private final StandRepository standRepository;
    private final DataChangeNotifier notifier;

    public PesananService(PesananRepository pesananRepository, MenuRepository menuRepository,
                          StandRepository standRepository, DataChangeNotifier notifier) {
        this.pesananRepository = pesananRepository;
        this.menuRepository = menuRepository;
        this.standRepository = standRepository;
        this.notifier = notifier;
    }

    /**
     * Membuat pesanan baru. Memvalidasi ketersediaan menu & kecukupan stok,
     * lalu memotong stok. Melempar IllegalStateException bila gagal.
     */
    public Pesanan buatPesanan(Profile pelanggan, int standId, String layanan, List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong.");
        }
        Stand stand = standRepository.findById(standId);
        if (stand == null || !stand.isBuka()) {
            throw new IllegalStateException("Stand sedang tutup, pesanan tidak dapat dibuat.");
        }

        int total = 0;
        for (CartItem ci : items) {
            MenuItem m = menuRepository.findMenuById(ci.getMenuId());
            if (m == null || !m.isTersedia()) {
                throw new IllegalStateException("Menu '" + ci.getNamaMenu() + "' tidak tersedia.");
            }
            if (m.getStok() < ci.getQty()) {
                throw new IllegalStateException("Stok '" + m.getNama() + "' tidak cukup (sisa " + m.getStok() + ").");
            }
            total += ci.getSubtotal();
        }

        // Potong stok menu (keterkaitan langsung Form 3 -> Form 2)
        for (CartItem ci : items) {
            menuRepository.adjustStok(ci.getMenuId(), -ci.getQty());
        }

        Pesanan p = new Pesanan();
        p.setKode(""); // diisi setelah id diketahui
        p.setPelangganId(pelanggan.getId());
        p.setStandId(standId);
        p.setLayanan(layanan);
        p.setTotal(total);
        p.setStatus(StatusPesanan.BELUM_BAYAR.getKode());
        p.setBuktiPath("");
        p.setWaktu(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        List<CartItem> copied = new ArrayList<>(items);
        p.setItems(copied);

        Pesanan saved = pesananRepository.save(p);
        notifier.notifyChange();
        return saved;
    }

    /** Mengunggah bukti bayar; status berubah dari BELUM_BAYAR ke MENUNGGU. */
    public void uploadBuktiQris(int pesananId, String buktiPath) {
        String buktiClean = buktiPath == null ? "" : buktiPath.trim();
        if (buktiClean.isEmpty() || !AuthService.isImageFileName(buktiClean)) {
            throw new IllegalArgumentException(
                    "Bukti pembayaran wajib berupa file gambar (.jpg, .jpeg, .png, atau .webp).");
        }
        Pesanan p = pesananRepository.findById(pesananId);
        if (p == null) {
            return;
        }
        String status = p.getStatus();
        if (StatusPesanan.fromKode(status) == StatusPesanan.BELUM_BAYAR) {
            status = StatusPesanan.MENUNGGU.getKode();
        }
        pesananRepository.updateStatusDanBukti(pesananId, status, buktiClean);
        notifier.notifyChange();
    }

    /** Mengubah status pesanan; bila dibatalkan, stok dikembalikan ke Form 2. */
    public void ubahStatusPesanan(int pesananId, String statusBaru) {
        Pesanan p = pesananRepository.findById(pesananId);
        if (p == null) {
            return;
        }
        StatusPesanan lama = StatusPesanan.fromKode(p.getStatus());
        StatusPesanan baru = StatusPesanan.fromKode(statusBaru);
        if (baru == StatusPesanan.BATAL && lama.bisaDibatalkan()) {
            for (CartItem ci : p.getItems()) {
                menuRepository.adjustStok(ci.getMenuId(), ci.getQty());
            }
        }
        pesananRepository.updateStatusDanBukti(pesananId, statusBaru, null);
        notifier.notifyChange();
    }

    public List<Pesanan> getPesananByPelanggan(int pelangganId) {
        return pesananRepository.findByPelanggan(pelangganId);
    }

    public List<Pesanan> getPesananByStand(int standId, String filterStatus) {
        return pesananRepository.findByStand(standId, filterStatus);
    }

    public Pesanan getPesananById(int pesananId) {
        return pesananRepository.findById(pesananId);
    }
}
