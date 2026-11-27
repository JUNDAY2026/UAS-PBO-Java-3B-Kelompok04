package tikethub.gui.admin;

import java.awt.*;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import tikethub.dao.EventDAO;
import tikethub.gui.ActionListenerGuard;
import tikethub.gui.Tema;
import tikethub.gui.komponen.Aset;
import tikethub.model.EventKonser;

/**
 * Kelola data event: cari/filter, tambah, update, hapus,
 * plus poster event (pilih gambar, pratinjau, hapus gambar).
 * Gambar disimpan sebagai file assets/poster/{id event}.jpg / .png.
 */
public class KelolaEventPanel extends PanelCrud {

    private final EventDAO dao = new EventDAO();
    private List<EventKonser> data = new ArrayList<>();
    private EventKonser terpilih;

    private final JComboBox<String> cbKota = new JComboBox<>();
    private final JTextField tfArtis = Tema.field(16);
    private final JTextField tfVenue = Tema.field(16);
    private final JTextField tfKota = Tema.field(16);
    private final JTextField tfTanggal = Tema.field(16);
    private final JTextField tfJam = Tema.field(16);
    private final JTextField tfBatasEb = Tema.field(16);

    // ---- poster
    private File posterBaru;                 // gambar yang dipilih tapi belum disimpan
    private boolean hapusPosterNanti;        // tombol "Hapus Gambar" ditekan, dijalankan saat Update
    private final PratinjauPoster pratinjau = new PratinjauPoster();

    public KelolaEventPanel() {
        super("Data Event", "ID", "Artis / Event", "Venue", "Kota", "Tanggal", "Jam", "Batas Early Bird", "Terjual / Kuota", "Poster");
        tabel.getColumnModel().getColumn(0).setMaxWidth(45);

        barFilter.add(Tema.label("  Kota:", java.awt.Font.PLAIN, 13, Tema.TEKS_ABU));
        barFilter.add(cbKota);
        cbKota.addActionListener(e -> muatData());

        JButton tambah = Tema.tombolUtama("Tambah");
        JButton update = Tema.tombolGaris("Update");
        JButton hapus = Tema.tombolBahaya("Hapus");
        JButton bersih = Tema.tombolGaris("Bersihkan");
        tambah.addActionListener(e -> tambah());
        update.addActionListener(e -> update());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> bersihkan());

