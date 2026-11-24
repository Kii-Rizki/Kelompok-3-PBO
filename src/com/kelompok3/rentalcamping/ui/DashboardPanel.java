package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.exception.RentalException;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.StatusBarang;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Halaman awal yang menampilkan ringkasan kondisi sistem dan pintasan menu.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final MainFrame induk;
    private final AplikasiRental aplikasi;
    private final JLabel[] nilai = new JLabel[6];

    /**
     * Membuat dashboard untuk akun yang sedang login.
     *
     * @param induk frame utama pemilik pintasan menu
     * @param aplikasi state aplikasi yang dibaca datanya
     */
    public DashboardPanel(MainFrame induk, AplikasiRental aplikasi) {
        this.induk = induk;
        this.aplikasi = aplikasi;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        Akun akun = aplikasi.getAkunAktif();
        boolean admin = akun instanceof Admin;
        add(Tema.headerHalaman("Dashboard",
                admin ? "Ringkasan seluruh barang, transaksi, dan pendapatan rental."
                        : "Ringkasan barang tersedia dan status sewa Anda."),
                BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Tema.PASIR);
        isi.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));

        JPanel kartuStatistik = new JPanel(new GridLayout(0, 2, 14, 14));
        kartuStatistik.setBackground(Tema.PASIR);
        String[] judul = admin
                ? new String[]{"Total Barang", "Barang Tersedia", "Sedang Disewa",
                    "Menunggu Persetujuan", "Total Nilai Sewa", "Total Denda"}
                : new String[]{"Barang Tersedia", "Dalam Daftar Sewa",
                    "Menunggu Persetujuan", "Sedang Disewa", "Sewa Selesai",
                    "Total Pengeluaran"};
        for (int i = 0; i < nilai.length; i++) {
            JPanel kartu = Tema.kartu(judul[i]);
            nilai[i] = new JLabel("-");
            nilai[i].setFont(Tema.FONT_ANGKA);
            nilai[i].setForeground(Tema.HIJAU_HUTAN);
            nilai[i].setBorder(BorderFactory.createEmptyBorder(10, 2, 4, 2));
            kartu.add(nilai[i], BorderLayout.CENTER);
            kartuStatistik.add(kartu);
        }

        JPanel pintasan = Tema.kartu("Akses cepat");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        tombol.setBackground(Tema.KARTU);
        if (admin) {
            tambahPintasan(tombol, "Kelola Barang", "barang");
            tambahPintasan(tombol, "Transaksi", "transaksi");
            tambahPintasan(tombol, "Pengembalian", "pengembalian");
            tambahPintasan(tombol, "Tambah Penyewa", "penyewa");
            JButton demo = Tema.tombolSekunder("Muat data demo");
            demo.addActionListener(e -> muatDataDemo());
            tombol.add(demo);
        } else {
            tambahPintasan(tombol, "Katalog Barang", "katalog");
            tambahPintasan(tombol, "Daftar Sewa", "keranjang");
            tambahPintasan(tombol, "Riwayat Sewa", "riwayat");
            tambahPintasan(tombol, "Status Pengajuan", "pengajuan");
        }
        pintasan.add(tombol, BorderLayout.CENTER);

        isi.add(new JScrollPane(kartuStatistik), BorderLayout.CENTER);
        isi.add(pintasan, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
    }

    private void tambahPintasan(JPanel wadah, String teks, String kunci) {
        JButton tombol = Tema.tombolSekunder(teks);
        tombol.addActionListener(e -> induk.tampilkanHalaman(kunci));
        wadah.add(tombol);
    }

    private void muatDataDemo() {
        try {
            int jumlah = aplikasi.isiDataDemo();
            muatUlang();
            JOptionPane.showMessageDialog(this, jumlah > 0
                    ? jumlah + " transaksi contoh berhasil dimuat."
                    : "Data demo sudah tersedia, tidak ada yang ditambahkan.",
                    "Data Demo", JOptionPane.INFORMATION_MESSAGE);
        } catch (RentalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void muatUlang() {
        if (aplikasi.isAdmin()) {
            muatAdmin();
        } else if (aplikasi.isPenyewa()) {
            muatPenyewa();
        }
    }

    private void muatAdmin() {
        int total = aplikasi.getDaftarBarang().getBarang().size();
        int tersedia = aplikasi.getDaftarBarang().getBarangTersedia().size();
        int disewa = 0;
        for (Barang barang : aplikasi.getDaftarBarang().getBarang()) {
            if (barang.getStatus() == StatusBarang.DISEWA) {
                disewa++;
            }
        }
        int menunggu = aplikasi.getDaftarTransaksi()
                .getByStatus(StatusTransaksi.MENUNGGU).size();
        double omzet = 0;
        double denda = 0;
        for (Transaksi transaksi : aplikasi.getDaftarTransaksi().getTransaksi()) {
            if (transaksi.getStatus() == StatusTransaksi.DISEWA
                    || transaksi.getStatus() == StatusTransaksi.SELESAI) {
                omzet += transaksi.hitungTotal() + transaksi.hitungBiayaAdmin();
            }
            denda += transaksi.hitungDenda();
        }
        nilai[0].setText(String.valueOf(total));
        nilai[1].setText(String.valueOf(tersedia));
        nilai[2].setText(String.valueOf(disewa));
        nilai[3].setText(String.valueOf(menunggu));
        nilai[4].setText(FormatUtil.formatRupiah(omzet));
        nilai[5].setText(FormatUtil.formatRupiah(denda));
    }

    private void muatPenyewa() {
        Penyewa penyewa = (Penyewa) aplikasi.getAkunAktif();
        int tersedia = aplikasi.getDaftarBarang().getBarangTersedia().size();
        int keranjang = penyewa.getKeranjang().getBarang().size();
        int menunggu = 0;
        int disewa = 0;
        int selesai = 0;
        double pengeluaran = 0;
        for (Transaksi transaksi : penyewa.getRiwayat()) {
            StatusTransaksi status = transaksi.getStatus();
            if (status == StatusTransaksi.MENUNGGU) {
                menunggu++;
            } else if (status == StatusTransaksi.DISEWA) {
                disewa++;
            } else if (status == StatusTransaksi.SELESAI) {
                selesai++;
            }
            if (status == StatusTransaksi.DISEWA || status == StatusTransaksi.SELESAI) {
                pengeluaran += transaksi.hitungTotal() + transaksi.hitungBiayaAdmin()
                        + transaksi.hitungDenda();
            }
        }
        nilai[0].setText(String.valueOf(tersedia));
        nilai[1].setText(String.valueOf(keranjang));
        nilai[2].setText(String.valueOf(menunggu));
        nilai[3].setText(String.valueOf(disewa));
        nilai[4].setText(String.valueOf(selesai));
        nilai[5].setText(FormatUtil.formatRupiah(pengeluaran));
    }
}
