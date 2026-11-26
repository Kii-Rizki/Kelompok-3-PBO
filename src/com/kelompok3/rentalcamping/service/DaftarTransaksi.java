package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.util.ArrayList;

/**
 * Layanan pengelola seluruh transaksi penyewaan pada sistem.
 */
public class DaftarTransaksi {

    private ArrayList<Transaksi> transaksi;

    /**
     * Membuat instance DaftarTransaksi kosong.
     */
    public DaftarTransaksi() {
        this.transaksi = new ArrayList<>();
    }

    /**
     * Mengambil daftar seluruh transaksi.
     *
     * @return daftar transaksi
     */
    public ArrayList<Transaksi> getTransaksi() {
        return transaksi;
    }

    /**
     * Mengubah daftar transaksi.
     *
     * @param transaksi daftar transaksi baru
     */
    public void setTransaksi(ArrayList<Transaksi> transaksi) {
        this.transaksi = transaksi != null ? new ArrayList<>(transaksi) : new ArrayList<>();
    }

    /**
     * Menambahkan transaksi baru ke daftar serta menyinkronkannya ke riwayat penyewa.
     *
     * @param t objek transaksi yang ditambahkan
     */
    public void tambah(Transaksi t) {
        if (t != null) {
            transaksi.add(t);
            if (t.getPenyewa() != null) {
                t.getPenyewa().tambahRiwayat(t);
            }
        }
    }

    /**
     * Mencari transaksi berdasarkan ID transaksi.
     *
     * @param id kode transaksi yang dicari
     * @return objek Transaksi yang ditemukan
     * @throws InputTidakValidException jika ID kosong atau transaksi tidak ditemukan
     */
    public Transaksi cariById(String id) throws InputTidakValidException {
        if (id == null || id.trim().isEmpty()) {
            throw new InputTidakValidException("ID transaksi tidak boleh kosong.");
        }
        String target = id.trim();
        for (Transaksi t : transaksi) {
            if (t.getId().equalsIgnoreCase(target)) {
                return t;
            }
        }
        throw new InputTidakValidException(
                "Transaksi dengan ID '" + target + "' tidak ditemukan.");
    }

    /**
     * Mengambil daftar transaksi yang memiliki status tertentu.
     *
     * @param status status transaksi yang dicari
     * @return daftar transaksi dengan status sesuai
     */
    public ArrayList<Transaksi> getByStatus(StatusTransaksi status) {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        for (Transaksi t : transaksi) {
            if (t.getStatus() == status) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /**
     * Mengambil seluruh transaksi milik seorang penyewa.
     *
     * @param penyewa akun penyewa pemilik transaksi
     * @return daftar transaksi milik penyewa tersebut
     */
    public ArrayList<Transaksi> getByPenyewa(Penyewa penyewa) {
        ArrayList<Transaksi> hasil = new ArrayList<>();
        if (penyewa == null) {
            return hasil;
        }
        for (Transaksi t : transaksi) {
            if (t.getPenyewa() != null
                    && t.getPenyewa().getId().equalsIgnoreCase(penyewa.getId())) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    /**
     * Membuat ID transaksi baru berpola TRX diikuti 3 digit angka berdasarkan ID terbesar yang ada.
     *
     * @return ID transaksi baru (contoh: TRX001)
     */
    public String buatIdBaru() {
        ArrayList<String> daftarId = new ArrayList<>();
        for (Transaksi t : transaksi) {
            daftarId.add(t.getId());
        }
        return FormatUtil.buatIdBerikutnya(daftarId, "TRX");
    }
}
