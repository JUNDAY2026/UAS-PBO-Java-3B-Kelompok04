package tikethub.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import tikethub.db.KoneksiDatabase;
import tikethub.model.EventKonser;

/** CRUD tabel event. */
public class EventDAO {

    private static final String SELECT_DASAR =
            "SELECT e.*, COALESCE(SUM(z.kuota),0) total_kuota, COALESCE(SUM(z.terjual),0) total_terjual "
          + "FROM event e LEFT JOIN zona z ON z.event_id = e.id ";

    /** READ + filter: cari berdasarkan nama artis/venue dan kota ("Semua Kota" = tanpa filter). */
    public List<EventKonser> cari(String keyword, String kota) throws SQLException {
        boolean filterKota = kota != null && !kota.isEmpty() && !kota.startsWith("Semua");
        String sql = SELECT_DASAR
                + "WHERE (e.artis LIKE ? OR e.venue LIKE ? OR e.kota LIKE ?) "
                + (filterKota ? "AND e.kota = ? " : "")
                + "GROUP BY e.id ORDER BY e.tanggal";
        List<EventKonser> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (filterKota) ps.setString(4, kota);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public EventKonser getById(int id) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE e.id=? GROUP BY e.id")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<String> daftarKota() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT kota FROM event ORDER BY kota")) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }

    public int tambah(EventKonser e) throws SQLException {
        validasi(e);
        String sql = "INSERT INTO event (artis, venue, kota, tanggal, jam, batas_early_bird) VALUES (?,?,?,?,?,?)";
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, e);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** UPDATE data event lewat form GUI. */
    public void update(EventKonser e) throws SQLException {
        validasi(e);
        String sql = "UPDATE event SET artis=?, venue=?, kota=?, tanggal=?, jam=?, batas_early_bird=? WHERE id=?";
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, e);
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        }
    }

    /** DELETE event (zona, transaksi & tiket ikut terhapus karena ON DELETE CASCADE). */
    public void hapus(int id) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM event WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ helper
    private void validasi(EventKonser e) {
        if (e.getArtis().trim().isEmpty() || e.getVenue().trim().isEmpty() || e.getKota().trim().isEmpty())
            throw new IllegalArgumentException("Artis, venue, dan kota wajib diisi.");
        if (e.getBatasEarlyBird().isAfter(e.getTanggal()))
            throw new IllegalArgumentException("Batas early bird tidak boleh setelah tanggal event.");
    }

    private void isiParameter(PreparedStatement ps, EventKonser e) throws SQLException {
        ps.setString(1, e.getArtis().trim());
        ps.setString(2, e.getVenue().trim());
        ps.setString(3, e.getKota().trim());
        ps.setDate(4, Date.valueOf(e.getTanggal()));
        ps.setTime(5, Time.valueOf(e.getJam()));
        ps.setDate(6, Date.valueOf(e.getBatasEarlyBird()));
    }

    private EventKonser map(ResultSet rs) throws SQLException {
        EventKonser e = new EventKonser(
                rs.getInt("id"),
                rs.getString("artis"),
                rs.getString("venue"),
                rs.getString("kota"),
                rs.getDate("tanggal").toLocalDate(),
                rs.getTime("jam").toLocalTime(),
                rs.getDate("batas_early_bird").toLocalDate());
        e.setTotalKuota(rs.getInt("total_kuota"));
        e.setTotalTerjual(rs.getInt("total_terjual"));
        return e;
    }
}
