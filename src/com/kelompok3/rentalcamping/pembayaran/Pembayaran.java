package com.kelompok3.rentalcamping.pembayaran;

/**
 * Interface kontrak untuk metode pembayaran pada sistem rental alat camping.
 */
public interface Pembayaran {

    /**
     * Mengembalikan nama metode pembayaran untuk ditampilkan pada menu dan invoice.
     *
     * @return nama metode pembayaran
     */
    String getNama();

    /**
     * Mengembalikan label metode pembayaran untuk ditampilkan pada combo box.
     * Implementasi bawaan memakai nama metode tanpa keterangan biaya admin.
     *
     * @return label lengkap metode pembayaran
     */
    default String getKeterangan() {
        return getNama();
    }

    /**
     * Menghitung biaya administrasi berdasarkan total biaya sewa.
     *
     * @param jumlah total biaya sewa sebelum biaya administrasi
     * @return biaya administrasi dalam rupiah
     */
    double hitungBiayaAdmin(double jumlah);

    /**
     * Memproses pembayaran dan mengembalikan pesan konfirmasi untuk ditampilkan GUI.
     *
     * @param jumlah total nominal yang dibayarkan (total sewa ditambah biaya admin)
     * @return pesan konfirmasi pembayaran
     */
    String prosesPembayaran(double jumlah);
}
