package tikethub.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Helper format angka & tanggal gaya Indonesia. */
public final class Format {

    private static final Locale ID = new Locale("id", "ID");
    private static final NumberFormat ANGKA = NumberFormat.getIntegerInstance(ID);
    private static final DateTimeFormatter TGL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID);
    private static final DateTimeFormatter TGL_PENDEK  = DateTimeFormatter.ofPattern("d MMM yyyy", ID);
    private static final DateTimeFormatter BULAN_HARI  = DateTimeFormatter.ofPattern("MMM d", ID);
    private static final DateTimeFormatter HARI        = DateTimeFormatter.ofPattern("EEE", ID);
    private static final DateTimeFormatter KARTU       = DateTimeFormatter.ofPattern("d MMM yyyy, EEEE", ID);
    private static final DateTimeFormatter WAKTU       = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", ID);

    private Format() { }

    public static String rupiah(double nilai)            { return "Rp" + ANGKA.format(Math.round(nilai)); }
    public static String angka(double nilai)             { return ANGKA.format(Math.round(nilai)); }
    public static String tanggalPanjang(LocalDate t)     { return TGL_PANJANG.format(t); }
    public static String tanggalPendek(LocalDate t)      { return TGL_PENDEK.format(t); }
    public static String bulanHari(LocalDate t)          { return BULAN_HARI.format(t); }
    /** Untuk kartu event: "27 OKT 2026, SELASA". */
    public static String tanggalKartu(LocalDate t)       { return KARTU.format(t).toUpperCase(ID); }
    public static String hari(LocalDate t)               { return HARI.format(t); }
    public static String waktu(LocalDateTime w)          { return w == null ? "-" : WAKTU.format(w); }

    /** "12.500.000" / "Rp12.500.000" / "12500000" -> 12500000 */
    public static double parseRupiah(String teks) {
        String bersih = teks.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) throw new IllegalArgumentException("Angka tidak valid: " + teks);
        return Double.parseDouble(bersih);
    }
}
