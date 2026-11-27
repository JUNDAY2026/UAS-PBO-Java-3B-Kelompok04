package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.*;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.util.Format;

/**
 * Kartu event di beranda (tampilan grid), sesuai desain UI:
 * poster di atas, pita nama event, tanggal, info singkat, tombol "AMBIL TIKET".
 */
public class KartuEvent extends JPanel {

    public static final int LEBAR = 232, TINGGI = 404;
    private static final int RADIUS = 28;
    private boolean hover;

    public KartuEvent(EventKonser e, double hargaMulai, ActionListener aksiAmbil) {
        super(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(LEBAR, TINGGI));
        setBorder(Tema.kosong(4, 4, 6, 4));

        // ---- poster + badge
        add(new Poster(Aset.poster(e), badge(e)), BorderLayout.NORTH);

        // ---- isi
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));

        JLabel nama = new JLabel("<html><div style='text-align:center;width:180px'>"
                + e.getArtis().toUpperCase() + "</div></html>", SwingConstants.CENTER);
        nama.setFont(Tema.font(Font.BOLD, 14.5f));
        nama.setForeground(Color.WHITE);
        nama.setOpaque(true);
        nama.setBackground(Tema.UNGU_KARTU);
        nama.setBorder(Tema.kosong(8, 6, 8, 6));
        nama.setAlignmentX(CENTER_ALIGNMENT);
        nama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        isi.add(nama);

        JPanel teks = new JPanel(new GridLayout(5, 1, 0, 1));
        teks.setOpaque(false);
        teks.setBorder(Tema.kosong(8, 12, 6, 12));
        teks.setAlignmentX(CENTER_ALIGNMENT);
        teks.add(Tema.label(Format.tanggalKartu(e.getTanggal()), Font.BOLD, 12.5f, Color.WHITE));
        teks.add(Tema.label(e.getVenue(), Font.PLAIN, 12, new Color(0xF6E9FF)));
        teks.add(Tema.label(e.getKota() + "  •  " + e.getJam() + " WIB", Font.PLAIN, 12, new Color(0xF6E9FF)));
        teks.add(Tema.label(Format.angka(e.getTotalSisa()) + " tiket tersisa", Font.PLAIN, 12, new Color(0xF6E9FF)));
        teks.add(Tema.label(hargaMulai > 0 ? "Mulai " + Format.rupiah(hargaMulai) : "Harga belum tersedia",
                Font.BOLD, 13, Tema.EMAS_TERANG));
        isi.add(teks);
        add(isi, BorderLayout.CENTER);

        // ---- tombol
        TombolBulat ambil = new TombolBulat("TIKET", Tema.UNGU, Color.WHITE, Tema.UNGU_GARIS);
        ambil.setFont(Tema.font(Font.BOLD, 13.5f));
        ambil.addActionListener(aksiAmbil);
        boolean habis = e.getTotalKuota() > 0 && e.getTotalSisa() == 0;
        if (habis) ambil.setText("SOLD OUT");
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(Tema.kosong(0, 6, 4, 6));
        bawah.add(ambil, BorderLayout.CENTER);
        ambil.setPreferredSize(new Dimension(0, 38));
        add(bawah, BorderLayout.SOUTH);

        // efek naik sedikit saat disorot + klik kartu = buka detail
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent ev) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent ev)  { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent ev) {
                aksiAmbil.actionPerformed(new java.awt.event.ActionEvent(KartuEvent.this, 0, "buka"));
            }
        };
        addMouseListener(m);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static String badge(EventKonser e) {
        if (e.getTotalKuota() > 0 && e.getTotalSisa() == 0) return "SOLD OUT";
        if (e.isHampirHabis()) return "HAMPIR HABIS";
        if (e.isEarlyBirdBerlaku()) return "EARLY BIRD";
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        // bayangan
        g2.setColor(new Color(40, 0, 60, hover ? 90 : 55));
        g2.fill(new RoundRectangle2D.Float(3, 6, w - 4, h - 6, RADIUS, RADIUS));
        // badan kartu (gradasi ungu)
        g2.setPaint(new GradientPaint(0, 0, new Color(0xB347D9), 0, h, new Color(0x8E2CC0)));
        g2.fill(new RoundRectangle2D.Float(0, 0, w - 4, h - 6, RADIUS, RADIUS));
        g2.setColor(hover ? Tema.EMAS_TERANG : Tema.UNGU_GARIS);
        g2.setStroke(new BasicStroke(3f));
        g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 7, h - 9, RADIUS, RADIUS));
        g2.dispose();
    }

    /** Gambar poster di bagian atas kartu, sudut atas membulat. */
    private static class Poster extends JComponent {
        private final BufferedImage img;
        private final String badge;

        Poster(BufferedImage img, String badge) {
            this.img = img;
            this.badge = badge;
            setPreferredSize(new Dimension(LEBAR - 8, 160));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Shape bentuk = new RoundRectangle2D.Float(0, 0, w, h + RADIUS, RADIUS - 4, RADIUS - 4);
            g2.setClip(bentuk);
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, w, h);
            Aset.gambarPas(g2, img, 0, 0, w, h);
            g2.setClip(null);
            if (badge != null) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(Tema.font(Font.BOLD, 10.5f));
                FontMetrics fm = g2.getFontMetrics();
                int bw = fm.stringWidth(badge) + 16;
                Color latar = "EARLY BIRD".equals(badge) ? Tema.HIJAU : "SOLD OUT".equals(badge) ? new Color(0x55555F) : Tema.MERAH;
                g2.setColor(latar);
                g2.fillRoundRect(10, h - 30, bw, 20, 20, 20);
                g2.setColor(Color.WHITE);
                g2.drawString(badge, 18, h - 16);
            }
            g2.dispose();
        }
    }
}
