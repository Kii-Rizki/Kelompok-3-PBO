package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman penyewa untuk melihat barang tersedia dan menambahnya ke daftar sewa.
 */
public class KatalogPanel extends JPanel implements Refreshable {

    private final AplikasiRental aplikasi;
    private final Penyewa penyewa;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JLabel kosong;
    private final PencarianTabel pencarian;

    /**
     * Membuat halaman katalog barang untuk penyewa tertentu.
     *
     * @param aplikasi state aplikasi
     * @param penyewa akun penyewa yang sedang login
     */
    public KatalogPanel(AplikasiRental aplikasi, Penyewa penyewa) {
        this.aplikasi = aplikasi;
        this.penyewa = penyewa;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Katalog Barang",
                "Pilih peralatan camping yang tersedia, lalu masukkan ke daftar sewa."),
                BorderLayout.NORTH);

        JPanel kartu = Tema.kartu("Barang tersedia");
        model = UiUtil.modelTabel(new String[]{
            "ID", "Nama Barang", "Kategori", "Tarif/Hari", "Denda/Hari", "Status"
        });
        tabel = Tema.tabel(model);
        tabel.getColumnModel().getColumn(2).setCellRenderer(Gambar.rendererKategori());
        tabel.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererStatus());
        kosong = UiUtil.labelKosong("Tidak ada barang yang cocok.");
        kosong.setVisible(false);
        JComboBox<String> filterKategori = new JComboBox<>(new String[]{
            "Semua Kategori", "Perlengkapan Dasar", "Perlengkapan Masak",
            "Perlengkapan Pendakian"
        });
        pencarian = new PencarianTabel(tabel, filterKategori, 2);
        pencarian.setLabelKosong(kosong);
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(pencarian.panel("Kategori:"), BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isiTabel.add(kosong, BorderLayout.SOUTH);
        kartu.add(isiTabel, BorderLayout.CENTER);
        add(kartu, BorderLayout.CENTER);

        JButton tambah = Tema.tombol("Tambah ke Daftar Sewa", Tema.HIJAU_DAUN);
        tambah.addActionListener(e -> tambahKeKeranjang());
        JLabel petunjuk = new JLabel("Kategori menentukan cara hitung biaya sewa dan denda.");
        petunjuk.setForeground(Tema.TEKS_SEKUNDER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Tema.PASIR);
        bawah.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 24, 18, 24));
        bawah.add(petunjuk, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksi.setOpaque(false);
        aksi.add(tambah);
        bawah.add(aksi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        if (penyewa.getDaftarBarang() == null) {
            pencarian.refresh();
            return;
        }
        for (Barang barang : penyewa.getDaftarBarang().getBarangTersedia()) {
            model.addRow(new Object[]{
                barang.getId(),
                barang.getNama(),
                barang.getNamaKategori(),
                FormatUtil.formatRupiah(barang.getTarifHarian()),
                FormatUtil.formatRupiah(barang.getTarifDenda()),
                barang.getStatus()
            });
        }
        pencarian.refresh();
    }

    private void tambahKeKeranjang() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(baris), 0));
        try {
            Barang target = aplikasi.getDaftarBarang().cariBarang(id);
            penyewa.getKeranjang().tambahBarang(target);
            JOptionPane.showMessageDialog(this,
                    target.getNama() + " berhasil ditambahkan ke daftar sewa.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            muatUlang();
        } catch (BarangTidakDitemukanException | BarangTidakTersediaException
                | InputTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
