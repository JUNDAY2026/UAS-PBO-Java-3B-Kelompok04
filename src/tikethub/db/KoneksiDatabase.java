package tikethub.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas koneksi database (mengikuti contoh PBO pertemuan 13).
 * Semua DAO mengambil koneksi lewat KoneksiDatabase.getConnection().
 */
public class KoneksiDatabase {

    // Sesuaikan URL, username, dan password database
    private static final String URL = "jdbc:mysql://localhost:3306/db_tikethub";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Membuat sambungan ke database lewat DriverManager.
     * Berbeda dengan contoh di slide, error tidak ditangkap di sini tetapi dilempar (throws)
     * ke pemanggil, supaya GUI bisa menampilkan pesan error ke pengguna
     * dan program tidak lanjut memakai koneksi yang bernilai null.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Jalankan file ini (Run) untuk mengetes koneksi sebelum membuka aplikasi. */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Koneksi ke database berhasil!");
            System.out.println("Database: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}
