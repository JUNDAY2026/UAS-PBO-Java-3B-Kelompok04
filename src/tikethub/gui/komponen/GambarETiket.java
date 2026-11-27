package tikethub.gui.komponen;

import io.nayuki.qrcodegen.QrCode;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.util.List;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.Transaksi;
import tikethub.util.Format;

/**
 * Menggambar e-tiket menjadi gambar (BufferedImage) lengkap dengan poster,
 * warna tier (VIP emas, Festival perak, Early Bird ungu), dan QR code.
 * Dipakai tombol "Simpan Gambar" (PNG) dan "Cetak" (printer / PDF).
 */
public final class GambarETiket {

    private static final int LEBAR = 1100, TINGGI_TIKET = 360, ATAS = 190, BAWAH = 110, SELA = 26;
    private static final int POSTER = 250, SOBEKAN = 250;

    private GambarETiket() { }

    /** Satu gambar berisi semua tiket dalam transaksi. */
    public static BufferedImage semua(Transaksi trx) {
        List<Tiket> daftar = trx.getDaftarTiket();
        int tinggi = ATAS + daftar.size() * (TINGGI_TIKET + SELA) + BAWAH;
        BufferedImage img = new BufferedImage(LEBAR, tinggi, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = siapkan(img);
        g2.setColor(new Color(0xF6EEFB));
        g2.fillRect(0, 0, LEBAR, tinggi);
        kepala(g2, trx);
        int y = ATAS;
        for (int i = 0; i < daftar.size(); i++) {
            tiket(g2, daftar.get(i), i + 1, trx, 30, y, LEBAR - 60, TINGGI_TIKET);
            y += TINGGI_TIKET + SELA;
        }
        kaki(g2, trx, y);
        g2.dispose();
        return img;
    }

    /** Satu tiket saja (untuk dicetak satu tiket per halaman). */
    public static BufferedImage satu(Transaksi trx, int index) {
        BufferedImage img = new BufferedImage(LEBAR, TINGGI_TIKET + 40, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = siapkan(img);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, img.getWidth(), img.getHeight());
        tiket(g2, trx.getDaftarTiket().get(index), index + 1, trx, 20, 20, LEBAR - 40, TINGGI_TIKET);
        g2.dispose();
        return img;
    }

    /** Printable untuk PrinterJob: satu tiket per halaman, diperkecil agar muat. */
    public static Printable printable(Transaksi trx) {
        return (g, pf, halaman) -> {
            if (halaman >= trx.getDaftarTiket().size()) return Printable.NO_SUCH_PAGE;
            BufferedImage img = satu(trx, halaman);
            Graphics2D g2 = (Graphics2D) g;
            double skala = Math.min(pf.getImageableWidth() / img.getWidth(), pf.getImageableHeight() / img.getHeight());
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.scale(skala, skala);
            g2.drawImage(img, 0, 0, null);
            return Printable.PAGE_EXISTS;
        };
    }

    // =========================================================================== bagian gambar
    private static Graphics2D siapkan(BufferedImage img) {
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Pita atas: latar ungu bertema konser + logo + data transaksi. */
    private static void kepala(Graphics2D g2, Transaksi trx) {
        Graphics2D g = (Graphics2D) g2.create();
        g.clipRect(0, 0, LEBAR, ATAS - 30);
        LatarKonser.gambarLatar(g, LEBAR, ATAS - 30);
        g.dispose();
        BufferedImage logo = Aset.logo();
        if (logo != null) g2.drawImage(Aset.bulat(logo, 96, 26), 30, 30, null);
        g2.setColor(Color.BLACK);
        g2.setFont(Tema.font(Font.BOLD, 34));
        g2.drawString("E-TIKET TIKETHUB", 146, 72);
        g2.setFont(Tema.font(Font.PLAIN, 16));
        g2.drawString("Tunjukkan e-tiket & identitas saat masuk venue. Satu QR berlaku untuk satu orang.", 148, 100);
        g2.setFont(Tema.font(Font.BOLD, 15));
        g2.drawString("Kode transaksi: " + trx.getKode() + "     Pembeli: " + trx.getPembeli().getNama()
                + "     Waktu: " + Format.waktu(trx.getWaktu()), 148, 130);
        // cap status
        String status = trx.getStatus();
        g2.setFont(Tema.font(Font.BOLD, 18));
        int sw = g2.getFontMetrics().stringWidth(status) + 30;
        g2.setColor(trx.isLunas() ? Tema.HIJAU : Tema.MERAH);
        g2.fillRoundRect(LEBAR - sw - 30, 34, sw, 38, 38, 38);
        g2.setColor(Color.WHITE);
        g2.drawString(status, LEBAR - sw - 15, 59);
    }

    private static void kaki(Graphics2D g2, Transaksi trx, int y) {
        g2.setColor(Tema.UNGU);
        g2.fillRoundRect(30, y, LEBAR - 60, 64, 26, 26);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.font(Font.BOLD, 18));
        g2.drawString("Total dibayar (" + trx.getJumlahTiket() + " tiket)", 56, y + 40);
        g2.setFont(Tema.font(Font.BOLD, 26));
        String total = Format.rupiah(trx.getTotal());
        g2.drawString(total, LEBAR - 56 - g2.getFontMetrics().stringWidth(total), y + 42);
    }

    /** Satu tiket: poster | detail | sobekan berisi QR. */
    private static void tiket(Graphics2D g2, Tiket t, int no, Transaksi trx, int x, int y, int w, int h) {
        Kategori k = t.getKategori();
        EventKonser ev = t.getEvent();
        String kodeTiket = trx.getKode() + "-" + no;

        // bentuk tiket dengan lubang setengah lingkaran di garis sobekan
        int xSobek = x + w - SOBEKAN;
        Area bentuk = new Area(new RoundRectangle2D.Float(x, y, w, h, 30, 30));
        bentuk.subtract(new Area(new Ellipse2D.Float(xSobek - 16, y - 16, 32, 32)));
        bentuk.subtract(new Area(new Ellipse2D.Float(xSobek - 16, y + h - 16, 32, 32)));

        g2.setColor(new Color(60, 0, 80, 40));                 // bayangan
        g2.translate(4, 6);
        g2.fill(bentuk);
        g2.translate(-4, -6);
        g2.setColor(Color.WHITE);
        g2.fill(bentuk);

        Shape clipLama = g2.getClip();
        g2.clip(bentuk);
        // poster di kiri
        Aset.gambarPas(g2, Aset.poster(ev), x, y, POSTER, h);
        // pita tier di atas bagian detail
        g2.setPaint(Tema.tierGradien(k, x + POSTER, y, w - POSTER, 56));
        g2.fillRect(x + POSTER, y, w - POSTER, 56);
        // latar sobekan tier muda
        g2.setColor(Tema.tierMuda(k));
        g2.fillRect(xSobek, y + 56, SOBEKAN, h - 56);
        g2.setClip(clipLama);

        // garis tepi warna tier
        g2.setColor(Tema.tierUtama(k));
        g2.setStroke(new BasicStroke(4f));
        g2.draw(bentuk);

        // teks pita
        Color teksPita = Tema.tierTeksPita(k);
        g2.setColor(teksPita);
        g2.setFont(Tema.font(Font.BOLD, 20));
        g2.drawString("TIKET #" + no + "   " + LabelTier.namaTier(k), x + POSTER + 24, y + 36);
        g2.setFont(Tema.font(Font.BOLD, 15));
        String jenis = t.butuhKursi() ? "KURSI BERNOMOR" : "STANDING";
        g2.drawString(jenis, xSobek - 24 - g2.getFontMetrics().stringWidth(jenis), y + 35);

        // detail
        int dx = x + POSTER + 24, dy = y + 96;
        g2.setColor(Tema.TEKS);
        g2.setFont(Tema.font(Font.BOLD, 28));
        g2.drawString(potong(g2, ev.getArtis().toUpperCase(), xSobek - dx - 20), dx, dy);
        g2.setFont(Tema.font(Font.PLAIN, 16));
        g2.setColor(Tema.TEKS_ABU);
        g2.drawString(Format.tanggalPanjang(ev.getTanggal()) + "  •  " + ev.getJam() + " WIB", dx, dy + 30);
        g2.drawString(potong(g2, ev.getVenue() + ", " + ev.getKota(), xSobek - dx - 20), dx, dy + 54);

        int kolom = (xSobek - dx - 20) / 3;
        g2.setFont(Tema.font(Font.BOLD, 19));
        info(g2, "ZONA", potong(g2, t.getZona().getNama(), kolom - 14), dx, dy + 100);
        info(g2, "KURSI", t.getKodeKursi() == null ? "Bebas" : t.getKodeKursi(), dx + kolom, dy + 100);
        info(g2, "HARGA", Format.rupiah(t.hitungHarga()), dx + kolom * 2, dy + 100);
        info(g2, "PEMBELI", trx.getPembeli().getNama(), dx, dy + 160);
        g2.setFont(Tema.font(Font.PLAIN, 13));
        g2.setColor(Tema.TEKS_ABU);
        g2.drawString(potong(g2, "Fasilitas: " + t.getFasilitasTeks(), xSobek - dx - 24), dx, dy + 222);

        // garis sobekan putus-putus
        g2.setColor(Tema.tierUtama(k));
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{9f, 7f}, 0f));
        g2.draw(new Line2D.Float(xSobek, y + 20, xSobek, y + h - 20));

