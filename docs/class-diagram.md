# Class Diagram — PICO (pico-app)

Diagram berikut dibuat dengan [Mermaid](https://mermaid.js.org/) `classDiagram`.
Arsitektur dibagi menjadi lapisan **model → repository → service → ui**,
dengan `Main` sebagai *composition root*.

## 1. Model (entitas data murni)

```mermaid
classDiagram
    class Profile {
        -int id
        -String nama
        -String username
        -String email
        -String noHp
        -String nim
        -String role
        -String statusAkun
        -String ktmFile
        -String password
        -Integer standId
        +isPenjual() boolean
    }
    class Stand {
        -int id
        -String nama
        -int noKios
        -String lokasi
        -boolean buka
        -String qrisInfo
    }
    class Kategori {
        -int id
        -String nama
        +toString() String
    }
    class MenuItem {
        -int id
        -int standId
        -int kategoriId
        -String nama
        -int harga
        -int stok
        -boolean tersedia
        -String fotoPath
    }
    class CartItem {
        -int menuId
        -int standId
        -String namaMenu
        -int harga
        -int qty
        -String catatan
        +getSubtotal() int
    }
    class Pesanan {
        -int id
        -String kode
        -int pelangganId
        -int standId
        -String layanan
        -int total
        -String status
        -String buktiPath
        -String waktu
        -List~CartItem~ items
    }

    Stand "1" --> "*" MenuItem : memiliki
    Kategori "1" --> "*" MenuItem : mengelompokkan
    Profile "1" --> "*" Pesanan : membuat
    Stand "1" --> "*" Pesanan : menerima
    Pesanan "1" *-- "*" CartItem : berisi
    CartItem "*" --> "1" MenuItem : mengacu
```

## 2. Status pesanan (enum)

```mermaid
classDiagram
    class StatusPesanan {
        <<enumeration>>
        BELUM_BAYAR
        MENUNGGU
        DIPROSES
        SIAP
        SELESAI
        BATAL
        +getKode() String
        +getLabel() String
        +fromKode(kode) StatusPesanan
        +next() StatusPesanan
        +labelTombolLanjut() String
        +bisaDibatalkan() boolean
        +tampilDiAntreanPenjual() boolean
    }
```

Alur normal: `BELUM_BAYAR → MENUNGGU → DIPROSES → SIAP → SELESAI`, dan `BATAL` dapat dari status mana pun kecuali `SELESAI`/`BATAL`.

Enum mengelola kode dan sebagian aturan status. Penambahan status juga dapat
memerlukan pembaruan komponen UI, khususnya daftar tahap dan pemetaan di
`StatusStepper`; jadi perubahan belum sepenuhnya tertutup pada enum.

## 3. Repository (abstraksi akses data + dua implementasi)

```mermaid
classDiagram
    class ProfileRepository {
        <<interface>>
        +findById(id) Profile
        +findByUsernameOrEmailOrNim(key, role) Profile
        +findByCredentials(key, password, role) Profile
        +findByKeyAndNoHp(key, noHp, role) Profile
        +existsByUsername(username) boolean
        +existsByEmail(email) boolean
        +findAll() List~Profile~
        +save(profile) Profile
        +update(profile) void
    }
    class StandRepository {
        <<interface>>
        +findById(standId) Stand
        +findAll() List~Stand~
        +updateBuka(standId, buka) void
    }
    class MenuRepository {
        <<interface>>
        +findAllKategori() List~Kategori~
        +findByStand(standId) List~MenuItem~
        +findAvailableForCustomer(keyword) List~MenuItem~
        +findMenuById(menuId) MenuItem
        +saveMenu(menu) MenuItem
        +updateMenu(menu) void
        +deleteMenu(menuId) void
        +adjustStok(menuId, delta) void
    }
    class PesananRepository {
        <<interface>>
        +findById(pesananId) Pesanan
        +findByPelanggan(pelangganId) List~Pesanan~
        +findByStand(standId, filterStatus) List~Pesanan~
        +save(pesanan) Pesanan
        +updateStatusDanBukti(pesananId, status, buktiPath) void
    }

    ProfileRepository <|.. InMemoryProfileRepository
    ProfileRepository <|.. JdbcProfileRepository
    StandRepository <|.. InMemoryStandRepository
    StandRepository <|.. JdbcStandRepository
    MenuRepository <|.. InMemoryMenuRepository
    MenuRepository <|.. JdbcMenuRepository
    PesananRepository <|.. InMemoryPesananRepository
    PesananRepository <|.. JdbcPesananRepository

    class JdbcProfileRepository {
        -DatabaseConfig config
    }
    class JdbcStandRepository {
        -DatabaseConfig config
    }
    class JdbcMenuRepository {
        -DatabaseConfig config
    }
    class JdbcPesananRepository {
        -DatabaseConfig config
    }
    JdbcProfileRepository --> DatabaseConfig
    JdbcStandRepository --> DatabaseConfig
    JdbcMenuRepository --> DatabaseConfig
    JdbcPesananRepository --> DatabaseConfig
```

## 4. Service (logika bisnis) & UI

```mermaid
classDiagram
    class AuthService {
        -ProfileRepository profileRepository
        -DataChangeNotifier notifier
        +login(userOrEmail, password, role) Profile
        +daftarPelanggan(...) String
        +resetPassword(...) String
        +getProfileById(id) Profile
    }
    class MenuService {
        -MenuRepository menuRepository
        -StandRepository standRepository
        -DataChangeNotifier notifier
        +getStandById(id) Stand
        +getAllKategori() List~Kategori~
        +getNamaKategori(kategoriId) String
        +getMenuByStand(standId) List~MenuItem~
        +getAvailableMenusForCustomer(keyword) List~MenuItem~
        +getMenuById(menuId) MenuItem
        +tambahMenu(...) void
        +updateMenu(...) void
        +toggleMenuTersedia(menuId) void
        +hapusMenu(menuId) void
        +toggleStandBuka(standId) void
    }
    class PesananService {
        -PesananRepository pesananRepository
        -MenuRepository menuRepository
        -StandRepository standRepository
        -DataChangeNotifier notifier
        +buatPesanan(pelanggan, standId, layanan, items) Pesanan
        +uploadBuktiQris(pesananId, buktiPath) void
        +ubahStatusPesanan(pesananId, statusBaru) void
        +getPesananByPelanggan(id) List~Pesanan~
        +getPesananByStand(standId, filter) List~Pesanan~
        +getPesananById(pesananId) Pesanan
    }
    class DataChangeNotifier {
        +addChangeListener(listener) void
        +removeChangeListener(listener) void
        +notifyChange() void
    }
    class AppContext {
        +getAuthService() AuthService
        +getMenuService() MenuService
        +getPesananService() PesananService
        +getNotifier() DataChangeNotifier
    }

    AuthService --> ProfileRepository
    MenuService --> MenuRepository
    MenuService --> StandRepository
    PesananService --> PesananRepository
    PesananService --> MenuRepository
    PesananService --> StandRepository
    AuthService --> DataChangeNotifier
    MenuService --> DataChangeNotifier
    PesananService --> DataChangeNotifier
    AppContext *-- AuthService
    AppContext *-- MenuService
    AppContext *-- PesananService
    AppContext *-- DataChangeNotifier

    class FormLoginDaftar
    class FormMenuPenjual
    class FormPemesanan
    class FormPembayaranStatus
    class FormProsesPesanan
    class PicoTheme
    class FlowStepper
    class StatusStepper
    class AppContext
    FormLoginDaftar --> AppContext
    FormMenuPenjual --> AppContext
    FormPemesanan --> AppContext
    FormPembayaranStatus --> AppContext
    FormProsesPesanan --> AppContext
    FormLoginDaftar ..> FlowStepper
    FormMenuPenjual ..> FlowStepper
    FormPemesanan ..> FlowStepper
    FormPembayaranStatus ..> FlowStepper
    FormProsesPesanan ..> FlowStepper
    FormPembayaranStatus ..> StatusStepper
    FormProsesPesanan ..> StatusStepper
    FormLoginDaftar ..> PicoTheme
    FormMenuPenjual ..> PicoTheme
    FormPemesanan ..> PicoTheme
    FormPembayaranStatus ..> PicoTheme
    FormProsesPesanan ..> PicoTheme
```

## 5. Composition root (Main)

```mermaid
classDiagram
    class Main {
        +main(args) void
        +buildInMemoryContext() AppContext
        +buildDatabaseContext() AppContext
        -wire(...) AppContext
    }
    Main ..> InMemoryProfileRepository
    Main ..> InMemoryStandRepository
    Main ..> InMemoryMenuRepository
    Main ..> InMemoryPesananRepository
    Main ..> JdbcProfileRepository
    Main ..> JdbcStandRepository
    Main ..> JdbcMenuRepository
    Main ..> JdbcPesananRepository
    Main ..> AppContext
```

## Keterkaitan 5 Form

```
Form 1 (Login/Daftar)
   │  login penjual            login pelanggan
   ▼                                ▼
Form 2 (Menu & Stand)  ◀────  Form 3 (Pemesanan)  ────▶ Form 4 (QRIS & Status)
   │                                                        ▲
   ▼                                                        │ update status
Form 5 (Proses Pesanan) ───────────────────────────────────┘
```

- **Form 1 → Form 2/3** : memilih jendela sesuai role.
- **Form 2 ↔ Form 3** : stok & menu penjual tampil di katalog pelanggan.
- **Form 3 → Form 4** : setelah checkout, pelanggan mengunggah bukti QRIS.
- **Form 4 → Form 5** : bukti bayar memunculkan pesanan di antrean penjual.
- **Form 5 → Form 4** : perubahan status terpantau real-time via `DataChangeNotifier`.
- **Form 5 → Form 2** : pembatalan mengembalikan stok menu.
