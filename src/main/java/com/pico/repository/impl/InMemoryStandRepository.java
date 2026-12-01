package com.pico.repository.impl;

import com.pico.model.Stand;
import com.pico.repository.StandRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi in-memory untuk StandRepository (dipakai saat mode tanpa database).
 */
public class InMemoryStandRepository implements StandRepository {

    private final List<Stand> stands = new ArrayList<>();

    public InMemoryStandRepository() {
        seed();
    }

    private void seed() {
        stands.add(new Stand(1, "Warung Bu Sari", 1, "Kantin Barat", true,
                "QRIS PICO - WARUNG BU SARI (NMID: ID10260001)"));
        stands.add(new Stand(2, "Kedai Mie & Kopi Mas Budi", 2, "Kantin Timur", true,
                "QRIS PICO - KEDAI MAS BUDI (NMID: ID10260002)"));
    }

    @Override
    public Stand findById(int standId) {
        for (Stand s : stands) {
            if (s.getId() == standId) {
                return s;
            }
        }
        return null;
    }

    @Override
    public List<Stand> findAll() {
        return new ArrayList<>(stands);
    }

    @Override
    public void updateBuka(int standId, boolean buka) {
        Stand s = findById(standId);
        if (s != null) {
            s.setBuka(buka);
        }
    }
}
