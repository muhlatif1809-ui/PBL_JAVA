package com.pico.status;

/**
 * Enum status pesanan beserta aturan transisinya.
 * Menggantikan kumpulan switch pada kode lama sehingga penambahan status
 * baru cukup dilakukan di satu tempat (Open/Closed Principle).
 *
 * Alur normal: BELUM_BAYAR -> MENUNGGU -> DIPROSES -> SIAP -> SELESAI
 * Batal dapat terjadi pada status apa pun kecuali SELESAI/BATAL.
 */
public enum StatusPesanan {

    BELUM_BAYAR("belum_bayar", "Belum Bayar (QRIS)"),
    MENUNGGU("menunggu", "Menunggu Konfirmasi"),
    DIPROSES("diproses", "Sedang Diproses"),
    SIAP("siap", "Siap Diambil"),
    SELESAI("selesai", "Selesai"),
    BATAL("batal", "Dibatalkan");

    private final String kode;
    private final String label;

    StatusPesanan(String kode, String label) {
        this.kode = kode;
        this.label = label;
    }

    public String getKode() {
        return kode;
    }

    public String getLabel() {
        return label;
    }

    /** Mencari enum dari kode teks; mengembalikan BELUM_BAYAR bila tidak dikenal. */
    public static StatusPesanan fromKode(String kode) {
        if (kode != null) {
            for (StatusPesanan s : values()) {
                if (s.kode.equals(kode)) {
                    return s;
                }
            }
        }
        return BELUM_BAYAR;
    }

    /** Status lanjutan pada alur normal, atau null bila sudah final. */
    public StatusPesanan next() {
        switch (this) {
            case MENUNGGU: return DIPROSES;
            case DIPROSES: return SIAP;
            case SIAP:     return SELESAI;
            default:       return null;
        }
    }

    /** Label tombol aksi "lanjutkan status" untuk Form 5 penjual. */
    public String labelTombolLanjut() {
        switch (this) {
            case MENUNGGU: return "Terima & Proses Pesanan";
            case DIPROSES: return "Tandai Siap Diambil";
            case SIAP:     return "Selesaikan Pesanan";
            default:       return "-";
        }
    }

    /** Apakah pesanan masih dapat dibatalkan (stok bisa dikembalikan). */
    public boolean bisaDibatalkan() {
        return this != SELESAI && this != BATAL;
    }

    /** Apakah pesanan tampil di antrean aktif penjual (sudah bayar). */
    public boolean tampilDiAntreanPenjual() {
        return this != BELUM_BAYAR;
    }

    @Override
    public String toString() {
        return label;
    }
}
