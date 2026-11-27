package tikethub.model;

/**
 * Membuat objek tiket sesuai kategori zona.
 * Tipe kembaliannya Tiket (kelas induk) -> contoh polymorphism.
 */
public final class TiketFactory {

    private TiketFactory() { }

    public static Tiket buat(EventKonser event, Zona zona) {
        switch (zona.getKategori()) {
            case VIP:        return new TiketVIP(event, zona);
            case FESTIVAL:   return new TiketFestival(event, zona);
            case EARLY_BIRD: return new TiketEarlyBird(event, zona);
            default: throw new IllegalArgumentException("Kategori tidak dikenal");
        }
    }
}
