package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Zona;
import tikethub.util.Format;

/** Kartu satu zona di daftar tiket sebelah kanan (mirip listing StubHub). */
public class KartuZona extends PanelBulat {

    private final Zona zona;
    private final boolean disorot;

    public KartuZona(EventKonser event, Zona zona, boolean disorot, ActionListener aksiPilih) {
        super(new BorderLayout(10, 0), Tema.tierMuda(zona.getKategori()),
                disorot ? Tema.UNGU : Tema.tierUtama(zona.getKategori()), 14);
        this.zona = zona;
        this.disorot = disorot;
        setBorder(Tema.kosong(12, 22, 12, 14));
        setAlignmentX(LEFT_ALIGNMENT);

        // Polymorphism: objek konkret berbeda, tapi dipanggil lewat tipe Tiket
        Tiket tiket = TiketFactory.buat(event, zona);
        boolean berakhir = !tiket.bisaDibeli();

        // ---------------- kiri: info zona
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel judul = Tema.label(zona.getNama(), Font.BOLD, 15, Tema.TEKS);
        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(4));
        kiri.add(new LabelTier(zona.getKategori(), tiket.butuhKursi() ? "kursi bernomor" : "standing"));
        kiri.add(Box.createVerticalStrut(5));
        for (String f : tiket.getFasilitas()) if (!f.equalsIgnoreCase("Kursi bernomor")) kiri.add(baris(f));
        for (String k : zona.getKeterangan().split(",")) if (!k.trim().isEmpty()) kiri.add(baris(k.trim()));
        kiri.add(Box.createVerticalStrut(6));
        kiri.add(badgeStok(zona, berakhir, event));

        // ---------------- kanan: harga + tombol
        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        if (tiket.getHargaNormal() > tiket.hitungHarga()) {
            JLabel coret = new JLabel("<html><s>" + Format.rupiah(tiket.getHargaNormal()) + "</s></html>");
            coret.setFont(Tema.font(Font.PLAIN, 12));
            coret.setForeground(Tema.TEKS_ABU);
            coret.setAlignmentX(RIGHT_ALIGNMENT);
            kanan.add(coret);
        }
        JLabel harga = Tema.label(Format.rupiah(tiket.hitungHarga()), Font.BOLD, 17, Tema.TEKS);
        harga.setAlignmentX(RIGHT_ALIGNMENT);
        kanan.add(harga);
        JLabel per = Tema.label("per tiket", Font.PLAIN, 11, Tema.TEKS_ABU);
        per.setAlignmentX(RIGHT_ALIGNMENT);
        kanan.add(per);
        if (zona.getKategori() == Kategori.EARLY_BIRD && !berakhir) {
            JLabel hemat = Tema.badge("Hemat " + (int) (tikethub.model.TiketEarlyBird.DISKON * 100) + "%",
                    Tema.HIJAU_MUDA, Tema.HIJAU);
            hemat.setAlignmentX(RIGHT_ALIGNMENT);
            kanan.add(Box.createVerticalStrut(4));
            kanan.add(hemat);
        }
        kanan.add(Box.createVerticalGlue());
        TombolBulat pilih = Tema.tombolUtama("Pilih");
        pilih.setAlignmentX(RIGHT_ALIGNMENT);
        pilih.setEnabled(!zona.isHabis() && !berakhir);
        pilih.addActionListener(aksiPilih);
        kanan.add(pilih);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
        // tinggi kartu mengikuti isi, lebar mengikuti panel
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    public Zona getZona() { return zona; }

    /** Strip warna tier di sisi kiri kartu (emas / perak / ungu). */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
        g2.setPaint(Tema.tierGradien(zona.getKategori(), 0, 0, 10, getHeight()));
        g2.fillRect(0, 0, 9, getHeight());
        if (disorot) {
            g2.setColor(Tema.UNGU);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        }
        g2.dispose();
    }

    private static JLabel baris(String teks) {
        JLabel l = Tema.label("•  " + teks, Font.PLAIN, 12.5f, Tema.TEKS_ABU);
        l.setBorder(Tema.kosong(1, 0, 1, 0));
        return l;
    }

    private static JLabel badgeStok(Zona z, boolean berakhir, EventKonser e) {
        if (berakhir)
            return Tema.badge("Early bird berakhir " + Format.tanggalPendek(e.getBatasEarlyBird()),
                    new Color(0xEFEFF3), Tema.TEKS_ABU);
        if (z.isHabis())       return Tema.badge("Habis terjual", new Color(0xEFEFF3), Tema.TEKS_ABU);
        if (z.getSisa() == 1)  return Tema.badge("Tiket terakhir!", Tema.MERAH_MUDA, Tema.MERAH);
        if (z.getSisa() <= 10) return Tema.badge("Tinggal " + z.getSisa() + " tiket", Tema.MERAH_MUDA, Tema.MERAH);
        return Tema.badge(z.getSisa() + " tiket tersedia", Tema.HIJAU_MUDA, Tema.HIJAU);
    }
}
