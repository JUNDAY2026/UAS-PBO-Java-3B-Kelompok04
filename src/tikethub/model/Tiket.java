package tikethub.model;

import tikethub.util.Format;

/**
 * KELAS INDUK ABSTRAK untuk semua jenis tiket.
 *
 *  - Encapsulation : atribut private, hanya bisa diakses lewat getter/setter.
 *  - Abstraction   : hitungHarga(), getFasilitas(), getKategori() abstract
 *                    -> wajib diisi oleh subclass.
 *  - Inheritance   : TiketVIP, TiketFestival, TiketEarlyBird mewarisi kelas ini.
 *  - Polymorphism  : kode lain cukup memanggil tiket.hitungHarga() pada variabel
 *                    bertipe Tiket; hasilnya otomatis mengikuti jenis objeknya.
 */
public abstract class Tiket implements Dicetak {

    private final EventKonser event;
    private final Zona zona;
    private String kodeKursi;          // hanya diisi untuk tiket yang butuh kursi

    protected Tiket(EventKonser event, Zona zona) {
        this.event = event;
        this.zona = zona;
    }

    // ================= method abstract =================
    public abstract double hitungHarga();
    public abstract String[] getFasilitas();
    public abstract Kategori getKategori();

    // ================= method yang boleh di-override =================

    /** Default: tidak memakai kursi bernomor. TiketVIP meng-override menjadi true. */
    public boolean butuhKursi() { return false; }

    /** Harga sebelum potongan. Default sama dengan hitungHarga(). */
    public double getHargaNormal() { return hitungHarga(); }

    /** Apakah tiket ini boleh dijual sekarang? Default selalu boleh. */
    public boolean bisaDibeli() { return true; }

    // ================= method konkret =================
    public String getFasilitasTeks() {
        return String.join(", ", getFasilitas());
    }

    @Override
    public String cetakETiket() {
        StringBuilder sb = new StringBuilder();
        sb.append("  ").append(event.getArtis()).append('\n');
        sb.append("  ").append(Format.tanggalPanjang(event.getTanggal()))
          .append(" • ").append(event.getJam()).append('\n');
        sb.append("  ").append(event.getVenue()).append(", ").append(event.getKota()).append('\n');
        sb.append("  Kategori : ").append(getKategori().getLabel()).append('\n');
        sb.append("  Zona     : ").append(zona.getNama()).append('\n');
        if (kodeKursi != null) sb.append("  Kursi    : ").append(kodeKursi).append('\n');
        sb.append("  Harga    : ").append(Format.rupiah(hitungHarga())).append('\n');
        sb.append("  Fasilitas: ").append(getFasilitasTeks()).append('\n');
        return sb.toString();
    }

    // ================= getter & setter =================
    public EventKonser getEvent()   { return event; }
    public Zona getZona()           { return zona; }
    public String getKodeKursi()    { return kodeKursi; }

    public void setKodeKursi(String kodeKursi) {
        if (kodeKursi != null && !butuhKursi())
            throw new IllegalStateException(getKategori().getLabel() + " tidak memakai kursi bernomor.");
        this.kodeKursi = kodeKursi;
    }
}
