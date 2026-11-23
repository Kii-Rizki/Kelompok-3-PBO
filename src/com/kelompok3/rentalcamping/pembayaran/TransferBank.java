package com.kelompok3.rentalcamping.pembayaran;

import com.kelompok3.rentalcamping.util.FormatUtil;

/**
 * Implementasi metode pembayaran melalui Transfer Bank dengan biaya admin flat Rp2.500.
 */
public class TransferBank implements Pembayaran {

    private static final double BIAYA_ADMIN_FLAT = 2500.0;

    /**
     * Membuat instance metode pembayaran Transfer Bank.
     */
    public TransferBank() {
    }

    /**
     * Mengembalikan nama metode pembayaran Transfer Bank.
     *
     * @return teks "Transfer Bank"
     */
    @Override
    public String getNama() {
        return "Transfer Bank";
    }

    @Override
    public String getKeterangan() {
        return "Transfer Bank (admin " + FormatUtil.formatRupiah(BIAYA_ADMIN_FLAT) + ")";
    }

    /**
     * Menghitung biaya administrasi flat untuk Transfer Bank sebesar Rp2.500.
     *
     * @param jumlah total biaya sewa sebelum biaya administrasi
     * @return biaya administrasi sebesar 2500.0
     */
    @Override
    public double hitungBiayaAdmin(double jumlah) {
        return BIAYA_ADMIN_FLAT;
    }

    /**
     * Memproses pembayaran Transfer Bank dan mengembalikan pesan konfirmasi.
     *
     * @param jumlah total nominal yang dibayarkan
     * @return pesan konfirmasi pembayaran
     */
    @Override
    public String prosesPembayaran(double jumlah) {
        return "Memproses pembayaran Transfer Bank. Pembayaran "
                + FormatUtil.formatRupiah(jumlah) + " diterima.";
    }
}
