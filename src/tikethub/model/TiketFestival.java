package tikethub.model;

/** Tiket Festival: area berdiri, harga dasar + biaya admin tetap Rp10.000. */
public class TiketFestival extends Tiket {

    public static final double BIAYA_ADMIN = 10_000;

    public TiketFestival(EventKonser event, Zona zona) {
        super(event, zona);
    }

    @Override
    public double hitungHarga() {
        return getZona().getHargaDasar() + BIAYA_ADMIN;
    }

    @Override
    public String[] getFasilitas() {
        return new String[]{"Area berdiri (standing)", "Wristband"};
    }

    @Override
    public Kategori getKategori() { return Kategori.FESTIVAL; }
}
