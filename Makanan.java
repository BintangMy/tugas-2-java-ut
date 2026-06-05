/**
 * Kelas Makanan merepresentasikan menu makanan di restoran.
 * Warisan (Inheritance) dari MenuItem.
 */
public class Makanan extends MenuItem {
    private String jenisMakanan; // Contoh: Makanan Utama, Camilan, Pembuka, Penutup

    /**
     * Konstruktor kelas Makanan.
     *
     * @param nama         Nama makanan
     * @param harga        Harga makanan
     * @param jenisMakanan Jenis/kategori khusus makanan
     */
    public Makanan(String nama, double harga, String jenisMakanan) {
        super(nama, harga, "Makanan");
        this.jenisMakanan = jenisMakanan;
    }

    // Getter dan Setter untuk jenisMakanan
    public String getJenisMakanan() {
        return jenisMakanan;
    }

    public void setJenisMakanan(String jenisMakanan) {
        this.jenisMakanan = jenisMakanan;
    }

    /**
     * Implementasi metode tampilMenu() menggunakan konsep Polimorfisme.
     * Menampilkan informasi nama, harga, kategori, dan jenis makanan.
     */
    @Override
    public void tampilMenu() {
        System.out.printf("%-20s Rp%,-10.0f [%s - %s]%n", 
            getNama(), getHarga(), getKategori(), getJenisMakanan());
    }
}
