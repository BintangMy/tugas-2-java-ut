/**
 * Custom Exception untuk menangani kejadian ketika item menu tidak ditemukan.
 * Menerapkan konsep Exception Handling.
 */
public class MenuNotFoundException extends Exception {
    
    /**
     * Konstruktor default dengan pesan kesalahan kustom.
     *
     * @param message Pesan detail kesalahan
     */
    public MenuNotFoundException(String message) {
        super(message);
    }
}
