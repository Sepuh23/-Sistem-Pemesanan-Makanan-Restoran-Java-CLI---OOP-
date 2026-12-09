# Pseudocode — Sistem Pemesanan Restoran (OOP - CLI)

Dokumen ini menjabarkan alur algoritma (pseudocode) dari seluruh modul utama pada aplikasi **Sistem Pemesanan Restoran** berbasis *Object-Oriented Programming* (Java CLI) dengan dua peran pengguna: **Pelanggan Biasa** dan **Admin Restoran**.

---

## 1. Struktur Kelas & Data Utama

```text
CLASS MenuItem
    PRIVATE id        : Integer
    PRIVATE nama      : String
    PRIVATE kategori  : String
    PRIVATE harga     : Double
    PRIVATE tersedia  : Boolean

    CONSTRUCTOR MenuItem(id, nama, kategori, harga, tersedia)
        IF nama kosong THEN
            THROW Error("Nama menu tidak boleh kosong")
        END IF
        IF harga < 0 THEN
            THROW Error("Harga menu tidak boleh negatif")
        END IF
        IF kategori kosong THEN
            kategori <- "Umum"
        END IF
        SIMPAN semua atribut ke objek
    END CONSTRUCTOR
END CLASS

CLASS PesananItem
    PRIVATE menuItem  : MenuItem
    PRIVATE jumlah    : Integer
    PRIVATE catatan   : String

    FUNCTION hitungSubtotal() : Double
        RETURN menuItem.harga * jumlah
    END FUNCTION
END CLASS
```

---

## 2. Algoritma Utama (Pemilihan Peran Akses)

```text
PROGRAM SistemPemesananRestoran
    INISIALISASI daftarMenu       <- 8 menu default (Makanan, Minuman, Dessert)
    INISIALISASI daftarPesanan    <- List kosong
    INISIALISASI riwayatTransaksi <- List kosong
    INISIALISASI namaRestoran     <- "RESTORAN NUSANTARA"
    INISIALISASI persenPajak      <- 10.0
    INISIALISASI persenDiskon     <- 0.0
    INISIALISASI passwordAdmin    <- "admin123"

    aplikasiBerjalan <- TRUE
    WHILE aplikasiBerjalan == TRUE DO
        TAMPILKAN Menu Pilih Akses:
            1. Pelanggan Biasa
            2. Admin Restoran
            0. Keluar Aplikasi
        INPUT peran

        SWITCH peran
            CASE 1:
                PANGGIL jalankanModePelanggan()
            CASE 2:
                PANGGIL prosesLoginAdmin()
            CASE 0:
                aplikasiBerjalan <- FALSE
                TAMPILKAN "Terima kasih telah menggunakan Sistem Pemesanan Restoran!"
            DEFAULT:
                TAMPILKAN "Pilihan tidak valid"
        END SWITCH
    END WHILE
END PROGRAM
```

---

## 3. Algoritma Pencarian Menu (*Linear Search*)

### 3.1. Pencarian Menu Berdasarkan ID (`cariMenuById`)
```text
FUNCTION cariMenuById(idDicari : Integer) : MenuItem
    FOR EACH item IN daftarMenu DO
        IF item.id == idDicari THEN
            RETURN item
        END IF
    END FOR
    RETURN NULL
END FUNCTION
```

### 3.2. Pencarian & Filter Menu Berdasarkan Kategori dan Kata Kunci Nama
```text
PROCEDURE filterDanCariMenu(kategoriInput : String, kataKunci : String)
    hasilFilter <- List kosong
    kataKunci   <- ubahKeHurufKecil(kataKunci)

    FOR EACH menu IN daftarMenu DO
        cocokKategori <- (kategoriInput kosong) OR (kategoriInput == "Semua")
                         OR (menu.kategori sama persis dengan kategoriInput)
        cocokNama     <- (kataKunci kosong)
                         OR (ubahKeHurufKecil(menu.nama) mengandung kataKunci)

        IF cocokKategori AND cocokNama THEN
            TAMBAHKAN menu KE hasilFilter
        END IF
    END FOR

    TAMPILKAN tabel hasilFilter
END PROCEDURE
```

---

## 4. Algoritma Mode Pelanggan Biasa

### 4.1. Tambah Pesanan ke Keranjang (`tambahPesanan`)
```text
PROCEDURE tambahPesanan(idMenu : Integer, jumlah : Integer, catatan : String)
    menu <- cariMenuById(idMenu)

    IF menu == NULL THEN
        THROW Error("Menu tidak ditemukan")
    END IF
    IF menu.tersedia == FALSE THEN
        THROW Error("Maaf, menu sedang habis")
    END IF
    IF jumlah <= 0 THEN
        THROW Error("Jumlah pesanan minimal 1")
    END IF

    // Cek apakah menu dengan catatan yang sama sudah ada di keranjang
    FOR EACH item IN daftarPesanan DO
        IF item.menuItem.id == idMenu AND item.catatan == catatan THEN
            item.jumlah <- item.jumlah + jumlah
            RETURN
        END IF
    END FOR

    // Jika belum ada, buat baris PesananItem baru
    TAMBAHKAN PesananItem(menu, jumlah, catatan) KE daftarPesanan
END PROCEDURE
```

