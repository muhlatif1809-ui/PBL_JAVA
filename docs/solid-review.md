# Catatan Penerapan SOLID — PICO

## Ringkasan Singkat

Proyek ini sebenarnya sudah memiliki pemisahan yang bagus dan berguna antara UI, service, repository,
model, dan konfigurasi. Penerapan paling jelas terlihat pada penggunaan
interface repository dan constructor injection. Namun, SOLID belum diterapkan
secara menyeluruh: ada kelas UI dengan beberapa tanggung jawab, logika status
masih tersebar ke presentasi, dan notifier pada package service bergantung pada
Swing.

Penjelasan fungsi dan alur kelima form tersedia di
[`form-overview.md`](./form-overview.md).

## Penilaian per prinsip

### S — Single Responsibility Principle

**Yang sudah baik**

- `model/*` merepresentasikan data.
- `repository/*` mendefinisikan akses data, sementara `repository/impl/*`
  menyediakan implementasi in-memory dan JDBC.
- `service/*` menangani use case autentikasi, menu, dan pesanan.
- `ui/*` mengelola tampilan Swing.
- `config/DatabaseConfig` memusatkan konfigurasi koneksi database.

**Batasan yang terlihat**

- `FormLoginDaftar` menangani login, pendaftaran, dan reset password. Ketiganya
  masih bisa dianggap satu batas UI akun, tetapi penggabungan ini berpotensi
  membuat kelas berubah karena kebutuhan dari beberapa alur.
- `PicoTheme` menggabungkan styling dan banyak pembentuk/painter komponen.
  Ini adalah titik konsentrasi kode UI, tetapi belum dengan sendirinya
  membuktikan pelanggaran SRP.
- `PesananService` mengoordinasikan pesanan, stok menu, status, dan notifikasi.
  Tanggung jawab ini masih berada dalam satu use case pesanan, tetapi
  perubahan aturan stok atau status juga dapat memengaruhi kelas tersebut.
- `DataChangeNotifier` bertanggung jawab untuk notifikasi sekaligus
  menjadwalkan callback pada event-dispatch thread Swing.

Kelas yang besar atau punya banyak method bukan otomatis melanggar SRP;
indikator utamanya adalah apakah kelas memiliki alasan perubahan yang berbeda.

### O — Open/Closed Principle

**Yang sudah baik**

- Sumber data baru dapat dibuat dengan mengimplementasikan interface
  repository, tanpa membuat service bergantung langsung pada kelas JDBC.
- `StatusPesanan` memusatkan kode status serta beberapa aturan, misalnya
  `next()`, `bisaDibatalkan()`, dan `tampilDiAntreanPenjual()`.

**Batasan yang terlihat**

- `StatusStepper` memiliki array tahap tersendiri dan `switch` untuk memetakan
  status ke tahap. Penambahan status/tahap dapat mengharuskan perubahan di
  enum dan UI.
- `StatusPesanan` sendiri memakai `switch` pada `next()` dan
  `labelTombolLanjut()`. Beberapa UI juga memeriksa nilai status secara
  eksplisit.
- `PesananService.ubahStatusPesanan()` juga memeriksa status pembatalan secara
  langsung, alih-alih memakai `StatusPesanan.bisaDibatalkan()`. Aturan ini
  beririsan dengan enum dan dapat menjadi tidak konsisten jika hanya salah
  satunya yang diubah.

Jadi, aturan status sudah lebih terpusat daripada jika tersebar seluruhnya,
tetapi perubahan status belum selalu cukup dilakukan pada satu tempat.

### L — Liskov Substitution Principle

- Implementasi `InMemory*Repository` dan `Jdbc*Repository` mengikuti interface
  repository yang sama dan dapat dipilih pada wiring di `Main`.
- Ini mendukung substitusi secara struktural. Namun, kesetaraan perilaku
  seperti hasil pencarian, urutan data, efek update, dan penanganan data tidak
  ditemukan dibuktikan oleh contract test dalam pemeriksaan ini.
- Perbedaan implementasi yang tidak sesuai kontrak perlu diuji sebelum
  menyimpulkan substitusi sepenuhnya aman.

### I — Interface Segregation Principle

- Repository dipisahkan berdasarkan entitas: `ProfileRepository`,
  `StandRepository`, `MenuRepository`, dan `PesananRepository`.
- Pemisahan ini membuat service memakai kontrak yang relevan dengan kebutuhan
  masing-masing. `PesananService` memang memakai tiga repository karena alur
  pesanan juga membaca stand dan memperbarui stok menu.

### D — Dependency Inversion Principle

**Yang sudah baik**

- `AuthService`, `MenuService`, dan `PesananService` menerima interface
  repository lewat constructor.
- `Main` bertindak sebagai composition root yang memilih implementasi dan
  merangkai service.
- Form menerima `AppContext`, bukan mengakses repository atau koneksi database
  secara langsung.

**Batasan yang terlihat**

- `DataChangeNotifier` berada di package `service`, tetapi mengimpor
  `javax.swing.SwingUtilities`. Akibatnya, kode service bergantung pada
  framework presentasi.
- `AppContext` menyediakan kelas service konkret kepada UI; service saat ini
  tidak diabstraksikan melalui interface. Ini bukan otomatis masalah, tetapi
  berarti UI masih bergantung pada implementasi kelas service tersebut.

## Catatan konfigurasi dan dokumentasi

- `Main.main()` saat ini memanggil `buildDatabaseContext()`, sehingga mode
  PostgreSQL adalah mode yang digunakan saat aplikasi diluncurkan.
- `buildInMemoryContext()` adalah alternatif tanpa database; data in-memory
  hilang saat aplikasi ditutup.
- Kredensial database dibaca oleh `DatabaseConfig` dari environment variable.
  `PICO_DB_PASSWORD` wajib ada untuk mode database.
- Catatan kelas pada `Main`, `DataChangeNotifier`, dan `StatusPesanan` telah
  disesuaikan agar tidak mengklaim bahwa mode in-memory adalah default,
  service sepenuhnya bebas dari Swing, atau penambahan status hanya perlu
  mengubah enum.

## Kesimpulan

PICO memiliki fondasi berlapis dan beberapa penerapan SOLID yang nyata,
terutama ISP pada repository dan DIP pada hubungan service-repository. Namun,
lebih tepat menyebut penerapannya **parsial** daripada menyatakan seluruh
proyek sudah sepenuhnya SOLID. Perbaikan arsitektur—seperti memisahkan
penjadwalan Swing dari notifier dan mengurangi logika status yang berulang di
UI—dapat dilakukan bertahap bila kebutuhan pemeliharaan meningkat.
