import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * ================================================================
 *  CLASS: DataStore  (Persistent Storage — JSON File)
 * ================================================================
 *
 *  Bertanggung jawab untuk menyimpan dan memuat seluruh data
 *  sistem perpustakaan ke/dari file JSON di disk sehingga data
 *  tidak hilang saat program ditutup.
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Class & Object    — Utility class khusus persistensi
 *  ✔ Encapsulation     — Detail I/O tersembunyi dari kelas lain
 *  ✔ Method Overloading— simpanBuku(), simpanAnggota() (2 versi tiap)
 *  ✔ Static Method     — Semua method static (Utility / Helper class)
 *
 *  FORMAT PENYIMPANAN:
 *  File: data/perpustakaan_data.json
 *  Struktur JSON sederhana (tanpa library eksternal — pure Java I/O).
 *
 *  ACCESS MODIFIER:
 *  - DATA_FILE → private static final (path tersembunyi)
 *  - parseXxx() → private static (helper internal)
 *  - simpan/muat → public static (API untuk Main/Perpustakaan)
 * ================================================================
 */
public class DataStore {

    // ── KONSTANTA ─────────────────────────────────────────────────
    private static final String DATA_DIR  = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "perpustakaan_data.json";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    // ── STATIC COUNTER SYNC ───────────────────────────────────────
    // Digunakan untuk memulihkan idCounter Peminjaman setelah muat data
    private static int maxPeminjamanId = 0;

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — SIMPAN
    // ══════════════════════════════════════════════════════════════

    /**
     * Menyimpan seluruh state perpustakaan ke file JSON.
     * Dipanggil setiap kali ada perubahan data signifikan.
     *
     * @param katalog         daftar semua buku
     * @param daftarAnggota   daftar semua anggota
     * @param semuaPeminjaman seluruh riwayat peminjaman
     */
    public static void simpanSemua(List<Buku> katalog,
                                   List<Anggota> daftarAnggota,
                                   List<Peminjaman> semuaPeminjaman) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            sb.append("  \"katalog\": ").append(buatJsonBuku(katalog)).append(",\n");
            sb.append("  \"anggota\": ").append(buatJsonAnggota(daftarAnggota)).append(",\n");
            sb.append("  \"peminjaman\": ").append(buatJsonPeminjaman(semuaPeminjaman)).append("\n");
            sb.append("}\n");

