package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.service.DaftarAkun;
import com.kelompok3.rentalcamping.service.DaftarBarang;
import com.kelompok3.rentalcamping.service.DaftarTransaksi;
import com.kelompok3.rentalcamping.service.PenyimpananData;
import java.time.LocalDate;

/**
 * Kelas yang merepresentasikan akun Admin untuk mengelola barang, transaksi,
 * pengembalian, serta pendaftaran penyewa baru.
 * Seluruh interaksi dengan pengguna dilakukan oleh lapisan GUI, bukan oleh kelas ini.
 */
public class Admin extends Akun {

    private DaftarBarang daftarBarang;
    private DaftarTransaksi daftarTransaksi;
    private DaftarAkun daftarAkun;
    private PenyimpananData penyimpananData;

    /**
     * Membuat instance akun Admin.
     *
     * @param id kode unik akun admin
     * @param nama nama admin
     * @param username username untuk login
     * @param password password untuk login
     */
    public Admin(String id, String nama, String username, String password) {
        super(id, nama, username, password);
    }

    /**
     * Mengambil layanan daftar barang yang terhubung dengan admin.
     *
     * @return objek DaftarBarang
     */
    public DaftarBarang getDaftarBarang() {
        return daftarBarang;
    }

    /**
     * Mengatur layanan daftar barang yang terhubung dengan admin.
     *
     * @param daftarBarang objek DaftarBarang
     */
    public void setDaftarBarang(DaftarBarang daftarBarang) {
        this.daftarBarang = daftarBarang;
    }

    /**
     * Mengambil layanan daftar transaksi yang terhubung dengan admin.
     *
     * @return objek DaftarTransaksi
     */
    public DaftarTransaksi getDaftarTransaksi() {
        return daftarTransaksi;
    }

    /**
     * Mengatur layanan daftar transaksi yang terhubung dengan admin.
     *
     * @param daftarTransaksi objek DaftarTransaksi
     */
    public void setDaftarTransaksi(DaftarTransaksi daftarTransaksi) {
        this.daftarTransaksi = daftarTransaksi;
    }

    /**
     * Mengambil layanan daftar akun yang terhubung dengan admin.
     *
     * @return objek DaftarAkun
     */
    public DaftarAkun getDaftarAkun() {
        return daftarAkun;
    }

    /**
     * Mengatur layanan daftar akun yang terhubung dengan admin.
     *
     * @param daftarAkun objek DaftarAkun
     */
    public void setDaftarAkun(DaftarAkun daftarAkun) {
        this.daftarAkun = daftarAkun;
    }

    /**
     * Mengambil layanan penyimpanan data yang terhubung dengan admin.
     *
     * @return objek PenyimpananData
     */
    public PenyimpananData getPenyimpananData() {
        return penyimpananData;
    }

    /**
     * Mengatur layanan penyimpanan data yang terhubung dengan admin.
     *
     * @param penyimpananData objek PenyimpananData
     */
    public void setPenyimpananData(PenyimpananData penyimpananData) {
        this.penyimpananData = penyimpananData;
    }

    /**
     * Menghubungkan seluruh layanan yang dibutuhkan oleh Admin sekaligus.
     *
     * @param daftarBarang layanan daftar barang
     * @param daftarTransaksi layanan daftar transaksi
     * @param daftarAkun layanan daftar akun
     * @param penyimpananData layanan persistensi file data
     */
    public void pasangLayanan(DaftarBarang daftarBarang, DaftarTransaksi daftarTransaksi,
            DaftarAkun daftarAkun, PenyimpananData penyimpananData) {
        this.daftarBarang = daftarBarang;
        this.daftarTransaksi = daftarTransaksi;
        this.daftarAkun = daftarAkun;
        this.penyimpananData = penyimpananData;
    }

    /**
     * Mengembalikan peran akun Admin.
     *
     * @return "ADMIN"
     */
    @Override
    public String getPeran() {
        return "ADMIN";
    }

