package com.pico.repository;

import com.pico.model.Kategori;
import com.pico.model.MenuItem;

import java.util.List;

/**
 * Kontrak akses data stand, kategori, dan menu penjual.
 */
public interface MenuRepository {

    List<Kategori> findAllKategori();

    /** Semua menu milik sebuah stand (untuk Form 2 penjual). */
    List<MenuItem> findByStand(int standId);

    /**
     * Menu yang dapat dipesan pelanggan: stand buka, menu tersedia, stok > 0,
     * dan cocok dengan kata kunci (nama menu/stand/kategori). Untuk Form 3.
     */
    List<MenuItem> findAvailableForCustomer(String keyword);

    MenuItem findMenuById(int menuId);

    MenuItem saveMenu(MenuItem menu);

    void updateMenu(MenuItem menu);

    void deleteMenu(int menuId);

    /** Menyesuaikan stok menu (delta bisa positif/negatif). */
    void adjustStok(int menuId, int delta);
}
