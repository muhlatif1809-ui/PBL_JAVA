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

## Build & Jalankan (mode in-memory, tanpa database)

```bash
mvn clean compile
mvn exec:java
```

Aplikasi memakai data in-memory: data hilang ketika aplikasi ditutup.

## Akun Demo (siap test)

| Peran | Username | Password | Keterangan |
|-------|----------|----------|------------|
| Penjual | `penjual1` | `123456` | Warung Bu Sari (Stand 1) |
| Penjual | `penjual2` | `123456` | Kedai Mie & Kopi Mas Budi (Stand 2) |
| Pelanggan | `pelanggan1` | `123456` | Andi Pratama |

## Mode Database (PostgreSQL)

1. Pastikan PostgreSQL berjalan dan driver `postgresql` sudah diunduh otomatis
   oleh Maven (tercantum di `pom.xml`).
2. Buat database lalu jalankan skrip:

```bash
# Windows (psql)
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -c "CREATE DATABASE db_pico;"
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d db_pico -f src\main\resources\db_pico.sql
```

3. Sesuaikan kredensial di `src/main/java/com/pico/config/DatabaseConfig.java`
   (default: `postgres` / `180906` / `localhost:5432/db_pico`).
4. Aktifkan mode database: di `Main.main()`, ganti
   `AppContext ctx = buildInMemoryContext();`
   menjadi
   `AppContext ctx = buildDatabaseContext();`
5. Jalankan `mvn exec:java`.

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
    │   ├── config/           # DatabaseConfig
    │   ├── model/            # entitas data
    │   ├── repository/       # interface + impl (InMemory & Jdbc)
    │   ├── service/          # logika bisnis
    │   ├── status/           # StatusPesanan (enum)
    │   └── ui/               # PicoTheme, AppContext, 5 Form
    └── resources/db_pico.sql
```

## Arsitektur & SOLID

Lihat [`docs/design.md`](docs/design.md) dan [`docs/class-diagram.md`](docs/class-diagram.md).
Ringkas: `model` → `repository` → `service` → `ui`, dengan `Main` sebagai
composition root dan dua implementasi repository (in-memory / JDBC) yang dapat
dipertukarkan.
