import java.util.Scanner;
import java.util.ArrayList;

/**
 * Kelas Utama (Main) untuk menjalankan sistem manajemen restoran.
 * Mengintegrasikan seluruh komponen OOP, penanganan exception, dan operasi File I/O.
 */
public class Main {
    private static final String FILE_MENU = "menu.txt";
    private static final String FILE_STRUK = "struk.txt";

    private static Menu pengelolaMenu = new Menu();
    private static Pesanan pesananAktif = new Pesanan();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Memuat menu dari file teks saat start-up
        pengelolaMenu.loadFromFile(FILE_MENU);

        System.out.println("========================================");
        System.out.println("   SELAMAT DATANG DI RESTORAN MODERN   ");
        System.out.println("      SISTEM MANAJEMEN RESTORAN PBO    ");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n┌──────────────────────────────────────┐");
            System.out.println("│             MENU UTAMA               │");
            System.out.println("├──────────────────────────────────────┤");
            System.out.println("│ 1. Pemesanan Pelanggan               │");
            System.out.println("│ 2. Manajemen Menu (Pemilik)          │");
            System.out.println("│ 3. Tampilkan Struk Pesanan Terakhir  │");
            System.out.println("│ 4. Keluar Aplikasi                   │");
            System.out.println("└──────────────────────────────────────┘");
            System.out.print("Pilih menu (1-4): ");

            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> sesiPemesanan();
                case "2" -> menuManajemen();
                case "3" -> Pesanan.loadStrukFromFile(FILE_STRUK);
                case "4" -> {
                    System.out.println("\n[i] Terima kasih! Program ditutup. Sampai jumpa!");
                    running = false;
                }
                default -> System.out.println("[!] Pilihan tidak valid. Harap masukkan angka 1 sampai 4.");
            }
        }
        scanner.close();
    }

    // =========================================================================
    // MODUL PEMESANAN PELANGGAN
    // =========================================================================

    private static void sesiPemesanan() {
        pesananAktif.resetPesanan();
        
        System.out.println("\n--- Memulai Sesi Pemesanan Baru ---");
        pengelolaMenu.tampilkanDaftarMenu();

        System.out.println("\nFormat pemesanan: Nomor Menu = Jumlah ATAU Nama Menu = Jumlah");
        System.out.println("Contoh  : 1 = 2  atau  Nasi Goreng = 2");
        System.out.println("Ketik   : 'selesai' — untuk mengakhiri pemesanan");
        System.out.println("Ketik   : 'batal'   — untuk membatalkan seluruh pemesanan\n");

        boolean memesan = true;
        while (memesan) {
            System.out.print("Input Pesanan: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("batal")) {
                System.out.println("[i] Sesi pemesanan dibatalkan.");
                return;
            }

            if (input.equalsIgnoreCase("selesai")) {
                if (pesananAktif.getJumlahPesanan() == 0) {
                    System.out.println("[!] Anda belum memesan apapun. Masukkan minimal 1 pesanan.");
                    continue;
                }
                memesan = false;
                break;
            }

            // Validasi keberadaan tanda '='
            if (!input.contains("=")) {
                System.out.println("[!] Format salah. Gunakan: Nomor/Nama Menu = Jumlah (Contoh: 1 = 2)");
                continue;
            }

            String[] bagian = input.split("=", 2);
            String targetMenu = bagian[0].trim();
            String jumlahStr = bagian[1].trim();

            int jumlah;
            try {
                jumlah = Integer.parseInt(jumlahStr);
                if (jumlah <= 0) {
                    System.out.println("[!] Jumlah pesanan harus lebih dari 0.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("[!] Jumlah tidak valid. Harap masukkan angka bulat.");
                continue;
            }

            // Pencarian Menu (Bisa menggunakan Nomor Indeks atau Nama Menu)
            try {
                MenuItem item = null;
                try {
                    // Coba deteksi jika pengguna menginputkan nomor menu
                    int nomorMenu = Integer.parseInt(targetMenu);
                    ArrayList<MenuItem> daftarMenu = pengelolaMenu.getDaftarMenu();
                    if (nomorMenu >= 1 && nomorMenu <= daftarMenu.size()) {
                        item = daftarMenu.get(nomorMenu - 1);
                    } else {
                        throw new MenuNotFoundException("[!] Nomor menu \"" + nomorMenu + "\" tidak terdaftar.");
                    }
                } catch (NumberFormatException e) {
                    // Jika bukan angka, cari berdasarkan nama menu seperti biasa
                    item = pengelolaMenu.cariMenuItem(targetMenu);
                }
                
                // Cegah memesan item yang bertipe Diskon secara langsung
                if (item instanceof Diskon) {
                    System.out.println("[!] Item \"" + item.getNama() + "\" adalah promo diskon dan tidak bisa dipesan langsung!");
                    continue;
                }

                // Tambahkan ke pesanan
                pesananAktif.tambahPesanan(item, jumlah);
                System.out.printf("[✓] Berhasil menambahkan %s x%d%n", item.getNama(), jumlah);

            } catch (MenuNotFoundException e) {
                // Menangkap custom exception dan menampilkan pesan ramah
                System.out.println(e.getMessage());
                System.out.println("[i] Silakan periksa kembali daftar menu di atas.");
            }
        }

        // Proses Pembayaran dan Penawaran Diskon Dinamis
        prosesPembayaran();
    }

    private static void prosesPembayaran() {
        double totalMenu = pesananAktif.hitungTotalMenu();
        double pajak = totalMenu * 0.10;
        double pelayanan = 20000;
        double totalBiaya = totalMenu + pajak + pelayanan;

        // Cari diskon dinamis terbaik yang memenuhi syarat dari daftar menu
        Diskon diskonTerpilih = null;
        double potonganTerbesar = 0;

        for (MenuItem item : pengelolaMenu.getDaftarMenu()) {
            if (item instanceof Diskon d) {
                // Atribut 'harga' diwariskan dari MenuItem dan diisi sebagai syarat minimum belanja
                if (totalMenu >= d.getHarga()) {
                    double potensiPotongan = totalBiaya * (d.getDiskon() / 100.0);
                    if (potensiPotongan > potonganTerbesar) {
                        potonganTerbesar = potensiPotongan;
                        diskonTerpilih = d;
                    }
                }
            }
        }

        double totalAkhir = totalBiaya - potonganTerbesar;

        // Simpan struk ke file teks
        pesananAktif.saveStrukToFile(FILE_STRUK, totalMenu, pajak, pelayanan, potonganTerbesar, totalAkhir, diskonTerpilih);

        // Memuat kembali struk dari file untuk ditampilkan ke pelanggan
        // Memenuhi syarat: "menyimpan struk pesananan pelanggan dan memuat dari file teks"
        Pesanan.loadStrukFromFile(FILE_STRUK);
    }

    // =========================================================================
    // MODUL MANAJEMEN MENU (ADMIN)
    // =========================================================================

    private static void menuManajemen() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n===== PANEL MANAJEMEN MENU =====");
            System.out.println("1. Tampilkan Daftar Menu");
            System.out.println("2. Tambah Menu Baru");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali ke Menu Utama");
            System.out.print("Pilih (1-4): ");

            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> pengelolaMenu.tampilkanDaftarMenu();
                case "2" -> tambahMenuBaru();
                case "3" -> hapusMenuDariDaftar();
                case "4" -> kembali = true;
                default -> System.out.println("[!] Pilihan tidak valid. Harap pilih angka 1 sampai 4.");
            }
        }
    }

    private static void tambahMenuBaru() {
        System.out.println("\n--- Tambah Item Menu Baru ---");
        System.out.println("Pilih jenis item:");
        System.out.println("1. Makanan");
        System.out.println("2. Minuman");
        System.out.println("3. Diskon/Promo");
        System.out.print("Pilihan (1-3): ");
        String jenis = scanner.nextLine().trim();

        if (!jenis.equals("1") && !jenis.equals("2") && !jenis.equals("3")) {
            System.out.println("[!] Jenis menu tidak valid.");
            return;
        }

        System.out.print("Masukkan Nama Menu: ");
        String nama = scanner.nextLine().trim();
        if (nama.isEmpty()) {
            System.out.println("[!] Nama menu tidak boleh kosong.");
            return;
        }

        // Cek apakah menu sudah terdaftar untuk menghindari duplikasi
        for (MenuItem item : pengelolaMenu.getDaftarMenu()) {
            if (item.getNama().equalsIgnoreCase(nama)) {
                System.out.println("[!] Gagal. Menu dengan nama \"" + nama + "\" sudah terdaftar.");
                return;
            }
        }

        double nilaiUtama = 0; // representasi harga atau minimum belanja
        while (true) {
            if (jenis.equals("3")) {
                System.out.print("Masukkan Syarat Minimum Belanja (Rp): ");
            } else {
                System.out.print("Masukkan Harga (Rp): ");
            }
            
            try {
                nilaiUtama = Double.parseDouble(scanner.nextLine().trim());
                if (nilaiUtama < 0) {
                    System.out.println("[!] Nilai tidak boleh kurang dari 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("[!] Input salah. Masukkan angka yang valid.");
            }
        }

        if (jenis.equals("1")) {
            System.out.print("Masukkan Jenis Makanan (contoh: Makanan Utama, Camilan): ");
            String jenisMakan = scanner.nextLine().trim();
            if (jenisMakan.isEmpty()) jenisMakan = "Makanan";
            
            Makanan baru = new Makanan(nama, nilaiUtama, jenisMakan);
            pengelolaMenu.tambahItem(baru);
            System.out.println("[✓] Makanan \"" + nama + "\" berhasil ditambahkan.");

        } else if (jenis.equals("2")) {
            System.out.print("Masukkan Jenis Minuman (contoh: Dingin, Panas, Jus): ");
            String jenisMinum = scanner.nextLine().trim();
            if (jenisMinum.isEmpty()) jenisMinum = "Minuman";
            
            Minuman baru = new Minuman(nama, nilaiUtama, jenisMinum);
            pengelolaMenu.tambahItem(baru);
            System.out.println("[✓] Minuman \"" + nama + "\" berhasil ditambahkan.");

        } else {
            double persenDiskon = 0;
            while (true) {
                System.out.print("Masukkan Persentase Diskon (0 - 100%): ");
                try {
                    persenDiskon = Double.parseDouble(scanner.nextLine().trim());
                    if (persenDiskon < 0 || persenDiskon > 100) {
                        System.out.println("[!] Persentase diskon harus bernilai antara 0 sampai 100.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("[!] Input salah. Masukkan angka yang valid.");
                }
            }

            Diskon baru = new Diskon(nama, nilaiUtama, persenDiskon);
            pengelolaMenu.tambahItem(baru);
            System.out.println("[✓] Diskon \"" + nama + "\" berhasil ditambahkan.");
        }

        // Simpan setiap kali ada perubahan menu
        pengelolaMenu.saveToFile(FILE_MENU);
    }

    private static void hapusMenuDariDaftar() {
        System.out.println("\n--- Hapus Item Menu ---");
        ArrayList<MenuItem> list = pengelolaMenu.getDaftarMenu();
        if (list.isEmpty()) {
            System.out.println("[!] Daftar menu kosong.");
            return;
        }

        System.out.println("Daftar Menu Saat Ini:");
        for (int i = 0; i < list.size(); i++) {
            MenuItem item = list.get(i);
            if (item instanceof Makanan m) {
                System.out.printf("  %d. %s [Makanan - Rp%,.0f]%n", (i + 1), m.getNama(), m.getHarga());
            } else if (item instanceof Minuman min) {
                System.out.printf("  %d. %s [Minuman - Rp%,.0f]%n", (i + 1), min.getNama(), min.getHarga());
            } else if (item instanceof Diskon d) {
                System.out.printf("  %d. %s [Diskon - %s, Min Belanja Rp%,.0f, Diskon %.0f%%]%n", 
                    (i + 1), d.getNama(), d.getKategori(), d.getHarga(), d.getDiskon());
            }
        }

        int indexPilih = -1;
        while (true) {
            System.out.print("Pilih nomor menu yang ingin dihapus (atau 0 untuk batal): ");
            try {
                indexPilih = Integer.parseInt(scanner.nextLine().trim());
                if (indexPilih == 0) return;
                if (indexPilih < 1 || indexPilih > list.size()) {
                    System.out.println("[!] Nomor di luar jangkauan.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukkan angka indeks yang valid.");
            }
        }

        int indexHapus = indexPilih - 1;
        String namaDihapus = list.get(indexHapus).getNama();
        pengelolaMenu.hapusItem(indexHapus);
        System.out.println("[✓] Menu \"" + namaDihapus + "\" berhasil dihapus.");

        // Simpan setiap kali ada perubahan menu
        pengelolaMenu.saveToFile(FILE_MENU);
    }
}