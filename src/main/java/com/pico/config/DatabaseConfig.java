package com.pico.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Konfigurasi koneksi database PostgreSQL (db_pico).
 * Detail kredensial dipusatkan di sini (Single Responsibility).
 *
 * Urutan pembacaan konfigurasi:
 * 1. Environment variable: PICO_DB_URL, PICO_DB_USER, PICO_DB_PASSWORD
 * 2. File lokal "db.properties" di root project: db.url, db.user, db.password
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/db_pico";
    private static final String DEFAULT_USER = "postgres";
    private static final String PROPERTIES_FILE = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig() {
        Properties props = loadLocalProperties();
        this.url = resolveValue("PICO_DB_URL", props, "db.url", DEFAULT_URL);
        this.user = resolveValue("PICO_DB_USER", props, "db.user", DEFAULT_USER);
        this.password = resolveValue("PICO_DB_PASSWORD", props, "db.password", null);
    }

    public DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        if (password == null || password.isEmpty() || "(isi disini)".equalsIgnoreCase(password.trim())) {
            throw new SQLException(
                    "Password PostgreSQL belum diisi.\n"
                            + "Silakan buka file 'db.properties' lalu isi baris db.password=... sesuai password pgAdmin,\n"
                            + "atau set environment variable PICO_DB_PASSWORD.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        Path path = Path.of(PROPERTIES_FILE);
        if (Files.isRegularFile(path)) {
            try (FileInputStream fis = new FileInputStream(path.toFile())) {
                props.load(fis);
            } catch (IOException ignored) {
                // Abaikan bila gagal dibaca; fallback ke environment variable / default
            }
        }
        return props;
    }

    private static String resolveValue(String envKey, Properties props, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String propVal = props.getProperty(propKey);
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        return fallback;
    }
}
