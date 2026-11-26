package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.BarangTidakDitemukanException;
import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.model.DapatDisimpan;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.PerlengkapanDasar;
import com.kelompok3.rentalcamping.model.PerlengkapanMasak;
import com.kelompok3.rentalcamping.model.PerlengkapanPendakian;
import com.kelompok3.rentalcamping.model.StatusBarang;
import com.kelompok3.rentalcamping.model.StatusTransaksi;
import com.kelompok3.rentalcamping.model.Transaksi;
import com.kelompok3.rentalcamping.pembayaran.Pembayaran;
import com.kelompok3.rentalcamping.pembayaran.Qris;
import com.kelompok3.rentalcamping.pembayaran.TransferBank;
import com.kelompok3.rentalcamping.pembayaran.Tunai;
import com.kelompok3.rentalcamping.util.TanggalUtil;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Layanan persistensi data ke file teks (.txt) di folder data.
 */
public class PenyimpananData {

    private static final String HEADER_AKUN = "id|nama|username|password|peran";
    private static final String HEADER_BARANG = "id|nama|kategori|tarifHarian|status";
    private static final String HEADER_TRANSAKSI =
            "id|idPenyewa|idBarang|lamaSewa|tanggalSewa|tanggalJatuhTempo|"
            + "tanggalKembali|status|metode|totalSewa|biayaAdmin|denda";

    private String folderData;
    private DaftarAkun daftarAkun;
    private DaftarBarang daftarBarang;
    private DaftarTransaksi daftarTransaksi;
    private final List<String> pesan = new ArrayList<>();

    /**
     * Membuat instance PenyimpananData dengan folder penyimpanan bawaan "data".
     *
     * @param daftarAkun layanan daftar akun
     * @param daftarBarang layanan daftar barang
     * @param daftarTransaksi layanan daftar transaksi
     */
    public PenyimpananData(DaftarAkun daftarAkun, DaftarBarang daftarBarang,
            DaftarTransaksi daftarTransaksi) {
        this("data", daftarAkun, daftarBarang, daftarTransaksi);
    }

    /**
     * Membuat instance PenyimpananData dengan folder penyimpanan tertentu.
     *
     * @param folderData path folder tempat file data disimpan
     * @param daftarAkun layanan daftar akun
     * @param daftarBarang layanan daftar barang
     * @param daftarTransaksi layanan daftar transaksi
     */
    public PenyimpananData(String folderData, DaftarAkun daftarAkun,
            DaftarBarang daftarBarang, DaftarTransaksi daftarTransaksi) {
        this.folderData = folderData;
        this.daftarAkun = daftarAkun;
        this.daftarBarang = daftarBarang;
        this.daftarTransaksi = daftarTransaksi;
    }

    /**
     * Mengambil path folder penyimpanan data.
     *
     * @return path folder data
     */
    public String getFolderData() {
        return folderData;
    }

    /**
     * Mengubah path folder penyimpanan data.
     *
     * @param folderData path folder data baru
     */
    public void setFolderData(String folderData) {
        this.folderData = folderData;
    }

    /**
     * Mengambil layanan daftar akun.
     *
     * @return objek DaftarAkun
     */
    public DaftarAkun getDaftarAkun() {
        return daftarAkun;
    }

    /**
     * Mengubah layanan daftar akun.
     *
     * @param daftarAkun objek DaftarAkun baru
     */
    public void setDaftarAkun(DaftarAkun daftarAkun) {
        this.daftarAkun = daftarAkun;
    }

    /**
     * Mengambil layanan daftar barang.
     *
     * @return objek DaftarBarang
     */
    public DaftarBarang getDaftarBarang() {
        return daftarBarang;
    }

    /**
     * Mengubah layanan daftar barang.
     *
     * @param daftarBarang objek DaftarBarang baru
     */
    public void setDaftarBarang(DaftarBarang daftarBarang) {
        this.daftarBarang = daftarBarang;
    }

    /**
     * Mengambil layanan daftar transaksi.
     *
     * @return objek DaftarTransaksi
     */
    public DaftarTransaksi getDaftarTransaksi() {
        return daftarTransaksi;
    }

    /**
     * Mengubah layanan daftar transaksi.
     *
     * @param daftarTransaksi objek DaftarTransaksi baru
     */
    public void setDaftarTransaksi(DaftarTransaksi daftarTransaksi) {
        this.daftarTransaksi = daftarTransaksi;
    }

