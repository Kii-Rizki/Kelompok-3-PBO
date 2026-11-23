package com.kelompok3.rentalcamping.pembayaran;

import com.kelompok3.rentalcamping.util.FormatUtil;

/**
 * Implementasi metode pembayaran Tunai tanpa biaya administrasi.
 */
public class Tunai implements Pembayaran {

    /**
     * Membuat instance metode pembayaran Tunai.
     */
    public Tunai() {
    }

    /**
     * Mengembalikan nama metode pembayaran Tunai.
     *
     * @return teks "Tunai"
     */
    @Override
    public String getNama() {
        return "Tunai";
    }

    @Override
    public String getKeterangan() {
        return "Tunai (tanpa biaya admin)";
    }

    /**
     * Menghitung biaya administrasi untuk pembayaran Tunai sebesar Rp0.
     *
     * @param jumlah total biaya sewa sebelum biaya administrasi
     * @return biaya administrasi sebesar 0.0
     */
    @Override
    public double hitungBiayaAdmin(double jumlah) {
        return 0.0;
    }

    /**
     * Memproses pembayaran Tunai dan mengembalikan pesan konfirmasi.
     *
     * @param jumlah total nominal yang dibayarkan
     * @return pesan konfirmasi pembayaran
     */
    @Override
    public String prosesPembayaran(double jumlah) {
        return "Menerima pembayaran Tunai di tempat. Pembayaran "
                + FormatUtil.formatRupiah(jumlah) + " diterima.";
    }
}
