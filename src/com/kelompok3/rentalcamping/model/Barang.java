package com.kelompok3.rentalcamping.model;

/**
 * Kelas dasar untuk semua barang yang bisa disewa.
 * Setiap kategori wajib menentukan cara hitung biaya, keterangan tambahan, dan tarif denda.
 */
public abstract class Barang implements DapatDisimpan {

    private String id;
    private String nama;
    private double tarifHarian;
    private StatusBarang status;

    /**
     * Membuat instance barang baru dengan status awal TERSEDIA.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa per hari dalam rupiah
     */
    public Barang(String id, String nama, double tarifHarian) {
        this(id, nama, tarifHarian, StatusBarang.TERSEDIA);
    }

    /**
     * Membuat instance barang dengan status tertentu.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa per hari dalam rupiah
     * @param status status ketersediaan barang
     */
    public Barang(String id, String nama, double tarifHarian, StatusBarang status) {
        this.id = id;
        this.nama = nama;
        this.tarifHarian = tarifHarian;
        this.status = status;
    }

    /**
     * Mengambil ID barang.
     *
     * @return ID barang
     */
    public String getId() {
        return id;
    }

    /**
     * Mengubah ID barang.
     *
     * @param id ID barang baru
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Mengambil nama barang.
     *
     * @return nama barang
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama barang.
     *
     * @param nama nama barang baru
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Mengambil tarif sewa harian barang.
     *
     * @return tarif harian dalam rupiah
     */
    public double getTarifHarian() {
        return tarifHarian;
    }

    /**
     * Mengubah tarif sewa harian barang.
     *
     * @param tarifHarian tarif harian baru dalam rupiah
     */
    public void setTarifHarian(double tarifHarian) {
        this.tarifHarian = tarifHarian;
    }

    /**
     * Mengambil status ketersediaan barang.
     *
     * @return status barang (TERSEDIA atau DISEWA)
     */
    public StatusBarang getStatus() {
        return status;
    }

    /**
     * Mengubah status ketersediaan barang.
     *
     * @param status status barang baru
     */
    public void setStatus(StatusBarang status) {
        this.status = status;
    }

    /**
     * Menghitung biaya dasar sewa tanpa biaya tambahan atau diskon.
     *
     * @param hari lama sewa dalam hari
     * @return hasil perkalian tarif harian dan jumlah hari
     */
    public double hitungBiayaDasar(int hari) {
        return tarifHarian * hari;
    }

    /**
     * Menghitung total biaya sewa barang termasuk tambahan atau diskon kategori.
     *
     * @param hari lama sewa dalam hari
     * @return total biaya sewa barang dalam rupiah
     */
    public abstract double hitungBiaya(int hari);

    /**
     * Mengambil teks keterangan biaya tambahan atau diskon untuk keperluan invoice.
     *
     * @param hari lama sewa dalam hari
     * @return keterangan tambahan atau "-" jika tidak ada
     */
    public abstract String getKeteranganTambahan(int hari);

    /**
     * Mengambil tarif denda keterlambatan per hari untuk kategori barang ini.
     *
     * @return tarif denda per hari dalam rupiah
     */
    public abstract double getTarifDenda();

    /**
     * Mengambil nama kategori barang untuk tampilan pengguna.
     *
     * @return nama kategori barang
     */
    public abstract String getNamaKategori();

    /**
     * Mengambil kode singkat kategori barang untuk format penyimpanan file.
     *
     * @return kode kategori (DASAR, MASAK, atau PENDAKIAN)
     */
    public abstract String getKodeKategori();

    /**
     * Mengubah data barang menjadi satu baris teks dengan pemisah "|".
     * Format: id|nama|kategori|tarifHarian|status.
     *
     * @return baris teks representasi barang
     */
    @Override
    public String keBaris() {
        return id + "|" + nama + "|" + getKodeKategori() + "|"
                + Math.round(tarifHarian) + "|" + status.name();
    }
}
