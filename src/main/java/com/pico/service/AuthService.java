package com.pico.service;

import com.pico.model.Profile;
import com.pico.repository.ProfileRepository;

/**
 * Logika bisnis autentikasi: login, pendaftaran pelanggan, reset password.
 * Bergantung pada interface ProfileRepository (Dependency Inversion).
 */
public class AuthService {

    private final ProfileRepository profileRepository;
    private final DataChangeNotifier notifier;

    public AuthService(ProfileRepository profileRepository, DataChangeNotifier notifier) {
        this.profileRepository = profileRepository;
        this.notifier = notifier;
    }

    /** Mengembalikan profil bila kredensial cocok, atau null bila gagal. */
    public Profile login(String userOrEmail, String password, String role) {
        String key = userOrEmail == null ? "" : userOrEmail.trim();
        return profileRepository.findByCredentials(key, password, role);
    }

    public Profile getProfileById(int id) {
        return profileRepository.findById(id);
    }

    /**
     * Mendaftarkan pelanggan baru.
     * Mengembalikan null bila berhasil, atau pesan kesalahan validasi.
     */
    public String daftarPelanggan(String statusAkun, String ktmFile, String nama, String username,
                                  String noHp, String email, String password, String konfirmasi) {
        if (nama.trim().isEmpty() || username.trim().isEmpty()
                || noHp.trim().isEmpty() || email.trim().isEmpty()) {
            return "Semua field wajib diisi.";
        }
        if ("polinema".equals(statusAkun) && (ktmFile == null || ktmFile.trim().isEmpty())) {
            return "Pelanggan Polinema wajib melampirkan file KTM.";
        }
        if (password.length() < 6) {
            return "Password minimal 6 karakter.";
        }
        if (!password.equals(konfirmasi)) {
            return "Konfirmasi password tidak cocok.";
        }
        if (profileRepository.existsByUsername(username.trim())) {
            return "Username sudah terdaftar.";
        }
        if (profileRepository.existsByEmail(email.trim())) {
            return "Email sudah terdaftar.";
        }
        Profile p = new Profile(0, nama.trim(), username.trim(), email.trim(), noHp.trim(), "",
                "pelanggan", statusAkun, ktmFile == null ? "" : ktmFile.trim(), password, null);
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
        if (passwordBaru.length() < 6) {
            return "Password baru minimal 6 karakter.";
        }
        if (!passwordBaru.equals(konfirmasi)) {
            return "Konfirmasi password tidak cocok.";
        }
        Profile p = profileRepository.findByKeyAndNoHp(userOrEmail.trim(), noHp.trim(), role);
        if (p == null) {
            return "Akun dengan username/email dan No. HP tersebut tidak ditemukan.";
        }
        p.setPassword(passwordBaru);
        profileRepository.update(p);
        return null;
    }
}
