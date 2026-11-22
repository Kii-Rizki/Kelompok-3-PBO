package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.util.FormatUtil;

/**
 * Representasi barang kategori Perlengkapan Masak (seperti kompor dan nesting).
 * Dikenakan deposit kebersihan Rp10.000 per barang per transaksi dan denda Rp10.000/hari.
 */
public class PerlengkapanMasak extends Barang {

    private static final double DEPOSIT_KEBERSIHAN = 10000.0;
    private static final double TARIF_DENDA = 10000.0;

    /**
     * Membuat instance perlengkapan masak baru dengan status awal TERSEDIA.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     */
    public PerlengkapanMasak(String id, String nama, double tarifHarian) {
        super(id, nama, tarifHarian);
    }

    /**
     * Membuat instance perlengkapan masak dengan status tertentu.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     * @param status status ketersediaan barang
     */
    public PerlengkapanMasak(String id, String nama, double tarifHarian, StatusBarang status) {
        super(id, nama, tarifHarian, status);
    }

    /**
     * Menghitung biaya sewa perlengkapan masak ditambah deposit kebersihan Rp10.000.
     *
     * @param hari lama sewa dalam hari
     * @return total biaya sewa ditambah deposit kebersihan dalam rupiah
     */
    @Override
    public double hitungBiaya(int hari) {
        return hitungBiayaDasar(hari) + DEPOSIT_KEBERSIHAN;
    }

    /**
     * Mengembalikan keterangan biaya deposit kebersihan untuk invoice.
     *
     * @param hari lama sewa dalam hari
     * @return teks "Deposit kebersihan Rp10.000"
     */
    @Override
    public String getKeteranganTambahan(int hari) {
        return "Deposit kebersihan " + FormatUtil.formatRupiah(DEPOSIT_KEBERSIHAN);
    }

    /**
     * Mengembalikan tarif denda keterlambatan per hari sebesar Rp10.000.
     *
     * @return tarif denda 10000.0
     */
    @Override
    public double getTarifDenda() {
        return TARIF_DENDA;
    }

    /**
     * Mengembalikan nama kategori untuk tampilan.
     *
     * @return "Perlengkapan Masak"
     */
    @Override
    public String getNamaKategori() {
        return "Perlengkapan Masak";
    }

    /**
     * Mengembalikan kode kategori untuk penyimpanan file.
     *
     * @return "MASAK"
     */
    @Override
    public String getKodeKategori() {
        return "MASAK";
    }
}
