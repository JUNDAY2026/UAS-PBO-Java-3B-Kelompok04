package tikethub.gui.komponen;

import java.awt.*;
import javax.swing.JComponent;
import tikethub.gui.Tema;
import tikethub.model.Kategori;

/**
 * Label kecil berbentuk pil dengan warna tier tiket:
 * VIP = emas (GOLD), Festival = perak (SILVER), Early Bird = ungu biasa.
 */
public class LabelTier extends JComponent {

    private final Kategori kategori;
    private final String teks;

    public LabelTier(Kategori k, String tambahan) {
        this.kategori = k;
        this.teks = namaTier(k) + (tambahan == null ? "" : "  •  " + tambahan);
        setFont(Tema.font(Font.BOLD, 11.5f));
        FontMetrics fm = getFontMetrics(getFont());
        Dimension d = new Dimension(fm.stringWidth(teks) + 24, 24);
        setPreferredSize(d);
        setMaximumSize(d);
        setAlignmentX(LEFT_ALIGNMENT);
    }

    /** Nama tier yang ditampilkan di tiket. */
    public static String namaTier(Kategori k) {
        switch (k) {
            case VIP:      return "VIP GOLD";
            case FESTIVAL: return "FESTIVAL SILVER";
            default:       return "EARLY BIRD";
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setPaint(Tema.tierGradien(kategori, 0, 0, w, h));
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(Tema.tierTua(kategori));
        g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(Tema.tierTeksPita(kategori));
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teks, 12, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}
