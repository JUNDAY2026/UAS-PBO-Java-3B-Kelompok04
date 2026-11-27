package tikethub.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import tikethub.dao.PembeliDAO;
import tikethub.dao.TransaksiDAO;
import tikethub.dao.ZonaDAO;
import tikethub.db.KoneksiDatabase;
import tikethub.model.EventKonser;
import tikethub.model.Pembeli;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Transaksi;
import tikethub.model.Zona;

/** Logika bisnis pembelian tiket. */
public class TiketService {

    public static final int MAKS_PER_TRANSAKSI = 6;

    private final ZonaDAO zonaDAO = new ZonaDAO();
    private final PembeliDAO pembeliDAO = new PembeliDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    /**
     * Membuat keranjang tiket (ArrayList<Tiket>) sebelum dibayar.
     * Semua objek disimpan dengan tipe Tiket -> VIP/Festival/EarlyBird diperlakukan sama.
     */
    public ArrayList<Tiket> buatKeranjang(EventKonser event, Zona zona, int jumlah, Set<String> kursi) {
        if (jumlah < 1 || jumlah > MAKS_PER_TRANSAKSI)
            throw new IllegalArgumentException("Jumlah tiket per transaksi 1–" + MAKS_PER_TRANSAKSI + ".");
        if (zona.getSisa() < jumlah)
            throw new IllegalArgumentException("Stok " + zona.getNama() + " tinggal " + zona.getSisa() + " tiket.");

        ArrayList<Tiket> keranjang = new ArrayList<>();
        for (int i = 0; i < jumlah; i++) keranjang.add(TiketFactory.buat(event, zona));

        Tiket contoh = keranjang.get(0);
        if (!contoh.bisaDibeli())   // polymorphism: hanya EarlyBird yang bisa false
            throw new IllegalStateException("Periode " + contoh.getKategori().getLabel() + " sudah berakhir.");

        if (contoh.butuhKursi()) {
            if (kursi == null || kursi.size() != jumlah)
                throw new IllegalArgumentException("Pilih tepat " + jumlah + " kursi.");
            int i = 0;
            for (String kode : kursi) keranjang.get(i++).setKodeKursi(kode);
        }
        return keranjang;
    }

    /**
     * Proses pembayaran: simpan pembeli, transaksi, tiket, dan kurangi stok
     * dalam SATU transaksi database (commit / rollback).
     */
    public Transaksi bayar(EventKonser event, Zona zona, ArrayList<Tiket> keranjang, Pembeli pembeli)
            throws SQLException {
        pembeli.validasi();
        Transaksi trx = new Transaksi();
        trx.setKode(buatKode());
        trx.setEvent(event);
        trx.setPembeli(pembeli);
        trx.setWaktu(LocalDateTime.now());
        for (Tiket t : keranjang) trx.tambahTiket(t);

        try (Connection c = KoneksiDatabase.getConnection()) {
            c.setAutoCommit(false);
            try {
                // 1. Kunci baris zona agar tidak terjadi pembelian bersamaan
                int sisa;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT kuota - terjual FROM zona WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, zona.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Zona tidak ditemukan.");
                        sisa = rs.getInt(1);
                    }
                }
                if (sisa < keranjang.size())
                    throw new SQLException("Maaf, stok " + zona.getNama() + " tinggal " + sisa + " tiket.");

                // 2. Cek ulang kursi: HashSet terisi vs HashSet pilihan
                Set<String> dipilih = new HashSet<>();
                for (Tiket t : keranjang) if (t.getKodeKursi() != null) dipilih.add(t.getKodeKursi());
                if (!dipilih.isEmpty()) {
                    Set<String> bentrok = new HashSet<>(dipilih);
                    bentrok.retainAll(zonaDAO.getKursiTerisi(c, zona.getId()));  // irisan
                    if (!bentrok.isEmpty())
                        throw new SQLException("Kursi " + bentrok + " baru saja dibeli orang lain.");
                }

                // 3. Simpan pembeli, transaksi + tiket
                pembeliDAO.simpanAtauPerbarui(c, pembeli);
                transaksiDAO.simpan(c, trx);

                // 4. Kurangi stok
                try (PreparedStatement ps = c.prepareStatement("UPDATE zona SET terjual = terjual + ? WHERE id=?")) {
                    ps.setInt(1, keranjang.size());
                    ps.setInt(2, zona.getId());
                    ps.executeUpdate();
                }
                c.commit();
                zona.setTerjual(zona.getTerjual() + keranjang.size());
                return trx;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private String buatKode() {
        return "TRX-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(10, 100);
    }
}
