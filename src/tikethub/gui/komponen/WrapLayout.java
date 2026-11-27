package tikethub.gui.komponen;

import java.awt.*;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * FlowLayout yang otomatis turun baris dan memberi tahu JScrollPane tinggi sebenarnya.
 * Dipakai untuk grid kartu event di beranda (jumlah kolom menyesuaikan lebar jendela).
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return ukuran(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension d = ukuran(target, false);
        d.width -= getHgap() + 1;
        return d;
    }

    private Dimension ukuran(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int lebarTarget = target.getSize().width;
            Container c = target;
            while (c.getSize().width == 0 && c.getParent() != null) c = c.getParent();
            if (lebarTarget == 0) lebarTarget = c.getSize().width;
            if (lebarTarget == 0) lebarTarget = Integer.MAX_VALUE;

            Insets in = target.getInsets();
            int maks = lebarTarget - (in.left + in.right + getHgap() * 2);
            Dimension hasil = new Dimension(0, 0);
            int lebarBaris = 0, tinggiBaris = 0;
            for (Component m : target.getComponents()) {
                if (!m.isVisible()) continue;
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (lebarBaris + d.width > maks) {
                    tambahBaris(hasil, lebarBaris, tinggiBaris);
                    lebarBaris = 0;
                    tinggiBaris = 0;
                }
                if (lebarBaris != 0) lebarBaris += getHgap();
                lebarBaris += d.width;
                tinggiBaris = Math.max(tinggiBaris, d.height);
            }
            tambahBaris(hasil, lebarBaris, tinggiBaris);
            hasil.width += in.left + in.right + getHgap() * 2;
            hasil.height += in.top + in.bottom + getVgap() * 2;

            Container sp = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
            if (sp != null && target.isValid()) hasil.width -= getHgap() + 1;
            return hasil;
        }
    }

    private void tambahBaris(Dimension d, int lebar, int tinggi) {
        d.width = Math.max(d.width, lebar);
        if (d.height > 0) d.height += getVgap();
        d.height += tinggi;
    }
}
