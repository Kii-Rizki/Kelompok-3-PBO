package com.kelompok3.rentalcamping.ui;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

/**
 * Pembantu pencarian dan penyaringan baris pada {@link JTable}.
 * Teks dicari di seluruh kolom, sedangkan filter pilihan dibatasi pada satu kolom.
 */
public final class PencarianTabel {

    private final JTable tabel;
    private final JTextField field = new JTextField(16);
    private final JComboBox<String> filter;
    private final int kolomFilter;
    private final TableRowSorter<TableModel> sorter;
    private JLabel labelKosong;

    /**
     * Membuat pencarian teks saja.
     *
     * @param tabel tabel yang akan dicari
     */
    public PencarianTabel(JTable tabel) {
        this(tabel, null, -1);
    }

    /**
     * Membuat pencarian teks dan filter pilihan untuk satu kolom.
     *
     * @param tabel tabel yang akan dicari
     * @param filter kombo pilihan; indeks 0 dianggap sebagai "semua"
     * @param kolomFilter indeks kolom model yang disaring
     */
    public PencarianTabel(JTable tabel, JComboBox<String> filter, int kolomFilter) {
        this.tabel = tabel;
        this.filter = filter;
        this.kolomFilter = kolomFilter;
        this.sorter = new TableRowSorter<>(tabel.getModel());
        tabel.setRowSorter(sorter);

        field.setFont(Tema.FONT);
        field.setToolTipText("Ketik untuk mencari di seluruh kolom");
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkan();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkan();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkan();
            }
        });
        if (filter != null) {
            filter.addActionListener(e -> terapkan());
        }
    }

    /**
     * Membuat panel kecil berisi kolom pencarian, filter, dan tombol hapus teks.
     *
     * @param labelFilter label untuk kombo filter, atau null jika tidak ada filter
     * @return panel siap dipasang di bagian atas tabel
     */
    public JPanel panel(String labelFilter) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setBackground(Tema.KARTU);
        panel.add(new JLabel("Cari:"));
        panel.add(field);
        if (filter != null) {
            if (labelFilter != null) {
                panel.add(new JLabel(labelFilter));
            }
            panel.add(filter);
        }
        javax.swing.JButton hapus = Tema.tombolSekunder("Hapus");
        hapus.addActionListener(e -> {
            field.setText("");
            if (filter != null) {
                filter.setSelectedIndex(0);
            }
            field.requestFocusInWindow();
        });
        panel.add(hapus);
        return panel;
    }

    /**
     * Mengambil kolom teks pencarian.
     *
     * @return kolom pencarian
     */
    public JTextField getField() {
        return field;
    }

    /**
     * Menautkan label empty state yang ditampilkan saat hasil filter kosong.
     *
     * @param label label yang akan disembunyikan atau ditampilkan
     */
    public void setLabelKosong(JLabel label) {
        this.labelKosong = label;
        perbaruiLabelKosong();
    }

    /**
     * Menyegarkan filter dan label empty state setelah isi tabel berubah.
     */
    public void refresh() {
        terapkan();
    }

    private void perbaruiLabelKosong() {
        if (labelKosong != null) {
            labelKosong.setVisible(tabel.getRowCount() == 0);
        }
    }

    private void terapkan() {
        List<RowFilter<Object, Object>> syarat = new ArrayList<>();
        String teks = field.getText().trim();
        if (!teks.isEmpty()) {
            syarat.add(RowFilter.regexFilter("(?i)" + Pattern.quote(teks)));
        }
        if (filter != null && filter.getSelectedIndex() > 0) {
            String pilihan = String.valueOf(filter.getSelectedItem());
            syarat.add(RowFilter.regexFilter("(?i)^" + Pattern.quote(pilihan) + "$",
                    kolomFilter));
        }
        sorter.setRowFilter(syarat.isEmpty() ? null : RowFilter.andFilter(syarat));
        perbaruiLabelKosong();
    }
}
