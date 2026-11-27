package tikethub.gui.admin;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import tikethub.gui.Tema;
import tikethub.gui.komponen.PanelBulat;

/**
 * Kelas induk ABSTRAK untuk semua halaman kelola data.
 * Menyediakan: judul, kolom pencarian, JTable, panel form di kanan, dan label info.
 * Subclass cukup mengisi muatData() dan isiForm() -> contoh inheritance + abstraction di GUI.
 */
public abstract class PanelCrud extends JPanel {

    protected final DefaultTableModel model;
    protected final JTable tabel;
    protected final JTextField tfCari = Tema.field(22);
    protected final JPanel barFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    protected final JLabel lblInfo = Tema.label(" ", Font.PLAIN, 13, Tema.TEKS_ABU);
    private final JPanel wadahForm = new JPanel(new BorderLayout());
    private final Timer jedaCari;

    protected PanelCrud(String judul, String... kolom) {
        setLayout(new BorderLayout(14, 10));
        setBackground(Tema.LATAR);
        setBorder(Tema.kosong(14, 16, 12, 16));

        model = Tema.modelTabel(kolom);
        tabel = Tema.tabel(model);

        // ---- atas: judul + pencarian
        barFilter.setOpaque(false);
        barFilter.add(Tema.label("Cari:", Font.PLAIN, 13, Tema.TEKS_ABU));
        barFilter.add(tfCari);
        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.setOpaque(false);
        atas.add(Tema.label(judul, Font.BOLD, 18, Tema.TEKS), BorderLayout.NORTH);
        atas.add(barFilter, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        add(Tema.gulir(tabel), BorderLayout.CENTER);
        add(lblInfo, BorderLayout.SOUTH);

        wadahForm.setOpaque(false);
        wadahForm.setPreferredSize(new Dimension(330, 0));
        add(wadahForm, BorderLayout.EAST);

        // pencarian: tekan Enter atau berhenti mengetik 300 ms
        jedaCari = new Timer(300, e -> muatData());
        jedaCari.setRepeats(false);
        tfCari.addActionListener(e -> muatData());
        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { jedaCari.restart(); }
            @Override public void removeUpdate(DocumentEvent e)  { jedaCari.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { jedaCari.restart(); }
        });

        // klik baris -> isi form
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0)
                isiForm(tabel.convertRowIndexToModel(tabel.getSelectedRow()));
        });
    }

    // ============== method abstract yang wajib diisi subclass ==============
    /** READ: ambil data dari database (sesuai filter) lalu isi tabel. */
    protected abstract void muatData();

    /** Salin data baris terpilih ke form untuk di-update. */
    protected abstract void isiForm(int barisModel);

    // ============== helper untuk subclass ==============
    public void refresh() { muatData(); }

    /** Pasang form di sisi kanan; dipanggil di akhir konstruktor subclass. */
    protected void pasangForm(String judulForm, JComponent form, JComponent... tombol) {
        PanelBulat kartu = new PanelBulat(new BorderLayout(0, 10), Tema.LATAR_ABU, Tema.GARIS, 14);
        kartu.setBorder(Tema.kosong(14, 14, 14, 14));
        kartu.add(Tema.label(judulForm, Font.BOLD, 15, Tema.TEKS), BorderLayout.NORTH);
        kartu.add(form, BorderLayout.CENTER);
        JPanel bar = new JPanel(new GridLayout(0, 2, 8, 8));
        bar.setOpaque(false);
        for (JComponent t : tombol) bar.add(t);
        kartu.add(bar, BorderLayout.SOUTH);
        wadahForm.add(kartu, BorderLayout.NORTH);
    }

    /** Kartu tambahan di bawah form (misalnya poster event). */
    protected void pasangDiBawahForm(JComponent c) {
        JPanel bungkus = new JPanel(new BorderLayout());
        bungkus.setOpaque(false);
        bungkus.setBorder(Tema.kosong(10, 0, 0, 0));
        bungkus.add(c, BorderLayout.NORTH);
        wadahForm.add(bungkus, BorderLayout.CENTER);
    }

    /** Index baris (di model) yang dipilih, atau -1 + pesan bila belum memilih. */
    protected int barisTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            Tema.info(this, "Pilih salah satu baris di tabel terlebih dahulu.");
            return -1;
        }
        return tabel.convertRowIndexToModel(r);
    }

    protected void kosongkanTabel() {
        tabel.clearSelection();
        model.setRowCount(0);
    }
}
