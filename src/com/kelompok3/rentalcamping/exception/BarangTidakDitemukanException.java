package com.kelompok3.rentalcamping.exception;

/**
 * Exception yang dilempar ketika ID barang yang dicari tidak ditemukan di daftar.
 */
public class BarangTidakDitemukanException extends RentalException {

    /**
     * Membuat instance BarangTidakDitemukanException dengan pesan kesalahan.
     *
     * @param pesan deskripsi barang yang tidak ditemukan
     */
    public BarangTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