    /**
     * Mengambil pesan peringatan atau kesalahan yang terjadi saat memuat/menyimpan data.
     *
     * @return daftar pesan (tidak dapat diubah langsung)
     */
    public List<String> getPesan() {
        return Collections.unmodifiableList(pesan);
    }

    /**
     * Mengosongkan daftar pesan.
     */
    public void bersihkanPesan() {
        pesan.clear();
    }

    private void catat(String teks) {
        pesan.add(teks);
    }

    /**
     * Memuat seluruh data akun, barang, dan transaksi dari file teks.
     * Jika file belum tersedia, data awal dibuat dan disimpan otomatis.
     */
    public void muatSemua() {
        daftarAkun.setAkun(new ArrayList<>());
        daftarBarang.setBarang(new ArrayList<>());
        daftarTransaksi.setTransaksi(new ArrayList<>());

        File dir = pastikanFolderAda();
        File fileAkun = new File(dir, "akun.txt");
        File fileBarang = new File(dir, "barang.txt");
        File fileTransaksi = new File(dir, "transaksi.txt");

        if (!fileAkun.exists()) {
            try {
                DataAwal.isiAkunAwal(daftarAkun);
            } catch (InputTidakValidException e) {
                catat("Gagal membuat akun awal: " + e.getMessage());
            }
            tulisFile(fileAkun, HEADER_AKUN, daftarAkun.getAkun());
        } else {
            muatAkun(fileAkun);
        }

        if (!fileBarang.exists()) {
            try {
                DataAwal.isiBarangAwal(daftarBarang);
            } catch (InputTidakValidException e) {
                catat("Gagal membuat barang awal: " + e.getMessage());
            }
            tulisFile(fileBarang, HEADER_BARANG, daftarBarang.getBarang());
        } else {
            muatBarang(fileBarang);
        }

        if (!fileTransaksi.exists()) {
            tulisFile(fileTransaksi, HEADER_TRANSAKSI, daftarTransaksi.getTransaksi());
        } else {
            muatTransaksi(fileTransaksi);
        }
    }

    /**
     * Menyimpan seluruh data akun, barang, dan transaksi ke file teks masing-masing.
     */
    public void simpanSemua() {
        File dir = pastikanFolderAda();
        tulisFile(new File(dir, "akun.txt"), HEADER_AKUN, daftarAkun.getAkun());
        tulisFile(new File(dir, "barang.txt"), HEADER_BARANG, daftarBarang.getBarang());
        tulisFile(new File(dir, "transaksi.txt"), HEADER_TRANSAKSI, daftarTransaksi.getTransaksi());
    }

    private File pastikanFolderAda() {
        File dir = new File(folderData);
        if (!dir.exists() && !dir.mkdirs()) {
            catat("Peringatan: gagal membuat folder data '" + folderData + "'.");
        }
        return dir;
    }

