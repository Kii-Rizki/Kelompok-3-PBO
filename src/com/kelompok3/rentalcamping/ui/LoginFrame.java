package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.exception.RentalException;
import com.kelompok3.rentalcamping.exception.LoginGagalException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Layar login GUI dengan batas tiga kali percobaan dan tombol bantuan akun demo.
 */
public class LoginFrame extends JFrame {

    private static final int MAKS_PERCOBAAN = 3;

    private final AplikasiRental aplikasi;
    private final JTextField fieldUsername = new JTextField(20);
    private final JPasswordField fieldPassword = new JPasswordField(20);
    private final JLabel labelPercobaan = new JLabel(" ");
    private int percobaan;

    /**
     * Membuat jendela login terkait state aplikasi tertentu.
     *
     * @param aplikasi state aplikasi yang dipakai untuk autentikasi
     */
    public LoginFrame(AplikasiRental aplikasi) {
        this.aplikasi = aplikasi;
        setTitle("Rental Alat Camping - Login");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                keluarAplikasi();
            }
        });
        setResizable(false);
        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatForm(), BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Tema.HIJAU_HUTAN);
        header.setPreferredSize(new Dimension(470, 128));
        header.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel kiri = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        javax.swing.ImageIcon logo = Gambar.logo(48);
        if (logo != null) {
            kiri.add(new JLabel(logo));
        }

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new javax.swing.BoxLayout(teks, javax.swing.BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Sistem Rental Alat Camping");
        judul.setFont(Tema.FONT_JUDUL_LOGIN);
        judul.setForeground(Tema.KARTU);
        judul.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Kelola sewa alat camping dengan lebih mudah");
        sub.setFont(Tema.FONT);
        sub.setForeground(Tema.TEKS_PADA_GELAP);
        sub.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        teks.add(judul);
        teks.add(javax.swing.Box.createVerticalStrut(6));
        teks.add(sub);

        header.add(kiri, BorderLayout.WEST);
        header.add(teks, BorderLayout.CENTER);
        return header;
    }

    private JPanel buatForm() {
        JPanel root = new JPanel(new BorderLayout(18, 0));
        root.setBackground(Tema.PASIR);
        root.setBorder(BorderFactory.createEmptyBorder(22, 30, 26, 30));

        javax.swing.ImageIcon ilustrasi = Gambar.ilustrasiLogin();
        if (ilustrasi != null) {
            JLabel gambar = new JLabel(ilustrasi);
            gambar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            root.add(gambar, BorderLayout.WEST);
        }

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Tema.KARTU);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS),
                BorderFactory.createEmptyBorder(22, 24, 20, 24)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 6, 0);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;

        JLabel petunjuk = new JLabel("Silakan masuk menggunakan akun Anda");
        petunjuk.setFont(Tema.FONT_SUBJUDUL);
        petunjuk.setForeground(Tema.HIJAU_HUTAN);
        card.add(petunjuk, c);

        c.gridwidth = 1;
        c.gridy = 1;
        c.insets = new Insets(14, 0, 4, 0);
        JLabel labelUser = new JLabel("Username");
        labelUser.setForeground(Tema.TEKS_SEKUNDER);
        card.add(labelUser, c);
        c.gridy = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        fieldUsername.setFont(Tema.FONT);
        card.add(fieldUsername, c);

        c.gridy = 3;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(2, 0, 4, 0);
        JLabel labelPass = new JLabel("Password");
        labelPass.setForeground(Tema.TEKS_SEKUNDER);
        card.add(labelPass, c);
        c.gridy = 4;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 0);
        fieldPassword.setFont(Tema.FONT);
        card.add(fieldPassword, c);

        c.gridy = 5;
        c.fill = GridBagConstraints.NONE;
        labelPercobaan.setFont(Tema.FONT);
        labelPercobaan.setForeground(Tema.TEKS_SEKUNDER);
        card.add(labelPercobaan, c);

        JButton masuk = Tema.tombol("Masuk", Tema.HIJAU_DAUN);
        masuk.setPreferredSize(new Dimension(180, 38));
        c.gridy = 6;
        c.insets = new Insets(8, 0, 12, 0);
        card.add(masuk, c);

        JPanel demo = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        demo.setBackground(Tema.KARTU);
        JButton isiAdmin = Tema.tombolSekunder("Isi akun admin");
        JButton isiPenyewa = Tema.tombolSekunder("Isi akun penyewa");
        JButton isiDemo = Tema.tombolSekunder("Isi data demo");
        isiAdmin.addActionListener(e -> {
            fieldUsername.setText("admin");
            fieldPassword.setText("admin123");
        });
        isiPenyewa.addActionListener(e -> {
            fieldUsername.setText("andi");
            fieldPassword.setText("andi123");
        });
        isiDemo.addActionListener(e -> {
            try {
                int jumlah = aplikasi.isiDataDemo();
                JOptionPane.showMessageDialog(this, jumlah > 0
                        ? jumlah + " transaksi contoh berhasil dimuat."
                        : "Data demo sudah tersedia, tidak ada yang ditambahkan.",
                        "Data Demo", JOptionPane.INFORMATION_MESSAGE);
            } catch (RentalException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        demo.add(isiAdmin);
        demo.add(isiPenyewa);
        demo.add(isiDemo);

        c.gridy = 7;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 8, 0);
        card.add(demo, c);

        String warnaKredensial = String.format("#%06x",
                Tema.TEKS_SEKUNDER.getRGB() & 0xFFFFFF);
        JLabel kredensial = new JLabel("<html><div style='text-align:center;color:"
                + warnaKredensial + "'>"
                + "Akun tersedia: admin/admin123, andi/andi123,<br>sari/sari123, budi/budi123, virzi/virzi123"
                + "</div></html>", SwingConstants.CENTER);
        kredensial.setFont(Tema.FONT_KECIL);
        c.gridy = 8;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(kredensial, c);

        root.add(card, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        bawah.setOpaque(false);
        JButton keluar = new JButton("Keluar aplikasi");
        keluar.setFont(Tema.FONT);
        keluar.setForeground(Tema.MERAH);
        keluar.setBorderPainted(false);
        keluar.setContentAreaFilled(false);
        keluar.setFocusPainted(false);
        keluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        keluar.addActionListener(e -> keluarAplikasi());
        bawah.add(keluar);
        root.add(bawah, BorderLayout.SOUTH);

        masuk.addActionListener(e -> prosesLogin());
        fieldPassword.addActionListener(e -> prosesLogin());
        fieldUsername.addActionListener(e -> fieldPassword.requestFocusInWindow());
        return root;
    }

    private void prosesLogin() {
        String username = fieldUsername.getText().trim();
        String password = new String(fieldPassword.getPassword());
        try {
            aplikasi.login(username, password);
            dispose();
            new MainFrame(aplikasi).setVisible(true);
        } catch (LoginGagalException e) {
            percobaan++;
            int sisa = MAKS_PERCOBAAN - percobaan;
            labelPercobaan.setText("Percobaan " + percobaan + "/" + MAKS_PERCOBAAN
                    + (sisa > 0 ? " - sisa " + sisa + " percobaan" : ""));
            fieldPassword.setText("");
            fieldPassword.requestFocusInWindow();
            if (sisa > 0) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Login gagal",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Login gagal " + MAKS_PERCOBAAN + " kali. Aplikasi akan ditutup.",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                dispose();
                keluarAplikasi();
            }
        }
    }

    private void keluarAplikasi() {
        try {
            aplikasi.keluar();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + e.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
        System.exit(0);
    }
}
