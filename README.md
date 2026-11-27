# 🎫 TiketHub — Sistem Penjualan Tiket Konser & Event

Aplikasi desktop penjualan tiket konser berbasis **Java Swing** dan **MySQL (JDBC)**.
Proyek UAS mata kuliah **Pemrograman Berorientasi Objek (PBO)** — Kelompok 4, Sistem Informasi, Universitas Singaperbangsa Karawang.

![Java](https://img.shields.io/badge/Java-Swing-orange?logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-JDBC-blue?logo=mysql&logoColor=white)
![XAMPP](https://img.shields.io/badge/XAMPP-phpMyAdmin-fb7a24?logo=xampp&logoColor=white)
![Status](https://img.shields.io/badge/uji%20black--box-13%2F13%20berhasil-brightgreen)

![Beranda TiketHub](assets/screenshots/01-beranda.png)

---

## 📑 Daftar Isi

1. [Tentang Aplikasi](#-tentang-aplikasi)
2. [Anggota Kelompok](#-anggota-kelompok)
3. [Fitur Utama](#-fitur-utama)
4. [Tampilan Aplikasi](#-tampilan-aplikasi)
5. [Teknologi](#-teknologi)
6. [Cara Menjalankan](#-cara-menjalankan)
7. [Perancangan (UML & Database)](#-perancangan-uml--database)
8. [Struktur Project](#-struktur-project)
9. [Penerapan Konsep PBO](#-penerapan-konsep-pbo)
10. [Collection Framework](#-collection-framework)
11. [Rumus Harga Tiket](#-rumus-harga-tiket-polymorphism)
12. [Alur Pembelian](#-alur-pembelian)
13. [CRUD per Data](#-crud-per-data)
14. [Pengujian Black-Box](#-pengujian-black-box)
15. [Kustomisasi](#-kustomisasi)
16. [Lisensi & Kredit](#-lisensi--kredit)

---

## 📌 Tentang Aplikasi

Pencatatan penjualan tiket secara manual rawan salah hitung, kuota yang kebobolan (*overbooking*), kursi yang terjual dua kali, dan riwayat transaksi yang sulit direkap.

**TiketHub** menyelesaikan masalah itu dengan aplikasi desktop yang punya dua peran:

| Peran | Yang bisa dilakukan |
|---|---|
| **Pembeli** | Melihat dan mencari event, memilih zona lewat denah venue interaktif, memilih kursi (VIP), checkout, lalu menerima e-tiket ber-QR code |
| **Admin** | Mengelola event (termasuk unggah poster), zona & stok, pembeli, transaksi (batalkan/hapus), serta melihat laporan pendapatan bergrafik |

## 👥 Anggota Kelompok

| Nama | NPM |
|---|---|
| Aqila Al Jundy | 2510631250053 |
| Marsya Ayu Azzahro | 2510631250014 |

---

## ✨ Fitur Utama

**Sisi pembeli**
- 🔍 **Beranda berposter**: cari artis/venue/kota, filter kota, ganti tampilan **grid** atau **daftar**, label *Hampir Habis* dan *Early Bird*.
- 🗺️ **Denah venue interaktif**: klik zona di denah atau pilih kartu zona di sebelah kanan; warna zona mengikuti tier tiket.
- 💺 **Pilih kursi VIP**: kursi yang sudah terjual berwarna abu-abu dan tidak bisa diklik (maksimal 6 tiket per transaksi).
- 🧾 **Checkout**: tabel keranjang (`JTable` dari `ArrayList<Tiket>`), data pembeli terisi otomatis jika sudah login.
- 🎟️ **E-tiket ber-QR code asli** (bisa dipindai kamera HP): **Simpan Gambar** (PNG) atau **Cetak** (printer / *Microsoft Print to PDF*, satu tiket per halaman).

**Sisi admin**
- 🔐 **Pop-up login admin**; menu **Kelola Data** hanya muncul setelah login.
- 🗂️ **CRUD** Event, Zona & Stok, Transaksi, dan Pembeli dengan pencarian/filter.
- 🖼️ **Unggah poster event** langsung dari form admin.
- 📊 **Laporan pendapatan** per event dan per zona, lengkap dengan grafik batang.

**Keamanan data**
- 🔒 Pembayaran berjalan dalam **satu database transaction** (`SELECT … FOR UPDATE` + `rollback`), sehingga stok dan kursi tidak bisa terjual dua kali.

### Warna tier tiket

| Tier | Warna | Fasilitas |
|---|---|---|
| **VIP** | 🟨 Emas (GOLD) | Kursi bernomor, merchandise eksklusif, jalur masuk khusus, lounge VIP |
| **Festival** | ⬜ Perak (SILVER) | Area berdiri, wristband |
| **Early Bird** | 🟪 Ungu | Fasilitas Festival + harga promo sampai batas tanggal |

Warna yang sama dipakai di denah venue, kartu zona, pilih kursi, checkout, e-tiket, tabel admin, dan grafik laporan.

---

## 🖼️ Tampilan Aplikasi

### Beranda
Daftar event berposter, kolom cari, filter kota, dan tombol tampilan grid/daftar.

![Beranda](assets/screenshots/01-beranda.png)

### Login pembeli & admin
Latar digelapkan saat pop-up terbuka. Pembeli cukup mengisi email, nama, dan no HP; admin masuk lewat tombol di bagian bawah pop-up.

| Login pembeli | Login admin |
|---|---|
| ![Login pembeli](assets/screenshots/02-login-pembeli.png) | ![Login admin](assets/screenshots/03-login-admin.png) |

### Detail event & denah venue
Klik zona di denah untuk melihat harga, fasilitas, dan sisa tiket.

![Detail event](assets/screenshots/04-detail-event.png)

### Pilih kursi & checkout

| Pilih kursi VIP | Checkout |
|---|---|
| ![Pilih kursi](assets/screenshots/05-pilih-kursi.png) | ![Checkout](assets/screenshots/06-checkout.png) |

### Pembayaran berhasil & e-tiket

| Pembayaran berhasil | E-tiket (PNG) |
|---|---|
| ![Pembayaran berhasil](assets/screenshots/07-pembayaran-berhasil.png) | ![E-tiket](assets/screenshots/08-etiket.png) |

### Panel admin
Tabel bergaya zebra, baris menyala saat disorot, status LUNAS/DIBATALKAN sebagai pil berwarna.

![Panel admin](assets/screenshots/09-panel-admin.png)

---

## 🛠️ Teknologi

| Komponen | Yang dipakai |
|---|---|
| Bahasa | Java (JDK) |
| Antarmuka | Java Swing (Metal look and feel yang dikustomisasi) |
| Basis data | MySQL via XAMPP, database `db_tikethub` |
| Koneksi | JDBC (MySQL Connector/J) |
| QR code | [QR Code generator](https://github.com/nayuki/QR-Code-generator) — Project Nayuki (MIT) |
| Editor | VS Code + *Extension Pack for Java* |

---

## 🚀 Cara Menjalankan

### Persiapan
- **JDK** (pastikan `java` dan `javac` sudah ada di PATH)
- **XAMPP** (Apache + MySQL)
- **VS Code** + ekstensi *Extension Pack for Java*
- **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`), unduh dari [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/) (pilih *Platform Independent*)

### Langkah-langkah

1. **Clone atau unduh repo ini**
   ```bash
   git clone https://github.com/JUNDYGANTENG20/TIKETHUB-app.git
   ```
   Atau klik **Code → Download ZIP**, lalu ekstrak.

2. **Siapkan database**
   XAMPP Control Panel → *Start* **Apache** & **MySQL** → buka `http://localhost/phpmyadmin` → tab **Import** → pilih `database.sql` → **Import**.
   Database `db_tikethub` beserta data contoh (6 event) akan dibuat otomatis.

3. **Buka project**
   VS Code → *File → Open Folder* → pilih folder project ini.

4. **Tambahkan driver JDBC**
   Sidebar **Java Projects** → **Referenced Libraries** → klik ikon **+** → pilih file `mysql-connector-j-x.x.x.jar`.

5. **Tes koneksi**
   Buka `src/tikethub/db/KoneksiDatabase.java` → klik **Run** di atas `main`.
   Harus muncul `Koneksi ke database berhasil!` di terminal.

6. **Jalankan aplikasi**
   Buka `src/tikethub/Main.java` → klik **Run**.

### Alternatif tanpa VS Code (Windows)
1. Taruh file `.jar` MySQL Connector/J di folder `lib/`.
2. Double-click **`run_cek.bat`** untuk mengecek JDK dan driver.
3. Double-click **`run.bat`** untuk menjalankan aplikasi. Program otomatis di-compile ke folder `out/` jika belum ada.
   Setelah mengubah kode, jalankan `run.bat build` (atau hapus folder `out/`) agar di-compile ulang.

### Akun demo
| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Pembeli | cukup isi email, nama, dan no HP (tidak perlu password) | – |

> 💡 Password MySQL kamu bukan kosong? Ubah konstanta `PASSWORD` di `src/tikethub/db/KoneksiDatabase.java`.

---

## 📐 Perancangan (UML & Database)

### Class diagram — hierarki tiket
`Tiket` adalah kelas abstrak yang mengimplementasikan interface `Dicetak`. `TiketVIP` dan `TiketFestival` mewarisi `Tiket`, sedangkan `TiketEarlyBird` mewarisi `TiketFestival`. Objek tiket dibuat oleh `TiketFactory` sesuai kategori zona.

![Class diagram hierarki tiket](assets/uml/class-diagram-tiket.png)

### Class diagram — entitas dan relasinya
Satu `Transaksi` dimiliki satu `Pembeli`, untuk satu `EventKonser`, dan berisi satu atau lebih `Tiket`. Setiap `Tiket` berada di satu `Zona` yang memiliki `Kategori`.

![Class diagram relasi](assets/uml/class-diagram-relasi.png)

### Arsitektur berlapis
Antarmuka (`gui`) tidak mengakses database secara langsung, tetapi melalui `service` dan `dao`.

![Arsitektur](assets/uml/arsitektur.png)

```mermaid
flowchart LR
    GUI["tikethub.gui<br/>(Swing)"] --> SVC["tikethub.service<br/>(logika bisnis)"]
    SVC --> DAO["tikethub.dao<br/>(JDBC)"]
    SVC --> MODEL["tikethub.model<br/>(inti PBO)"]
    DAO --> MODEL
    DAO --> DB["tikethub.db<br/>KoneksiDatabase"]
    DB --> MYSQL[("MySQL<br/>db_tikethub")]
```

### Entity Relationship Diagram (ERD)
Lima tabel: `event`, `zona`, `pembeli`, `transaksi`, dan `tiket` (detail transaksi).

![ERD](assets/uml/erd.png)

| Tabel | Isi | Relasi |
|---|---|---|
| `event` | Artis, venue, kota, tanggal, jam, batas early bird | 1 event → banyak zona & transaksi |
| `zona` | Nama zona, kategori (`VIP`/`FESTIVAL`/`EARLY_BIRD`), harga dasar, kuota, terjual | FK `event_id`; `CHECK (terjual <= kuota)` |
| `pembeli` | Nama, email (unik), no HP | 1 pembeli → banyak transaksi |
| `transaksi` | Kode (unik), jumlah tiket, total, status (`LUNAS`/`DIBATALKAN`), waktu | FK `pembeli_id`, `event_id` |
| `tiket` | Kategori, kode kursi, harga, fasilitas | FK `transaksi_id`, `zona_id` |

---

## 📁 Struktur Project

```
TIKETHUB-app/
├── src/
│   ├── tikethub/
│   │   ├── Main.java                 titik masuk aplikasi
│   │   ├── model/                    ← INTI PBO
│   │   │   ├── Tiket.java                abstract class (implements Dicetak)
│   │   │   ├── TiketVIP.java             extends Tiket
│   │   │   ├── TiketFestival.java        extends Tiket
│   │   │   ├── TiketEarlyBird.java       extends TiketFestival
│   │   │   ├── Dicetak.java              interface → cetakETiket()
│   │   │   ├── TiketFactory.java         membuat objek tiket sesuai kategori zona
│   │   │   ├── Kategori.java             enum VIP / FESTIVAL / EARLY_BIRD
│   │   │   └── EventKonser.java, Zona.java, Pembeli.java, Transaksi.java
│   │   ├── service/
│   │   │   ├── TiketService.java         ArrayList<Tiket> keranjang, HashSet cek kursi, transaksi DB
│   │   │   ├── StokManager.java          HashMap<String,Integer> stok per kategori
│   │   │   └── Sesi.java                 siapa yang sedang login (pembeli / admin)
│   │   ├── dao/                      ← JDBC: EventDAO, ZonaDAO, PembeliDAO, TransaksiDAO
│   │   ├── db/KoneksiDatabase.java
│   │   ├── util/Format.java          format Rupiah & tanggal Indonesia
│   │   ├── demo/DemoCollection.java  contoh penggunaan Collection Framework
│   │   └── gui/
│   │       ├── MainFrame.java            navbar + CardLayout
│   │       ├── BerandaPanel.java         daftar event + cari/filter kota
│   │       ├── DetailEventPanel.java     denah venue + daftar zona
│   │       ├── PilihKursiDialog.java     pilih kursi VIP (HashSet)
│   │       ├── CheckoutDialog.java       JTable keranjang + form pembeli
│   │       ├── ETiketDialog.java         e-tiket hasil pembelian
│   │       ├── LoginDialog.java          pop-up login pembeli & admin
│   │       ├── Tema.java                 warna, font, dan warna tier
│   │       ├── komponen/                 PetaVenuePanel, KartuZona, KartuEvent(+Baris), LatarKonser,
│   │       │                             TabelCantik, LabelTier, KodeQR, GambarETiket, Aset, WrapLayout,
│   │       │                             TombolBulat, PanelBulat
│   │       └── admin/                    PanelCrud (abstract) + KelolaEvent, KelolaZona, Transaksi,
│   │                                     Pembeli, Laporan, AdminPanel
│   └── io/nayuki/qrcodegen/          library pembuat QR code (MIT)
├── assets/
│   ├── logo.png
│   ├── poster/                       poster event (ye.jpg, lumina.jpg, revoist.jpg, ...)
│   ├── screenshots/                  gambar tampilan aplikasi (untuk README)
│   └── uml/                          class diagram, arsitektur, ERD (untuk README)
├── lib/                              taruh mysql-connector-j-x.x.x.jar di sini
├── docs/                             laporan proyek
├── database.sql                      skema + data contoh
├── run.bat                           compile & jalankan (Windows)
└── run_cek.bat                       cek JDK & driver JDBC
```

---

## 🧩 Penerapan Konsep PBO

| Konsep | Implementasi |
|---|---|
| **Encapsulation** | Semua atribut model `private` + getter/setter; validasi di `Pembeli.validasi()` (format email & no HP) dan `Tiket.setKodeKursi()` |
| **Inheritance** | `TiketVIP`, `TiketFestival` → `Tiket`; `TiketEarlyBird` → `TiketFestival`; di GUI: 4 halaman admin → `PanelCrud` |
| **Polymorphism** | `hitungHarga()`, `getFasilitas()`, `butuhKursi()`, `bisaDibeli()`, `getHargaNormal()` di-override dan dipanggil lewat variabel bertipe `Tiket` |
| **Abstraction** | `abstract class Tiket`, `interface Dicetak`, `abstract class PanelCrud` |
| **GUI interaktif** | Java Swing: denah venue yang bisa diklik, pemilihan kursi, `JTable`, form, dialog |
| **Event handling** | `ActionListener` pada tombol Pilih, Lanjut ke Pembayaran, Bayar, Tambah/Update/Hapus, Batalkan |

Contoh polymorphism — semua tiket diproses dengan cara yang sama, tetapi harganya dihitung sesuai jenisnya:

```java
ArrayList<Tiket> keranjang = service.buatKeranjang(event, zona, jumlah, kursi);
double total = 0;
for (Tiket t : keranjang) {
    total += t.hitungHarga();   // VIP, Festival, atau Early Bird → rumus berbeda
}
```

---

## 📚 Collection Framework

| Collection | Di mana | Fungsi |
|---|---|---|
| `ArrayList<Tiket>` | `TiketService.buatKeranjang()`, `Transaksi`, `CheckoutDialog` | Menyimpan tiket VIP/Festival/Early Bird secara dinamis |
| `HashMap<String, Integer>` | `StokManager` (dipakai di `DetailEventPanel` & `KelolaZonaPanel`) | Stok per kategori, dicari dengan `get("VIP")` |
| `HashSet<String>` | `PilihKursiDialog`, `ZonaDAO.getKursiTerisi()`, `TiketService.bayar()` | Mencegah kursi yang sama dipilih/dijual dua kali (`add()` & `retainAll()`) |
| `ArrayList<Transaksi>` | `TransaksiDAO.cari()` → `TransaksiPanel` | Riwayat transaksi yang ditampilkan di `JTable` |

---

## 💰 Rumus Harga Tiket (Polymorphism)

| Kelas | `hitungHarga()` | Fasilitas | Khusus |
|---|---|---|---|
| `TiketVIP` | harga dasar × 1,10 (biaya layanan 10%) | kursi bernomor, merchandise, jalur khusus, lounge | `butuhKursi()` = `true` |
| `TiketFestival` | harga dasar + Rp10.000 (biaya admin) | area berdiri, wristband | – |
| `TiketEarlyBird` | `super.hitungHarga()` × 0,75 (diskon 25%) | fasilitas Festival + "harga promo" | `bisaDibeli()` = `false` setelah batas early bird |

**Contoh:** zona *CAT 3* harga dasar Rp1.800.000 → Festival **Rp1.810.000** → Early Bird **Rp1.357.500** (harga normal ditampilkan dicoret).

---

## 🔄 Alur Pembelian

```mermaid
flowchart TD
    A[Beranda] -->|Lihat / Ambil Tiket| B[Detail event & denah venue]
    B -->|klik zona + pilih jumlah| C{Zona VIP?}
    C -->|Ya| D[Pilih kursi]
    C -->|Tidak| E[Checkout]
    D --> E
    E -->|isi nama, email, no HP → Bayar| F{Transaksi database}
    F -->|stok & kursi aman| G[E-tiket ber-QR]
    F -->|stok habis / kursi bentrok| H[Rollback + pesan error]
```

Pembayaran berjalan dalam **satu database transaction**:

1. **Kunci baris zona** dengan `SELECT … FOR UPDATE`, lalu cek sisa stok.
2. **Cek kursi bentrok**: `HashSet` kursi pilihan di-`retainAll()` dengan kursi yang sudah terisi.
3. **Simpan data**: pembeli, transaksi, dan tiket.
4. **Kurangi stok** (`terjual` bertambah) lalu `commit`.
5. Kalau ada langkah yang gagal → **`rollback`**, tidak ada data setengah jadi.

---

## 🗃️ CRUD per Data

| Data | Create | Read (cari / filter) | Update | Delete |
|---|---|---|---|---|
| **Event** | Tambah event + poster | Cari artis/venue, filter kota | Edit data & poster | Hapus (poster ikut terhapus) |
| **Zona & stok** | Tambah zona | Per event + filter kategori | Edit harga/kuota | Hapus, **ditolak** jika sudah ada tiket terjual |
| **Transaksi** | Lewat pembelian | Filter status & event | Batalkan → status `DIBATALKAN`, stok kembali | Hapus |
| **Pembeli** | Otomatis saat checkout | Cari nama/email | Edit data | Hapus |

---

## ✅ Pengujian Black-Box

Data awal dari `database.sql`; skenario dijalankan ke MySQL lewat kelas DAO dan service, tampilan dicek dengan menjalankan aplikasi.

| No | Jenis | Skenario | Hasil yang diharapkan | Status |
|---|---|---|---|---|
| 1 | Read | Cari "ye" di kolom cari | Event *YE Live in Jakarta* tampil | ✅ Berhasil |
| 2 | Read | Filter kota Karawang | Hanya event di Karawang (3 event) | ✅ Berhasil |
| 3 | Read | Filter transaksi status LUNAS | Hanya transaksi LUNAS | ✅ Berhasil |
| 4 | Update | Harga dasar zona VIP jadi Rp400.000 | Harga jual otomatis Rp440.000 | ✅ Berhasil |
| 5 | Update | Ubah venue event Revoist 6.0 | Venue baru tersimpan | ✅ Berhasil |
| 6 | Update | Batas early bird setelah tanggal event | Ditolak, muncul pesan validasi | ✅ Berhasil |
| 7 | Update | Batalkan transaksi TRX-0004 | Status DIBATALKAN, stok kembali +2 | ✅ Berhasil |
| 8 | Delete | Hapus zona yang sudah ada tiket terjual | Ditolak, data aman | ✅ Berhasil |
| 9 | Delete | Hapus zona yang belum terjual | Zona terhapus dari tabel | ✅ Berhasil |
| 10 | Transaksi | Beli kursi A1 yang sudah terjual | Ditolak (anti *double booking*) | ✅ Berhasil |
| 11 | Login | Login admin dengan password salah | Ditolak, muncul pesan | ✅ Berhasil |
| 12 | Login | Login admin `admin` / `admin123` | Menu Kelola Data terbuka | ✅ Berhasil |
| 13 | Early Bird | Beli tiket Early Bird setelah batas tanggal | Tidak bisa dibeli | ✅ Berhasil |

**Hasil: 13 dari 13 skenario berhasil.**

---

## ⚙️ Kustomisasi

| Yang ingin diubah | Lokasi |
|---|---|
| Username/password MySQL | `src/tikethub/db/KoneksiDatabase.java` (`URL`, `USER`, `PASSWORD`) |
| Akun admin | `src/tikethub/service/Sesi.java` (`ADMIN_USER`, `ADMIN_PASS`) |
| Kepudaran ornamen latar | `src/tikethub/gui/komponen/LatarKonser.java` (`KEPUDARAN = 0.70f`) |
| Warna tier | `src/tikethub/gui/Tema.java` (`tierUtama()`, `tierMuda()`, `tierTua()`, `tierGradien()`) |
| Biaya layanan VIP / admin Festival / diskon Early Bird | `TiketVIP.BIAYA_LAYANAN`, `TiketFestival.BIAYA_ADMIN`, `TiketEarlyBird.DISKON` |

### Poster event
Poster disimpan di `assets/poster/`. Nama file dicocokkan dengan kata di nama event, misalnya `ye.jpg` → *YE Live in Jakarta*, `lumina.jpg` → *Lumina Live in Jakarta*, `revoist.jpg` → *Revoist 6.0*. Bisa juga memakai ID event, misalnya `assets/poster/7.png`. Event tanpa poster dibuatkan poster otomatis.

Dari aplikasi: login admin → tab **Event** → pilih baris → isian **Poster** → **Pilih** (JPG/PNG) → **Update**. Gambar disalin ke `assets/poster/{id}.jpg`. Klik **Reset** lalu **Update** untuk kembali ke poster otomatis.

---

## 📄 Lisensi & Kredit

- Kode TiketHub dibuat oleh Kelompok 4 untuk keperluan tugas UAS PBO, dirilis dengan lisensi **MIT** (lihat file `LICENSE`).
- Pembuat QR code: [QR Code generator](https://github.com/nayuki/QR-Code-generator) oleh Project Nayuki, lisensi MIT, berada di `src/io/nayuki/qrcodegen/`.
- Nama event dan data di `database.sql` hanyalah data contoh untuk demo.
