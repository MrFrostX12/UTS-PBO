import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ================================================================
 *  CLASS: Peminjaman  (Transaksi Peminjaman Buku)
 * ================================================================
 *
 *  Merekam satu transaksi peminjaman dari anggota ke buku tertentu.
 *  Setiap instance mewakili satu sesi pinjam-kembali.
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Class & Object    — Blueprint data satu transaksi
 *  ✔ Constructor       — 3 overloading:
 *                          (1) Default: nim+nama+isbn+judul (tanggal = hari ini)
 *                          (2) Custom tanggal pinjam (untuk testing/historis)
 *                          (3) Full restore: tanggal pinjam + jatuh tempo kustom
 *                              (dipakai DataStore saat memuat data dari disk)
 *  ✔ Encapsulation     — Field private; state berubah lewat method
 *  ✔ Method            — kembalikanBuku(), isTerlambat(), hitungDenda()
 *
 *  ACCESS MODIFIER:
 *  - idPeminjaman, nimAnggota, ... → private final (immutable setelah dibuat)
 *  - tanggalKembali, sudahDikembalikan → private (berubah saat dikembalikan)
 *  - idCounter → private static (shared antar semua instance)
 *  - setTanggalKembaliDanStatus() → package-private (hanya DataStore yg pakai)
 * ================================================================
 */
public class Peminjaman {

    // ── KONSTANTA ─────────────────────────────────────────────────
    private static final int  LAMA_PINJAM_HARI = 7;    // batas pinjam default
    private static final long DENDA_PER_HARI   = 500L; // Rp 500 per hari

    // ── COUNTER ID ────────────────────────────────────────────────
    private static int idCounter = 1;  // auto-increment, shared semua objek

    // ── ENCAPSULATION: field private ─────────────────────────────
    private final int       idPeminjaman;
    private final String    nimAnggota;
    private final String    namaAnggota;
    private final String    isbnBuku;
    private final String    judulBuku;
    private final LocalDate tanggalPinjam;
    private final LocalDate jatuhTempo;    // tanggalPinjam + LAMA_PINJAM_HARI

    private LocalDate tanggalKembali;
    private boolean   sudahDikembalikan;

    // ════════════════════════════════════════════════════════════
    //  CONSTRUCTOR OVERLOADING
    // ════════════════════════════════════════════════════════════

    // ── OVERLOAD 1 ────────────────────────────────────────────────
    // Tanggal pinjam = hari ini (paling sering dipakai di runtime)
    public Peminjaman(String nimAnggota, String namaAnggota,
                      String isbnBuku,  String judulBuku) {
        this(nimAnggota, namaAnggota, isbnBuku, judulBuku, LocalDate.now());
    }

    // ── OVERLOAD 2 ────────────────────────────────────────────────
    // Custom tanggal pinjam; jatuh tempo = tanggalPinjam + 7 hari
    // Berguna untuk testing atau import data historis
    public Peminjaman(String nimAnggota, String namaAnggota,
                      String isbnBuku,  String judulBuku,
                      LocalDate tanggalPinjam) {
        this.idPeminjaman      = idCounter++;
        this.nimAnggota        = nimAnggota;
        this.namaAnggota       = namaAnggota;
        this.isbnBuku          = isbnBuku;
        this.judulBuku         = judulBuku;
        this.tanggalPinjam     = tanggalPinjam;
        this.jatuhTempo        = tanggalPinjam.plusDays(LAMA_PINJAM_HARI);
        this.tanggalKembali    = null;
        this.sudahDikembalikan = false;
    }

    // ── OVERLOAD 3 ────────────────────────────────────────────────
    // Full restore dari DataStore: tanggal pinjam + jatuh tempo eksplisit.
    // Dipakai HANYA oleh DataStore.parsePeminjaman() agar jatuh tempo
    // yang tersimpan di file tidak di-overwrite oleh kalkulasi baru.
    public Peminjaman(String nimAnggota, String namaAnggota,
                      String isbnBuku,  String judulBuku,
                      LocalDate tanggalPinjam, LocalDate jatuhTempo) {
        this.idPeminjaman      = idCounter++;
        this.nimAnggota        = nimAnggota;
        this.namaAnggota       = namaAnggota;
        this.isbnBuku          = isbnBuku;
        this.judulBuku         = judulBuku;
        this.tanggalPinjam     = tanggalPinjam;
        this.jatuhTempo        = jatuhTempo;   // langsung pakai nilai tersimpan
        this.tanggalKembali    = null;
        this.sudahDikembalikan = false;
    }

