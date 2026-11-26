package com.kelompok3.rentalcamping.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * Kumpulan warna, font, dan pembantu tampilan agar seluruh layar GUI konsisten.
 */
public final class Tema {

    public static final Color HIJAU_HUTAN = new Color(31, 71, 54);
    public static final Color HIJAU_HUTAN_MUDA = new Color(44, 93, 71);
    public static final Color HIJAU_DAUN = new Color(47, 107, 79);
    public static final Color API = new Color(224, 122, 63);
    public static final Color MERAH = new Color(164, 66, 52);
    public static final Color PASIR = new Color(247, 245, 239);
    public static final Color TEKS_GELAP = new Color(27, 43, 36);

    public static final Color KARTU = Color.WHITE;
    public static final Color TEKS = TEKS_GELAP;
    public static final Color TEKS_SEKUNDER = new Color(92, 107, 98);
    public static final Color TEKS_PADA_GELAP = new Color(220, 232, 224);
    public static final Color TEKS_SIDEBAR = new Color(196, 211, 201);
    public static final Color TOMBOL_SIDEBAR = new Color(224, 234, 226);
    public static final Color GARIS = new Color(220, 228, 220);
    public static final Color BARIS_SELANG = new Color(241, 239, 232);
    public static final Color PILIHAN = new Color(220, 235, 225);
    public static final Color HEADER_TABEL = new Color(236, 234, 227);

    public static final Font FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_KECIL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_LABEL_MENU = new Font("SansSerif", Font.BOLD, 11);
    public static final Font FONT_RINGKASAN = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_JUDUL_LOGIN = new Font("SansSerif", Font.BOLD, 21);
    public static final Font FONT_JUDUL_HEADER = new Font("SansSerif", Font.BOLD, 17);
    public static final Font FONT_SUBJUDUL = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_ANGKA = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_INVOICE = new Font("Monospaced", Font.PLAIN, 13);

    private static final String KUNCI_LEBAR_DASAR = "lebarDasar";
    private static final String KUNCI_MENYESUAIKAN = "menyesuaikan";

    private Tema() {
    }

