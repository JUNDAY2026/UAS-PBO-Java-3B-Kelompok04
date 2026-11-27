package tikethub.gui;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import tikethub.dao.EventDAO;
import tikethub.dao.ZonaDAO;
import tikethub.gui.komponen.KartuZona;
import tikethub.gui.komponen.PanelBulat;
import tikethub.gui.komponen.PetaVenuePanel;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Transaksi;
import tikethub.model.Zona;
import tikethub.service.StokManager;
import tikethub.service.TiketService;
import tikethub.util.Format;

/** Halaman detail event: denah venue (kiri) + daftar tiket per zona (kanan). */
public class DetailEventPanel extends JPanel {

    private final MainFrame frame;
    private final EventDAO eventDAO = new EventDAO();
    private final ZonaDAO zonaDAO = new ZonaDAO();
    private final TiketService tiketService = new TiketService();
    private final StokManager stokManager = new StokManager();     // HashMap stok per kategori

    private EventKonser event;
    private List<Zona> daftarZona = new ArrayList<>();
    private Zona zonaTerpilih;

    private final JLabel lblArtis = Tema.label("", Font.BOLD, 26, Color.BLACK);
    /** Poster kecil event di header. */
    private final JComponent posterHeader = new JComponent() {
        { setPreferredSize(new Dimension(150, 96)); }
        @Override protected void paintComponent(Graphics g) {
            if (event == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
            tikethub.gui.komponen.Aset.gambarPas(g2, tikethub.gui.komponen.Aset.poster(event), 0, 0, getWidth(), getHeight());
            g2.setClip(null);
            g2.setColor(Tema.UNGU_GARIS);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
        }
    };
    private final JLabel lblWaktu = Tema.label("", Font.BOLD, 14, new Color(0x1A1022));
    private final JLabel lblVenue = Tema.label("", Font.PLAIN, 14, new Color(0x1A1022));
    private final JPanel bannerHampirHabis = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
    private final JPanel panelStok = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final PetaVenuePanel peta = new PetaVenuePanel();
    private final JComboBox<String> cbJumlah = new JComboBox<>();
    private final JComboBox<Object> cbKategori = new JComboBox<>();
    private final JPanel daftarListing = new JPanel();
    private final JLabel lblJumlahListing = Tema.label("", Font.BOLD, 14, Tema.TEKS);
    private final TombolBulat btnSemuaZona = Tema.tombolGaris("Tampilkan semua zona");

    public DetailEventPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);

