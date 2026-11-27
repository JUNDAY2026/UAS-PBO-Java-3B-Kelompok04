package tikethub.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import tikethub.db.KoneksiDatabase;
import tikethub.model.Pembeli;

/** CRUD tabel pembeli. */
public class PembeliDAO {

    /** READ + filter berdasarkan nama / email / no HP. */
    public List<Object[]> cari(String keyword) throws SQLException {
        String sql = "SELECT p.id, p.nama, p.email, p.no_hp, COUNT(t.id) jml_trx "
                   + "FROM pembeli p LEFT JOIN transaksi t ON t.pembeli_id = p.id "
                   + "WHERE p.nama LIKE ? OR p.email LIKE ? OR p.no_hp LIKE ? "
                   + "GROUP BY p.id ORDER BY p.nama";
        List<Object[]> list = new ArrayList<>();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + keyword.trim() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)});
                }
            }
        }
        return list;
    }

    /**
     * Dipakai saat checkout: jika email sudah terdaftar, data nama & HP diperbarui;
     * jika belum, pembeli baru dibuat. Mengisi id pada objek pembeli.
     */
    public void simpanAtauPerbarui(Connection c, Pembeli p) throws SQLException {
        try (PreparedStatement cek = c.prepareStatement("SELECT id FROM pembeli WHERE email=?")) {
            cek.setString(1, p.getEmail());
            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                    try (PreparedStatement up = c.prepareStatement("UPDATE pembeli SET nama=?, no_hp=? WHERE id=?")) {
                        up.setString(1, p.getNama());
                        up.setString(2, p.getNoHp());
                        up.setInt(3, p.getId());
                        up.executeUpdate();
                    }
                    return;
                }
            }
        }
        try (PreparedStatement ins = c.prepareStatement(
                "INSERT INTO pembeli (nama, email, no_hp) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, p.getNama());
            ins.setString(2, p.getEmail());
            ins.setString(3, p.getNoHp());
            ins.executeUpdate();
            try (ResultSet rs = ins.getGeneratedKeys()) {
                rs.next();
                p.setId(rs.getInt(1));
            }
        }
    }

    public void update(Pembeli p) throws SQLException {
        p.validasi();
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE pembeli SET nama=?, email=?, no_hp=? WHERE id=?")) {
            ps.setString(1, p.getNama().trim());
            ps.setString(2, p.getEmail().trim());
            ps.setString(3, p.getNoHp().trim());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("Email " + p.getEmail() + " sudah dipakai pembeli lain.");
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = KoneksiDatabase.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pembeli WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("Pembeli ini masih memiliki transaksi. Hapus transaksinya terlebih dahulu.");
        }
    }
}