    // ── GETTER ────────────────────────────────────────────────────
    public int       getIdPeminjaman()     { return idPeminjaman; }
    public String    getNimAnggota()       { return nimAnggota; }
    public String    getNamaAnggota()      { return namaAnggota; }
    public String    getIsbnBuku()         { return isbnBuku; }
    public String    getJudulBuku()        { return judulBuku; }
    public LocalDate getTanggalPinjam()    { return tanggalPinjam; }
    public LocalDate getJatuhTempo()       { return jatuhTempo; }
    public LocalDate getTanggalKembali()   { return tanggalKembali; }
    public boolean   isSudahDikembalikan() { return sudahDikembalikan; }

    // ── STATIC HELPER ─────────────────────────────────────────────
    /**
     * Menyinkronkan idCounter setelah DataStore memuat data dari disk,
     * sehingga ID peminjaman baru tidak bertabrakan dengan yang lama.
     */
    public static void setIdCounter(int nextId) {
        if (nextId > idCounter) idCounter = nextId;
    }

    // ── METHOD: Kembalikan Buku ───────────────────────────────────
    /**
     * Menandai peminjaman sebagai selesai (tanggal kembali = hari ini).
     * @throws IllegalStateException jika sudah dikembalikan sebelumnya
     */
    public void kembalikanBuku() {
        if (sudahDikembalikan)
            throw new IllegalStateException(
                "Buku \"" + judulBuku + "\" sudah pernah dikembalikan.");
        this.tanggalKembali    = LocalDate.now();
        this.sudahDikembalikan = true;
    }

    /**
     * Dipakai DataStore untuk memulihkan status pengembalian dari file.
     * Package-private: tidak perlu diakses dari luar package ini.
     */
    void setTanggalKembaliDanStatus(LocalDate tanggal) {
        this.tanggalKembali    = tanggal;
        this.sudahDikembalikan = true;
    }

    // ── METHOD: Cek Keterlambatan ─────────────────────────────────
    /**
     * @return true jika pengembalian sudah/akan melewati jatuh tempo
     */
    public boolean isTerlambat() {
        LocalDate acuan = sudahDikembalikan ? tanggalKembali : LocalDate.now();
        return acuan.isAfter(jatuhTempo);
    }

    // ── METHOD: Hitung Denda ─────────────────────────────────────
    /**
     * Menghitung denda berdasarkan hari keterlambatan.
     * @return total denda dalam rupiah (0 jika tidak terlambat)
     */
    public long hitungDenda() {
        if (!isTerlambat()) return 0L;
        LocalDate acuan   = sudahDikembalikan ? tanggalKembali : LocalDate.now();
        long      selisih = ChronoUnit.DAYS.between(jatuhTempo, acuan);
        return selisih * DENDA_PER_HARI;
    }

    // ── METHOD: Sisa Hari ─────────────────────────────────────────
    /**
     * Mengembalikan berapa hari tersisa sebelum jatuh tempo.
     * Nilai negatif berarti sudah terlambat.
     */
    public long sisaHari() {
        if (sudahDikembalikan) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), jatuhTempo);
    }

    // ── METHOD: Tampilkan Info ────────────────────────────────────
    public void tampilkanInfo() {
        String statusStr;
        if (sudahDikembalikan) {
            statusStr = "SELESAI (kembali: " + tanggalKembali + ")";
        } else {
            long sisa = sisaHari();
            statusStr = sisa >= 0
                    ? "AKTIF  (sisa " + sisa + " hari)"
                    : "AKTIF  (\u26a0 TERLAMBAT " + Math.abs(sisa) + " hari!)";
        }

        System.out.printf("  %-14s: #%d%n",          "ID Peminjaman", idPeminjaman);
        System.out.printf("  %-14s: %s (%s)%n",      "Anggota",       namaAnggota, nimAnggota);
        System.out.printf("  %-14s: %s (ISBN: %s)%n","Buku",          judulBuku,   isbnBuku);
        System.out.printf("  %-14s: %s%n",            "Tgl Pinjam",    tanggalPinjam);
        System.out.printf("  %-14s: %s%n",            "Jatuh Tempo",   jatuhTempo);
        System.out.printf("  %-14s: %s%n",            "Status",        statusStr);
        if (isTerlambat()) {
            System.out.printf("  %-14s: Rp %,d%n",   "Denda",         hitungDenda());
        }
    }

    // ── OVERRIDE toString ─────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("Peminjaman#%03d | %-12s | %-28s | %s",
                idPeminjaman, nimAnggota, judulBuku,
                sudahDikembalikan ? "SELESAI" : "AKTIF");
    }
}
