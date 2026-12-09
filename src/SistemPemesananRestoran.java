import ui.RestoranCLI;
import ui.RestoranService;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * ============================================================================
 * KELAS UTAMA: SistemPemesananRestoran
 * ============================================================================
 * Fungsi Kelas:
 * Mengelola seluruh logika bisnis restoran, meliputi:
 * - Penyimpanan daftar menu restoran (CRUD oleh Admin)
 * - Pengaturan restoran (Nama Restoran, Pajak PPN %, Diskon %, Password Admin)
 * - Pengelolaan keranjang pesanan pelanggan
 * - Perhitungan subtotal, diskon, pajak PPN, total bayar, dan kembalian
 * - Pencetakan struk pembayaran & penyimpanan riwayat laporan penjualan
 *
 * Konsep OOP yang Diterapkan:
 * 1. Abstraction & Interface Implementation:
 *    Mengimplementasikan interface 'RestoranService' (kata kunci 'implements').
 * 2. Encapsulation:
 *    Seluruh atribut data dibuat 'private' dan dikelola lewat method public.
 * 3. Composition / Aggregation:
 *    Mengelola kumpulan objek MenuItem, PesananItem, dan TransaksiData di dalam List.
 * ============================================================================
 */
public class SistemPemesananRestoran implements RestoranService {

    // Koleksi (ArrayList) untuk menyimpan daftar menu, keranjang aktif, dan riwayat transaksi
    private final List<MenuItem> daftarMenu;
    private final List<PesananItem> daftarPesanan;
    private final List<TransaksiData> riwayatTransaksi;

    // Atribut pengaturan restoran yang dapat diubah oleh Admin
    private String namaRestoran;
    private double persenPajak;
    private double persenDiskon;
    private String passwordAdmin;

    // Atribut identitas pelanggan yang sedang memesan
    private String namaPelanggan;
    private int nomorMeja;

    // Counter penomoran otomatis (auto-increment) untuk ID Menu dan Nomor Struk
    private int nextMenuId;
    private int nextTransaksiId;

    /**
     * Constructor SistemPemesananRestoran:
     * Menyiapkan ArrayList kosong, mengatur nilai default restoran,
     * lalu memanggil muatMenuDefault() agar restoran langsung memiliki 8 menu awal.
     */
    public SistemPemesananRestoran() {
        this.daftarMenu = new ArrayList<>();
        this.daftarPesanan = new ArrayList<>();
        this.riwayatTransaksi = new ArrayList<>();

        this.namaRestoran = "RESTORAN NUSANTARA";
        this.persenPajak = 10.0;   // Default PPN 10%
        this.persenDiskon = 0.0;   // Default tanpa diskon (0%)
        this.passwordAdmin = "admin123";

        this.namaPelanggan = "Pelanggan Umum";
        this.nomorMeja = 1;
        this.nextMenuId = 1;
        this.nextTransaksiId = 1;

        muatMenuDefault();
    }

    /**
     * Mengisi data awal (seed data) daftar menu makanan, minuman, dan dessert.
     * Operator 'nextMenuId++' otomatis menaikkan nomor ID setiap kali menu ditambahkan.
     */
    private void muatMenuDefault() {
        daftarMenu.add(new MenuItem(nextMenuId++, "Nasi Goreng Spesial", "Makanan", 28000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Mie Goreng Seafood", "Makanan", 30000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Ayam Bakar Madu", "Makanan", 35000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Sate Ayam (10 Tusuk)", "Makanan", 27000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Es Teh Manis", "Minuman", 8000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Jus Alpukat", "Minuman", 15000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Kopi Susu Gula Aren", "Minuman", 18000));
        daftarMenu.add(new MenuItem(nextMenuId++, "Pisang Bakar Cokelat", "Dessert", 16000));
    }

    // ==================== PENGATURAN RESTORAN & AUTENTIKASI ADMIN ====================

    @Override
    public String getNamaRestoran() {
        return namaRestoran;
    }

