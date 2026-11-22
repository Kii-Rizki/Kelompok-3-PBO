package com.kelompok3.rentalcamping.model;

/**
 * Interface untuk entitas yang dapat diserialisasi ke satu baris teks
 * guna keperluan penyimpanan pada file data.
 */
public interface DapatDisimpan {

    /**
     * Mengubah data objek menjadi satu baris teks dengan pemisah kolom standar.
     *
     * @return representasi objek dalam satu baris teks
     */
    String keBaris();
}
