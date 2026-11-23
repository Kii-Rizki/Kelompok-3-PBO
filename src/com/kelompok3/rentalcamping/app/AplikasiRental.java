package com.kelompok3.rentalcamping.app;

import com.kelompok3.rentalcamping.exception.LoginGagalException;
import com.kelompok3.rentalcamping.exception.RentalException;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.StatusBarang;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.pembayaran.Qris;
import com.kelompok3.rentalcamping.pembayaran.TransferBank;
import com.kelompok3.rentalcamping.pembayaran.Tunai;
import com.kelompok3.rentalcamping.service.DaftarAkun;
import com.kelompok3.rentalcamping.service.DaftarBarang;
import com.kelompok3.rentalcamping.service.DaftarTransaksi;
import com.kelompok3.rentalcamping.service.PenyimpananData;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * State pusat aplikasi yang menghubungkan antarmuka GUI dengan layanan domain.
 * Kelas ini menggantikan peran kontrol alur pada kelas Main versi CLI.
 */
public class AplikasiRental {

    private final DaftarAkun daftarAkun;
    private final DaftarBarang daftarBarang;
    private final DaftarTransaksi daftarTransaksi;
    private final PenyimpananData penyimpananData;

    private Akun akunAktif;

    /**
     * Membuat aplikasi baru dan memuat data akun, barang, serta transaksi dari file.
     */
    public AplikasiRental() {
        this.daftarAkun = new DaftarAkun();
        this.daftarBarang = new DaftarBarang();
        this.daftarTransaksi = new DaftarTransaksi();
        this.penyimpananData = new PenyimpananData(daftarAkun, daftarBarang, daftarTransaksi);
        this.penyimpananData.muatSemua();
    }

    /**
     * Mengambil daftar akun yang terdaftar.
     *
     * @return layanan DaftarAkun
     */
    public DaftarAkun getDaftarAkun() {
        return daftarAkun;
    }

    /**
     * Mengambil daftar barang yang terdaftar.
     *
     * @return layanan DaftarBarang
     */
    public DaftarBarang getDaftarBarang() {
        return daftarBarang;
    }

    /**
     * Mengambil daftar transaksi yang tercatat.
     *
     * @return layanan DaftarTransaksi
     */
    public DaftarTransaksi getDaftarTransaksi() {
        return daftarTransaksi;
    }

    /**
     * Mengambil layanan penyimpanan data.
     *
     * @return layanan PenyimpananData
     */
    public PenyimpananData getPenyimpananData() {
        return penyimpananData;
    }

    /**
     * Mengambil akun yang sedang login.
     *
     * @return akun aktif, atau null jika belum login
     */
    public Akun getAkunAktif() {
        return akunAktif;
    }

    /**
     * Memeriksa apakah akun yang sedang login memiliki peran Admin.
     *
     * @return true jika akun aktif adalah Admin
     */
    public boolean isAdmin() {
        return akunAktif instanceof Admin;
    }

    /**
     * Memeriksa apakah akun yang sedang login memiliki peran Penyewa.
     *
     * @return true jika akun aktif adalah Penyewa
     */
    public boolean isPenyewa() {
        return akunAktif instanceof Penyewa;
    }

    /**
     * Mengautentikasi pengguna dan memasang layanan yang dibutuhkan akun tersebut.
     *
     * @param username username pengguna
     * @param password password pengguna
     * @return akun yang berhasil login
     * @throws LoginGagalException jika username atau password tidak valid
     */
    public Akun login(String username, String password) throws LoginGagalException {
        Akun hasil = daftarAkun.autentikasi(username, password);
        pasangLayanan(hasil);
        this.akunAktif = hasil;
        return hasil;
    }

    /**
     * Mengakhiri sesi pengguna saat ini.
     */
    public void logout() {
        this.akunAktif = null;
    }

    /**
     * Menyimpan seluruh data sebelum aplikasi ditutup.
     */
    public void keluar() {
        penyimpananData.simpanSemua();
    }

