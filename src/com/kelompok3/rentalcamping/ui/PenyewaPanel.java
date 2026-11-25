package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import com.kelompok3.rentalcamping.model.Akun;
import com.kelompok3.rentalcamping.model.Admin;
import com.kelompok3.rentalcamping.model.Penyewa;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman admin untuk mendaftarkan akun penyewa baru dan melihat daftar penyewa.
 */
public class PenyewaPanel extends JPanel implements Refreshable {

    private final Admin admin;
    private final JTextField nama = new JTextField(18);
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final DefaultTableModel model;
    private final JTable tabel;

    /**
     * Membuat halaman kelola penyewa.
     *
     * @param admin akun admin yang sedang login
     */
    public PenyewaPanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout());
        setBackground(Tema.PASIR);

        add(Tema.headerHalaman("Tambah Penyewa",
                "Daftarkan akun penyewa baru agar dapat menggunakan sistem rental."),
                BorderLayout.NORTH);

        JPanel panelForm = Tema.kartu("Formulir penyewa baru");
        JPanel isiForm = new JPanel(new GridBagLayout());
        isiForm.setBackground(Tema.KARTU);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 4, 6, 4);
        tambahBaris(isiForm, c, 0, "Nama lengkap", nama);
        tambahBaris(isiForm, c, 1, "Username", username);
        tambahBaris(isiForm, c, 2, "Password", password);

        JButton simpan = Tema.tombol("Tambah Penyewa", Tema.HIJAU_DAUN);
        simpan.addActionListener(e -> tambahPenyewa());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.setBackground(Tema.KARTU);
        tombol.add(simpan);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        isiForm.add(tombol, c);
        panelForm.add(isiForm, BorderLayout.CENTER);

        JPanel panelTabel = Tema.kartu("Daftar penyewa terdaftar");
        model = UiUtil.modelTabel(new String[]{"ID", "Nama", "Username"});
        tabel = Tema.tabel(model);
        JPanel isiTabel = new JPanel(new BorderLayout());
        isiTabel.setBackground(Tema.KARTU);
        isiTabel.add(new PencarianTabel(tabel).panel(null), BorderLayout.NORTH);
        isiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        panelTabel.add(isiTabel, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelForm, panelTabel);
        split.setResizeWeight(0.4);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setDividerLocation(400);

        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setBackground(Tema.PASIR);
        pembungkus.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        pembungkus.add(split, BorderLayout.CENTER);
        add(pembungkus, BorderLayout.CENTER);
        setMinimumSize(new Dimension(700, 400));
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, int baris,
            String label, java.awt.Component field) {
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        c.gridx = 0;
        c.gridy = baris;
        JLabel judul = new JLabel(label);
        judul.setForeground(Tema.TEKS_SEKUNDER);
        panel.add(judul, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        if (admin.getDaftarAkun() == null) {
            return;
        }
        for (Akun akun : admin.getDaftarAkun().getAkun()) {
            if (akun instanceof Penyewa penyewa) {
                model.addRow(new Object[]{
                    penyewa.getId(), penyewa.getNama(), penyewa.getUsername()
                });
            }
        }
    }

    private void tambahPenyewa() {
        try {
            Penyewa baru = admin.tambahPenyewa(nama.getText(), username.getText(),
                    new String(password.getPassword()));
            nama.setText("");
            username.setText("");
            password.setText("");
            muatUlang();
            JOptionPane.showMessageDialog(this,
                    "Penyewa " + baru.getNama() + " berhasil ditambahkan dengan ID " + baru.getId() + ".",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (InputTidakValidException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
