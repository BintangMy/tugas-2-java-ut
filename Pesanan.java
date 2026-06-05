import java.io.*;
import java.util.ArrayList;

/**
 * Kelas Pesanan mencatat pesanan pelanggan.
 * Menerapkan konsep Enkapsulasi, ArrayList, dan File I/O untuk struk belanja.
 */
public class Pesanan {
    private ArrayList<MenuItem> itemPesan;
    private ArrayList<Integer> jumlahPesan;

    /**
     * Konstruktor kelas Pesanan untuk menginisialisasi list pesanan.
     */
    public Pesanan() {
        this.itemPesan = new ArrayList<>();
        this.jumlahPesan = new ArrayList<>();
    }

    /**
     * Menambahkan item menu yang dipesan oleh pelanggan.
     * Jika menu sudah pernah dipesan, kuantitasnya akan ditambahkan.
     *
     * @param item   MenuItem yang dipesan
     * @param jumlah Jumlah/kuantitas pesanan
     */
    public void tambahPesanan(MenuItem item, int jumlah) {
        // Cek jika item sudah ada di daftar pesanan
        int indeks = -1;
        for (int i = 0; i < itemPesan.size(); i++) {
            if (itemPesan.get(i).getNama().equalsIgnoreCase(item.getNama())) {
                indeks = i;
                break;
            }
        }

        if (indeks != -1) {
            // Jika sudah ada, tambahkan jumlahnya
            jumlahPesan.set(indeks, jumlahPesan.get(indeks) + jumlah);
        } else {
            // Jika belum ada, masukkan sebagai baris baru
            itemPesan.add(item);
            jumlahPesan.add(jumlah);
        }
    }

    // Getter untuk properti (Konsep Enkapsulasi)

    public ArrayList<MenuItem> getItemPesan() {
        return itemPesan;
    }

    public ArrayList<Integer> getJumlahPesan() {
        return jumlahPesan;
    }

    public int getJumlahPesanan() {
        return itemPesan.size();
    }

    /**
     * Membersihkan daftar pesanan untuk sesi baru.
     */
    public void resetPesanan() {
        itemPesan.clear();
        jumlahPesan.clear();
    }

    /**
     * Menghitung total harga sebelum pajak, biaya pelayanan, dan diskon.
     * Hanya menjumlahkan harga Makanan dan Minuman.
     *
     * @return Total harga menu yang dipesan
     */
    public double hitungTotalMenu() {
        double total = 0;
        for (int i = 0; i < itemPesan.size(); i++) {
            MenuItem item = itemPesan.get(i);
            // Hanya Makanan dan Minuman yang dihitung dalam total pesanan
            if (item instanceof Makanan || item instanceof Minuman) {
                total += item.getHarga() * jumlahPesan.get(i);
            }
        }
        return total;
    }

    // =========================================================================
    // OPERASI FILE I/O UNTUK STRUK
    // =========================================================================

    /**
     * Menyimpan struk belanja pelanggan ke file teks.
     *
     * @param namaFile         Nama file tujuan (`struk.txt`)
     * @param totalMenu        Total biaya menu utama
     * @param pajak            Biaya pajak
     * @param pelayanan        Biaya pelayanan
     * @param potongan         Potongan diskon yang didapat
     * @param totalBayar       Total akhir pembayaran
     * @param diskonDiterapkan Objek Diskon yang aktif (null jika tidak ada)
     */
    public void saveStrukToFile(String namaFile, double totalMenu, double pajak, double pelayanan, 
                                double potongan, double totalBayar, Diskon diskonDiterapkan) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(namaFile)))) {
            writer.println("========================================");
            writer.println("            STRUK PESANAN               ");
            writer.println("========================================");
            
            for (int i = 0; i < itemPesan.size(); i++) {
                MenuItem item = itemPesan.get(i);
                int qty = jumlahPesan.get(i);
                double subtotal = item.getHarga() * qty;
                
                writer.printf("  %-20s%n", item.getNama());
                writer.printf("  %d x Rp%,.0f%25s Rp%,.0f%n", qty, item.getHarga(), "=", subtotal);
            }
            
            writer.println("----------------------------------------");
            writer.printf("  %-30s Rp%,.0f%n", "Total Harga Menu", totalMenu);
            writer.printf("  %-30s Rp%,.0f%n", "Pajak (10%)", pajak);
            writer.printf("  %-30s Rp%,.0f%n", "Biaya Pelayanan", pelayanan);
            writer.println("----------------------------------------");
            writer.printf("  %-30s Rp%,.0f%n", "Total Biaya", (totalMenu + pajak + pelayanan));
            
            if (diskonDiterapkan != null) {
                writer.println("\n  --- PROMO AKTIF ---");
                writer.printf("  %s (%.0f%%)%n", diskonDiterapkan.getNama(), diskonDiterapkan.getDiskon());
                writer.printf("  %-30s -Rp%,.0f%n", "Potongan Harga", potongan);
            }
            
            writer.println("========================================");
            writer.printf("  %-30s Rp%,.0f%n", "TOTAL PEMBAYARAN", totalBayar);
            writer.println("========================================");
            writer.println("       Terima Kasih Atas Kunjungan Anda! ");
            writer.println("========================================");
            
            System.out.println("[✓] Struk berhasil disimpan ke file: " + namaFile);
        } catch (IOException e) {
            System.out.println("[!] Gagal menyimpan struk ke file: " + e.getMessage());
        }
    }

    /**
     * Memuat dan menampilkan isi file struk ke konsol.
     *
     * @param namaFile Nama file struk yang akan dibaca (`struk.txt`)
     */
    public static void loadStrukFromFile(String namaFile) {
        File file = new File(namaFile);
        if (!file.exists()) {
            System.out.println("[!] File struk tidak ditemukan. Silakan lakukan pemesanan terlebih dahulu.");
            return;
        }

        System.out.println("\n--- MEMUAT STRUK DARI FILE TEXT ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("[!] Gagal membaca struk dari file: " + e.getMessage());
        }
    }
}
