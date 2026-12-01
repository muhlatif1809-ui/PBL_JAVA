package com.pico.repository;

import com.pico.model.Stand;

import java.util.List;

/**
 * Kontrak akses data stand dan status buka/tutupnya.
 */
public interface StandRepository {

    Stand findById(int standId);

    List<Stand> findAll();

    void updateBuka(int standId, boolean buka);
}
