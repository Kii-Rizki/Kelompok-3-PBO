package com.kelompok3.rentalcamping.service;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Penyewa;
import com.kelompok3.rentalcamping.model.PerlengkapanDasar;
import com.kelompok3.rentalcamping.model.PerlengkapanMasak;
import com.kelompok3.rentalcamping.model.PerlengkapanPendakian;

/**
 * Layanan penyedia data awal bawaan sistem apabila file penyimpanan belum tersedia.
 */
public final class DataAwal {

    private DataAwal() {
    }

    /**
     * Mengisi daftar akun dan daftar barang awal sesuai spesifikasi awal sistem.
     *
     * @param daftarAkun pengelola daftar akun yang akan diisi
     * @param daftarBarang pengelola daftar barang yang akan diisi
     * @throws InputTidakValidException jika data awal gagal divalidasi
     */
    public static void buatDataAwal(DaftarAkun daftarAkun, DaftarBarang daftarBarang)
            throws InputTidakValidException {
        isiAkunAwal(daftarAkun);
        isiBarangAwal(daftarBarang);
    }

    /**
     * Mengisi akun awal (1 Admin dan 4 Penyewa) ke dalam DaftarAkun.
     *
     * @param daftarAkun pengelola daftar akun yang akan diisi
     * @throws InputTidakValidException jika akun awal tidak valid atau username duplikat
     */
    public static void isiAkunAwal(DaftarAkun daftarAkun) throws InputTidakValidException {
        if (daftarAkun == null) {
            return;
        }
        daftarAkun.tambahAkun(new Admin("A001", "Admin", "admin", "admin123"));
        daftarAkun.tambahAkun(new Penyewa("P001", "Andi", "andi", "andi123"));
        daftarAkun.tambahAkun(new Penyewa("P002", "Sari", "sari", "sari123"));
        daftarAkun.tambahAkun(new Penyewa("P003", "Budi", "budi", "budi123"));
        daftarAkun.tambahAkun(new Penyewa("P004", "Virzi", "virzi", "virzi123"));
    }

    /**
     * Mengisi 9 barang awal dari tiga kategori ke dalam DaftarBarang.
     *
     * @param daftarBarang pengelola daftar barang yang akan diisi
     * @throws InputTidakValidException jika barang awal tidak valid atau ID duplikat
     */
    public static void isiBarangAwal(DaftarBarang daftarBarang) throws InputTidakValidException {
        if (daftarBarang == null) {
            return;
        }
        daftarBarang.tambahBarang(new PerlengkapanDasar("B001", "Tenda Dome 4 Orang", 50000));
        daftarBarang.tambahBarang(new PerlengkapanDasar("B002", "Tenda Dome 2 Orang", 35000));
        daftarBarang.tambahBarang(new PerlengkapanDasar("B003", "Matras Gulung", 10000));
        daftarBarang.tambahBarang(new PerlengkapanMasak("B004", "Kompor Portable", 15000));
        daftarBarang.tambahBarang(new PerlengkapanMasak("B005", "Nesting 4 Piece", 10000));
        daftarBarang.tambahBarang(new PerlengkapanMasak("B006", "Kompor Windproof", 20000));
        daftarBarang.tambahBarang(new PerlengkapanPendakian("B007", "Carrier 60L", 30000));
        daftarBarang.tambahBarang(new PerlengkapanPendakian("B008", "Carrier 45L", 25000));
        daftarBarang.tambahBarang(new PerlengkapanPendakian("B009", "Sleeping Bag Polar", 15000));
    }
}
