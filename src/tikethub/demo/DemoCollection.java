package tikethub.demo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tikethub.dao.EventDAO;
import tikethub.dao.ZonaDAO;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Zona;
import tikethub.service.StokManager;
import tikethub.service.TiketService;
import tikethub.util.Format;

/**
 * Program demo untuk laporan Pertemuan 10 (Java Collection Framework).
 * Memakai data asli dari database db_tikethub. Jalankan file ini (Run) lalu screenshot terminalnya.
 */
public class DemoCollection {

    public static void main(String[] args) throws Exception {
        EventKonser event = new EventDAO().getById(1);
        List<Zona> daftarZona = new ZonaDAO().getByEvent(event.getId());

        demoArrayList(event, daftarZona);
        demoHashMap(daftarZona);
        demoHashSet(daftarZona);
    }

    // ------------------------------------------------------------- 1. ArrayList<Tiket>
    static void demoArrayList(EventKonser event, List<Zona> daftarZona) {
        System.out.println("=== 1. ArrayList<Tiket> : KERANJANG ===");
        Zona diamond = cari(daftarZona, "Diamond VIP");
        Set<String> kursi = new HashSet<>(Arrays.asList("D1", "D2"));
        ArrayList<Tiket> keranjang = new TiketService().buatKeranjang(event, diamond, 2, kursi);

        System.out.println("Event  : " + event.getArtis());
        System.out.println("Zona   : " + diamond.getNama() + " (" + diamond.getKategori() + ")");
        System.out.println("Jumlah : " + keranjang.size() + " tiket");
        int no = 1;
        for (Tiket t : keranjang) {
            System.out.printf("  %d. %-15s kursi %-3s %s%n", no++, t.getClass().getSimpleName(),
                    t.getKodeKursi(), Format.rupiah(t.hitungHarga()));
        }

        System.out.println();
        System.out.println("Satu ArrayList<Tiket> berisi tiga jenis objek (polymorphism):");
        ArrayList<Tiket> campuran = new ArrayList<>();
        campuran.add(TiketFactory.buat(event, cari(daftarZona, "Gold VIP")));
        campuran.add(TiketFactory.buat(event, cari(daftarZona, "CAT 2")));
        campuran.add(TiketFactory.buat(event, cari(daftarZona, "CAT 3")));
        for (Tiket t : campuran) {
            System.out.printf("  %-15s %-9s dasar %-13s -> jual %s%n", t.getClass().getSimpleName(),
                    t.getZona().getNama(), Format.rupiah(t.getZona().getHargaDasar()), Format.rupiah(t.hitungHarga()));
        }
        System.out.println();
    }

    // ------------------------------------------------------------- 2. HashMap<String,Integer>
    static void demoHashMap(List<Zona> daftarZona) {
        System.out.println("=== 2. HashMap<String, Integer> : STOK PER KATEGORI ===");
        System.out.printf("  %-14s %-11s %6s %6s%n", "Zona", "Kategori", "Sisa", "Kuota");
        for (Zona z : daftarZona) {
            System.out.printf("  %-14s %-11s %6d %6d%n", z.getNama(), z.getKategori(), z.getSisa(), z.getKuota());
        }
        StokManager stok = new StokManager();
        stok.muat(daftarZona);
        System.out.println("Hasil muat() -> stokPerKategori:");
        for (Map.Entry<String, Integer> e : stok.getStokPerKategori().entrySet()) {
            System.out.printf("  %-11s = %d dari %d%n", e.getKey(), e.getValue(), stok.getKuota(e.getKey()));
        }
        System.out.println("getSisa(\"" + Kategori.VIP.getLabel() + "\") = " + stok.getSisa(Kategori.VIP.getLabel()));
        System.out.println();
    }

    // ------------------------------------------------------------- 3. HashSet<String>
    static void demoHashSet(List<Zona> daftarZona) throws Exception {
        System.out.println("=== 3. HashSet<String> : MENCEGAH KURSI GANDA ===");
        Zona ultimate = cari(daftarZona, "Ultimate VIP");
        Set<String> terisi = new ZonaDAO().getKursiTerisi(ultimate.getId());
        System.out.println("Kursi terjual di " + ultimate.getNama() + " : " + terisi);

        Set<String> kursiDipilih = new HashSet<>();
        System.out.println("kursiDipilih.add(\"C1\") -> " + kursiDipilih.add("C1"));
        boolean berhasil = kursiDipilih.add("C1");
        System.out.println("kursiDipilih.add(\"C1\") -> " + berhasil);
        if (!berhasil) System.out.println("  Pesan: Kursi C1 sudah ada di pilihanmu.");

        kursiDipilih.add("A2");
        System.out.println("Kursi dipilih pembeli : " + kursiDipilih);
        Set<String> bentrok = new HashSet<>(kursiDipilih);
        bentrok.retainAll(terisi);
        System.out.println("Irisan (retainAll)    : " + bentrok);
        if (!bentrok.isEmpty()) System.out.println("  Pesan: Kursi " + bentrok + " baru saja dibeli orang lain.");
    }

    private static Zona cari(List<Zona> daftar, String nama) {
        for (Zona z : daftar) if (z.getNama().equals(nama)) return z;
        throw new IllegalArgumentException("Zona tidak ditemukan: " + nama);
    }
}
