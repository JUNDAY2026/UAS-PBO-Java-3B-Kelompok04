package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JPanel;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Zona;
import tikethub.util.Format;

/**
 * Denah venue interaktif (digambar dengan Graphics2D).
 * Baris paling dekat panggung = VIP, tengah = Festival, belakang = Early Bird.
 * Setiap zona bisa di-klik; harga & sisa stok tampil di gelembung putih.
 */
public class PetaVenuePanel extends JPanel {

    private EventKonser event;
    private List<Zona> daftarZona = new ArrayList<>();
    private final Map<Zona, Shape> bentukZona = new LinkedHashMap<>();
    private Zona terpilih;
    private Zona hover;
    private Consumer<Zona> pendengar;

    public PetaVenuePanel() {
        setBackground(Tema.LATAR_ABU);
        setPreferredSize(new Dimension(640, 560));

        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Zona z = zonaDi(e.getPoint());
                if (z != hover) {
                    hover = z;
                    setCursor(Cursor.getPredefinedCursor(z != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
            @Override public void mouseExited(MouseEvent e) { hover = null; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                Zona z = zonaDi(e.getPoint());
                terpilih = (z == terpilih) ? null : z;     // klik lagi = batal pilih
                repaint();
                if (pendengar != null) pendengar.accept(terpilih);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setData(EventKonser event, List<Zona> zona) {
        this.event = event;
        this.daftarZona = zona;
        this.terpilih = null;
        repaint();
    }

    public void setTerpilih(Zona z)                 { this.terpilih = z; repaint(); }
    public void setPendengar(Consumer<Zona> p)      { this.pendengar = p; }

    private Zona zonaDi(Point p) {
        for (Map.Entry<Zona, Shape> en : bentukZona.entrySet())
            if (en.getValue().contains(p)) return en.getKey();
        return null;
    }

    // ===================================================================== gambar
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        bentukZona.clear();

        int w = getWidth(), h = getHeight(), m = 18;

        // area arena
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(m, m, w - 2 * m, h - 2 * m - 26, 80, 80);
        g2.setColor(Tema.GARIS);
        g2.drawRoundRect(m, m, w - 2 * m, h - 2 * m - 26, 80, 80);

        // panggung + catwalk
        int stW = (int) (w * 0.36), stH = 58, stX = (w - stW) / 2, stY = m + 16;
        g2.setColor(new Color(0x8E8E9A));
        g2.fillRect(stX, stY, stW, stH);
        g2.fillRect(w / 2 - 7, stY + stH, 14, 26);
        int[] dx = {w / 2, w / 2 + 18, w / 2, w / 2 - 18};
        int[] dy = {stY + stH + 18, stY + stH + 36, stY + stH + 54, stY + stH + 36};
        g2.fillPolygon(dx, dy, 4);
        g2.setColor(Color.WHITE);
        g2.setFont(Tema.font(Font.BOLD, 20));
        tulisTengah(g2, "PANGGUNG", w / 2, stY + stH / 2);

        if (event == null || daftarZona.isEmpty()) {
            g2.setColor(Tema.TEKS_ABU);
            g2.setFont(Tema.font(Font.PLAIN, 14));
            tulisTengah(g2, "Belum ada zona untuk event ini", w / 2, h / 2);
            g2.dispose();
            return;
        }

        // kelompokkan zona per kategori -> satu baris per kategori
        List<List<Zona>> baris = new ArrayList<>();
        List<Kategori> labelBaris = new ArrayList<>();
        for (Kategori k : Kategori.values()) {
            List<Zona> isi = new ArrayList<>();
            for (Zona z : daftarZona) if (z.getKategori() == k) isi.add(z);
            if (!isi.isEmpty()) { baris.add(isi); labelBaris.add(k); }
        }

        int atas = stY + stH + 72, bawah = h - m - 40, gap = 26;
        int n = baris.size();
        int tinggiBaris = Math.min(150, (bawah - atas - gap * (n - 1)) / n);
        for (int r = 0; r < n; r++) {
            double frac = n == 1 ? 0.8 : 0.58 + 0.36 * r / (n - 1);   // makin belakang makin lebar
            int lebarBaris = (int) ((w - 2 * m - 30) * frac);
            int x0 = (w - lebarBaris) / 2;
            int y0 = atas + r * (tinggiBaris + gap);

            g2.setColor(Tema.TEKS_ABU);
            g2.setFont(Tema.font(Font.BOLD, 11));
            g2.drawString(labelBaris.get(r).getLabel().toUpperCase(), x0 + 2, y0 - 6);

            List<Zona> isi = baris.get(r);
            int k = isi.size(), sela = 10;
            int lebarSel = (lebarBaris - sela * (k - 1)) / k;
            for (int i = 0; i < k; i++) {
                int x = x0 + i * (lebarSel + sela);
                gambarZona(g2, isi.get(i), x, y0, lebarSel, tinggiBaris);
            }
        }
        gambarLegenda(g2, m + 10, h - m - 6);
        g2.dispose();
    }

    private void gambarZona(Graphics2D g2, Zona z, int x, int y, int w, int h) {
        Shape s = new RoundRectangle2D.Double(x, y, w, h, 18, 18);
        bentukZona.put(z, s);

        Tiket contoh = TiketFactory.buat(event, z);      // polymorphism: harga sesuai jenis tiket
        boolean tidakTersedia = z.isHabis() || !contoh.bisaDibeli();

        // warna zona mengikuti tier: VIP emas, Festival perak, Early Bird ungu biasa
        Kategori kat = z.getKategori();
        if (tidakTersedia) {
            g2.setColor(new Color(0xE6E6EC));
        } else if (kat == Kategori.EARLY_BIRD) {
            g2.setColor(z == hover ? Tema.ZONA_HOVER : Tema.ZONA);
        } else {
            g2.setPaint(Tema.tierGradien(kat, x, y, w, h));
        }
        g2.fill(s);
        if (z == hover && !tidakTersedia && kat != Kategori.EARLY_BIRD) {
            g2.setColor(new Color(255, 255, 255, 70));     // efek menyala saat disorot
            g2.fill(s);
        }
        if (z == terpilih) {
            g2.setColor(Tema.UNGU);
            g2.setStroke(new BasicStroke(5f));
        } else {
            g2.setColor(tidakTersedia ? Color.WHITE : Tema.tierTua(kat));
            g2.setStroke(new BasicStroke(1.6f));
        }
        g2.draw(s);

        // nama zona
        g2.setColor(tidakTersedia ? new Color(0xA0A0AC) : Tema.tierTua(kat));
        g2.setFont(Tema.font(Font.BOLD, w < 110 ? 12 : 15));
        tulisTengah(g2, z.getNama(), x + w / 2, y + h - Math.min(28, h / 4));

        // gelembung harga
        String atas = tidakTersedia ? (z.isHabis() ? "Habis" : "Berakhir") : Format.rupiah(contoh.hitungHarga());
        String bawah = (!tidakTersedia && z.getSisa() <= 10) ? z.getSisa() + " tersisa" : null;
        g2.setFont(Tema.font(Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int bw = Math.max(fm.stringWidth(atas), bawah == null ? 0 : fm.stringWidth(bawah)) + 16;
        int bh = bawah == null ? 22 : 36;
        int bx = x + (w - bw) / 2, by = y + Math.max(8, h / 2 - bh / 2 - 10);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(bx, by, bw, bh, 10, 10);
        g2.setColor(Tema.GARIS);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(bx, by, bw, bh, 10, 10);
        g2.setColor(tidakTersedia ? Tema.TEKS_ABU : Tema.TEKS);
        tulisTengah(g2, atas, x + w / 2, by + 11);
        if (bawah != null) {
            g2.setColor(Tema.MERAH);
            tulisTengah(g2, bawah, x + w / 2, by + 26);
        }
    }

    private void gambarLegenda(Graphics2D g2, int x, int y) {
        Object[][] item = {{Tema.EMAS, "VIP"}, {Tema.PERAK, "Festival"}, {Tema.ZONA, "Early Bird"},
                {Tema.UNGU, "Dipilih"}, {new Color(0xE6E6EC), "Habis / berakhir"}};
        g2.setFont(Tema.font(Font.PLAIN, 12));
        for (Object[] it : item) {
            g2.setColor((Color) it[0]);
            if ("Dipilih".equals(it[1])) {
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(x + 1, y - 10, 12, 12, 4, 4);
            } else {
                g2.fillRoundRect(x, y - 11, 14, 14, 4, 4);
            }
            g2.setColor(Tema.TEKS_ABU);
            g2.drawString((String) it[1], x + 20, y);
            x += 40 + g2.getFontMetrics().stringWidth((String) it[1]);
        }
        g2.drawString("Klik zona untuk melihat tiketnya", getWidth() - 230, y);
    }

    private static void tulisTengah(Graphics2D g2, String teks, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teks, cx - fm.stringWidth(teks) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
