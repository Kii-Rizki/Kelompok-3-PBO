package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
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
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman admin untuk menerima, menolak, dan memantau seluruh transaksi sewa.
 */
public class TransaksiPanel extends JPanel implements Refreshable {

    private final MainFrame induk;
    private final Admin admin;
    private final DefaultTableModel modelMenunggu;
    private final DefaultTableModel modelSemua;
    private final JTable tabelMenunggu;
    private final JTable tabelSemua;
    private final ArrayList<Transaksi> daftarMenunggu = new ArrayList<>();
    private final ArrayList<Transaksi> daftarSemua = new ArrayList<>();

    /**
     * Membuat halaman transaksi untuk admin.
     *
     * @param induk frame utama pemilik dialog invoice
     * @param admin akun admin yang sedang login
     */
    public TransaksiPanel(MainFrame induk, Admin admin) {
        this.induk = induk;
        this.admin = admin;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Transaksi",
                "Setujui pengajuan penyewa atau tolak jika barang tidak tersedia."),
                BorderLayout.NORTH);

        JPanel kartuMenunggu = Tema.kartu("Menunggu persetujuan");
        modelMenunggu = UiUtil.modelTabel(new String[]{
            "ID", "Penyewa", "Tgl Sewa", "Lama", "Total Sewa", "Metode", "Barang"
        });
        tabelMenunggu = Tema.tabel(modelMenunggu);
        JPanel isiMenunggu = new JPanel(new BorderLayout());
        isiMenunggu.setBackground(Tema.KARTU);
        isiMenunggu.add(new PencarianTabel(tabelMenunggu).panel(null), BorderLayout.NORTH);
        isiMenunggu.add(new JScrollPane(tabelMenunggu), BorderLayout.CENTER);
        kartuMenunggu.add(isiMenunggu, BorderLayout.CENTER);

        JButton terima = Tema.tombol("Terima", Tema.HIJAU_DAUN);
        JButton tolak = Tema.tombol("Tolak", Tema.MERAH);
        terima.addActionListener(e -> terimaTransaksi());
        tolak.addActionListener(e -> tolakTransaksi());
        JPanel aksiMenunggu = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksiMenunggu.setBackground(Tema.KARTU);
        aksiMenunggu.add(terima);
        aksiMenunggu.add(tolak);
        kartuMenunggu.add(aksiMenunggu, BorderLayout.SOUTH);

        JPanel kartuSemua = Tema.kartu("Semua transaksi");
        modelSemua = UiUtil.modelTabel(new String[]{
            "ID", "Penyewa", "Status", "Tgl Sewa", "Total Sewa", "Denda", "Barang"
        });
        tabelSemua = Tema.tabel(modelSemua);
        tabelSemua.getColumnModel().getColumn(2).setCellRenderer(Tema.rendererStatus());
        JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            "Semua Status", "MENUNGGU", "DISEWA", "DITOLAK", "SELESAI"
        });
        JPanel isiSemua = new JPanel(new BorderLayout());
        isiSemua.setBackground(Tema.KARTU);
        isiSemua.add(new PencarianTabel(tabelSemua, filterStatus, 2).panel("Status:"),
                BorderLayout.NORTH);
        isiSemua.add(new JScrollPane(tabelSemua), BorderLayout.CENTER);
        kartuSemua.add(isiSemua, BorderLayout.CENTER);

        JButton invoice = Tema.tombolSekunder("Lihat Invoice");
        invoice.addActionListener(e -> lihatInvoice());
        JPanel aksiSemua = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        aksiSemua.setBackground(Tema.KARTU);
        aksiSemua.add(invoice);
        kartuSemua.add(aksiSemua, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.setBackground(Tema.PASIR);
        tengah.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 0);
        c.gridy = 0;
        c.weighty = 1;
        tengah.add(kartuMenunggu, c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 0, 0);
        tengah.add(kartuSemua, c);
        add(tengah, BorderLayout.CENTER);
    }

    @Override
    public void muatUlang() {
        modelMenunggu.setRowCount(0);
        modelSemua.setRowCount(0);
        daftarMenunggu.clear();
        daftarSemua.clear();
        if (admin.getDaftarTransaksi() == null) {
            return;
        }

        daftarMenunggu.addAll(admin.getDaftarTransaksi().getByStatus(StatusTransaksi.MENUNGGU));
        for (Transaksi t : daftarMenunggu) {
            modelMenunggu.addRow(new Object[]{
                t.getId(),
                t.getPenyewa() != null ? t.getPenyewa().getNama() : "-",
                TanggalUtil.formatTampil(t.getTanggalSewa()),
                t.getLamaSewa() + " hari",
                FormatUtil.formatRupiah(t.hitungTotal()),
                t.getPembayaran() != null ? t.getPembayaran().getNama() : "-",
                UiUtil.daftarNamaBarang(t.getBarang())
            });
        }

        daftarSemua.addAll(admin.getDaftarTransaksi().getTransaksi());
        for (Transaksi t : daftarSemua) {
            modelSemua.addRow(new Object[]{
                t.getId(),
                t.getPenyewa() != null ? t.getPenyewa().getNama() : "-",
                t.getStatus(),
                TanggalUtil.formatTampil(t.getTanggalSewa()),
                FormatUtil.formatRupiah(t.hitungTotal()),
                FormatUtil.formatRupiah(t.hitungDenda()),
                UiUtil.daftarNamaBarang(t.getBarang())
            });
        }
    }

    private void terimaTransaksi() {
        Transaksi target = transaksiMenungguTerpilih();
        if (target == null) {
            return;
        }
        try {
            admin.terimaTransaksi(target);
            JOptionPane.showMessageDialog(this,
                    "Transaksi " + target.getId() + " diterima. Status barang berubah menjadi DISEWA.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            new InvoiceDialog(induk, new Invoice(target)).setVisible(true);
            muatUlang();
        } catch (BarangTidakTersediaException | InputTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tolakTransaksi() {
        Transaksi target = transaksiMenungguTerpilih();
        if (target == null) {
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin menolak transaksi " + target.getId() + "?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            admin.tolakTransaksi(target);
            muatUlang();
            JOptionPane.showMessageDialog(this, "Transaksi " + target.getId() + " ditolak.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (InputTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Transaksi transaksiMenungguTerpilih() {
        int baris = tabelMenunggu.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin diproses.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return daftarMenunggu.get(tabelMenunggu.convertRowIndexToModel(baris));
    }

    private void lihatInvoice() {
        int baris = tabelSemua.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new InvoiceDialog(induk, new Invoice(
                daftarSemua.get(tabelSemua.convertRowIndexToModel(baris)))).setVisible(true);
    }
}
