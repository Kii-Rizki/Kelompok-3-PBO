package com.kelompok3.rentalcamping.exception;

/**
 * Kelas dasar untuk semua checked exception pada sistem rental alat camping.
 */
public class RentalException extends Exception {

    /**
     * Membuat instance RentalException dengan pesan kesalahan.
     *
     * @param pesan deskripsi kesalahan yang terjadi
     */
    public RentalException(String pesan) {
        super(pesan);
    }

    /**
     * Membuat instance RentalException dengan pesan kesalahan dan penyebabnya.
     *
     * @param pesan deskripsi kesalahan yang terjadi
     * @param penyebab exception asli yang menjadi penyebab kesalahan
     */
    public RentalException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
