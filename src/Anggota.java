import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================================
 *  CLASS: Anggota  extends Person  (Child Class / Subclass)
 * ================================================================
 *
 *  Merepresentasikan mahasiswa yang terdaftar sebagai anggota
 *  perpustakaan. Mewarisi atribut dasar (nama, id) dari Person
 *  dan menambah data spesifik anggota (NIM, aturan pinjam).
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Inheritance   — extends Person; dapat nama & id dari parent
 *  ✔ Encapsulation — Field private; akses via getter
 *  ✔ Constructor   — 2 overloading (NIM saja / nama + NIM)
 *  ✔ Overloading   — pinjamBuku() dua versi parameter berbeda
 *  ✔ Method        — tampilkanInfo(), kembalikanBuku(), dll.
 *
 *  ATURAN BISNIS (NIM → Maks Pinjam):
 *    Digit terakhir NIM  0–3  → maks 2 buku
 *    Digit terakhir NIM  4–6  → maks 3 buku
 *    Digit terakhir NIM  7–9  → maks 5 buku
 *
 *  ACCESS MODIFIER:
 *  - nim, maxBuku           → private final (immutable)
 *  - riwayatPeminjaman,
 *    peminjamanAktif        → private final (List; referensi immutable,
 *                             isinya boleh berubah)
 *  - hitungMaxBuku()        → private (logika internal, tidak perlu
 *                             diekspos keluar class)
 *  - tambahRiwayatDariLoad()
 *    tambahPeminjamanAktifDariLoad() → package-private (hanya DataStore)
 * ================================================================
 */
public class Anggota extends Person {

    // ── ENCAPSULATION: field private ─────────────────────────────
    private final String           nim;
    private final int              maxBuku;
    private final List<Peminjaman> riwayatPeminjaman;
    private final List<Peminjaman> peminjamanAktif;

    // ════════════════════════════════════════════════════════════
    //  CONSTRUCTOR OVERLOADING
    // ════════════════════════════════════════════════════════════

    // ── OVERLOAD 1 ────────────────────────────────────────────────
    // Hanya NIM — nama di-generate otomatis "Anggota-<NIM>"
    public Anggota(String nim) {
        super("Anggota-" + nim, nim);
        this.nim               = nim;
        this.maxBuku           = hitungMaxBuku(nim);
        this.riwayatPeminjaman = new ArrayList<>();
        this.peminjamanAktif   = new ArrayList<>();
    }

    // ── OVERLOAD 2 ────────────────────────────────────────────────
    // Nama + NIM (paling umum digunakan)
    public Anggota(String nama, String nim) {
        super(nama, nim);
        this.nim               = nim;
        this.maxBuku           = hitungMaxBuku(nim);
        this.riwayatPeminjaman = new ArrayList<>();
        this.peminjamanAktif   = new ArrayList<>();
    }

    // ── GETTER ────────────────────────────────────────────────────
    public String           getNim()                  { return nim; }
    public int              getMaxBuku()              { return maxBuku; }
    public int              getJumlahPinjamanAktif()  { return peminjamanAktif.size(); }
    public List<Peminjaman> getRiwayatPeminjaman()    { return new ArrayList<>(riwayatPeminjaman); }
    public List<Peminjaman> getPeminjamanAktif()      { return new ArrayList<>(peminjamanAktif); }

    // ════════════════════════════════════════════════════════════
    //  METHOD OVERLOADING: pinjamBuku
    // ════════════════════════════════════════════════════════════

    // ── OVERLOAD 1 — Pinjam dengan Objek Buku ────────────────────
    /**
     * Meminjam buku secara langsung menggunakan objek Buku.
     * @param buku objek Buku yang akan dipinjam
     * @return objek Peminjaman yang baru dibuat
     * @throws IllegalStateException jika buku tidak tersedia atau batas pinjam tercapai
     */
    public Peminjaman pinjamBuku(Buku buku) {
        if (!buku.isTersedia())
            throw new IllegalStateException(
                "Buku \"" + buku.getJudul() + "\" sedang tidak tersedia (dipinjam orang lain).");
        if (peminjamanAktif.size() >= maxBuku)
            throw new IllegalStateException(
                "Batas peminjaman tercapai! Anggota \"" + getNama()
                + "\" hanya boleh meminjam " + maxBuku + " buku (NIM=" + nim + ").");

        buku.setTersedia(false);
        Peminjaman p = new Peminjaman(nim, getNama(), buku.getIsbn(), buku.getJudul());
        peminjamanAktif.add(p);
        riwayatPeminjaman.add(p);
        return p;
    }

