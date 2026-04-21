import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * ================================================================
 *  SISTEM MANAJEMEN PERPUSTAKAAN MINI  — v2.0 (Persistent Storage)
 *  UTS Pemrograman Berbasis Objek
 * ================================================================
 *  Konsep OOP: Class & Object | Constructor | Method |
 *              Overloading | Encapsulation | Inheritance
 *  Fitur v2.0:
 *  ✔ Data DISIMPAN ke file JSON (data/perpustakaan_data.json)
 *  ✔ Data DIMUAT otomatis saat program dijalankan kembali
 *  ✔ Auto-save setiap ada perubahan data
 *  ✔ Reset data ke kondisi awal
 * ================================================================
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static Perpustakaan perpus;
    private static Pustakawan   petugas;
    private static Pustakawan   kepala;

    // ── Nama file data untuk ditampilkan di footer ────────────────
    private static final String DATA_PATH = DataStore.getDataFilePath();

    public static void main(String[] args) {
        printHeader();
        initSistem();
        menuUtama();
        sc.close();
    }

    // ══════════════════════════════════════════════════════════════
    //  INISIALISASI SISTEM
    // ══════════════════════════════════════════════════════════════
    private static void initSistem() {
        perpus  = new Perpustakaan("Perpustakaan Universitas Nusantara", 200);
        petugas = new Pustakawan("Budi Santoso",  "NIP-001");
        kepala  = new Pustakawan("Siti Rahayu",   "NIP-002", "Kepala Perpustakaan");

        // ── Coba muat data tersimpan dari disk ────────────────────
        perpus.setAutoSave(false);   // tahan auto-save selama load
        boolean loaded = DataStore.muatSemua(
                perpus.getKatalogBuku(),
                perpus.getDaftarAnggota(),
                perpus.getSemuaPeminjaman());

        // Sinkronkan ID counter Peminjaman agar tidak tabrakan
        Peminjaman.setIdCounter(DataStore.getMaxPeminjamanId() + 1);
        perpus.setAutoSave(true);

        if (loaded) {
            System.out.printf("  \u2714 Data berhasil dimuat dari penyimpanan:%n");
            System.out.printf("    Koleksi  : %d buku%n",   perpus.getKatalogBuku().size());
            System.out.printf("    Anggota  : %d orang%n",  perpus.getDaftarAnggota().size());
            System.out.printf("    Riwayat  : %d transaksi%n", perpus.getSemuaPeminjaman().size());
        } else {
            // Tidak ada file → isi data default
            System.out.println("  \u2139 Tidak ada data tersimpan. Memuat data awal...");
            isiDataDefault();
        }

        System.out.printf("%n  \uD83D\uDCC2 File data: %s%n", DATA_PATH);
        System.out.println();
    }

    // ── Data awal (hanya dipanggil jika belum ada file data) ─────
    private static void isiDataDefault() {
        perpus.setAutoSave(false);

        // Buku — Method Overloading tambahBuku (3 versi via Pustakawan)
        petugas.tambahBuku("ISBN-001", "Clean Code",               "Robert C. Martin", "Teknologi",       perpus.getKatalogBuku());
        petugas.tambahBuku("ISBN-002", "Design Patterns",          "Gang of Four",     "Teknologi",       perpus.getKatalogBuku());
        petugas.tambahBuku("ISBN-003", "The Pragmatic Programmer", "David Thomas",     "Teknologi",       perpus.getKatalogBuku());
        petugas.tambahBuku(new Buku("ISBN-004", "Sapiens",         "Yuval Noah Harari","Sejarah"),        perpus.getKatalogBuku());
        kepala.tambahBuku("ISBN-005",  "Filosofi Teras",           "Henry Manampiring","Filsafat",        perpus.getKatalogBuku());
        kepala.tambahBuku("ISBN-006",  "Laskar Pelangi",           "Andrea Hirata",    "Fiksi",           perpus.getKatalogBuku());
        kepala.tambahBuku("ISBN-007",  "Atomic Habits",            "James Clear",      "Pengembangan Diri",perpus.getKatalogBuku());
        kepala.tambahBuku("ISBN-008",  "Dune",                     "Frank Herbert",    "Fiksi",           perpus.getKatalogBuku());
        kepala.tambahBuku(new Buku("ISBN-009","Bumi Manusia",      "Pramoedya Ananta","Sastra", 1980),    perpus.getKatalogBuku());
        kepala.tambahBuku(new Buku("ISBN-010","Introduction to Algorithms","CLRS",   "Teknologi", 2009),  perpus.getKatalogBuku());

        // Anggota — Constructor Overloading (2 versi)
        // digit akhir 2 (0–3) → maks 2 buku
        petugas.daftarkanAnggota(new Anggota("Rizky Ridho",   "3337240053"), perpus.getDaftarAnggota());
        // digit akhir 5 (4–6) → maks 3 buku
        petugas.daftarkanAnggota(new Anggota("Muhammad Rafly",    "3337240056"), perpus.getDaftarAnggota());
        // digit akhir 8 (7–9) → maks 5 buku
        petugas.daftarkanAnggota(new Anggota("Syafa Azzahra",     "3337240059"), perpus.getDaftarAnggota());
        // Overload 1: NIM saja
        petugas.daftarkanAnggota(new Anggota("333724001"),                   perpus.getDaftarAnggota());

        perpus.setAutoSave(true);
        perpus.simpanSekarang();   // simpan data default sekali
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU UTAMA
    // ══════════════════════════════════════════════════════════════
    private static void menuUtama() {
        boolean jalan = true;
        while (jalan) {
            printGaris();
            System.out.println("  MENU UTAMA");
            printGaris();
            System.out.println("  [1] Manajemen Buku");
            System.out.println("  [2] Manajemen Anggota");
            System.out.println("  [3] Proses Peminjaman");
            System.out.println("  [4] Proses Pengembalian");
            System.out.println("  [5] Laporan & Statistik");
            System.out.println("  [6] Pengaturan Data");
            System.out.println("  [0] Keluar");
            printGaris();
            int p = inputInt("  Pilih menu: ");
            switch (p) {
                case 1 -> menuBuku();
                case 2 -> menuAnggota();
                case 3 -> menuPeminjaman();
                case 4 -> menuPengembalian();
                case 5 -> menuLaporan();
                case 6 -> menuPengaturan();
                case 0 -> {
                    System.out.println("\n  Terima kasih! Semua data telah tersimpan.");
                    System.out.printf("  File: %s%n%n", DATA_PATH);
                    jalan = false;
                }
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU BUKU
    // ══════════════════════════════════════════════════════════════
    private static void menuBuku() {
        boolean kembali = false;
        while (!kembali) {
            printGaris();
            System.out.println("  MANAJEMEN BUKU");
            printGaris();
            System.out.println("  [1] Lihat Semua Buku");
            System.out.println("  [2] Lihat Buku Tersedia");
            System.out.println("  [3] Cari Buku (ISBN)");
            System.out.println("  [4] Cari Buku (Kata Kunci Judul)");
            System.out.println("  [5] Tambah Buku Baru");
            System.out.println("  [6] Hapus Buku");
            System.out.println("  [0] Kembali");
            printGaris();
            switch (inputInt("  Pilih: ")) {
                case 1 -> perpus.tampilkanKatalog();
                case 2 -> perpus.tampilkanKatalog(true);
                case 3 -> {
                    String isbn = inputStr("  Masukkan ISBN: ");
                    Buku b = petugas.cariBuku(isbn, perpus.getKatalogBuku());
                    if (b == null) System.out.println("  Buku tidak ditemukan.");
                    else { System.out.println(); b.tampilkanInfo(); }
                }
                case 4 -> {
                    String kw = inputStr("  Kata kunci judul: ");
                    List<Buku> hasil = petugas.cariBuku(perpus.getKatalogBuku(), kw);
                    if (hasil.isEmpty()) System.out.println("  Tidak ada hasil.");
                    else hasil.forEach(b -> System.out.println("  \u2192 " + b));
                }
                case 5 -> tambahBukuBaru();
                case 6 -> {
                    String isbn = inputStr("  ISBN buku yang dihapus: ");
                    petugas.hapusBuku(isbn, perpus.getKatalogBuku());
                    perpus.simpanSekarang();
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    private static void tambahBukuBaru() {
        System.out.println("\n  [+] Tambah Buku Baru");
        String isbn      = inputStr("  ISBN      : ");
        String judul     = inputStr("  Judul     : ");
        String pengarang = inputStr("  Pengarang : ");
        String kategori  = inputStr("  Kategori  : ");
        String tahunStr  = inputStr("  Tahun Terbit (Enter = lewati): ");
        int    tahun     = 0;
        if (!tahunStr.isBlank()) {
            try { tahun = Integer.parseInt(tahunStr.trim()); }
            catch (NumberFormatException ignored) {}
        }
        try {
            // Constructor Overloading Buku (3 versi)
            Buku baru = (tahun > 0)
                    ? new Buku(isbn, judul, pengarang, kategori, tahun)
                    : new Buku(isbn, judul, pengarang, kategori);
            // Method Overloading tambahBuku versi objek Buku
            petugas.tambahBuku(baru, perpus.getKatalogBuku());
            perpus.simpanSekarang();
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU ANGGOTA
    // ══════════════════════════════════════════════════════════════
    private static void menuAnggota() {
        boolean kembali = false;
        while (!kembali) {
            printGaris();
            System.out.println("  MANAJEMEN ANGGOTA");
            printGaris();
            System.out.println("  [1] Daftar Semua Anggota");
            System.out.println("  [2] Detail Anggota (NIM)");
            System.out.println("  [3] Cari Anggota (Nama)");
            System.out.println("  [4] Daftarkan Anggota Baru");
            System.out.println("  [5] Demo Aturan NIM");
            System.out.println("  [0] Kembali");
            printGaris();
            switch (inputInt("  Pilih: ")) {
                case 1 -> perpus.tampilkanDaftarAnggota();
                case 2 -> {
                    String nim = inputStr("  NIM anggota: ");
                    Anggota a = petugas.cariAnggota(nim, perpus.getDaftarAnggota());
                    if (a == null) System.out.println("  Anggota tidak ditemukan.");
                    else { System.out.println(); a.tampilkanInfo(); }
                }
                case 3 -> {
                    String nama = inputStr("  Kata kunci nama: ");
                    List<Anggota> hasil = petugas.cariAnggota(perpus.getDaftarAnggota(), nama);
                    if (hasil.isEmpty()) System.out.println("  Tidak ada hasil.");
                    else hasil.forEach(a -> System.out.println("  \u2192 " + a));
                }
                case 4 -> daftarAnggotaBaru();
                case 5 -> demoAturanNim();
                case 0 -> kembali = true;
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    private static void daftarAnggotaBaru() {
        System.out.println("\n  [+] Daftar Anggota Baru");
        System.out.println("  [1] Input Nama + NIM");
        System.out.println("  [2] Input NIM Saja (nama otomatis)");
        try {
            if (inputInt("  Pilih: ") == 1) {
                String nama = inputStr("  Nama : ");
                String nim  = inputStr("  NIM  : ");
                petugas.daftarkanAnggota(new Anggota(nama, nim), perpus.getDaftarAnggota());
            } else {
                String nim = inputStr("  NIM  : ");
                petugas.daftarkanAnggota(new Anggota(nim), perpus.getDaftarAnggota());
            }
            perpus.simpanSekarang();
        } catch (IllegalArgumentException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private static void demoAturanNim() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("  DEMO ATURAN MAKS PINJAM BERDASARKAN DIGIT AKHIR NIM");
        System.out.println("=".repeat(70));
        System.out.printf("  %-22s | %-14s | %-4s | %-7s | %s%n",
                "Nama", "NIM", "Akhir", "Gol.", "Maks Pinjam");
        System.out.println("-".repeat(70));
        for (Anggota a : perpus.getDaftarAnggota()) {
            char c = a.getNim().charAt(a.getNim().length() - 1);
            int  n = Character.getNumericValue(c);
            String gol = n <= 3 ? "0-3" : n <= 6 ? "4-6" : "7-9";
            System.out.printf("  %-22s | %-14s | %-4s | %-7s | %d buku%n",
                    a.getNama(), a.getNim(), c, gol, a.getMaxBuku());
        }
        System.out.println("=".repeat(70));
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU PEMINJAMAN
    // ══════════════════════════════════════════════════════════════
    private static void menuPeminjaman() {
        printGaris();
        System.out.println("  PROSES PEMINJAMAN BUKU");
        printGaris();
        perpus.tampilkanKatalog(true);
        String nim  = inputStr("  NIM Anggota : ");
        String isbn = inputStr("  ISBN Buku   : ");
        try {
            Peminjaman p = perpus.prosesPeminjaman(nim, isbn);
            System.out.println("\n  \u2714 Peminjaman berhasil! (Data tersimpan otomatis)");
            System.out.println();
            p.tampilkanInfo();
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("  \u2718 Gagal: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU PENGEMBALIAN
    // ══════════════════════════════════════════════════════════════
    private static void menuPengembalian() {
        printGaris();
        System.out.println("  PROSES PENGEMBALIAN BUKU");
        printGaris();
        String nim  = inputStr("  NIM Anggota : ");
        String isbn = inputStr("  ISBN Buku   : ");
        try {
            Peminjaman p = perpus.prosesKembalian(nim, isbn);
            System.out.println("\n  \u2714 Pengembalian berhasil! (Data tersimpan otomatis)");
            System.out.println();
            p.tampilkanInfo();
            if (p.isTerlambat())
                System.out.printf("%n  \u26a0  TERLAMBAT! Denda: Rp %,d%n", p.hitungDenda());
            else
                System.out.println("\n  Tepat waktu \u2014 tidak ada denda.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("  \u2718 Gagal: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU LAPORAN
    // ══════════════════════════════════════════════════════════════
    private static void menuLaporan() {
        boolean kembali = false;
        while (!kembali) {
            printGaris();
            System.out.println("  LAPORAN & STATISTIK");
            printGaris();
            System.out.println("  [1] Statistik Perpustakaan");
            System.out.println("  [2] Riwayat Semua Peminjaman");
            System.out.println("  [3] Riwayat Peminjaman per Anggota");
            System.out.println("  [4] Katalog Lengkap");
            System.out.println("  [5] Katalog per Kategori");
            System.out.println("  [0] Kembali");
            printGaris();
            switch (inputInt("  Pilih: ")) {
                case 1 -> perpus.tampilkanStatistik();
                case 2 -> perpus.tampilkanRiwayatPeminjaman();
                case 3 -> {
                    String nim = inputStr("  NIM Anggota: ");
                    Anggota a = petugas.cariAnggota(nim, perpus.getDaftarAnggota());
                    if (a == null) { System.out.println("  Anggota tidak ditemukan."); break; }
                    System.out.println("\n  Riwayat peminjaman " + a.getNama() + ":");
                    List<Peminjaman> riwayat = a.getRiwayatPeminjaman();
                    if (riwayat.isEmpty()) System.out.println("  (belum ada riwayat)");
                    else riwayat.forEach(p -> { System.out.println(); p.tampilkanInfo(); });
                }
                case 4 -> perpus.tampilkanKatalog();
                case 5 -> {
                    String kat = inputStr("  Nama kategori: ");
                    perpus.tampilkanKatalog(false, kat);
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [!] Pilihan tidak valid.");
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU PENGATURAN DATA
    // ══════════════════════════════════════════════════════════════
    private static void menuPengaturan() {
        printGaris();
        System.out.println("  PENGATURAN DATA");
        printGaris();
        System.out.printf("  File data: %s%n", DATA_PATH);
        System.out.println();
        System.out.println("  [1] Simpan Data Sekarang");
        System.out.println("  [2] Reset Data ke Awal (HAPUS semua data tersimpan)");
        System.out.println("  [0] Kembali");
        printGaris();
        switch (inputInt("  Pilih: ")) {
            case 1 -> {
                perpus.simpanSekarang();
                System.out.println("  \u2714 Data berhasil disimpan.");
            }
            case 2 -> {
                System.out.println("  \u26a0  PERINGATAN: Semua data akan dihapus!");
                String konfirm = inputStr("  Ketik 'RESET' untuk konfirmasi: ");
                if (konfirm.equals("RESET")) {
                    DataStore.hapusData();
                    perpus.getKatalogBuku().clear();
                    perpus.getDaftarAnggota().clear();
                    System.out.println("  \u2714 Data direset. Memuat ulang data default...");
                    perpus.setAutoSave(false);
                    isiDataDefault();
                    perpus.setAutoSave(true);
                    perpus.simpanSekarang();
                    System.out.println("  \u2714 Data default telah dimuat dan disimpan.");
                } else {
                    System.out.println("  Reset dibatalkan.");
                }
            }
            case 0 -> { /* kembali */ }
            default -> System.out.println("  [!] Pilihan tidak valid.");
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  HELPER UTILITIES
    // ══════════════════════════════════════════════════════════════
    private static void printHeader() {
        System.out.println("\u250c" + "\u2550".repeat(58) + "\u2510");
        System.out.println("\u2551   SISTEM MANAJEMEN PERPUSTAKAAN MINI  v2.0           \u2551");
        System.out.println("\u2551   UTS Pemrograman Berbasis Objek \u2014 Java OOP          \u2551");
        System.out.println("\u2551   Fitur: Persistent Storage (Auto-Save ke JSON)      \u2551");
        System.out.println("\u2514" + "\u2550".repeat(58) + "\u2518");
        System.out.println();
    }

    private static void printGaris() {
        System.out.println("\n" + "\u2500".repeat(60));
    }

    private static int inputInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = sc.nextInt();
                sc.nextLine();
                return val;
            } catch (InputMismatchException e) {
                sc.nextLine();
                System.out.println("  [!] Masukkan angka yang valid.");
            }
        }
    }

    private static String inputStr(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
