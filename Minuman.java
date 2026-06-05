/**
 * Kelas Minuman merepresentasikan menu minuman di restoran.
 * Warisan (Inheritance) dari MenuItem.
 */
public class Minuman extends MenuItem {
    private String jenisMinuman; // Contoh: Dingin, Panas, Jus, Soda

    /**
     * Konstruktor kelas Minuman.
     *
     * @param nama         Nama minuman
     * @param harga        Harga minuman
     * @param jenisMinuman Jenis/kategori khusus minuman
     */
    public Minuman(String nama, double harga, String jenisMinuman) {
        super(nama, harga, "Minuman");
        this.jenisMinuman = jenisMinuman;
    }

    // Getter dan Setter untuk jenisMinuman
    public String getJenisMinuman() {
        return jenisMinuman;
    }

    public void setJenisMinuman(String jenisMinuman) {
        this.jenisMinuman = jenisMinuman;
    }

    /**
     * Implementasi metode tampilMenu() menggunakan konsep Polimorfisme.
     * Menampilkan informasi nama, harga, kategori, dan jenis minuman.
     */
    @Override
    public void tampilMenu() {
        System.out.printf("%-20s Rp%,-10.0f [%s - %s]%n", 
            getNama(), getHarga(), getKategori(), getJenisMinuman());
    }
}
