package com.pico.repository;

import com.pico.model.Pesanan;

import java.util.List;

/**
 * Kontrak akses data pesanan beserta itemnya.
 */
public interface PesananRepository {

    Pesanan findById(int pesananId);

    /** Pesanan milik seorang pelanggan (untuk Form 4). */
    List<Pesanan> findByPelanggan(int pelangganId);

    /**
     * Pesanan milik sebuah stand. Pesanan "belum_bayar" tidak ikut karena
     * belum masuk antrean penjual. filterStatus = "semua" berarti tanpa filter.
     */
    List<Pesanan> findByStand(int standId, String filterStatus);

    /** Menyimpan pesanan baru beserta itemnya; mengembalikan id yang terisi. */
    Pesanan save(Pesanan pesanan);

    /** Memperbarui status dan/atau bukti bayar sebuah pesanan. */
    void updateStatusDanBukti(int pesananId, String status, String buktiPath);
}
