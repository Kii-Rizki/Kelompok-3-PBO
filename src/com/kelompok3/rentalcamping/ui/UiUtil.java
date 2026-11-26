package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.model.Barang;
import com.kelompok3.rentalcamping.pembayaran.Pembayaran;
import com.kelompok3.rentalcamping.pembayaran.Qris;
import com.kelompok3.rentalcamping.pembayaran.TransferBank;
import com.kelompok3.rentalcamping.pembayaran.Tunai;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Pembantu kecil untuk GUI: pembuatan metode pembayaran, model tabel, dan teks ringkas.
 */
public final class UiUtil {

    private UiUtil() {
    }

    /**
     * Membuat objek pembayaran berdasarkan indeks pilihan pada combo box.
     *
     * Indeks di luar rentang 0-2 otomatis memakai Tunai.
     *
     * @param indeks 0 = Transfer Bank, 1 = QRIS, 2 = Tunai
     * @return objek Pembayaran sesuai pilihan
     */
    public static Pembayaran buatPembayaran(int indeks) {
        switch (indeks) {
            case 0:
                return new TransferBank();
            case 1:
                return new Qris();
            default:
                return new Tunai();
        }
    }

    /**
     * Membuat label metode pembayaran untuk combo box dari objek Pembayaran.
     *
     * @return tiga label metode pembayaran yang didukung
     */
    public static String[] daftarMetodePembayaran() {
        String[] hasil = new String[3];
        for (int i = 0; i < hasil.length; i++) {
            hasil[i] = buatPembayaran(i).getKeterangan();
        }
        return hasil;
    }

    /**
     * Membuat model tabel tanpa baris yang kolomnya tidak bisa diedit pengguna.
     *
     * @param kolom nama-nama kolom
     * @return model tabel baru
     */
    public static DefaultTableModel modelTabel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    /**
     * Menggabungkan nama-nama barang menjadi satu teks ringkas.
     *
     * @param daftar daftar barang
     * @return teks daftar nama barang yang dipisahkan koma
     */
    public static String daftarNamaBarang(List<Barang> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return "-";
        }
        StringBuilder teks = new StringBuilder();
        for (int i = 0; i < daftar.size(); i++) {
            if (i > 0) {
                teks.append(", ");
            }
            teks.append(daftar.get(i).getNama());
        }
        return teks.toString();
    }

    /**
     * Membuat label untuk kondisi tabel tanpa baris.
     *
     * @param teks pesan yang ditampilkan di bawah gambar
     * @return label bergambar yang siap ditaruh di bawah tabel
     */
    public static JLabel labelKosong(String teks) {
        JLabel label = new JLabel(teks, Gambar.emptyState(), SwingConstants.CENTER);
        label.setHorizontalTextPosition(SwingConstants.CENTER);
        label.setVerticalTextPosition(SwingConstants.BOTTOM);
        label.setIconTextGap(6);
        label.setFont(Tema.FONT);
        label.setForeground(Tema.TEKS_SEKUNDER);
        label.setBorder(BorderFactory.createEmptyBorder(10, 8, 12, 8));
        return label;
    }
}