### 4.2. Perhitungan Subtotal, Diskon, PPN & Total Bayar
```text
FUNCTION hitungSubtotalPesanan() : Double
    total <- 0
    FOR EACH item IN daftarPesanan DO
        total <- total + item.hitungSubtotal()
    END FOR
    RETURN total
END FUNCTION

FUNCTION hitungDiskon() : Double
    RETURN hitungSubtotalPesanan() * (persenDiskon / 100.0)
END FUNCTION

FUNCTION hitungPajak() : Double
    setelahDiskon <- hitungSubtotalPesanan() - hitungDiskon()
    RETURN setelahDiskon * (persenPajak / 100.0)
END FUNCTION

FUNCTION hitungTotalBayar() : Double
    RETURN (hitungSubtotalPesanan() - hitungDiskon()) + hitungPajak()
END FUNCTION
```

### 4.3. Pembayaran, Cetak Struk & Simpan Riwayat Transaksi
```text
PROCEDURE prosesPembayaran(uangBayar : Double)
    IF daftarPesanan kosong THEN
        THROW Error("Keranjang pesanan masih kosong")
    END IF

    subtotal   <- hitungSubtotalPesanan()
    diskon     <- hitungDiskon()
    pajak      <- hitungPajak()
    totalBayar <- hitungTotalBayar()

    IF uangBayar < totalBayar THEN
        THROW Error("Uang pembayaran kurang dari total tagihan")
    END IF

    kembalian <- uangBayar - totalBayar
    idTrx     <- nextTransaksiId
    nextTransaksiId <- nextTransaksiId + 1

    SUSUN teksStruk berisi No. Struk, Waktu, Pelanggan, Meja,
          daftar item pesanan, Subtotal, Diskon (jika > 0%),
          PPN, Total Bayar, Tunai, dan Kembalian

    SIMPAN TransaksiData(idTrx, waktu, namaPelanggan, nomorMeja,
                         totalPorsi, totalBayar, teksStruk) KE riwayatTransaksi
    TAMPILKAN teksStruk
    KOSONGKAN daftarPesanan
END PROCEDURE
```

---

## 5. Algoritma Mode Admin Restoran

### 5.1. Autentikasi Login Admin
```text
PROCEDURE prosesLoginAdmin()
    INPUT password
    IF password kosong THEN
        RETURN
    END IF

    IF password == passwordAdmin THEN
        TAMPILKAN "Login Admin berhasil"
        PANGGIL jalankanModeAdmin()
    ELSE
        TAMPILKAN "Password Admin salah! Akses ditolak."
    END IF
END PROCEDURE
```

### 5.2. Kelola Menu (CRUD) & Pengaturan Restoran
```text
PROCEDURE jalankanModeAdmin()
    diMenuAdmin <- TRUE
    WHILE diMenuAdmin == TRUE DO
        TAMPILKAN Panel Kontrol Admin (Info Restoran, PPN, Diskon, Pendapatan)
        INPUT pilihanAdmin

        SWITCH pilihanAdmin
            CASE 1: TAMPILKAN semua daftarMenu
            CASE 2: INPUT nama, kategori, harga, tersedia
                    TAMBAHKAN MenuItem(nextMenuId++, nama, kategori, harga, tersedia) KE daftarMenu
            CASE 3: INPUT idMenu
                    target <- cariMenuById(idMenu)
                    IF target != NULL THEN
                        PERBARUI nama, kategori, harga, tersedia pada target
                    END IF
            CASE 4: INPUT idMenu
                    target <- cariMenuById(idMenu)
                    IF target != NULL THEN
                        target.tersedia <- NOT target.tersedia
                    END IF
            CASE 5: INPUT idMenu
                    HAPUS menu dari daftarMenu berdasarkan idMenu
                    HAPUS item terkait dari daftarPesanan (perulangan mundur)
            CASE 6: SUB-MENU Pengaturan Restoran:
                    Ubah namaRestoran / persenPajak / persenDiskon / passwordAdmin
            CASE 7: TAMPILKAN riwayatTransaksi & hitungTotalPendapatan()
                    (Opsional: Linear Search transaksi by ID untuk cetak ulang struk)
            CASE 8: Jalankan Mode Kasir Admin (kelola pesanan aktif & pembayaran)
            CASE 0: diMenuAdmin <- FALSE   // Logout kembali ke Pemilihan Peran
        END SWITCH
    END WHILE
END PROCEDURE
```

---

## 6. Algoritma Validasi Input Angka (Anti-Crash)

```text
FUNCTION bacaInt(prompt : String) : Integer
    WHILE TRUE DO
        TAMPILKAN prompt
        INPUT teks
        TRY
            nilai <- konversiKeInteger(teks)
            RETURN nilai
        CATCH NumberFormatException
            TAMPILKAN "Input harus berupa angka bulat. Silakan coba lagi."
        END TRY
    END WHILE
END FUNCTION
```
