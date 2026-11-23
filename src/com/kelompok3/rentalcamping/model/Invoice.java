package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.util.FormatUtil;
import com.kelompok3.rentalcamping.util.TanggalUtil;

/**
 * Kelas yang merepresentasikan invoice transaksi rental.
 * Invoice disajikan sebagai teks agar dapat ditampilkan pada dialog GUI atau dicetak.
 */
public class Invoice {

    private static final String GARIS_TEBAL = "==================================================";
    private static final String GARIS_TIPIS = "--------------------------------------------------";

    private Transaksi transaksi;
    private double total;
    private double denda;

    /**
     * Membuat objek Invoice berdasarkan data transaksi yang diberikan.
     *
     * @param transaksi objek transaksi yang akan dibuatkan invoicenya
     */
    public Invoice(Transaksi transaksi) {
        setTransaksi(transaksi);
    }

    /**
     * Mengambil objek transaksi yang terkait dengan invoice ini.
     *
     * @return objek Transaksi
     */
    public Transaksi getTransaksi() {
        return transaksi;
    }

    /**
     * Mengubah objek transaksi pada invoice ini dan menghitung ulang total serta denda.
     *
     * @param transaksi objek Transaksi baru
     */
    public void setTransaksi(Transaksi transaksi) {
        this.transaksi = transaksi;
        hitungUlang();
    }

    private void hitungUlang() {
        this.denda = transaksi != null ? transaksi.hitungDenda() : 0.0;
        this.total = transaksi != null
                ? transaksi.hitungTotal() + transaksi.hitungBiayaAdmin() + this.denda
                : 0.0;
    }

    /**
     * Mengambil nilai total keseluruhan pada invoice (sewa + admin + denda).
     *
     * @return total tagihan dalam rupiah
     */
    public double getTotal() {
        return total;
    }

    /**
     * Mengambil nilai denda keterlambatan pada invoice ini.
     *
     * @return denda dalam rupiah
     */
    public double getDenda() {
        return denda;
    }

    /**
     * Menyusun rincian invoice menjadi teks siap tampil pada GUI atau cetak.
     *
     * @return teks invoice lengkap, atau string kosong jika transaksi null
     */
    public String keString() {
        if (transaksi == null) {
            return "";
        }
        hitungUlang();
        double totalSewa = transaksi.hitungTotal();
        double biayaAdmin = transaksi.hitungBiayaAdmin();

        String namaPenyewa = transaksi.getPenyewa() != null ? transaksi.getPenyewa().getNama() : "-";
        String namaPembayaran = transaksi.getPembayaran() != null
                ? transaksi.getPembayaran().getNama()
                : "-";
        int lamaSewa = transaksi.getLamaSewa();

        StringBuilder teks = new StringBuilder();
        teks.append(GARIS_TEBAL).append('\n');
        teks.append("              INVOICE RENTAL CAMPING\n");
        teks.append(GARIS_TEBAL).append('\n');
        teks.append("No Invoice    : INV-").append(transaksi.getId()).append('\n');
        teks.append("Penyewa       : ").append(namaPenyewa).append('\n');
        teks.append("Tanggal Sewa  : ")
                .append(TanggalUtil.formatTampil(transaksi.getTanggalSewa())).append('\n');
        teks.append("Jatuh Tempo   : ")
                .append(TanggalUtil.formatTampil(transaksi.getTanggalJatuhTempo()))
                .append(" (").append(lamaSewa).append(" hari)\n");
        if (transaksi.getTanggalKembali() != null) {
            teks.append("Tgl Kembali   : ")
                    .append(TanggalUtil.formatTampil(transaksi.getTanggalKembali())).append('\n');
        }
        teks.append("Pembayaran    : ").append(namaPembayaran).append('\n');
        teks.append(GARIS_TIPIS).append('\n');

        for (Barang item : transaksi.getBarang()) {
            String namaItem = item.getNama();
            if (namaItem.length() > 23) {
                namaItem = namaItem.substring(0, 20) + "...";
            }
            String tarifTeks = FormatUtil.formatRupiah(item.getTarifHarian());
            String biayaDasarTeks = FormatUtil.formatRupiah(item.hitungBiayaDasar(lamaSewa));
            teks.append(String.format("%-23s %2d x %-9s %11s%n",
                    namaItem, lamaSewa, tarifTeks, biayaDasarTeks));

            String keterangan = item.getKeteranganTambahan(lamaSewa);
            if (!"-".equals(keterangan)) {
                double selisih = item.hitungBiaya(lamaSewa) - item.hitungBiayaDasar(lamaSewa);
                int posisiSpasiTerakhir = keterangan.lastIndexOf(' ');
                String labelTambahan = posisiSpasiTerakhir > 0
                        ? keterangan.substring(0, posisiSpasiTerakhir)
                        : keterangan;
                teks.append(String.format("   %-35s %11s%n",
                        labelTambahan, FormatUtil.formatRupiah(selisih)));
            }
        }

        teks.append(GARIS_TIPIS).append('\n');
        teks.append(String.format("%-38s %11s%n", "Total Sewa", FormatUtil.formatRupiah(totalSewa)));
        teks.append(String.format("%-38s %11s%n",
                "Biaya Admin (" + namaPembayaran + ")", FormatUtil.formatRupiah(biayaAdmin)));
        teks.append(String.format("%-38s %11s%n", "Denda", FormatUtil.formatRupiah(denda)));
        teks.append(GARIS_TIPIS).append('\n');
        teks.append(String.format("%-38s %11s%n", "TOTAL", FormatUtil.formatRupiah(total)));
        teks.append(GARIS_TEBAL).append('\n');
        return teks.toString();
    }
}
