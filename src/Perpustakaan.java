import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================================
 *  CLASS: Perpustakaan  (Facade / Manager Class)
 * ================================================================
 *
 *  Pusat pengelolaan semua data: katalog buku, daftar anggota,
 *  dan riwayat peminjaman. Menyediakan API tingkat tinggi yang
 *  dipakai oleh Main / menu interaktif.
 *
 *  UPGRADE v2: Terintegrasi dengan DataStore untuk auto-save
 *  setiap kali terjadi perubahan data (tambah/hapus buku,
 *  daftar anggota, pinjam, kembalikan).
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Class & Object    — Blueprint sistem perpustakaan
 *  ✔ Constructor       — 2 overloading (minimal / lengkap dengan kapasitas)
 *  ✔ Encapsulation     — Semua list private; diakses via method public
 *  ✔ Method Overloading— tampilkanKatalog() 3 versi
 *  ✔ Komposisi         — Perpustakaan "memiliki" List<Buku>, List<Anggota>, dll.
 *
 *  ACCESS MODIFIER:
 *  - katalogBuku, daftarAnggota, semuaPeminjaman → private final
 *    Alasan: data inti tidak boleh diganti dari luar; hanya isinya
 *    yang boleh berubah melalui method yang terdefinisi di class ini.
 *  - autoSave()    → private (detail implementasi penyimpanan)
 *  - getter list   → mengembalikan referensi asli (untuk Pustakawan)
 *                    atau salinan defensif (untuk laporan read-only)
 * ================================================================
 */
public class Perpustakaan {

    // ── ENCAPSULATION: field private ─────────────────────────────
    private final String           namaPerpustakaan;
    private final int              kapasitasMaks;      // 0 = tidak terbatas
    private final List<Buku>       katalogBuku;
    private final List<Anggota>    daftarAnggota;
    private final List<Peminjaman> semuaPeminjaman;

    // ── FLAG: Apakah auto-save aktif ─────────────────────────────
    private boolean autoSaveAktif = true;

    // ════════════════════════════════════════════════════════════
    //  CONSTRUCTOR OVERLOADING
    // ════════════════════════════════════════════════════════════

    // ── OVERLOAD 1 — Minimal, kapasitas tidak dibatasi ────────────
    public Perpustakaan(String namaPerpustakaan) {
        this(namaPerpustakaan, 0);
    }

    // ── OVERLOAD 2 — Dengan kapasitas maksimum koleksi buku ───────
    public Perpustakaan(String namaPerpustakaan, int kapasitasMaks) {
        if (namaPerpustakaan == null || namaPerpustakaan.isBlank())
            throw new IllegalArgumentException("Nama perpustakaan tidak boleh kosong.");
        this.namaPerpustakaan = namaPerpustakaan.trim();
        this.kapasitasMaks    = Math.max(0, kapasitasMaks);
        this.katalogBuku      = new ArrayList<>();
        this.daftarAnggota    = new ArrayList<>();
        this.semuaPeminjaman  = new ArrayList<>();
    }

    // ── GETTER ────────────────────────────────────────────────────
    public String          getNamaPerpustakaan()  { return namaPerpustakaan; }
    public int             getKapasitasMaks()     { return kapasitasMaks; }

    /** Referensi langsung — dipakai Pustakawan untuk modifikasi koleksi */
    public List<Buku>      getKatalogBuku()       { return katalogBuku; }

    /** Referensi langsung — dipakai Pustakawan untuk modifikasi daftar */
    public List<Anggota>   getDaftarAnggota()     { return daftarAnggota; }

    /** Salinan defensif — laporan read-only dari luar */
    public List<Peminjaman>getSemuaPeminjaman()   { return new ArrayList<>(semuaPeminjaman); }

    // ── AUTO-SAVE CONTROL ─────────────────────────────────────────
    /** Nonaktifkan auto-save sementara (misal saat batch inisialisasi). */
    public void setAutoSave(boolean aktif)        { this.autoSaveAktif = aktif; }

