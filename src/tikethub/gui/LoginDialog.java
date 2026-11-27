package tikethub.gui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import javax.swing.*;
import tikethub.dao.PembeliDAO;
import tikethub.gui.komponen.Aset;
import tikethub.gui.komponen.TombolBulat;
import tikethub.model.Pembeli;
import tikethub.service.Sesi;

/**
 * Pop-up login di tengah layar. Latar jendela utama digelapkan (overlay)
 * selama pop-up terbuka, seperti desain UI.
 *
 * Dua mode dalam satu dialog (CardLayout):
 *   - Login pembeli : nama, email, no HP (dipakai mengisi otomatis checkout)
 *   - Login admin   : dibuka lewat tombol "Login Admin" di bagian bawah
 */
public class LoginDialog extends JDialog {

    private static final String PEMBELI = "pembeli", ADMIN = "admin";
    private static final Color WARNA_ATAS = new Color(0x8C3AA6), WARNA_BAWAH = new Color(0x6A2391);

    private final CardLayout kartu = new CardLayout();
    private final JPanel isiKartu = new JPanel(kartu);

    private final JTextField tfNama = Tema.field(20);
    private final JTextField tfEmail = Tema.field(20);
    private final JTextField tfHp = Tema.field(20);
    private final JTextField tfUser = Tema.field(20);
    private final JPasswordField tfPass = new JPasswordField(20);
    private final JLabel lblPesan = Tema.label(" ", Font.BOLD, 12.5f, new Color(0xFFE08A));
    private final JLabel lblJudul = Tema.label("Masuk ke TiketHub", Font.BOLD, 22, Color.WHITE);
    private final JLabel lblSub = Tema.label("Login untuk membeli tiket lebih cepat.", Font.PLAIN, 13, new Color(0xF3E3FF));

    private boolean berhasil;

