package tikethub.gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import tikethub.dao.EventDAO;
import tikethub.dao.ZonaDAO;
import tikethub.gui.komponen.KartuEvent;
import tikethub.gui.komponen.KartuEventBaris;
import tikethub.gui.komponen.LatarKonser;
import tikethub.gui.komponen.WrapLayout;
import tikethub.model.EventKonser;
import tikethub.model.Tiket;
import tikethub.model.TiketFactory;
import tikethub.model.Zona;

/**
 * Halaman utama: judul, filter kota, tombol tampilan grid/daftar,
 * lalu kartu event berposter. Latar ungu dengan ornamen konser (LatarKonser).
 */
public class BerandaPanel extends LatarKonser {

    private final MainFrame frame;
    private final EventDAO eventDAO = new EventDAO();
    private final ZonaDAO zonaDAO = new ZonaDAO();

    private String kataKunci = "";
    private boolean modeGrid = true;
    private final JComboBox<String> cbKota = new JComboBox<>();
    private final JPanel daftar = new JPanel();
    private final JLabel lblJumlah = Tema.label("", Font.BOLD, 14, Tema.TEKS);
    private final IkonTampilan ikonGrid = new IkonTampilan(true);
    private final IkonTampilan ikonList = new IkonTampilan(false);

    public BerandaPanel(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;

        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(Tema.kosong(26, 70, 10, 70));

        // ---------- judul
        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        JLabel judul = Tema.label("TIKET KONSER DAN EVENT", Font.BOLD, 40, Color.BLACK);
        JLabel sub = Tema.label("pilih event, tentukan zona di denah venue, lalu amankan kursimu.", Font.PLAIN, 16, new Color(0x1A1022));
        judul.setAlignmentX(CENTER_ALIGNMENT);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        atas.add(judul);
        atas.add(Box.createVerticalStrut(4));
        atas.add(sub);
        atas.add(Box.createVerticalStrut(16));

        // ---------- baris filter: kota + jumlah (kiri), grid/list (kanan), garis hitam di bawah
        JPanel baris = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Color.BLACK);
                g.fillRect(0, getHeight() - 3, getWidth(), 3);
            }
        };
        baris.setOpaque(false);
        baris.setBorder(Tema.kosong(0, 0, 8, 0));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(Tema.label("Kota:", Font.BOLD, 14, Tema.TEKS));
        cbKota.setFont(Tema.font(Font.PLAIN, 13));
        cbKota.addActionListener(e -> muat());
        kiri.add(cbKota);
        kiri.add(Box.createHorizontalStrut(10));
        kiri.add(lblJumlah);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(ikonGrid);
        kanan.add(ikonList);
        ikonGrid.addMouseListener(klik(() -> gantiMode(true)));
        ikonList.addMouseListener(klik(() -> gantiMode(false)));
        baris.add(kiri, BorderLayout.WEST);
        baris.add(kanan, BorderLayout.EAST);
        baris.setAlignmentX(CENTER_ALIGNMENT);
        atas.add(baris);
        isi.add(atas, BorderLayout.NORTH);

        // ---------- kartu event
        daftar.setOpaque(false);
        daftar.setBorder(Tema.kosong(18, 0, 30, 0));
        JScrollPane sp = new JScrollPane(daftar);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);   // latar transparan tidak "berbekas" saat digulir
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(22);
        isi.add(sp, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);
        gantiMode(true);
    }

    /** Dipanggil dari kolom cari di bar atas. */
    public void setKataKunci(String kata) {
        this.kataKunci = kata == null ? "" : kata.trim();
    }

    /** Dipanggil saat halaman dibuka: isi ulang daftar kota lalu muat event. */
    public void refresh() {
        Object kotaLama = cbKota.getSelectedItem();
        ActionListenerGuard.tanpaEvent(cbKota, () -> {
            cbKota.removeAllItems();
            cbKota.addItem("Semua Kota");
            try {
                for (String k : eventDAO.daftarKota()) cbKota.addItem(k);
            } catch (SQLException ex) {
                Tema.error(this, ex);
            }
            if (kotaLama != null) cbKota.setSelectedItem(kotaLama);
        });
        muat();
    }

    private void gantiMode(boolean grid) {
        modeGrid = grid;
        ikonGrid.setAktif(grid);
        ikonList.setAktif(!grid);
        if (grid) daftar.setLayout(new WrapLayout(FlowLayout.CENTER, 26, 26));
        else daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        muat();
    }

    /** READ + filter event dari database, lalu tampilkan sebagai kartu. */
    private void muat() {
        daftar.removeAll();
        try {
            List<EventKonser> events = eventDAO.cari(kataKunci, (String) cbKota.getSelectedItem());
            lblJumlah.setText(events.size() + " event" + (kataKunci.isEmpty() ? "" : "  •  cari \"" + kataKunci + "\""));
            for (EventKonser e : events) {
                double mulai = hargaTermurah(e);
                if (modeGrid) {
                    daftar.add(new KartuEvent(e, mulai, ev -> frame.bukaDetail(e)));
                } else {
                    daftar.add(new KartuEventBaris(e, mulai, ev -> frame.bukaDetail(e)));
                    daftar.add(Box.createVerticalStrut(14));
                }
            }
            if (events.isEmpty())
                daftar.add(Tema.label("Tidak ada event yang cocok.", Font.BOLD, 16, Tema.TEKS));
        } catch (SQLException ex) {
            lblJumlah.setText("Gagal memuat data");
            Tema.error(this, ex);
        }
        daftar.revalidate();
        repaint();
    }

    /** Harga termurah dari zona yang masih bisa dibeli (polymorphism hitungHarga()). */
    private double hargaTermurah(EventKonser e) {
        double min = 0;
        try {
            for (Zona z : zonaDAO.getByEvent(e.getId())) {
                Tiket t = TiketFactory.buat(e, z);
                if (z.isHabis() || !t.bisaDibeli()) continue;
                double h = t.hitungHarga();
                if (min == 0 || h < min) min = h;
            }
        } catch (SQLException ignored) { }
        return min;
    }

    private static MouseAdapter klik(Runnable aksi) {
        return new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { aksi.run(); }
        };
    }

    /** Ikon tampilan grid (kotak-kotak) atau daftar (garis), seperti desain. */
    private static class IkonTampilan extends JComponent {
        private final boolean grid;
        private boolean aktif;

        IkonTampilan(boolean grid) {
            this.grid = grid;
            setPreferredSize(new Dimension(36, 32));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(grid ? "Tampilan grid" : "Tampilan daftar");
        }

        void setAktif(boolean a) { aktif = a; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(Tema.UNGU);
                g2.fillRoundRect(0, 0, 34, 31, 8, 8);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, 32, 29, 8, 8);
            }
            g2.setColor(aktif ? Color.WHITE : Color.BLACK);
            if (grid) {
                g2.fillRoundRect(7, 6, 9, 9, 3, 3);
                g2.fillRoundRect(18, 6, 9, 9, 3, 3);
                g2.fillRoundRect(7, 17, 9, 9, 3, 3);
                g2.fillRoundRect(18, 17, 9, 9, 3, 3);
            } else {
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int y = 8; y <= 24; y += 8) g2.drawLine(6, y, 28, y);
            }
            g2.dispose();
        }
    }
}
