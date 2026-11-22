package com.kelompok3.rentalcamping.model;

/**
 * Enum yang merepresentasikan status ketersediaan barang rental.
 */
public enum StatusBarang {
    /** Barang tersedia dan dapat dimasukkan ke daftar sewa. */
    TERSEDIA,
    /** Barang sedang disewa dan tidak tersedia untuk disewa penyewa lain. */
    DISEWA
}
