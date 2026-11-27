package tikethub.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import tikethub.db.KoneksiDatabase;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Pembeli;
import tikethub.model.Tiket;
import tikethub.model.Transaksi;

/** Akses tabel transaksi & tiket, termasuk laporan pendapatan. */
public class TransaksiDAO {

    /**
     * READ + filter riwayat transaksi.
     * Hasilnya ArrayList<Transaksi> yang kemudian ditampilkan di JTable.
     */
    public ArrayList<Transaksi> cari(String keyword, String status, int eventId) throws SQLException {
        boolean filterStatus = status != null && !status.startsWith("Semua");
        String sql = "SELECT tr.*, p.nama, p.email, p.no_hp, e.artis, "
                   + "  (SELECT GROUP_CONCAT(DISTINCT z.nama ORDER BY z.nama SEPARATOR ', ') "
                   + "     FROM tiket t JOIN zona z ON z.id=t.zona_id WHERE t.transaksi_id=tr.id) zona, "
                   + "  (SELECT GROUP_CONCAT(t.kode_kursi ORDER BY t.kode_kursi SEPARATOR ', ') "
                   + "     FROM tiket t WHERE t.transaksi_id=tr.id AND t.kode_kursi IS NOT NULL) kursi "
                   + "FROM transaksi tr "
                   + "JOIN pembeli p ON p.id = tr.pembeli_id "
                   + "JOIN event e ON e.id = tr.event_id "
                   + "WHERE (tr.kode LIKE ? OR p.nama LIKE ? OR e.artis LIKE ?) "
                   + (filterStatus ? "AND tr.status = ? " : "")
                   + (eventId > 0 ? "AND tr.event_id = ? " : "")
                   + "ORDER BY tr.waktu DESC";
        ArrayList<Transaksi> riwayat = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + keyword.trim() + "%";
            int i = 1;
            ps.setString(i++, like);
            ps.setString(i++, like);
            ps.setString(i++, like);
            if (filterStatus) ps.setString(i++, status);
            if (eventId > 0) ps.setInt(i, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setId(rs.getInt("id"));
                    t.setKode(rs.getString("kode"));
                    t.setJumlahTiket(rs.getInt("jumlah_tiket"));
                    t.setTotal(rs.getDouble("total"));
                    t.setStatus(rs.getString("status"));
                    t.setWaktu(rs.getTimestamp("waktu").toLocalDateTime());
                    t.setPembeli(new Pembeli(rs.getInt("pembeli_id"), rs.getString("nama"),
                            rs.getString("email"), rs.getString("no_hp")));
                    EventKonser e = new EventKonser();
                    e.setId(rs.getInt("event_id"));
                    e.setArtis(rs.getString("artis"));
                    t.setEvent(e);
                    String kursi = rs.getString("kursi");
                    t.setRingkasanZona(rs.getString("zona") + (kursi != null ? " [" + kursi + "]" : ""));
                    riwayat.add(t);
                }
            }
        }
        return riwayat;
    }

    /** Detail tiket dari sebuah transaksi (untuk dialog detail). */
    public List<Object[]> getDetailTiket(int transaksiId) throws SQLException {
        String sql = "SELECT z.nama, t.kategori, t.kode_kursi, t.harga, t.fasilitas "
                   + "FROM tiket t JOIN zona z ON z.id=t.zona_id WHERE t.transaksi_id=? ORDER BY t.id";
        List<Object[]> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transaksiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString(1), Kategori.valueOf(rs.getString(2)).getLabel(),
                            rs.getString(3) == null ? "-" : rs.getString(3), rs.getDouble(4), rs.getString(5)});
                }
            }
        }
        return list;
    }

    /** Simpan header transaksi + seluruh tiket. Dipanggil di dalam transaksi DB milik TiketService. */
    public void simpan(Connection c, Transaksi trx) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO transaksi (kode, pembeli_id, event_id, jumlah_tiket, total, status) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, trx.getKode());
            ps.setInt(2, trx.getPembeli().getId());
            ps.setInt(3, trx.getEvent().getId());
            ps.setInt(4, trx.getJumlahTiket());
            ps.setDouble(5, trx.hitungTotal());
            ps.setString(6, trx.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                trx.setId(rs.getInt(1));
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO tiket (transaksi_id, zona_id, kategori, kode_kursi, harga, fasilitas) VALUES (?,?,?,?,?,?)")) {
            for (Tiket t : trx.getDaftarTiket()) {
                ps.setInt(1, trx.getId());
                ps.setInt(2, t.getZona().getId());
                ps.setString(3, t.getKategori().name());   // polymorphism
                ps.setString(4, t.getKodeKursi());
                ps.setDouble(5, t.hitungHarga());           // polymorphism
                ps.setString(6, t.getFasilitasTeks());      // polymorphism
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** UPDATE status transaksi menjadi DIBATALKAN dan kembalikan stok. */
    public void batalkan(int transaksiId) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection()) {
            c.setAutoCommit(false);
            try {
                int n;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE transaksi SET status='DIBATALKAN' WHERE id=? AND status='LUNAS'")) {
                    ps.setInt(1, transaksiId);
                    n = ps.executeUpdate();
                }
                if (n == 0) throw new SQLException("Transaksi sudah dibatalkan sebelumnya.");
                kembalikanStok(c, transaksiId);
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    /** DELETE transaksi. Bila statusnya masih LUNAS, stok dikembalikan dulu. */
    public void hapus(Transaksi trx) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (trx.isLunas()) kembalikanStok(c, trx.getId());
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id=?")) {
                    ps.setInt(1, trx.getId());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private void kembalikanStok(Connection c, int transaksiId) throws SQLException {
        String sql = "UPDATE zona z JOIN (SELECT zona_id, COUNT(*) n FROM tiket WHERE transaksi_id=? GROUP BY zona_id) x "
                   + "ON x.zona_id = z.id SET z.terjual = z.terjual - x.n";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transaksiId);
            ps.executeUpdate();
        }
    }

    /** Laporan pendapatan per event per kategori (hanya transaksi LUNAS). eventId 0 = semua. */
    public List<Object[]> laporanPendapatan(int eventId) throws SQLException {
        String sql = "SELECT e.artis, t.kategori, COUNT(*) jml, SUM(t.harga) pendapatan "
                   + "FROM tiket t JOIN transaksi tr ON tr.id=t.transaksi_id JOIN event e ON e.id=tr.event_id "
                   + "WHERE tr.status='LUNAS' " + (eventId > 0 ? "AND e.id=? " : "")
                   + "GROUP BY e.id, e.artis, t.kategori "
                   + "ORDER BY e.tanggal, FIELD(t.kategori,'VIP','FESTIVAL','EARLY_BIRD')";
        List<Object[]> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (eventId > 0) ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString(1), Kategori.valueOf(rs.getString(2)).getLabel(),
                            rs.getInt(3), rs.getDouble(4)});
                }
            }
        }
        return list;
    }
}
