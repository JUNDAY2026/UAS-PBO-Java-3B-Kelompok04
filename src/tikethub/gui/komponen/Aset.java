package tikethub.gui.komponen;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import tikethub.model.EventKonser;

/**
 * Pemuat gambar dari folder "assets" di dalam folder proyek
 * (logo dan poster event). Gambar disimpan di HashMap agar tidak dibaca berulang.
 *
 * Poster dicari dengan urutan:
 *   1. assets/poster/{id event}.jpg atau .png
 *   2. nama file yang cocok dengan kata di nama event (ye.jpg -> "YE LIVE IN JAKARTA")
 *   3. kalau tidak ada, dibuatkan poster otomatis.
 */
public final class Aset {

    private static final Map<String, BufferedImage> cache = new HashMap<>();

    private Aset() { }

    /** Folder assets: dicari dari folder kerja, lalu folder induknya. */
    public static File folder() {
        File kerja = new File(System.getProperty("user.dir"));
        for (File f = kerja; f != null; f = f.getParentFile()) {
            File a = new File(f, "assets");
            if (a.isDirectory()) return a;
        }
        return new File(kerja, "assets");
    }

    /** Baca gambar di assets/{relatif}; null bila tidak ada. */
    public static BufferedImage gambar(String relatif) {
        if (cache.containsKey(relatif)) return cache.get(relatif);
        BufferedImage img = null;
        File f = new File(folder(), relatif);
        try {
            if (f.isFile()) img = ImageIO.read(f);
        } catch (Exception ignored) { }
        cache.put(relatif, img);
        return img;
    }

    public static BufferedImage logo() {
        return gambar("logo.png");
    }

    /** Poster event (lihat urutan pencarian di atas). */
    public static BufferedImage poster(EventKonser e) {
        File f = filePoster(e);
        if (f != null) {
            BufferedImage img = gambar("poster/" + f.getName());
            if (img != null) return img;
        }
        String kunci = "auto:" + e.getId() + ":" + e.getArtis();
        if (!cache.containsKey(kunci)) cache.put(kunci, posterOtomatis(e.getArtis(), 480, 360));
        return cache.get(kunci);
    }

    private static final String[] EKSTENSI = {".jpg", ".jpeg", ".png"};

    /** File poster milik event: {id}.jpg/png dulu, lalu nama file yang cocok dengan kata di nama event. */
    public static File filePoster(EventKonser e) {
        File f = filePosterId(e.getId());
        if (f != null) return f;
        File[] isi = folderPoster().listFiles();
        if (isi != null && e.getArtis() != null) {
            String[] kata = e.getArtis().toLowerCase().split("[^a-z0-9]+");
            for (File x : isi) {
                String nama = x.getName().toLowerCase();
                int titik = nama.lastIndexOf('.');
                if (titik <= 0 || !gambarDidukung(nama)) continue;
                String stem = nama.substring(0, titik);
                for (String k : kata) if (k.equals(stem)) return x;
            }
        }
        return null;
    }

    /** File poster yang diunggah admin (assets/poster/{id}.jpg / .png), null bila belum ada. */
    public static File filePosterId(int idEvent) {
        for (String x : EKSTENSI) {
            File f = new File(folderPoster(), idEvent + x);
            if (f.isFile()) return f;
        }
        return null;
    }

    public static File folderPoster() {
        return new File(folder(), "poster");
    }

    public static boolean gambarDidukung(String nama) {
        String n = nama.toLowerCase();
        for (String x : EKSTENSI) if (n.endsWith(x)) return true;
        return false;
    }

