package tikethub.model;

/** Tiket VIP: kursi bernomor, harga dasar + biaya layanan VIP 10%. */
public class TiketVIP extends Tiket {

    public static final double BIAYA_LAYANAN = 0.10;

    public TiketVIP(EventKonser event, Zona zona) {
        super(event, zona);
    }

    @Override
    public double hitungHarga() {
        return getZona().getHargaDasar() * (1 + BIAYA_LAYANAN);
    }

    @Override
    public String[] getFasilitas() {
        return new String[]{"Kursi bernomor", "Merchandise eksklusif", "Jalur masuk khusus", "Akses lounge VIP"};
    }

    @Override
    public Kategori getKategori() { return Kategori.VIP; }

    @Override
    public boolean butuhKursi() { return true; }
}
