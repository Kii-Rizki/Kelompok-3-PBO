package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Invoice;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.util.FormatUtil;
import com.kelompok3.rentalcamping.util.TanggalUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman admin untuk mengonfirmasi pengembalian barang dan menghitung denda.
 */
public class PengembalianPanel extends JPanel implements Refreshable {

    private final MainFrame induk;
    private final Admin admin;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final ArrayList<Transaksi> daftarDisewa = new ArrayList<>();

    /**
     * Membuat halaman pengembalian untuk admin.
     *
     * @param induk frame utama pemilik dialog
     * @param admin akun admin yang sedang login
     */
    public PengembalianPanel(MainFrame induk, Admin admin) {
        this.induk = induk;
        this.admin = admin;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Pengembalian",
                "Konfirmasi barang yang dikembalikan penyewa dan hitung denda keterlambatan."),
                BorderLayout.NORTH);

        JPanel kartu = Tema.kartu("Transaksi sedang disewa");
        model = UiUtil.modelTabel(new String[]{
            "ID", "Penyewa", "Tgl Sewa", "Jatuh Tempo", "Lama Sewa", "Total Sewa", "Barang"
        });
        tabel = Tema.tabel(model);
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(new PencarianTabel(tabel).panel(null), BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kartu.add(isiTabel, BorderLayout.CENTER);

        JButton konfirmasi = Tema.tombol("Konfirmasi Pengembalian", Tema.HIJAU_HUTAN_MUDA);
        konfirmasi.addActionListener(e -> bukaDialog());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksi.setBackground(Tema.KARTU);
        aksi.add(konfirmasi);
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
        daftarDisewa.clear();
        if (admin.getDaftarTransaksi() == null) {
            return;
        }
        daftarDisewa.addAll(admin.getDaftarTransaksi().getByStatus(StatusTransaksi.DISEWA));
        for (Transaksi t : daftarDisewa) {
            model.addRow(new Object[]{
                t.getId(),
                t.getPenyewa() != null ? t.getPenyewa().getNama() : "-",
                TanggalUtil.formatTampil(t.getTanggalSewa()),
                TanggalUtil.formatTampil(t.getTanggalJatuhTempo()),
                t.getLamaSewa() + " hari",
                FormatUtil.formatRupiah(t.hitungTotal()),
                UiUtil.daftarNamaBarang(t.getBarang())
            });
        }
    }

    private void bukaDialog() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang akan dikembalikan.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new DialogPengembalian(induk,
                daftarDisewa.get(tabel.convertRowIndexToModel(baris))).setVisible(true);
    }

    /**
     * Dialog untuk memasukkan tanggal kembali dan melihat pratinjau denda.
     */
    private class DialogPengembalian extends JDialog {

        private final Transaksi transaksi;
        private final JTextField tanggal = new JTextField(14);
        private final JLabel pratinjau = new JLabel(" ");

        DialogPengembalian(Window pemilik, Transaksi transaksi) {
            super(pemilik, "Konfirmasi Pengembalian - " + transaksi.getId(),
                    java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            this.transaksi = transaksi;
            tanggal.setText(TanggalUtil.formatTampil(LocalDate.now()));

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createEmptyBorder(20, 22, 12, 22));
            GridBagConstraints c = new GridBagConstraints();
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(5, 4, 5, 4);

            tambahBaris(form, c, 0, "ID Transaksi", new JLabel(transaksi.getId()));
            tambahBaris(form, c, 1, "Penyewa", new JLabel(
                    transaksi.getPenyewa() != null ? transaksi.getPenyewa().getNama() : "-"));
            tambahBaris(form, c, 2, "Jatuh tempo", new JLabel(
                    TanggalUtil.formatTampil(transaksi.getTanggalJatuhTempo())));
            tambahBaris(form, c, 3, "Tanggal kembali (dd-MM-yyyy)", tanggal);
            tambahBaris(form, c, 4, "Pratinjau denda", pratinjau);

            JButton simpan = Tema.tombol("Konfirmasi", Tema.HIJAU_DAUN);
            JButton batal = Tema.tombolSekunder("Batal");
            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            tombol.add(simpan);
            tombol.add(batal);
            c.gridx = 0;
            c.gridy = 5;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            form.add(tombol, c);

            simpan.addActionListener(e -> konfirmasi());
            batal.addActionListener(e -> dispose());
            tanggal.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    perbaruiPratinjau();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    perbaruiPratinjau();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    perbaruiPratinjau();
                }
            });
            perbaruiPratinjau();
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

        private void perbaruiPratinjau() {
            try {
                LocalDate tgl = TanggalUtil.parseInput(tanggal.getText());
                long terlambat = ChronoUnit.DAYS.between(transaksi.getTanggalJatuhTempo(), tgl);
                double denda = transaksi.hitungDenda(tgl);
                pratinjau.setText((terlambat > 0 ? terlambat + " hari terlambat - " : "Tepat waktu - ")
                        + FormatUtil.formatRupiah(denda));
                pratinjau.setForeground(terlambat > 0 ? Tema.MERAH : Tema.HIJAU_DAUN);
            } catch (InputTidakValidException e) {
                pratinjau.setText("Tanggal belum valid");
                pratinjau.setForeground(Tema.TEKS_SEKUNDER);
            }
        }

        private void konfirmasi() {
            LocalDate tgl;
            try {
                tgl = TanggalUtil.parseInput(tanggal.getText());
            } catch (InputTidakValidException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Input tidak valid",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                admin.konfirmasiKembali(transaksi, tgl);
                dispose();
                muatUlang();
                JOptionPane.showMessageDialog(induk,
                        "Pengembalian transaksi " + transaksi.getId() + " selesai.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                new InvoiceDialog(induk, new Invoice(transaksi)).setVisible(true);
            } catch (InputTidakValidException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
