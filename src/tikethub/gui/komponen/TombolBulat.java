package tikethub.gui.komponen;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** Tombol dengan sudut membulat (gaya modern seperti situs tiket online). */
public class TombolBulat extends JButton {

    private final Color latar;
    private final Color teks;
    private final Color garis;
    private boolean hover;

    public TombolBulat(String label, Color latar, Color teks, Color garis) {
        super(label);
        this.latar = latar;
        this.teks = teks;
        this.garis = garis;
        setForeground(teks);
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 18, 8, 18));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = latar;
        if (!isEnabled()) bg = new Color(0xE4E4EA);
        else if (hover) bg = latar.equals(Color.WHITE) ? new Color(0xF3EFFE) : latar.darker();
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.setColor(isEnabled() ? garis : new Color(0xCFCFD8));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        setForeground(isEnabled() ? teks : new Color(0x9A9AA8));
        super.paintComponent(g);
    }
}
