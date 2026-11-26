package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.BarangTidakTersediaException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.StatusBarang;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Layanan pengelola daftar seluruh barang rental beserta indeks pencarian berdasarkan ID.
 */
public class DaftarBarang {

    private ArrayList<Barang> barang;
    private HashMap<String, Barang> indeks;

    /**
     * Membuat instance DaftarBarang kosong.
     */
    public DaftarBarang() {
        this.barang = new ArrayList<>();
        this.indeks = new HashMap<>();
    }

    /**
     * Mengambil daftar seluruh barang yang terdaftar.
     *
     * @return daftar barang
     */
    public ArrayList<Barang> getBarang() {
        return barang;
    }

    /**
     * Mengubah daftar barang dan menyinkronkan ulang indeks pencarian.
     *
     * @param barang daftar barang baru
     */
    public void setBarang(ArrayList<Barang> barang) {
        this.barang = barang != null ? new ArrayList<>(barang) : new ArrayList<>();
        this.indeks = new HashMap<>();
        for (Barang item : this.barang) {
            if (item != null && item.getId() != null) {
                this.indeks.put(item.getId().toUpperCase(), item);
            }
        }
    }

    /**
     * Mengambil indeks HashMap pencarian barang berdasarkan ID.
     *
     * @return peta ID ke objek Barang
     */
    public HashMap<String, Barang> getIndeks() {
        return indeks;
    }

    /**
     * Menambahkan barang baru ke dalam daftar dan indeks.
     *
     * @param b objek barang yang akan ditambahkan
     * @throws InputTidakValidException jika barang null, ID/nama kosong, tarif tidak
     *         positif, atau ID duplikat
     */
    public void tambahBarang(Barang b) throws InputTidakValidException {
        if (b == null || b.getId() == null || b.getId().trim().isEmpty()) {
            throw new InputTidakValidException("Data barang atau ID tidak boleh kosong.");
        }
        if (b.getNama() == null || b.getNama().trim().isEmpty()) {
            throw new InputTidakValidException("Nama barang tidak boleh kosong.");
        }
        if (b.getNama().contains("|")) {
            throw new InputTidakValidException("Nama barang tidak boleh mengandung karakter '|'.");
        }
        if (b.getTarifHarian() <= 0) {
            throw new InputTidakValidException("Tarif harian harus lebih dari 0.");
        }
        String kunci = b.getId().trim().toUpperCase();
        if (indeks.containsKey(kunci)) {
            throw new InputTidakValidException("ID barang '" + b.getId() + "' sudah terdaftar.");
        }
        barang.add(b);
        indeks.put(kunci, b);
    }

    /**
     * Mengubah nama dan tarif harian barang tanpa mengubah kategori.
     *
     * @param id kode barang yang akan diubah
     * @param nama nama barang baru
     * @param tarif tarif harian baru dalam rupiah
     * @throws BarangTidakDitemukanException jika barang dengan ID tersebut tidak ditemukan
     * @throws InputTidakValidException jika nama kosong, mengandung '|', atau tarif tidak positif
     */
    public void editBarang(String id, String nama, double tarif)
            throws BarangTidakDitemukanException, InputTidakValidException {
        Barang target = cariBarang(id);
        if (nama == null || nama.trim().isEmpty()) {
            throw new InputTidakValidException("Nama barang tidak boleh kosong.");
        }
        if (nama.contains("|")) {
            throw new InputTidakValidException("Nama barang tidak boleh mengandung karakter '|'.");
        }
        if (tarif <= 0) {
            throw new InputTidakValidException("Tarif harian harus lebih dari 0.");
        }
        target.setNama(nama.trim());
        target.setTarifHarian(tarif);
    }

    /**
     * Menghapus barang dari daftar apabila barang tidak sedang disewa.
     *
     * @param id kode barang yang akan dihapus
     * @throws BarangTidakDitemukanException jika barang tidak ditemukan
     * @throws BarangTidakTersediaException jika barang sedang berstatus DISEWA
     */
    public void hapusBarang(String id)
            throws BarangTidakDitemukanException, BarangTidakTersediaException {
        Barang target = cariBarang(id);
        if (target.getStatus() == StatusBarang.DISEWA) {
            throw new BarangTidakTersediaException(
                    "Barang " + target.getId() + " (" + target.getNama()
                    + ") sedang DISEWA dan tidak dapat dihapus.");
        }
        barang.remove(target);
        indeks.remove(target.getId().trim().toUpperCase());
    }

    /**
     * Mencari barang berdasarkan ID secara cepat menggunakan HashMap.
     *
     * @param id kode barang yang dicari
     * @return objek Barang yang ditemukan
     * @throws BarangTidakDitemukanException jika ID barang tidak ditemukan atau kosong
     */
    public Barang cariBarang(String id) throws BarangTidakDitemukanException {
        if (id == null || id.trim().isEmpty()) {
            throw new BarangTidakDitemukanException("ID barang tidak boleh kosong.");
        }
        Barang hasil = indeks.get(id.trim().toUpperCase());
        if (hasil == null) {
            throw new BarangTidakDitemukanException(
                    "Barang dengan ID '" + id.trim() + "' tidak ditemukan.");
        }
        return hasil;
    }

    /**
     * Mengambil daftar barang yang saat ini berstatus TERSEDIA.
     *
     * @return daftar barang yang tersedia untuk disewa
     */
    public ArrayList<Barang> getBarangTersedia() {
        ArrayList<Barang> tersedia = new ArrayList<>();
        for (Barang item : barang) {
            if (item.getStatus() == StatusBarang.TERSEDIA) {
                tersedia.add(item);
            }
        }
        return tersedia;
    }

    /**
     * Membuat ID barang baru berpola B diikuti 3 digit angka berdasarkan ID terbesar yang ada.
     *
     * @return ID barang baru (contoh: B010)
     */
    public String buatIdBaru() {
        ArrayList<String> daftarId = new ArrayList<>();
        for (Barang item : barang) {
            daftarId.add(item.getId());
        }
        return FormatUtil.buatIdBerikutnya(daftarId, "B");
    }
}
