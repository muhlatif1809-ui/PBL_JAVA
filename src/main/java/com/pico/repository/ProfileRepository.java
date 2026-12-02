package com.pico.repository;

import com.pico.model.Profile;

import java.util.List;

/**
 * Kontrak akses data profil (interface segregation: hanya operasi profil).
 */
public interface ProfileRepository {

    Profile findById(int id);

    /** Mencari profil berdasarkan username, email, atau NIM (case-insensitive). */
    Profile findByUsernameOrEmailOrNim(String key, String role);

    /** Mencari profil dengan kredensial lengkap (untuk login). */
    Profile findByCredentials(String key, String password, String role);

    /** Mencari profil untuk reset password (cocokkan key + no hp). */
    Profile findByKeyAndNoHp(String key, String noHp, String role);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByNim(String nim);

    List<Profile> findAll();

    /** Menyimpan profil baru; mengembalikan profil dengan id yang sudah terisi. */
    Profile save(Profile profile);

    void update(Profile profile);
}
