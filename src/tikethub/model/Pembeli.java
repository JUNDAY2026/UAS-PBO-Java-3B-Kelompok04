package tikethub.model;

public class Pembeli {

    private int id;
    private String nama;
    private String email;
    private String noHp;

    public Pembeli() { }

    public Pembeli(int id, String nama, String email, String noHp) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.noHp = noHp;
    }

    /** Validasi sederhana sebelum disimpan. */
    public void validasi() {
        if (nama == null || nama.trim().isEmpty())
            throw new IllegalArgumentException("Nama pembeli wajib diisi.");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$"))
            throw new IllegalArgumentException("Format email tidak valid.");
        if (noHp == null || !noHp.matches("^[0-9+]{9,15}$"))
            throw new IllegalArgumentException("Nomor HP harus 9–15 digit angka.");
    }

    public int getId()                 { return id; }
    public void setId(int id)          { this.id = id; }
    public String getNama()            { return nama; }
    public void setNama(String nama)   { this.nama = nama; }
    public String getEmail()           { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNoHp()            { return noHp; }
    public void setNoHp(String noHp)   { this.noHp = noHp; }
}
