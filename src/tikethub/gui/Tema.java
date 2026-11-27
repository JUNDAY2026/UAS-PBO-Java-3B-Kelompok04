package tikethub.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import tikethub.gui.komponen.TombolBulat;

/** Warna, font, dan helper pembuat komponen agar tampilan seragam. */
public final class Tema {

    // ---- ungu tema dasar (mengikuti desain UI kelompok)
    public static final Color UNGU        = new Color(0x6A1FA6);   // tombol utama
    public static final Color UNGU_TUA    = new Color(0x4E1580);
    public static final Color UNGU_MUDA   = new Color(0xF3E8FB);
    public static final Color UNGU_LATAR  = new Color(0xC36BE0);   // latar halaman
    public static final Color UNGU_LATAR2 = new Color(0xA94BCB);   // ujung gradasi latar
    public static final Color UNGU_HEADER = new Color(0x9441B0);   // bar atas
    public static final Color UNGU_KARTU  = new Color(0xB347D9);   // pita nama di kartu event
    public static final Color UNGU_GARIS  = new Color(0x5A1C86);   // garis tepi kartu
    public static final Color UNGU_CARI   = new Color(0x8E55F2);   // kolom cari
    public static final Color ZONA        = new Color(0xE3C9F2);
    public static final Color ZONA_HOVER  = new Color(0xCFA3EA);

    // ---- warna tier tiket: VIP emas, Festival perak, Early Bird ungu biasa
    public static final Color EMAS        = new Color(0xD4AF37);
    public static final Color EMAS_TERANG = new Color(0xF6E27A);
    public static final Color EMAS_TUA    = new Color(0x7A5C0B);
    public static final Color EMAS_MUDA   = new Color(0xFBF4D9);
    public static final Color PERAK       = new Color(0xAEB4BE);
    public static final Color PERAK_TERANG= new Color(0xF1F3F6);
    public static final Color PERAK_TUA   = new Color(0x4A505C);
    public static final Color PERAK_MUDA  = new Color(0xF2F3F6);
    public static final Color LATAR       = Color.WHITE;
    public static final Color LATAR_ABU   = new Color(0xF5F5F8);
    public static final Color GARIS       = new Color(0xE2E2EA);
    public static final Color TEKS        = Color.WHITE;
    public static final Color TEKS_ABU    = new Color(0x6B6B7B);
    public static final Color MERAH       = new Color(0xD92D20);
    public static final Color MERAH_MUDA  = new Color(0xFDECEE);
    public static final Color HIJAU       = new Color(0x0E8A4F);
    public static final Color HIJAU_MUDA  = new Color(0xE6F6EE);
    public static final Color BIRU_INFO   = new Color(0xE8F1FD);

    public static final String FONT = "SansSerif";

    private Tema() { }

    // ================================================================ warna per kategori tiket
    /** Warna utama tier: VIP = emas, Festival = perak, Early Bird = ungu biasa. */
    public static Color tierUtama(tikethub.model.Kategori k) {
        switch (k) {
            case VIP:      return EMAS;
            case FESTIVAL: return PERAK;
            default:       return UNGU;
        }
    }

    /** Warna gelap tier (teks di atas warna muda, garis tepi). */
    public static Color tierTua(tikethub.model.Kategori k) {
        switch (k) {
            case VIP:      return EMAS_TUA;
            case FESTIVAL: return PERAK_TUA;
            default:       return UNGU_TUA;
        }
    }

    /** Warna muda tier (latar kartu / badge). */
    public static Color tierMuda(tikethub.model.Kategori k) {
        switch (k) {
            case VIP:      return EMAS_MUDA;
            case FESTIVAL: return PERAK_MUDA;
            default:       return UNGU_MUDA;
        }
    }

    /** Warna teks di atas pita tier (emas & perak pakai teks gelap). */
    public static Color tierTeksPita(tikethub.model.Kategori k) {
        return k == tikethub.model.Kategori.EARLY_BIRD ? Color.WHITE : tierTua(k);
    }

