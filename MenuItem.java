/**
 * Kelas abstrak MenuItem merupakan base class untuk semua item menu di restoran.
 * Menerapkan konsep Abstraksi dan Enkapsulasi.
 */
public abstract class MenuItem {
    private String nama;
    private double harga;
    private String kategori;

    /**
     * Konstruktor untuk inisialisasi properti dasar MenuItem.
     *
     * @param nama     Nama dari item menu
     * @param harga    Harga dari item menu (atau minimum belanja untuk diskon)
     * @param kategori Kategori menu (Makanan, Minuman, Diskon)
     */
    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }

    // Getter dan Setter (Konsep Enkapsulasi)
    
    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /**
     * Metode abstrak untuk menampilkan informasi item menu.
     * Akan diimplementasikan berbeda di setiap subclass (Polimorfisme).
     */
    public abstract void tampilMenu();
}
