package ui;

import java.util.List;

/**
 * Interface penghubung (Abstraction) antara logika bisnis SistemPemesananRestoran
 * dengan tampilan antarmuka terminal (RestoranCLI) untuk peran Pelanggan & Admin.
 */
public interface RestoranService {

    record MenuData(
            int id,
            String nama,
            String kategori,
            double harga,
            String hargaFormatted,
            boolean tersedia
    ) {}

    record PesananData(
            int idMenu,
            String namaMenu,
            int jumlah,
            String hargaFormatted,
            double subtotal,
            String subtotalFormatted,
            String catatan
    ) {}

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

    // ==================== MANAJEMEN MENU (ADMIN & UMUM) ====================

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
