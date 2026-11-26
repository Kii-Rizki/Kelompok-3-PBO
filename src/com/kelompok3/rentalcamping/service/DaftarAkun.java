package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.exception.LoginGagalException;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.util.FormatUtil;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Layanan pengelola daftar seluruh akun pengguna serta autentikasi login.
 */
public class DaftarAkun {

    private ArrayList<Akun> akun;
    private HashMap<String, Akun> indeksUsername;

    /**
     * Membuat instance DaftarAkun kosong.
     */
    public DaftarAkun() {
        this.akun = new ArrayList<>();
        this.indeksUsername = new HashMap<>();
    }

    /**
     * Mengambil daftar seluruh akun yang terdaftar.
     *
     * @return daftar akun
     */
    public ArrayList<Akun> getAkun() {
        return akun;
    }

    /**
     * Mengubah daftar akun dan menyinkronkan ulang indeks username.
     *
     * @param akun daftar akun baru
     */
    public void setAkun(ArrayList<Akun> akun) {
        this.akun = akun != null ? new ArrayList<>(akun) : new ArrayList<>();
        this.indeksUsername = new HashMap<>();
        for (Akun a : this.akun) {
            if (a != null && a.getUsername() != null) {
                this.indeksUsername.put(a.getUsername().trim().toLowerCase(), a);
            }
        }
    }

    /**
     * Mengambil indeks HashMap akun berdasarkan username.
     *
     * @return peta username ke objek Akun
     */
    public HashMap<String, Akun> getIndeksUsername() {
        return indeksUsername;
    }

    /**
     * Menambahkan objek akun ke dalam daftar dan indeks username.
     *
     * @param a objek akun yang akan ditambahkan
     * @throws InputTidakValidException jika data akun tidak lengkap atau username sudah terdaftar
     */
    public void tambahAkun(Akun a) throws InputTidakValidException {
        if (a == null || a.getId() == null || a.getId().trim().isEmpty()) {
            throw new InputTidakValidException("Data akun tidak valid.");
        }
        if (a.getNama() == null || a.getNama().trim().isEmpty()) {
            throw new InputTidakValidException("Nama tidak boleh kosong.");
        }
        if (a.getUsername() == null || a.getUsername().trim().isEmpty()) {
            throw new InputTidakValidException("Username tidak boleh kosong.");
        }
        if (a.getPassword() == null || a.getPassword().isEmpty()) {
            throw new InputTidakValidException("Password tidak boleh kosong.");
        }
        if (a.getNama().contains("|") || a.getUsername().contains("|")
                || a.getPassword().contains("|")) {
            throw new InputTidakValidException("Data akun tidak boleh mengandung karakter '|'.");
        }
        String kunciUsername = a.getUsername().trim().toLowerCase();
        if (indeksUsername.containsKey(kunciUsername)) {
            throw new InputTidakValidException(
                    "Username '" + a.getUsername().trim() + "' sudah digunakan.");
        }
        akun.add(a);
        indeksUsername.put(kunciUsername, a);
    }

    /**
     * Memverifikasi username dan password pengguna untuk proses login.
     *
     * @param username username yang dimasukkan pengguna
     * @param password password yang dimasukkan pengguna
     * @return objek Akun yang berhasil terautentikasi
     * @throws LoginGagalException jika username tidak ditemukan atau password tidak cocok
     */
    public Akun autentikasi(String username, String password) throws LoginGagalException {
        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty()) {
            throw new LoginGagalException("Username dan password tidak boleh kosong.");
        }
        String bersih = username.trim();
        Akun target = indeksUsername.get(bersih.toLowerCase());
        if (target == null || !target.login(bersih, password)) {
            throw new LoginGagalException("Username atau password salah.");
        }
        return target;
    }

    /**
     * Mendaftarkan akun penyewa baru dengan ID otomatis berawalan P.
     *
     * @param nama nama lengkap penyewa
     * @param username username login penyewa
     * @param password password login penyewa
     * @return objek Penyewa yang baru dibuat
     * @throws InputTidakValidException jika input tidak valid atau username sudah dipakai
     */
    public Penyewa tambahPenyewa(String nama, String username, String password)
            throws InputTidakValidException {
        if (nama == null || nama.trim().isEmpty()
                || username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new InputTidakValidException("Nama, username, dan password tidak boleh kosong.");
        }
        String idBaru = buatIdPenyewaBaru();
        Penyewa penyewaBaru = new Penyewa(idBaru, nama.trim(), username.trim(), password);
        tambahAkun(penyewaBaru);
        return penyewaBaru;
    }

    /**
     * Mencari akun berdasarkan ID akun.
     *
     * @param id kode ID akun yang dicari
     * @return objek Akun jika ditemukan, atau null jika tidak ada
     */
    public Akun cariById(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim();
        for (Akun a : akun) {
            if (a.getId().equalsIgnoreCase(target)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Membuat ID penyewa baru berpola P diikuti 3 digit angka berdasarkan ID terbesar yang ada.
     *
     * @return ID penyewa baru (contoh: P004)
     */
    public String buatIdPenyewaBaru() {
        ArrayList<String> daftarId = new ArrayList<>();
        for (Akun a : akun) {
            daftarId.add(a.getId());
        }
        return FormatUtil.buatIdBerikutnya(daftarId, "P");
    }
}
