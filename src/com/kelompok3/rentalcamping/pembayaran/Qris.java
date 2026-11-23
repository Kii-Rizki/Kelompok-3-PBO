package com.kelompok3.rentalcamping.pembayaran;

import com.kelompok3.rentalcamping.util.FormatUtil;

/**
 * Implementasi metode pembayaran melalui QRIS dengan biaya admin 0,7% dibulatkan.
 */
public class Qris implements Pembayaran {

    private static final double PERSEN_ADMIN = 0.007;

    /**
     * Membuat instance metode pembayaran QRIS.
     */
    public Qris() {
    }

    /**
     * Mengembalikan nama metode pembayaran QRIS.
     *
     * @return teks "QRIS"
     */
    @Override
    public String getNama() {
        return "QRIS";
    }

    @Override
    public String getKeterangan() {
        return "QRIS (admin 0,7%)";
    }

    /**
     * Menghitung biaya administrasi QRIS sebesar 0,7% dari total sewa yang dibulatkan.
     *
     * @param jumlah total biaya sewa sebelum biaya administrasi
     * @return biaya administrasi hasil pembulatan dalam rupiah
     */
    @Override
    public double hitungBiayaAdmin(double jumlah) {
        return Math.round(jumlah * PERSEN_ADMIN);
    }

    /**
     * Memproses pembayaran QRIS dan mengembalikan pesan konfirmasi.
     *
     * @param jumlah total nominal yang dibayarkan
     * @return pesan konfirmasi pembayaran
     */
    @Override
    public String prosesPembayaran(double jumlah) {
        return "Menampilkan kode QRIS. Pembayaran "
                + FormatUtil.formatRupiah(jumlah) + " diterima.";
    }
}