    /**
     * Simpan gambar pilihan admin sebagai poster event (assets/poster/{id}.ext).
     * Poster lama milik ID yang sama dihapus dulu, lalu cache dikosongkan
     * supaya beranda, detail, dan e-tiket langsung memakai gambar baru.
     */
    public static void simpanPoster(int idEvent, File sumber) throws java.io.IOException {
        if (ImageIO.read(sumber) == null) throw new java.io.IOException("File bukan gambar yang bisa dibaca: " + sumber.getName());
        File dir = folderPoster();
        if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException("Folder poster tidak bisa dibuat: " + dir);
        hapusPoster(idEvent);
        String nama = sumber.getName().toLowerCase();
        String ekst = nama.substring(nama.lastIndexOf('.'));
        if (ekst.equals(".jpeg")) ekst = ".jpg";
        java.nio.file.Files.copy(sumber.toPath(), new File(dir, idEvent + ekst).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        kosongkanCache();
    }

    /** Hapus poster unggahan admin untuk event ini. @return true bila ada file yang dihapus. */
    public static boolean hapusPoster(int idEvent) {
        boolean ada = false;
        for (String x : EKSTENSI) {
            File f = new File(folderPoster(), idEvent + x);
            if (f.isFile() && f.delete()) ada = true;
        }
        kosongkanCache();
        return ada;
    }

    /** Lupakan semua gambar yang sudah dibaca (dipanggil setelah poster berubah). */
    public static void kosongkanCache() {
        cache.clear();
        cacheBuram.clear();
    }

    /** Gambar img mengisi kotak (x,y,w,h) tanpa gepeng (dipotong di tengah, seperti "cover"). */
    public static void gambarCover(Graphics2D g2, Image img, int x, int y, int w, int h) {
        if (img == null) return;
        int iw = img.getWidth(null), ih = img.getHeight(null);
        double skala = Math.max(w / (double) iw, h / (double) ih);
        int dw = (int) Math.ceil(iw * skala), dh = (int) Math.ceil(ih * skala);
        Shape lama = g2.getClip();
        g2.clipRect(x, y, w, h);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g2.setClip(lama);
    }

    /**
     * Gambar img utuh di dalam kotak (tidak terpotong). Sisa ruang diisi versi buram
     * dan gelap dari gambar yang sama, jadi poster bentuk apa pun tetap rapi.
     */
    public static void gambarPas(Graphics2D g2, BufferedImage img, int x, int y, int w, int h) {
        if (img == null) return;
        BufferedImage kecil = buram(img);
        gambarCover(g2, kecil, x, y, w, h);
        Composite c = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g2.setColor(Color.BLACK);
        g2.fillRect(x, y, w, h);
        g2.setComposite(c);
        int iw = img.getWidth(), ih = img.getHeight();
        double skala = Math.min(w / (double) iw, h / (double) ih);
        int dw = (int) Math.round(iw * skala), dh = (int) Math.round(ih * skala);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(img, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
    }

    private static final Map<BufferedImage, BufferedImage> cacheBuram = new HashMap<>();

    /** Versi kecil (24 px) dari gambar; saat diperbesar hasilnya terlihat buram. */
    private static BufferedImage buram(BufferedImage img) {
        BufferedImage b = cacheBuram.get(img);
        if (b == null) {
            int w = 24, h = Math.max(1, img.getHeight() * 24 / img.getWidth());
            b = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(img, 0, 0, w, h, null);
            g.dispose();
            cacheBuram.put(img, b);
        }
        return b;
    }

    /** Poster sederhana untuk event yang belum punya gambar: gradasi + sorot lampu + nama artis. */
    public static BufferedImage posterOtomatis(String judul, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int hash = judul == null ? 0 : Math.abs(judul.hashCode());
        Color[][] palet = {
                {new Color(0x1B0B3A), new Color(0x7A1FA2)},
                {new Color(0x0B1E3A), new Color(0x2F6FD1)},
                {new Color(0x2A0A1E), new Color(0xC2185B)},
                {new Color(0x07261F), new Color(0x1E9E7A)}};
        Color[] p = palet[hash % palet.length];
        g2.setPaint(new GradientPaint(0, 0, p[0], 0, h, p[1]));
        g2.fillRect(0, 0, w, h);
        // sorot lampu panggung
        for (int i = 0; i < 4; i++) {
            int sx = w * (i + 1) / 5;
            Polygon sinar = new Polygon(new int[]{sx - 6, sx + 6, sx + 90 - i * 50, sx - 90 + i * 30},
                    new int[]{0, 0, h, h}, 4);
            g2.setPaint(new GradientPaint(sx, 0, new Color(255, 255, 255, 110), sx, h, new Color(255, 255, 255, 0)));
            g2.fill(sinar);
        }
        // kerumunan penonton
        g2.setColor(new Color(0, 0, 0, 170));
        Random r = new Random(hash);
        for (int x = -10; x < w + 20; x += 18) {
            int tinggi = 26 + r.nextInt(18);
            g2.fillOval(x, h - tinggi, 22, 22);
            g2.fillRoundRect(x - 4, h - tinggi + 14, 30, tinggi, 12, 12);
            if (r.nextInt(3) == 0) g2.fillRoundRect(x + 14, h - tinggi - 26, 6, 34, 6, 6);
        }
        // judul
        String teks = judul == null ? "EVENT" : judul.toUpperCase();
        Font font = new Font("SansSerif", Font.BOLD, 34);
        g2.setFont(font);
        while (g2.getFontMetrics().stringWidth(teks) > w - 40 && font.getSize() > 16) {
            font = font.deriveFont(font.getSize2D() - 2f);
            g2.setFont(font);
        }
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(teks)) / 2, ty = h / 2;
        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawString(teks, tx + 2, ty + 2);
        g2.setColor(Color.WHITE);
        g2.drawString(teks, tx, ty);
        g2.dispose();
        return img;
    }

    /** Potong gambar jadi kotak bersudut bulat (untuk logo). */
    public static BufferedImage bulat(Image img, int ukuran, int radius) {
        BufferedImage out = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setClip(new RoundRectangle2D.Float(0, 0, ukuran, ukuran, radius, radius));
        if (img != null) g2.drawImage(img, 0, 0, ukuran, ukuran, null);
        g2.dispose();
        return out;
    }

    private static final class Random extends java.util.Random {
        Random(long seed) { super(seed); }
    }
}
