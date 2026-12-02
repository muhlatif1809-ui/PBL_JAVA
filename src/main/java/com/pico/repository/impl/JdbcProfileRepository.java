package com.pico.repository.impl;

import com.pico.config.DatabaseConfig;
import com.pico.model.Profile;
import com.pico.repository.ProfileRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk ProfileRepository (mode database PostgreSQL).
 *
 * Belum diaktifkan secara default; pilih di Main.denganDatabase() ketika
 * database db_pico sudah siap.
 */
public class JdbcProfileRepository implements ProfileRepository {

    private final DatabaseConfig config;

    public JdbcProfileRepository(DatabaseConfig config) {
        this.config = config;
    }

    private Profile map(ResultSet rs) throws SQLException {
        int standId = rs.getInt("stand_id");
        Integer stand = rs.wasNull() ? null : standId;
        return new Profile(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("nim"),
                rs.getString("role"),
                rs.getString("status_akun"),
                rs.getString("ktm_file"),
                rs.getString("password"),
                stand);
    }

    @Override
    public Profile findById(int id) {
        String sql = "SELECT * FROM profiles WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findById profil: " + e.getMessage(), e);
        }
    }

    @Override
    public Profile findByUsernameOrEmailOrNim(String key, String role) {
        String sql = "SELECT * FROM profiles WHERE LOWER(role::text) = LOWER(?) AND "
                + "(LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) OR (nim <> '' AND LOWER(nim) = LOWER(?)))";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari profil: " + e.getMessage(), e);
        }
    }

    @Override
    public Profile findByCredentials(String key, String password, String role) {
        String sql = "SELECT * FROM profiles WHERE LOWER(role::text) = LOWER(?) AND password = ? AND "
                + "(LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) OR (nim <> '' AND LOWER(nim) = LOWER(?)))";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setString(2, password);
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal login profil: " + e.getMessage(), e);
        }
    }

    @Override
    public Profile findByKeyAndNoHp(String key, String noHp, String role) {
        String sql = "SELECT * FROM profiles WHERE LOWER(role::text) = LOWER(?) AND no_hp = ? AND "
                + "(LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) OR (nim <> '' AND LOWER(nim) = LOWER(?)))";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, role);
            ps.setString(2, noHp);
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari profil reset: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists("username", username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists("email", email);
    }

    @Override
    public boolean existsByNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM profiles WHERE nim <> '' AND LOWER(nim) = LOWER(?) LIMIT 1";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal cek keberadaan NIM: " + e.getMessage(), e);
        }
    }

    private boolean exists(String column, String value) {
        String sql = "SELECT 1 FROM profiles WHERE LOWER(" + column + ") = LOWER(?) LIMIT 1";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal cek keberadaan profil: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Profile> findAll() {
        List<Profile> res = new ArrayList<>();
        String sql = "SELECT * FROM profiles ORDER BY id";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                res.add(map(rs));
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findAll profil: " + e.getMessage(), e);
        }
    }

    @Override
    public Profile save(Profile profile) {
        String sql = "INSERT INTO profiles (nama, username, email, no_hp, nim, role, status_akun, "
                + "ktm_file, password, stand_id) VALUES (?,?,?,?,?,?::role_type,?::status_akun_type,?,?,?)";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindProfile(ps, profile);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    profile.setId(keys.getInt(1));
                }
            }
            return profile;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan profil: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Profile profile) {
        String sql = "UPDATE profiles SET nama=?, username=?, email=?, no_hp=?, nim=?, role=?::role_type, "
                + "status_akun=?::status_akun_type, ktm_file=?, password=?, stand_id=? WHERE id=?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindProfile(ps, profile);
            ps.setInt(11, profile.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui profil: " + e.getMessage(), e);
        }
    }

    private void bindProfile(PreparedStatement ps, Profile p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getUsername());
        ps.setString(3, p.getEmail());
        ps.setString(4, p.getNoHp());
        ps.setString(5, p.getNim() == null ? "" : p.getNim());
        ps.setString(6, p.getRole());
        ps.setString(7, p.getStatusAkun());
        ps.setString(8, p.getKtmFile() == null ? "" : p.getKtmFile());
        ps.setString(9, p.getPassword());
        if (p.getStandId() == null) {
            ps.setNull(10, java.sql.Types.INTEGER);
        } else {
            ps.setInt(10, p.getStandId());
        }
    }
}
