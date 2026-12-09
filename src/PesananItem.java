import java.text.NumberFormat;
import java.util.Locale;

/**
 * ============================================================================
 * KELAS: PesananItem
 * ============================================================================
 * Fungsi Kelas:
 * Merepresentasikan satu baris item pesanan di dalam keranjang pelanggan
 * (menyimpan objek MenuItem yang dipilih, jumlah porsi, dan catatan pesanan).
 *
 * Konsep OOP yang Diterapkan:
 * 1. Object Association / Composition (Relasi Antar-Objek):
 *    Kelas PesananItem "memiliki" (has-a) objek MenuItem sebagai atributnya.
 * 2. Encapsulation (Enkapsulasi):
 *    Atribut bersifat private dan diakses melalui Getter/Setter ber-validasi.
 * 3. Constructor Overloading & Method Overriding (Polymorphism).
 * ============================================================================
 */
public class PesananItem {

    // Relasi objek: menyimpan referensi ke objek MenuItem yang dipesan
    private MenuItem menuItem;
    private int jumlah;
    private String catatan;

    /**
     * Constructor 1: Membuat item pesanan tanpa catatan khusus.
     */
    public PesananItem(MenuItem menuItem, int jumlah) {
        this(menuItem, jumlah, "");
    }

    /**
     * Constructor 2 (Overloading): Membuat item pesanan lengkap dengan catatan khusus.
     * Alur Algoritma Validasi:
     * 1. Pastikan objek menuItem tidak null.
     * 2. Pastikan jumlah porsi minimal 1 (jumlah <= 0 ditolak).
     * 3. Bersihkan spasi berlebih pada teks catatan menggunakan trim().
     */
    public PesananItem(MenuItem menuItem, int jumlah, String catatan) {
        if (menuItem == null) {
            throw new IllegalArgumentException("MenuItem tidak boleh null.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan minimal 1.");
        }
        this.menuItem = menuItem;
        this.jumlah = jumlah;
        if (catatan == null) {
            this.catatan = "";
        } else {
            this.catatan = catatan.trim();
        }
    }

    // ==================== GETTER & SETTER ====================

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public void setMenuItem(MenuItem menuItem) {
        if (menuItem == null) {
            throw new IllegalArgumentException("MenuItem tidak boleh null.");
        }
        this.menuItem = menuItem;
    }

    public int getJumlah() {
        return jumlah;
    }

    /**
     * Mengubah jumlah porsi pesanan dengan syarat minimal 1 porsi.
     */
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pesanan minimal 1.");
        }
        this.jumlah = jumlah;
    }

    /**
     * Alur Algoritma Tambah Jumlah Porsi:
     * Dipakai saat pelanggan memesan menu & catatan yang sama agar baris tidak duplikat.
     * Menambahkan nilai 'tambahan' ke atribut 'jumlah' yang sudah ada.
     */
    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus lebih dari 0.");
        }
        this.jumlah = this.jumlah + tambahan;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        if (catatan == null) {
            this.catatan = "";
        } else {
            this.catatan = catatan.trim();
        }
    }

    // ==================== LOGIKA PERHITUNGAN SUBTOTAL ====================

    /**
     * Alur Algoritma Hitung Subtotal Item:
     * Mengambil harga satuan dari objek MenuItem lalu dikalikan dengan jumlah porsi.
     * Rumus: Subtotal = Harga Satuan x Jumlah Porsi
     */
    public double hitungSubtotal() {
        return menuItem.getHarga() * jumlah;
    }

    /**
     * Mengubah hasil perhitungan subtotal menjadi teks format Rupiah (contoh: "Rp56.000").
     */
    public String getSubtotalFormatted() {
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        formatRupiah.setMaximumFractionDigits(0);
        return formatRupiah.format(hitungSubtotal());
    }

    /**
     * Method Overriding: Menampilkan ringkasan 1 baris item pesanan.
     */
    @Override
    public String toString() {
        String infoCatatan;
        if (catatan.isEmpty()) {
            infoCatatan = "-";
        } else {
            infoCatatan = catatan;
        }
        return String.format("%-22s | %3d x %-11s | %-13s | Catatan: %s",
                menuItem.getNama(),
                jumlah,
                menuItem.getHargaFormatted(),
                getSubtotalFormatted(),
                infoCatatan);
    }
}
