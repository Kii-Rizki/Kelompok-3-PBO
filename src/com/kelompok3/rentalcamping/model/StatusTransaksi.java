package com.kelompok3.rentalcamping.model;

/**
 * Enum yang merepresentasikan status transaksi penyewaan barang.
 */
public enum StatusTransaksi {
    /** Penyewa sudah membuat transaksi dan menunggu persetujuan admin. */
    MENUNGGU,
    /** Admin telah menerima transaksi dan barang sedang dalam masa sewa. */
    DISEWA,
    /** Admin telah mengonfirmasi pengembalian barang dan transaksi selesai. */
    SELESAI,
    /** Admin menolak pengajuan transaksi penyewaan. */
    DITOLAK
}
