package com.pico.repository.impl;

import com.pico.model.Profile;
import com.pico.repository.ProfileRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory untuk ProfileRepository (dipakai saat mode tanpa database).
 */
public class InMemoryProfileRepository implements ProfileRepository {

    private final List<Profile> profiles = new ArrayList<>();
    private int nextId = 1;

    public InMemoryProfileRepository() {
        seed();
    }

    private void seed() {
        profiles.add(new Profile(nextId++, "Bu Sari", "penjual1", "sari@pico.id", "081234567801", "",
                "penjual", "umum", "", "123456", 1));
        profiles.add(new Profile(nextId++, "Mas Budi", "penjual2", "budi@pico.id", "081234567802", "",
                "penjual", "umum", "", "123456", 2));
        profiles.add(new Profile(nextId++, "Andi Pratama", "pelanggan1", "andi@polinema.ac.id", "081234567890",
                "244107020001", "pelanggan", "polinema", "ktm_andi.jpg", "123456", null));
    }

    private boolean matchKey(Profile p, String key) {
        return p.getUsername().equalsIgnoreCase(key)
                || p.getEmail().equalsIgnoreCase(key)
                || (!p.getNim().isEmpty() && p.getNim().equalsIgnoreCase(key));
    }

    @Override
    public Profile findById(int id) {
        for (Profile p : profiles) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    @Override
    public Profile findByUsernameOrEmailOrNim(String key, String role) {
        String k = key == null ? "" : key.trim().toLowerCase();
        for (Profile p : profiles) {
            if (p.getRole().equalsIgnoreCase(role) && matchKey(p, k)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public Profile findByCredentials(String key, String password, String role) {
        String k = key == null ? "" : key.trim().toLowerCase();
        for (Profile p : profiles) {
            if (p.getRole().equalsIgnoreCase(role) && matchKey(p, k) && p.getPassword().equals(password)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public Profile findByKeyAndNoHp(String key, String noHp, String role) {
        String k = key == null ? "" : key.trim().toLowerCase();
        String hp = noHp == null ? "" : noHp.trim();
        for (Profile p : profiles) {
            if (p.getRole().equalsIgnoreCase(role) && matchKey(p, k) && p.getNoHp().equals(hp)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public boolean existsByUsername(String username) {
        for (Profile p : profiles) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        for (Profile p : profiles) {
            if (p.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            return false;
        }
        for (Profile p : profiles) {
            if (p.getNim() != null && !p.getNim().isEmpty() && p.getNim().equalsIgnoreCase(nim.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Profile> findAll() {
        return new ArrayList<>(profiles);
    }

    @Override
    public Profile save(Profile profile) {
        profile.setId(nextId++);
        profiles.add(profile);
        return profile;
    }

    @Override
    public void update(Profile profile) {
        Profile existing = findById(profile.getId());
        if (existing != null) {
            existing.setNama(profile.getNama());
            existing.setUsername(profile.getUsername());
            existing.setEmail(profile.getEmail());
            existing.setNoHp(profile.getNoHp());
            existing.setNim(profile.getNim());
            existing.setRole(profile.getRole());
            existing.setStatusAkun(profile.getStatusAkun());
            existing.setKtmFile(profile.getKtmFile());
            existing.setPassword(profile.getPassword());
            existing.setStandId(profile.getStandId());
        }
    }
}
