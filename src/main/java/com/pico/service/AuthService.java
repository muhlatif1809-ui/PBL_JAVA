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

    // Regex validasi input:
    // - EMAIL_PATTERN : wajib ada teks + '@' + domain + '.' + ekstensi min. 2 huruf
    // (.com, .ac.id, dll)
    // - PHONE_PATTERN : standar nomor HP Indonesia -> diawali '+628' diikuti 8–12
    // digit angka
    // - NIM_PATTERN : wajib murni angka 12 digit
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+628\\d{8,12}$");
    private static final Pattern NIM_PATTERN = Pattern.compile("^\\d{12}$"); // nanti tamah

    private final ProfileRepository profileRepository;
    private final DataChangeNotifier notifier;

    public AuthService(ProfileRepository profileRepository, DataChangeNotifier notifier) {
        this.profileRepository = profileRepository;
        this.notifier = notifier;
    }

    /** Memeriksa apakah format alamat email valid (memiliki @ dan domain). */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Menormalkan input nomor HP (08xxx, 8xxx, 628xxx, +628xxx, atau +6208xxx)
     * menjadi format standar Indonesia (+62...).
     */
    public static String normalizeIndonesianPhone(String rawPhone) {
        if (rawPhone == null) {
            return "";
        }
        String digits = rawPhone.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return "";
        }
        if (digits.startsWith("62")) {
            digits = digits.substring(2);
        }
        while (digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        return digits.isEmpty() ? "" : "+62" + digits;
    }

    /**
     * Mengubah format +628xxx menjadi 08xxx untuk kompatibilitas akun lama di
     * database.
     */
    public static String toLocalPhone(String normalizedPhone) {
        if (normalizedPhone != null && normalizedPhone.startsWith("+62")) {
            return "0" + normalizedPhone.substring(3);
        }
        return normalizedPhone == null ? "" : normalizedPhone;
    }

    /**
     * Memeriksa apakah nomor handphone memenuhi standar Indonesia (+628 diikuti
     * 8–12 digit).
     */
    public static boolean isValidPhone(String noHp) {
        String normalized = normalizeIndonesianPhone(noHp);
        return PHONE_PATTERN.matcher(normalized).matches();
    }

    /** Memeriksa apakah NIM hanya berisi angka 12 digit. */
    public static boolean isValidNim(String nim) {
        return nim != null && NIM_PATTERN.matcher(nim.trim()).matches();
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
            if (!isValidNim(nimClean)) {
                return "Format NIM tidak valid (hanya angka, 12 digit).";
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

        String hpNormalized = normalizeIndonesianPhone(hpClean);
        if (!isValidPhone(hpNormalized)) {
            if (!hpNormalized.startsWith("+628")) {
                return "Nomor handphone Indonesia wajib diawali angka 8 setelah +62 (contoh: +6281234567890).";
            }
            return "Panjang nomor handphone tidak valid (9–13 digit setelah +62).";
        }
        if (!isValidEmail(emailClean)) {
            return "Format email tidak valid (contoh: nama@gmail.com).";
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

        Profile p = new Profile(0, namaClean, userClean, emailClean, hpNormalized, nimClean,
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
        String hpNormalized = normalizeIndonesianPhone(hpClean);
        if (!isValidPhone(hpNormalized)) {
            return "Nomor HP terdaftar wajib format Indonesia (+628 diikuti 8–12 digit).";
        }
        if (passwordBaru == null || passwordBaru.length() < 6) {
            return "Password baru minimal 6 karakter.";
        }
        if (!passwordBaru.equals(konfirmasi)) {
            return "Konfirmasi password tidak cocok.";
        }
        Profile p = profileRepository.findByKeyAndNoHp(keyClean, hpNormalized, role);
        if (p == null) {
            // Kompatibilitas mundur untuk akun dummy lama yang masih tersimpan dengan awalan 08...
            p = profileRepository.findByKeyAndNoHp(keyClean, toLocalPhone(hpNormalized), role);
        }
        if (p == null) {
            return "Akun dengan username/email/NIM dan No. HP tersebut tidak ditemukan.";
        }
        p.setPassword(passwordBaru);
        profileRepository.update(p);
        return null;
    }
}
