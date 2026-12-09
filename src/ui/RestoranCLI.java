package ui;

import ui.RestoranService.MenuData;
import ui.RestoranService.PesananData;
import ui.RestoranService.TransaksiData;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

/**
 * ============================================================================
 * KELAS UI: RestoranCLI (Package: ui)
 * ============================================================================
 * Fungsi Kelas:
 * Mengatur seluruh interaksi pengguna melalui Terminal (Command-Line Interface),
 * mulai dari pemilihan peran (Pelanggan Biasa / Admin Restoran), penampilan tabel,
 * pembacaan input keyboard dengan validasi, hingga pencetakan struk & laporan.
 *
 * Konsep OOP & Struktur Program:
 * - Separation of Concerns (Pemisahan Tanggung Jawab):
 *   Kelas ini khusus mengurus tampilan & input terminal, sedangkan seluruh
 *   perhitungan dan penyimpanan data dipanggil lewat interface 'RestoranService'.
 * - Menggunakan perulangan 'while' untuk menjaga menu tetap berjalan sampai user memilih 0,
 *   serta percabangan 'switch-case' & 'if-else' untuk mengarahkan pilihan fitur.
 * ============================================================================
 */
public final class RestoranCLI {

    // Referensi ke interface layanan restoran (Polymorphism / Dependency Injection)
    private final RestoranService service;
    private final Scanner scanner;

