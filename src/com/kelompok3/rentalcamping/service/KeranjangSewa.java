package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.StatusBarang;
import java.util.ArrayList;

/**
 * Layanan keranjang sewa sementara di memori untuk menampung barang pilihan penyewa
 * sebelum diajukan menjadi transaksi.
 */
public class KeranjangSewa {

    private ArrayList<Barang> barang;

    /**
     * Membuat instance KeranjangSewa kosong.
     */
    public KeranjangSewa() {
        this.barang = new ArrayList<>();
    }

    /**
     * Mengambil daftar barang yang ada di keranjang sewa.
     *
     * @return daftar barang di keranjang
     */
    public ArrayList<Barang> getBarang() {
        return barang;
    }

    /**
     * Mengubah daftar barang di keranjang sewa.
     *
     * @param barang daftar barang baru
     */
    public void setBarang(ArrayList<Barang> barang) {
        this.barang = barang != null ? new ArrayList<>(barang) : new ArrayList<>();
    }

    /**
     * Menambahkan barang ke dalam keranjang sewa.
     * Menolak barang yang sedang disewa atau sudah ada di keranjang.
     *
     * @param b barang yang akan dimasukkan ke keranjang
     * @throws BarangTidakTersediaException jika barang berstatus DISEWA
     * @throws InputTidakValidException jika barang null atau sudah ada di keranjang
     */
    public void tambahBarang(Barang b)
            throws BarangTidakTersediaException, InputTidakValidException {
        if (b == null) {
            throw new InputTidakValidException("Barang tidak boleh null.");
        }
        if (b.getStatus() != StatusBarang.TERSEDIA) {
            throw new BarangTidakTersediaException(
                    "Barang " + b.getId() + " (" + b.getNama() + ") sedang DISEWA.");
        }
        for (Barang item : barang) {
            if (item.getId().equalsIgnoreCase(b.getId())) {
                throw new InputTidakValidException(
                        "Barang " + b.getId() + " sudah ada di daftar sewa.");
            }
        }
        barang.add(b);
    }

    /**
     * Menghapus satu barang dari keranjang berdasarkan ID barang.
     *
     * @param id kode barang yang akan dihapus dari keranjang
     * @throws BarangTidakDitemukanException jika barang dengan ID tersebut tidak ada di keranjang
     */
    public void hapusBarang(String id) throws BarangTidakDitemukanException {
        if (id == null || id.trim().isEmpty()) {
            throw new BarangTidakDitemukanException("ID barang tidak boleh kosong.");
        }
        String target = id.trim();
        for (int i = 0; i < barang.size(); i++) {
            if (barang.get(i).getId().equalsIgnoreCase(target)) {
                barang.remove(i);
                return;
            }
        }
        throw new BarangTidakDitemukanException(
                "Barang dengan ID '" + target + "' tidak ada di daftar sewa.");
    }

    /**
     * Mengosongkan seluruh isi keranjang sewa.
     */
    public void kosongkan() {
        barang.clear();
    }

    /**
     * Memeriksa apakah keranjang sewa kosong.
     *
     * @return true jika keranjang belum berisi barang, false jika ada isi
     */
    public boolean isKosong() {
        return barang.isEmpty();
    }
}
