package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.*;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.util.Format;

/** Kartu event versi daftar (mode list): poster kecil | info | tombol. */
public class KartuEventBaris extends PanelBulat {

    public KartuEventBaris(EventKonser e, double hargaMulai, ActionListener aksiAmbil) {
        super(new BorderLayout(16, 0), new Color(0xA13FCB), Tema.UNGU_GARIS, 22);
        setBorder(Tema.kosong(10, 10, 10, 18));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        setAlignmentX(LEFT_ALIGNMENT);

        BufferedImage poster = Aset.poster(e);
        JComponent gambar = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                Aset.gambarPas(g2, poster, 0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        gambar.setPreferredSize(new Dimension(150, 96));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Tema.label(e.getArtis().toUpperCase(), Font.BOLD, 17, Color.WHITE));
        info.add(Box.createVerticalStrut(4));
        info.add(Tema.label(Format.tanggalKartu(e.getTanggal()) + "  •  " + e.getJam() + " WIB", Font.BOLD, 13, new Color(0xF6E9FF)));
        info.add(Box.createVerticalStrut(3));
        info.add(Tema.label(e.getVenue() + ", " + e.getKota() + "  •  " + Format.angka(e.getTotalSisa()) + " tiket tersisa",
                Font.PLAIN, 13, new Color(0xF6E9FF)));
        info.add(Box.createVerticalStrut(5));
        info.add(Tema.label(hargaMulai > 0 ? "Mulai " + Format.rupiah(hargaMulai) : "Harga belum tersedia",
                Font.BOLD, 14, Tema.EMAS_TERANG));

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        TombolBulat ambil = new TombolBulat("AMBIL TIKET", Tema.UNGU, Color.WHITE, Tema.UNGU_GARIS);
        ambil.addActionListener(aksiAmbil);
        kanan.add(ambil);

        add(gambar, BorderLayout.WEST);
        add(info, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
    }
}
