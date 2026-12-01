package com.pico.repository.impl;

import com.pico.model.Kategori;
import com.pico.model.MenuItem;
import com.pico.repository.MenuRepository;
import com.pico.repository.StandRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory untuk MenuRepository (dipakai saat mode tanpa database).
 * Bergantung pada StandRepository untuk menyaring menu stand yang buka.
 */
public class InMemoryMenuRepository implements MenuRepository {

    private final StandRepository standRepository;
    private final List<Kategori> kategoris = new ArrayList<>();
    private final List<MenuItem> menus = new ArrayList<>();
    private int nextMenuId = 1;

    public InMemoryMenuRepository(StandRepository standRepository) {
        this.standRepository = standRepository;
        seed();
    }

    private void seed() {
        kategoris.add(new Kategori(1, "Makanan Berat"));
        kategoris.add(new Kategori(2, "Minuman"));
        kategoris.add(new Kategori(3, "Camilan"));

        menus.add(new MenuItem(nextMenuId++, 1, 1, "Nasi Goreng Spesial", 15000, 15, true, ""));
        menus.add(new MenuItem(nextMenuId++, 1, 1, "Ayam Geprek Sambal Bawang", 14000, 12, true, ""));
        menus.add(new MenuItem(nextMenuId++, 1, 2, "Es Teh Manis", 4000, 30, true, ""));
        menus.add(new MenuItem(nextMenuId++, 2, 1, "Mie Goreng Jawa", 13000, 10, true, ""));
        menus.add(new MenuItem(nextMenuId++, 2, 2, "Es Kopi Susu Gula Aren", 10000, 20, true, ""));
        menus.add(new MenuItem(nextMenuId++, 2, 3, "Tahu Crispy Pedas", 7000, 18, true, ""));
    }

    private String namaKategori(int kategoriId) {
        for (Kategori k : kategoris) {
            if (k.getId() == kategoriId) {
                return k.getNama();
            }
        }
        return "-";
    }

    @Override
    public List<Kategori> findAllKategori() {
        return new ArrayList<>(kategoris);
    }

    @Override
    public List<MenuItem> findByStand(int standId) {
        List<MenuItem> res = new ArrayList<>();
        for (MenuItem m : menus) {
            if (m.getStandId() == standId) {
                res.add(m);
            }
        }
        return res;
    }

    @Override
    public List<MenuItem> findAvailableForCustomer(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        List<MenuItem> res = new ArrayList<>();
        for (MenuItem m : menus) {
            var s = standRepository.findById(m.getStandId());
            if (s == null || !s.isBuka() || !m.isTersedia() || m.getStok() <= 0) {
                continue;
            }
            if (q.isEmpty()
                    || m.getNama().toLowerCase().contains(q)
                    || s.getNama().toLowerCase().contains(q)
                    || namaKategori(m.getKategoriId()).toLowerCase().contains(q)) {
                res.add(m);
            }
        }
        return res;
    }

    @Override
    public MenuItem findMenuById(int menuId) {
        for (MenuItem m : menus) {
            if (m.getId() == menuId) {
                return m;
            }
        }
        return null;
    }

    @Override
    public MenuItem saveMenu(MenuItem menu) {
        menu.setId(nextMenuId++);
        menus.add(menu);
        return menu;
    }

    @Override
    public void updateMenu(MenuItem menu) {
        MenuItem existing = findMenuById(menu.getId());
        if (existing != null) {
            existing.setKategoriId(menu.getKategoriId());
            existing.setNama(menu.getNama());
            existing.setHarga(menu.getHarga());
            existing.setStok(menu.getStok());
            existing.setTersedia(menu.isTersedia());
            existing.setFotoPath(menu.getFotoPath());
        }
    }

    @Override
    public void deleteMenu(int menuId) {
        menus.removeIf(m -> m.getId() == menuId);
    }

    @Override
    public void adjustStok(int menuId, int delta) {
        MenuItem m = findMenuById(menuId);
        if (m != null) {
            m.setStok(m.getStok() + delta);
        }
    }
}
