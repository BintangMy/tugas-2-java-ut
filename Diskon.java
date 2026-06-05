/**
 * Kelas Diskon merepresentasikan promo diskon khusus yang ada di restoran.
 * Warisan (Inheritance) dari MenuItem.
 * 
 * NOTE: Atribut 'harga' (warisan) disini difungsikan sebagai 'Syarat Minimum Belanja'
 * untuk mengaktifkan diskon tersebut.
 */
public class Diskon extends MenuItem {
    private double diskon; // Persentase diskon, contoh: 10.0 untuk diskon 10%

    /**
     * Konstruktor kelas Diskon.
     *
     * @param nama       Nama diskon / promo (contoh: "Promo Weekend")
     * @param minBelanja Syarat minimum belanja (diambil dari parameter harga parent)
     * @param diskon     Persentase potongan harga (contoh: 10.0 untuk 10%)
     */
    public Diskon(String nama, double minBelanja, double diskon) {
        super(nama, minBelanja, "Diskon");
        this.diskon = diskon;
    }

    // Getter dan Setter untuk diskon
    public double getDiskon() {
        return diskon;
    }

    public void setDiskon(double diskon) {
        this.diskon = diskon;
    }

    /**
     * Implementasi metode tampilMenu() menggunakan konsep Polimorfisme.
     * Menampilkan informasi nama diskon, persentase diskon, dan minimum belanja.
     */
    @Override
    public void tampilMenu() {
        System.out.printf("%-20s [%.0f%% Potongan - Min Belanja Rp%,.0f]%n", 
            getNama(), getDiskon(), getHarga());
    }
}