            Files.writeString(Paths.get(DATA_FILE), sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("  [WARN] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  PUBLIC API — MUAT
    // ══════════════════════════════════════════════════════════════

    /**
     * Memuat data dari file JSON ke dalam list yang sudah ada.
     * Jika file tidak ada, method ini tidak melakukan apa-apa
     * (program mulai dengan data default).
     *
     * @param katalog         list buku yang akan diisi
     * @param daftarAnggota   list anggota yang akan diisi
     * @param semuaPeminjaman list peminjaman yang akan diisi
     * @return true jika data berhasil dimuat dari file
     */
    public static boolean muatSemua(List<Buku> katalog,
                                    List<Anggota> daftarAnggota,
                                    List<Peminjaman> semuaPeminjaman) {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) return false;

        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            // ── Parse katalog ─────────────────────────────────────
            String katalogJson = extractBlock(json, "\"katalog\"");
            if (katalogJson != null) parseBuku(katalogJson, katalog);

            // ── Parse anggota ─────────────────────────────────────
            String anggotaJson = extractBlock(json, "\"anggota\"");
            if (anggotaJson != null) parseAnggota(anggotaJson, daftarAnggota);

            // ── Parse peminjaman ──────────────────────────────────
            String peminjamanJson = extractBlock(json, "\"peminjaman\"");
            if (peminjamanJson != null) parsePeminjaman(peminjamanJson, semuaPeminjaman, daftarAnggota);

            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("  [WARN] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengembalikan path file data yang digunakan.
     */
    public static String getDataFilePath() {
        return Paths.get(DATA_FILE).toAbsolutePath().toString();
    }

    /**
     * Menghapus file data (reset ke kondisi awal).
     */
    public static boolean hapusData() {
        try {
            return Files.deleteIfExists(Paths.get(DATA_FILE));
        } catch (IOException e) {
            return false;
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  PRIVATE — JSON BUILDER
    // ══════════════════════════════════════════════════════════════

    private static String buatJsonBuku(List<Buku> katalog) {
        if (katalog.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < katalog.size(); i++) {
            Buku b = katalog.get(i);
            sb.append("    {\n");
            sb.append("      \"isbn\": ").append(q(b.getIsbn())).append(",\n");
            sb.append("      \"judul\": ").append(q(b.getJudul())).append(",\n");
            sb.append("      \"pengarang\": ").append(q(b.getPengarang())).append(",\n");
            sb.append("      \"kategori\": ").append(q(b.getKategori())).append(",\n");
            sb.append("      \"tahunTerbit\": ").append(b.getTahunTerbit()).append(",\n");
            sb.append("      \"tersedia\": ").append(b.isTersedia()).append("\n");
            sb.append("    }").append(i < katalog.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private static String buatJsonAnggota(List<Anggota> list) {
        if (list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            Anggota a = list.get(i);
            sb.append("    {\n");
            sb.append("      \"nama\": ").append(q(a.getNama())).append(",\n");
            sb.append("      \"nim\": ").append(q(a.getNim())).append("\n");
            sb.append("    }").append(i < list.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private static String buatJsonPeminjaman(List<Peminjaman> list) {
        if (list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            Peminjaman p = list.get(i);
            sb.append("    {\n");
            sb.append("      \"id\": ").append(p.getIdPeminjaman()).append(",\n");
            sb.append("      \"nimAnggota\": ").append(q(p.getNimAnggota())).append(",\n");
            sb.append("      \"namaAnggota\": ").append(q(p.getNamaAnggota())).append(",\n");
            sb.append("      \"isbnBuku\": ").append(q(p.getIsbnBuku())).append(",\n");
            sb.append("      \"judulBuku\": ").append(q(p.getJudulBuku())).append(",\n");
            sb.append("      \"tanggalPinjam\": ").append(q(p.getTanggalPinjam().format(FMT))).append(",\n");
            sb.append("      \"jatuhTempo\": ").append(q(p.getJatuhTempo().format(FMT))).append(",\n");
            LocalDate tkembali = p.getTanggalKembali();
            sb.append("      \"tanggalKembali\": ").append(tkembali != null ? q(tkembali.format(FMT)) : "null").append(",\n");
            sb.append("      \"sudahDikembalikan\": ").append(p.isSudahDikembalikan()).append("\n");
            sb.append("    }").append(i < list.size() - 1 ? "," : "").append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    // ══════════════════════════════════════════════════════════════
    //  PRIVATE — JSON PARSER (Manual / tanpa library eksternal)
    // ══════════════════════════════════════════════════════════════

    private static void parseBuku(String json, List<Buku> katalog) {
        List<Map<String, String>> items = parseJsonArray(json);
        for (Map<String, String> m : items) {
            try {
                String isbn      = m.getOrDefault("isbn", "");
                String judul     = m.getOrDefault("judul", "");
                String pengarang = m.getOrDefault("pengarang", "");
                String kategori  = m.getOrDefault("kategori", "Umum");
                int    tahun     = parseInt(m.getOrDefault("tahunTerbit", "0"));
                boolean tersedia = Boolean.parseBoolean(m.getOrDefault("tersedia", "true"));

                Buku b = tahun > 0
                        ? new Buku(isbn, judul, pengarang, kategori, tahun)
                        : new Buku(isbn, judul, pengarang, kategori);
                b.setTersedia(tersedia);
                katalog.add(b);
            } catch (Exception ignored) {}
        }
    }

    private static void parseAnggota(String json, List<Anggota> list) {
        List<Map<String, String>> items = parseJsonArray(json);
        for (Map<String, String> m : items) {
            try {
                String nama = m.getOrDefault("nama", "");
                String nim  = m.getOrDefault("nim", "");
                list.add(new Anggota(nama, nim));
            } catch (Exception ignored) {}
        }
    }

    private static void parsePeminjaman(String json, List<Peminjaman> list, List<Anggota> daftarAnggota) {
        List<Map<String, String>> items = parseJsonArray(json);
        maxPeminjamanId = 0;
        for (Map<String, String> m : items) {
            try {
                int       id            = parseInt(m.getOrDefault("id", "0"));
                String    nimAnggota    = m.getOrDefault("nimAnggota", "");
                String    namaAnggota   = m.getOrDefault("namaAnggota", "");
                String    isbnBuku      = m.getOrDefault("isbnBuku", "");
                String    judulBuku     = m.getOrDefault("judulBuku", "");
                LocalDate tglPinjam     = LocalDate.parse(m.get("tanggalPinjam"), FMT);
                LocalDate jatuhTempo    = LocalDate.parse(m.get("jatuhTempo"), FMT);
                String    kembaliStr    = m.getOrDefault("tanggalKembali", "null");
                boolean   sudahKembali  = Boolean.parseBoolean(m.getOrDefault("sudahDikembalikan", "false"));

                Peminjaman p = new Peminjaman(nimAnggota, namaAnggota, isbnBuku, judulBuku, tglPinjam, jatuhTempo);
                if (sudahKembali && !kembaliStr.equals("null")) {
                    p.setTanggalKembaliDanStatus(LocalDate.parse(kembaliStr, FMT));
                }

                // Rebuild riwayat di Anggota terkait
                for (Anggota a : daftarAnggota) {
                    if (a.getNim().equalsIgnoreCase(nimAnggota)) {
                        a.tambahRiwayatDariLoad(p);
                        if (!sudahKembali) a.tambahPeminjamanAktifDariLoad(p);
                        break;
                    }
                }

                list.add(p);
                if (id > maxPeminjamanId) maxPeminjamanId = id;
            } catch (Exception ignored) {}
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  PRIVATE — MINI JSON UTILITY
    // ══════════════════════════════════════════════════════════════

    /** Mengambil blok JSON array untuk key tertentu dari JSON root. */
    private static String extractBlock(String json, String key) {
        int keyIdx = json.indexOf(key);
        if (keyIdx < 0) return null;
        int colonIdx = json.indexOf(':', keyIdx);
        if (colonIdx < 0) return null;
        int start = json.indexOf('[', colonIdx);
        if (start < 0) return null;
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[' || c == '{') depth++;
            else if (c == ']' || c == '}') {
                depth--;
                if (depth == 0) return json.substring(start, i + 1);
            }
        }
        return null;
    }

    /** Memparse JSON array of objects ke List<Map<String,String>>. */
    private static List<Map<String, String>> parseJsonArray(String json) {
        List<Map<String, String>> result = new ArrayList<>();
        // Cari setiap blok object { ... }
        int i = 0;
        while (i < json.length()) {
            int objStart = json.indexOf('{', i);
            if (objStart < 0) break;
            int depth = 0;
            int objEnd = objStart;
            for (int j = objStart; j < json.length(); j++) {
                char c = json.charAt(j);
                if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) { objEnd = j; break; }
                }
            }
            String objStr = json.substring(objStart + 1, objEnd);
            result.add(parseJsonObject(objStr));
            i = objEnd + 1;
        }
        return result;
    }

    /** Memparse key-value pairs dari satu JSON object (non-nested). */
    private static Map<String, String> parseJsonObject(String objContent) {
        Map<String, String> map = new LinkedHashMap<>();
        String[] lines = objContent.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.equals(",")) continue;
            // Format: "key": "value" atau "key": value
            int colonPos = line.indexOf(':');
            if (colonPos < 0) continue;
            String key   = line.substring(0, colonPos).trim().replace("\"", "");
            String value = line.substring(colonPos + 1).trim();
            if (value.endsWith(",")) value = value.substring(0, value.length() - 1).trim();
            if (value.startsWith("\"") && value.endsWith("\""))
                value = value.substring(1, value.length() - 1);
            map.put(key, value);
        }
        return map;
    }

    /** Wrap string dalam JSON quotes; escape karakter khusus. */
    private static String q(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n") + "\"";
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    public static int getMaxPeminjamanId() { return maxPeminjamanId; }
}
