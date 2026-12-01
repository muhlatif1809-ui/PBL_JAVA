# PICO — Kantin Digital Polinema (pico-app)

Aplikasi desktop Java Swing dengan **5 form saling berkaitan** untuk pemesanan
makanan di kantin kampus. Dibangun dengan **Maven**, arsitektur berlapis, dan
prinsip **SOLID**.

## Fitur & Form

| Form | Kelas | Fungsi |
|------|-------|--------|
| Form 1 | `FormLoginDaftar` | Login (pelanggan/penjual), Daftar Pelanggan, Lupa Password |
| Form 2 | `FormMenuPenjual` | Manajemen menu, stok, dan buka/tutup stand |
| Form 3 | `FormPemesanan` | Katalog menu, keranjang, opsi layanan, checkout |
| Form 4 | `FormPembayaranStatus` | QRIS stand, upload bukti bayar, pantau status |
| Form 5 | `FormProsesPesanan` | Antrean pesanan penjual, update status, pembatalan |

Keterkaitan: Form 1 → Form 2/3 → Form 4 → Form 5, dengan stok menu tersinkron
antara Form 2 ↔ Form 3 dan perubahan status real-time antara Form 5 ↔ Form 4.

## Prasyarat

- **JDK 21** (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- (Opsional, untuk mode database) **PostgreSQL** dengan database `db_pico`

## Build & Jalankan (mode database PostgreSQL)

Aplikasi default memakai **database PostgreSQL**. Siapkan database lalu set
password lewat environment variable.

```bash
mvn clean compile
```

**Buat database & isi data (sekali saja):**

```bash
# Windows (psql)
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -c "CREATE DATABASE db_pico;"
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d db_pico -f src\main\resources\db_pico.sql
```

**Set password & jalankan (password tidak ada di kode):**

```powershell
# PowerShell
$env:PICO_DB_PASSWORD="<password_postgres_anda>"
mvn exec:java
```

Environment variable yang dikenali `DatabaseConfig`:

| Env var | Default | Keterangan |
|---------|---------|------------|
| `PICO_DB_URL` | `jdbc:postgresql://localhost:5432/db_pico` | URL koneksi |
| `PICO_DB_USER` | `postgres` | User database |
| `PICO_DB_PASSWORD` | *(tidak ada)* | **Wajib diisi**; bila kosong koneksi gagal |

**Mode in-memory (tanpa database):** ubah `Main.main()` agar memanggil
`buildInMemoryContext()` alih-alih `buildDatabaseContext()`. Data hilang saat
aplikasi ditutup.

## Akun Demo (siap test)

| Peran | Username | Password | Keterangan |
|-------|----------|----------|------------|
| Penjual | `penjual1` | `123456` | Warung Bu Sari (Stand 1) |
| Penjual | `penjual2` | `123456` | Kedai Mie & Kopi Mas Budi (Stand 2) |
| Pelanggan | `pelanggan1` | `123456` | Andi Pratama |

## Struktur Proyek

```
pico-app/
├── pom.xml
├── README.md
├── docs/
│   ├── class-diagram.md      # diagram kelas (Mermaid)
│   └── design.md             # penjelasan arsitektur & SOLID
└── src/main/
    ├── java/com/pico/
    │   ├── Main.java         # entry point + composition root
    │   ├── config/           # DatabaseConfig (baca environment variable)
    │   ├── model/            # entitas data
    │   ├── repository/       # interface + impl (InMemory & Jdbc)
    │   ├── service/          # logika bisnis
    │   ├── status/           # StatusPesanan (enum)
    │   └── ui/               # PicoTheme, FlowStepper, StatusStepper, 5 Form
    └── resources/db_pico.sql
```

## Arsitektur & SOLID

Lihat [`docs/design.md`](docs/design.md) dan [`docs/class-diagram.md`](docs/class-diagram.md).
Ringkas: `model` → `repository` → `service` → `ui`, dengan `Main` sebagai
composition root dan dua implementasi repository (in-memory / JDBC) yang dapat
dipertukarkan.
