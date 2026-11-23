package com.kelompok3.rentalcamping.exception;

/**
 * Exception yang dilempar ketika proses login gagal karena username atau password salah.
 */
public class LoginGagalException extends RentalException {

    /**
     * Membuat instance LoginGagalException dengan pesan kesalahan.
     *
     * @param pesan deskripsi kegagalan login
     */
    public LoginGagalException(String pesan) {
        super(pesan);
    }
}
