import java.util.Scanner;

public class Main {

    // =====================================================================
    // DATA MENU (disimpan dalam array, bisa bertambah saat runtime)
    // =====================================================================
    static Menu[] daftarMenu = {
            new Menu("Nasi Padang", 25000, "Makanan"),
            new Menu("Nasi Goreng", 20000, "Makanan"),
            new Menu("Mie Ayam", 15000, "Makanan"),
            new Menu("Sate Ayam", 30000, "Makanan"),
            new Menu("Es Teh", 5000, "Minuman"),
            new Menu("Es Jeruk", 7000, "Minuman"),
            new Menu("Kopi", 10000, "Minuman"),
            new Menu("Jus Alpukat", 15000, "Minuman")
    };
    static int jumlahMenu = 8; // jumlah menu aktif

    // Array pesanan pelanggan (maks 50 item)
    static Menu[] pesananMenu = new Menu[50];
    static int[] pesananJumlah = new int[50];
    static int jumlahPesanan = 0;

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   SELAMAT DATANG DI RESTORAN KAMI!    ");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n===== MENU UTAMA =====");
            System.out.println("1. Pemesanan Pelanggan");
            System.out.println("2. Manajemen Menu (Pemilik)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu: ");

            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> menuPelanggan();
                case "2" -> menuManajemen();
                case "3" -> {
                    System.out.println("\nTerima kasih! Sampai jumpa!");
                    running = false;
                }
                default -> System.out.println("[!] Pilihan tidak valid. Silakan masukkan 1, 2, atau 3.");
            }
        }

        scanner.close();
    }

    static void menuPelanggan() {
        // Reset pesanan setiap sesi baru
        jumlahPesanan = 0;

        tampilkanMenu();
        inputPesanan();
        cetakStruk();
    }

    static void tampilkanMenu() {
        System.out.println("\n========================================");
        System.out.println("         DAFTAR MENU RESTORAN           ");
        System.out.println("========================================");

        // Tampilkan kategori Makanan
        System.out.println("  --- Makanan ---");
        boolean adaMakanan = false;
        for (int i = 0; i < jumlahMenu; i++) {
            if (daftarMenu[i].kategori.equalsIgnoreCase("Makanan")) {
                System.out.printf("  %-20s Rp%,.0f%n", daftarMenu[i].nama, daftarMenu[i].harga);
                adaMakanan = true;
            }
        }
        if (!adaMakanan)
            System.out.println("  (Tidak ada menu makanan)");

        // Tampilkan kategori Minuman
        System.out.println("\n  --- Minuman ---");
        boolean adaMinuman = false;
        for (int i = 0; i < jumlahMenu; i++) {
            if (daftarMenu[i].kategori.equalsIgnoreCase("Minuman")) {
                System.out.printf("  %-20s Rp%,.0f%n", daftarMenu[i].nama, daftarMenu[i].harga);
                adaMinuman = true;
            }
        }
        if (!adaMinuman)
            System.out.println("  (Tidak ada menu minuman)");

        System.out.println("========================================");
    }

    static Menu cariMenu(String nama) {
        for (int i = 0; i < jumlahMenu; i++) {
            if (daftarMenu[i].nama.equalsIgnoreCase(nama)) {
                return daftarMenu[i];
            }
        }
        return null;
    }

    static void cetakStruk() {
        System.out.println("\n========================================");
        System.out.println("            STRUK PESANAN               ");
        System.out.println("========================================");

        // Hitung total harga menu
        double totalMenu = 0;
        for (int i = 0; i < jumlahPesanan; i++) {
            double subtotal = pesananMenu[i].harga * pesananJumlah[i];
            totalMenu += subtotal;
            System.out.printf("  %-20s%n", pesananMenu[i].nama);
            System.out.printf("  %d x Rp%,.0f%25s Rp%,.0f%n",
                    pesananJumlah[i], pesananMenu[i].harga, "=", subtotal);
        }

        System.out.println("----------------------------------------");

        double pajak = totalMenu * 0.10;
        double biayaPelayanan = 20000;
        double totalBiaya = totalMenu + pajak + biayaPelayanan;

        System.out.printf("  %-30s Rp%,.0f%n", "Total Harga Menu", totalMenu);
        System.out.printf("  %-30s Rp%,.0f%n", "Pajak (10%)", pajak);
        System.out.printf("  %-30s Rp%,.0f%n", "Biaya Pelayanan", biayaPelayanan);
        System.out.println("----------------------------------------");
        System.out.printf("  %-30s Rp%,.0f%n", "Total Biaya", totalBiaya);

        // ---- Diskon & Penawaran Khusus (berdasarkan totalMenu) ----
        double potongan = 0;
        String infoPenawaran = "";

        if (totalMenu > 100000) {
            // Diskon 10% dari total biaya keseluruhan
            potongan = totalBiaya * 0.10;
            infoPenawaran = "Diskon 10% (Total menu > Rp100.000)";

        } else if (totalMenu > 50000) {
            // Beli 1 gratis 1 untuk salah satu minuman yang dipesan
            for (int i = 0; i < jumlahPesanan; i++) {
                if (pesananMenu[i].kategori.equalsIgnoreCase("Minuman")) {
                    potongan = pesananMenu[i].harga; // gratis 1 item
                    infoPenawaran = "Beli 1 Gratis 1: " + pesananMenu[i].nama;
                    break;
                }
            }
            if (infoPenawaran.isEmpty()) {
                infoPenawaran = "Syarat promo terpenuhi, namun tidak ada minuman dalam pesanan.";
            }
        }

        // Tampilkan penawaran jika ada
        if (!infoPenawaran.isEmpty()) {
            System.out.println("\n  --- PENAWARAN KHUSUS ---");
            System.out.println("  " + infoPenawaran);
            if (potongan > 0) {
                System.out.printf("  %-30s -Rp%,.0f%n", "Potongan Harga", potongan);
            }
        }

        double totalBayar = totalBiaya - potongan;
        System.out.println("========================================");
        System.out.printf("  %-30s Rp%,.0f%n", "TOTAL PEMBAYARAN", totalBayar);
        System.out.println("========================================\n");
    }

    static void inputPesanan() {
        System.out.println("\nMasukkan pesanan Anda.");
        System.out.println("Format  : Nama Menu = Jumlah  (contoh: Nasi Goreng = 2)");
        System.out.println("Ketik   : selesai  — untuk mengakhiri pemesanan\n");

        while (true) {
            System.out.print("Pesanan: ");
            String input = scanner.nextLine().trim();

            // Kondisi selesai
            if (input.equalsIgnoreCase("selesai")) {
                if (jumlahPesanan == 0) {
                    System.out.println("[!] Anda belum memesan apapun. Masukkan minimal 1 pesanan.");
                    continue;
                }
                break;
            }

            // Validasi format
            if (!input.contains("=")) {
                System.out.println("[!] Format salah. Gunakan: Nama Menu = Jumlah");
                continue;
            }

            String[] bagian = input.split("=", 2);
            String namaPesan = bagian[0].trim();
            String jumlahStr = bagian[1].trim();

            // Validasi nama menu
            Menu menuDipilih = cariMenu(namaPesan);
            if (menuDipilih == null) {
                System.out.println("[!] Menu \"" + namaPesan + "\" tidak ditemukan. Periksa kembali nama menu.");
                continue;
            }

            // Validasi jumlah
            int jumlah;
            try {
                jumlah = Integer.parseInt(jumlahStr);
                if (jumlah <= 0) {
                    System.out.println("[!] Jumlah harus lebih dari 0.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Jumlah tidak valid. Masukkan angka.");
                continue;
            }

            // Cek apakah menu sudah pernah dipesan → tambah jumlahnya
            boolean sudahAda = false;
            for (int i = 0; i < jumlahPesanan; i++) {
                if (pesananMenu[i].nama.equalsIgnoreCase(menuDipilih.nama)) {
                    pesananJumlah[i] += jumlah;
                    System.out.println("[✓] " + menuDipilih.nama + " ditambahkan. Total: " + pesananJumlah[i]);
                    sudahAda = true;
                    break;
                }
            }

            if (!sudahAda) {
                pesananMenu[jumlahPesanan] = menuDipilih;
                pesananJumlah[jumlahPesanan] = jumlah;
                jumlahPesanan++;
                System.out.println("[✓] " + menuDipilih.nama + " x" + jumlah + " ditambahkan.");
            }
        }
    }

    static void tambahMenu() {
        System.out.println("\n--- Tambah Menu Baru ---");
        System.out.println("(Ketik 'selesai' pada nama menu untuk berhenti)");

        while (true) {
            System.out.print("Nama menu baru: ");
            String nama = scanner.nextLine().trim();
            if (nama.equalsIgnoreCase("selesai"))
                break;
            if (nama.isEmpty()) {
                System.out.println("[!] Nama tidak boleh kosong.");
                continue;
            }

            // Validasi kategori
            String kategori = "";
            while (true) {
                System.out.print("Kategori (Makanan/Minuman): ");
                kategori = scanner.nextLine().trim();
                if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                    break;
                }
                System.out.println("[!] Kategori harus 'Makanan' atau 'Minuman'.");
            }

            // Validasi harga
            double harga = 0;
            while (true) {
                System.out.print("Harga: Rp");
                String hargaStr = scanner.nextLine().trim();
                try {
                    harga = Double.parseDouble(hargaStr);
                    if (harga <= 0) {
                        System.out.println("[!] Harga harus lebih dari 0.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("[!] Masukkan angka yang valid.");
                }
            }

            // Tambah ke array (expand jika perlu)
            if (jumlahMenu >= daftarMenu.length) {
                Menu[] baru = new Menu[daftarMenu.length + 10];
                for (int i = 0; i < jumlahMenu; i++)
                    baru[i] = daftarMenu[i];
                daftarMenu = baru;
            }
            daftarMenu[jumlahMenu] = new Menu(nama, harga, kapitalisasi(kategori));
            jumlahMenu++;
            System.out.println("[✓] Menu \"" + nama + "\" berhasil ditambahkan.");
        }
    }

    static void ubahHarga() {
        System.out.println("\n--- Ubah Harga Menu ---");
        tampilkanMenuBernomor();

        System.out.print("Masukkan nomor menu yang ingin diubah: ");
        int nomor = inputNomorMenu();
        if (nomor == -1)
            return;

        Menu m = daftarMenu[nomor];
        System.out.printf("Menu    : %s%n", m.nama);
        System.out.printf("Harga saat ini : Rp%,.0f%n", m.harga);

        double hargaBaru = 0;
        while (true) {
            System.out.print("Harga baru: Rp");
            try {
                hargaBaru = Double.parseDouble(scanner.nextLine().trim());
                if (hargaBaru <= 0) {
                    System.out.println("[!] Harga harus lebih dari 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka yang valid.");
            }
        }

        System.out.printf("Konfirmasi ubah harga \"%s\" dari Rp%,.0f → Rp%,.0f? (Ya/Tidak): ",
                m.nama, m.harga, hargaBaru);
        String konfirmasi = scanner.nextLine().trim();

        if (konfirmasi.equalsIgnoreCase("Ya")) {
            m.harga = hargaBaru;
            System.out.println("[✓] Harga \"" + m.nama + "\" berhasil diubah.");
        } else {
            System.out.println("[i] Perubahan dibatalkan.");
        }
    }

    static void hapusMenu() {
        System.out.println("\n--- Hapus Menu ---");
        tampilkanMenuBernomor();

        System.out.print("Masukkan nomor menu yang ingin dihapus: ");
        int nomor = inputNomorMenu();
        if (nomor == -1)
            return;

        System.out.printf("Konfirmasi hapus menu \"%s\"? (Ya/Tidak): ", daftarMenu[nomor].nama);
        String konfirmasi = scanner.nextLine().trim();

        if (konfirmasi.equalsIgnoreCase("Ya")) {
            String namaHapus = daftarMenu[nomor].nama;
            // Geser array ke kiri
            for (int i = nomor; i < jumlahMenu - 1; i++) {
                daftarMenu[i] = daftarMenu[i + 1];
            }
            daftarMenu[jumlahMenu - 1] = null;
            jumlahMenu--;
            System.out.println("[✓] Menu \"" + namaHapus + "\" berhasil dihapus.");
        } else {
            System.out.println("[i] Penghapusan dibatalkan.");
        }
    }

    static void tampilkanMenuBernomor() {
        System.out.println("\n  No  Nama Menu              Kategori    Harga");
        System.out.println("  --  ---------------------  ----------  ----------");
        for (int i = 0; i < jumlahMenu; i++) {
            System.out.printf("  %-3d %-22s %-10s Rp%,.0f%n",
                    (i + 1), daftarMenu[i].nama, daftarMenu[i].kategori, daftarMenu[i].harga);
        }
    }

    static int inputNomorMenu() {
        while (true) {
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("batal"))
                return -1;
            try {
                int nomor = Integer.parseInt(input);
                if (nomor >= 1 && nomor <= jumlahMenu) {
                    return nomor - 1; // konversi ke index
                }
                System.out.printf("[!] Masukkan angka antara 1 dan %d (atau 'batal'): ", jumlahMenu);
            } catch (NumberFormatException e) {
                System.out.printf("[!] Input tidak valid. Masukkan angka 1–%d (atau 'batal'): ", jumlahMenu);
            }
        }
    }

    static String kapitalisasi(String s) {
        if (s == null || s.isEmpty())
            return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    static void menuManajemen() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== MANAJEMEN MENU =====");
            System.out.println("1. Lihat Daftar Menu");
            System.out.println("2. Tambah Menu Baru");
            System.out.println("3. Ubah Harga Menu");
            System.out.println("4. Hapus Menu");
            System.out.println("5. Kembali ke Menu Utama");
            System.out.print("Pilih: ");

            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> tampilkanMenu();
                case "2" -> tambahMenu();
                case "3" -> ubahHarga();
                case "4" -> hapusMenu();
                case "5" -> kembali = true;
                default -> System.out.println("[!] Pilihan tidak valid. Masukkan 1–5.");
            }
        }
    }

}