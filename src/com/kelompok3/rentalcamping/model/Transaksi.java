package com.kelompok3.rentalcamping.model;

import com.kelompok3.rentalcamping.pembayaran.Pembayaran;
import com.kelompok3.rentalcamping.pembayaran.Qris;
import com.kelompok3.rentalcamping.pembayaran.TransferBank;
import com.kelompok3.rentalcamping.pembayaran.Tunai;
import com.kelompok3.rentalcamping.util.TanggalUtil;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * Kelas yang merepresentasikan satu transaksi penyewaan barang camping.
 */
public class Transaksi implements DapatDisimpan {

    private String id;
    private Penyewa penyewa;
    private ArrayList<Barang> barang;
    private int lamaSewa;
    private LocalDate tanggalSewa;
    private LocalDate tanggalJatuhTempo;
    private LocalDate tanggalKembali;
    private StatusTransaksi status;
    private Pembayaran pembayaran;

    /**
     * Membuat transaksi baru dengan status awal MENUNGGU dan tanggal jatuh tempo otomatis.
     *
     * @param id kode unik transaksi
     * @param penyewa akun penyewa yang mengajukan transaksi
     * @param barang daftar barang yang disewa
     * @param lamaSewa lama sewa dalam hari
     * @param tanggalSewa tanggal mulai sewa
     * @param pembayaran metode pembayaran yang dipilih
     * @throws IllegalArgumentException jika tanggalSewa null
     */
    public Transaksi(String id, Penyewa penyewa, ArrayList<Barang> barang,
            int lamaSewa, LocalDate tanggalSewa, Pembayaran pembayaran) {
        this(id, penyewa, barang, lamaSewa, tanggalSewa,
                jatuhTempo(tanggalSewa, lamaSewa), null, StatusTransaksi.MENUNGGU, pembayaran);
    }

    private static LocalDate jatuhTempo(LocalDate tanggalSewa, int lamaSewa) {
        if (tanggalSewa == null) {
            throw new IllegalArgumentException("Tanggal sewa tidak boleh null.");
        }
        return tanggalSewa.plusDays(lamaSewa);
    }

    /**
     * Membuat instance transaksi lengkap (digunakan saat memuat data dari file).
     *
     * @param id kode unik transaksi
     * @param penyewa akun penyewa
     * @param barang daftar barang yang disewa
     * @param lamaSewa lama sewa dalam hari
     * @param tanggalSewa tanggal mulai sewa
     * @param tanggalJatuhTempo tanggal jatuh tempo pengembalian
     * @param tanggalKembali tanggal aktual pengembalian, atau null jika belum dikembalikan
     * @param status status transaksi saat ini
     * @param pembayaran metode pembayaran yang digunakan
     */
    public Transaksi(String id, Penyewa penyewa, ArrayList<Barang> barang, int lamaSewa,
            LocalDate tanggalSewa, LocalDate tanggalJatuhTempo, LocalDate tanggalKembali,
            StatusTransaksi status, Pembayaran pembayaran) {
        this.id = id;
        this.penyewa = penyewa;
        this.barang = barang != null ? new ArrayList<>(barang) : new ArrayList<>();
        this.lamaSewa = lamaSewa;
        this.tanggalSewa = tanggalSewa;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.tanggalKembali = tanggalKembali;
        this.status = status;
        this.pembayaran = pembayaran;
    }

    /**
     * Mengambil ID transaksi.
     *
     * @return ID transaksi
     */
    public String getId() {
        return id;
    }

    /**
     * Mengubah ID transaksi.
     *
     * @param id ID transaksi baru
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Mengambil akun penyewa pada transaksi ini.
     *
     * @return objek Penyewa
     */
    public Penyewa getPenyewa() {
        return penyewa;
    }

    /**
     * Mengubah akun penyewa pada transaksi ini.
     *
     * @param penyewa objek Penyewa baru
     */
    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    /**
     * Mengambil daftar barang yang disewa dalam transaksi ini.
     *
     * @return daftar barang
     */
    public ArrayList<Barang> getBarang() {
        return barang;
    }

    /**
     * Mengubah daftar barang pada transaksi ini.
     *
     * @param barang daftar barang baru
     */
    public void setBarang(ArrayList<Barang> barang) {
        this.barang = barang != null ? new ArrayList<>(barang) : new ArrayList<>();
    }

    /**
     * Mengambil lama sewa dalam hari.
     *
     * @return lama sewa dalam hari
     */
    public int getLamaSewa() {
        return lamaSewa;
    }

    /**
     * Mengubah lama sewa dalam hari.
     *
     * @param lamaSewa lama sewa baru dalam hari
     */
    public void setLamaSewa(int lamaSewa) {
        this.lamaSewa = lamaSewa;
    }

    /**
     * Mengambil tanggal mulai sewa.
     *
     * @return tanggal sewa
     */
    public LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    /**
     * Mengubah tanggal mulai sewa.
     *
     * @param tanggalSewa tanggal sewa baru
     */
    public void setTanggalSewa(LocalDate tanggalSewa) {
        this.tanggalSewa = tanggalSewa;
    }

