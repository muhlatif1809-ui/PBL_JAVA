# Desain Arsitektur — PICO (pico-app)

## 1. Ringkasan

Aplikasi **PICO (Kantin Digital Polinema)** adalah aplikasi desktop Java Swing
dengan 5 form yang saling berkaitan. Proyek ini disusun dengan **arsitektur
berlapis (layered architecture)** dan menerapkan sebagian prinsip **SOLID**.
Penerapannya belum menyeluruh; batasan dan bukti implementasi dijelaskan di
[`solid-review.md`](./solid-review.md).

```
┌─────────────────────────────────────────────────────────┐
│  ui/        Form (Swing)  +  PicoTheme  +  AppContext   │
├─────────────────────────────────────────────────────────┤
│  service/   AuthService · MenuService · PesananService  │
│             DataChangeNotifier                          │
├─────────────────────────────────────────────────────────┤
│  status/    StatusPesanan (enum + aturan transisi)      │
├─────────────────────────────────────────────────────────┤
│  repository/  interface  +  impl/ (InMemory & Jdbc)     │
├─────────────────────────────────────────────────────────┤
│  model/     Profile · Stand · Kategori · MenuItem ·     │
│             CartItem · Pesanan                          │
├─────────────────────────────────────────────────────────┤
│  config/    DatabaseConfig   |   resources/db_pico.sql  │
└─────────────────────────────────────────────────────────┘
```

Alur ketergantungan utama: UI menggunakan service; service menggunakan
interface repository dan model; implementasi repository menggunakan model dan
konfigurasi database. Form tidak mengakses database secara langsung.
Pengecualian penting: `DataChangeNotifier` berada di package `service`, tetapi
menggunakan `SwingUtilities` untuk menjadwalkan listener pada event-dispatch
thread. Jadi service belum sepenuhnya bebas dari ketergantungan Swing.

## 2. Alur data antar form

| Dari | Ke | Mekanisme |
|------|----|-----------|
| Form 1 Login | Form 2 / Form 3 | `AuthService.login()` → pilih jendela sesuai role |
| Form 2 Menu | Form 3 Katalog | `MenuService.getAvailableMenusForCustomer()` |
| Form 3 Checkout | Form 4 QRIS | `PesananService.buatPesanan()` (potong stok) → buka Form 4 |
| Form 4 Bukti bayar | Form 5 Antrean | `PesananService.uploadBuktiQris()` → status `menunggu` |
| Form 5 Update status | Form 4 Status | `PesananService.ubahStatusPesanan()` + `notifyChange()` |
| Form 5 Batal | Form 2 Stok | `ubahStatusPesanan(..., BATAL)` → stok dikembalikan |

Sinkronisasi antar jendela memakai **observer** `DataChangeNotifier`: setiap
perubahan data memanggil `notifyChange()`, dan form yang terbuka menyegarkan
tampilannya secara real-time (via `SwingUtilities.invokeLater`).

## 3. Penerapan prinsip SOLID

### S — Single Responsibility Principle
Tanggung jawab tingkat aplikasi sudah dipisah ke beberapa kelompok:

| Tanggung jawab | Kelas |
|----------------|-------|
| Representasi data | `model/*` |
| Akses penyimpanan | `repository/*` + `impl/*` |
| Aturan bisnis | `service/*` |
| Tampilan | `ui/*` |
| Konfigurasi koneksi | `config/DatabaseConfig` |
| Notifikasi perubahan | `service/DataChangeNotifier` (terikat pada Swing untuk penjadwalan listener) |

Pemisahan ini memperjelas batas tanggung jawab, tetapi tidak membuktikan bahwa
setiap kelas hanya punya satu alasan untuk berubah. Contohnya, `FormLoginDaftar`
menangani tiga alur akun (login, daftar, reset password) dan `PicoTheme`
menggabungkan banyak pembentuk komponen/styling. Penilaian rinci ada di
[`solid-review.md`](./solid-review.md).