    public RestoranCLI(RestoranService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ==================== LAYAR AWAL: PEMILIHAN PERAN ====================

    /**
     * Alur Algoritma Utama Aplikasi CLI:
     * 1. Jalankan perulangan 'while (aplikasiBerjalan)' agar program terus aktif.
     * 2. Tampilkan menu pemilihan akses (1 = Pelanggan Biasa, 2 = Admin, 0 = Keluar).
     * 3. Gunakan percabangan 'switch' untuk mengarahkan ke sub-menu sesuai peran.
     * 4. Jika memilih 0, ubah 'aplikasiBerjalan = false' sehingga perulangan berhenti.
     */
    public void mulai() {
        boolean aplikasiBerjalan = true;
        while (aplikasiBerjalan) {
            cetakMenuPemilihanPeran();
            int peran = bacaInt("Pilih akses masuk (0-2): ");

            switch (peran) {
                case 1 -> jalankanModePelanggan();
                case 2 -> prosesLoginAdmin();
                case 0 -> {
                    aplikasiBerjalan = false;
                    System.out.println("\n+--------------------------------------------------------------+");
                    System.out.println("|   Terima kasih telah menggunakan Sistem Pemesanan Restoran!  |");
                    System.out.println("+--------------------------------------------------------------+");
                }
                default -> System.out.println("[!] Pilihan tidak valid. Pilih 1 (Pelanggan), 2 (Admin), atau 0 (Keluar).");
            }
        }
    }

    private void cetakMenuPemilihanPeran() {
        String judulResto = potongTeks(service.getNamaRestoran().toUpperCase(Locale.ROOT), 58);
        String infoTarif = String.format(Locale.US, "PPN: %s%% | Diskon Promo: %s%%",
                formatPersen(service.getPersenPajak()),
                formatPersen(service.getPersenDiskon()));

        System.out.println("\n+==============================================================+");
        System.out.printf("| %-60s |%n", tengahkanTeks(judulResto, 60));
        System.out.printf("| %-60s |%n", tengahkanTeks("SISTEM PEMESANAN RESTORAN (CLI - OOP)", 60));
        System.out.printf("| %-60s |%n", tengahkanTeks(infoTarif, 60));
        System.out.println("+==============================================================+");
        System.out.println("| PILIH AKSES MASUK:                                           |");
        System.out.println("| 1. Pelanggan Biasa  (Lihat Menu, Pesan & Bayar)              |");
        System.out.println("| 2. Admin Restoran   (Atur Menu, Harga, Pajak, Diskon, dll.)  |");
        System.out.println("| 0. Keluar Aplikasi                                           |");
        System.out.println("+==============================================================+");
    }

    // ==================== MODE 1: PELANGGAN BIASA ====================

    /**
     * Alur Algoritma Mode Pelanggan Biasa:
     * 1. Meminta input nama pelanggan dan nomor meja di awal.
     * 2. Menjalankan perulangan menu pelanggan (1 s.d. 6, atau 0 untuk kembali).
     * 3. Blok 'try-catch' menangkap pesan error validasi dari logika bisnis
     *    (misal menu habis atau uang kurang) agar aplikasi tidak berhenti mendadak.
     */
    private void jalankanModePelanggan() {
        System.out.println("\n--- Masuk sebagai Pelanggan Biasa ---");
        inputDataPelangganAwal();

        boolean diMenuPelanggan = true;
        while (diMenuPelanggan) {
            cetakHeaderMenuPelanggan();
            int pilihan = bacaInt("Pilih menu pelanggan (0-6): ");

            try {
                switch (pilihan) {
                    case 1 -> menuLihatDaftarMenu();
                    case 2 -> menuTambahPesanan();
                    case 3 -> cetakKeranjangPesanan();
                    case 4 -> menuUbahAtauHapusPesanan();
                    case 5 -> menuUbahPelanggan();
                    case 6 -> menuPembayaran(true);
                    case 0 -> diMenuPelanggan = false;
                    default -> System.out.println("[!] Pilihan tidak tersedia. Pilih angka 0 sampai 6.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
                System.out.println("[!] Gagal: " + e.getMessage());
            }
        }
    }

    private void cetakHeaderMenuPelanggan() {
        int jumlahPorsi = hitungTotalPorsiKeranjang();
        String ringkasanTotal = formatRupiah(service.hitungTotalBayar());

        System.out.println("\n+----------------------- MENU PELANGGAN -----------------------+");
        System.out.printf("| Pelanggan : %-24s | Meja : %-14d |%n",
                potongTeks(service.getNamaPelanggan(), 24), service.getNomorMeja());
        System.out.printf("| Keranjang : %-3d porsi                | Total: %-14s |%n",
                jumlahPorsi, ringkasanTotal);
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("| 1. Lihat Daftar Menu (Semua / Filter Kategori / Cari)        |");
        System.out.println("| 2. Tambah Pesanan ke Keranjang                               |");
        System.out.println("| 3. Lihat Keranjang Pesanan                                   |");
        System.out.println("| 4. Ubah Jumlah / Hapus Item Pesanan                          |");
        System.out.println("| 5. Ubah Nama Pelanggan / Nomor Meja                          |");
        System.out.println("| 6. Pembayaran & Cetak Struk                                  |");
        System.out.println("| 0. Kembali ke Pemilihan Peran (Ganti Pelanggan / Admin)      |");
        System.out.println("+--------------------------------------------------------------+");
    }

    // ==================== MODE 2: ADMIN RESTORAN ====================

    /**
     * Alur Algoritma Login Admin:
     * 1. Membaca input password dari terminal.
     * 2. Jika kosong (tekan Enter), batalkan login dan kembali ke menu awal.
     * 3. Cek kecocokan password melalui service.verifikasiPasswordAdmin(pass).
     * 4. Jika cocok -> masuk ke Panel Kontrol Admin; jika salah -> tolak akses.
     */
    private void prosesLoginAdmin() {
        System.out.println("\n--- Login Admin Restoran ---");
        System.out.print("Masukkan Password Admin (default: admin123) [Enter = batal]: ");
        String pass = scanner.nextLine().trim();
        if (pass.isEmpty()) {
            return;
        }
        if (!service.verifikasiPasswordAdmin(pass)) {
            System.out.println("[!] Password Admin salah! Akses ditolak.");
            return;
        }
        System.out.println("[OK] Login Admin berhasil. Selamat datang di Panel Kontrol Admin!");
        jalankanModeAdmin();
    }

    /**
     * Perulangan utama Panel Kontrol Admin untuk mengelola seluruh data restoran.
     */
    private void jalankanModeAdmin() {
        boolean diMenuAdmin = true;
        while (diMenuAdmin) {
            cetakHeaderMenuAdmin();
            int pilihan = bacaInt("Pilih menu admin (0-8): ");

            try {
                switch (pilihan) {
                    case 1 -> cetakTabelMenu(service.ambilDaftarMenu(), "DAFTAR SELURUH MENU RESTORAN");
                    case 2 -> adminTambahMenuBaru();
                    case 3 -> adminEditMenuLengkap();
                    case 4 -> adminToggleStatusMenu();
                    case 5 -> adminHapusMenu();
                    case 6 -> adminPengaturanRestoran();
                    case 7 -> adminLaporanTransaksi();
                    case 8 -> adminKelolaPesananKasir();
                    case 0 -> {
                        diMenuAdmin = false;
                        System.out.println("[i] Logout Admin berhasil.");
                    }
                    default -> System.out.println("[!] Pilihan tidak tersedia. Pilih angka 0 sampai 8.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
                System.out.println("[!] Gagal: " + e.getMessage());
            }
        }
    }

    private void cetakHeaderMenuAdmin() {
        int totalMenu = service.ambilDaftarMenu().size();
        int totalTrx = service.ambilRiwayatTransaksi().size();
        String pendapatan = formatRupiah(service.hitungTotalPendapatan());

        System.out.println("\n+==================== PANEL KONTROL ADMIN =====================+");
        System.out.printf("| Restoran  : %-24s | Jumlah Menu: %-8d |%n",
                potongTeks(service.getNamaRestoran(), 24), totalMenu);
        System.out.printf("| PPN       : %-7s | Diskon: %-7s | Transaksi  : %-7d |%n",
                formatPersen(service.getPersenPajak()) + "%",
                formatPersen(service.getPersenDiskon()) + "%",
                totalTrx);
        System.out.printf("| Total Pendapatan Terkumpul : %-31s |%n", pendapatan);
        System.out.println("+--------------------------------------------------------------+");
        System.out.println("| 1. Lihat Semua Daftar Menu                                   |");
        System.out.println("| 2. Tambah Menu Baru                                          |");
        System.out.println("| 3. Edit Menu Lengkap (Nama, Kategori, Harga, Status)         |");
        System.out.println("| 4. Ubah Cepat Status Ketersediaan Menu (Tersedia / Habis)    |");
        System.out.println("| 5. Hapus Menu dari Daftar                                    |");
        System.out.println("| 6. Pengaturan Restoran (Nama, Pajak %, Diskon %, Password)   |");
        System.out.println("| 7. Laporan Penjualan & Riwayat Struk Transaksi               |");
        System.out.println("| 8. Mode Kasir Admin (Kelola Pesanan Aktif & Pembayaran)      |");
        System.out.println("| 0. Logout Admin (Kembali ke Pemilihan Peran)                 |");
        System.out.println("+==============================================================+");
    }

    /**
     * Form input CLI untuk menambahkan menu makanan/minuman baru oleh Admin.
     */
    private void adminTambahMenuBaru() {
        System.out.println("\n--- Tambah Menu Restoran Baru ---");
        System.out.print("Nama Menu Baru [Enter = batal] : ");
        String nama = scanner.nextLine().trim();
        if (nama.isEmpty()) {
            return;
        }
        System.out.print("Kategori (Makanan/Minuman/Dessert/dll.) : ");
        String kategori = scanner.nextLine().trim();
        double harga = bacaDouble("Harga (Rp)                              : ");
        System.out.print("Langsung tersedia? (y/n) [Enter = y]    : ");
        String statusInput = scanner.nextLine().trim();
        boolean tersedia = statusInput.isEmpty() || !"n".equalsIgnoreCase(statusInput);

        service.tambahMenu(nama, kategori, harga, tersedia);
        System.out.println("[OK] Menu baru \"" + nama + "\" (" + formatRupiah(harga) + ") berhasil ditambahkan!");
    }

    /**
     * Alur Algoritma Edit Menu Lengkap (Admin):
     * 1. Tampilkan daftar menu lalu minta ID menu yang akan diubah.
     * 2. Cari data menu saat ini dengan cariMenuDataById(id).
     * 3. Untuk setiap atribut (Nama, Kategori, Harga, Status):
     *    Jika Admin langsung menekan Enter (kosong), pertahankan nilai lama;
     *    jika Admin mengetik nilai baru, gunakan nilai baru tersebut.
     * 4. Simpan perubahan lewat service.editMenu(...).
     */
    private void adminEditMenuLengkap() {
        cetakTabelMenu(service.ambilDaftarMenu(), "PILIH MENU UNTUK DIEDIT");
        int id = bacaInt("Masukkan ID Menu yang ingin diedit (0 untuk batal): ");
        if (id == 0) {
            return;
        }
        MenuData lama = service.cariMenuDataById(id);
        if (lama == null) {
            System.out.println("[!] Menu dengan ID " + id + " tidak ditemukan.");
            return;
        }

        System.out.println("\n--- Edit Menu ID #" + lama.id() + " (Tekan Enter jika tidak ingin mengubah kolom) ---");
        System.out.print("Nama Menu [" + lama.nama() + "] : ");
        String inputNama = scanner.nextLine().trim();
        String namaBaru;
        if (inputNama.isEmpty()) {
            namaBaru = lama.nama();
        } else {
            namaBaru = inputNama;
        }

        System.out.print("Kategori  [" + lama.kategori() + "] : ");
        String inputKat = scanner.nextLine().trim();
        String kategoriBaru;
        if (inputKat.isEmpty()) {
            kategoriBaru = lama.kategori();
        } else {
            kategoriBaru = inputKat;
        }

        double hargaBaru = bacaDoubleOpsional(
                "Harga Rp  [" + Math.round(lama.harga()) + "] : ",
                lama.harga()
        );

        String labelStatusLama = lama.tersedia() ? "Tersedia (y)" : "Habis (n)";
        System.out.print("Status Tersedia? (y/n) [Saat ini: " + labelStatusLama + "] : ");
        String inputStatus = scanner.nextLine().trim();
        boolean tersediaBaru;
        if (inputStatus.isEmpty()) {
            tersediaBaru = lama.tersedia();
        } else {
            tersediaBaru = "y".equalsIgnoreCase(inputStatus);
        }

        service.editMenu(id, namaBaru, kategoriBaru, hargaBaru, tersediaBaru);
        System.out.println("[OK] Menu ID #" + id + " berhasil diperbarui!");
    }

    private void adminToggleStatusMenu() {
        cetakTabelMenu(service.ambilDaftarMenu(), "UBAH STATUS KETERSEDIAAN MENU");
        int id = bacaInt("Masukkan ID Menu (0 untuk batal): ");
        if (id != 0) {
            boolean kiniTersedia = service.toggleStatusMenu(id);
            String teksStatus = kiniTersedia ? "Tersedia" : "HABIS";
            System.out.println("[OK] Status menu ID #" + id + " diubah menjadi: " + teksStatus);
        }
    }

    private void adminHapusMenu() {
        cetakTabelMenu(service.ambilDaftarMenu(), "HAPUS MENU DARI RESTORAN");
        int id = bacaInt("Masukkan ID Menu yang akan dihapus (0 untuk batal): ");
        if (id == 0) {
            return;
        }
        MenuData target = service.cariMenuDataById(id);
        if (target == null) {
            System.out.println("[!] Menu dengan ID " + id + " tidak ditemukan.");
            return;
        }
        System.out.print("Yakin ingin menghapus menu \"" + target.nama() + "\" secara permanen? (y/n): ");
        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
            MenuData dihapus = service.hapusMenuById(id);
            System.out.println("[OK] Menu \"" + dihapus.nama() + "\" berhasil dihapus.");
        } else {
            System.out.println("[i] Penghapusan dibatalkan.");
        }
    }

    /**
     * Sub-menu pengaturan sistem restoran oleh Admin (Nama Restoran, Pajak, Diskon, Password).
     */
    private void adminPengaturanRestoran() {
        boolean diPengaturan = true;
        while (diPengaturan) {
            System.out.println("\n+------------------- PENGATURAN RESTORAN ----------------------+");
            System.out.printf("| 1. Ubah Nama Restoran        (Saat ini: %-19s) |%n",
                    potongTeks(service.getNamaRestoran(), 19));
            System.out.printf("| 2. Ubah Tarif Pajak PPN      (Saat ini: %-19s) |%n",
                    formatPersen(service.getPersenPajak()) + "%");
            System.out.printf("| 3. Ubah Diskon Promo         (Saat ini: %-19s) |%n",
                    formatPersen(service.getPersenDiskon()) + "%");
            System.out.println("| 4. Ubah Password Admin                                       |");
            System.out.println("| 0. Kembali ke Panel Admin                                    |");
            System.out.println("+--------------------------------------------------------------+");

            int sub = bacaInt("Pilih pengaturan (0-4): ");
            switch (sub) {
                case 1 -> {
                    System.out.print("Masukkan Nama Restoran baru: ");
                    String namaBaru = scanner.nextLine().trim();
                    service.setNamaRestoran(namaBaru);
                    System.out.println("[OK] Nama restoran diubah menjadi: " + service.getNamaRestoran());
                }
                case 2 -> {
                    double pajakBaru = bacaPersen("Masukkan Tarif PPN baru (0 - 100, contoh 10 atau 11): ");
                    service.setPersenPajak(pajakBaru);
                    System.out.println("[OK] Tarif PPN diubah menjadi: " + formatPersen(pajakBaru) + "%");
                }
                case 3 -> {
                    double diskonBaru = bacaPersen("Masukkan Diskon Promo baru (0 - 100, 0 untuk nonaktif): ");
                    service.setPersenDiskon(diskonBaru);
                    System.out.println("[OK] Diskon promo diatur menjadi: " + formatPersen(diskonBaru) + "%");
                }
                case 4 -> {
                    System.out.print("Masukkan Password Admin baru (minimal 4 karakter): ");
                    String passBaru = scanner.nextLine().trim();
                    service.ubahPasswordAdmin(passBaru);
                    System.out.println("[OK] Password Admin berhasil diperbarui.");
                }
                case 0 -> diPengaturan = false;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    /**
     * Alur Algoritma Laporan Penjualan & Pencarian Struk Transaksi (Admin):
     * 1. Menampilkan tabel seluruh riwayat transaksi beserta akumulasi total pendapatan.
     * 2. Jika Admin memilih cetak ulang struk, gunakan algoritma Linear Search pada list 'riwayat'
     *    untuk mencari transaksi yang idTransaksi()-nya sama dengan input Admin.
     */
    private void adminLaporanTransaksi() {
        List<TransaksiData> riwayat = service.ambilRiwayatTransaksi();
        System.out.println("\n+----+---------------------+------------------------+------+-------+----------------+");
        System.out.println("|                        LAPORAN & RIWAYAT TRANSAKSI RESTORAN                       |");
        System.out.println("+----+---------------------+------------------------+------+-------+----------------+");

        if (riwayat.isEmpty()) {
            System.out.println("| Belum ada transaksi pembayaran yang tercatat.                                     |");
            System.out.println("+----+---------------------+------------------------+------+-------+----------------+");
            return;
        }

        System.out.printf("| %-2s | %-19s | %-22s | %-4s | %-5s | %14s |%n",
                "ID", "Waktu", "Pelanggan", "Meja", "Porsi", "Total Bayar");
        System.out.println("+----+---------------------+------------------------+------+-------+----------------+");
        for (TransaksiData trx : riwayat) {
            System.out.printf("| %2d | %-19s | %-22s | %4d | %5d | %14s |%n",
                    trx.idTransaksi(),
                    trx.waktu(),
                    potongTeks(trx.namaPelanggan(), 22),
                    trx.nomorMeja(),
                    trx.totalPorsi(),
                    trx.totalBayarFormatted());
        }
        System.out.println("+----+---------------------+------------------------+------+-------+----------------+");
        System.out.printf("| TOTAL TRANSAKSI: %-4d                                | PENDAPATAN: %14s |%n",
                riwayat.size(), formatRupiah(service.hitungTotalPendapatan()));
        System.out.println("+------------------------------------------------------+----------------------------+");

        System.out.println("1. Lihat / Cetak Ulang Struk berdasarkan ID Transaksi");
        System.out.println("2. Reset / Hapus Semua Riwayat Transaksi");
        System.out.println("0. Kembali");
        int aksi = bacaInt("Pilih aksi (0-2): ");
        if (aksi == 1) {
            int idCari = bacaInt("Masukkan ID Transaksi: ");
            // Algoritma Linear Search mencari objek TransaksiData berdasarkan ID
            TransaksiData ditemukan = null;
            for (TransaksiData t : riwayat) {
                if (t.idTransaksi() == idCari) {
                    ditemukan = t;
                    break;
                }
            }
            if (ditemukan == null) {
                System.out.println("[!] Transaksi #" + idCari + " tidak ditemukan.");
            } else {
                System.out.println(ditemukan.struk());
            }
        } else if (aksi == 2) {
            System.out.print("Yakin ingin menghapus seluruh riwayat transaksi? (y/n): ");
            if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                service.resetRiwayatTransaksi();
                System.out.println("[OK] Seluruh riwayat transaksi telah direset.");
            }
        }
    }

    private void adminKelolaPesananKasir() {
        boolean diKasir = true;
        while (diKasir) {
            System.out.println("\n--- Mode Kasir Admin (Pesanan Aktif: "
                    + service.getNamaPelanggan() + " - Meja " + service.getNomorMeja() + ") ---");
            System.out.println("1. Lihat Keranjang Pesanan Aktif");
            System.out.println("2. Tambah Pesanan ke Keranjang");
            System.out.println("3. Ubah Jumlah / Hapus Item Keranjang");
            System.out.println("4. Ubah Nama Pelanggan / Nomor Meja");
            System.out.println("5. Proses Pembayaran & Cetak Struk");
            System.out.println("0. Kembali ke Panel Admin");

            int aksi = bacaInt("Pilih aksi kasir (0-5): ");
            switch (aksi) {
                case 1 -> cetakKeranjangPesanan();
                case 2 -> menuTambahPesanan();
                case 3 -> menuUbahAtauHapusPesanan();
                case 4 -> menuUbahPelanggan();
                case 5 -> menuPembayaran(false);
                case 0 -> diKasir = false;
                default -> System.out.println("[!] Pilihan tidak valid.");
            }
        }
    }

    // ==================== FITUR PEMESANAN & PENCARIAN MENU ====================

    private void inputDataPelangganAwal() {
        System.out.print("Nama Pelanggan [Enter = " + service.getNamaPelanggan() + "] : ");
        String nama = scanner.nextLine().trim();
        if (!nama.isEmpty()) {
            service.setNamaPelanggan(nama);
        }

        int meja = bacaIntOpsional("Nomor Meja     [Enter = Meja " + service.getNomorMeja() + "] : ",
                service.getNomorMeja());
        service.setNomorMeja(meja);
    }

    /**
     * ALGORITMA PENCARIAN & FILTER MENU (Linear Search dengan Filter Kategori & Substring):
     * 1. Tampilkan seluruh daftar menu terlebih dahulu.
     * 2. Jika user memilih filter ('y'), minta input nama kategori dan kata kunci nama menu.
     * 3. Telusuri seluruh elemen di 'semuaMenu' satu per satu (Linear Search):
     *    - Cek apakah kategori cocok (atau user memilih "Semua").
     *    - Cek apakah nama menu mengandung kata kunci pencarian (contains, case-insensitive).
     * 4. Jika kedua syarat terpenuhi, masukkan item ke 'hasilFilter' lalu tampilkan ke tabel.
     */
    private void menuLihatDaftarMenu() {
        List<MenuData> semuaMenu = service.ambilDaftarMenu();
        cetakTabelMenu(semuaMenu, "DAFTAR MENU - " + service.getNamaRestoran().toUpperCase(Locale.ROOT));

        System.out.print("Filter kategori / cari nama? (y/n) [Enter = kembali]: ");
        String jawab = scanner.nextLine().trim();
        if (!"y".equalsIgnoreCase(jawab)) {
            return;
        }

        // Mengumpulkan daftar kategori unik menggunakan LinkedHashSet
        Set<String> kategoriSet = new LinkedHashSet<>();
        for (MenuData m : semuaMenu) {
            kategoriSet.add(m.kategori());
        }
        System.out.println("Kategori tersedia: Semua, " + String.join(", ", kategoriSet));
        System.out.print("Masukkan kategori [Enter = Semua]: ");
        String kat = scanner.nextLine().trim();

        System.out.print("Kata kunci nama menu [Enter = Semua]: ");
        String keyword = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

        // Perulangan Linear Search untuk menyaring menu yang sesuai kategori & kata kunci
        List<MenuData> hasilFilter = new ArrayList<>();
        for (MenuData m : semuaMenu) {
            boolean cocokKat = kat.isEmpty() || "Semua".equalsIgnoreCase(kat)
                    || m.kategori().equalsIgnoreCase(kat);
            boolean cocokNama = keyword.isEmpty()
                    || m.nama().toLowerCase(Locale.ROOT).contains(keyword);
            if (cocokKat && cocokNama) {
                hasilFilter.add(m);
            }
        }
        cetakTabelMenu(hasilFilter, "HASIL PENCARIAN MENU");
    }

    private void cetakTabelMenu(List<MenuData> daftar, String judul) {
        System.out.println("\n+----+--------------------------+------------+--------------+------------+");
        System.out.printf("| %-70s |%n", potongTeks(judul, 70));
        System.out.println("+----+--------------------------+------------+--------------+------------+");
        System.out.printf("| %-2s | %-24s | %-10s | %12s | %-10s |%n",
                "ID", "Nama Menu", "Kategori", "Harga", "Status");
        System.out.println("+----+--------------------------+------------+--------------+------------+");
        if (daftar.isEmpty()) {
            System.out.printf("| %-70s |%n", "Belum ada menu yang tersedia.");
        } else {
            for (MenuData m : daftar) {
                String status = m.tersedia() ? "Tersedia" : "HABIS";
                System.out.printf("| %2d | %-24s | %-10s | %12s | %-10s |%n",
                        m.id(),
                        potongTeks(m.nama(), 24),
                        potongTeks(m.kategori(), 10),
                        m.hargaFormatted(),
                        status);
            }
        }
        System.out.println("+----+--------------------------+------------+--------------+------------+");
    }

    /**
     * Alur Algoritma Input Pemesanan Berulang:
     * Menggunakan perulangan 'while (true)' sehingga pelanggan dapat memesan beberapa
     * menu sekaligus sampai memilih 0 atau menjawab 'n' pada pertanyaan tambah menu lain.
     */
    private void menuTambahPesanan() {
        cetakTabelMenu(service.ambilDaftarMenu(), "PILIH MENU UNTUK DIPESAN");
        while (true) {
            int idMenu = bacaInt("Masukkan ID Menu yang dipesan (0 untuk selesai): ");
            if (idMenu == 0) {
                break;
            }
            int jumlah = bacaIntOpsional("Jumlah porsi [Enter = 1]: ", 1);
            System.out.print("Catatan khusus [Enter = tanpa catatan]: ");
            String catatan = scanner.nextLine().trim();

            try {
                service.tambahPesanan(idMenu, jumlah, catatan);
                System.out.println("[OK] Pesanan berhasil masuk ke keranjang!");
            } catch (RuntimeException e) {
                System.out.println("[!] " + e.getMessage());
            }

            System.out.print("Tambah menu lain? (y/n) [Enter = n]: ");
            String lagi = scanner.nextLine().trim();
            if (!"y".equalsIgnoreCase(lagi)) {
                break;
            }
        }
    }

    private void cetakKeranjangPesanan() {
        List<PesananData> keranjang = service.ambilDaftarPesanan();
        System.out.println("\n+----+------------------------+-----+--------------+--------------+------------------+");
        System.out.printf("| KERANJANG PESANAN - Pelanggan: %-22s (Meja %-3d)                   |%n",
                potongTeks(service.getNamaPelanggan(), 22), service.getNomorMeja());
        System.out.println("+----+------------------------+-----+--------------+--------------+------------------+");

        if (keranjang.isEmpty()) {
            System.out.println("| Belum ada item pesanan di dalam keranjang.                                         |");
            System.out.println("+----+------------------------+-----+--------------+--------------+------------------+");
            return;
        }

        System.out.printf("| %-2s | %-22s | %-3s | %12s | %12s | %-16s |%n",
                "No", "Nama Menu", "Qty", "Harga", "Subtotal", "Catatan");
        System.out.println("+----+------------------------+-----+--------------+--------------+------------------+");

        for (int i = 0; i < keranjang.size(); i++) {
            PesananData p = keranjang.get(i);
            String cat = p.catatan().isEmpty() ? "-" : potongTeks(p.catatan(), 16);
            System.out.printf("| %2d | %-22s | %3d | %12s | %12s | %-16s |%n",
                    (i + 1),
                    potongTeks(p.namaMenu(), 22),
                    p.jumlah(),
                    p.hargaFormatted(),
                    p.subtotalFormatted(),
                    cat);
        }

        System.out.println("+----+------------------------+-----+--------------+--------------+------------------+");
        System.out.printf("| %-63s | %16s |%n", "Subtotal", formatRupiah(service.hitungSubtotalPesanan()));
        if (service.getPersenDiskon() > 0) {
            String labelDiskon = "Diskon Promo (" + formatPersen(service.getPersenDiskon()) + "%)";
            System.out.printf("| %-63s | %16s |%n", labelDiskon, "-" + formatRupiah(service.hitungDiskon()));
        }
        String labelPajak = "PPN (" + formatPersen(service.getPersenPajak()) + "%)";
        System.out.printf("| %-63s | %16s |%n", labelPajak, formatRupiah(service.hitungPajak()));
        System.out.printf("| %-63s | %16s |%n", "TOTAL BAYAR", formatRupiah(service.hitungTotalBayar()));
        System.out.println("+-----------------------------------------------------------------+------------------+");
    }

    private void menuUbahAtauHapusPesanan() {
        cetakKeranjangPesanan();
        List<PesananData> keranjang = service.ambilDaftarPesanan();
        if (keranjang.isEmpty()) {
            return;
        }

        System.out.println("1. Ubah jumlah porsi item");
        System.out.println("2. Hapus satu item pesanan");
        System.out.println("3. Kosongkan seluruh keranjang");
        System.out.println("0. Batal");
        int aksi = bacaInt("Pilih aksi (0-3): ");

        switch (aksi) {
            case 1 -> {
                int no = bacaInt("Nomor urut item (1-" + keranjang.size() + "): ");
                int qtyBaru = bacaInt("Jumlah baru (0 untuk hapus): ");
                service.ubahJumlahPesanan(no - 1, qtyBaru);
                System.out.println("[OK] Jumlah pesanan berhasil diperbarui.");
            }
            case 2 -> {
                int no = bacaInt("Nomor urut item yang dihapus (1-" + keranjang.size() + "): ");
                PesananData dihapus = service.hapusPesananUI(no - 1);
                System.out.println("[OK] Item \"" + dihapus.namaMenu() + "\" dihapus dari keranjang.");
            }
            case 3 -> {
                System.out.print("Yakin ingin mengosongkan seluruh keranjang? (y/n): ");
                if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                    service.kosongkanPesanan();
                    System.out.println("[OK] Keranjang pesanan telah dikosongkan.");
                }
            }
            default -> {
                // Kembali
            }
        }
    }

    private void menuUbahPelanggan() {
        System.out.println("\n--- Ubah Data Pelanggan ---");
        System.out.print("Nama Pelanggan baru [Enter = tetap \"" + service.getNamaPelanggan() + "\"]: ");
        String nama = scanner.nextLine().trim();
        if (!nama.isEmpty()) {
            service.setNamaPelanggan(nama);
        }
        int meja = bacaIntOpsional("Nomor Meja baru     [Enter = tetap " + service.getNomorMeja() + "]: ",
                service.getNomorMeja());
        service.setNomorMeja(meja);
        System.out.println("[OK] Data pelanggan diperbarui.");
    }

    /**
     * Alur Algoritma Proses Pembayaran di CLI:
     * 1. Tampilkan isi keranjang beserta rincian tagihan.
     * 2. Jika keranjang kosong, batalkan proses.
     * 3. Baca nominal uang tunai (mendukung tekan Enter untuk otomatis Uang Pas, atau 0 untuk batal).
     * 4. Panggil service.buatStrukPembayaran(uangBayar) untuk validasi, cetak struk, & simpan laporan.
     * 5. Kosongkan keranjang setelah transaksi berhasil.
     */
    private void menuPembayaran(boolean tanyaPelangganBerikutnya) {
        cetakKeranjangPesanan();
        if (service.ambilDaftarPesanan().isEmpty()) {
            return;
        }

        double totalBayar = service.hitungTotalBayar();
        System.out.println("Total Tagihan : " + formatRupiah(totalBayar));
        double uangBayar = bacaDoubleOpsional(
                "Masukkan Uang Tunai (Rp) [Enter = Uang Pas " + Math.round(totalBayar) + ", 0 = Batal]: ",
                totalBayar
        );

        if (uangBayar == 0) {
            System.out.println("[i] Pembayaran dibatalkan.");
            return;
        }

        String struk = service.buatStrukPembayaran(uangBayar);
        System.out.println(struk);
        service.kosongkanPesanan();

        if (tanyaPelangganBerikutnya) {
            System.out.print("Ingin membuat pesanan baru lagi? (y/n) [Enter = n]: ");
            String lanjut = scanner.nextLine().trim();
            if ("y".equalsIgnoreCase(lanjut)) {
                inputDataPelangganAwal();
            }
        }
    }

    // ==================== UTILITAS VALIDASI INPUT & FORMAT TEKS ====================

    private int hitungTotalPorsiKeranjang() {
        int total = 0;
        for (PesananData p : service.ambilDaftarPesanan()) {
            total = total + p.jumlah();
        }
        return total;
    }

    /**
     * Alur Algoritma Validasi Input Angka Bulat:
     * Menggunakan perulangan 'while (true)' dan blok 'try-catch (NumberFormatException)'
     * agar jika pengguna mengetik huruf/simbol, program tidak error melainkan meminta input ulang.
     */
    private int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka bulat. Silakan coba lagi.");
            }
        }
    }

    private int bacaIntOpsional(String prompt, int nilaiDefault) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return nilaiDefault;
            }
            try {
                int val = Integer.parseInt(input);
                if (val <= 0) {
                    System.out.println("[!] Angka harus lebih dari 0.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka bulat.");
            }
        }
    }