        pasangForm("Form Event", Tema.form(
                "Artis / Event", tfArtis, "Venue", tfVenue, "Kota", tfKota,
                "Tanggal (yyyy-mm-dd)", tfTanggal, "Jam (HH:mm)", tfJam, "Batas Early Bird", tfBatasEb,
                "Poster", buatIsianPoster()),
                tambah, update, hapus, bersih);
        bersihkan();
    }

    @Override
    public void refresh() {
        Object lama = cbKota.getSelectedItem();
        ActionListenerGuard.tanpaEvent(cbKota, () -> {
            cbKota.removeAllItems();
            cbKota.addItem("Semua Kota");
            try {
                for (String k : dao.daftarKota()) cbKota.addItem(k);
            } catch (SQLException ex) { Tema.error(this, ex); }
            if (lama != null) cbKota.setSelectedItem(lama);
        });
        super.refresh();
    }

    @Override
    protected void muatData() {
        kosongkanTabel();
        try {
            data = dao.cari(tfCari.getText(), (String) cbKota.getSelectedItem());
            for (EventKonser e : data) {
                model.addRow(new Object[]{e.getId(), e.getArtis(), e.getVenue(), e.getKota(), e.getTanggal(),
                        e.getJam(), e.getBatasEarlyBird(), e.getTotalTerjual() + " / " + e.getTotalKuota(),
                        Aset.filePoster(e) != null ? "Gambar" : "Otomatis"});
            }
            lblInfo.setText(data.size() + " event ditemukan");
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    @Override
    protected void isiForm(int baris) {
        terpilih = data.get(baris);
        tfArtis.setText(terpilih.getArtis());
        tfVenue.setText(terpilih.getVenue());
        tfKota.setText(terpilih.getKota());
        tfTanggal.setText(terpilih.getTanggal().toString());
        tfJam.setText(terpilih.getJam().toString());
        tfBatasEb.setText(terpilih.getBatasEarlyBird().toString());
        posterBaru = null;
        hapusPosterNanti = false;
        tampilkanPoster();
    }

    private EventKonser bacaForm() {
        try {
            EventKonser e = new EventKonser();
            e.setArtis(tfArtis.getText());
            e.setVenue(tfVenue.getText());
            e.setKota(tfKota.getText());
            e.setTanggal(LocalDate.parse(tfTanggal.getText().trim()));
            e.setJam(LocalTime.parse(tfJam.getText().trim()));
            e.setBatasEarlyBird(LocalDate.parse(tfBatasEb.getText().trim()));
            return e;
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-mm-dd dan jam HH:mm.");
        }
    }

    private void tambah() {
        try {
            int id = dao.tambah(bacaForm());
            if (posterBaru != null) Aset.simpanPoster(id, posterBaru);
            Tema.info(this, "Event ditambahkan (ID " + id + "). Lanjutkan dengan menambah zona di tab \"Zona & Stok\".");
            bersihkan();
            refresh();
        } catch (Exception ex) { Tema.error(this, ex); }
    }

    private void update() {
        if (terpilih == null) { Tema.info(this, "Pilih event di tabel dulu."); return; }
        try {
            EventKonser e = bacaForm();
            e.setId(terpilih.getId());
            dao.update(e);
            if (posterBaru != null) Aset.simpanPoster(e.getId(), posterBaru);
            else if (hapusPosterNanti) Aset.hapusPoster(e.getId());
            posterBaru = null;
            hapusPosterNanti = false;
            Tema.info(this, "Data event berhasil diperbarui.");
            refresh();
        } catch (Exception ex) { Tema.error(this, ex); }
    }

    private void hapus() {
        if (barisTerpilih() < 0) return;
        if (!Tema.konfirmasi(this, "Hapus event \"" + terpilih.getArtis() + "\"?\n"
                + "Semua zona, transaksi, dan tiket event ini ikut terhapus.")) return;
        try {
            dao.hapus(terpilih.getId());
            Aset.hapusPoster(terpilih.getId());     // poster event ikut dihapus
            bersihkan();
            refresh();
        } catch (SQLException ex) { Tema.error(this, ex); }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        for (JTextField f : new JTextField[]{tfArtis, tfVenue, tfKota}) f.setText("");
        tfTanggal.setText(LocalDate.now().plusMonths(2).toString());
        tfJam.setText("19:00");
        tfBatasEb.setText(LocalDate.now().plusMonths(1).toString());
        posterBaru = null;
        hapusPosterNanti = false;
        tampilkanPoster();
    }

    // =================================================================== poster event
    /** Isian poster di form: pratinjau kecil + tombol Pilih / Hapus. */
    private JComponent buatIsianPoster() {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        pratinjau.setPreferredSize(new Dimension(140, 62));
        pratinjau.setMinimumSize(new Dimension(100, 62));
        p.add(pratinjau, BorderLayout.CENTER);
        JButton pilih = tombolKecil("Pilih", Tema.UNGU);
        JButton hapus = tombolKecil("Reset", Tema.MERAH);
        pilih.setToolTipText("Pilih gambar JPG / PNG dari laptop");
        hapus.setToolTipText("Kembali ke poster otomatis");
        pilih.addActionListener(e -> pilihGambar());
        hapus.addActionListener(e -> hapusGambar());
        JPanel bar = new JPanel(new GridLayout(1, 2, 6, 0));
        bar.setOpaque(false);
        bar.add(pilih);
        bar.add(hapus);
        p.add(bar, BorderLayout.SOUTH);
        p.setMinimumSize(new Dimension(100, 92));
        return p;
    }

    private static JButton tombolKecil(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(Tema.font(Font.BOLD, 11.5f));
        b.setForeground(warna);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(warna, 1, true));
        b.setPreferredSize(new Dimension(60, 26));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Pilih file JPG/PNG dari laptop; disimpan saat tombol Tambah / Update ditekan. */
    private void pilihGambar() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih gambar poster");
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!Aset.gambarDidukung(f.getName())) {
            Tema.info(this, "Pilih file .jpg, .jpeg, atau .png.");
            return;
        }
        try {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(f);
            if (img == null) throw new java.io.IOException("File tidak bisa dibaca sebagai gambar.");
            posterBaru = f;
            hapusPosterNanti = false;
            pratinjau.set(img);
            pratinjau.setToolTipText(f.getName() + " (belum disimpan)");
            Tema.info(this, "Gambar " + f.getName() + " dipilih.\nKlik " + (terpilih == null ? "Tambah" : "Update")
                    + " untuk menyimpan poster.");
        } catch (java.io.IOException ex) {
            Tema.error(this, ex);
        }
    }

    /** Kembali ke poster otomatis; dijalankan saat Update. */
    private void hapusGambar() {
        posterBaru = null;
        if (terpilih == null) { tampilkanPoster(); return; }
        if (Aset.filePosterId(terpilih.getId()) == null) {
            Tema.info(this, Aset.filePoster(terpilih) == null
                    ? "Event ini belum punya gambar; yang tampil poster otomatis."
                    : "Poster event ini berasal dari file " + Aset.filePoster(terpilih).getName()
                      + " di folder assets/poster, bukan unggahan admin.");
            return;
        }
        hapusPosterNanti = true;
        pratinjau.set(Aset.posterOtomatis(terpilih.getArtis(), 480, 360));
        pratinjau.setToolTipText("Gambar akan dihapus saat Update diklik");
        Tema.info(this, "Klik Update untuk menghapus gambar poster event ini.");
    }

    private void tampilkanPoster() {
        if (terpilih == null) {
            pratinjau.set(null);
            pratinjau.setToolTipText("Belum ada gambar");
        } else {
            pratinjau.set(Aset.poster(terpilih));
            File f = Aset.filePoster(terpilih);
            pratinjau.setToolTipText(f == null ? "Poster otomatis (belum ada gambar)" : "assets/poster/" + f.getName());
        }
    }

    /** Kotak pratinjau poster (gambar utuh, tidak terpotong). */
    private static class PratinjauPoster extends JComponent {
        private java.awt.image.BufferedImage img;

        void set(java.awt.image.BufferedImage img) {
            this.img = img;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            if (img == null) {
                g2.setColor(new Color(0xE9E3EF));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.TEKS_ABU);
                g2.setFont(Tema.font(Font.PLAIN, 12));
                String t = "Belum ada gambar";
                g2.drawString(t, (getWidth() - g2.getFontMetrics().stringWidth(t)) / 2, getHeight() / 2 + 4);
            } else {
                Aset.gambarPas(g2, img, 0, 0, getWidth(), getHeight());
            }
            g2.dispose();
        }
    }
}
