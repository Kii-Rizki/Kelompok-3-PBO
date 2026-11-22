package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.util.FormatUtil;

/**
 * Representasi barang kategori Perlengkapan Pendakian (seperti carrier dan sleeping bag).
 * Mendapat diskon 10% dari biaya dasar jika lama sewa lebih dari 3 hari, serta denda Rp20.000/hari.
 */
public class PerlengkapanPendakian extends Barang {

    private static final int AMBANG_HARI_DISKON = 3;
    private static final double PERSEN_DISKON = 0.10;
    private static final double TARIF_DENDA = 20000.0;

    /**
     * Membuat instance perlengkapan pendakian baru dengan status awal TERSEDIA.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     */
    public PerlengkapanPendakian(String id, String nama, double tarifHarian) {
        super(id, nama, tarifHarian);
    }

    /**
     * Membuat instance perlengkapan pendakian dengan status tertentu.
     *
     * @param id kode unik barang
     * @param nama nama barang
     * @param tarifHarian tarif sewa harian dalam rupiah
     * @param status status ketersediaan barang
     */
    public PerlengkapanPendakian(String id, String nama, double tarifHarian, StatusBarang status) {
        super(id, nama, tarifHarian, status);
    }

    /**
     * Menghitung biaya sewa perlengkapan pendakian dengan diskon 10% jika lama sewa lebih dari 3 hari.
     *
     * @param hari lama sewa dalam hari
     * @return total biaya sewa setelah potongan diskon (jika memenuhi syarat)
     */
    @Override
    public double hitungBiaya(int hari) {
        double biayaDasar = hitungBiayaDasar(hari);
        if (hari > AMBANG_HARI_DISKON) {
            return biayaDasar - (biayaDasar * PERSEN_DISKON);
        }
        return biayaDasar;
    }

    /**
     * Mengembalikan keterangan diskon 10% jika lama sewa lebih dari 3 hari.
     *
     * @param hari lama sewa dalam hari
     * @return teks diskon jika lama sewa lebih dari 3 hari, atau "-" jika tidak mendapat diskon
     */
    @Override
    public String getKeteranganTambahan(int hari) {
        if (hari > AMBANG_HARI_DISKON) {
            double diskon = hitungBiayaDasar(hari) * PERSEN_DISKON;
            return "Diskon 10% " + FormatUtil.formatRupiah(-diskon);
        }
        return "-";
    }

    /**
     * Mengembalikan tarif denda keterlambatan per hari sebesar Rp20.000.
     *
     * @return tarif denda 20000.0
     */
    @Override
    public double getTarifDenda() {
        return TARIF_DENDA;
    }

    /**
     * Mengembalikan nama kategori untuk tampilan.
     *
     * @return "Perlengkapan Pendakian"
     */
    @Override
    public String getNamaKategori() {
        return "Perlengkapan Pendakian";
    }

    /**
     * Mengembalikan kode kategori untuk penyimpanan file.
     *
     * @return "PENDAKIAN"
     */
    @Override
    public String getKodeKategori() {
        return "PENDAKIAN";
    }
}
