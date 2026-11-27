package tikethub.gui.komponen;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import tikethub.gui.Tema;

/**
 * Panel latar ungu dengan ornamen bertema konser di belakangnya:
 * sorot lampu panggung, mikrofon, gitar, not balok, speaker, piringan hitam,
 * tiket, bintang, dan siluet penonton.
 *
 * Ornamen dipudarkan 70% (KEPUDARAN = 0.70 -> opasitas 30%) agar tidak
 * mengganggu konten di atasnya. Hasil gambar disimpan (cache) dan baru
 * digambar ulang saat ukuran panel berubah.
 */
public class LatarKonser extends JPanel {

    /** Seberapa pudar ornamen: 0.70 artinya 70% pudar (tersisa 30% terlihat). */
    public static final float KEPUDARAN = 0.20f;

    private BufferedImage cache;

    public LatarKonser(LayoutManager layout) {
        super(layout);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (cache == null || cache.getWidth() != w || cache.getHeight() != h) {
            cache = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = cache.createGraphics();
            gambarLatar(g2, w, h);
            g2.dispose();
        }
        g.drawImage(cache, 0, 0, null);
    }

    /** Dipakai juga oleh dialog login & gambar e-tiket. */
    public static void gambarLatar(Graphics2D g2, int w, int h) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Tema.UNGU_LATAR, w * 0.4f, h, Tema.UNGU_LATAR2));
        g2.fillRect(0, 0, w, h);

        Composite asli = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - KEPUDARAN));
        gambarOrnamen(g2, w, h);
        g2.setComposite(asli);
    }

    // ==================================================================== susunan ornamen
    private static void gambarOrnamen(Graphics2D g2, int w, int h) {
        Color terang = new Color(0xFBEFFF);
        Color gelap = new Color(0x4A0F70);
        float s = Math.max(60f, Math.min(w, h) / 9f);   // ukuran dasar ornamen

        // sorot lampu panggung dari atas
        for (int i = 0; i < 5; i++) {
            float x = w * (0.1f + i * 0.2f);
            float miring = (i - 2) * w * 0.07f;
            sorotLampu(g2, x, 0, x + miring, h * 0.95f, w * 0.06f);
        }

        // siluet penonton di bawah
        penonton(g2, w, h, gelap);

        Object[][] item = {
                // jenis, posisi x, posisi y (pecahan lebar/tinggi), skala, rotasi (derajat), warna terang?
                {"mic",     0.05, 0.30, 1.3, -18, true},
                {"not2",    0.17, 0.12, 0.9, -10, true},
                {"bintang", 0.30, 0.28, 0.5, 0, true},
                {"gitar",   0.92, 0.36, 1.6, 28, true},
                {"vinyl",   0.80, 0.10, 1.0, 0, false},
                {"not1",    0.62, 0.20, 0.8, 12, true},
                {"tiket",   0.44, 0.08, 0.9, -12, false},
                {"speaker", 0.97, 0.75, 1.3, 0, false},
                {"speaker", 0.03, 0.78, 1.3, 0, false},
                {"not1",    0.25, 0.55, 0.7, -8, true},
                {"bintang", 0.70, 0.50, 0.6, 15, true},
                {"not2",    0.84, 0.60, 0.8, 10, true},
                {"mic",     0.55, 0.62, 1.0, 22, true},
                {"bintang", 0.12, 0.60, 0.4, 0, true},
                {"tiket",   0.36, 0.78, 0.8, 14, true},
                {"not1",    0.47, 0.42, 0.6, 0, true},
                {"vinyl",   0.66, 0.84, 0.8, 0, false},
                {"bintang", 0.90, 0.18, 0.45, 0, true},
        };
        for (Object[] it : item) {
            double px = (Double) it[1] * w, py = (Double) it[2] * h;
            float sk = (float) ((Double) it[3] * s);
            double rot = Math.toRadians(((Number) it[4]).doubleValue());
            Color warna = (Boolean) it[5] ? terang : gelap;
            AffineTransform simpan = g2.getTransform();
            g2.translate(px, py);
            g2.rotate(rot);
            g2.scale(sk / 100.0, sk / 100.0);       // semua bentuk digambar di kotak ±50
            g2.setColor(warna);
            switch ((String) it[0]) {
                case "mic":     mikrofon(g2); break;
                case "gitar":   gitar(g2); break;
                case "not1":    not1(g2); break;
                case "not2":    not2(g2); break;
                case "bintang": bintang(g2); break;
                case "vinyl":   vinyl(g2, warna); break;
                case "speaker": speaker(g2, warna); break;
                case "tiket":   tiket(g2, warna); break;
                default: break;
            }
            g2.setTransform(simpan);
        }
    }

    // ==================================================================== bentuk-bentuk
    private static void sorotLampu(Graphics2D g2, float x1, float y1, float x2, float y2, float lebar) {
        Path2D sinar = new Path2D.Float();
        sinar.moveTo(x1 - 8, y1);
        sinar.lineTo(x1 + 8, y1);
        sinar.lineTo(x2 + lebar, y2);
        sinar.lineTo(x2 - lebar, y2);
        sinar.closePath();
        g2.setPaint(new GradientPaint(x1, y1, new Color(255, 255, 255, 230), x2, y2, new Color(255, 255, 255, 0)));
        g2.fill(sinar);
        g2.setColor(new Color(0xFFF6D0));
        g2.fill(new Ellipse2D.Float(x1 - 14, y1 - 10, 28, 20));
    }

    private static void penonton(Graphics2D g2, int w, int h, Color warna) {
        g2.setColor(warna);
        java.util.Random r = new java.util.Random(7);
        float dasar = h;
        for (int x = -20; x < w + 40; x += 34) {
            int tinggi = 40 + r.nextInt(30);
            g2.fill(new Ellipse2D.Float(x, dasar - tinggi - 26, 30, 30));               // kepala
            g2.fill(new RoundRectangle2D.Float(x - 6, dasar - tinggi, 42, tinggi + 10, 22, 22)); // badan
            if (r.nextInt(3) != 0) {                                                     // tangan diangkat
                float tx = x + (r.nextBoolean() ? -6 : 30);
                g2.fill(new RoundRectangle2D.Float(tx, dasar - tinggi - 60, 10, 62, 10, 10));
                g2.fill(new Ellipse2D.Float(tx - 3, dasar - tinggi - 68, 16, 16));
            }
        }
    }

    private static void mikrofon(Graphics2D g2) {
        g2.fill(new RoundRectangle2D.Float(-16, -50, 32, 40, 30, 30));                 // kepala mic
        g2.fill(new Rectangle2D.Float(-18, -14, 36, 6));                               // cincin
        Path2D gagang = new Path2D.Float();
        gagang.moveTo(-11, -8); gagang.lineTo(11, -8); gagang.lineTo(6, 46); gagang.lineTo(-6, 46); gagang.closePath();
        g2.fill(gagang);
        Stroke lama = g2.getStroke();
        g2.setStroke(new BasicStroke(2f));
        Color c = g2.getColor();
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
        for (int i = -42; i < -14; i += 7) g2.draw(new Line2D.Float(-14, i, 14, i));  // jaring mic
        g2.setColor(c);
        g2.setStroke(lama);
    }

    private static void gitar(Graphics2D g2) {
        Area badan = new Area(new Ellipse2D.Float(-30, 2, 60, 50));
        badan.add(new Area(new Ellipse2D.Float(-23, -26, 46, 40)));
        badan.subtract(new Area(new Ellipse2D.Float(-8, 6, 16, 16)));                 // lubang suara
        g2.fill(badan);
        g2.fill(new Rectangle2D.Float(-5, -78, 10, 60));                               // leher
        g2.fill(new RoundRectangle2D.Float(-9, -96, 18, 22, 6, 6));                    // kepala
        g2.fill(new Rectangle2D.Float(-12, 34, 24, 5));                                // bridge
    }

    private static void not1(Graphics2D g2) {
        AffineTransform t = g2.getTransform();
        g2.rotate(Math.toRadians(-20), -14, 34);
        g2.fill(new Ellipse2D.Float(-30, 24, 30, 20));
        g2.setTransform(t);
        g2.fill(new Rectangle2D.Float(-5, -46, 6, 78));
        Path2D bendera = new Path2D.Float();
        bendera.moveTo(1, -46); bendera.curveTo(22, -36, 30, -20, 18, -2);
        bendera.curveTo(22, -18, 14, -26, 1, -30); bendera.closePath();
        g2.fill(bendera);
    }

    private static void not2(Graphics2D g2) {
        g2.fill(new Ellipse2D.Float(-46, 22, 28, 19));
        g2.fill(new Ellipse2D.Float(14, 12, 28, 19));
        g2.fill(new Rectangle2D.Float(-22, -38, 6, 70));
        g2.fill(new Rectangle2D.Float(38, -48, 6, 70));
        Path2D balok = new Path2D.Float();
        balok.moveTo(-22, -38); balok.lineTo(44, -48); balok.lineTo(44, -36); balok.lineTo(-22, -26); balok.closePath();
        g2.fill(balok);
    }

    private static void bintang(Graphics2D g2) {
        Path2D p = new Path2D.Float();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? 50 : 20, a = Math.PI / 2 + i * Math.PI / 5;
            double x = Math.cos(a) * r, y = -Math.sin(a) * r;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        g2.fill(p);
    }

    private static void vinyl(Graphics2D g2, Color warna) {
        g2.fill(new Ellipse2D.Float(-50, -50, 100, 100));
        g2.setColor(new Color(0xFBEFFF));
        g2.setStroke(new BasicStroke(1.6f));
        for (int r = 18; r < 48; r += 7) g2.draw(new Ellipse2D.Float(-r, -r, r * 2, r * 2));
        g2.fill(new Ellipse2D.Float(-12, -12, 24, 24));
        g2.setColor(warna);
        g2.fill(new Ellipse2D.Float(-3, -3, 6, 6));
    }

    private static void speaker(Graphics2D g2, Color warna) {
        g2.fill(new RoundRectangle2D.Float(-34, -58, 68, 116, 12, 12));
        g2.setColor(new Color(0xFBEFFF));
        g2.fill(new Ellipse2D.Float(-12, -46, 24, 24));
        g2.fill(new Ellipse2D.Float(-26, -12, 52, 52));
        g2.setColor(warna);
        g2.fill(new Ellipse2D.Float(-12, 2, 24, 24));
    }

    private static void tiket(Graphics2D g2, Color warna) {
        Area a = new Area(new RoundRectangle2D.Float(-55, -28, 110, 56, 12, 12));
        a.subtract(new Area(new Ellipse2D.Float(-65, -10, 20, 20)));
        a.subtract(new Area(new Ellipse2D.Float(45, -10, 20, 20)));
        g2.fill(a);
        g2.setColor(warna == null ? Color.WHITE : (warna.getRed() > 128 ? new Color(0x4A0F70) : new Color(0xFBEFFF)));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g2.draw(new Line2D.Float(22, -24, 22, 24));
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("TIKET", -40, 6);
    }
}
