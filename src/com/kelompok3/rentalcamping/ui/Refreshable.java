package com.kelompok3.rentalcamping.ui;

/**
 * Kontrak bagi panel yang datanya perlu dimuat ulang saat panel ditampilkan.
 */
public interface Refreshable {

    /**
     * Memuat ulang data tabel atau form dari layanan aplikasi.
     */
    void muatUlang();
}