    /**
     * Memuat tiga transaksi contoh agar seluruh alur sistem dapat didemokan:
     * satu pengajuan menunggu, satu sewa aktif yang jatuh temponya lewat, dan satu
     * sewa selesai.
     * Panggilan berulang tidak menambah data duplikat.
     *
     * @return jumlah transaksi baru yang berhasil dibuat
     * @throws RentalException jika barang atau penyewa contoh tidak tersedia
     */
    public int isiDataDemo() throws RentalException {
        Set<String> sudahAda = new HashSet<>();
        for (Transaksi transaksi : daftarTransaksi.getTransaksi()) {
            sudahAda.add(transaksi.getId());
        }
        int ditambah = 0;
        ditambah += tambahDemoMenunggu(sudahAda);
        ditambah += tambahDemoDisewa(sudahAda);
        ditambah += tambahDemoSelesai(sudahAda);
        if (ditambah > 0) {
            penyimpananData.simpanSemua();
        }
        return ditambah;
    }

    private int tambahDemoMenunggu(Set<String> sudahAda) throws RentalException {
        if (sudahAda.contains("DEMO01")) {
            return 0;
        }
        Penyewa penyewa = cariPenyewa("sari");
        if (penyewa == null) {
            return 0;
        }
        ArrayList<Barang> barang = new ArrayList<>();
        barang.add(daftarBarang.cariBarang("B005"));
        barang.add(daftarBarang.cariBarang("B008"));
        if (!semuaTersedia(barang)) {
            return 0;
        }
        LocalDate mulai = LocalDate.now();
        daftarTransaksi.tambah(new Transaksi("DEMO01", penyewa, barang, 3, mulai,
                mulai.plusDays(3), null, StatusTransaksi.MENUNGGU, new Qris()));
        return 1;
    }

    private int tambahDemoDisewa(Set<String> sudahAda) throws RentalException {
        if (sudahAda.contains("DEMO02")) {
            return 0;
        }
        Penyewa penyewa = cariPenyewa("budi");
        if (penyewa == null) {
            return 0;
        }
        ArrayList<Barang> barang = new ArrayList<>();
        barang.add(daftarBarang.cariBarang("B002"));
        barang.add(daftarBarang.cariBarang("B004"));
        if (!semuaTersedia(barang)) {
            return 0;
        }
        LocalDate mulai = LocalDate.now().minusDays(5);
        Transaksi transaksi = new Transaksi("DEMO02", penyewa, barang, 2, mulai,
                mulai.plusDays(2), null, StatusTransaksi.DISEWA, new TransferBank());
        daftarTransaksi.tambah(transaksi);
        for (Barang item : barang) {
            item.setStatus(StatusBarang.DISEWA);
        }
        return 1;
    }

    private int tambahDemoSelesai(Set<String> sudahAda) throws RentalException {
        if (sudahAda.contains("DEMO03")) {
            return 0;
        }
        Penyewa penyewa = cariPenyewa("andi");
        if (penyewa == null) {
            return 0;
        }
        ArrayList<Barang> barang = new ArrayList<>();
        barang.add(daftarBarang.cariBarang("B006"));
        if (!semuaTersedia(barang)) {
            return 0;
        }
        LocalDate mulai = LocalDate.now().minusDays(6);
        daftarTransaksi.tambah(new Transaksi("DEMO03", penyewa, barang, 2, mulai,
                mulai.plusDays(2), mulai.plusDays(4), StatusTransaksi.SELESAI, new Tunai()));
        return 1;
    }

    private boolean semuaTersedia(ArrayList<Barang> barang) {
        for (Barang item : barang) {
            if (item.getStatus() != StatusBarang.TERSEDIA) {
                return false;
            }
        }
        return true;
    }

    private Penyewa cariPenyewa(String username) {
        for (Akun akun : daftarAkun.getAkun()) {
            if (akun instanceof Penyewa penyewa && penyewa.getUsername().equals(username)) {
                return penyewa;
            }
        }
        return null;
    }

    private void pasangLayanan(Akun akun) {
        if (akun instanceof Admin admin) {
            admin.pasangLayanan(daftarBarang, daftarTransaksi, daftarAkun, penyimpananData);
        } else if (akun instanceof Penyewa penyewa) {
            penyewa.pasangLayanan(daftarBarang, daftarTransaksi, penyimpananData);
        }
    }
}