    @Override
    public void setNamaRestoran(String namaRestoran) {
        if (namaRestoran == null || namaRestoran.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama restoran tidak boleh kosong.");
        }
        this.namaRestoran = namaRestoran.trim();
    }

    @Override
    public double getPersenPajak() {
        return persenPajak;
    }

    /**
     * Mengatur persentase pajak PPN dengan percabangan validasi rentang 0% - 100%.
     */
    @Override
    public void setPersenPajak(double persenPajak) {
        if (persenPajak < 0 || persenPajak > 100) {
            throw new IllegalArgumentException("Persentase pajak harus antara 0% sampai 100%.");
        }
        this.persenPajak = persenPajak;
    }

    @Override
    public double getPersenDiskon() {
        return persenDiskon;
    }

    /**
     * Mengatur persentase diskon promo dengan percabangan validasi rentang 0% - 100%.
     */
    @Override
    public void setPersenDiskon(double persenDiskon) {
        if (persenDiskon < 0 || persenDiskon > 100) {
            throw new IllegalArgumentException("Persentase diskon harus antara 0% sampai 100%.");
        }
        this.persenDiskon = persenDiskon;
    }

    /**
     * Alur Algoritma Verifikasi Login Admin:
     * Membandingkan input password dari pengguna dengan atribut 'passwordAdmin'.
     * Mengembalikan true jika cocok, false jika salah atau null.
     */
    @Override
    public boolean verifikasiPasswordAdmin(String password) {
        return password != null && passwordAdmin.equals(password);
    }

    @Override
    public void ubahPasswordAdmin(String passwordBaru) {
        if (passwordBaru == null || passwordBaru.trim().length() < 4) {
            throw new IllegalArgumentException("Password admin baru minimal 4 karakter.");
        }
        this.passwordAdmin = passwordBaru.trim();
    }

    // ==================== GETTER & SETTER DATA PELANGGAN ====================

    public List<MenuItem> getDaftarMenu() {
        return Collections.unmodifiableList(daftarMenu);
    }

    public List<PesananItem> getDaftarPesanan() {
        return Collections.unmodifiableList(daftarPesanan);
    }

    @Override
    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    @Override
    public void setNamaPelanggan(String namaPelanggan) {
        if (namaPelanggan != null && !namaPelanggan.trim().isEmpty()) {
            this.namaPelanggan = namaPelanggan.trim();
        }
    }

    @Override
    public int getNomorMeja() {
        return nomorMeja;
    }

    @Override
    public void setNomorMeja(int nomorMeja) {
        if (nomorMeja > 0) {
            this.nomorMeja = nomorMeja;
        }
    }

    // ==================== MANAJEMEN MENU & ALGORITMA PENCARIAN ====================

    /**
     * Method bantu untuk menyalin objek MenuItem ke record MenuData yang dikirim ke UI.
     */
    private static MenuData keMenuData(MenuItem m) {
        return new MenuData(
                m.getId(),
                m.getNama(),
                m.getKategori(),
                m.getHarga(),
                m.getHargaFormatted(),
                m.isTersedia()
        );
    }

    /**
     * Mengambil seluruh daftar menu menggunakan perulangan for-each untuk ditampilkan di UI.
     */
    @Override
    public List<MenuData> ambilDaftarMenu() {
        List<MenuData> hasil = new ArrayList<>(daftarMenu.size());
        for (MenuItem m : daftarMenu) {
            hasil.add(keMenuData(m));
        }
        return hasil;
    }

    @Override
    public MenuData cariMenuDataById(int idMenu) {
        MenuItem m = cariMenuById(idMenu);
        if (m == null) {
            return null;
        }
        return keMenuData(m);
    }

