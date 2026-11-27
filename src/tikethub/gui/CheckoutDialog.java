package tikethub.gui;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tikethub.gui.komponen.PanelBulat;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.EventKonser;
import tikethub.model.Pembeli;
import tikethub.model.Tiket;
import tikethub.model.Transaksi;
import tikethub.model.Zona;
import tikethub.service.TiketService;
import tikethub.util.Format;

/** Ringkasan keranjang (JTable dari ArrayList<Tiket>) + form data pembeli. */
public class CheckoutDialog extends JDialog {

    private final JTextField tfNama = Tema.field(24);
    private final JTextField tfEmail = Tema.field(24);
    private final JTextField tfHp = Tema.field(24);
    private Transaksi hasil;

    public CheckoutDialog(Frame owner, EventKonser event, Zona zona, ArrayList<Tiket> keranjang,
                          TiketService service) {
        super(owner, "Checkout", true);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Color.WHITE);
        isi.setBorder(Tema.kosong(18, 20, 18, 20));

        // ---------- ringkasan event
        JPanel atas = new JPanel(new GridLayout(3, 1));
        atas.setOpaque(false);
        atas.add(Tema.label("Checkout — " + event.getArtis(), Font.BOLD, 18, Tema.TEKS));
        atas.add(Tema.label(Format.tanggalPanjang(event.getTanggal()) + " • " + event.getJam() + " WIB",
                Font.PLAIN, 13, Tema.TEKS_ABU));
        atas.add(Tema.label(event.getVenue() + ", " + event.getKota(), Font.PLAIN, 13, Tema.TEKS_ABU));

        // ---------- tabel keranjang (ArrayList<Tiket> -> JTable)
        DefaultTableModel model = Tema.modelTabel("No", "Kategori", "Zona", "Kursi", "Fasilitas", "Harga");
        double total = 0;
        int no = 1;
        for (Tiket t : keranjang) {
            model.addRow(new Object[]{no++, t.getKategori().getLabel(), t.getZona().getNama(),
                    t.getKodeKursi() == null ? "-" : t.getKodeKursi(),
                    t.getFasilitasTeks(), t.hitungHarga()});     // polymorphism
            total += t.hitungHarga();
        }
        JTable tabel = Tema.tabel(model);
        tabel.getColumnModel().getColumn(0).setMaxWidth(52);
        tabel.getColumnModel().getColumn(3).setMaxWidth(70);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(300);
        tabel.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererRupiah());
        tabel.getColumnModel().getColumn(1).setCellRenderer(Tema.rendererPil());   // warna tier
        tabel.getColumnModel().getColumn(1).setPreferredWidth(110);
        JScrollPane sp = Tema.gulir(tabel);
        sp.setPreferredSize(new Dimension(760, Math.min(270, 46 + keranjang.size() * 36)));

        Tiket contoh = keranjang.get(0);
        String rincian = "Harga per tiket " + Format.rupiah(contoh.hitungHarga());
        if (contoh.getHargaNormal() > contoh.hitungHarga())
            rincian += "  (normal " + Format.rupiah(contoh.getHargaNormal()) + ")";
        JLabel lblRincian = Tema.label(rincian, Font.PLAIN, 12.5f, Tema.TEKS_ABU);
        JLabel lblTotal = Tema.label("Total: " + Format.rupiah(total), Font.BOLD, 18, Tema.UNGU_TUA);

        JPanel tengah = new JPanel(new BorderLayout(0, 6));
        tengah.setOpaque(false);
        tengah.add(sp, BorderLayout.CENTER);
        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setOpaque(false);
        totalBar.add(lblRincian, BorderLayout.WEST);
        totalBar.add(lblTotal, BorderLayout.EAST);
        tengah.add(totalBar, BorderLayout.SOUTH);

        // ---------- form pembeli (terisi otomatis bila sudah login)
        tikethub.model.Pembeli login = tikethub.service.Sesi.getPembeli();
        if (login != null) {
            tfNama.setText(login.getNama());
            tfEmail.setText(login.getEmail());
            tfHp.setText(login.getNoHp());
        }
        PanelBulat kotakForm = new PanelBulat(new BorderLayout(0, 6), Tema.LATAR_ABU, Tema.GARIS, 14);
        kotakForm.setBorder(Tema.kosong(12, 14, 12, 14));
        kotakForm.add(Tema.label("Data pembeli", Font.BOLD, 14, Tema.TEKS), BorderLayout.NORTH);
        kotakForm.add(Tema.form("Nama lengkap", tfNama, "Email", tfEmail, "No. HP", tfHp), BorderLayout.CENTER);
        kotakForm.add(Tema.label("Nama harus sesuai identitas — akan dicek saat masuk venue.",
                Font.ITALIC, 11.5f, Tema.TEKS_ABU), BorderLayout.SOUTH);

        TombolBulat batal = Tema.tombolGaris("Batal");
        TombolBulat bayar = Tema.tombolUtama("Bayar " + Format.rupiah(total));
        batal.addActionListener(e -> dispose());
        bayar.addActionListener(e -> {      // ActionListener proses transaksi
            try {
                Pembeli p = new Pembeli(0, tfNama.getText().trim(), tfEmail.getText().trim(), tfHp.getText().trim());
                hasil = service.bayar(event, zona, keranjang, p);
                dispose();
            } catch (Exception ex) {
                Tema.error(this, ex);
            }
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(bayar);

        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);
        bawah.add(kotakForm, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Transaksi yang berhasil, atau null bila dibatalkan. */
    public Transaksi getHasil() { return hasil; }
}