    private void tulisFile(File file, String header, List<? extends DapatDisimpan> daftarObjek) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write(header);
            writer.newLine();
            for (DapatDisimpan item : daftarObjek) {
                writer.write(item.keBaris());
                writer.newLine();
            }
        } catch (IOException e) {
            catat("Gagal menyimpan file '" + file.getPath() + "': " + e.getMessage());
        }
    }

    private void muatAkun(File file) {
        bacaBaris(file, HEADER_AKUN, this::parsingBarisAkun);
    }

    private void parsingBarisAkun(String baris) {
        String[] kolom = baris.split("\\|", -1);
        if (kolom.length < 5) {
            catat("Baris akun tidak lengkap dan dilewati: " + baris);
            return;
        }
        try {
            String id = kolom[0].trim();
            String nama = kolom[1].trim();
            String username = kolom[2].trim();
            String password = kolom[3];
            String peran = kolom[4].trim().toUpperCase();

            Akun akun = "ADMIN".equals(peran)
                    ? new Admin(id, nama, username, password)
                    : new Penyewa(id, nama, username, password);
            daftarAkun.tambahAkun(akun);
        } catch (InputTidakValidException e) {
            catat("Gagal memuat baris akun '" + baris + "': " + e.getMessage());
        }
    }

    private void muatBarang(File file) {
        bacaBaris(file, HEADER_BARANG, this::parsingBarisBarang);
    }

    private void parsingBarisBarang(String baris) {
        String[] kolom = baris.split("\\|", -1);
        if (kolom.length < 5) {
            catat("Baris barang tidak lengkap dan dilewati: " + baris);
            return;
        }
        try {
            String id = kolom[0].trim();
            String nama = kolom[1].trim();
            String kategori = kolom[2].trim().toUpperCase();
            double tarif = Double.parseDouble(kolom[3].trim());
            StatusBarang status = StatusBarang.valueOf(kolom[4].trim().toUpperCase());

            Barang barang = buatBarangBerdasarkanKategori(id, nama, kategori, tarif, status);
            daftarBarang.tambahBarang(barang);
        } catch (IllegalArgumentException | InputTidakValidException e) {
            catat("Gagal memuat baris barang '" + baris + "': " + e.getMessage());
        }
    }

    private Barang buatBarangBerdasarkanKategori(String id, String nama, String kategori,
            double tarif, StatusBarang status) throws InputTidakValidException {
        switch (kategori) {
            case "DASAR":
                return new PerlengkapanDasar(id, nama, tarif, status);
            case "MASAK":
                return new PerlengkapanMasak(id, nama, tarif, status);
            case "PENDAKIAN":
                return new PerlengkapanPendakian(id, nama, tarif, status);
            default:
                throw new InputTidakValidException("Kategori barang tidak dikenal: " + kategori);
        }
    }

    private void muatTransaksi(File file) {
        bacaBaris(file, HEADER_TRANSAKSI, this::parsingBarisTransaksi);
    }

    private void bacaBaris(File file, String header, Consumer<String> parser) {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            boolean barisPertama = true;
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                if (barisPertama) {
                    barisPertama = false;
                    if (baris.trim().equals(header)) {
                        continue;
                    }
                }
                parser.accept(baris);
            }
        } catch (IOException e) {
            catat("Gagal membaca file '" + file.getPath() + "': " + e.getMessage());
        }
    }

    private void parsingBarisTransaksi(String baris) {
        String[] kolom = baris.split("\\|", -1);
        if (kolom.length < 12) {
            catat("Baris transaksi tidak lengkap dan dilewati: " + baris);
            return;
        }
        try {
            String id = kolom[0].trim();
            String idPenyewa = kolom[1].trim();
            Akun akun = daftarAkun.cariById(idPenyewa);
            if (!(akun instanceof Penyewa)) {
                catat("Penyewa '" + idPenyewa + "' tidak ditemukan untuk transaksi " + id);
                return;
            }
            Penyewa penyewa = (Penyewa) akun;

            ArrayList<Barang> barangTransaksi = new ArrayList<>();
            String[] daftarIdBarang = kolom[2].trim().split(",");
            for (String idBarang : daftarIdBarang) {
                if (!idBarang.trim().isEmpty()) {
                    barangTransaksi.add(daftarBarang.cariBarang(idBarang.trim()));
                }
            }

            int lamaSewa = Integer.parseInt(kolom[3].trim());
            LocalDate tanggalSewa = TanggalUtil.parseFile(kolom[4].trim());
            LocalDate tanggalJatuhTempo = TanggalUtil.parseFile(kolom[5].trim());
            String tglKembaliTeks = kolom[6].trim();
            LocalDate tanggalKembali = "-".equals(tglKembaliTeks)
                    ? null
                    : TanggalUtil.parseFile(tglKembaliTeks);
            StatusTransaksi status = StatusTransaksi.valueOf(kolom[7].trim().toUpperCase());
            Pembayaran pembayaran = buatPembayaranDariKode(kolom[8].trim());

            Transaksi transaksi = new Transaksi(
                    id, penyewa, barangTransaksi, lamaSewa, tanggalSewa,
                    tanggalJatuhTempo, tanggalKembali, status, pembayaran);
            daftarTransaksi.tambah(transaksi);
        } catch (IllegalArgumentException | BarangTidakDitemukanException
                | InputTidakValidException e) {
            catat("Gagal memuat baris transaksi '" + baris + "': " + e.getMessage());
        }
    }

    private Pembayaran buatPembayaranDariKode(String kode) throws InputTidakValidException {
        switch (kode.trim().toUpperCase()) {
            case "TRANSFER":
                return new TransferBank();
            case "QRIS":
                return new Qris();
            case "TUNAI":
                return new Tunai();
            default:
                throw new InputTidakValidException("Metode pembayaran tidak dikenal: " + kode);
        }
    }
}
