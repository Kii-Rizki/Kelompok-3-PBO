package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.pembayaran.Pembayaran;
import com.kelompok3.rentalcamping.service.DaftarBarang;
import com.kelompok3.rentalcamping.service.DaftarTransaksi;
import com.kelompok3.rentalcamping.service.KeranjangSewa;
import com.kelompok3.rentalcamping.service.PenyimpananData;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Kelas yang merepresentasikan akun Penyewa yang dapat mengelola keranjang sewa,
 * mengajukan transaksi, dan menyimpan riwayatnya.
 * Seluruh interaksi dengan pengguna dilakukan oleh lapisan GUI, bukan oleh kelas ini.
 */
public class Penyewa extends Akun {

    private KeranjangSewa keranjang;
    private ArrayList<Transaksi> riwayat;
    private DaftarBarang daftarBarang;
    private DaftarTransaksi daftarTransaksi;
    private PenyimpananData penyimpananData;

    /**
     * Membuat instance akun Penyewa dengan keranjang sewa dan daftar riwayat kosong.
     *
     * @param id kode unik akun penyewa
     * @param nama nama lengkap penyewa
     * @param username username untuk login
     * @param password password untuk login
     */
    public Penyewa(String id, String nama, String username, String password) {
        super(id, nama, username, password);
        this.keranjang = new KeranjangSewa();
        this.riwayat = new ArrayList<>();
    }

    /**
     * Mengambil keranjang sewa milik penyewa.
     *
     * @return objek KeranjangSewa
     */
    public KeranjangSewa getKeranjang() {
        return keranjang;
    }

    /**
     * Mengubah keranjang sewa milik penyewa.
     *
     * @param keranjang objek KeranjangSewa baru
     */
    public void setKeranjang(KeranjangSewa keranjang) {
        this.keranjang = keranjang != null ? keranjang : new KeranjangSewa();
    }

    /**
     * Mengambil daftar riwayat transaksi milik penyewa.
     *
     * @return daftar transaksi penyewa
     */
    public ArrayList<Transaksi> getRiwayat() {
        return riwayat;
    }

    /**
     * Mengubah daftar riwayat transaksi milik penyewa.
     *
     * @param riwayat daftar transaksi baru
     */
    public void setRiwayat(ArrayList<Transaksi> riwayat) {
        this.riwayat = riwayat != null ? riwayat : new ArrayList<>();
    }

    /**
     * Mengambil layanan daftar barang yang terhubung dengan penyewa.
     *
     * @return objek DaftarBarang
     */
    public DaftarBarang getDaftarBarang() {
        return daftarBarang;
    }

    /**
     * Mengatur layanan daftar barang yang terhubung dengan penyewa.
     *
     * @param daftarBarang objek DaftarBarang
     */
    public void setDaftarBarang(DaftarBarang daftarBarang) {
        this.daftarBarang = daftarBarang;
    }

    /**
     * Mengambil layanan daftar transaksi yang terhubung dengan penyewa.
     *
     * @return objek DaftarTransaksi
     */
    public DaftarTransaksi getDaftarTransaksi() {
        return daftarTransaksi;
    }

    /**
     * Mengatur layanan daftar transaksi yang terhubung dengan penyewa.
     *
     * @param daftarTransaksi objek DaftarTransaksi
     */
    public void setDaftarTransaksi(DaftarTransaksi daftarTransaksi) {
        this.daftarTransaksi = daftarTransaksi;
    }

    /**
     * Mengambil layanan penyimpanan data yang terhubung dengan penyewa.
     *
     * @return objek PenyimpananData
     */
    public PenyimpananData getPenyimpananData() {
        return penyimpananData;
    }

    /**
     * Mengatur layanan penyimpanan data yang terhubung dengan penyewa.
     *
     * @param penyimpananData objek PenyimpananData
     */
    public void setPenyimpananData(PenyimpananData penyimpananData) {
        this.penyimpananData = penyimpananData;
    }

    /**
     * Menghubungkan seluruh layanan yang dibutuhkan oleh Penyewa sekaligus.
     *
     * @param daftarBarang layanan daftar barang
     * @param daftarTransaksi layanan daftar transaksi
     * @param penyimpananData layanan persistensi file data
     */
    public void pasangLayanan(DaftarBarang daftarBarang, DaftarTransaksi daftarTransaksi,
            PenyimpananData penyimpananData) {
        this.daftarBarang = daftarBarang;
        this.daftarTransaksi = daftarTransaksi;
        this.penyimpananData = penyimpananData;
    }

    /**
     * Menambahkan satu transaksi ke daftar riwayat penyewa jika belum ada.
     *
     * @param transaksi transaksi yang akan ditambahkan
     */
    public void tambahRiwayat(Transaksi transaksi) {
        if (transaksi != null && !riwayat.contains(transaksi)) {
            riwayat.add(transaksi);
        }
    }

    /**
     * Mengembalikan peran akun Penyewa.
     *
     * @return "PENYEWA"
     */
    @Override
    public String getPeran() {
        return "PENYEWA";
    }

    /**
     * Membuat transaksi sewa baru berstatus MENUNGGU dari isi keranjang penyewa,
     * mengosongkan keranjang, dan menyimpan data ke file.
     *
     * @param lamaSewa durasi sewa dalam hari (1 sampai 30)
     * @param tanggalSewa tanggal mulai sewa (minimal hari ini)
     * @param metode metode pembayaran yang dipilih
     * @return objek Transaksi yang baru dibuat
     * @throws InputTidakValidException jika keranjang kosong, input tidak valid, atau layanan belum siap
     */
    public Transaksi buatTransaksi(int lamaSewa, LocalDate tanggalSewa, Pembayaran metode)
            throws InputTidakValidException {
        if (daftarTransaksi == null) {
            throw new InputTidakValidException("Layanan transaksi belum siap.");
        }
        if (keranjang.isKosong()) {
            throw new InputTidakValidException(
                    "Daftar sewa masih kosong. Tambahkan barang terlebih dahulu.");
        }
        if (lamaSewa < 1 || lamaSewa > 30) {
            throw new InputTidakValidException("Lama sewa harus antara 1 sampai 30 hari.");
        }
        if (tanggalSewa == null || tanggalSewa.isBefore(LocalDate.now())) {
            throw new InputTidakValidException("Tanggal sewa tidak boleh sebelum hari ini.");
        }
        if (metode == null) {
            throw new InputTidakValidException("Metode pembayaran tidak boleh kosong.");
        }

        String idBaru = daftarTransaksi.buatIdBaru();
        Transaksi transaksiBaru = new Transaksi(
                idBaru, this, new ArrayList<>(keranjang.getBarang()),
                lamaSewa, tanggalSewa, metode);
        daftarTransaksi.tambah(transaksiBaru);
        keranjang.kosongkan();
        if (penyimpananData != null) {
            penyimpananData.simpanSemua();
        }
        return transaksiBaru;
    }
}
