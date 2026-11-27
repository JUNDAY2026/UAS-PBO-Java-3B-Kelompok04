package tikethub.service;

import tikethub.model.Pembeli;

/**
 * Menyimpan siapa yang sedang login selama aplikasi berjalan.
 * - Pembeli: nama, email, no HP dipakai untuk mengisi otomatis form checkout.
 * - Admin  : membuka menu "Kelola Data".
 */
public final class Sesi {

    /** Akun admin untuk demo. Ganti di sini bila perlu. */
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "admin123";

    private static Pembeli pembeli;
    private static boolean admin;

    private Sesi() { }

    public static void loginPembeli(Pembeli p) {
        pembeli = p;
        admin = false;
    }

    /** @return true bila username & password admin cocok. */
    public static boolean loginAdmin(String user, String pass) {
        if (ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass)) {
            admin = true;
            pembeli = null;
            return true;
        }
        return false;
    }

    public static void logout() {
        pembeli = null;
        admin = false;
    }

    public static boolean isLogin()     { return admin || pembeli != null; }
    public static boolean isAdmin()     { return admin; }
    public static Pembeli getPembeli()  { return pembeli; }

    public static String namaTampil() {
        if (admin) return "Admin";
        return pembeli == null ? "" : pembeli.getNama();
    }
}