    /** Paksa simpan ke disk sekarang (terlepas flag autoSave). */
    public void simpanSekarang() {
        DataStore.simpanSemua(katalogBuku, daftarAnggota, semuaPeminjaman);
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD: Katalog Buku
    // ══════════════════════════════════════════════════════════════

    public void tambahBuku(Buku buku) {
        if (kapasitasMaks > 0 && katalogBuku.size() >= kapasitasMaks)
            throw new IllegalStateException(
                "Kapasitas katalog penuh (" + kapasitasMaks + " buku).");
        katalogBuku.add(buku);
        autoSave();
    }

    public Buku cariBuku(String isbn) {
        return katalogBuku.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst().orElse(null);
    }

    // ── METHOD OVERLOADING: tampilkanKatalog ─────────────────────

    /** OVERLOAD 1 — Tampilkan semua buku */
    public void tampilkanKatalog() {
        tampilkanKatalog(false, null);
    }

    /** OVERLOAD 2 — Tampilkan dengan filter tersedia saja */
    public void tampilkanKatalog(boolean hanyaTersedia) {
        tampilkanKatalog(hanyaTersedia, null);
    }

    /** OVERLOAD 3 — Tampilkan dengan filter tersedia + kategori */
    public void tampilkanKatalog(boolean hanyaTersedia, String kategori) {
        String header = hanyaTersedia ? "KATALOG (Tersedia Saja)" : "KATALOG LENGKAP";
        if (kategori != null) header += " | Kategori: " + kategori;

        System.out.println("\n" + "=".repeat(80));
        System.out.printf("  %s — %s%n", header, namaPerpustakaan);
        System.out.println("=".repeat(80));
        System.out.printf("  %-4s %-30s %-20s %-14s %s%n",
                "No.", "Judul", "Pengarang", "Kategori", "Status");
        System.out.println("-".repeat(80));

        List<Buku> filtered = katalogBuku.stream()
                .filter(b -> !hanyaTersedia || b.isTersedia())
                .filter(b -> kategori == null || b.getKategori().equalsIgnoreCase(kategori))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("  (tidak ada buku yang sesuai kriteria)");
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                Buku b = filtered.get(i);
                System.out.printf("  %-4d %-30s %-20s %-14s %s%n",
                        i + 1,
                        trunc(b.getJudul(), 29),
                        trunc(b.getPengarang(), 19),
                        trunc(b.getKategori(), 13),
                        b.isTersedia() ? "\u2714 Tersedia" : "\u2718 Dipinjam");
            }
        }

        System.out.println("=".repeat(80));
        System.out.printf("  Ditampilkan: %d | Tersedia: %d | Dipinjam: %d | Total koleksi: %d%n%n",
                filtered.size(),
                katalogBuku.stream().filter(Buku::isTersedia).count(),
                katalogBuku.stream().filter(b -> !b.isTersedia()).count(),
                katalogBuku.size());
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD: Daftar Anggota
    // ══════════════════════════════════════════════════════════════

    public void tambahAnggota(Anggota anggota) {
        daftarAnggota.add(anggota);
        autoSave();
    }

    public Anggota cariAnggota(String nim) {
        return daftarAnggota.stream()
                .filter(a -> a.getNim().equalsIgnoreCase(nim))
                .findFirst().orElse(null);
    }

