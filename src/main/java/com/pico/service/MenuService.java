package com.pico.service;

import com.pico.model.Kategori;
import com.pico.model.MenuItem;
import com.pico.model.Stand;
import com.pico.repository.MenuRepository;
import com.pico.repository.StandRepository;

import java.util.List;

/**
 * Logika bisnis terkait stand, kategori, dan menu penjual (Form 2 & katalog Form 3).
 */
public class MenuService {

    private final MenuRepository menuRepository;
    private final StandRepository standRepository;
    private final DataChangeNotifier notifier;

    public MenuService(MenuRepository menuRepository, StandRepository standRepository,
                       DataChangeNotifier notifier) {
        this.menuRepository = menuRepository;
        this.standRepository = standRepository;
        this.notifier = notifier;
    }

    public Stand getStandById(int standId) {
        return standRepository.findById(standId);
    }

    public List<Kategori> getAllKategori() {
        return menuRepository.findAllKategori();
    }

    public String getNamaKategori(int kategoriId) {
        for (Kategori k : menuRepository.findAllKategori()) {
            if (k.getId() == kategoriId) {
                return k.getNama();
            }
        }
        return "-";
    }

    public List<MenuItem> getMenuByStand(int standId) {
        return menuRepository.findByStand(standId);
    }

    public List<MenuItem> getAvailableMenusForCustomer(String keyword) {
        return menuRepository.findAvailableForCustomer(keyword);
    }

    public MenuItem getMenuById(int menuId) {
        return menuRepository.findMenuById(menuId);
    }

    public void toggleStandBuka(int standId) {
        Stand s = standRepository.findById(standId);
        if (s != null) {
            standRepository.updateBuka(standId, !s.isBuka());
            notifier.notifyChange();
        }
    }

    public void tambahMenu(int standId, int kategoriId, String nama, int harga,
                           int stok, boolean tersedia, String fotoPath) {
        MenuItem m = new MenuItem(0, standId, kategoriId, nama.trim(), harga, stok,
                tersedia, fotoPath == null ? "" : fotoPath);
        menuRepository.saveMenu(m);
        notifier.notifyChange();
    }

    public void updateMenu(int menuId, int kategoriId, String nama, int harga,
                           int stok, boolean tersedia, String fotoPath) {
        MenuItem m = menuRepository.findMenuById(menuId);
        if (m == null) {
            return;
        }
        m.setKategoriId(kategoriId);
        m.setNama(nama.trim());
        m.setHarga(harga);
        m.setStok(stok);
        m.setTersedia(tersedia);
        if (fotoPath != null && !fotoPath.isEmpty()) {
            m.setFotoPath(fotoPath);
        }
        menuRepository.updateMenu(m);
        notifier.notifyChange();
    }

    public void toggleMenuTersedia(int menuId) {
        MenuItem m = menuRepository.findMenuById(menuId);
        if (m != null) {
            m.setTersedia(!m.isTersedia());
            menuRepository.updateMenu(m);
            notifier.notifyChange();
        }
    }

    public void hapusMenu(int menuId) {
        menuRepository.deleteMenu(menuId);
        notifier.notifyChange();
    }
}
