package tikethub.gui.admin;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import tikethub.gui.Tema;
import tikethub.gui.komponen.LatarKonser;
import tikethub.gui.komponen.PanelBulat;

/**
 * Halaman admin: latar ungu bertema konser, menu berbentuk tombol pil,
 * dan setiap halaman kelola data ditaruh di kartu putih membulat.
 */
public class AdminPanel extends LatarKonser {

    private final KelolaEventPanel eventPanel = new KelolaEventPanel();
    private final KelolaZonaPanel zonaPanel = new KelolaZonaPanel();
    private final TransaksiPanel transaksiPanel = new TransaksiPanel();
    private final PembeliPanel pembeliPanel = new PembeliPanel();
    private final LaporanPanel laporanPanel = new LaporanPanel();

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final ButtonGroup grup = new ButtonGroup();
    private final java.util.List<TombolMenu> tombolMenu = new java.util.ArrayList<>();
    private int aktif = 0;

    public AdminPanel() {
        super(new BorderLayout(0, 14));
        setBorder(Tema.kosong(18, 26, 22, 26));

        // ---- judul + menu pil
        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        JPanel judul = new JPanel(new GridLayout(2, 1));
        judul.setOpaque(false);
        judul.add(Tema.label("PANEL ADMIN", Font.BOLD, 26, Color.BLACK));
        judul.add(Tema.label("Kelola event, zona, transaksi, pembeli, dan laporan pendapatan.", Font.PLAIN, 13, new Color(0x1A1022)));
        atas.add(judul, BorderLayout.WEST);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        menu.setOpaque(false);
        String[] nama = {"Event", "Zona & Stok", "Transaksi", "Pembeli", "Laporan Pendapatan"};
        JComponent[] halaman = {eventPanel, zonaPanel, transaksiPanel, pembeliPanel, laporanPanel};
        isi.setOpaque(false);
        for (int i = 0; i < nama.length; i++) {
            final int idx = i;
            TombolMenu t = new TombolMenu(nama[i]);
            t.addActionListener(e -> buka(idx));
            grup.add(t);
            tombolMenu.add(t);
            menu.add(t);
            if (i == 0) t.setSelected(true);
            isi.add(bungkus(halaman[i]), String.valueOf(i));
        }
        atas.add(menu, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    /** Halaman data dibungkus kartu putih bersudut bulat. */
    private static JComponent bungkus(JComponent halaman) {
        PanelBulat kartu = new PanelBulat(new BorderLayout(), Color.WHITE, Tema.UNGU_GARIS, 26);
        kartu.setBorder(Tema.kosong(8, 8, 8, 8));
        kartu.add(halaman, BorderLayout.CENTER);
        return kartu;
    }

    private void buka(int idx) {
        aktif = idx;
        tombolMenu.get(idx).setSelected(true);
        kartu.show(isi, String.valueOf(idx));
        refresh();
    }

    /** Muat ulang halaman yang sedang terbuka. */
    public void refresh() {
        switch (aktif) {
            case 0: eventPanel.refresh(); break;
            case 1: zonaPanel.refresh(); break;
            case 2: transaksiPanel.refresh(); break;
            case 3: pembeliPanel.refresh(); break;
            case 4: laporanPanel.refresh(); break;
            default: break;
        }
    }

    /** Tombol menu bentuk pil: aktif = ungu tua, lainnya putih. */
    private static class TombolMenu extends JToggleButton {
        TombolMenu(String teks) {
            super(teks);
            setFont(Tema.font(Font.BOLD, 13.5f));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            FontMetrics fm = getFontMetrics(getFont());
            setPreferredSize(new Dimension(fm.stringWidth(teks) + 36, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean on = isSelected();
            g2.setColor(on ? Tema.UNGU : getModel().isRollover() ? new Color(0xF3E8FB) : Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 3, h - 3, h, h));
            g2.setColor(on ? Color.WHITE : Color.BLACK);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.BLACK);
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 3, h - 3, h, h));
            g2.setColor(on ? Color.WHITE : Color.BLACK);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
