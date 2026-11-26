package com.kelompok3.rentalcamping.ui;

import java.awt.Component;
import java.awt.Image;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/**
 * Pemuat gambar aplikasi dari resource classpath.
 * Semua gambar dibaca lewat classpath agar tetap jalan dari folder out dan dari ZIP.
 */
public final class Gambar {

    private static final String FOLDER = "/com/kelompok3/rentalcamping/resources/";

    private Gambar() {
    }

    /**
     * Memuat gambar lalu mengubah ukurannya.
     *
     * @param nama nama file gambar di folder resources
     * @param lebar lebar dalam piksel
     * @param tinggi tinggi dalam piksel
     * @return ikon yang siap dipakai, atau null jika file tidak ada
     */
    public static ImageIcon ikon(String nama, int lebar, int tinggi) {
        try (InputStream masukan = Gambar.class.getResourceAsStream(FOLDER + nama)) {
            if (masukan == null) {
                return null;
            }
            Image asli = ImageIO.read(masukan);
            if (asli == null) {
                return null;
            }
            Image kecil = asli.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            return new ImageIcon(kecil);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Memuat logo aplikasi.
     *
     * @param ukuran lebar dan tinggi dalam piksel
     * @return ikon logo, atau null jika file tidak ada
     */
    public static ImageIcon logo(int ukuran) {
        return ikon("logo.png", ukuran, ukuran);
    }

    /**
     * Memuat ilustrasi pada panel kiri layar login.
     *
     * @return ikon ilustrasi, atau null jika file tidak ada
     */
    public static ImageIcon ilustrasiLogin() {
        return ikon("ilustrasi-login.png", 260, 173);
    }

    /**
     * Memuat ilustrasi untuk tabel tanpa baris.
     *
     * @return ikon empty state, atau null jika file tidak ada
     */
    public static ImageIcon emptyState() {
        return ikon("empty-state.png", 320, 200);
    }

    /**
     * Memilih ikon berdasarkan nama kategori barang.
     *
     * @param namaKategori nama kategori yang ditampilkan di tabel
     * @return ikon kategori, atau null jika kategori tidak dikenal
     */
    public static ImageIcon kategori(String namaKategori) {
        if (namaKategori == null) {
            return null;
        }
        String nama = namaKategori.toLowerCase();
        if (nama.contains("dasar")) {
            return ikon("kategori-dasar.png", 20, 20);
        }
        if (nama.contains("masak")) {
            return ikon("kategori-masak.png", 20, 20);
        }
        if (nama.contains("pendakian")) {
            return ikon("kategori-pendakian.png", 20, 20);
        }
        return null;
    }

    /**
     * Membuat renderer kolom kategori yang menampilkan ikon di samping nama kategori.
     *
     * @return renderer kolom kategori
     */
    public static TableCellRenderer rendererKategori() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                    boolean dipilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
                String teks = nilai == null ? "" : nilai.toString();
                setText(teks);
                setIcon(kategori(teks));
                setHorizontalAlignment(SwingConstants.LEFT);
                setIconTextGap(8);
                if (!dipilih) {
                    setBackground(baris % 2 == 0 ? Tema.KARTU : Tema.BARIS_SELANG);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
    }
}