    /**
     * Memasang look and feel sistem dan menyesuaikan font komponen utama.
     */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Tetap memakai look and feel bawaan jika sistem tidak mendukung.
        }
        UIManager.put("Button.font", FONT_TEBAL);
        UIManager.put("Label.font", FONT);
        UIManager.put("TextField.font", FONT);
        UIManager.put("PasswordField.font", FONT);
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("Spinner.font", FONT);
        UIManager.put("Table.font", FONT);
        UIManager.put("TableHeader.font", FONT_TEBAL);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT_TEBAL);
    }

    /**
     * Membuat tombol utama dengan warna dan ukuran yang seragam.
     *
     * @param teks label tombol
     * @param warna warna latar tombol
     * @return tombol yang sudah bergaya
     */
    public static JButton tombol(String teks, Color warna) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT_TEBAL);
        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setPreferredSize(new Dimension(150, 36));
        return tombol;
    }

    /**
     * Membuat tombol dengan gaya garis tepi, cocok untuk aksi sekunder.
     *
     * @param teks label tombol
     * @return tombol yang sudah bergaya
     */
    public static JButton tombolSekunder(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setFont(FONT);
        tombol.setBackground(Color.WHITE);
        tombol.setForeground(TEKS);
        tombol.setFocusPainted(false);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return tombol;
    }

    /**
     * Membuat header judul halaman beserta deskripsi singkatnya.
     *
     * @param judul judul halaman
     * @param deskripsi deskripsi singkat halaman
     * @return panel header
     */
    public static JPanel headerHalaman(String judul, String deskripsi) {
        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 4));
        panel.setBackground(PASIR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        JLabel labelJudul = new JLabel(judul);
        labelJudul.setFont(FONT_JUDUL);
        labelJudul.setForeground(HIJAU_HUTAN);
        JLabel labelDeskripsi = new JLabel(deskripsi);
        labelDeskripsi.setFont(FONT);
        labelDeskripsi.setForeground(TEKS_SEKUNDER);
        panel.add(labelJudul, java.awt.BorderLayout.NORTH);
        panel.add(labelDeskripsi, java.awt.BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Membuat panel kartu putih dengan judul bagian.
     *
     * @param judul judul kartu
     * @return panel kartu dengan layout BorderLayout
     */
    public static JPanel kartu(String judul) {
        JPanel panel = new JPanel(new java.awt.BorderLayout(10, 10));
        panel.setBackground(KARTU);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)));
        JLabel label = new JLabel(judul);
        label.setFont(FONT_SUBJUDUL);
        label.setForeground(HIJAU_HUTAN);
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS));
        label.setPreferredSize(new Dimension(0, 28));
        panel.add(label, java.awt.BorderLayout.NORTH);
        return panel;
    }

    /**
     * Membuat tabel dengan tinggi baris, warna, dan renderer yang seragam.
     *
     * @param model model tabel yang akan dipakai
     * @return tabel yang sudah bergaya
     */
    public static JTable tabel(DefaultTableModel model) {
        JTable tabel = new JTable(model);
        tabel.setFont(FONT);
        tabel.setRowHeight(30);
        tabel.setGridColor(GARIS);
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(PILIHAN);
        tabel.setSelectionForeground(TEKS);
        tabel.getTableHeader().setFont(FONT_TEBAL);
        tabel.getTableHeader().setBackground(HEADER_TABEL);
        tabel.getTableHeader().setForeground(TEKS_SEKUNDER);
        tabel.getTableHeader().setReorderingAllowed(false);
        TableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabelNilai, Object nilai,
                    boolean dipilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabelNilai, nilai, dipilih, fokus, baris, kolom);
                if (!dipilih) {
                    setBackground(baris % 2 == 0 ? KARTU : BARIS_SELANG);
                    setForeground(TEKS);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        };
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebarDasar = new int[tabel.getColumnCount()];
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            javax.swing.table.TableColumn kolom = tabel.getColumnModel().getColumn(i);
            kolom.setCellRenderer(renderer);
            lebarDasar[i] = lebarKolom(String.valueOf(kolom.getHeaderValue()));
            kolom.setPreferredWidth(lebarDasar[i]);
        }
        tabel.putClientProperty(KUNCI_LEBAR_DASAR, lebarDasar);
        tabel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                sesuaikanLebar(tabel);
            }
        });
        return tabel;
    }

    /**
     * Menentukan lebar awal kolom agar teks penting tetap terbaca.
     *
     * @param judul judul kolom
     * @return lebar kolom dalam piksel
     */
    private static int lebarKolom(String judul) {
        switch (judul) {
            case "ID":
                return 55;
            case "Nama Barang":
            case "Nama":
                return 175;
            case "Kategori":
                return 135;
            case "Tarif/Hari":
            case "Denda/Hari":
                return 95;
            case "Status":
                return 95;
            case "Penyewa":
                return 115;
            case "Tgl Sewa":
            case "Jatuh Tempo":
            case "Tgl Kembali":
                return 95;
            case "Lama":
                return 75;
            case "Total Sewa":
                return 105;
            case "Denda":
                return 100;
            case "Metode":
                return 90;
            case "Barang":
                return 210;
            case "Username":
                return 120;
            default:
                return 90;
        }
    }

    /**
     * Melebarkan kolom secara proporsional bila ruang tabel lebih lebar dari total
     * lebar dasar, sehingga tabel tetap memenuhi panel pada layar lebar dan tetap
     * bisa digeser horizontal pada layar sempit.
     *
     * @param tabel tabel yang akan disesuaikan
     */
    private static void sesuaikanLebar(JTable tabel) {
        if (Boolean.TRUE.equals(tabel.getClientProperty(KUNCI_MENYESUAIKAN))) {
            return;
        }
        int lebarTersedia = tabel.getParent() != null ? tabel.getParent().getWidth() : 0;
        if (lebarTersedia <= 0) {
            return;
        }
        int[] lebarDasar = (int[]) tabel.getClientProperty(KUNCI_LEBAR_DASAR);
        if (lebarDasar == null) {
            return;
        }
        tabel.putClientProperty(KUNCI_MENYESUAIKAN, Boolean.TRUE);
        try {
            int totalDasar = 0;
            for (int dasar : lebarDasar) {
                totalDasar += dasar;
            }
            int sisa = Math.max(0, lebarTersedia - totalDasar);
            for (int i = 0; i < tabel.getColumnCount() && i < lebarDasar.length; i++) {
                int tambahan = totalDasar > 0
                        ? (int) Math.round((double) lebarDasar[i] / totalDasar * sisa) : 0;
                tabel.getColumnModel().getColumn(i).setPreferredWidth(lebarDasar[i] + tambahan);
            }
        } finally {
            tabel.putClientProperty(KUNCI_MENYESUAIKAN, Boolean.FALSE);
        }
    }

    /**
     * Membuat renderer khusus untuk kolom status dengan warna sesuai maknanya.
     *
     * @return renderer status
     */
    public static TableCellRenderer rendererStatus() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai,
                    boolean dipilih, boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
                setHorizontalAlignment(SwingConstants.CENTER);
                String status = nilai == null ? "" : nilai.toString().toUpperCase();
                if (!dipilih) {
                    setBackground(baris % 2 == 0 ? KARTU : BARIS_SELANG);
                }
                setFont(FONT_TEBAL);
                switch (status) {
                    case "TERSEDIA", "SELESAI":
                        setForeground(HIJAU_DAUN);
                        break;
                    case "DISEWA":
                        setForeground(HIJAU_HUTAN_MUDA);
                        break;
                    case "MENUNGGU":
                        setForeground(API);
                        break;
                    case "DITOLAK":
                        setForeground(MERAH);
                        break;
                    default:
                        setForeground(TEKS_SEKUNDER);
                        break;
                }
                return this;
            }
        };
    }
}
