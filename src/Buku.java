/**
 * ================================================================
 *  CLASS: Buku  (Entitas Buku)
 * ================================================================
 *
 *  Merepresentasikan satu eksemplar buku dalam koleksi perpustakaan.
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Class & Object    — Blueprint data sebuah buku
 *  ✔ Constructor       — Overloading 3 konstruktor
 *  ✔ Encapsulation     — Semua field private; akses via getter/setter
 *  ✔ Method            — tampilkanInfo(), toString()
 *
 *  ACCESS MODIFIER:
 *  - isbn, judul, pengarang, kategori, tersedia → private
 *    Alasan: data buku tidak boleh diubah sembarangan dari luar;
 *            hanya method internal (kembalikanBuku, pinjamBuku) yang
 *            boleh mengubah status 'tersedia' via setter.
 * ================================================================
 */
public class Buku {

    // ── ENCAPSULATION: semua field private ───────────────────────
    private final String isbn;        // Identifier unik (immutable)
    private       String judul;
    private       String pengarang;
    private       String kategori;
    private       int    tahunTerbit; // 0 = tidak diketahui
    private       boolean tersedia;   // true = ada di rak

    // ── CONSTRUCTOR OVERLOADING 1 ─────────────────────────────────
    // Minimal: isbn + judul + pengarang
    public Buku(String isbn, String judul, String pengarang) {
        this.isbn        = requireNonBlank(isbn,     "ISBN");
        this.judul       = requireNonBlank(judul,    "Judul");
        this.pengarang   = requireNonBlank(pengarang,"Pengarang");
        this.kategori    = "Umum";
        this.tahunTerbit = 0;
        this.tersedia    = true;
    }

    // ── CONSTRUCTOR OVERLOADING 2 ─────────────────────────────────
    // Dengan kategori
    public Buku(String isbn, String judul, String pengarang, String kategori) {
        this(isbn, judul, pengarang);          // delegasi ke konstruktor 1
        this.kategori = (kategori != null && !kategori.isBlank()) ? kategori.trim() : "Umum";
    }

    // ── CONSTRUCTOR OVERLOADING 3 ─────────────────────────────────
    // Lengkap dengan kategori dan tahun terbit
    public Buku(String isbn, String judul, String pengarang,
                String kategori, int tahunTerbit) {
        this(isbn, judul, pengarang, kategori); // delegasi ke konstruktor 2
        this.tahunTerbit = (tahunTerbit > 0) ? tahunTerbit : 0;
    }

    // ── GETTER ────────────────────────────────────────────────────
    public String  getIsbn()        { return isbn; }
    public String  getJudul()       { return judul; }
    public String  getPengarang()   { return pengarang; }
    public String  getKategori()    { return kategori; }
    public int     getTahunTerbit() { return tahunTerbit; }
    public boolean isTersedia()     { return tersedia; }

    // ── SETTER ────────────────────────────────────────────────────
    /** Hanya Anggota/Perpustakaan yang boleh mengubah status lewat proses resmi. */
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }
    public void setKategori(String kategori)  { this.kategori = kategori; }

    // ── METHOD: Tampilkan Info ────────────────────────────────────
    public void tampilkanInfo() {
        String status = tersedia ? "✔ Tersedia" : "✘ Dipinjam";
        System.out.printf("  %-12s %s%n",       "ISBN     :", isbn);
        System.out.printf("  %-12s %s%n",       "Judul    :", judul);
        System.out.printf("  %-12s %s%n",       "Pengarang:", pengarang);
        System.out.printf("  %-12s %s%n",       "Kategori :", kategori);
        System.out.printf("  %-12s %s%n",       "Tahun    :", tahunTerbit > 0 ? tahunTerbit : "-");
        System.out.printf("  %-12s %s%n",       "Status   :", status);
    }

    // ── OVERRIDE toString ─────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("%-30s | %-18s | %-12s | %s",
                judul, pengarang, kategori,
                tersedia ? "Tersedia" : "Dipinjam");
    }

    // ── PRIVATE HELPER ────────────────────────────────────────────
    private static String requireNonBlank(String val, String fieldName) {
        if (val == null || val.isBlank())
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong.");
        return val.trim();
    }
}
