package tikethub.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Satu transaksi pembelian; berisi beberapa tiket. */
public class Transaksi {

    public static final String LUNAS = "LUNAS";
    public static final String DIBATALKAN = "DIBATALKAN";

    private int id;
    private String kode;
    private Pembeli pembeli;
    private EventKonser event;
    private int jumlahTiket;
    private double total;
    private String status = LUNAS;
    private LocalDateTime waktu;
    private String ringkasanZona;                         // mis. "Diamond VIP (A1, A2)"
    private final List<Tiket> daftarTiket = new ArrayList<>(); // ArrayList<Tiket>

    public Transaksi() { }

    /** Hitung total dari seluruh tiket -> memanggil hitungHarga() secara polymorphic. */
    public double hitungTotal() {
        double t = 0;
        for (Tiket tiket : daftarTiket) t += tiket.hitungHarga();
        return t;
    }

    public void tambahTiket(Tiket t) {
        daftarTiket.add(t);
        jumlahTiket = daftarTiket.size();
        total = hitungTotal();
    }

    public boolean isLunas() { return LUNAS.equals(status); }

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }
    public String getKode()                    { return kode; }
    public void setKode(String kode)           { this.kode = kode; }
    public Pembeli getPembeli()                { return pembeli; }
    public void setPembeli(Pembeli p)          { this.pembeli = p; }
    public EventKonser getEvent()              { return event; }
    public void setEvent(EventKonser e)        { this.event = e; }
    public int getJumlahTiket()                { return jumlahTiket; }
    public void setJumlahTiket(int j)          { this.jumlahTiket = j; }
    public double getTotal()                   { return total; }
    public void setTotal(double total)         { this.total = total; }
    public String getStatus()                  { return status; }
    public void setStatus(String status)       { this.status = status; }
    public LocalDateTime getWaktu()            { return waktu; }
    public void setWaktu(LocalDateTime w)      { this.waktu = w; }
    public String getRingkasanZona()           { return ringkasanZona; }
    public void setRingkasanZona(String r)     { this.ringkasanZona = r; }
    public List<Tiket> getDaftarTiket()        { return daftarTiket; }
}
