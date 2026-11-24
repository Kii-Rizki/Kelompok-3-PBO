package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Penyewa;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

/**
 * Jendela utama GUI setelah pengguna berhasil login.
 * Menu disusun berdasarkan peran akun yang aktif.
 */
public class MainFrame extends JFrame {

    private final AplikasiRental aplikasi;
    private final JPanel konten = new JPanel(new CardLayout());
    private final List<JButton> tombolMenu = new ArrayList<>();

    /**
     * Membuat jendela utama untuk akun yang sedang login.
     *
     * @param aplikasi state aplikasi berisi akun aktif dan seluruh layanan
     */
    public MainFrame(AplikasiRental aplikasi) {
        this.aplikasi = aplikasi;
        Akun akun = aplikasi.getAkunAktif();
        if (akun == null) {
            throw new IllegalStateException("Tidak ada akun yang sedang login.");
        }

        setTitle("Rental Alat Camping - " + akun.getPeran());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluarAplikasi();
            }
        });
        setLayout(new BorderLayout());

        add(buatHeader(akun), BorderLayout.NORTH);
        add(buatSidebar(akun), BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);

        tambahHalaman("dashboard", new DashboardPanel(this, aplikasi));
        if (akun instanceof Penyewa penyewa) {
            tambahHalaman("katalog", new KatalogPanel(aplikasi, penyewa));
            tambahHalaman("keranjang", new KeranjangPanel(this, penyewa));
            tambahHalaman("riwayat", new RiwayatPanel(this, penyewa, false));
            tambahHalaman("pengajuan", new RiwayatPanel(this, penyewa, true));
        } else if (akun instanceof Admin admin) {
            tambahHalaman("barang", new BarangPanel(this, aplikasi, admin));
            tambahHalaman("transaksi", new TransaksiPanel(this, admin));
            tambahHalaman("pengembalian", new PengembalianPanel(this, admin));
            tambahHalaman("penyewa", new PenyewaPanel(admin));
        }

        setSize(1120, 720);
        setMinimumSize(new Dimension(680, 480));
        setLocationRelativeTo(null);
        tampilkanHalamanPertama();
    }

    private JPanel buatHeader(Akun akun) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Tema.HIJAU_HUTAN);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        javax.swing.ImageIcon logo = Gambar.logo(36);
        if (logo != null) {
            kiri.add(new JLabel(logo));
        }

        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Sistem Rental Alat Camping");
        judul.setFont(Tema.FONT_JUDUL_HEADER);
        judul.setForeground(Tema.KARTU);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Halo, " + akun.getNama() + " - " + akun.getPeran());
        sub.setFont(Tema.FONT);
        sub.setForeground(Tema.TEKS_PADA_GELAP);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(judul);
        teks.add(javax.swing.Box.createVerticalStrut(3));
        teks.add(sub);

        JButton keluar = new JButton("Logout");
        keluar.setFont(Tema.FONT_TEBAL);
        keluar.setForeground(Tema.KARTU);
        keluar.setBackground(Tema.HIJAU_HUTAN_MUDA);
        keluar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        keluar.setFocusPainted(false);
        keluar.setOpaque(true);
        keluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        keluar.addActionListener(e -> {
            aplikasi.logout();
            dispose();
            new LoginFrame(aplikasi).setVisible(true);
        });

        JButton tutup = Tema.tombol("Keluar", Tema.MERAH);
        tutup.setPreferredSize(new Dimension(92, 34));
        tutup.addActionListener(e -> keluarAplikasi());

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(keluar);
        kanan.add(tutup);
        header.add(kiri, BorderLayout.WEST);
        header.add(teks, BorderLayout.CENTER);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar(Akun akun) {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Tema.HIJAU_HUTAN_MUDA);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        JLabel label = new JLabel("MENU UTAMA");
        label.setFont(Tema.FONT_LABEL_MENU);
        label.setForeground(Tema.TEKS_SIDEBAR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 0));
        sidebar.add(label);

        tambahTombolMenu(sidebar, "Dashboard", "dashboard");
        if (akun instanceof Penyewa) {
            tambahTombolMenu(sidebar, "Katalog Barang", "katalog");
            tambahTombolMenu(sidebar, "Daftar Sewa", "keranjang");
            tambahTombolMenu(sidebar, "Riwayat Sewa", "riwayat");
            tambahTombolMenu(sidebar, "Status Pengajuan", "pengajuan");
        } else {
            tambahTombolMenu(sidebar, "Kelola Barang", "barang");
            tambahTombolMenu(sidebar, "Transaksi", "transaksi");
            tambahTombolMenu(sidebar, "Pengembalian", "pengembalian");
            tambahTombolMenu(sidebar, "Tambah Penyewa", "penyewa");
        }
        return sidebar;
    }

    private void tambahTombolMenu(JPanel sidebar, String teks, String kunci) {
        JButton tombol = new JButton(teks);
        tombol.setFont(Tema.FONT_TEBAL);
        tombol.setForeground(Tema.TOMBOL_SIDEBAR);
        tombol.setBackground(Tema.HIJAU_HUTAN_MUDA);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);
        tombol.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
        tombol.putClientProperty("kunci", kunci);
        tombol.addActionListener(e -> tampilkanHalaman(kunci));
        sidebar.add(tombol);
        sidebar.add(javax.swing.Box.createVerticalStrut(6));
        tombolMenu.add(tombol);
    }

    private void tambahHalaman(String kunci, JPanel panel) {
        konten.add(panel, kunci);
        if (panel instanceof Refreshable refreshable) {
            refreshable.muatUlang();
        }
    }

    private void tampilkanHalamanPertama() {
        String kunci = "dashboard";
        tampilkanHalaman(kunci);
    }

    /**
     * Menampilkan halaman berdasarkan kunci menu dan menyegarkan isinya.
     *
     * @param kunci kunci halaman yang akan ditampilkan
     */
    public void tampilkanHalaman(String kunci) {
        CardLayout kartu = (CardLayout) konten.getLayout();
        kartu.show(konten, kunci);
        for (JButton tombol : tombolMenu) {
            boolean aktif = kunci.equals(tombol.getClientProperty("kunci"));
            if (aktif) {
                tombol.setBackground(Tema.HIJAU_HUTAN_MUDA);
                tombol.setForeground(Tema.KARTU);
                tombol.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Tema.API),
                        BorderFactory.createEmptyBorder(10, 12, 10, 10)));
            } else {
                tombol.setBackground(Tema.HIJAU_HUTAN_MUDA);
                tombol.setForeground(Tema.TOMBOL_SIDEBAR);
                tombol.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
            }
        }
        for (Component komponen : konten.getComponents()) {
            if (komponen.isVisible() && komponen instanceof Refreshable refreshable) {
                refreshable.muatUlang();
            }
        }
    }

    private void keluarAplikasi() {
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Simpan perubahan dan tutup aplikasi?", "Keluar aplikasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            aplikasi.keluar();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + e.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
        dispose();
        System.exit(0);
    }

}
