package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import tikethub.gui.Tema;
import tikethub.model.Kategori;
import tikethub.model.Transaksi;

/**
 * JTable dengan tampilan rapi: header ungu, baris belang (zebra),
 * baris menyala saat disorot mouse, dan jarak teks di dalam sel.
 * Turunan dari JTable (inheritance), method prepareRenderer di-override.
 */
public class TabelCantik extends JTable {

    private static final Color ZEBRA  = new Color(0xFAF5FD);
    private static final Color SOROT  = new Color(0xF1E4FA);
    private static final Color PILIH  = new Color(0xE3C9F2);

    private int barisHover = -1;

    public TabelCantik(TableModel model) {
        super(model);
        setRowHeight(36);
        setFont(Tema.font(Font.PLAIN, 13));
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setSelectionBackground(PILIH);
        setSelectionForeground(Tema.TEKS);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(true);
        setFillsViewportHeight(true);
        setBackground(Color.WHITE);

        JTableHeader h = getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 40));
        h.setDefaultRenderer(new RendererHeader());

        // baris menyala saat mouse lewat
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { setHover(rowAtPoint(e.getPoint())); }
            @Override public void mouseExited(MouseEvent e) { setHover(-1); }
        };
        addMouseMotionListener(hover);
        addMouseListener(hover);
    }

    private void setHover(int baris) {
        if (baris != barisHover) {
            barisHover = baris;
            repaint();
        }
    }

    /** Semua sel diberi warna zebra / sorot / pilih + jarak kiri-kanan. */
    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        boolean dipilih = isRowSelected(row);
        if (!(c instanceof RendererPil)) {
            if (dipilih)                c.setBackground(PILIH);
            else if (row == barisHover) c.setBackground(SOROT);
            else                        c.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA);
            if (!dipilih && c.getForeground() == getSelectionForeground()) c.setForeground(Tema.TEKS);
        } else {
            ((RendererPil) c).latarBaris = dipilih ? PILIH : row == barisHover ? SOROT : row % 2 == 0 ? Color.WHITE : ZEBRA;
        }
        if (c instanceof JComponent) {
            ((JComponent) c).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF0E6F6)),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        }
        return c;
    }

    // ======================================================================== header
    /** Header kolom: latar ungu, teks putih tebal. */
    private static class RendererHeader extends DefaultTableCellRenderer {
        RendererHeader() {
            setFont(Tema.font(Font.BOLD, 12.5f));
            setForeground(Color.WHITE);
            setBackground(Tema.UNGU);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setText(v == null ? "" : v.toString());
            setFont(Tema.font(Font.BOLD, 12.5f));
            setForeground(Color.WHITE);
            setBackground(Tema.UNGU);
            // ikuti perataan isi kolom (angka & rupiah rata kanan/tengah)
            int rata = LEFT;
            TableCellRenderer isi = t.getColumnModel().getColumn(c).getCellRenderer();
            if (isi instanceof DefaultTableCellRenderer) rata = ((DefaultTableCellRenderer) isi).getHorizontalAlignment();
            setHorizontalAlignment(rata);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 1, Tema.UNGU_TUA),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    // ======================================================================== pil status / kategori
    /**
     * Menggambar nilai sel sebagai "pil" berwarna:
     * LUNAS hijau, DIBATALKAN merah, VIP emas, Festival perak, Early Bird ungu.
     */
    public static class RendererPil extends JComponent implements TableCellRenderer {
        private String teks = "";
        private Color latar = Tema.LATAR_ABU, warnaTeks = Tema.TEKS;
        Color latarBaris = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            teks = v == null ? "" : v.toString();
            if (Transaksi.LUNAS.equalsIgnoreCase(teks)) {
                latar = Tema.HIJAU_MUDA; warnaTeks = Tema.HIJAU;
            } else if (Transaksi.DIBATALKAN.equalsIgnoreCase(teks)) {
                latar = Tema.MERAH_MUDA; warnaTeks = Tema.MERAH;
            } else {
                Kategori k = null;
                try { k = Kategori.dari(teks); } catch (IllegalArgumentException ignored) { }
                if (k != null) { latar = Tema.tierMuda(k); warnaTeks = Tema.tierTua(k); teks = k.getLabel(); }
                else { latar = Tema.LATAR_ABU; warnaTeks = Tema.TEKS; }
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(latarBaris);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(0xF0E6F6));
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            Font font = Tema.font(Font.BOLD, 11.5f);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(teks) + 20, h = 22;
            int x = 12, y = (getHeight() - h) / 2;
            g2.setColor(latar);
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(warnaTeks);
            g2.drawRoundRect(x, y, w - 1, h - 1, h, h);
            g2.drawString(teks, x + 10, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
