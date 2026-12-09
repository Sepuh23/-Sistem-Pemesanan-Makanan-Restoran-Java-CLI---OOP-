import java.text.NumberFormat;
import java.util.Locale;

/**
 * ============================================================================
 * KELAS: MenuItem
 * ============================================================================
 * Fungsi Kelas:
 * Merepresentasikan satu data menu makanan/minuman yang dijual di restoran.
 *
 * Konsep OOP yang Diterapkan:
 * 1. Encapsulation (Enkapsulasi):
 *    Semua atribut dibuat 'private' agar tidak bisa diubah sembarangan dari luar
 *    kelas, melainkan harus melalui Getter dan Setter yang memiliki validasi.
 * 2. Polymorphism - Constructor Overloading:
 *    Memiliki 2 constructor dengan nama sama tetapi jumlah parameter berbeda.
 * 3. Polymorphism - Method Overriding:
 *    Meng-override method toString() bawaan kelas Object untuk mencetak info menu.
 * ============================================================================
 */
public class MenuItem {

    // Atribut private (Encapsulation) untuk menyimpan data satu item menu
    private int id;
    private String nama;
    private String kategori;
    private double harga;
    private boolean tersedia;

    /**
     * Constructor 1: Digunakan saat membuat menu baru yang otomatis berstatus Tersedia (true).
     * Memanggil Constructor 2 menggunakan kata kunci 'this(...)'.
     */
    public MenuItem(int id, String nama, String kategori, double harga) {
        this(id, nama, kategori, harga, true);
    }

    /**
     * Constructor 2 (Overloading): Digunakan saat membuat menu dengan status tersedia tertentu.
     * Alur Algoritma Inisialisasi Objek:
     * 1. Cek validasi percabangan: nama tidak boleh kosong/null.
     * 2. Cek validasi percabangan: harga tidak boleh bernilai negatif (< 0).
     * 3. Jika kategori kosong, isi otomatis dengan kategori default "Umum".
     * 4. Simpan seluruh nilai yang sudah valid ke atribut objek (this.*).
     */
    public MenuItem(int id, String nama, String kategori, double harga, boolean tersedia) {
        // Percabangan validasi nama menu
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong.");
        }
        // Percabangan validasi harga menu
        if (harga < 0) {
            throw new IllegalArgumentException("Harga menu tidak boleh negatif.");
        }

        this.id = id;
        this.nama = nama.trim();

        // Percabangan penentuan kategori default jika input kategori dikosongkan
        if (kategori == null || kategori.trim().isEmpty()) {
            this.kategori = "Umum";
        } else {
            this.kategori = kategori.trim();
        }

        this.harga = harga;
        this.tersedia = tersedia;
    }

    // ==================== GETTER & SETTER (ENCAPSULATION) ====================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama menu dengan validasi percabangan agar nama tidak kosong.
     */
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getKategori() {
        return kategori;
    }

    /**
     * Mengubah kategori menu. Jika input kosong, otomatis diisi "Umum".
     */
    public void setKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            this.kategori = "Umum";
        } else {
            this.kategori = kategori.trim();
        }
    }

    public double getHarga() {
        return harga;
    }

    /**
     * Mengubah harga menu dengan validasi percabangan agar harga tidak negatif.
     */
    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga menu tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    // ==================== METHOD TAMBAHAN & FORMATTING ====================

    /**
     * Alur Algoritma Format Rupiah:
     * 1. Mengambil format mata uang lokal Indonesia (id-ID -> simbol Rp dan titik ribuan).
     * 2. Menghilangkan angka desimal di belakang koma (setMaximumFractionDigits(0)).
     * 3. Mengembalikan teks harga dalam format Rupiah (contoh: 28000 -> "Rp28.000").
     */
    public String getHargaFormatted() {
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        formatRupiah.setMaximumFractionDigits(0);
        return formatRupiah.format(harga);
    }

    /**
     * Menampilkan baris informasi item menu langsung ke terminal.
     */
    public void tampilkanMenu() {
        System.out.println(this);
    }

    /**
     * Method Overriding (Polymorphism):
     * Mengubah objek MenuItem menjadi satu baris teks tabel yang rapi.
     */
    @Override
    public String toString() {
        String status;
        if (tersedia) {
            status = "Tersedia";
        } else {
            status = "Habis";
        }
        return String.format("[%d] %-22s | %-10s | %-12s | %s",
                id, nama, kategori, getHargaFormatted(), status);
    }
}
