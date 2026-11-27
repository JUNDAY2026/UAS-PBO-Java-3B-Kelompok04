package tikethub.gui;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.Zona;

/**
 * Dialog pemilihan kursi VIP.
 * Kursi yang dipilih disimpan di HashSet<String> sehingga
 * nomor kursi yang sama tidak mungkin masuk dua kali.
 */
public class PilihKursiDialog extends JDialog {

    // kursi VIP bertema emas (tier GOLD)
    private static final Color TERSEDIA = new Color(0xF6E3A1);
    private static final Color DIPILIH  = Tema.UNGU;
    private static final Color TERJUAL  = new Color(0xE2E2E8);

    private final Set<String> kursiDipilih = new HashSet<>();   // HashSet
    private final int jumlahDibutuhkan;
    private final JLabel lblStatus = Tema.label("", Font.PLAIN, 13, Tema.TEKS);
    private final TombolBulat btnOk = Tema.tombolUtama("Lanjut ke Pembayaran");
    private Set<String> hasil;

    public PilihKursiDialog(Frame owner, Zona zona, int jumlah, Set<String> kursiTerisi) {
        super(owner, "Pilih Kursi — " + zona.getNama(), true);
        this.jumlahDibutuhkan = jumlah;

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Color.WHITE);
        isi.setBorder(Tema.kosong(16, 18, 16, 18));

        JLabel judulTeks = Tema.label("Pilih " + jumlah + " kursi di zona " + zona.getNama(), Font.BOLD, 16, Tema.TEKS);
        JPanel judul = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        judul.setOpaque(false);
        judul.add(judulTeks);
        judul.add(new tikethub.gui.komponen.LabelTier(zona.getKategori(), "kursi bernomor"));
        JLabel panggung = new JLabel("PANGGUNG", SwingConstants.CENTER);
        panggung.setOpaque(true);
        panggung.setBackground(new Color(0x3A1452));
        panggung.setForeground(Color.WHITE);
        panggung.setFont(Tema.font(Font.BOLD, 13));
        panggung.setPreferredSize(new Dimension(0, 30));
        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        atas.add(judul, BorderLayout.NORTH);
        atas.add(panggung, BorderLayout.SOUTH);

        // grid kursi
        int baris = (int) Math.ceil(zona.getKuota() / (double) Zona.KURSI_PER_BARIS);
        JPanel grid = new JPanel(new GridLayout(baris, Zona.KURSI_PER_BARIS, 5, 5));
        grid.setOpaque(false);
        for (int i = 0; i < baris * Zona.KURSI_PER_BARIS; i++) {
            if (i >= zona.getKuota()) { grid.add(new JLabel()); continue; }
            String kode = Zona.kodeKursi(i);
            JToggleButton btn = new JToggleButton(kode);
            btn.setFont(Tema.font(Font.BOLD, 11));
            btn.setFocusPainted(false);
            btn.setMargin(new Insets(4, 2, 4, 2));
            btn.setOpaque(true);
            btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            boolean terjual = kursiTerisi.contains(kode);           // cek cepat di HashSet
            btn.setEnabled(!terjual);
            btn.setBackground(terjual ? TERJUAL : TERSEDIA);
            btn.setForeground(terjual ? Tema.TEKS_ABU : Tema.EMAS_TUA);
            btn.setToolTipText(terjual ? "Sudah terjual" : "Kursi " + kode);
            btn.addActionListener(e -> klikKursi(btn, kode));       // ActionListener
            grid.add(btn);
        }
        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(null);
        sp.setPreferredSize(new Dimension(560, Math.min(380, baris * 38 + 10)));

        // bawah
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        legenda.setOpaque(false);
        legenda.add(Tema.badge("Tersedia", TERSEDIA, Tema.EMAS_TUA));
        legenda.add(Tema.badge("Dipilih", DIPILIH, Color.WHITE));
        legenda.add(Tema.badge("Terjual", TERJUAL, Tema.TEKS_ABU));

        TombolBulat batal = Tema.tombolGaris("Batal");
        batal.addActionListener(e -> dispose());
        btnOk.addActionListener(e -> {
            hasil = new HashSet<>(kursiDipilih);
            dispose();
        });
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(batal);
        tombol.add(btnOk);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);
        bawah.add(legenda, BorderLayout.NORTH);
        bawah.add(lblStatus, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        isi.add(atas, BorderLayout.NORTH);
        isi.add(sp, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        perbaruiStatus();
        pack();
        setLocationRelativeTo(owner);
    }

    private void klikKursi(JToggleButton btn, String kode) {
        if (btn.isSelected()) {
            if (kursiDipilih.size() >= jumlahDibutuhkan) {
                btn.setSelected(false);
                Tema.info(this, "Kamu hanya membeli " + jumlahDibutuhkan + " tiket. Batalkan kursi lain dulu.");
                return;
            }
            // add() mengembalikan false jika kode sudah ada -> duplikat ditolak
            if (!kursiDipilih.add(kode)) {
                Tema.info(this, "Kursi " + kode + " sudah ada di pilihanmu.");
                return;
            }
            btn.setBackground(DIPILIH);
            btn.setForeground(Color.WHITE);
        } else {
            kursiDipilih.remove(kode);
            btn.setBackground(TERSEDIA);
            btn.setForeground(Tema.EMAS_TUA);
        }
        perbaruiStatus();
    }

    private void perbaruiStatus() {
        lblStatus.setText("Dipilih " + kursiDipilih.size() + " / " + jumlahDibutuhkan
                + (kursiDipilih.isEmpty() ? "" : "  :  " + String.join(", ", new java.util.TreeSet<>(kursiDipilih))));
        btnOk.setEnabled(kursiDipilih.size() == jumlahDibutuhkan);
    }

    /** null jika dialog dibatalkan. */
    public Set<String> getHasil() { return hasil; }
}