    // ── OVERLOAD 2 — Pinjam dengan ISBN + Katalog ─────────────────
    /**
     * Meminjam buku menggunakan ISBN; buku dicari dari katalog.
     * Mendelegasikan ke {@link #pinjamBuku(Buku)} setelah buku ditemukan.
     * @param isbn    ISBN buku yang akan dipinjam
     * @param katalog daftar semua buku di perpustakaan
     * @return objek Peminjaman yang baru dibuat
     * @throws IllegalArgumentException jika ISBN tidak ditemukan
     */
    public Peminjaman pinjamBuku(String isbn, List<Buku> katalog) {
        Buku buku = katalog.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() ->
                    new IllegalArgumentException("Buku dengan ISBN \"" + isbn + "\" tidak ditemukan di katalog."));
        return pinjamBuku(buku);   // delegasi ke overload 1
    }

    // ── METHOD: Kembalikan Buku ───────────────────────────────────
    /**
     * Memproses pengembalian buku dari anggota.
     * @param buku objek Buku yang dikembalikan
     * @return objek Peminjaman yang sudah diselesaikan
     * @throws IllegalStateException jika anggota tidak sedang meminjam buku tersebut
     */
    public Peminjaman kembalikanBuku(Buku buku) {
        Peminjaman target = peminjamanAktif.stream()
                .filter(p -> p.getIsbnBuku().equalsIgnoreCase(buku.getIsbn()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                    "Tidak ada peminjaman aktif untuk buku \""
                    + buku.getJudul() + "\" atas nama " + getNama() + "."));

        target.kembalikanBuku();
        buku.setTersedia(true);
        peminjamanAktif.remove(target);
        return target;
    }

    // ── METHOD: Restore dari DataStore ───────────────────────────
    /**
     * Menambahkan record peminjaman ke riwayat saat memuat dari disk.
     * Package-private — hanya diakses oleh DataStore.
     */
    void tambahRiwayatDariLoad(Peminjaman p) {
        riwayatPeminjaman.add(p);
    }

    /**
     * Menambahkan record peminjaman ke daftar aktif saat memuat dari disk.
     * Package-private — hanya diakses oleh DataStore.
     */
    void tambahPeminjamanAktifDariLoad(Peminjaman p) {
        peminjamanAktif.add(p);
    }

    // ── METHOD: Tampilkan Info ────────────────────────────────────
    @Override
    public void tampilkanInfo() {
        char digit    = nim.charAt(nim.length() - 1);
        int  n        = Character.getNumericValue(digit);
        String golongan = n <= 3 ? "0-3" : n <= 6 ? "4-6" : "7-9";

        System.out.printf("  %-20s: %s%n",      "Nama",              getNama());
        System.out.printf("  %-20s: %s%n",      "NIM",               nim);
        System.out.printf("  %-20s: %s%n",      "Digit Akhir NIM",   digit + " (golongan " + golongan + ")");
        System.out.printf("  %-20s: %d buku%n", "Maks Pinjam",       maxBuku);
        System.out.printf("  %-20s: %d buku%n", "Pinjaman Aktif",    peminjamanAktif.size());
        System.out.printf("  %-20s: %d transaksi%n","Total Riwayat", riwayatPeminjaman.size());
        if (!peminjamanAktif.isEmpty()) {
            System.out.println("  Buku sedang dipinjam:");
            peminjamanAktif.forEach(p ->
                System.out.printf("    • %s (jatuh tempo: %s)%n",
                        p.getJudulBuku(), p.getJatuhTempo()));
        }
    }

    // ── OVERRIDE getRole (dari Person abstract) ───────────────────
    @Override
    public String getRole() { return "Anggota"; }

    // ── PRIVATE HELPER: Hitung Maks Buku ─────────────────────────
    /**
     * Menentukan maksimum buku berdasarkan digit terakhir NIM.
     * Bersifat internal class sehingga akses private.
     *
     *   Digit akhir 0–3 → 2 buku
     *   Digit akhir 4–6 → 3 buku
     *   Digit akhir 7–9 → 5 buku
     */
    private int hitungMaxBuku(String nim) {
        if (nim == null || nim.isBlank()) return 2;
        char c = nim.charAt(nim.length() - 1);
        if (!Character.isDigit(c)) return 2;
        int angka = Character.getNumericValue(c);
        if (angka <= 3) return 2;
        if (angka <= 6) return 3;
        return 5; // 7-9
    }
}
