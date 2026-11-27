package tikethub.gui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tikethub.dao.EventDAO;
import tikethub.dao.TransaksiDAO;
import tikethub.gui.ActionListenerGuard;
import tikethub.gui.Tema;
import tikethub.gui.komponen.PanelBulat;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.util.Format;

/** Laporan pendapatan event (hanya transaksi LUNAS). */
public class LaporanPanel extends JPanel {

    private final TransaksiDAO dao = new TransaksiDAO();
    private final EventDAO eventDAO = new EventDAO();
    private final JComboBox<Object> cbEvent = new JComboBox<>();
    private final DefaultTableModel model = Tema.modelTabel("Event", "Kategori", "Tiket Terjual", "Pendapatan", "Porsi");
    private final JLabel lblPendapatan = Tema.label("-", Font.BOLD, 22, Tema.UNGU_TUA);
    private final JLabel lblTiket = Tema.label("-", Font.BOLD, 22, Tema.TEKS);
    private final JLabel lblRata = Tema.label("-", Font.BOLD, 22, Tema.TEKS);
    private final Map<String, Double> perKategori = new LinkedHashMap<>();
    private final JPanel grafik = new JPanel() {
        @Override protected void paintComponent(Graphics g) { super.paintComponent(g); gambarGrafik((Graphics2D) g); }
    };

    public LaporanPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.LATAR);
        setBorder(Tema.kosong(14, 16, 12, 16));

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        JPanel judul = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        judul.setOpaque(false);
        judul.add(Tema.label("Laporan Pendapatan Event", Font.BOLD, 18, Tema.TEKS));
        judul.add(Box.createHorizontalStrut(20));
        judul.add(Tema.label("Event:", Font.PLAIN, 13, Tema.TEKS_ABU));
        judul.add(cbEvent);
        cbEvent.addActionListener(e -> muat());
        atas.add(judul, BorderLayout.NORTH);

        JPanel kartu = new JPanel(new GridLayout(1, 3, 12, 0));
        kartu.setOpaque(false);
        kartu.add(kartuAngka("Total pendapatan", lblPendapatan));
        kartu.add(kartuAngka("Tiket terjual", lblTiket));
        kartu.add(kartuAngka("Rata-rata harga tiket", lblRata));
        atas.add(kartu, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        JTable tabel = Tema.tabel(model);
        tabel.getColumnModel().getColumn(1).setCellRenderer(Tema.rendererPil());
        tabel.getColumnModel().getColumn(2).setCellRenderer(Tema.rendererTengah());
        tabel.getColumnModel().getColumn(3).setCellRenderer(Tema.rendererRupiah());
        tabel.getColumnModel().getColumn(4).setCellRenderer(Tema.rendererTengah());
        grafik.setBackground(Color.WHITE);
        grafik.setPreferredSize(new Dimension(360, 0));
        grafik.setBorder(BorderFactory.createLineBorder(Tema.GARIS));

        JPanel tengah = new JPanel(new BorderLayout(12, 0));
        tengah.setOpaque(false);
        tengah.add(Tema.gulir(tabel), BorderLayout.CENTER);
        tengah.add(grafik, BorderLayout.EAST);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel kartuAngka(String judul, JLabel nilai) {
        PanelBulat p = new PanelBulat(new GridLayout(2, 1), Tema.LATAR_ABU, Tema.GARIS, 14);
        p.setBorder(Tema.kosong(10, 14, 10, 14));
        p.add(Tema.label(judul, Font.PLAIN, 13, Tema.TEKS_ABU));
        p.add(nilai);
        return p;
    }

    public void refresh() {
        Object lama = cbEvent.getSelectedItem();
        ActionListenerGuard.tanpaEvent(cbEvent, () -> {
            cbEvent.removeAllItems();
            cbEvent.addItem("Semua event");
            try {
                for (EventKonser e : eventDAO.cari("", null)) {
                    cbEvent.addItem(e);
                    if (lama instanceof EventKonser && ((EventKonser) lama).getId() == e.getId()) cbEvent.setSelectedItem(e);
                }
            } catch (SQLException ex) { Tema.error(this, ex); }
        });
        muat();
    }

    private void muat() {
        model.setRowCount(0);
        perKategori.clear();
        for (Kategori k : Kategori.values()) perKategori.put(k.getLabel(), 0.0);
        Object ev = cbEvent.getSelectedItem();
        try {
            List<Object[]> rows = dao.laporanPendapatan(ev instanceof EventKonser ? ((EventKonser) ev).getId() : 0);
            double total = 0;
            int tiket = 0;
            for (Object[] r : rows) {
                total += (Double) r[3];
                tiket += (Integer) r[2];
                perKategori.put((String) r[1], perKategori.get(r[1]) + (Double) r[3]);
            }
            for (Object[] r : rows) {
                double porsi = total == 0 ? 0 : (Double) r[3] * 100 / total;
                model.addRow(new Object[]{r[0], r[1], r[2], r[3], String.format("%.1f%%", porsi)});
            }
            lblPendapatan.setText(Format.rupiah(total));
            lblTiket.setText(Format.angka(tiket));
            lblRata.setText(tiket == 0 ? "-" : Format.rupiah(total / tiket));
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
        grafik.repaint();
    }

    /** Grafik batang sederhana pendapatan per kategori. */
    private void gambarGrafik(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = grafik.getWidth(), h = grafik.getHeight();
        g2.setColor(Tema.TEKS);
        g2.setFont(Tema.font(Font.BOLD, 13));
        g2.drawString("Pendapatan per kategori", 16, 24);

        double maks = 1;
        for (double v : perKategori.values()) maks = Math.max(maks, v);
        int n = perKategori.size(), y = 50, barH = Math.min(46, (h - 70) / Math.max(1, n) - 22);
        int i = 0;
        for (Map.Entry<String, Double> en : perKategori.entrySet()) {
            g2.setColor(Tema.TEKS_ABU);
            g2.setFont(Tema.font(Font.PLAIN, 12));
            g2.drawString(en.getKey() + "  —  " + Format.rupiah(en.getValue()), 16, y);
            int bw = (int) ((w - 32) * en.getValue() / maks);
            g2.setColor(Tema.LATAR_ABU);
            g2.fillRoundRect(16, y + 6, w - 32, barH, 8, 8);
            Kategori k = Kategori.dari(en.getKey());
            g2.setPaint(Tema.tierGradien(k, 16, y + 6, Math.max(bw, 2), barH));   // warna tier
            g2.fillRoundRect(16, y + 6, Math.max(bw, 2), barH, 8, 8);
            i++;
            y += barH + 30;
        }
    }
}
