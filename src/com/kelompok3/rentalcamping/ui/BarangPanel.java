package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.PerlengkapanDasar;
import com.kelompok3.rentalcamping.model.PerlengkapanMasak;
import com.kelompok3.rentalcamping.model.PerlengkapanPendakian;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman admin untuk menambah, mengedit, dan menghapus barang sewa.
 */
public class BarangPanel extends JPanel implements Refreshable {

    private static final String[] KATEGORI = {
        "Perlengkapan Dasar", "Perlengkapan Masak", "Perlengkapan Pendakian"
    };
    private static final String[] KODE_KATEGORI = {"DASAR", "MASAK", "PENDAKIAN"};

    private final MainFrame induk;
    private final AplikasiRental aplikasi;
    private final Admin admin;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JLabel kosong;
    private final PencarianTabel pencarian;

    /**
     * Membuat halaman kelola barang untuk admin.
     *
     * @param induk frame utama pemilik dialog
     * @param aplikasi state aplikasi
     * @param admin akun admin yang sedang login
     */
    public BarangPanel(MainFrame induk, AplikasiRental aplikasi, Admin admin) {
        this.induk = induk;
        this.aplikasi = aplikasi;
        this.admin = admin;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Kelola Barang",
                "Tambah, ubah, atau hapus peralatan camping beserta tarif sewa dan dendanya."),
                BorderLayout.NORTH);

        JPanel kartu = Tema.kartu("Daftar seluruh barang");
        model = UiUtil.modelTabel(new String[]{
            "ID", "Nama Barang", "Kategori", "Tarif/Hari", "Denda/Hari", "Status"
        });
        tabel = Tema.tabel(model);
        tabel.getColumnModel().getColumn(2).setCellRenderer(Gambar.rendererKategori());
        tabel.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererStatus());
        kosong = UiUtil.labelKosong("Tidak ada barang yang cocok.");
        kosong.setVisible(false);
        JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            "Semua Status", "TERSEDIA", "DISEWA"
        });
        pencarian = new PencarianTabel(tabel, filterStatus, 5);
        pencarian.setLabelKosong(kosong);
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(pencarian.panel("Status:"), BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isiTabel.add(kosong, BorderLayout.SOUTH);
        kartu.add(isiTabel, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksi.setBackground(Tema.KARTU);
        JButton tambah = Tema.tombol("Tambah Barang", Tema.HIJAU_DAUN);
        JButton edit = Tema.tombolSekunder("Edit");
        JButton hapus = Tema.tombolSekunder("Hapus");
        tambah.addActionListener(e -> tampilkanDialog(false));
        edit.addActionListener(e -> tampilkanDialog(true));
        hapus.addActionListener(e -> hapusBarang());
        aksi.add(tambah);
        aksi.add(edit);
        aksi.add(hapus);
        kartu.add(aksi, BorderLayout.SOUTH);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setBackground(Tema.PASIR);
        pembungkus.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        pembungkus.add(kartu, BorderLayout.CENTER);
        add(pembungkus, BorderLayout.CENTER);
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        if (admin.getDaftarBarang() == null) {
            pencarian.refresh();
            return;
        }
        for (Barang barang : admin.getDaftarBarang().getBarang()) {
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

    private void tampilkanDialog(boolean edit) {
        int baris = tabel.getSelectedRow();
        if (edit && baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang akan diedit.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int barisModel = baris < 0 ? -1 : tabel.convertRowIndexToModel(baris);
        new DialogBarang(induk, edit, barisModel).setVisible(true);
    }

    private void hapusBarang() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang akan dihapus.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(baris), 0));
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus barang " + id + "?", "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            admin.getDaftarBarang().hapusBarang(id);
            aplikasi.getPenyimpananData().simpanSemua();
            muatUlang();
            JOptionPane.showMessageDialog(this, "Barang " + id + " berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (BarangTidakDitemukanException | BarangTidakTersediaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Barang buatBarang(String kode, String id, String nama, double tarif) {
        switch (kode) {
            case "DASAR":
                return new PerlengkapanDasar(id, nama, tarif);
            case "MASAK":
                return new PerlengkapanMasak(id, nama, tarif);
            default:
                return new PerlengkapanPendakian(id, nama, tarif);
        }
    }

    /**
     * Dialog formulir tambah/edit barang.
     */
    private class DialogBarang extends JDialog {

        private final boolean edit;
        private final String idBarang;
        private final JComboBox<String> kategori = new JComboBox<>(KATEGORI);
        private final JTextField nama = new JTextField(20);
        private final JTextField tarif = new JTextField(12);

        DialogBarang(Window pemilik, boolean edit, int barisTerpilih) {
            super(pemilik, edit ? "Edit Barang" : "Tambah Barang",
                    java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            this.edit = edit;
            this.idBarang = edit
                    ? String.valueOf(model.getValueAt(barisTerpilih, 0)) : null;

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(20, 22, 12, 22));
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(6, 4, 6, 4);

            if (edit) {
                String namaKategori = String.valueOf(model.getValueAt(barisTerpilih, 2));
                for (int i = 0; i < KATEGORI.length; i++) {
                    if (KATEGORI[i].equalsIgnoreCase(namaKategori)) {
                        kategori.setSelectedIndex(i);
                        break;
                    }
                }
                kategori.setEnabled(false);
                nama.setText(String.valueOf(model.getValueAt(barisTerpilih, 1)));
                double tarifAwal = 0;
                for (Barang item : admin.getDaftarBarang().getBarang()) {
                    if (item.getId().equalsIgnoreCase(idBarang)) {
                        tarifAwal = item.getTarifHarian();
                        break;
                    }
                }
                tarif.setText(String.valueOf(Math.round(tarifAwal)));
            } else {
                kategori.setModel(new DefaultComboBoxModel<>(KATEGORI));
            }

            tambahBaris(form, c, 0, "Kategori", kategori);
            tambahBaris(form, c, 1, "Nama barang", nama);
            tambahBaris(form, c, 2, "Tarif harian (Rp)", tarif);

            JButton simpan = Tema.tombol("Simpan", Tema.HIJAU_DAUN);
            JButton batal = Tema.tombolSekunder("Batal");
            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            tombol.add(simpan);
            tombol.add(batal);
            c.gridx = 0;
            c.gridy = 3;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            form.add(tombol, c);

            simpan.addActionListener(e -> simpan());
            batal.addActionListener(e -> dispose());
            add(form, BorderLayout.CENTER);
            pack();
            setLocationRelativeTo(pemilik);
        }

        private void tambahBaris(JPanel panel, GridBagConstraints c, int baris,
                String label, java.awt.Component field) {
            c.gridwidth = 1;
            c.fill = GridBagConstraints.NONE;
            c.gridx = 0;
            c.gridy = baris;
            JLabel judul = new JLabel(label);
            judul.setForeground(Tema.TEKS_SEKUNDER);
            panel.add(judul, c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(field, c);
        }

        private void simpan() {
            double tarifHarian;
            try {
                tarifHarian = Double.parseDouble(tarif.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Tarif harus berupa angka.",
                        "Input tidak valid", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                if (edit) {
                    admin.getDaftarBarang().editBarang(idBarang, nama.getText(), tarifHarian);
                } else {
                    String kode = KODE_KATEGORI[kategori.getSelectedIndex()];
                    String id = admin.getDaftarBarang().buatIdBaru();
                    admin.getDaftarBarang().tambahBarang(
                            buatBarang(kode, id, nama.getText(), tarifHarian));
                }
                aplikasi.getPenyimpananData().simpanSemua();
                muatUlang();
                dispose();
                JOptionPane.showMessageDialog(induk,
                        edit ? "Data barang berhasil diperbarui."
                                : "Barang baru berhasil ditambahkan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (InputTidakValidException | BarangTidakDitemukanException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