    /** Gradasi mengilap untuk pita tiket. */
    public static Paint tierGradien(tikethub.model.Kategori k, float x, float y, float w, float h) {
        switch (k) {
            case VIP:
                return new LinearGradientPaint(x, y, x + w, y + h, new float[]{0f, .45f, 1f},
                        new Color[]{EMAS_TERANG, EMAS, new Color(0xB8901E)});
            case FESTIVAL:
                return new LinearGradientPaint(x, y, x + w, y + h, new float[]{0f, .45f, 1f},
                        new Color[]{PERAK_TERANG, new Color(0xC9CED6), new Color(0x9AA1AC)});
            default:
                return new LinearGradientPaint(x, y, x + w, y + h, new float[]{0f, 1f},
                        new Color[]{new Color(0x8B3FC7), UNGU});
        }
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(FONT, gaya, Math.round(ukuran));
    }

    public static JLabel label(String teks, int gaya, float ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    public static TombolBulat tombolUtama(String teks) {
        return new TombolBulat(teks, UNGU, Color.WHITE, UNGU);
    }

    public static TombolBulat tombolGaris(String teks) {
        return new TombolBulat(teks, Color.WHITE, UNGU, UNGU);
    }

    public static TombolBulat tombolBahaya(String teks) {
        return new TombolBulat(teks, Color.WHITE, MERAH, MERAH);
    }

    public static JTextField field(int kolom) {
        JTextField f = new JTextField(kolom);
        f.setFont(font(Font.PLAIN, 13));
        f.setBorder(garisInput());
        return f;
    }

    public static Border garisInput() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS, 1, true),
                BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    public static Border kosong(int t, int l, int b, int r) {
        return BorderFactory.createEmptyBorder(t, l, b, r);
    }

    /** Badge kecil berwarna (mis. "Hampir habis"). */
    public static JLabel badge(String teks, Color latar, Color warnaTeks) {
        JLabel l = new JLabel(teks);
        l.setOpaque(true);
        l.setBackground(latar);
        l.setForeground(warnaTeks);
        l.setFont(font(Font.BOLD, 11.5f));
        l.setBorder(kosong(3, 7, 3, 7));
        return l;
    }

    /** Model tabel yang tidak bisa diedit langsung (edit lewat form). */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static JTable tabel(DefaultTableModel model) {
        return new tikethub.gui.komponen.TabelCantik(model);
    }

    public static JScrollPane gulir(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Renderer angka rata kanan dengan format Rp. */
    public static DefaultTableCellRenderer rendererRupiah() {
        return new DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.RIGHT); }
            @Override protected void setValue(Object v) {
                setText(v instanceof Number ? tikethub.util.Format.rupiah(((Number) v).doubleValue()) : String.valueOf(v));
            }
        };
    }

    /** Renderer "pil" berwarna: status transaksi & kategori tiket. */
    public static javax.swing.table.TableCellRenderer rendererPil() {
        return new tikethub.gui.komponen.TabelCantik.RendererPil();
    }

    /** Renderer rata tengah untuk kolom angka biasa. */
    public static DefaultTableCellRenderer rendererTengah() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        return r;
    }

    /**
     * Menyusun form 2 kolom (label – input).
     * Contoh: Tema.form("Nama", tfNama, "Email", tfEmail)
     */
    public static JPanel form(Object... labelDanInput) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 10);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelDanInput.length; i += 2) {
            g.gridy = i / 2;
            g.gridx = 0; g.weightx = 0; g.fill = GridBagConstraints.NONE;
            p.add(label(String.valueOf(labelDanInput[i]), Font.PLAIN, 13, TEKS_ABU), g);
            g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            p.add((Component) labelDanInput[i + 1], g);
        }
        return p;
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, Exception ex) {
        String pesan = ex.getMessage();
        if (ex instanceof java.sql.SQLException && pesan != null && pesan.contains("Communications link"))
            pesan = "Tidak bisa terhubung ke MySQL. Pastikan MySQL di XAMPP sudah dinyalakan.";
        JOptionPane.showMessageDialog(parent, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