    private LoginDialog(Frame owner) {
        super(owner, "Login", true);
        setUndecorated(true);

        JPanel latar = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, WARNA_ATAS, 0, getHeight(), WARNA_BAWAH));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f));
                g2.draw(new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, 34, 34));
                g2.dispose();
            }
        };
        latar.setBorder(Tema.kosong(22, 30, 24, 30));
        latar.add(buatAtas(), BorderLayout.NORTH);

        isiKartu.setOpaque(false);
        isiKartu.add(buatFormPembeli(), PEMBELI);
        isiKartu.add(buatFormAdmin(), ADMIN);
        latar.add(isiKartu, BorderLayout.CENTER);
        lblPesan.setHorizontalAlignment(SwingConstants.CENTER);
        latar.add(lblPesan, BorderLayout.SOUTH);

        setContentPane(latar);
        setSize(440, 520);
        setShape(new RoundRectangle2D.Double(0, 0, 440, 520, 36, 36));   // sudut jendela membulat
        setLocationRelativeTo(owner);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /**
     * Tampilkan pop-up login di atas jendela utama yang digelapkan.
     * @return true bila login berhasil.
     */
    public static boolean tampilkan(JFrame owner) {
        JComponent gelap = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(20, 0, 35, 150));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gelap.addMouseListener(new MouseAdapter() { });   // klik di belakang pop-up diabaikan
        Component kacaLama = owner.getGlassPane();
        owner.setGlassPane(gelap);
        gelap.setVisible(true);
        LoginDialog d = new LoginDialog(owner);
        d.setVisible(true);                 // modal: berhenti di sini sampai ditutup
        gelap.setVisible(false);
        owner.setGlassPane(kacaLama);
        return d.berhasil;
    }

    // ======================================================================= bagian atas
    private JPanel buatAtas() {
        JPanel atas = new JPanel(new BorderLayout(14, 0));
        atas.setOpaque(false);
        JLabel logo = new JLabel(new ImageIcon(Aset.bulat(Aset.logo(), 58, 18)));
        atas.add(logo, BorderLayout.WEST);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(lblJudul);
        teks.add(lblSub);
        atas.add(teks, BorderLayout.CENTER);

        JButton tutup = new JButton("×");
        tutup.setFont(Tema.font(Font.BOLD, 24));
        tutup.setForeground(Color.WHITE);
        tutup.setContentAreaFilled(false);
        tutup.setBorderPainted(false);
        tutup.setFocusPainted(false);
        tutup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tutup.addActionListener(e -> dispose());
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(tutup, BorderLayout.NORTH);
        atas.add(kanan, BorderLayout.EAST);
        return atas;
    }

    // ======================================================================= form pembeli
    private JPanel buatFormPembeli() {
        JPanel p = kolom();
        tambahIsian(p, "Email", tfEmail);
        tambahIsian(p, "Nama lengkap", tfNama);
        tambahIsian(p, "No. HP", tfHp);
        p.add(Box.createVerticalStrut(4));
        p.add(catatan("Email yang pernah dipakai checkout cukup diisi emailnya saja."));
        p.add(Box.createVerticalStrut(14));

        TombolBulat masuk = new TombolBulat("Masuk", Color.WHITE, Tema.UNGU, Color.WHITE);
        lebarPenuh(masuk);
        masuk.addActionListener(e -> loginPembeli());
        tfHp.addActionListener(e -> loginPembeli());
        p.add(masuk);

        p.add(Box.createVerticalStrut(16));
        p.add(pemisah());
        p.add(Box.createVerticalStrut(12));

        // tombol di bawah untuk login admin
        TombolBulat keAdmin = new TombolBulat("Login Admin", WARNA_BAWAH, Color.WHITE, Color.WHITE);
        lebarPenuh(keAdmin);
        keAdmin.addActionListener(e -> gantiMode(ADMIN));
        p.add(keAdmin);
        return p;
    }

    // ======================================================================= form admin
    private JPanel buatFormAdmin() {
        JPanel p = kolom();
        tfPass.setFont(Tema.font(Font.PLAIN, 13));
        tfPass.setBorder(Tema.garisInput());
        tambahIsian(p, "Username", tfUser);
        tambahIsian(p, "Password", tfPass);
        p.add(catatan("Akun demo: " + Sesi.ADMIN_USER + " / " + Sesi.ADMIN_PASS));
        p.add(Box.createVerticalStrut(18));

        TombolBulat masuk = new TombolBulat("Masuk sebagai Admin", Color.WHITE, Tema.UNGU, Color.WHITE);
        lebarPenuh(masuk);
        masuk.addActionListener(e -> loginAdmin());
        tfPass.addActionListener(e -> loginAdmin());
        p.add(masuk);
        p.add(Box.createVerticalStrut(12));

        TombolBulat kembali = new TombolBulat("← Kembali ke login pembeli", WARNA_BAWAH, Color.WHITE, Color.WHITE);
        lebarPenuh(kembali);
        kembali.addActionListener(e -> gantiMode(PEMBELI));
        p.add(kembali);
        return p;
    }

    private void gantiMode(String mode) {
        kartu.show(isiKartu, mode);
        lblPesan.setText(" ");
        boolean admin = ADMIN.equals(mode);
        lblJudul.setText(admin ? "Login Admin" : "Masuk ke TiketHub");
        lblSub.setText(admin ? "Khusus panitia untuk mengelola data." : "Login untuk membeli tiket lebih cepat.");
        (admin ? tfUser : tfEmail).requestFocusInWindow();
    }

    // ======================================================================= aksi login
    private void loginPembeli() {
        String email = tfEmail.getText().trim();
        try {
            Pembeli p = cariPembeli(email);
            if (p == null) {                 // email baru: semua isian wajib valid
                p = new Pembeli(0, tfNama.getText().trim(), email, tfHp.getText().trim());
                p.validasi();
            }
            Sesi.loginPembeli(p);
            berhasil = true;
            dispose();
        } catch (IllegalArgumentException ex) {
            lblPesan.setText(ex.getMessage());
        } catch (SQLException ex) {
            Tema.error(this, ex);
        }
    }

    /** Cari pembeli lama berdasarkan email persis (tabel pembeli). */
    private static Pembeli cariPembeli(String email) throws SQLException {
        if (email.isEmpty()) return null;
        for (Object[] r : new PembeliDAO().cari(email)) {
            if (email.equalsIgnoreCase((String) r[2]))
                return new Pembeli((Integer) r[0], (String) r[1], (String) r[2], (String) r[3]);
        }
        return null;
    }

    private void loginAdmin() {
        if (Sesi.loginAdmin(tfUser.getText().trim(), new String(tfPass.getPassword()))) {
            berhasil = true;
            dispose();
        } else {
            lblPesan.setText("Username atau password admin salah.");
            tfPass.setText("");
        }
    }

    // ======================================================================= helper tampilan
    private static JPanel kolom() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(Tema.kosong(10, 0, 0, 0));
        return p;
    }

    private static void tambahIsian(JPanel p, String label, JComponent field) {
        JLabel l = Tema.label(label, Font.BOLD, 13, Color.WHITE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setPreferredSize(new Dimension(300, 36));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        p.add(Box.createVerticalStrut(10));
    }

    private static JLabel catatan(String teks) {
        JLabel l = Tema.label(teks, Font.ITALIC, 11.5f, new Color(0xEBD4FA));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static void lebarPenuh(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        c.setPreferredSize(new Dimension(300, 42));
        c.setFont(Tema.font(Font.BOLD, 14));
    }

    private static JComponent pemisah() {
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255, 255, 255, 120));
                int y = getHeight() / 2;
                g.drawLine(0, y, getWidth() / 2 - 26, y);
                g.drawLine(getWidth() / 2 + 26, y, getWidth(), y);
            }
        };
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        JLabel atau = Tema.label("atau", Font.PLAIN, 12, Color.WHITE);
        atau.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(atau, BorderLayout.CENTER);
        return p;
    }
}
