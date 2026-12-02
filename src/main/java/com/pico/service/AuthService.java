package com.pico.service;

import com.pico.model.Profile;
import com.pico.repository.ProfileRepository;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Logika bisnis autentikasi: login, pendaftaran pelanggan, reset password.
 * Bergantung pada interface ProfileRepository (Dependency Inversion).
 */
public class AuthService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10,15}$");
    private static final Pattern NIM_PATTERN   = Pattern.compile("^\\d{8,15}$");

    private final ProfileRepository profileRepository;
    private final DataChangeNotifier notifier;

    public AuthService(ProfileRepository profileRepository, DataChangeNotifier notifier) {
        this.profileRepository = profileRepository;
        this.notifier = notifier;
    }

    /** Memeriksa apakah nama/path berkas memiliki ekstensi gambar yang didukung. */
    public static boolean isImageFileName(String fileName) {
        if (fileName == null) {
            return false;
        }
        String clean = fileName.trim().toLowerCase(Locale.ROOT);
        int dot = clean.lastIndexOf('.');
        if (dot <= 0 || dot == clean.length() - 1) {
            return false;
        }
        String ext = clean.substring(dot + 1);
        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext);
    }

    /** Mengembalikan profil bila kredensial cocok, atau null bila gagal. */
    public Profile login(String userOrEmail, String password, String role) {
        String key = userOrEmail == null ? "" : userOrEmail.trim();
        if (key.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        return profileRepository.findByCredentials(key, password, role);
    }

    public Profile getProfileById(int id) {
        return profileRepository.findById(id);
    }

    /** Overload kompatibilitas tanpa parameter NIM eksplisit. */
    public String daftarPelanggan(String statusAkun, String ktmFile, String nama, String username,
                                  String noHp, String email, String password, String konfirmasi) {
        return daftarPelanggan(statusAkun, "", ktmFile, nama, username, noHp, email, password, konfirmasi);
    }

    /**
     * Mendaftarkan pelanggan baru dengan validasi format input lengkap.
     * Mengembalikan null bila berhasil, atau pesan kesalahan validasi.
     */
    public String daftarPelanggan(String statusAkun, String nim, String ktmFile, String nama,
                                  String username, String noHp, String email,
                                  String password, String konfirmasi) {
        String namaClean = nama == null ? "" : nama.trim();
        String userClean = username == null ? "" : username.trim();
        String hpClean = noHp == null ? "" : noHp.trim();
        String emailClean = email == null ? "" : email.trim();
        String nimClean = nim == null ? "" : nim.trim();
        String ktmClean = ktmFile == null ? "" : ktmFile.trim();
        boolean isPolinema = "polinema".equalsIgnoreCase(statusAkun);

        if (namaClean.isEmpty() || userClean.isEmpty() || hpClean.isEmpty() || emailClean.isEmpty()) {
            return "Semua field wajib diisi.";
        }
        if (isPolinema) {
            if (nimClean.isEmpty()) {
                return "Mahasiswa Polinema wajib mengisi NIM.";
            }
            if (!NIM_PATTERN.matcher(nimClean).matches()) {
                return "Format NIM tidak valid (hanya angka, 8–15 digit).";
            }
            if (ktmClean.isEmpty()) {
                return "Mahasiswa Polinema wajib melampirkan foto KTM.";
            }
            if (!isImageFileName(ktmClean)) {
                return "Foto KTM wajib berformat gambar (.jpg, .jpeg, .png, atau .webp).";
            }
        } else {
            nimClean = "";
            ktmClean = "";
        }

        if (!PHONE_PATTERN.matcher(hpClean).matches()) {
            return "Nomor handphone hanya boleh berisi angka (10–15 digit).";
        }
        if (!EMAIL_PATTERN.matcher(emailClean).matches()) {
            return "Format email tidak valid (contoh: nama@student.polinema.ac.id).";
        }
        if (password == null || password.length() < 6) {
            return "Password minimal 6 karakter.";
        }
        if (!password.equals(konfirmasi)) {
            return "Konfirmasi password tidak cocok.";
        }
        if (profileRepository.existsByUsername(userClean)) {
            return "Username sudah terdaftar.";
        }
        if (profileRepository.existsByEmail(emailClean)) {
            return "Email sudah terdaftar.";
        }
        if (isPolinema && profileRepository.existsByNim(nimClean)) {
            return "NIM sudah terdaftar.";
        }

        Profile p = new Profile(0, namaClean, userClean, emailClean, hpClean, nimClean,
                "pelanggan", isPolinema ? "polinema" : "umum", ktmClean, password, null);
        profileRepository.save(p);
        notifier.notifyChange();
        return null;
    }

    /**
     * Reset password pelanggan/penjual.
     * Mengembalikan null bila berhasil, atau pesan kesalahan.
     */
    public String resetPassword(String userOrEmail, String noHp, String passwordBaru,
                                String konfirmasi, String role) {
        String keyClean = userOrEmail == null ? "" : userOrEmail.trim();
        String hpClean = noHp == null ? "" : noHp.trim();
        if (keyClean.isEmpty() || hpClean.isEmpty()) {
            return "Username/email/NIM dan No. HP wajib diisi.";
        }
        if (!PHONE_PATTERN.matcher(hpClean).matches()) {
            return "Nomor HP terdaftar hanya boleh berisi angka (10–15 digit).";
        }
        if (passwordBaru == null || passwordBaru.length() < 6) {
            return "Password baru minimal 6 karakter.";
        }
        if (!passwordBaru.equals(konfirmasi)) {
            return "Konfirmasi password tidak cocok.";
        }
        Profile p = profileRepository.findByKeyAndNoHp(keyClean, hpClean, role);
        if (p == null) {
            return "Akun dengan username/email/NIM dan No. HP tersebut tidak ditemukan.";
        }
        p.setPassword(passwordBaru);
        profileRepository.update(p);
        return null;
    }
}
