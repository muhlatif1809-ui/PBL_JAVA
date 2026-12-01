package com.pico.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Konfigurasi koneksi database PostgreSQL (db_pico).
 * Detail kredensial dipusatkan di sini (Single Responsibility).
 *
 * CATATAN: samakan nilai di bawah dengan instalasi PostgreSQL lokal.
 */
public final class DatabaseConfig {

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig() {
        this(System.getenv().getOrDefault("PICO_DB_URL", "jdbc:postgresql://localhost:5432/db_pico"),
                System.getenv().getOrDefault("PICO_DB_USER", "postgres"),
                System.getenv("PICO_DB_PASSWORD"));
    }

    public DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        if (password == null || password.isEmpty()) {
            throw new SQLException(
                    "Password database belum diatur. Set environment variable PICO_DB_PASSWORD "
                            + "sebelum menjalankan mode database.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }
}
