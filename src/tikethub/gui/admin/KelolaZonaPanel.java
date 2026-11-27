package tikethub.gui.admin;

import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import tikethub.dao.EventDAO;
import tikethub.dao.ZonaDAO;
import tikethub.gui.ActionListenerGuard;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.model.Kategori;
import tikethub.model.TiketFactory;
import tikethub.model.Zona;
import tikethub.service.StokManager;
import tikethub.util.Format;

/** Manajemen stok tiket per zona & kategori untuk satu event. */
public class KelolaZonaPanel extends PanelCrud {

    private final EventDAO eventDAO = new EventDAO();
    private final ZonaDAO dao = new ZonaDAO();
    private final StokManager stokManager = new StokManager();
    private List<Zona> data = new ArrayList<>();
    private Zona terpilih;

    private final JComboBox<EventKonser> cbEvent = new JComboBox<>();
    private final JComboBox<Object> cbFilterKategori = new JComboBox<>();
    private final JTextField tfNama = Tema.field(16);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>(Kategori.values());
    private final JTextField tfHarga = Tema.field(16);
    private final JTextField tfKuota = Tema.field(16);
    private final JTextField tfKeterangan = Tema.field(16);

    public KelolaZonaPanel() {
        super("Zona & Stok Tiket", "ID", "Zona", "Kategori", "Harga Dasar", "Harga Jual", "Kuota", "Terjual", "Sisa", "Keterangan");
        tabel.getColumnModel().getColumn(0).setMaxWidth(45);
        tabel.getColumnModel().getColumn(2).setCellRenderer(Tema.rendererPil());   // VIP emas, Festival perak
        tabel.getColumnModel().getColumn(3).setCellRenderer(Tema.rendererRupiah());
        tabel.getColumnModel().getColumn(4).setCellRenderer(Tema.rendererRupiah());
        for (int i = 5; i <= 7; i++) tabel.getColumnModel().getColumn(i).setCellRenderer(Tema.rendererTengah());

        cbFilterKategori.addItem("Semua kategori");
        for (Kategori k : Kategori.values()) cbFilterKategori.addItem(k);
        barFilter.add(cbEvent, 0);
        barFilter.add(Tema.label("Event:", Font.PLAIN, 13, Tema.TEKS_ABU), 0);
        barFilter.add(cbFilterKategori);
        cbEvent.addActionListener(e -> { bersihkan(); muatData(); });
        cbFilterKategori.addActionListener(e -> muatData());

        JButton tambah = Tema.tombolUtama("Tambah");
        JButton update = Tema.tombolGaris("Update");
        JButton hapus = Tema.tombolBahaya("Hapus");
        JButton bersih = Tema.tombolGaris("Bersihkan");
        tambah.addActionListener(e -> tambah());
        update.addActionListener(e -> update());
        hapus.addActionListener(e -> hapus());
        bersih.addActionListener(e -> bersihkan());

        JLabel catatan = Tema.label("<html>Harga jual dihitung otomatis oleh kelas tiket:<br>"
                + "VIP +10% layanan · Festival +Rp10.000 · Early Bird diskon 25%</html>", Font.PLAIN, 11.5f, Tema.TEKS_ABU);
        JPanel form = Tema.form("Nama zona", tfNama, "Kategori", cbKategori, "Harga dasar", tfHarga,
                "Kuota", tfKuota, "Keterangan", tfKeterangan, "", catatan);
        pasangForm("Form Zona", form, tambah, update, hapus, bersih);
    }

    @Override
    public void refresh() {
        Object lama = cbEvent.getSelectedItem();
        ActionListenerGuard.tanpaEvent(cbEvent, () -> {
            cbEvent.removeAllItems();
            try {
                for (EventKonser e : eventDAO.cari("", null)) {
                    cbEvent.addItem(e);
                    if (lama instanceof EventKonser && ((EventKonser) lama).getId() == e.getId()) cbEvent.setSelectedItem(e);
                }
            } catch (SQLException ex) { Tema.error(this, ex); }
        });
        super.refresh();
    }

