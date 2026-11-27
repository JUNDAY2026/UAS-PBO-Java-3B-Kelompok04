package tikethub.gui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import tikethub.dao.PembeliDAO;
import tikethub.gui.Tema;
import tikethub.model.Pembeli;

/** Data pembeli: cari, update, hapus. */
public class PembeliPanel extends PanelCrud {

    private final PembeliDAO dao = new PembeliDAO();
    private List<Object[]> data = new ArrayList<>();
    private int idTerpilih = -1;

    private final JTextField tfNama = Tema.field(16);
    private final JTextField tfEmail = Tema.field(16);
    private final JTextField tfHp = Tema.field(16);

    public PembeliPanel() {
        super("Data Pembeli", "ID", "Nama", "Email", "No. HP", "Jumlah Transaksi");
        tabel.getColumnModel().getColumn(0).setMaxWidth(45);

        JButton update = Tema.tombolUtama("Update");
        JButton hapus = Tema.tombolBahaya("Hapus");
        update.addActionListener(e -> update());
        hapus.addActionListener(e -> hapus());
        pasangForm("Form Pembeli", Tema.form("Nama", tfNama, "Email", tfEmail, "No. HP", tfHp), update, hapus);
    }

    @Override
    protected void muatData() {
        kosongkanTabel();
        try {
            data = dao.cari(tfCari.getText());
            for (Object[] row : data) model.addRow(row);
            lblInfo.setText(data.size() + " pembeli. Pembeli baru otomatis tercatat saat checkout.");
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    @Override
    protected void isiForm(int baris) {
        Object[] row = data.get(baris);
        idTerpilih = (Integer) row[0];
        tfNama.setText((String) row[1]);
        tfEmail.setText((String) row[2]);
        tfHp.setText((String) row[3]);
    }

    private void update() {
        if (idTerpilih < 0) { Tema.info(this, "Pilih pembeli di tabel dulu."); return; }
        try {
            dao.update(new Pembeli(idTerpilih, tfNama.getText(), tfEmail.getText().trim(), tfHp.getText().trim()));
            Tema.info(this, "Data pembeli diperbarui.");
            muatData();
        } catch (Exception ex) { Tema.error(this, ex); }
    }

    private void hapus() {
        int b = barisTerpilih();
        if (b < 0) return;
        if (!Tema.konfirmasi(this, "Hapus pembeli \"" + data.get(b)[1] + "\"?")) return;
        try {
            dao.hapus((Integer) data.get(b)[0]);
            idTerpilih = -1;
            tfNama.setText(""); tfEmail.setText(""); tfHp.setText("");
            muatData();
        } catch (SQLException ex) { Tema.error(this, ex); }
    }
}
