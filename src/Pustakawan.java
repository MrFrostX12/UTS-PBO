import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ================================================================
 *  CLASS: Pustakawan  extends Person  (Child Class / Subclass)
 * ================================================================
 *
 *  Merepresentasikan petugas yang mengelola perpustakaan.
 *  Tugas: menambah/hapus buku, mendaftarkan anggota, mencari data.
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Inheritance   — extends Person; mewarisi nama & id dari parent
 *  ✔ Encapsulation — Field nip, jabatan private
 *  ✔ Constructor   — 2 overloading (tanpa jabatan / dengan jabatan)
 *  ✔ Overloading   — tambahBuku() 3 versi, cariAnggota() 2 versi,
 *                    cariBuku() 2 versi (by ISBN / by keyword judul)
 *  ✔ Method        — daftarkanAnggota(), hapusBuku(), tampilkanInfo()
 *
 *  ACCESS MODIFIER:
 *  - nip, jabatan → private final (immutable)
 *  - tambahBuku() → public (fungsionalitas utama)
 *  - getNip()     → public (perlu diakses dari luar)
 * ================================================================
 */
public class Pustakawan extends Person {

    // ── ENCAPSULATION: field private ─────────────────────────────
    private final String nip;
    private final String jabatan;

    // ── CONSTRUCTOR OVERLOADING 1 ─────────────────────────────────
    // Nama + NIP; jabatan default "Pustakawan"
    public Pustakawan(String nama, String nip) {
        super(nama, nip);
        this.nip     = nip;
        this.jabatan = "Pustakawan";
    }

    // ── CONSTRUCTOR OVERLOADING 2 ─────────────────────────────────
    // Lengkap dengan jabatan khusus
    public Pustakawan(String nama, String nip, String jabatan) {
        super(nama, nip);
        this.nip     = nip;
        this.jabatan = (jabatan != null && !jabatan.isBlank()) ? jabatan.trim() : "Pustakawan";
    }

    // ── GETTER ────────────────────────────────────────────────────
    public String getNip()     { return nip; }
    public String getJabatan() { return jabatan; }

    // ══════════════════════════════════════════════════════════════
    //  METHOD OVERLOADING: tambahBuku
    // ══════════════════════════════════════════════════════════════

    /** OVERLOAD 1 — Tambah langsung dengan objek Buku */
    public void tambahBuku(Buku buku, List<Buku> katalog) {
        boolean ada = katalog.stream()
                .anyMatch(b -> b.getIsbn().equalsIgnoreCase(buku.getIsbn()));
        if (ada) {
            System.out.println("  [!] Buku ISBN " + buku.getIsbn() + " sudah ada di katalog.");
            return;
        }
        katalog.add(buku);
        System.out.println("  [+] \"" + buku.getJudul() + "\" berhasil ditambahkan oleh " + getNama() + ".");
    }

    /** OVERLOAD 2 — Tambah dengan parameter minimal (tanpa kategori) */
    public void tambahBuku(String isbn, String judul, String pengarang, List<Buku> katalog) {
        tambahBuku(new Buku(isbn, judul, pengarang), katalog); // delegasi ke overload 1
    }

    /** OVERLOAD 3 — Tambah dengan parameter lengkap (termasuk kategori) */
    public void tambahBuku(String isbn, String judul, String pengarang,
                           String kategori, List<Buku> katalog) {
        tambahBuku(new Buku(isbn, judul, pengarang, kategori), katalog); // delegasi ke overload 1
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD OVERLOADING: cariBuku
    // ══════════════════════════════════════════════════════════════

    /** OVERLOAD 1 — Cari buku berdasarkan ISBN (tepat/exact) */
    public Buku cariBuku(String isbn, List<Buku> katalog) {
        return katalog.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElse(null);
    }

    /** OVERLOAD 2 — Cari buku berdasarkan kata kunci judul (bisa banyak hasil) */
    public List<Buku> cariBuku(List<Buku> katalog, String keywordJudul) {
        return katalog.stream()
                .filter(b -> b.getJudul().toLowerCase()
                              .contains(keywordJudul.toLowerCase()))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD OVERLOADING: cariAnggota
    // ══════════════════════════════════════════════════════════════

    /** OVERLOAD 1 — Cari anggota berdasarkan NIM (satu hasil) */
    public Anggota cariAnggota(String nim, List<Anggota> daftarAnggota) {
        return daftarAnggota.stream()
                .filter(a -> a.getNim().equalsIgnoreCase(nim))
                .findFirst()
                .orElse(null);
    }

    /** OVERLOAD 2 — Cari anggota berdasarkan nama (bisa banyak hasil) */
    public List<Anggota> cariAnggota(List<Anggota> daftarAnggota, String namaKata) {
        return daftarAnggota.stream()
                .filter(a -> a.getNama().toLowerCase().contains(namaKata.toLowerCase()))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════
    //  METHOD: Manajemen Anggota & Buku
    // ══════════════════════════════════════════════════════════════

    /** Mendaftarkan anggota baru; mencegah duplikasi NIM. */
    public void daftarkanAnggota(Anggota anggota, List<Anggota> daftarAnggota) {
        boolean ada = daftarAnggota.stream()
                .anyMatch(a -> a.getNim().equalsIgnoreCase(anggota.getNim()));
        if (ada) {
            System.out.println("  [!] Anggota NIM " + anggota.getNim() + " sudah terdaftar.");
            return;
        }
        daftarAnggota.add(anggota);
        System.out.printf("  [+] \"%s\" (NIM: %s) didaftarkan. Maks pinjam: %d buku.%n",
                anggota.getNama(), anggota.getNim(), anggota.getMaxBuku());
    }

    /** Menghapus buku dari katalog; hanya jika buku sedang tersedia. */
    public boolean hapusBuku(String isbn, List<Buku> katalog) {
        Buku target = cariBuku(isbn, katalog);
        if (target == null) {
            System.out.println("  [!] Buku ISBN " + isbn + " tidak ditemukan.");
            return false;
        }
        if (!target.isTersedia()) {
            System.out.println("  [!] Buku \"" + target.getJudul() + "\" sedang dipinjam, tidak bisa dihapus.");
            return false;
        }
        katalog.remove(target);
        System.out.println("  [-] Buku \"" + target.getJudul() + "\" berhasil dihapus.");
        return true;
    }

    // ── METHOD: Tampilkan Info ────────────────────────────────────
    @Override
    public void tampilkanInfo() {
        System.out.printf("  %-12s: %s%n", "Nama",    getNama());
        System.out.printf("  %-12s: %s%n", "NIP",     nip);
        System.out.printf("  %-12s: %s%n", "Jabatan", jabatan);
    }

    // ── OVERRIDE getRole ──────────────────────────────────────────
    @Override
    public String getRole() { return "Pustakawan"; }
}