    public void tampilkanDaftarAnggota() {
        System.out.println("\n" + "=".repeat(80));
        System.out.printf("  DAFTAR ANGGOTA — %s%n", namaPerpustakaan);
        System.out.println("=".repeat(80));
        System.out.printf("  %-4s %-22s %-14s %-6s %-7s %s%n",
                "No.", "Nama", "NIM", "Maks", "Aktif", "Total Riwayat");
        System.out.println("-".repeat(80));
        if (daftarAnggota.isEmpty()) {
            System.out.println("  (belum ada anggota terdaftar)");
        } else {
            for (int i = 0; i < daftarAnggota.size(); i++) {
                Anggota a = daftarAnggota.get(i);
                System.out.printf("  %-4d %-22s %-14s %-6d %-7d %d%n",
                        i + 1,
                        trunc(a.getNama(), 21),
                        a.getNim(),
                        a.getMaxBuku(),
                        a.getJumlahPinjamanAktif(),
                        a.getRiwayatPeminjaman().size());
            }
        }
        System.out.println("=".repeat(80));
        System.out.printf("  Total anggota: %d%n%n", daftarAnggota.size());
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD: Proses Peminjaman & Pengembalian
    // ══════════════════════════════════════════════════════════════

    /**
     * Memproses peminjaman buku oleh anggota (NIM + ISBN).
     * @return objek Peminjaman baru yang tersimpan
     */
    public Peminjaman prosesPeminjaman(String nim, String isbn) {
        Anggota    anggota = findAnggota(nim);
        Buku       buku    = findBuku(isbn);
        Peminjaman p       = anggota.pinjamBuku(buku);
        semuaPeminjaman.add(p);
        autoSave();
        return p;
    }

    /**
     * Memproses pengembalian buku oleh anggota (NIM + ISBN).
     * @return objek Peminjaman yang telah diselesaikan
     */
    public Peminjaman prosesKembalian(String nim, String isbn) {
        Anggota    anggota = findAnggota(nim);
        Buku       buku    = findBuku(isbn);
        Peminjaman p       = anggota.kembalikanBuku(buku);
        autoSave();
        return p;
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD: Laporan & Statistik
    // ══════════════════════════════════════════════════════════════

    public void tampilkanRiwayatPeminjaman() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("  RIWAYAT SEMUA PEMINJAMAN");
        System.out.println("=".repeat(80));
        if (semuaPeminjaman.isEmpty()) {
            System.out.println("  (belum ada transaksi peminjaman)");
        } else {
            System.out.printf("  %-7s %-22s %-12s %-28s %s%n",
                    "ID", "Anggota", "NIM", "Judul Buku", "Status");
            System.out.println("-".repeat(80));
            semuaPeminjaman.forEach(p -> {
                String status = p.isSudahDikembalikan()
                        ? "SELESAI"
                        : (p.isTerlambat() ? "\u26a0 TERLAMBAT" : "AKTIF");
                System.out.printf("  #%-6d %-22s %-12s %-28s %s%n",
                        p.getIdPeminjaman(),
                        trunc(p.getNamaAnggota(), 21),
                        p.getNimAnggota(),
                        trunc(p.getJudulBuku(), 27),
                        status);
            });
        }
        System.out.println("=".repeat(80));
        System.out.printf("  Total: %d transaksi%n%n", semuaPeminjaman.size());
    }

    public void tampilkanStatistik() {
        long totalBuku      = katalogBuku.size();
        long tersedia       = katalogBuku.stream().filter(Buku::isTersedia).count();
        long dipinjam       = totalBuku - tersedia;
        long totalTransaksi = semuaPeminjaman.size();
        long aktif          = semuaPeminjaman.stream().filter(p -> !p.isSudahDikembalikan()).count();
        long selesai        = totalTransaksi - aktif;
        long terlambat      = semuaPeminjaman.stream()
                .filter(p -> !p.isSudahDikembalikan() && p.isTerlambat()).count();
        long totalDenda     = semuaPeminjaman.stream()
                .mapToLong(Peminjaman::hitungDenda).sum();

        System.out.println("\n" + "=".repeat(55));
        System.out.printf("  STATISTIK: %s%n", namaPerpustakaan.toUpperCase());
        System.out.println("=".repeat(55));
        System.out.printf("  %-30s: %d buku%n",  "Total Koleksi",      totalBuku);
        System.out.printf("  %-30s: %d buku%n",  "Tersedia di Rak",    tersedia);
        System.out.printf("  %-30s: %d buku%n",  "Sedang Dipinjam",    dipinjam);
        System.out.println("  " + "-".repeat(45));
        System.out.printf("  %-30s: %d orang%n", "Total Anggota",      daftarAnggota.size());
        System.out.println("  " + "-".repeat(45));
        System.out.printf("  %-30s: %d%n",       "Total Transaksi",    totalTransaksi);
        System.out.printf("  %-30s: %d%n",       "Peminjaman Aktif",   aktif);
        System.out.printf("  %-30s: %d%n",       "Peminjaman Selesai", selesai);
        if (terlambat > 0)
            System.out.printf("  %-30s: %d \u26a0%n",  "Sedang Terlambat",  terlambat);
        if (totalDenda > 0)
            System.out.printf("  %-30s: Rp %,d%n","Total Denda Terhitung", totalDenda);
        System.out.println("=".repeat(55));
    }

    // ── PRIVATE HELPERS ───────────────────────────────────────────

    private Anggota findAnggota(String nim) {
        Anggota a = cariAnggota(nim);
        if (a == null)
            throw new IllegalArgumentException("Anggota dengan NIM \"" + nim + "\" tidak ditemukan.");
        return a;
    }

    private Buku findBuku(String isbn) {
        Buku b = cariBuku(isbn);
        if (b == null)
            throw new IllegalArgumentException("Buku dengan ISBN \"" + isbn + "\" tidak ditemukan.");
        return b;
    }

    /** Potong string agar tidak melebihi lebar kolom. */
    private static String trunc(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "\u2026";
    }

    /** Auto-save ke disk jika flag aktif. */
    private void autoSave() {
        if (autoSaveAktif) {
            DataStore.simpanSemua(katalogBuku, daftarAnggota, semuaPeminjaman);
        }
    }
}
