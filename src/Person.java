/**
 * ================================================================
 *  CLASS: Person  (Abstract Parent / Superclass)
 * ================================================================
 *
 *  ALASAN SEBAGAI PARENT CLASS:
 *  Baik Anggota maupun Pustakawan adalah "orang" yang memiliki
 *  atribut dasar yang sama (nama, id). Dengan menjadikan Person
 *  sebagai abstract parent, kita menerapkan prinsip DRY (Don't
 *  Repeat Yourself) dan memperkuat Inheritance.
 *
 *  KONSEP OOP YANG DITERAPKAN:
 *  ✔ Class & Object    — Mendefinisikan blueprint 'orang'
 *  ✔ Constructor       — Overloading 2 konstruktor
 *  ✔ Encapsulation     — Field private + getter/setter
 *  ✔ Inheritance       — Sebagai superclass (parent)
 *  ✔ Abstraction       — Method abstract getRole() & tampilkanInfo()
 *
 *  ACCESS MODIFIER:
 *  - nama, id  → private  : hanya bisa diakses lewat getter/setter
 *  - setId()   → protected: hanya bisa diakses subclass
 *  - getRole() → public abstract: wajib di-override subclass
 * ================================================================
 */
public abstract class Person {

    // ── ENCAPSULATION: field private ─────────────────────────────
    private String nama;   // Nama lengkap orang
    private String id;     // Identifier unik (NIM / NIP)

    // ── CONSTRUCTOR OVERLOADING 1 ─────────────────────────────────
    // Hanya menerima nama; id di-assign "UNKNOWN"
    public Person(String nama) {
        this.nama = validateNama(nama);
        this.id   = "UNKNOWN";
    }

    // ── CONSTRUCTOR OVERLOADING 2 ─────────────────────────────────
    // Menerima nama dan id sekaligus
    public Person(String nama, String id) {
        this.nama = validateNama(nama);
        this.id   = (id != null && !id.isBlank()) ? id.trim() : "UNKNOWN";
    }

    // ── GETTER & SETTER (Encapsulation) ──────────────────────────

    /** Mengambil nama lengkap. */
    public String getNama() { return nama; }

    /** Mengambil identifier unik (NIM/NIP). */
    public String getId()   { return id; }

    /**
     * Mengubah nama; divalidasi agar tidak kosong.
     * @param nama nama baru
     * @throws IllegalArgumentException jika nama null / kosong
     */
    public void setNama(String nama) {
        this.nama = validateNama(nama);
    }

    /**
     * Setter id dengan akses protected — hanya bisa dipanggil
     * dari subclass atau class dalam package yang sama.
     */
    protected void setId(String id) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("ID tidak boleh kosong.");
        this.id = id.trim();
    }

    // ── ABSTRACT METHODS ─────────────────────────────────────────

    /**
     * Mengembalikan peran/role objek (misal "Anggota", "Pustakawan").
     * Wajib di-override oleh setiap subclass.
     */
    public abstract String getRole();

    /**
     * Menampilkan informasi lengkap ke konsol.
     * Wajib di-override oleh setiap subclass.
     */
    public abstract void tampilkanInfo();

    // ── PRIVATE HELPER ────────────────────────────────────────────

    private String validateNama(String nama) {
        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        return nama.trim();
    }

    // ── OVERRIDE toString ─────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] %s (ID: %s)", getRole(), nama, id);
    }
}