    /**
     * Mengambil tanggal jatuh tempo pengembalian.
     *
     * @return tanggal jatuh tempo
     */
    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    /**
     * Mengubah tanggal jatuh tempo pengembalian.
     *
     * @param tanggalJatuhTempo tanggal jatuh tempo baru
     */
    public void setTanggalJatuhTempo(LocalDate tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    /**
     * Mengambil tanggal aktual pengembalian barang.
     *
     * @return tanggal kembali, atau null jika belum dikembalikan
     */
    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    /**
     * Mengubah tanggal aktual pengembalian barang.
     *
     * @param tanggalKembali tanggal kembali baru
     */
    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    /**
     * Mengambil status transaksi saat ini.
     *
     * @return status transaksi
     */
    public StatusTransaksi getStatus() {
        return status;
    }

    /**
     * Mengubah status transaksi.
     *
     * @param status status transaksi baru
     */
    public void setStatus(StatusTransaksi status) {
        this.status = status;
    }

    /**
     * Mengambil metode pembayaran transaksi.
     *
     * @return objek Pembayaran
     */
    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    /**
     * Mengubah metode pembayaran transaksi.
     *
     * @param pembayaran objek Pembayaran baru
     */
    public void setPembayaran(Pembayaran pembayaran) {
        this.pembayaran = pembayaran;
    }

    /**
     * Menghitung total biaya sewa seluruh barang sebelum biaya admin dan denda.
     *
     * @return total biaya sewa dalam rupiah
     */
    public double hitungTotal() {
        double total = 0.0;
        for (Barang item : barang) {
            total += item.hitungBiaya(lamaSewa);
        }
        return total;
    }

    /**
     * Menghitung biaya admin sesuai metode pembayaran berdasarkan total sewa.
     *
     * @return biaya admin dalam rupiah
     */
    public double hitungBiayaAdmin() {
        if (pembayaran == null) {
            return 0.0;
        }
        return pembayaran.hitungBiayaAdmin(hitungTotal());
    }

    /**
     * Menghitung total denda keterlambatan berdasarkan selisih hari kembali dan jatuh tempo.
     * Mengembalikan 0 jika barang belum dikembalikan atau tidak terlambat.
     *
     * @return total denda dalam rupiah
     */
    public double hitungDenda() {
        return hitungDenda(tanggalKembali);
    }

    /**
     * Menghitung denda untuk tanggal kembali yang diberikan, tanpa mengubah transaksi.
     * Dipakai untuk pratinjau pada dialog pengembalian.
     *
     * @param tanggalKembali tanggal kembali yang akan dihitung, atau null
     * @return total denda dalam rupiah
     */
    public double hitungDenda(LocalDate tanggalKembali) {
        if (tanggalKembali == null || tanggalJatuhTempo == null) {
            return 0.0;
        }
        long hariTerlambat = ChronoUnit.DAYS.between(tanggalJatuhTempo, tanggalKembali);
        if (hariTerlambat <= 0) {
            return 0.0;
        }
        double tarifDendaHarian = 0.0;
        for (Barang item : barang) {
            tarifDendaHarian += item.getTarifDenda();
        }
        return hariTerlambat * tarifDendaHarian;
    }

    /**
     * Mengubah status transaksi ke status baru.
     *
     * @param statusBaru status tujuan transaksi
     */
    public void ubahStatus(StatusTransaksi statusBaru) {
        setStatus(statusBaru);
    }

    private String getKodeMetode() {
        if (pembayaran instanceof TransferBank) {
            return "TRANSFER";
        }
        if (pembayaran instanceof Qris) {
            return "QRIS";
        }
        if (pembayaran instanceof Tunai) {
            return "TUNAI";
        }
        return pembayaran != null ? pembayaran.getNama().toUpperCase() : "TUNAI";
    }

    /**
     * Mengubah data transaksi menjadi satu baris teks untuk file data transaksi.txt.
     * Format: {@code id|idPenyewa|idBarang|lamaSewa|tanggalSewa|tanggalJatuhTempo|
     * tanggalKembali|status|metode|totalSewa|biayaAdmin|denda}.
     *
     * @return baris teks representasi transaksi
     */
    @Override
    public String keBaris() {
        StringBuilder daftarIdBarang = new StringBuilder();
        for (int i = 0; i < barang.size(); i++) {
            if (i > 0) {
                daftarIdBarang.append(",");
            }
            daftarIdBarang.append(barang.get(i).getId());
        }
        String idPenyewa = penyewa != null ? penyewa.getId() : "-";
        return id + "|" + idPenyewa + "|" + daftarIdBarang + "|" + lamaSewa + "|"
                + TanggalUtil.formatFile(tanggalSewa) + "|"
                + TanggalUtil.formatFile(tanggalJatuhTempo) + "|"
                + TanggalUtil.formatFile(tanggalKembali) + "|"
                + status.name() + "|" + getKodeMetode() + "|"
                + Math.round(hitungTotal()) + "|"
                + Math.round(hitungBiayaAdmin()) + "|"
                + Math.round(hitungDenda());
    }
}
