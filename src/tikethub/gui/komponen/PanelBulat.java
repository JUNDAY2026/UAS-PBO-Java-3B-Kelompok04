package tikethub.gui.komponen;

import java.awt.*;
import javax.swing.JPanel;

/** JPanel dengan latar & garis tepi membulat (dipakai untuk kartu). */
public class PanelBulat extends JPanel {

    private Color latar;
    private Color garis;
    private final int radius;

    public PanelBulat(LayoutManager layout, Color latar, Color garis, int radius) {
        super(layout);
        this.latar = latar;
        this.garis = garis;
        this.radius = radius;
        setOpaque(false);
    }

    public void setWarna(Color latar, Color garis) {
        this.latar = latar;
        this.garis = garis;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(latar);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (garis != null) {
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