        // QR di sobekan
        QrCode qr = KodeQR.buat(KodeQR.isiTiket(kodeTiket, ev.getArtis(), t.getZona().getNama(), t.getKodeKursi()));
        int ukuranQr = 170, qx = xSobek + (SOBEKAN - ukuranQr) / 2, qy = y + 84;
        g2.setColor(Tema.tierTua(k));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(qx - 8, qy - 8, ukuranQr + 16, ukuranQr + 16, 14, 14);
        KodeQR.gambar(g2, qr, qx, qy, ukuranQr);
        g2.setColor(Tema.TEKS);
        g2.setFont(Tema.font(Font.BOLD, 14));
        tengah(g2, kodeTiket, xSobek + SOBEKAN / 2, qy + ukuranQr + 32);
        g2.setFont(Tema.font(Font.PLAIN, 12));
        g2.setColor(Tema.TEKS_ABU);
        tengah(g2, "Pindai di pintu masuk", xSobek + SOBEKAN / 2, qy + ukuranQr + 52);
    }

    private static void info(Graphics2D g2, String judul, String nilai, int x, int y) {
        g2.setFont(Tema.font(Font.BOLD, 12));
        g2.setColor(Tema.TEKS_ABU);
        g2.drawString(judul, x, y);
        g2.setFont(Tema.font(Font.BOLD, 19));
        g2.setColor(Tema.TEKS);
        g2.drawString(nilai, x, y + 26);
    }

    private static void tengah(Graphics2D g2, String s, int cx, int y) {
        g2.drawString(s, cx - g2.getFontMetrics().stringWidth(s) / 2, y);
    }

    /** Potong teks dengan "..." bila lebih lebar dari maks piksel. */
    private static String potong(Graphics2D g2, String s, int maks) {
        FontMetrics fm = g2.getFontMetrics();
        if (fm.stringWidth(s) <= maks) return s;
        while (s.length() > 1 && fm.stringWidth(s + "...") > maks) s = s.substring(0, s.length() - 1);
        return s + "...";
    }
}
