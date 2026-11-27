package tikethub.gui;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import javax.swing.*;
import tikethub.gui.komponen.GambarETiket;
import tikethub.gui.komponen.KodeQR;
import tikethub.gui.komponen.LabelTier;
import tikethub.gui.komponen.PanelBulat;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.Transaksi;
import tikethub.util.Format;

/**
 * Struk / e-tiket hasil pembayaran, memakai tema yang sama dengan aplikasi.
 * Warna kartu mengikuti tier (VIP emas, Festival perak, Early Bird ungu) dan setiap tiket punya QR asli.
 * "Simpan Gambar" menyimpan e-tiket jadi PNG, "Cetak" mengirim ke printer / PDF,
 * "Salin Teks" memakai method cetakETiket() dari interface Dicetak.
 */
public class ETiketDialog extends JDialog {

    private final Transaksi trx;

    public ETiketDialog(Frame owner, Transaksi trx) {
        super(owner, "E-Tiket " + trx.getKode(), true);
        this.trx = trx;

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Color.WHITE);
        isi.setBorder(Tema.kosong(20, 22, 18, 22));

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        atas.add(buatHeader(), BorderLayout.NORTH);
        atas.add(buatInfoTransaksi(), BorderLayout.CENTER);

        // daftar kartu tiket
        JPanel daftar = new JPanel();
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        daftar.setBackground(Color.WHITE);
        int no = 1;
        for (Tiket t : trx.getDaftarTiket()) {
            daftar.add(new KartuETiket(t, no++, trx.getKode()));
            daftar.add(Box.createVerticalStrut(10));
        }
        JScrollPane sp = new JScrollPane(daftar);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setPreferredSize(new Dimension(680, Math.min(440, trx.getDaftarTiket().size() * 226)));

