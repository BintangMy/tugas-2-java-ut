import java.io.*;
import java.util.ArrayList;

/**
 * Kelas Menu berfungsi sebagai Pengelola Menu (Menu Manager) di restoran.
 * Menyimpan seluruh menu dalam ArrayList dan menangani operasi File I/O untuk menu.
 */
public class Menu {
    private ArrayList<MenuItem> daftarMenu;

    /**
     * Konstruktor kelas Menu untuk menginisialisasi ArrayList.
     */
    public Menu() {
        this.daftarMenu = new ArrayList<>();
    }

    /**
     * Menambahkan item menu baru ke dalam daftar.
     *
     * @param item Objek MenuItem (Makanan, Minuman, atau Diskon)
     */
    public void tambahItem(MenuItem item) {
        daftarMenu.add(item);
    }

    /**
     * Menghapus item menu berdasarkan indeks.
     *
     * @param indeks Indeks item menu dalam ArrayList (0-indexed)
     */
    public void hapusItem(int indeks) {
        if (indeks >= 0 && indeks < daftarMenu.size()) {
            daftarMenu.remove(indeks);
        }
    }

    /**
     * Mengambil daftar seluruh item menu.
     *
     * @return ArrayList berisi MenuItem
     */
    public ArrayList<MenuItem> getDaftarMenu() {
        return this.daftarMenu;
    }

    /**
     * Menampilkan daftar menu lengkap di restoran.
     * Menerapkan Polimorfisme dinamis saat memanggil tampilMenu().
     */
    public void tampilkanDaftarMenu() {
        System.out.println("\n========================================");
        System.out.println("         DAFTAR MENU RESTORAN           ");
        System.out.println("========================================");

        // 1. Tampilkan Kategori Makanan
        System.out.println("\n  --- [ Makanan ] ---");
        boolean adaMakanan = false;
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem item = daftarMenu.get(i);
            if (item instanceof Makanan) {
                System.out.printf("  [%d] ", (i + 1));
                item.tampilMenu(); // Polimorfisme
                adaMakanan = true;
            }
        }
        if (!adaMakanan) {
            System.out.println("  (Tidak ada menu makanan)");
        }

        // 2. Tampilkan Kategori Minuman
        System.out.println("\n  --- [ Minuman ] ---");
        boolean adaMinuman = false;
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem item = daftarMenu.get(i);
            if (item instanceof Minuman) {
                System.out.printf("  [%d] ", (i + 1));
                item.tampilMenu(); // Polimorfisme
                adaMinuman = true;
            }
        }
        if (!adaMinuman) {
            System.out.println("  (Tidak ada menu minuman)");
        }

        // 3. Tampilkan Kategori Diskon/Promo
        System.out.println("\n  --- [ Diskon & Penawaran Khusus ] ---");
        boolean adaDiskon = false;
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem item = daftarMenu.get(i);
            if (item instanceof Diskon) {
                System.out.printf("  [%d] ", (i + 1));
                item.tampilMenu(); // Polimorfisme
                adaDiskon = true;
            }
        }
        if (!adaDiskon) {
            System.out.println("  (Tidak ada promo diskon aktif)");
        }

        System.out.println("========================================");
    }

    /**
     * Mencari item menu berdasarkan nama secara case-insensitive.
     * Menerapkan penanganan Custom Exception (MenuNotFoundException).
     *
     * @param nama Nama menu yang dicari
     * @return Objek MenuItem jika ditemukan
     * @throws MenuNotFoundException Jika menu tidak ditemukan
     */
    public MenuItem cariMenuItem(String nama) throws MenuNotFoundException {
        for (MenuItem item : daftarMenu) {
            if (item.getNama().equalsIgnoreCase(nama)) {
                return item;
            }
        }
        throw new MenuNotFoundException("[!] Menu \"" + nama + "\" tidak ditemukan dalam daftar.");
    }

    // =========================================================================
    // OPERASI FILE I/O UNTUK MENU
    // =========================================================================

    /**
     * Menyimpan daftar menu ke dalam file teks.
     *
     * @param namaFile Path/Nama file teks target penyimpanan
     */
    public void saveToFile(String namaFile) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(namaFile)))) {
            for (MenuItem item : daftarMenu) {
                if (item instanceof Makanan m) {
                    writer.println("Makanan;" + m.getNama() + ";" + m.getHarga() + ";" + m.getJenisMakanan());
                } else if (item instanceof Minuman min) {
                    writer.println("Minuman;" + min.getNama() + ";" + min.getHarga() + ";" + min.getJenisMinuman());
                } else if (item instanceof Diskon d) {
                    writer.println("Diskon;" + d.getNama() + ";" + d.getHarga() + ";" + d.getDiskon());
                }
            }
            System.out.println("[✓] Daftar menu berhasil disimpan ke file: " + namaFile);
        } catch (IOException e) {
            System.out.println("[!] Gagal menyimpan menu ke file: " + e.getMessage());
        }
    }

    /**
     * Memuat daftar menu dari file teks.
     *
     * @param namaFile Path/Nama file teks sumber pembacaan
     */
    public void loadFromFile(String namaFile) {
        File file = new File(namaFile);
        if (!file.exists()) {
            System.out.println("[i] File menu tidak ditemukan. Membuat data default.");
            buatMenuDefault();
            saveToFile(namaFile);
            return;
        }

        // Kosongkan menu saat ini sebelum memuat baru
        this.daftarMenu.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] token = line.split(";");
                if (token.length < 4) continue;

                String kategori = token[0];
                String nama = token[1];
                double harga = Double.parseDouble(token[2]);
                String atributTambahan = token[3];

                if (kategori.equalsIgnoreCase("Makanan")) {
                    daftarMenu.add(new Makanan(nama, harga, atributTambahan));
                } else if (kategori.equalsIgnoreCase("Minuman")) {
                    daftarMenu.add(new Minuman(nama, harga, atributTambahan));
                } else if (kategori.equalsIgnoreCase("Diskon")) {
                    double diskon = Double.parseDouble(atributTambahan);
                    daftarMenu.add(new Diskon(nama, harga, diskon));
                }
            }
            System.out.println("[✓] Daftar menu berhasil dimuat dari file: " + namaFile);
        } catch (IOException e) {
            System.out.println("[!] Gagal membaca menu dari file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("[!] Gagal memformat angka dari file: " + e.getMessage());
        }
    }

    /**
     * Membuat data menu bawaan jika file menu.txt belum ada.
     */
    private void buatMenuDefault() {
        daftarMenu.add(new Makanan("Nasi Padang", 25000, "Makanan Utama"));
        daftarMenu.add(new Makanan("Nasi Goreng", 20000, "Makanan Utama"));
        daftarMenu.add(new Makanan("Mie Ayam", 15000, "Makanan Utama"));
        daftarMenu.add(new Makanan("Sate Ayam", 30000, "Makanan Utama"));
        daftarMenu.add(new Minuman("Es Teh", 5000, "Minuman Dingin"));
        daftarMenu.add(new Minuman("Es Jeruk", 7000, "Minuman Dingin"));
        daftarMenu.add(new Minuman("Kopi", 10000, "Minuman Panas"));
        daftarMenu.add(new Minuman("Jus Alpukat", 15000, "Minuman Dingin"));
        // Default diskon
        daftarMenu.add(new Diskon("Diskon Member", 50000, 10.0)); // Diskon 10% min belanja Rp50.000
        daftarMenu.add(new Diskon("Promo Gajian", 100000, 15.0)); // Diskon 15% min belanja Rp100.000
    }
}