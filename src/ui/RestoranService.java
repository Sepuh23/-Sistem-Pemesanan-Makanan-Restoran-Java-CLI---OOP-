package ui;

import java.util.List;

/**
 * ============================================================================
 * INTERFACE: RestoranService (Package: ui)
 * ============================================================================
 * Fungsi Interface:
 * Menjadi kontrak penghubung antara kelas tampilan terminal (RestoranCLI)
 * dengan kelas logika bisnis utama (SistemPemesananRestoran).
 *
 * Konsep OOP yang Diterapkan:
 * 1. Abstraction (Abstraksi):
 *    Interface ini hanya mendefinisikan "apa saja" kemampuan sistem (daftar method)
 *    tanpa memperlihatkan detail implementasi kodenya kepada kelas UI.
 * 2. Data Transfer Object (Java Record):
 *    MenuData, PesananData, dan TransaksiData adalah struktur data ringkas
 *    yang bersifat tetap (immutable) untuk mengirim data secara aman ke layar UI.
 * ============================================================================
 */
public interface RestoranService {

    /** Data ringkas satu item menu untuk ditampilkan pada tabel CLI. */
    record MenuData(
            int id,
            String nama,
            String kategori,
            double harga,
            String hargaFormatted,
            boolean tersedia
    ) {}

    /** Data ringkas satu baris item di keranjang pesanan pelanggan. */
    record PesananData(
            int idMenu,
            String namaMenu,
            int jumlah,
            String hargaFormatted,
            double subtotal,
            String subtotalFormatted,
            String catatan
    ) {}

    /** Data arsip satu transaksi pembayaran yang sudah selesai untuk laporan Admin. */
    record TransaksiData(
            int idTransaksi,
            String waktu,
            String namaPelanggan,
            int nomorMeja,
            int totalPorsi,
            double totalBayar,
            String totalBayarFormatted,
            String struk
    ) {}

    // ==================== PENGATURAN RESTORAN & AUTENTIKASI ADMIN ====================

    String getNamaRestoran();

    void setNamaRestoran(String namaRestoran);

    double getPersenPajak();

    void setPersenPajak(double persenPajak);

    double getPersenDiskon();

    void setPersenDiskon(double persenDiskon);

    boolean verifikasiPasswordAdmin(String password);

    void ubahPasswordAdmin(String passwordBaru);

    // ==================== MANAJEMEN MENU (CRUD ADMIN & TAMPILAN) ====================

    List<MenuData> ambilDaftarMenu();

    MenuData cariMenuDataById(int idMenu);

    void tambahMenu(String nama, String kategori, double harga, boolean tersedia);

    void editMenu(int idMenu, String namaBaru, String kategoriBaru, double hargaBaru, boolean tersediaBaru);

    MenuData hapusMenuById(int idMenu);

    boolean toggleStatusMenu(int idMenu);

    // ==================== PELANGGAN & KERANJANG PESANAN ====================

    List<PesananData> ambilDaftarPesanan();

    String getNamaPelanggan();

    void setNamaPelanggan(String namaPelanggan);

    int getNomorMeja();

    void setNomorMeja(int nomorMeja);

    void tambahPesanan(int idMenu, int jumlah, String catatan);

    void ubahJumlahPesanan(int indexPesanan, int jumlahBaru);

    PesananData hapusPesananUI(int indexPesanan);

    void kosongkanPesanan();

    // ==================== PERHITUNGAN, PEMBAYARAN & LAPORAN ====================

    double hitungSubtotalPesanan();

    double hitungDiskon();

    double hitungPajak();

    double hitungTotalBayar();

    String buatStrukPembayaran(double uangBayar);

    List<TransaksiData> ambilRiwayatTransaksi();

    double hitungTotalPendapatan();

    void resetRiwayatTransaksi();
}
