package com.kelompok3.rentalcamping.exception;

/**
 * Exception yang dilempar ketika input pengguna tidak valid, seperti bukan angka,
 * di luar rentang yang diizinkan, format tanggal salah, atau input kosong.
 */
public class InputTidakValidException extends RentalException {

    /**
     * Membuat instance InputTidakValidException dengan pesan kesalahan.
     *
     * @param pesan deskripsi kesalahan input
     */
    public InputTidakValidException(String pesan) {
        super(pesan);
    }
}
