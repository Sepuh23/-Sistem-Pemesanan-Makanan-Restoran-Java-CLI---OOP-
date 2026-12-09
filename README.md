# Sistem Pemesanan Restoran (OOP — Java CLI)

Aplikasi **Sistem Pemesanan Restoran** berbasis *Command-Line Interface* (CLI / Terminal) yang dibangun menggunakan bahasa pemrograman **Java (JDK 21)** dengan penerapan konsep **Object-Oriented Programming (OOP)**. Aplikasi ini mendukung dua peran pengguna di awal program, yaitu **Pelanggan Biasa** dan **Admin Restoran**.

---

## Anggota Kelompok

**Program Studi:** S1 Informatika — 2026

| No | Nama Lengkap | NPM |
| :-: | :--- | :--- |
| 1 | Ahmad Farel | `G1A026023` |
| 2 | Adinda Cahaya Bangsa | `G1A026011` |
| 3 | Anissa Fadhil | `G1A026085` |

---

## Fitur Utama

### 1. Mode Pelanggan Biasa
- Input identitas **Nama Pelanggan** dan **Nomor Meja**.
- **Lihat, Filter Kategori, & Cari Menu** (*Linear Search* berdasarkan kategori dan kata kunci nama).
- **Tambah Pesanan ke Keranjang** lengkap dengan jumlah porsi & catatan khusus (otomatis menggabungkan porsi jika menu & catatan sama).
- **Kelola Keranjang Pesanan** (lihat rincian, ubah jumlah porsi, hapus item, atau kosongkan keranjang).
- **Pembayaran & Cetak Struk** otomatis menghitung Subtotal, Diskon Promo (jika aktif), Pajak PPN, Total Bayar, dan Kembalian.

### 2. Mode Admin Restoran
- Login dengan password Admin (default: `admin123`, dapat diubah oleh Admin).
- **CRUD Daftar Menu Lengkap**: lihat seluruh menu, tambah menu baru, edit menu lengkap (nama, kategori, harga, status), ubah cepat status ketersediaan (`Tersedia` / `HABIS`), dan hapus menu.
- **Pengaturan Restoran**: ubah **Nama Restoran** (otomatis tampil di header & struk), **Tarif Pajak PPN (%)**, **Diskon Promo (%)**, dan **Password Admin**.
- **Laporan Penjualan & Riwayat Transaksi**: daftar seluruh transaksi yang sudah dibayar, akumulasi total pendapatan, cetak ulang struk berdasarkan ID transaksi, dan reset riwayat.
- **Mode Kasir Admin**: mengelola keranjang pesanan aktif dan memproses pembayaran langsung dari Panel Admin.

---

## Konsep OOP yang Diterapkan

| Konsep OOP | Penerapan di Program |
| :--- | :--- |
| **Encapsulation** | Atribut pada `MenuItem`, `PesananItem`, dan `SistemPemesananRestoran` bersifat `private` dengan akses melalui *Getter/Setter* ber-validasi. |
| **Abstraction (Interface)** | `ui.RestoranService` menjadi kontrak penghubung antara logika bisnis (`SistemPemesananRestoran`) dan antarmuka terminal (`RestoranCLI`). |
| **Polymorphism** | *Constructor Overloading* pada `MenuItem` & `PesananItem`, *Method Overriding* (`toString()`), serta implementasi `interface RestoranService`. |
| **Association / Composition** | `PesananItem` memiliki objek `MenuItem` (*has-a*), dan `SistemPemesananRestoran` mengelola koleksi `List<MenuItem>`, `List<PesananItem>`, serta `List<TransaksiData>`. |

---

## Struktur Direktori Proyek

```text
sistem-pemesanan-restoran-oop/
├── src/
│   ├── MenuItem.java                  # Model objek item menu restoran
│   ├── PesananItem.java               # Model objek item pesanan di keranjang
│   ├── SistemPemesananRestoran.java   # Logika bisnis utama & entry point (main)
│   └── ui/
│       ├── RestoranService.java       # Interface kontrak bisnis <-> UI + DTO record
│       └── RestoranCLI.java           # Antarmuka interaktif terminal (Pelanggan & Admin)
├── docs/
│   ├── flowchart-sistem.png           # Flowchart alur lengkap sistem
│   ├── pseudocode.md                  # Pseudocode algoritma utama program
│   └── hasil-pengujian.pdf            # Dokumen hasil pengujian program
├── laporan/
│   └── Laporan_UAS_Restoran.pdf       # Laporan proyek UAS OOP
├── presentasi/
│   ├── Slide_Presentasi_Restoran.pptx # Slide presentasi proyek
│   └── demo-aplikasi.mp4              # Video demo aplikasi
├── .gitignore
└── README.md
```

---

## Flowchart & Pseudocode

- **Pseudocode lengkap**: lihat [docs/pseudocode.md](docs/pseudocode.md)
- **Flowchart sistem**:

![Flowchart Sistem Pemesanan Restoran](docs/flowchart-sistem.png)

---

## Cara Menjalankan Program

### Prasyarat
- **Java Development Kit (JDK) 21** atau lebih baru (`javac` dan `java` tersedia di terminal).

### Compile & Run
Jalankan perintah berikut dari folder root proyek:

```bash
# 1. Compile seluruh file sumber Java ke folder out/
mkdir -p out
javac -d out src/*.java src/ui/*.java

# 2. Jalankan aplikasi di terminal
java -cp out SistemPemesananRestoran
```

### Akses Default
- **Pelanggan Biasa**: Pilih menu `1` pada layar awal (tanpa password).
- **Admin Restoran**: Pilih menu `2` pada layar awal, lalu masukkan password default: `admin123`.
