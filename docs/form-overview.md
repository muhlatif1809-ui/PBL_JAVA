# Ringkasan Form PICO

Dokumen ini menjelaskan fungsi lima jendela utama PICO dan kaitannya dengan
catatan SOLID di [`solid-review.md`](./solid-review.md). Semua form dibuat
dengan Java Swing. Form menerima `AppContext` dan berinteraksi dengan data
melalui service, bukan mengakses repository atau database secara langsung.

## Form 1 — Login, Daftar, dan Reset Password

Kelas: [`FormLoginDaftar`](../src/main/java/com/pico/ui/FormLoginDaftar.java)

- Menampilkan alur login, pendaftaran pelanggan, dan reset password.
- Memanggil `AuthService` untuk menjalankan use case akun.
- Setelah login, profil penjual diarahkan ke Form 2; profil selain penjual
  diarahkan ke Form 3.
- Form menyediakan pilihan role admin, tetapi alur routing yang diperiksa
  hanya membedakan penjual dari role lainnya. Tidak terlihat form khusus admin
  pada alur ini.

**Kaitan dengan SOLID:** ketiga alur akun berada dalam satu kelas UI. Ini bisa
menjadi titik perubahan dari beberapa kebutuhan, tetapi masih dapat dianggap
satu layar akun; keberadaannya sendiri belum membuktikan pelanggaran SRP.

## Form 2 — Manajemen Menu dan Stand

Kelas: [`FormMenuPenjual`](../src/main/java/com/pico/ui/FormMenuPenjual.java)

- Menampilkan menu milik stand penjual dan formulir tambah/edit/hapus menu.
- Mengubah ketersediaan menu serta status buka/tutup stand.
- Menggunakan `MenuService` untuk membaca dan mengubah data.
- Menyediakan navigasi menuju Form 5 untuk memproses pesanan.
- Mendaftarkan listener agar data tampilan diperbarui ketika notifier memberi
  tahu adanya perubahan, lalu melepas listener saat jendela ditutup.

**Kaitan dengan SOLID:** tanggung jawab utamanya adalah UI operasional penjual.
Operasi data didelegasikan ke service, walaupun pembuatan komponen dan event
handler tetap berada di kelas form.

## Form 3 — Katalog, Keranjang, dan Checkout

Kelas: [`FormPemesanan`](../src/main/java/com/pico/ui/FormPemesanan.java)

- Menampilkan katalog menu yang tersedia, termasuk pencarian.
- Mengelola keranjang sementara di sisi UI: jumlah, catatan, layanan dine-in
  atau take-away, dan total.
- Saat checkout, memanggil `PesananService.buatPesanan()`. Setelah berhasil,
  form membuka Form 4.
- Menyegarkan katalog melalui listener perubahan data.

**Kaitan dengan SOLID:** form mengelola interaksi katalog dan keranjang,
sementara validasi pesanan dan perubahan stok didelegasikan ke service. Keranjang
belum menjadi service terpisah; catatan ini mendeskripsikan keadaan kode, bukan
menyatakan bahwa pemisahan tambahan wajib dilakukan.

## Form 4 — Pembayaran QRIS dan Status Pesanan Pelanggan

Kelas:
[`FormPembayaranStatus`](../src/main/java/com/pico/ui/FormPembayaranStatus.java)

- Menampilkan daftar pesanan pelanggan, detail pesanan, informasi QRIS, dan
  status pesanan.
- Memilih file bukti dan meneruskan nama file yang dipilih ke
  `PesananService.uploadBuktiQris()`; kode saat ini belum mengunggah file ke
  penyimpanan eksternal.
- Mengikuti perubahan data melalui notifier agar informasi status dapat
  diperbarui.
- Dapat kembali ke Form 3 untuk membuat pesanan.

**Kaitan dengan SOLID:** kelas ini menangani presentasi pembayaran dan status
pelanggan. Perubahan status dan penyimpanan bukti dikerjakan melalui service,
bukan langsung oleh form.

## Form 5 — Antrean dan Pemrosesan Pesanan Penjual

Kelas: [`FormProsesPesanan`](../src/main/java/com/pico/ui/FormProsesPesanan.java)

- Menampilkan antrean pesanan stand, filter status, detail pesanan, dan
  ringkasan jumlah pesanan.
- Meminta service mengubah status ke tahap berikutnya atau membatalkan pesanan.
- Pembatalan dan pengembalian stok dikoordinasikan oleh `PesananService`.
- Menggunakan notifier untuk menyegarkan tampilan dan menyediakan navigasi
  kembali ke Form 2.

**Kaitan dengan SOLID:** form mengurus pemilihan dan aksi dari UI; aturan
perubahan status serta stok berada di `PesananService`. Namun, form juga
membaca nilai `StatusPesanan` untuk mengatur tampilan dan tombol. Ini salah
satu alasan perubahan status masih dapat memerlukan pembaruan UI.

## Alur singkat antarform

```text
Form 1 --login penjual--> Form 2 --lihat antrean--> Form 5
   |
   +--login pelanggan--> Form 3 --checkout--> Form 4
                                              ^
                                              |
                         Form 5 --status pesanan
```

Notifikasi perubahan data dipakai untuk menyegarkan form yang masih terbuka.
Rincian arsitektur dan keterbatasan prinsip SOLID dijelaskan di
[`design.md`](./design.md) dan [`solid-review.md`](./solid-review.md).
