package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.model.Invoice;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.util.FormatUtil;
import com.kelompok3.rentalcamping.util.TanggalUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman penyewa untuk melihat riwayat sewa aktif/selesai atau status pengajuan.
 */
public class RiwayatPanel extends JPanel implements Refreshable {

    private final MainFrame induk;
    private final Penyewa penyewa;
    private final boolean pengajuan;
    private final DefaultTableModel model;
    private final JTable tabel;

    /**
     * Membuat halaman riwayat atau pengajuan.
     *
     * @param induk frame utama sebagai pemilik dialog invoice
     * @param penyewa akun penyewa yang sedang login
     * @param pengajuan true untuk menampilkan MENUNGGU/DITOLAK, false untuk DISEWA/SELESAI
     */
    public RiwayatPanel(MainFrame induk, Penyewa penyewa,
            boolean pengajuan) {
        this.induk = induk;
        this.penyewa = penyewa;
        this.pengajuan = pengajuan;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        String judul = pengajuan ? "Status Pengajuan" : "Riwayat Sewa";
        String deskripsi = pengajuan
                ? "Pantau transaksi yang menunggu persetujuan admin atau ditolak."
                : "Lihat transaksi yang sedang disewa dan yang sudah selesai.";
        add(Tema.headerHalaman(judul, deskripsi), BorderLayout.NORTH);

        JPanel kartu = Tema.kartu(pengajuan ? "Daftar pengajuan" : "Daftar transaksi");
        model = UiUtil.modelTabel(new String[]{
            "ID", "Status", "Tgl Sewa", "Lama", "Jatuh Tempo", "Tgl Kembali",
            "Total Sewa", "Denda", "Barang"
        });
        tabel = Tema.tabel(model);
        tabel.getColumnModel().getColumn(1).setCellRenderer(Tema.rendererStatus());
        JComboBox<String> filterStatus = new JComboBox<>(new String[]{
            "Semua Status", "MENUNGGU", "DISEWA", "DITOLAK", "SELESAI"
        });
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(new PencarianTabel(tabel, filterStatus, 1).panel("Status:"),
                BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        kartu.add(isiTabel, BorderLayout.CENTER);

        JButton invoice = Tema.tombolSekunder("Lihat Invoice");
        invoice.addActionListener(e -> lihatInvoice());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setBackground(Tema.KARTU);
        bawah.add(invoice);
        kartu.add(bawah, BorderLayout.SOUTH);

        add(kartu, BorderLayout.CENTER);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 18, 24));
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        for (Transaksi transaksi : penyewa.getRiwayat()) {
            StatusTransaksi status = transaksi.getStatus();
            boolean cocok = pengajuan
                    ? status == StatusTransaksi.MENUNGGU || status == StatusTransaksi.DITOLAK
                    : status == StatusTransaksi.DISEWA || status == StatusTransaksi.SELESAI;
            if (!cocok) {
                continue;
            }
            model.addRow(new Object[]{
                transaksi.getId(),
                status,
                TanggalUtil.formatTampil(transaksi.getTanggalSewa()),
                transaksi.getLamaSewa() + " hari",
                TanggalUtil.formatTampil(transaksi.getTanggalJatuhTempo()),
                TanggalUtil.formatTampil(transaksi.getTanggalKembali()),
                FormatUtil.formatRupiah(transaksi.hitungTotal()),
                FormatUtil.formatRupiah(transaksi.hitungDenda()),
                UiUtil.daftarNamaBarang(transaksi.getBarang())
            });
        }
    }

    private void lihatInvoice() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = String.valueOf(model.getValueAt(tabel.convertRowIndexToModel(baris), 0));
        for (Transaksi transaksi : penyewa.getRiwayat()) {
            if (transaksi.getId().equalsIgnoreCase(id)) {
                new InvoiceDialog(induk, new Invoice(transaksi)).setVisible(true);
                return;
            }
        }
    }
}
