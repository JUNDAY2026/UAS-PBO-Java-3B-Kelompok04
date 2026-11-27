package tikethub.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tikethub.model.Kategori;
import tikethub.model.Zona;

/**
 * Mengelola stok tiket berdasarkan kategori memakai HashMap<String, Integer>.
 *   key   = nama kategori ("VIP", "Festival", "Early Bird")
 *   value = jumlah tiket yang masih tersedia
 * (LinkedHashMap = HashMap yang urutan key-nya tetap, supaya tampilan rapi.)
 */
public class StokManager {

    private final Map<String, Integer> stokPerKategori = new LinkedHashMap<>();
    private final Map<String, Integer> kuotaPerKategori = new LinkedHashMap<>();

    /** Hitung ulang stok dari daftar zona sebuah event. */
    public void muat(List<Zona> daftarZona) {
        stokPerKategori.clear();
        kuotaPerKategori.clear();
        for (Kategori k : Kategori.values()) {
            stokPerKategori.put(k.getLabel(), 0);
            kuotaPerKategori.put(k.getLabel(), 0);
        }
        for (Zona z : daftarZona) {
            String key = z.getKategori().getLabel();
            stokPerKategori.put(key, stokPerKategori.get(key) + z.getSisa());
            kuotaPerKategori.put(key, kuotaPerKategori.get(key) + z.getKuota());
        }
    }

    /** Pencarian stok cepat berdasarkan kategori: O(1) lewat HashMap. */
    public int getSisa(String kategori) {
        return stokPerKategori.getOrDefault(kategori, 0);
    }

    public int getKuota(String kategori) {
        return kuotaPerKategori.getOrDefault(kategori, 0);
    }

    public int getTotalSisa() {
        int total = 0;
        for (int v : stokPerKategori.values()) total += v;
        return total;
    }

    public Map<String, Integer> getStokPerKategori() {
        return stokPerKategori;
    }
}
