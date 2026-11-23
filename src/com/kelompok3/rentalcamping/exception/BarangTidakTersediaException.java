package com.kelompok3.rentalcamping.exception;

/**
 * Exception yang dilempar ketika barang berstatus DISEWA dicoba untuk dimasukkan
 * ke keranjang, diterima pada transaksi oleh admin, atau dihapus.
 */
public class BarangTidakTersediaException extends RentalException {

    /**
     * Membuat instance BarangTidakTersediaException dengan pesan kesalahan.
     *
     * @param pesan deskripsi ketidaktersediaan barang
     */
    public BarangTidakTersediaException(String pesan) {
        super(pesan);
    }
}