        add(buatHeader(), BorderLayout.NORTH);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(Tema.LATAR_ABU);
        kiri.setBorder(Tema.kosong(8, 12, 8, 8));
        kiri.add(peta, BorderLayout.CENTER);
        peta.setPendengar(this::zonaDiklikDiPeta);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kiri, buatPanelKanan());
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setDividerSize(4);
        add(split, BorderLayout.CENTER);
    }

    // ================================================================= layout
    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.LATAR);

        JPanel atas = new tikethub.gui.komponen.LatarKonser(new BorderLayout(14, 0));   // latar ungu bertema konser
        atas.setBorder(Tema.kosong(14, 18, 14, 18));
        TombolBulat kembali = Tema.tombolGaris("← Kembali");
        kembali.addActionListener(e -> frame.bukaBeranda());
        JPanel teks = new JPanel(new GridLayout(3, 1));
        teks.setOpaque(false);
        teks.add(lblArtis);
        teks.add(lblWaktu);
        teks.add(lblVenue);
        JPanel kiriAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        kiriAtas.setOpaque(false);
        kiriAtas.add(kembali);
        kiriAtas.add(posterHeader);
        kiriAtas.add(teks);
        atas.add(kiriAtas, BorderLayout.WEST);

        bannerHampirHabis.setBackground(Tema.MERAH_MUDA);
        bannerHampirHabis.add(Tema.label("⚠  Hampir habis — tiket event ini tinggal sedikit", Font.BOLD, 13, Tema.MERAH));

        panelStok.setBackground(Tema.LATAR);
        panelStok.setBorder(Tema.kosong(8, 18, 8, 18));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(bannerHampirHabis, BorderLayout.NORTH);
        bawah.add(panelStok, BorderLayout.CENTER);
        bawah.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, Tema.GARIS));

        header.add(atas, BorderLayout.NORTH);
        header.add(bawah, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatPanelKanan() {
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(Tema.LATAR);
        kanan.setPreferredSize(new Dimension(430, 0));

        for (int i = 1; i <= TiketService.MAKS_PER_TRANSAKSI; i++) cbJumlah.addItem(i + " tiket");
        cbKategori.addItem("Semua kategori");
        for (Kategori k : Kategori.values()) cbKategori.addItem(k);
        cbJumlah.addActionListener(e -> tampilkanListing());
        cbKategori.addActionListener(e -> { zonaTerpilih = null; peta.setTerpilih(null); tampilkanListing(); });
        btnSemuaZona.addActionListener(e -> { zonaTerpilih = null; peta.setTerpilih(null); tampilkanListing(); });

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filter.setOpaque(false);
        filter.add(cbKategori);
        filter.add(cbJumlah);

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setBackground(Tema.LATAR);
        atas.setBorder(Tema.kosong(12, 14, 8, 14));
        atas.add(filter, BorderLayout.NORTH);
        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.add(lblJumlahListing, BorderLayout.WEST);
        baris.add(btnSemuaZona, BorderLayout.EAST);
        atas.add(baris, BorderLayout.SOUTH);

        daftarListing.setLayout(new BoxLayout(daftarListing, BoxLayout.Y_AXIS));
        daftarListing.setBackground(Tema.LATAR);
        daftarListing.setBorder(Tema.kosong(0, 14, 14, 14));
        JScrollPane sp = new JScrollPane(daftarListing);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(18);

        kanan.add(atas, BorderLayout.NORTH);
        kanan.add(sp, BorderLayout.CENTER);
        return kanan;
    }

    // ================================================================= data
    public void tampilkan(EventKonser e) {
        this.zonaTerpilih = null;
        try {
            this.event = eventDAO.getById(e.getId());
            if (event == null) throw new SQLException("Event sudah dihapus.");
            this.daftarZona = zonaDAO.getByEvent(event.getId());
        } catch (SQLException ex) {
            Tema.error(this, ex);
            frame.bukaBeranda();
            return;
        }
        stokManager.muat(daftarZona);

        lblArtis.setText(event.getArtis().toUpperCase());
        posterHeader.repaint();
        lblWaktu.setText(Format.tanggalPanjang(event.getTanggal()) + "  •  " + event.getJam() + " WIB");
        lblVenue.setText(event.getVenue() + ", " + event.getKota() + ", Indonesia");
        bannerHampirHabis.setVisible(event.isHampirHabis());

        // chip stok per kategori diambil dari HashMap di StokManager
        panelStok.removeAll();
        panelStok.add(Tema.label("Sisa tiket:", Font.BOLD, 13, Tema.TEKS));
        for (Map.Entry<String, Integer> en : stokManager.getStokPerKategori().entrySet()) {
            if (stokManager.getKuota(en.getKey()) == 0) continue;
            boolean sedikit = en.getValue() <= stokManager.getKuota(en.getKey()) * 0.15;
            Kategori k = Kategori.dari(en.getKey());     // chip berwarna tier
            panelStok.add(Tema.badge(tikethub.gui.komponen.LabelTier.namaTier(k) + ": " + Format.angka(en.getValue()),
                    sedikit ? Tema.MERAH_MUDA : Tema.tierMuda(k), sedikit ? Tema.MERAH : Tema.tierTua(k)));
        }
        if (!event.isEarlyBirdBerlaku())
            panelStok.add(Tema.label("   (Periode early bird berakhir " + Format.tanggalPendek(event.getBatasEarlyBird()) + ")",
                    Font.PLAIN, 12, Tema.TEKS_ABU));
        panelStok.revalidate();
        panelStok.repaint();

        peta.setData(event, daftarZona);
        tampilkanListing();
    }

    private void zonaDiklikDiPeta(Zona z) {
        zonaTerpilih = z;
        tampilkanListing();
    }

    private int jumlahDipilih() {
        return cbJumlah.getSelectedIndex() + 1;
    }

    /** Isi panel kanan sesuai filter kategori, jumlah tiket, dan zona yang diklik. */
    private void tampilkanListing() {
        if (event == null) return;
        daftarListing.removeAll();
        int jumlah = jumlahDipilih();
        Object filterKategori = cbKategori.getSelectedItem();
        int n = 0;
        for (Zona z : daftarZona) {
            if (zonaTerpilih != null && z.getId() != zonaTerpilih.getId()) continue;
            if (filterKategori instanceof Kategori && z.getKategori() != filterKategori) continue;
            if (zonaTerpilih == null && z.getSisa() < jumlah && !z.isHabis()) continue;  // stok kurang dari jumlah diminta
            daftarListing.add(new KartuZona(event, z, z == zonaTerpilih, e -> beli(z)));
            daftarListing.add(Box.createVerticalStrut(10));
            n++;
        }
        lblJumlahListing.setText(zonaTerpilih != null ? "Zona " + zonaTerpilih.getNama() : n + " pilihan zona");
        btnSemuaZona.setVisible(zonaTerpilih != null);
        if (n == 0) daftarListing.add(Tema.label("Tidak ada tiket yang cocok dengan filter.", Font.PLAIN, 13, Tema.TEKS_ABU));
        daftarListing.revalidate();
        daftarListing.repaint();
    }

    // ================================================================= alur beli
    /** ActionListener tombol "Pilih": pilih kursi (VIP) -> checkout -> e-tiket. */
    private void beli(Zona zona) {
        int jumlah = jumlahDipilih();
        if (zona.getSisa() < jumlah) {
            Tema.info(this, "Stok " + zona.getNama() + " tinggal " + zona.getSisa() + " tiket.");
            return;
        }
        try {
            Set<String> kursi = null;
            Tiket contoh = TiketFactory.buat(event, zona);
            if (contoh.butuhKursi()) {       // polymorphism: hanya TiketVIP yang true
                Set<String> terisi = zonaDAO.getKursiTerisi(zona.getId());
                PilihKursiDialog dlg = new PilihKursiDialog(frame, zona, jumlah, terisi);
                dlg.setVisible(true);
                kursi = dlg.getHasil();
                if (kursi == null) return;   // dibatalkan
            }
            ArrayList<Tiket> keranjang = tiketService.buatKeranjang(event, zona, jumlah, kursi);

            CheckoutDialog checkout = new CheckoutDialog(frame, event, zona, keranjang, tiketService);
            checkout.setVisible(true);
            Transaksi trx = checkout.getHasil();
            if (trx != null) {
                new ETiketDialog(frame, trx).setVisible(true);
            }
        } catch (Exception ex) {
            Tema.error(this, ex);
        }
        tampilkan(event);     // muat ulang stok & kursi terbaru
    }
}
