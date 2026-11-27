package tikethub.gui.admin;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import tikethub.dao.EventDAO;
import tikethub.dao.TransaksiDAO;
import tikethub.gui.ActionListenerGuard;
import tikethub.gui.Tema;
import tikethub.model.EventKonser;
import tikethub.model.Transaksi;
import tikethub.util.Format;

/** Riwayat transaksi (ArrayList<Transaksi>) + batalkan (update status) & hapus. */
public class TransaksiPanel extends PanelCrud {

    private final TransaksiDAO dao = new TransaksiDAO();
    private final EventDAO eventDAO = new EventDAO();
    private ArrayList<Transaksi> riwayat = new ArrayList<>();      // ArrayList<Transaksi>

    private final JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Semua status", Transaksi.LUNAS, Transaksi.DIBATALKAN});
    private final JComboBox<Object> cbEvent = new JComboBox<>();
    private final JTextArea taDetail = new JTextArea(14, 24);

    public TransaksiPanel() {
        super("Riwayat Transaksi", "Kode", "Waktu", "Pembeli", "Event", "Zona [Kursi]", "Jml", "Total", "Status");
        tabel.getColumnModel().getColumn(5).setMaxWidth(80);
        tabel.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererTengah());
        int[] lebar = {165, 125, 115, 135, 125, 62, 115, 105};
        for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        tabel.getColumnModel().getColumn(5).setMinWidth(62);
        tabel.getColumnModel().getColumn(6).setCellRenderer(Tema.rendererRupiah());
        tabel.getColumnModel().getColumn(7).setCellRenderer(Tema.rendererPil());   // pil LUNAS / DIBATALKAN

        barFilter.add(Tema.label("  Status:", Font.PLAIN, 13, Tema.TEKS_ABU));
        barFilter.add(cbStatus);
        barFilter.add(Tema.label("  Event:", Font.PLAIN, 13, Tema.TEKS_ABU));
        barFilter.add(cbEvent);
        cbStatus.addActionListener(e -> muatData());
        cbEvent.addActionListener(e -> muatData());

        taDetail.setEditable(false);
        taDetail.setLineWrap(true);
        taDetail.setWrapStyleWord(true);
        taDetail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        taDetail.setText("Pilih transaksi di tabel untuk melihat detail tiket.");

        JButton batalkan = Tema.tombolGaris("Batalkan");
        JButton hapus = Tema.tombolBahaya("Hapus");
        batalkan.addActionListener(e -> batalkan());
        hapus.addActionListener(e -> hapus());
        pasangForm("Detail Transaksi", Tema.gulir(taDetail), batalkan, hapus);
    }

    @Override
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
        super.refresh();
    }

    @Override
    protected void muatData() {
        kosongkanTabel();
        Object ev = cbEvent.getSelectedItem();
        try {
            riwayat = dao.cari(tfCari.getText(), (String) cbStatus.getSelectedItem(),
                    ev instanceof EventKonser ? ((EventKonser) ev).getId() : 0);
            double pendapatan = 0;
            int lunas = 0;
            for (Transaksi t : riwayat) {
                model.addRow(new Object[]{t.getKode(), Format.waktu(t.getWaktu()), t.getPembeli().getNama(),
                        t.getEvent().getArtis(), t.getRingkasanZona(), t.getJumlahTiket(), t.getTotal(), t.getStatus()});
                if (t.isLunas()) { pendapatan += t.getTotal(); lunas++; }
            }
            lblInfo.setText(riwayat.size() + " transaksi  •  " + lunas + " lunas  •  Pendapatan: " + Format.rupiah(pendapatan));
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    @Override
    protected void isiForm(int baris) {
        Transaksi t = riwayat.get(baris);
        StringBuilder sb = new StringBuilder();
        sb.append(t.getKode()).append("  [").append(t.getStatus()).append("]\n");
        sb.append(t.getPembeli().getNama()).append('\n')
          .append(t.getPembeli().getEmail()).append(" / ").append(t.getPembeli().getNoHp()).append("\n\n");
        try {
            List<Object[]> tiket = dao.getDetailTiket(t.getId());
            int no = 1;
            for (Object[] d : tiket) {
                sb.append(no++).append(". ").append(d[0]).append(" (").append(d[1]).append(")");
                if (!"-".equals(d[2])) sb.append(" kursi ").append(d[2]);
                sb.append("\n   ").append(Format.rupiah((Double) d[3])).append('\n');
            }
        } catch (SQLException ex) {
            sb.append("Gagal memuat detail: ").append(ex.getMessage());
        }
        sb.append("\nTOTAL: ").append(Format.rupiah(t.getTotal()));
        taDetail.setText(sb.toString());
        taDetail.setCaretPosition(0);
    }

    /** UPDATE: ubah status jadi DIBATALKAN, stok & kursi dikembalikan. */
    private void batalkan() {
        int b = barisTerpilih();
        if (b < 0) return;
        Transaksi t = riwayat.get(b);
        if (!t.isLunas()) { Tema.info(this, "Transaksi ini sudah dibatalkan."); return; }
        if (!Tema.konfirmasi(this, "Batalkan transaksi " + t.getKode() + "?\nStok tiket & kursi akan dikembalikan.")) return;
        try {
            dao.batalkan(t.getId());
            muatData();
        } catch (SQLException ex) { Tema.error(this, ex); }
    }

    /** DELETE transaksi beserta tiketnya. */
    private void hapus() {
        int b = barisTerpilih();
        if (b < 0) return;
        Transaksi t = riwayat.get(b);
        if (!Tema.konfirmasi(this, "Hapus permanen transaksi " + t.getKode() + "?"
                + (t.isLunas() ? "\nStatusnya masih LUNAS, stok akan dikembalikan." : ""))) return;
        try {
            dao.hapus(t);
            taDetail.setText("");
            muatData();
        } catch (SQLException ex) { Tema.error(this, ex); }
    }
}
