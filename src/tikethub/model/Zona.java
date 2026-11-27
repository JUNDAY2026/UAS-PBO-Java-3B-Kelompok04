package tikethub.model;

/**
 * Zona / section di venue (mis. "Diamond VIP", "CAT 1A").
 * Setiap zona punya satu kategori tiket, harga dasar, dan stok sendiri.
 */
public class Zona {

    /** Zona VIP memakai kursi bernomor: 10 kursi per baris (A1..A10, B1..). */
    public static final int KURSI_PER_BARIS = 10;

    private int id;
    private int eventId;
    private String nama;
    private Kategori kategori;
    private double hargaDasar;
    private int kuota;
    private int terjual;
    private String keterangan;   // fitur tambahan, mis. "Clear view, Front row"

    public Zona() { }

    public Zona(int id, int eventId, String nama, Kategori kategori,
                double hargaDasar, int kuota, int terjual, String keterangan) {
        this.id = id;
        this.eventId = eventId;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaDasar = hargaDasar;
        this.kuota = kuota;
        this.terjual = terjual;
        this.keterangan = keterangan;
    }

    public int getSisa()       { return kuota - terjual; }
    public boolean isHabis()   { return getSisa() <= 0; }

    /** Kode kursi ke-i (0-based) -> "A1", "A2", ... "B1" */
    public static String kodeKursi(int index) {
        char baris = (char) ('A' + index / KURSI_PER_BARIS);
        return baris + String.valueOf(index % KURSI_PER_BARIS + 1);
    }

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }
    public int getEventId()                { return eventId; }
    public void setEventId(int eventId)    { this.eventId = eventId; }
    public String getNama()                { return nama; }
    public void setNama(String nama)       { this.nama = nama; }
    public Kategori getKategori()          { return kategori; }
    public void setKategori(Kategori k)    { this.kategori = k; }
    public double getHargaDasar()          { return hargaDasar; }
    public void setHargaDasar(double h)    { this.hargaDasar = h; }
    public int getKuota()                  { return kuota; }
    public void setKuota(int kuota)        { this.kuota = kuota; }
    public int getTerjual()                { return terjual; }
    public void setTerjual(int terjual)    { this.terjual = terjual; }
    public String getKeterangan()          { return keterangan == null ? "" : keterangan; }
    public void setKeterangan(String k)    { this.keterangan = k; }

    @Override
    public String toString() { return nama + " (" + kategori + ")"; }
}
