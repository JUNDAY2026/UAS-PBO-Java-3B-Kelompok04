package tikethub.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** Data event / konser. (Diberi nama EventKonser agar tidak bentrok dengan java.awt.Event) */
public class EventKonser {

    private int id;
    private String artis;
    private String venue;
    private String kota;
    private LocalDate tanggal;
    private LocalTime jam;
    private LocalDate batasEarlyBird;

    // data ringkasan (diisi dari query, tidak disimpan)
    private int totalKuota;
    private int totalTerjual;

    public EventKonser() { }

    public EventKonser(int id, String artis, String venue, String kota,
                       LocalDate tanggal, LocalTime jam, LocalDate batasEarlyBird) {
        this.id = id;
        this.artis = artis;
        this.venue = venue;
        this.kota = kota;
        this.tanggal = tanggal;
        this.jam = jam;
        this.batasEarlyBird = batasEarlyBird;
    }

    /** Early bird masih bisa dibeli jika hari ini belum melewati batasnya. */
    public boolean isEarlyBirdBerlaku() {
        return batasEarlyBird != null && !LocalDate.now().isAfter(batasEarlyBird);
    }

    public boolean isHampirHabis() {
        return totalKuota > 0 && getTotalSisa() <= totalKuota * 0.15;
    }

    public int getTotalSisa() { return totalKuota - totalTerjual; }

    // ===== getter & setter (encapsulation) =====
    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getArtis()                { return artis; }
    public void setArtis(String artis)      { this.artis = artis; }
    public String getVenue()                { return venue; }
    public void setVenue(String venue)      { this.venue = venue; }
    public String getKota()                 { return kota; }
    public void setKota(String kota)        { this.kota = kota; }
    public LocalDate getTanggal()           { return tanggal; }
    public void setTanggal(LocalDate t)     { this.tanggal = t; }
    public LocalTime getJam()               { return jam; }
    public void setJam(LocalTime jam)       { this.jam = jam; }
    public LocalDate getBatasEarlyBird()    { return batasEarlyBird; }
    public void setBatasEarlyBird(LocalDate b) { this.batasEarlyBird = b; }
    public int getTotalKuota()              { return totalKuota; }
    public void setTotalKuota(int v)        { this.totalKuota = v; }
    public int getTotalTerjual()            { return totalTerjual; }
    public void setTotalTerjual(int v)      { this.totalTerjual = v; }

    @Override
    public String toString() {      // dipakai JComboBox
        return artis + " — " + tanggal;
    }
}