### O — Open/Closed Principle
- Aturan inti status pesanan dikumpulkan di enum `StatusPesanan` (`next()`,
  `bisaDibatalkan()`, `tampilDiAntreanPenjual()`).
- Penambahan status belum hanya membutuhkan perubahan enum: `StatusStepper`
  memiliki daftar tahap dan pemetaan status tersendiri, dan beberapa UI masih
  memeriksa nilai enum secara eksplisit.
- Menambah sumber data baru (mis. REST API) cukup menambah implementasi
  repository baru; service & UI tidak berubah.

### L — Liskov Substitution Principle
`InMemory*Repository` dan `Jdbc*Repository` mengimplementasikan interface yang
sama dan dirangkai lewat interface repository. `Main` dapat memilih salah satu
tanpa mengubah konstruksi service/UI. Ini menunjukkan substitusi pada struktur,
tetapi kesetaraan seluruh perilaku kedua implementasi belum dibuktikan dengan
pengujian kontrak khusus.

### I — Interface Segregation Principle
Interface repository dipecah per entitas: `ProfileRepository`,
`StandRepository`, `MenuRepository`, `PesananRepository`. Sebuah service hanya
bergantung pada interface yang benar-benar dipakainya.

### D — Dependency Inversion Principle
- `service/*` bergantung pada **interface** repository (bukan kelas JDBC konkret).
- Pilihan implementasi dilakukan di **`Main`** (composition root) lalu
  disuntikkan lewat constructor.
- `AppContext` membawa service ke form, sehingga form tidak lagi mengakses
  penyimpanan global/statis seperti `PicoStore`.
- Pengecualian: `DataChangeNotifier` mengimpor `SwingUtilities`; ini membuat
  kode di package `service` bergantung pada detail framework UI. Form juga
  menggunakan kelas service konkret melalui `AppContext`, bukan interface
  service.

## 4. Repository: dua mode

| Mode | Kelas impl | Kapan dipakai |
|------|-----------|----------------|
| PostgreSQL | `Jdbc*Repository` | **Default saat ini**; dipakai oleh `Main.main()` via `buildDatabaseContext()` |
| In-memory | `InMemory*Repository` | Alternatif tanpa database (data hilang saat keluar) via `buildInMemoryContext()` |

Konfigurasi koneksi (`config/DatabaseConfig`) dibaca dari **environment variable**:

| Env var | Default | Keterangan |
|---------|---------|------------|
| `PICO_DB_URL` | `jdbc:postgresql://localhost:5432/db_pico` | URL koneksi |
| `PICO_DB_USER` | `postgres` | User database |
| `PICO_DB_PASSWORD` | *(tidak ada)* | **Wajib diisi**; bila kosong koneksi gagal dengan pesan jelas |

Password sengaja **tidak** ditulis di kode agar tidak terekspos saat repositori dibagikan.

## 5. Model database

Skema lengkap ada di `src/main/resources/db_pico.sql` dengan tabel:
`stands`, `kategori`, `profiles`, `menu`, `pesanan`, `pesanan_item`.
Relasi utama:

- `menu.stand_id → stands.id`, `menu.kategori_id → kategori.id`
- `pesanan.pelanggan_id → profiles.id`, `pesanan.stand_id → stands.id`
- `pesanan_item.pesanan_id → pesanan.id`, `pesanan_item.menu_id → menu.id`

## 6. Struktur paket

```
com.pico
├── Main                       (entry point & composition root)
├── config.DatabaseConfig
├── model                      (Profile, Stand, Kategori, MenuItem, CartItem, Pesanan)
├── repository                 (interface)
│   └── impl                   (InMemory* & Jdbc*)
├── service                    (AuthService, MenuService, PesananService, DataChangeNotifier)
├── status.StatusPesanan       (enum)
└── ui                         (PicoTheme, AppContext, FlowStepper, StatusStepper, 5 Form)
```
