package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.Invoice;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.pembayaran.Pembayaran;
import com.kelompok3.rentalcamping.util.FormatUtil;
import com.kelompok3.rentalcamping.util.TanggalUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman penyewa untuk mengelola daftar sewa dan mengajukan transaksi.
 */
public class KeranjangPanel extends JPanel implements Refreshable {

    private final MainFrame induk;
    private final Penyewa penyewa;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JSpinner lamaSewa = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JTextField tanggalSewa = new JTextField(14);
    private final JComboBox<String> metodePembayaran =
            new JComboBox<>(UiUtil.daftarMetodePembayaran());
    private final JTextArea ringkasan = new JTextArea(5, 32);

    /**
     * Membuat halaman daftar sewa untuk penyewa tertentu.
     *
     * @param induk frame utama sebagai pemilik dialog invoice
     * @param penyewa akun penyewa yang sedang login
     */
    public KeranjangPanel(MainFrame induk, Penyewa penyewa) {
        this.induk = induk;
        this.penyewa = penyewa;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Daftar Sewa",
                "Periksa barang pilihan Anda, tentukan lama sewa, lalu ajukan transaksi."),
                BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.setBackground(Tema.PASIR);
        tengah.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel kartuAtas = Tema.kartu("Barang dalam daftar sewa");
        model = UiUtil.modelTabel(new String[]{
            "ID", "Nama Barang", "Kategori", "Tarif/Hari", "Denda/Hari"
        });
        tabel = Tema.tabel(model);
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(new PencarianTabel(tabel).panel(null), BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kartuAtas.add(isiTabel, BorderLayout.CENTER);

        JPanel aksiAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksiAtas.setBackground(Tema.KARTU);
        JButton hapus = Tema.tombolSekunder("Hapus terpilih");
        JButton kosongkan = Tema.tombolSekunder("Kosongkan");
        hapus.addActionListener(e -> hapusTerpilih());
        kosongkan.addActionListener(e -> {
            penyewa.getKeranjang().kosongkan();
            muatUlang();
        });
        aksiAtas.add(hapus);
        aksiAtas.add(kosongkan);
        kartuAtas.add(aksiAtas, BorderLayout.SOUTH);

        tengah.add(kartuAtas, BorderLayout.CENTER);
        tengah.add(buatForm(), BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatForm() {
        JPanel form = Tema.kartu("Pengajuan sewa");
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(Tema.KARTU);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 6, 4, 6);

        tanggalSewa.setText(TanggalUtil.formatTampil(LocalDate.now()));
        metodePembayaran.setModel(new DefaultComboBoxModel<>(UiUtil.daftarMetodePembayaran()));
        ringkasan.setEditable(false);
        ringkasan.setFont(Tema.FONT_RINGKASAN);
        ringkasan.setBackground(Tema.BARIS_SELANG);
        ringkasan.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        ringkasan.setLineWrap(true);
        ringkasan.setWrapStyleWord(true);

        tambahBaris(isi, c, 0, "Lama sewa (1-30 hari)", lamaSewa);
        tambahBaris(isi, c, 1, "Tanggal sewa (dd-MM-yyyy)", tanggalSewa);
        tambahBaris(isi, c, 2, "Metode pembayaran", metodePembayaran);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel labelRingkasan = new JLabel("Ringkasan biaya");
        labelRingkasan.setFont(Tema.FONT_TEBAL);
        labelRingkasan.setForeground(Tema.HIJAU_HUTAN);
        isi.add(labelRingkasan, c);

        c.gridy = 4;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;
        isi.add(new JScrollPane(ringkasan), c);

        JButton ajukan = Tema.tombol("Ajukan Transaksi", Tema.HIJAU_DAUN);
        ajukan.addActionListener(e -> ajukanTransaksi());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.setBackground(Tema.KARTU);
        tombol.add(ajukan);
        c.gridy = 5;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weighty = 0;
        isi.add(tombol, c);

        form.add(isi, BorderLayout.CENTER);
        form.setPreferredSize(new java.awt.Dimension(0, 300));

        lamaSewa.addChangeListener(e -> perbaruiRingkasan());
        metodePembayaran.addActionListener(e -> perbaruiRingkasan());
        tanggalSewa.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiRingkasan();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiRingkasan();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiRingkasan();
            }
        });
        perbaruiRingkasan();
        return form;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int baris,
            String label, java.awt.Component field) {
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        c.weighty = 0;
        c.gridx = 0;
        c.gridy = baris;
        JLabel judul = new JLabel(label);
        judul.setForeground(Tema.TEKS_SEKUNDER);
        panel.add(judul, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(field, c);
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        for (Barang barang : penyewa.getKeranjang().getBarang()) {
            model.addRow(new Object[]{
                barang.getId(),
                barang.getNama(),
                barang.getNamaKategori(),
                FormatUtil.formatRupiah(barang.getTarifHarian()),
                FormatUtil.formatRupiah(barang.getTarifDenda())
            });
        }
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        if (ringkasan == null) {
            return;
        }
        List<Barang> daftar = penyewa.getKeranjang().getBarang();
        if (daftar.isEmpty()) {
            ringkasan.setText("Daftar sewa masih kosong. Tambahkan barang dari halaman Katalog.");
            return;
        }
        int hari = (Integer) lamaSewa.getValue();
        LocalDate tanggal = bacaTanggal();
        Pembayaran bayar = metodePembayaranDipilih();
        if (tanggal == null) {
            ringkasan.setText("Tanggal sewa belum valid. Gunakan format dd-MM-yyyy.");
            return;
        }

        double totalSewa = 0;
        StringBuilder teks = new StringBuilder();
        teks.append("Tanggal sewa : ").append(TanggalUtil.formatTampil(tanggal)).append('\n');
        teks.append("Jatuh tempo  : ")
                .append(TanggalUtil.formatTampil(tanggal.plusDays(hari)))
                .append(" (").append(hari).append(" hari)\n\n");
        for (Barang barang : daftar) {
            double biaya = barang.hitungBiaya(hari);
            totalSewa += biaya;
            String keterangan = barang.getKeteranganTambahan(hari);
            String tambahan = "-".equals(keterangan) ? "" : " [" + keterangan + "]";
            teks.append("- ").append(barang.getNama()).append(" (").append(hari).append(" x ")
                    .append(FormatUtil.formatRupiah(barang.getTarifHarian())).append(") = ")
                    .append(FormatUtil.formatRupiah(biaya)).append(tambahan).append('\n');
        }
        double biayaAdmin = bayar.hitungBiayaAdmin(totalSewa);
        teks.append("\nTotal sewa   : ").append(FormatUtil.formatRupiah(totalSewa)).append('\n');
        teks.append("Biaya admin  : ").append(FormatUtil.formatRupiah(biayaAdmin))
                .append(" (").append(bayar.getNama()).append(")\n");
        teks.append("TOTAL BAYAR  : ")
                .append(FormatUtil.formatRupiah(totalSewa + biayaAdmin));
        ringkasan.setText(teks.toString());
        ringkasan.setCaretPosition(0);
    }

    private LocalDate bacaTanggal() {
        try {
            return TanggalUtil.parseInput(tanggalSewa.getText());
        } catch (InputTidakValidException e) {
            return null;
        }
    }

    private Pembayaran metodePembayaranDipilih() {
        return UiUtil.buatPembayaran(metodePembayaran.getSelectedIndex());
    }

    private void hapusTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang akan dihapus.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(baris), 0));
        try {
            penyewa.getKeranjang().hapusBarang(id);
            muatUlang();
        } catch (BarangTidakDitemukanException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ajukanTransaksi() {
        LocalDate tanggal = bacaTanggal();
        if (tanggal == null) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal sewa tidak valid. Gunakan format dd-MM-yyyy.",
                    "Input tidak valid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Ajukan transaksi ini? Status awal transaksi adalah MENUNGGU.",
                "Konfirmasi transaksi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Transaksi transaksi = penyewa.buatTransaksi(
                    (Integer) lamaSewa.getValue(), tanggal, metodePembayaranDipilih());
            new InvoiceDialog(induk, new Invoice(transaksi)).setVisible(true);
            muatUlang();
        } catch (InputTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
