package tikethub.model;

/**
 * Tiket Early Bird: turunan TiketFestival (fasilitas dasar sama),
 * tapi mendapat potongan 25% dan hanya bisa dibeli sampai batas early bird.
 */
public class TiketEarlyBird extends TiketFestival {

    public static final double DISKON = 0.25;

    public TiketEarlyBird(EventKonser event, Zona zona) {
        super(event, zona);
    }

    @Override
    public double hitungHarga() {
        return super.hitungHarga() * (1 - DISKON);    // pakai rumus induk lalu didiskon
    }

    /** Harga normal = harga Festival (untuk ditampilkan dicoret di GUI). */
    @Override
    public double getHargaNormal() {
        return super.hitungHarga();
    }

    @Override
    public boolean bisaDibeli() {
        return getEvent().isEarlyBirdBerlaku();
    }

    @Override
    public String[] getFasilitas() {
        String[] dasar = super.getFasilitas();
        String[] hasil = new String[dasar.length + 1];
        System.arraycopy(dasar, 0, hasil, 0, dasar.length);
        hasil[dasar.length] = "Harga promo (non-refundable)";
        return hasil;
    }

    @Override
    public Kategori getKategori() { return Kategori.EARLY_BIRD; }
}