        isi.add(atas, BorderLayout.NORTH);
        isi.add(sp, BorderLayout.CENTER);
        isi.add(buatBawah(), BorderLayout.SOUTH);
        setContentPane(isi);
        pack();
        setLocationRelativeTo(owner);
    }

    // ================================================================ bagian dialog
    private JPanel buatHeader() {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.add(new IkonCentang(), BorderLayout.WEST);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(Tema.label("Pembayaran berhasil!", Font.BOLD, 20, Tema.TEKS));
        teks.add(Tema.label("Tunjukkan e-tiket ini beserta identitas yang sesuai saat masuk venue.",
                Font.PLAIN, 13, Tema.TEKS_ABU));
        p.add(teks, BorderLayout.CENTER);
        return p;
    }

    private JPanel buatInfoTransaksi() {
        PanelBulat kartu = new PanelBulat(new BorderLayout(10, 0), Tema.LATAR_ABU, Tema.GARIS, 14);
        kartu.setBorder(Tema.kosong(12, 16, 12, 16));

        JPanel grid = new JPanel(new GridLayout(2, 2, 24, 8));
        grid.setOpaque(false);
        grid.add(info("Kode transaksi", trx.getKode()));
        grid.add(info("Waktu", Format.waktu(trx.getWaktu())));
        grid.add(info("Pembeli", trx.getPembeli().getNama()));
        grid.add(info("Email", trx.getPembeli().getEmail()));
        kartu.add(grid, BorderLayout.CENTER);

        JPanel status = new JPanel(new GridBagLayout());
        status.setOpaque(false);
        boolean lunas = trx.isLunas();
        status.add(Tema.badge(trx.getStatus(), lunas ? Tema.HIJAU_MUDA : Tema.MERAH_MUDA, lunas ? Tema.HIJAU : Tema.MERAH));
        kartu.add(status, BorderLayout.EAST);
        return kartu;
    }

    private JPanel buatBawah() {
        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);

        PanelBulat total = new PanelBulat(new BorderLayout(), Tema.UNGU_MUDA, null, 14);
        total.setBorder(Tema.kosong(12, 16, 12, 16));
        total.add(Tema.label("Total dibayar  (" + trx.getJumlahTiket() + " tiket)", Font.BOLD, 14, Tema.UNGU_TUA),
                BorderLayout.WEST);
        total.add(Tema.label(Format.rupiah(trx.getTotal()), Font.BOLD, 20, Tema.UNGU_TUA), BorderLayout.EAST);

        TombolBulat simpan = Tema.tombolGaris("Simpan Gambar");
        TombolBulat cetak = Tema.tombolGaris("Cetak");
        TombolBulat salin = Tema.tombolGaris("Salin Teks");
        TombolBulat selesai = Tema.tombolUtama("Selesai");
        simpan.addActionListener(e -> simpanGambar());
        cetak.addActionListener(e -> cetak());
        salin.addActionListener(e -> salinKeClipboard());
        selesai.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(simpan);
        tombol.add(cetak);
        tombol.add(salin);
        tombol.add(selesai);

        bawah.add(total, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);
        return bawah;
    }

    /** Simpan semua tiket (poster, warna tier, QR) sebagai satu file gambar PNG. */
    private void simpanGambar() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan e-tiket sebagai gambar");
        fc.setSelectedFile(new java.io.File("E-Tiket-" + trx.getKode() + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) f = new java.io.File(f.getParentFile(), f.getName() + ".png");
        try {
            javax.imageio.ImageIO.write(GambarETiket.semua(trx), "png", f);
            Tema.info(this, "E-tiket disimpan:\n" + f.getAbsolutePath());
        } catch (java.io.IOException ex) {
            Tema.error(this, ex);
        }
    }

    /** Cetak ke printer (atau "Microsoft Print to PDF"): satu tiket per halaman. */
    private void cetak() {
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setJobName("E-Tiket " + trx.getKode());
        job.setPrintable(GambarETiket.printable(trx));
        if (!job.printDialog()) return;
        try {
            job.print();
        } catch (java.awt.print.PrinterException ex) {
            Tema.error(this, ex);
        }
    }

    /** Teks e-tiket disusun dari cetakETiket() setiap tiket (interface Dicetak). */
    private void salinKeClipboard() {
        StringBuilder sb = new StringBuilder();
        sb.append("E-TIKET TIKETHUB\n");
        sb.append("Kode   : ").append(trx.getKode()).append('\n');
        sb.append("Pembeli: ").append(trx.getPembeli().getNama()).append('\n');
        int no = 1;
        for (Tiket t : trx.getDaftarTiket()) {
            sb.append("\nTIKET #").append(no++).append('\n').append(t.cetakETiket());
        }
        sb.append("\nTOTAL: ").append(Format.rupiah(trx.getTotal())).append('\n');
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
        Tema.info(this, "Teks e-tiket sudah disalin ke clipboard.");
    }

    private static JPanel info(String judul, String nilai) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.add(Tema.label(judul, Font.PLAIN, 12, Tema.TEKS_ABU));
        p.add(Tema.label(nilai, Font.BOLD, 13.5f, Tema.TEKS));
        return p;
    }

    // ================================================================ kartu satu tiket
    /** Satu tiket: pita ungu di atas, detail di kiri, kode tiket di kanan. */
    private static class KartuETiket extends PanelBulat {

        KartuETiket(Tiket t, int no, String kodeTrx) {
            super(new BorderLayout(), Tema.tierMuda(t.getKategori()), Tema.tierUtama(t.getKategori()), 16);
            setAlignmentX(LEFT_ALIGNMENT);
            EventKonser ev = t.getEvent();
            Kategori kat = t.getKategori();

            // pita atas berwarna tier: VIP emas, Festival perak, Early Bird ungu
            JPanel pita = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(Tema.tierGradien(kat, 0, 0, getWidth(), getHeight()));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight() + 16, 16, 16);
                    g2.dispose();
                }
            };
            pita.setOpaque(false);
            pita.setBorder(Tema.kosong(8, 14, 8, 14));
            Color teksPita = Tema.tierTeksPita(kat);
            pita.add(Tema.label("TIKET #" + no + "   " + LabelTier.namaTier(kat), Font.BOLD, 13, teksPita), BorderLayout.WEST);
            pita.add(Tema.label(t.butuhKursi() ? "KURSI BERNOMOR" : "STANDING", Font.BOLD, 12, teksPita),
                    BorderLayout.EAST);

            // detail kiri
            JPanel detail = new JPanel();
            detail.setOpaque(false);
            detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
            detail.setBorder(Tema.kosong(12, 16, 12, 12));
            tambah(detail, Tema.label(ev.getArtis(), Font.BOLD, 16, Tema.TEKS));
            tambah(detail, Tema.label(Format.tanggalPanjang(ev.getTanggal()) + "  •  " + ev.getJam() + " WIB",
                    Font.PLAIN, 12.5f, Tema.TEKS_ABU));
            tambah(detail, Tema.label(ev.getVenue() + ", " + ev.getKota(), Font.PLAIN, 12.5f, Tema.TEKS_ABU));
            detail.add(Box.createVerticalStrut(10));

            JPanel kolom = new JPanel(new GridLayout(1, 3, 16, 0));
            kolom.setOpaque(false);
            kolom.setAlignmentX(LEFT_ALIGNMENT);
            kolom.add(info("Zona", t.getZona().getNama()));
            kolom.add(info("Kursi", t.getKodeKursi() == null ? "Bebas (standing)" : t.getKodeKursi()));
            kolom.add(info("Harga", Format.rupiah(t.hitungHarga())));     // polymorphism
            detail.add(kolom);
            detail.add(Box.createVerticalStrut(8));
            JLabel fasilitas = new JLabel("<html><body style='width:330px'>Fasilitas: "
                    + t.getFasilitasTeks() + "</body></html>");
            fasilitas.setFont(Tema.font(Font.PLAIN, 12));
            fasilitas.setForeground(Tema.TEKS_ABU);
            tambah(detail, fasilitas);

            // kode kanan (dipisah garis putus-putus seperti sobekan tiket)
            JPanel kanan = new JPanel(new BorderLayout(0, 4)) {
                @Override protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(Tema.GARIS);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                            new float[]{6f, 5f}, 0f));
                    g2.drawLine(0, 6, 0, getHeight() - 6);
                    g2.dispose();
                }
            };
            kanan.setOpaque(false);
            kanan.setBorder(Tema.kosong(14, 18, 12, 16));
            String kodeTiket = kodeTrx + "-" + no;
            kanan.add(new KodeQR(KodeQR.isiTiket(kodeTiket, ev.getArtis(), t.getZona().getNama(), t.getKodeKursi()), 120),
                    BorderLayout.CENTER);
            JLabel lblKode = Tema.label(kodeTiket, Font.PLAIN, 10.5f, Tema.TEKS_ABU);
            lblKode.setHorizontalAlignment(SwingConstants.CENTER);
            kanan.add(lblKode, BorderLayout.SOUTH);

            add(pita, BorderLayout.NORTH);
            add(detail, BorderLayout.CENTER);
            add(kanan, BorderLayout.EAST);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
        }

        private static void tambah(JPanel p, JComponent c) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            p.add(c);
        }
    }

    // ================================================================ gambar kecil
    /** Lingkaran hijau bertanda centang. */
    private static class IkonCentang extends JComponent {
        IkonCentang() { setPreferredSize(new Dimension(46, 46)); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.HIJAU_MUDA);
            g2.fillOval(0, 0, 46, 46);
            g2.setColor(Tema.HIJAU);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawPolyline(new int[]{13, 20, 34}, new int[]{24, 31, 16}, 3);
            g2.dispose();
        }
    }
}