    private double bacaDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            // Menghapus titik/koma ribuan agar input seperti "50.000" tetap terbaca sebagai 50000
            String input = scanner.nextLine().trim().replace(".", "").replace(",", "");
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa nominal angka.");
            }
        }
    }

    private double bacaDoubleOpsional(String prompt, double nilaiDefault) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace(".", "").replace(",", "");
            if (input.isEmpty()) {
                return nilaiDefault;
            }
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa nominal angka.");
            }
        }
    }

    private double bacaPersen(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().replace("%", "").replace(",", ".");
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka persentase yang valid (misal: 10 atau 12.5).");
            }
        }
    }

    private static String formatPersen(double persen) {
        if (persen == Math.rint(persen)) {
            return String.format(Locale.US, "%.0f", persen);
        }
        return String.format(Locale.US, "%.1f", persen);
    }

    private static String tengahkanTeks(String teks, int lebar) {
        if (teks.length() >= lebar) {
            return teks.substring(0, lebar);
        }
        int kiri = (lebar - teks.length()) / 2;
        int kanan = lebar - teks.length() - kiri;
        return " ".repeat(kiri) + teks + " ".repeat(kanan);
    }

    private static String potongTeks(String teks, int batas) {
        if (teks == null) {
            return "";
        }
        if (teks.length() <= batas) {
            return teks;
        }
        return teks.substring(0, batas - 3) + "...";
    }

    private static String formatRupiah(double nominal) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        format.setMaximumFractionDigits(0);
        return format.format(nominal);
    }

    public static void jalankan(RestoranService service) {
        new RestoranCLI(service).mulai();
    }
}
