package com.pico.repository.impl;

import com.pico.config.DatabaseConfig;
import com.pico.model.Kategori;
import com.pico.model.MenuItem;
import com.pico.repository.MenuRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk MenuRepository (mode database PostgreSQL).
 */
public class JdbcMenuRepository implements MenuRepository {

    private final DatabaseConfig config;

    public JdbcMenuRepository(DatabaseConfig config) {
        this.config = config;
    }

    private MenuItem map(ResultSet rs) throws SQLException {
        return new MenuItem(
                rs.getInt("id"),
                rs.getInt("stand_id"),
                rs.getInt("kategori_id"),
                rs.getString("nama"),
                rs.getInt("harga"),
                rs.getInt("stok"),
                rs.getBoolean("tersedia"),
                rs.getString("foto_path"));
    }

    @Override
    public List<Kategori> findAllKategori() {
        List<Kategori> res = new ArrayList<>();
        String sql = "SELECT * FROM kategori ORDER BY id";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                res.add(new Kategori(rs.getInt("id"), rs.getString("nama")));
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat kategori: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MenuItem> findByStand(int standId) {
        List<MenuItem> res = new ArrayList<>();
        String sql = "SELECT * FROM menu WHERE stand_id = ? ORDER BY id";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, standId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(map(rs));
                }
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat menu stand: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MenuItem> findAvailableForCustomer(String keyword) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        String sql = "SELECT m.* FROM menu m JOIN stands s ON s.id = m.stand_id "
                + "JOIN kategori k ON k.id = m.kategori_id "
                + "WHERE s.buka = TRUE AND m.tersedia = TRUE AND m.stok > 0 "
                + "AND (LOWER(m.nama) LIKE ? OR LOWER(s.nama) LIKE ? OR LOWER(k.nama) LIKE ?) "
                + "ORDER BY m.id";
        List<MenuItem> res = new ArrayList<>();
        String like = "%" + q + "%";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(map(rs));
                }
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat menu pelanggan: " + e.getMessage(), e);
        }
    }

    @Override
    public MenuItem findMenuById(int menuId) {
        String sql = "SELECT * FROM menu WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findMenuById: " + e.getMessage(), e);
        }
    }

    @Override
    public MenuItem saveMenu(MenuItem menu) {
        String sql = "INSERT INTO menu (stand_id, kategori_id, nama, harga, stok, tersedia, foto_path) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, menu.getStandId());
            ps.setInt(2, menu.getKategoriId());
            ps.setString(3, menu.getNama());
            ps.setInt(4, menu.getHarga());
            ps.setInt(5, menu.getStok());
            ps.setBoolean(6, menu.isTersedia());
            ps.setString(7, menu.getFotoPath() == null ? "" : menu.getFotoPath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    menu.setId(keys.getInt(1));
                }
            }
            return menu;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void updateMenu(MenuItem menu) {
        String sql = "UPDATE menu SET kategori_id=?, nama=?, harga=?, stok=?, tersedia=?, foto_path=? WHERE id=?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, menu.getKategoriId());
            ps.setString(2, menu.getNama());
            ps.setInt(3, menu.getHarga());
            ps.setInt(4, menu.getStok());
            ps.setBoolean(5, menu.isTersedia());
            ps.setString(6, menu.getFotoPath() == null ? "" : menu.getFotoPath());
            ps.setInt(7, menu.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteMenu(int menuId) {
        String sql = "DELETE FROM menu WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, menuId);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalStateException(
                        "Menu tidak dapat dihapus karena sudah tercatat pada riwayat pesanan.\n"
                                + "Silakan gunakan tombol 'Toggle Tersedia' untuk menonaktifkan menu.");
            }
            throw new RuntimeException("Gagal menghapus menu: " + e.getMessage(), e);
        }
    }

    @Override
    public void adjustStok(int menuId, int delta) {
        String sql = "UPDATE menu SET stok = stok + ? WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, menuId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyesuaikan stok: " + e.getMessage(), e);
        }
    }
}
