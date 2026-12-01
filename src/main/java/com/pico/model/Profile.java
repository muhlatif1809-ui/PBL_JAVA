package com.pico.model;

/**
 * Entitas profil pengguna (pelanggan atau penjual).
 * Model murni tanpa ketergantungan ke database maupun UI (SRP).
 */
public class Profile {

    private int id;
    private String nama;
    private String username;
    private String email;
    private String noHp;
    private String nim;
    private String role;        // "pelanggan" atau "penjual"
    private String statusAkun;  // "polinema" atau "umum"
    private String ktmFile;
    private String password;
    private Integer standId;    // terisi jika role == "penjual"

    public Profile() {
    }

    public Profile(int id, String nama, String username, String email, String noHp, String nim,
                   String role, String statusAkun, String ktmFile, String password, Integer standId) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.email = email;
        this.noHp = noHp;
        this.nim = nim;
        this.role = role;
        this.statusAkun = statusAkun;
        this.ktmFile = ktmFile;
        this.password = password;
        this.standId = standId;
    }

    public boolean isPenjual() {
        return "penjual".equalsIgnoreCase(role);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public void setStatusAkun(String statusAkun) {
        this.statusAkun = statusAkun;
    }

    public String getKtmFile() {
        return ktmFile;
    }

    public void setKtmFile(String ktmFile) {
        this.ktmFile = ktmFile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getStandId() {
        return standId;
    }

    public void setStandId(Integer standId) {
        this.standId = standId;
    }
}
