# 🍽️ Sistem Pemesanan Makanan Restoran (Java CLI - OOP)

Aplikasi berbasis **Command Line Interface (CLI)** menggunakan bahasa pemrograman **Java** dengan pendekatan **Object-Oriented Programming (OOP)** untuk mengelola operasional pemesanan makanan restoran. Proyek ini disusun untuk memenuhi **Project Akhir Mata Kuliah Pengantar Pemrograman (Semester 1 — Program Studi Informatika)**.

---

## 📋 Daftar Isi
- [Anggota Kelompok](#-anggota-kelompok)
- [Fitur Utama](#-fitur-utama--pemenuhan-ketentuan-teknis)
- [Struktur Direktori](#-struktur-direktori)
- [Prasyarat & Cara Menjalankan](#-prasyarat--cara-menjalankan)
- [Dokumentasi & Lampiran](#-dokumentasi--lampiran)
- [Konsep OOP yang Diterapkan](#-konsep-oop-yang-diterapkan)

---

## 👥 Anggota Kelompok

| No | Nama Mahasiswa | NPM | Peran & Fokus Kontribusi |
| :--- | :--- | :--- | :--- |
| 1 | [Nama Anggota 1] | [NPM 1] | Model Class (`MenuItem`, `PesananItem`) & Logika Stok |
| 2 | [Nama Anggota 2] | [NPM 2] | Operasi CRUD Pesanan & Validasi Input `Scanner` |
| 3 | [Nama Anggota 3] | [NPM 3] | Algoritma Pencarian, Pengurutan & Laporan Rekapitulasi |

---

## ✨ Fitur Utama & Pemenuhan Ketentuan Teknis

- **📦 Manajemen Menu & Stok** — Menampilkan daftar menu serta menambah item menu baru beserta pengelolaan stok otomatis.
- **🛒 CRUD Pesanan Lengkap**
  - **Create:** Tambah pesanan (`ORD-XXX`)
  - **Read:** Tampilkan daftar pesanan aktif
  - **Update:** Ubah jumlah porsi (dengan penyesuaian stok otomatis)
  - **Delete:** Hapus pesanan (dengan pergeseran indeks array)
- **🔍 Algoritma Pencarian (*Linear Search*)** — Pencarian pesanan secara *case-insensitive* berdasarkan kode pesanan atau kata kunci nama menu.
- **🔃 Algoritma Pengurutan (*Bubble Sort*)** — Mengurutkan daftar pesanan berdasarkan subtotal (termurah → termahal maupun sebaliknya).
- **🧾 Perhitungan & Rekapitulasi Transaksi**
  - Kalkulasi otomatis subtotal
  - Diskon **10%** untuk pembelian ≥ **Rp100.000**
  - Pajak restoran **10%**
  - Total tagihan & nominal kembalian
- **✅ Validasi Input Ketat** — Pencegahan *input mismatch* pada `Scanner` dan pembatasan rentang nilai masukan.

---

## 📁 Struktur Direktori

```text
sistem-pemesanan-restoran-oop/
├── src/
│   ├── MenuItem.java                        # Model entitas menu restoran (enkapsulasi & stok)
│   ├── PesananItem.java                     # Model entitas item pesanan & kalkulasi subtotal
│   └── SistemPemesananRestoran.java         # Main class, array manager, CRUD, search, sort & laporan
├── docs/
│   ├── flowchart-sistem.png                 # Diagram alir utama & fitur CRUD/Search/Sort
│   ├── pseudocode.md                        # Pseudocode algoritma utama
│   └── hasil-pengujian.pdf                  # Screenshot uji coba & validasi input
├── laporan/
│   └── Laporan_UAS_Restoran_KelompokX.pdf   # Laporan lengkap (Bab I–V + Lampiran)
├── presentasi/
│   ├── Slide_Presentasi_Restoran.pptx       # Slide presentasi kelompok
│   └── demo-aplikasi.mp4                    # Video demonstrasi (durasi 3–5 menit)
└── README.md                                # Dokumentasi utama repositori (file ini)
```

---

## ⚙️ Prasyarat & Cara Menjalankan

**Prasyarat:**
- **Java Development Kit (JDK)** versi **8** atau lebih baru
- Terminal / Command Prompt

**Langkah menjalankan:**

1. **Clone repositori:**
   ```bash
   git clone [https://github.com/Sepuh23/sistem-pemesanan-restoran-oop.git](https://github.com/Sepuh23/sistem-pemesanan-restoran-oop.git)
   cd sistem-pemesanan-restoran-oop
   ```

2. **Kompilasi seluruh file Java:**
   ```bash
   javac src/*.java -d out
   ```

3. **Jalankan aplikasi:**
   ```bash
   java -cp out SistemPemesananRestoran
   ```

4. **Ikuti menu interaktif** yang muncul pada terminal untuk mengelola pesanan.

---

## 📚 Dokumentasi & Lampiran

| Kategori | File | Deskripsi |
| :--- | :--- | :--- |
| 📊 Diagram | [`docs/flowchart-sistem.png`](docs/flowchart-sistem.png) | Diagram alir utama & fitur CRUD/Search/Sort |
| 📝 Pseudocode | [`docs/pseudocode.md`](docs/pseudocode.md) | Pseudocode algoritma utama |
| 🧪 Pengujian | [`docs/hasil-pengujian.pdf`](docs/hasil-pengujian.pdf) | Screenshot uji coba & validasi input |
| 📄 Laporan | [`laporan/Laporan_UAS_Restoran_KelompokX.pdf`](laporan/Laporan_UAS_Restoran_KelompokX.pdf) | Laporan lengkap (Bab I–V + Lampiran) |
| 🎞️ Presentasi | [`presentasi/Slide_Presentasi_Restoran.pptx`](presentasi/Slide_Presentasi_Restoran.pptx) | Slide presentasi kelompok |
| 🎥 Demo | [`presentasi/demo-aplikasi.mp4`](presentasi/demo-aplikasi.mp4) | Video demonstrasi (3–5 menit) |

---

## 🧠 Konsep OOP yang Diterapkan

| Konsep | Implementasi |
| :--- | :--- |
| **Enkapsulasi** | Field `private` + getter/setter pada `MenuItem` dan `PesananItem` |
| **Abstraksi** | Class model merepresentasikan entitas nyata (menu, item pesanan) |
| **Modularitas** | Pemisahan tanggung jawab antar class (`MenuItem`, `PesananItem`, `SistemPemesananRestoran`) |
| **Array Manager** | Penyimpanan data menggunakan array dengan operasi CRUD manual (tanpa `ArrayList`) |

---

## 📌 Catatan

- Proyek ini dibuat untuk keperluan **akademik** (UAS Semester 1).
- Silakan gunakan sebagai referensi pembelajaran dengan tetap menjaga integritas akademik.
- Untuk pertanyaan atau diskusi, silakan buka **Issue** pada repositori ini.

---

<p align="center">
  <i>Dibuat dengan ☕ dan semangat belajar OOP</i><br>
  <b>Program Studi Informatika — Semester 1</b>
</p>