    /**
     * ALGORITMA PENCARIAN: Linear Search (Sequential Search) berdasarkan ID Menu.
     * Alur Algoritma:
     * 1. Telusuri satu per satu objek MenuItem di dalam 'daftarMenu' dari awal hingga akhir.
     * 2. Pada setiap elemen, cek kondisi percabangan: apakah item.getId() sama dengan 'id'?
     * 3. Jika sama, pencarian berhenti dan langsung mengembalikan objek MenuItem tersebut.
     * 4. Jika perulangan selesai dan tidak ada ID yang cocok, kembalikan nilai null.
     */
    public MenuItem cariMenuById(int id) {
        for (MenuItem item : daftarMenu) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Menambahkan objek MenuItem baru ke dalam ArrayList daftarMenu.
     */
    public MenuItem tambahMenuBaru(String nama, String kategori, double harga, boolean tersedia) {
        MenuItem itemBaru = new MenuItem(nextMenuId++, nama, kategori, harga, tersedia);
        daftarMenu.add(itemBaru);
        return itemBaru;
    }

    @Override
    public void tambahMenu(String nama, String kategori, double harga, boolean tersedia) {
        tambahMenuBaru(nama, kategori, harga, tersedia);
    }

    /**
     * Alur Algoritma Edit Menu (Admin):
     * 1. Cari objek menu menggunakan algoritma Linear Search (cariMenuById).
     * 2. Jika tidak ditemukan (null), lempar pesan error.
     * 3. Jika ditemukan, perbarui atribut nama, kategori, harga, dan status melalui setter.
     */
    @Override
    public void editMenu(int idMenu, String namaBaru, String kategoriBaru, double hargaBaru, boolean tersediaBaru) {
        MenuItem target = cariMenuById(idMenu);
        if (target == null) {
            throw new IllegalArgumentException("Menu dengan ID " + idMenu + " tidak ditemukan.");
        }
        target.setNama(namaBaru);
        target.setKategori(kategoriBaru);
        target.setHarga(hargaBaru);
        target.setTersedia(tersediaBaru);
    }

    /**
     * Alur Algoritma Hapus Menu (Admin):
     * 1. Lakukan perulangan indeks i dari 0 sampai daftarMenu.size() - 1 (Linear Search).
     * 2. Saat ID cocok, hapus elemen dari daftarMenu pada indeks i.
     * 3. Lakukan perulangan mundur pada daftarPesanan untuk ikut menghapus menu tersebut
     *    jika sedang berada di keranjang aktif (perulangan mundur mencegah pergeseran indeks).
     */
    @Override
    public MenuData hapusMenuById(int idMenu) {
        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getId() == idMenu) {
                MenuItem dihapus = daftarMenu.remove(i);

                // Perulangan mundur untuk membersihkan item dari keranjang pesanan jika ada
                for (int j = daftarPesanan.size() - 1; j >= 0; j--) {
                    if (daftarPesanan.get(j).getMenuItem().getId() == idMenu) {
                        daftarPesanan.remove(j);
                    }
                }
                return keMenuData(dihapus);
            }
        }
        throw new IllegalArgumentException("Menu dengan ID " + idMenu + " tidak ditemukan.");
    }

    /**
     * Membalik (toggle) status ketersediaan menu:
     * Jika sebelumnya Tersedia (true) menjadi Habis (false), begitu pula sebaliknya (!target.isTersedia()).
     */
    @Override
    public boolean toggleStatusMenu(int idMenu) {
        MenuItem target = cariMenuById(idMenu);
        if (target == null) {
            throw new IllegalArgumentException("Menu dengan ID " + idMenu + " tidak ditemukan.");
        }
        target.setTersedia(!target.isTersedia());
        return target.isTersedia();
    }

    // ==================== MANAJEMEN KERANJANG PESANAN ====================

    @Override
    public List<PesananData> ambilDaftarPesanan() {
        List<PesananData> hasil = new ArrayList<>(daftarPesanan.size());
        for (PesananItem p : daftarPesanan) {
            MenuItem m = p.getMenuItem();
            hasil.add(new PesananData(
                    m.getId(),
                    m.getNama(),
                    p.getJumlah(),
                    m.getHargaFormatted(),
                    p.hitungSubtotal(),
                    p.getSubtotalFormatted(),
                    p.getCatatan()
            ));
        }
        return hasil;
    }

    /**
     * Alur Algoritma Tambah Pesanan ke Keranjang:
     * 1. Cari objek MenuItem dengan ID yang dipilih pelanggan (cariMenuById).
     * 2. Validasi 3 kondisi percabangan:
     *    - Apakah menu ada? (jika null -> tolak)
     *    - Apakah menu tersedia? (jika habis/false -> tolak)
     *    - Apakah jumlah porsi >= 1? (jika <= 0 -> tolak)
     * 3. Cek duplikasi di keranjang menggunakan perulangan for-each:
     *    Jika menu dengan ID dan catatan yang sama sudah pernah dipesan,
     *    cukup tambahkan jumlah porsinya (tidak membuat baris baru).
     * 4. Jika belum ada di keranjang, buat objek PesananItem baru dan masukkan ke daftarPesanan.
     */
    @Override
    public void tambahPesanan(int idMenu, int jumlah, String catatan) {
        MenuItem menu = cariMenuById(idMenu);
        if (menu == null) {
            throw new IllegalArgumentException("Menu dengan ID " + idMenu + " tidak ditemukan.");
        }
        if (!menu.isTersedia()) {
            throw new IllegalStateException("Maaf, menu \"" + menu.getNama() + "\" sedang habis.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan minimal 1.");
        }

        String catatanBersih;
        if (catatan == null) {
            catatanBersih = "";
        } else {
            catatanBersih = catatan.trim();
        }

        // Perulangan pengecekan apakah item yang sama persis sudah ada di keranjang
        for (PesananItem item : daftarPesanan) {
            if (item.getMenuItem().getId() == idMenu
                    && item.getCatatan().equalsIgnoreCase(catatanBersih)) {
                item.tambahJumlah(jumlah);
                return;
            }
        }

        // Jika belum ada, tambahkan sebagai objek PesananItem baru
        daftarPesanan.add(new PesananItem(menu, jumlah, catatanBersih));
    }

    /**
     * Alur Algoritma Ubah Jumlah Porsi di Keranjang:
     * 1. Validasi indeks baris keranjang agar tidak keluar batas ArrayList.
     * 2. Percabangan: jika jumlahBaru <= 0, otomatis hapus item tersebut dari keranjang.
     * 3. Jika jumlahBaru > 0, perbarui jumlah porsi item tersebut.
     */
    @Override
    public void ubahJumlahPesanan(int indexPesanan, int jumlahBaru) {
        if (indexPesanan < 0 || indexPesanan >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Nomor urut pesanan tidak valid.");
        }
        if (jumlahBaru <= 0) {
            daftarPesanan.remove(indexPesanan);
        } else {
            daftarPesanan.get(indexPesanan).setJumlah(jumlahBaru);
        }
    }

    public PesananItem hapusPesanan(int indexPesanan) {
        if (indexPesanan < 0 || indexPesanan >= daftarPesanan.size()) {
            throw new IndexOutOfBoundsException("Nomor urut pesanan tidak valid.");
        }
        return daftarPesanan.remove(indexPesanan);
    }

    @Override
    public PesananData hapusPesananUI(int indexPesanan) {
        PesananItem dihapus = hapusPesanan(indexPesanan);
        MenuItem m = dihapus.getMenuItem();
        return new PesananData(
                m.getId(),
                m.getNama(),
                dihapus.getJumlah(),
                m.getHargaFormatted(),
                dihapus.hitungSubtotal(),
                dihapus.getSubtotalFormatted(),
                dihapus.getCatatan()
        );
    }

    @Override
    public void kosongkanPesanan() {
        daftarPesanan.clear();
    }

    // ==================== ALGORITMA PERHITUNGAN, STRUK & LAPORAN ====================

    /**
     * Alur Algoritma Hitung Subtotal Seluruh Keranjang:
     * Menggunakan pola perulangan akumulator (penjumlahan berulang):
     * 1. Siapkan variabel 'total' = 0.
     * 2. Ulangi setiap PesananItem di daftarPesanan, lalu tambahkan hitungSubtotal() ke 'total'.
     * 3. Kembalikan nilai 'total'.
     */
    @Override
    public double hitungSubtotalPesanan() {
        double total = 0;
        for (PesananItem item : daftarPesanan) {
            total = total + item.hitungSubtotal();
        }
        return total;
    }

    /**
     * Rumus Nominal Diskon = Subtotal x (Persen Diskon / 100)
     */
    @Override
    public double hitungDiskon() {
        return hitungSubtotalPesanan() * (persenDiskon / 100.0);
    }

    /**
     * Rumus Nominal Pajak PPN = (Subtotal - Diskon) x (Persen Pajak / 100)
     */
    @Override
    public double hitungPajak() {
        double setelahDiskon = hitungSubtotalPesanan() - hitungDiskon();
        return setelahDiskon * (persenPajak / 100.0);
    }

    /**
     * Rumus Total Akhir yang Harus Dibayar = (Subtotal - Diskon) + Pajak PPN
     */
    @Override
    public double hitungTotalBayar() {
        return (hitungSubtotalPesanan() - hitungDiskon()) + hitungPajak();
    }

    public static String formatRupiah(double nominal) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        format.setMaximumFractionDigits(0);
        return format.format(nominal);
    }

    /**
     * Method bantu untuk meratakan teks tepat di tengah baris struk sepanjang 'lebar' karakter.
     */
    private static String tengahkanTeks(String teks, int lebar) {
        if (teks.length() >= lebar) {
            return teks.substring(0, lebar);
        }
        int kiri = (lebar - teks.length()) / 2;
        int kanan = lebar - teks.length() - kiri;
        return " ".repeat(kiri) + teks + " ".repeat(kanan);
    }

    /**
     * Alur Algoritma Pembuatan Struk Pembayaran & Penyimpanan Transaksi:
     * 1. Validasi keranjang tidak boleh kosong.
     * 2. Hitung subtotal, diskon, pajak PPN, dan totalBayar.
     * 3. Validasi percabangan pembayaran: jika uangBayar < totalBayar, tolak pembayaran.
     * 4. Hitung uang kembalian = uangBayar - totalBayar.
     * 5. Hitung total porsi yang terjual dengan perulangan for-each.
     * 6. Susun teks struk baris demi baris menggunakan StringBuilder & perulangan for.
     * 7. Simpan data transaksi yang selesai ke 'riwayatTransaksi' untuk laporan penjualan Admin.
     * 8. Kembalikan teks struk agar bisa dicetak ke layar terminal.
     */
    @Override
    public String buatStrukPembayaran(double uangBayar) {
        if (daftarPesanan.isEmpty()) {
            throw new IllegalStateException("Keranjang pesanan masih kosong.");
        }
        double subtotal = hitungSubtotalPesanan();
        double diskon = hitungDiskon();
        double pajak = hitungPajak();
        double totalBayar = hitungTotalBayar();

        // Percabangan validasi kecukupan uang tunai pelanggan
        if (uangBayar < totalBayar) {
            throw new IllegalArgumentException("Uang pembayaran kurang dari total tagihan.");
        }

        double kembalian = uangBayar - totalBayar;
        int idTrx = nextTransaksiId++;
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        // Perulangan menghitung jumlah keseluruhan porsi pada transaksi ini
        int totalPorsi = 0;
        for (PesananItem p : daftarPesanan) {
            totalPorsi = totalPorsi + p.getJumlah();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n+============================================================+\n");
        sb.append(String.format("| %-58s |%n", tengahkanTeks("STRUK PEMBAYARAN - " + namaRestoran.toUpperCase(Locale.ROOT), 58)));
        sb.append("+============================================================+\n");
        sb.append(String.format("| No. Struk  : #%-44d |%n", idTrx));
        sb.append(String.format("| Waktu      : %-45s |%n", waktu));
        sb.append(String.format("| Pelanggan  : %-45s |%n", namaPelanggan + " (Meja " + nomorMeja + ")"));
        sb.append("+------------------------------------------------------------+\n");

        // Perulangan mencetak setiap baris item pesanan ke dalam struk
        for (int i = 0; i < daftarPesanan.size(); i++) {
            PesananItem p = daftarPesanan.get(i);
            String barisItem = String.format("%d. %-21s %2d x %-10s = %s",
                    (i + 1),
                    p.getMenuItem().getNama(),
                    p.getJumlah(),
                    p.getMenuItem().getHargaFormatted(),
                    p.getSubtotalFormatted());
            sb.append(String.format("| %-58s |%n", barisItem));

            // Jika item memiliki catatan khusus, tampilkan di bawah nama menu
            if (!p.getCatatan().isEmpty()) {
                String barisCatatan = "   (Catatan: " + p.getCatatan() + ")";
                sb.append(String.format("| %-58s |%n", barisCatatan));
            }
        }

        sb.append("+------------------------------------------------------------+\n");
        sb.append(String.format("| %-22s : %33s |%n", "Subtotal", formatRupiah(subtotal)));

        // Percabangan: baris diskon hanya ditampilkan pada struk jika diskon > 0%
        if (persenDiskon > 0) {
            String labelDiskon = String.format(Locale.US, "Diskon (%.1f%%)", persenDiskon).replace(".0%", "%");
            sb.append(String.format("| %-22s : %33s |%n", labelDiskon, "-" + formatRupiah(diskon)));
        }

        String labelPajak = String.format(Locale.US, "PPN (%.1f%%)", persenPajak).replace(".0%", "%");
        sb.append(String.format("| %-22s : %33s |%n", labelPajak, formatRupiah(pajak)));
        sb.append(String.format("| %-22s : %33s |%n", "TOTAL BAYAR", formatRupiah(totalBayar)));
        sb.append(String.format("| %-22s : %33s |%n", "Tunai", formatRupiah(uangBayar)));
        sb.append(String.format("| %-22s : %33s |%n", "Kembalian", formatRupiah(kembalian)));
        sb.append("+============================================================+\n");
        sb.append("|       Terima kasih atas kunjungan Anda! Selamat makan!     |\n");
        sb.append("+============================================================+");

        String teksStruk = sb.toString();

        // Menyimpan arsip transaksi ke ArrayList riwayatTransaksi untuk laporan Admin
        riwayatTransaksi.add(new TransaksiData(
                idTrx,
                waktu,
                namaPelanggan,
                nomorMeja,
                totalPorsi,
                totalBayar,
                formatRupiah(totalBayar),
                teksStruk
        ));

        return teksStruk;
    }

    @Override
    public List<TransaksiData> ambilRiwayatTransaksi() {
        return Collections.unmodifiableList(riwayatTransaksi);
    }

    /**
     * Alur Algoritma Hitung Total Pendapatan Restoran (Admin):
     * Menjumlahkan nilai totalBayar dari seluruh transaksi yang tersimpan di riwayatTransaksi.
     */
    @Override
    public double hitungTotalPendapatan() {
        double total = 0;
        for (TransaksiData trx : riwayatTransaksi) {
            total = total + trx.totalBayar();
        }
        return total;
    }

    @Override
    public void resetRiwayatTransaksi() {
        riwayatTransaksi.clear();
    }

    /**
     * Titik awal eksekusi program Java (Entry Point).
     * Membuat objek SistemPemesananRestoran lalu menyerahkannya ke tampilan terminal RestoranCLI.
     */
    public static void main(String[] args) {
        SistemPemesananRestoran sistem = new SistemPemesananRestoran();
        RestoranCLI.jalankan(sistem);
    }
}