    private EventKonser eventTerpilih() {
        return (EventKonser) cbEvent.getSelectedItem();
    }

    @Override
    protected void muatData() {
        kosongkanTabel();
        EventKonser ev = eventTerpilih();
        if (ev == null) { lblInfo.setText("Belum ada event."); return; }
        try {
            List<Zona> semua = dao.getByEvent(ev.getId());
            stokManager.muat(semua);              // hitung stok per kategori ke HashMap
            data = new ArrayList<>();
            String kunci = tfCari.getText().trim().toLowerCase();
            Object fk = cbFilterKategori.getSelectedItem();
            for (Zona z : semua) {
                if (!kunci.isEmpty() && !z.getNama().toLowerCase().contains(kunci)
                        && !z.getKeterangan().toLowerCase().contains(kunci)) continue;
                if (fk instanceof Kategori && z.getKategori() != fk) continue;
                data.add(z);
                model.addRow(new Object[]{z.getId(), z.getNama(), z.getKategori().getLabel(), z.getHargaDasar(),
                        TiketFactory.buat(ev, z).hitungHarga(),           // polymorphism
                        z.getKuota(), z.getTerjual(), z.getSisa(), z.getKeterangan()});
            }
            StringBuilder sb = new StringBuilder("Sisa stok per kategori →  ");
            for (Map.Entry<String, Integer> en : stokManager.getStokPerKategori().entrySet())
                sb.append(en.getKey()).append(": ").append(Format.angka(en.getValue()))
                  .append(" / ").append(Format.angka(stokManager.getKuota(en.getKey()))).append("     ");
            lblInfo.setText(sb.toString());
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    @Override
    protected void isiForm(int baris) {
        terpilih = data.get(baris);
        tfNama.setText(terpilih.getNama());
        cbKategori.setSelectedItem(terpilih.getKategori());
        tfHarga.setText(Format.angka(terpilih.getHargaDasar()));
        tfKuota.setText(String.valueOf(terpilih.getKuota()));
        tfKeterangan.setText(terpilih.getKeterangan());
    }

    private Zona bacaForm() {
        Zona z = new Zona();
        z.setEventId(eventTerpilih().getId());
        z.setNama(tfNama.getText());
        z.setKategori((Kategori) cbKategori.getSelectedItem());
        z.setHargaDasar(Format.parseRupiah(tfHarga.getText()));
        try {
            z.setKuota(Integer.parseInt(tfKuota.getText().trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Kuota harus berupa angka.");
        }
        z.setKeterangan(tfKeterangan.getText().trim());
        return z;
    }

    private void tambah() {
        if (eventTerpilih() == null) return;
        try {
            dao.tambah(bacaForm());
            bersihkan();
            muatData();
        } catch (Exception ex) { Tema.error(this, ex); }
    }

    private void update() {
        if (terpilih == null) { Tema.info(this, "Pilih zona di tabel dulu."); return; }
        try {
            Zona z = bacaForm();
            z.setId(terpilih.getId());
            z.setTerjual(terpilih.getTerjual());
            if (z.getKategori() != terpilih.getKategori() && terpilih.getTerjual() > 0)
                throw new IllegalArgumentException("Kategori tidak bisa diubah karena zona ini sudah punya tiket terjual.");
            dao.update(z);
            Tema.info(this, "Zona berhasil diperbarui.");
            muatData();
        } catch (Exception ex) { Tema.error(this, ex); }
    }

    private void hapus() {
        if (barisTerpilih() < 0) return;
        if (!Tema.konfirmasi(this, "Hapus zona \"" + terpilih.getNama() + "\"?")) return;
        try {
            dao.hapus(terpilih);
            bersihkan();
            muatData();
        } catch (SQLException ex) { Tema.error(this, ex); }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        tfNama.setText("");
        tfHarga.setText("");
        tfKuota.setText("");
        tfKeterangan.setText("");
        cbKategori.setSelectedIndex(0);
    }
}