    /**
     * Menerima transaksi yang berstatus MENUNGGU setelah memastikan seluruh barang tersedia.
     * Status barang dan transaksi berubah menjadi DISEWA, pembayaran diproses, dan
     * perubahan disimpan. Invoice dibuat oleh lapisan GUI dari objek transaksi ini.
     *
     * @param transaksi objek transaksi yang akan diterima
     * @throws BarangTidakTersediaException jika salah satu barang dalam transaksi sedang berstatus DISEWA
     * @throws InputTidakValidException jika transaksi null atau status transaksi bukan MENUNGGU
     */
    public void terimaTransaksi(Transaksi transaksi)
            throws BarangTidakTersediaException, InputTidakValidException {
        if (transaksi == null) {
            throw new InputTidakValidException("Transaksi tidak boleh null.");
        }
        if (transaksi.getStatus() != StatusTransaksi.MENUNGGU) {
            throw new InputTidakValidException(
                    "Hanya transaksi berstatus MENUNGGU yang dapat diterima.");
        }
        for (Barang item : transaksi.getBarang()) {
            if (item.getStatus() != StatusBarang.TERSEDIA) {
                throw new BarangTidakTersediaException(
                        "Barang " + item.getId() + " (" + item.getNama() + ") sedang DISEWA.");
            }
        }
        for (Barang item : transaksi.getBarang()) {
            item.setStatus(StatusBarang.DISEWA);
        }
        transaksi.ubahStatus(StatusTransaksi.DISEWA);
        double totalBayar = transaksi.hitungTotal() + transaksi.hitungBiayaAdmin();
        if (transaksi.getPembayaran() != null) {
            transaksi.getPembayaran().prosesPembayaran(totalBayar);
        }
        simpanJikaAda();
    }

    /**
     * Menolak transaksi penyewaan yang berstatus MENUNGGU tanpa mengubah status barang
     * dan menyimpan perubahan data.
     *
     * @param transaksi objek transaksi yang akan ditolak
     * @throws InputTidakValidException jika transaksi null atau status transaksi bukan MENUNGGU
     */
    public void tolakTransaksi(Transaksi transaksi) throws InputTidakValidException {
        if (transaksi == null) {
            throw new InputTidakValidException("Transaksi tidak boleh null.");
        }
        if (transaksi.getStatus() != StatusTransaksi.MENUNGGU) {
            throw new InputTidakValidException(
                    "Hanya transaksi berstatus MENUNGGU yang dapat ditolak.");
        }
        transaksi.ubahStatus(StatusTransaksi.DITOLAK);
        simpanJikaAda();
    }

    /**
     * Mengonfirmasi pengembalian barang pada transaksi berstatus DISEWA, menghitung denda,
     * mengembalikan status barang menjadi TERSEDIA, dan menyimpan data.
     * Invoice akhir dibuat oleh lapisan GUI dari objek transaksi ini.
     *
     * @param transaksi objek transaksi yang dikembalikan
     * @param tanggalKembali tanggal aktual pengembalian barang
     * @throws InputTidakValidException jika transaksi tidak valid atau tanggal kembali sebelum tanggal sewa
     */
    public void konfirmasiKembali(Transaksi transaksi, LocalDate tanggalKembali)
            throws InputTidakValidException {
        if (transaksi == null) {
            throw new InputTidakValidException("Transaksi tidak boleh null.");
        }
        if (transaksi.getStatus() != StatusTransaksi.DISEWA) {
            throw new InputTidakValidException(
                    "Hanya transaksi berstatus DISEWA yang dapat dikonfirmasi pengembaliannya.");
        }
        if (tanggalKembali == null || tanggalKembali.isBefore(transaksi.getTanggalSewa())) {
            throw new InputTidakValidException(
                    "Tanggal kembali tidak boleh sebelum tanggal sewa.");
        }
        transaksi.setTanggalKembali(tanggalKembali);
        for (Barang item : transaksi.getBarang()) {
            item.setStatus(StatusBarang.TERSEDIA);
        }
        transaksi.ubahStatus(StatusTransaksi.SELESAI);
        simpanJikaAda();
    }

    /**
     * Menambahkan akun penyewa baru melalui DaftarAkun dan menyimpan data.
     *
     * @param nama nama lengkap penyewa
     * @param username username login penyewa
     * @param password password login penyewa
     * @return objek Penyewa yang baru ditambahkan
     * @throws InputTidakValidException jika layanan akun belum siap, input kosong, atau username duplikat
     */
    public Penyewa tambahPenyewa(String nama, String username, String password)
            throws InputTidakValidException {
        if (daftarAkun == null) {
            throw new InputTidakValidException("Layanan daftar akun belum siap.");
        }
        Penyewa baru = daftarAkun.tambahPenyewa(nama, username, password);
        simpanJikaAda();
        return baru;
    }

    private void simpanJikaAda() {
        if (penyimpananData != null) {
            penyimpananData.simpanSemua();
        }
    }
}
