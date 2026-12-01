package com.pico.repository.impl;

import com.pico.config.DatabaseConfig;
import com.pico.model.Stand;
import com.pico.repository.StandRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk StandRepository (mode database PostgreSQL).
 */
public class JdbcStandRepository implements StandRepository {

    private final DatabaseConfig config;

    public JdbcStandRepository(DatabaseConfig config) {
        this.config = config;
    }

    private Stand map(ResultSet rs) throws SQLException {
        return new Stand(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getInt("no_kios"),
                rs.getString("lokasi"),
                rs.getBoolean("buka"),
                rs.getString("qris_info"));
    }

    @Override
    public Stand findById(int standId) {
        String sql = "SELECT * FROM stands WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, standId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findById stand: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Stand> findAll() {
        List<Stand> res = new ArrayList<>();
        String sql = "SELECT * FROM stands ORDER BY id";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                res.add(map(rs));
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findAll stand: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateBuka(int standId, boolean buka) {
        String sql = "UPDATE stands SET buka = ? WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, buka);
            ps.setInt(2, standId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui status stand: " + e.getMessage(), e);
        }
    }
}
