package tikethub.gui.komponen;

import io.nayuki.qrcodegen.QrCode;
import java.awt.*;
import javax.swing.JComponent;

/**
 * QR code asli (bisa dipindai kamera HP) dari teks tiket.
 * Pola QR dibuat oleh library QR Code generator (Project Nayuki, lisensi MIT)
 * yang source-nya ada di folder src/io/nayuki/qrcodegen.
 */
public class KodeQR extends JComponent {

    private final QrCode qr;

    public KodeQR(String isi, int ukuran) {
        this.qr = buat(isi);
        setPreferredSize(new Dimension(ukuran, ukuran));
    }

    public static QrCode buat(String isi) {
        return QrCode.encodeText(isi, QrCode.Ecc.MEDIUM);
    }

    /** Isi QR untuk satu tiket. */
    public static String isiTiket(String kodeTiket, String artis, String zona, String kursi) {
        return "TIKETHUB|" + kodeTiket + "|" + artis + "|" + zona + (kursi == null ? "" : "|KURSI " + kursi);
    }

    /** Gambar QR di kotak persegi (x, y, ukuran) dengan pinggiran putih. */
    public static void gambar(Graphics2D g2, QrCode qr, int x, int y, int ukuran) {
        int tepi = 2;                                   // pinggiran putih (quiet zone) dalam modul
        int n = qr.size + tepi * 2;
        double s = ukuran / (double) n;
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, ukuran, ukuran);
        g2.setColor(Color.BLACK);
        for (int r = 0; r < qr.size; r++) {
            for (int c = 0; c < qr.size; c++) {
                if (qr.getModule(c, r)) {
                    int x0 = x + (int) Math.floor((c + tepi) * s), y0 = y + (int) Math.floor((r + tepi) * s);
                    int x1 = x + (int) Math.floor((c + tepi + 1) * s), y1 = y + (int) Math.floor((r + tepi + 1) * s);
                    g2.fillRect(x0, y0, x1 - x0, y1 - y0);
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        int u = Math.min(getWidth(), getHeight());
        gambar((Graphics2D) g, qr, (getWidth() - u) / 2, (getHeight() - u) / 2, u);
    }
}
