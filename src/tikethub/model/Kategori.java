package tikethub.model;

/** Kategori tiket. Nama konstanta sama persis dengan ENUM di database. */
public enum Kategori {
    VIP("VIP"),
    FESTIVAL("Festival"),
    EARLY_BIRD("Early Bird");

    private final String label;

    Kategori(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Cari kategori dari label ("Early Bird") atau nama enum ("EARLY_BIRD"). */
    public static Kategori dari(String teks) {
        for (Kategori k : values()) {
            if (k.name().equalsIgnoreCase(teks) || k.label.equalsIgnoreCase(teks)) return k;
        }
        throw new IllegalArgumentException("Kategori tidak dikenal: " + teks);
    }

    @Override
    public String toString() { return label; }
}
