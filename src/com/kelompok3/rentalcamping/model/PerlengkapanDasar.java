package com.kelompok3.rentalcamping.model;

/**
 * Representasi barang kategori Perlengkapan Dasar (seperti tenda dan matras).
 * Tarif dihitung lurus berdasarkan tarif harian tanpa biaya tambahan dan denda Rp15.000/hari.
 */
public class PerlengkapanDasar extends Barang {

    private static final double TARIF_DENDA = 15000.0;

    /**
     * Membuat instance perlengkapan dasar baru dengan status awal TERSEDIA.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     */
    public PerlengkapanDasar(String id, String nama, double tarifHarian) {
        super(id, nama, tarifHarian);
    }

    /**
     * Membuat instance perlengkapan dasar dengan status tertentu.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     * @param status status ketersediaan barang
     */
    public PerlengkapanDasar(String id, String nama, double tarifHarian, StatusBarang status) {
        super(id, nama, tarifHarian, status);
    }

    /**
     * Menghitung biaya sewa perlengkapan dasar sebesar tarif harian dikali lama sewa.
     *
     * @param hari lama sewa dalam hari
     * @return total biaya sewa dalam rupiah
     */
    @Override
    public double hitungBiaya(int hari) {
        return hitungBiayaDasar(hari);
    }

    /**
     * Mengembalikan keterangan tambahan untuk perlengkapan dasar (tidak ada tambahan).
     *
     * @param hari lama sewa dalam hari
     * @return "-" karena tidak ada biaya tambahan maupun diskon
     */
    @Override
    public String getKeteranganTambahan(int hari) {
        return "-";
    }

    /**
     * Mengembalikan tarif denda keterlambatan per hari sebesar Rp15.000.
     *
     * @return tarif denda 15000.0
     */
    @Override
    public double getTarifDenda() {
        return TARIF_DENDA;
    }

    /**
     * Mengembalikan nama kategori untuk tampilan.
     *
     * @return "Perlengkapan Dasar"
     */
    @Override
    public String getNamaKategori() {
        return "Perlengkapan Dasar";
    }

    /**
     * Mengembalikan kode kategori untuk penyimpanan file.
     *
     * @return "DASAR"
     */
    @Override
    public String getKodeKategori() {
        return "DASAR";
    }
}
