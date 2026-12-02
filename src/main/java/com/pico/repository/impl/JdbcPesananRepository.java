package com.pico.repository.impl;

import com.pico.config.DatabaseConfig;
import com.pico.model.CartItem;
import com.pico.model.Pesanan;
import com.pico.repository.PesananRepository;
import com.pico.status.StatusPesanan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi JDBC untuk PesananRepository (mode database PostgreSQL).
 * Satu pesanan + itemnya disimpan dalam transaksi agar konsisten.
 */
public class JdbcPesananRepository implements PesananRepository {

    private final DatabaseConfig config;

    public JdbcPesananRepository(DatabaseConfig config) {
        this.config = config;
    }

    @Override
    public Pesanan findById(int pesananId) {
        String sql = "SELECT * FROM pesanan WHERE id = ?";
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pesananId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Pesanan p = map(rs);
                p.setItems(loadItems(c, pesananId));
                return p;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal findById pesanan: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pesanan> findByPelanggan(int pelangganId) {
        String sql = "SELECT * FROM pesanan WHERE pelanggan_id = ? ORDER BY id DESC";
        return queryList(sql, ps -> ps.setInt(1, pelangganId));
    }

    @Override
    public List<Pesanan> findByStand(int standId, String filterStatus) {
        boolean semua = filterStatus == null || "semua".equals(filterStatus);
        String sql = "SELECT * FROM pesanan WHERE stand_id = ? AND status <> 'belum_bayar'"
                + (semua ? "" : " AND status = ?::status_pesanan_type")
                + " ORDER BY id DESC";
        return queryList(sql, ps -> {
            ps.setInt(1, standId);
            if (!semua) {
                ps.setString(2, filterStatus);
            }
        });
    }

    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private List<Pesanan> queryList(String sql, Binder binder) {
        List<Pesanan> res = new ArrayList<>();
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<Pesanan> temp = new ArrayList<>();
                while (rs.next()) {
                    temp.add(map(rs));
                }
                for (Pesanan p : temp) {
                    p.setItems(loadItems(c, p.getId()));
                    res.add(p);
                }
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memuat daftar pesanan: " + e.getMessage(), e);
        }
    }

    private List<CartItem> loadItems(Connection c, int pesananId) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT * FROM pesanan_item WHERE pesanan_id = ? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pesananId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItem(
                            rs.getInt("menu_id"),
                            rs.getInt("stand_id"),
                            rs.getString("nama_menu"),
                            rs.getInt("harga"),
                            rs.getInt("qty"),
                            rs.getString("catatan")));
                }
            }
        }
        return items;
    }

    private Pesanan map(ResultSet rs) throws SQLException {
        Pesanan p = new Pesanan();
        p.setId(rs.getInt("id"));
        p.setKode(rs.getString("kode"));
        p.setPelangganId(rs.getInt("pelanggan_id"));
        p.setStandId(rs.getInt("stand_id"));
        p.setLayanan(rs.getString("layanan"));
        p.setTotal(rs.getInt("total"));
        p.setStatus(rs.getString("status"));
        p.setBuktiPath(rs.getString("bukti_path"));
        p.setWaktu(rs.getString("waktu"));
        return p;
    }

    @Override
    public Pesanan save(Pesanan pesanan) {
        String sqlPesanan = "INSERT INTO pesanan (kode, pelanggan_id, stand_id, layanan, total, status, "
                + "bukti_path, waktu) VALUES (?,?,?,?::layanan_type,?,?::status_pesanan_type,?,?)";
        String sqlItem = "INSERT INTO pesanan_item (pesanan_id, menu_id, stand_id, nama_menu, harga, qty, catatan) "
                + "VALUES (?,?,?,?,?,?,?)";
        Connection c = null;
        try {
            c = config.getConnection();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlPesanan, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, pesanan.getKode());
                ps.setInt(2, pesanan.getPelangganId());
                ps.setInt(3, pesanan.getStandId());
                ps.setString(4, pesanan.getLayanan());
                ps.setInt(5, pesanan.getTotal());
                ps.setString(6, pesanan.getStatus());
                ps.setString(7, pesanan.getBuktiPath() == null ? "" : pesanan.getBuktiPath());
                ps.setString(8, pesanan.getWaktu());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pesanan.setId(keys.getInt(1));
                    }
                }
            }
            if (pesanan.getKode() == null || pesanan.getKode().isEmpty()) {
                pesanan.setKode(String.format("PICO-%04d", pesanan.getId()));
                try (PreparedStatement psKode = c.prepareStatement("UPDATE pesanan SET kode = ? WHERE id = ?")) {
                    psKode.setString(1, pesanan.getKode());
                    psKode.setInt(2, pesanan.getId());
                    psKode.executeUpdate();
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlItem)) {
                for (CartItem ci : pesanan.getItems()) {
                    ps.setInt(1, pesanan.getId());
                    ps.setInt(2, ci.getMenuId());
                    ps.setInt(3, ci.getStandId());
                    ps.setString(4, ci.getNamaMenu());
                    ps.setInt(5, ci.getHarga());
                    ps.setInt(6, ci.getQty());
                    ps.setString(7, ci.getCatatan());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
            return pesanan;
        } catch (SQLException e) {
            rollback(c);
            throw new RuntimeException("Gagal menyimpan pesanan: " + e.getMessage(), e);
        } finally {
            close(c);
        }
    }

    @Override
    public void updateStatusDanBukti(int pesananId, String status, String buktiPath) {
        StringBuilder sql = new StringBuilder("UPDATE pesanan SET ");
        List<Object> params = new ArrayList<>();
        if (status != null) {
            sql.append("status = ?::status_pesanan_type");
            params.add(status);
        }
        if (buktiPath != null) {
            if (!params.isEmpty()) {
                sql.append(", ");
            }
            sql.append("bukti_path = ?");
            params.add(buktiPath);
        }
        if (params.isEmpty()) {
            return;
        }
        sql.append(" WHERE id = ?");
        params.add(pesananId);
        try (Connection c = config.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object v = params.get(i);
                if (v instanceof Integer) {
                    ps.setInt(i + 1, (Integer) v);
                } else {
                    ps.setString(i + 1, (String) v);
                }
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui pesanan: " + e.getMessage(), e);
        }
    }

    private void rollback(Connection c) {
        if (c != null) {
            try {
                c.rollback();
            } catch (SQLException ignored) {
                // abaikan
            }
        }
    }

    private void close(Connection c) {
        if (c != null) {
            try {
                c.setAutoCommit(true);
                c.close();
            } catch (SQLException ignored) {
                // abaikan
            }
        }
    }
}
