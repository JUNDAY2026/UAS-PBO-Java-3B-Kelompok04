package tikethub.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import tikethub.db.KoneksiDatabase;
import tikethub.model.Kategori;
import tikethub.model.Zona;

/** CRUD tabel zona (stok tiket per section). */
public class ZonaDAO {

    /** Maksimal kursi VIP: baris A–Z x 10 kursi. */
    public static final int MAKS_KURSI_VIP = 26 * Zona.KURSI_PER_BARIS;

    public List<Zona> getByEvent(int eventId) throws SQLException {
        String sql = "SELECT * FROM zona WHERE event_id=? "
                   + "ORDER BY FIELD(kategori,'VIP','FESTIVAL','EARLY_BIRD'), harga_dasar DESC, nama";
        List<Zona> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /**
     * Kode kursi yang sudah terjual (transaksi LUNAS) di sebuah zona.
     * Disimpan dalam HashSet -> pengecekan "kursi sudah dipakai?" cukup contains().
     */
    public Set<String> getKursiTerisi(int zonaId) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection()) {
            return getKursiTerisi(c, zonaId);
        }
    }

    public Set<String> getKursiTerisi(Connection c, int zonaId) throws SQLException {
        Set<String> set = new HashSet<>();
        String sql = "SELECT t.kode_kursi FROM tiket t JOIN transaksi tr ON tr.id = t.transaksi_id "
                   + "WHERE t.zona_id=? AND t.kode_kursi IS NOT NULL AND tr.status='LUNAS'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, zonaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getString(1));
            }
        }
        return set;
    }

    public void tambah(Zona z) throws SQLException {
        validasi(z);
        String sql = "INSERT INTO zona (event_id, nama, kategori, harga_dasar, kuota, keterangan) VALUES (?,?,?,?,?,?)";
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, z.getEventId());
            ps.setString(2, z.getNama().trim());
            ps.setString(3, z.getKategori().name());
            ps.setDouble(4, z.getHargaDasar());
            ps.setInt(5, z.getKuota());
            ps.setString(6, z.getKeterangan());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("Nama zona \"" + z.getNama() + "\" sudah ada di event ini.");
        }
    }

    /** UPDATE harga / kuota / keterangan zona. Kuota tidak boleh di bawah jumlah terjual. */
    public void update(Zona z) throws SQLException {
        validasi(z);
        String sql = "UPDATE zona SET nama=?, kategori=?, harga_dasar=?, kuota=?, keterangan=? "
                   + "WHERE id=? AND terjual <= ?";
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, z.getNama().trim());
            ps.setString(2, z.getKategori().name());
            ps.setDouble(3, z.getHargaDasar());
            ps.setInt(4, z.getKuota());
            ps.setString(5, z.getKeterangan());
            ps.setInt(6, z.getId());
            ps.setInt(7, z.getKuota());
            if (ps.executeUpdate() == 0)
                throw new SQLException("Kuota tidak boleh lebih kecil dari tiket yang sudah terjual (" + z.getTerjual() + ").");
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("Nama zona \"" + z.getNama() + "\" sudah ada di event ini.");
        }
    }

    /** DELETE zona — hanya bila belum ada tiket yang terjual di zona tersebut. */
    public void hapus(Zona z) throws SQLException {
        if (z.getTerjual() > 0)
            throw new SQLException("Zona \"" + z.getNama() + "\" sudah memiliki " + z.getTerjual()
                    + " tiket terjual sehingga tidak bisa dihapus.");
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM zona WHERE id=? AND terjual=0")) {
            ps.setInt(1, z.getId());
            ps.executeUpdate();
        }
    }

    private void validasi(Zona z) {
        if (z.getNama() == null || z.getNama().trim().isEmpty())
            throw new IllegalArgumentException("Nama zona wajib diisi.");
        if (z.getHargaDasar() <= 0) throw new IllegalArgumentException("Harga harus lebih dari 0.");
        if (z.getKuota() <= 0)      throw new IllegalArgumentException("Kuota harus lebih dari 0.");
        if (z.getKategori() == Kategori.VIP && z.getKuota() > MAKS_KURSI_VIP)
            throw new IllegalArgumentException("Kuota zona VIP maksimal " + MAKS_KURSI_VIP + " kursi (baris A–Z).");
    }

    private Zona map(ResultSet rs) throws SQLException {
        return new Zona(
                rs.getInt("id"),
                rs.getInt("event_id"),
                rs.getString("nama"),
                Kategori.valueOf(rs.getString("kategori")),
                rs.getDouble("harga_dasar"),
                rs.getInt("kuota"),
                rs.getInt("terjual"),
                rs.getString("keterangan"));
    }
}
