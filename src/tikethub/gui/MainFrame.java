package tikethub.gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import tikethub.gui.admin.AdminPanel;
import tikethub.gui.komponen.Aset;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.EventKonser;
import tikethub.service.Sesi;

/** Jendela utama: bar atas (logo, cari, login) + halaman (CardLayout). */
public class MainFrame extends JFrame {

    private static final String BERANDA = "beranda", DETAIL = "detail", ADMIN = "admin";

    private final CardLayout kartu = new CardLayout();
    private final JPanel halaman = new JPanel(kartu);
    private final BerandaPanel beranda;
    private final DetailEventPanel detail;
    private final AdminPanel admin;

    private final JTextField tfCari = new JTextField();
    private final JPanel panelAkun = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    public MainFrame() {
        super("TiketHub — Sistem Penjualan Tiket Konser & Event");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        if (Aset.logo() != null) setIconImage(Aset.logo());

        beranda = new BerandaPanel(this);
        detail = new DetailEventPanel(this);
        admin = new AdminPanel();
        halaman.add(beranda, BERANDA);
        halaman.add(detail, DETAIL);
        halaman.add(admin, ADMIN);

        add(buatBarAtas(), BorderLayout.NORTH);
        add(halaman, BorderLayout.CENTER);
        perbaruiAkun();
        bukaBeranda();
    }

    // ===================================================================== bar atas
    private JPanel buatBarAtas() {
        JPanel bar = new JPanel(new BorderLayout(20, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Tema.UNGU_HEADER, getWidth(), 0, new Color(0x8A35A8)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Tema.UNGU_GARIS);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            }
        };
        bar.setBorder(Tema.kosong(10, 18, 12, 18));

        // logo (klik = kembali ke beranda)
        JLabel logo = new JLabel(new ImageIcon(Aset.bulat(Aset.logo(), 62, 18)));
        logo.setToolTipText("Kembali ke beranda");
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { bukaBeranda(); }
        });
        bar.add(logo, BorderLayout.WEST);

        // kolom cari di tengah
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setOpaque(false);
        tengah.add(new KolomCari(tfCari));
        tfCari.addActionListener(e -> cari());
        bar.add(tengah, BorderLayout.CENTER);

        panelAkun.setOpaque(false);
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(panelAkun);
        bar.add(kanan, BorderLayout.EAST);
        return bar;
    }

    /** Isi bagian kanan bar atas sesuai status login. */
    private void perbaruiAkun() {
        panelAkun.removeAll();
        if (!Sesi.isLogin()) {
            TombolPil login = new TombolPil("LOGIN");
            login.addActionListener(e -> login());
            panelAkun.add(login);
        } else {
            if (Sesi.isAdmin()) {
                TombolPil kelola = new TombolPil("Kelola Data");
                kelola.addActionListener(e -> bukaAdmin());
                panelAkun.add(kelola);
            }
            panelAkun.add(Tema.label(" " + Sesi.namaTampil(), Font.BOLD, 14, Color.WHITE));
            TombolPil keluar = new TombolPil("keluar");
            keluar.addActionListener(e -> {
                if (Tema.konfirmasi(this, "Keluar dari akun " + Sesi.namaTampil() + "?")) {
                    Sesi.logout();
                    perbaruiAkun();
                    bukaBeranda();
                }
            });
            panelAkun.add(keluar);
        }
        panelAkun.revalidate();
        panelAkun.repaint();
    }

    private void login() {
        if (LoginDialog.tampilkan(this)) {
            perbaruiAkun();
            if (Sesi.isAdmin()) bukaAdmin();
        }
    }

    private void cari() {
        beranda.setKataKunci(tfCari.getText());
        bukaBeranda();
    }

    // ===================================================================== pindah halaman
    public void bukaBeranda() {
        beranda.refresh();
        kartu.show(halaman, BERANDA);
    }

    public void bukaDetail(EventKonser e) {
        detail.tampilkan(e);
        kartu.show(halaman, DETAIL);
    }

    public void bukaAdmin() {
        if (!Sesi.isAdmin()) {          // menu admin dikunci login
            Tema.info(this, "Menu ini khusus admin. Silakan login sebagai admin.");
            login();
            return;
        }
        admin.refresh();
        kartu.show(halaman, ADMIN);
    }

    // ===================================================================== komponen bar atas
    /** Kolom cari bulat berwarna ungu dengan ikon kaca pembesar. */
    private static class KolomCari extends JPanel {
        KolomCari(JTextField tf) {
            super(new BorderLayout(8, 0));
            setOpaque(false);
            setPreferredSize(new Dimension(500, 46));
            setBorder(Tema.kosong(4, 52, 4, 20));
            tf.setOpaque(false);
            tf.setBorder(null);
            tf.setForeground(Color.WHITE);
            tf.setCaretColor(Color.WHITE);
            tf.setFont(Tema.font(Font.PLAIN, 15));
            tf.setToolTipText("Cari artis, venue, atau kota lalu tekan Enter");
            add(tf, BorderLayout.CENTER);
            tf.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
                @Override public void focusLost(java.awt.event.FocusEvent e)   { repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Tema.UNGU_CARI);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 3, h - 3, h, h));
            g2.setColor(new Color(0x2A0B45));
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 4, h - 4, h, h));
            // kaca pembesar
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Ellipse2D.Float(16, h / 2f - 11, 18, 18));
            g2.draw(new Line2D.Float(31, h / 2f + 5, 38, h / 2f + 12));
            JTextField tf = (JTextField) getComponent(0);
            if (tf.getText().isEmpty() && !tf.isFocusOwner()) {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0xE9DAFF));
                g2.setFont(Tema.font(Font.PLAIN, 15));
                g2.drawString("Cari artis, venue, atau kota...", 52, h / 2 + 5);
            }
            g2.dispose();
        }
    }

    /** Tombol putih bentuk pil (login / keluar / kelola data). */
    private static class TombolPil extends TombolBulat {
        TombolPil(String teks) {
            super(teks, Color.WHITE, Color.BLACK, Color.BLACK);
            setFont(Tema.font(Font.BOLD, 17));
            setPreferredSize(new Dimension(Math.max(100, getFontMetrics(getFont()).stringWidth(teks) + 44), 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(getModel().isRollover() ? new Color(0xF3E8FB) : Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(1, 1, w - 3, h - 3, h, h));
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 4, h - 4, h, h));
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
