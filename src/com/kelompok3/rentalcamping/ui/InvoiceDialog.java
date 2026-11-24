package com.kelompok3.rentalcamping.ui;

import com.kelompok3.rentalcamping.model.Invoice;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.print.PrinterException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Dialog modal untuk menampilkan sekaligus mencetak invoice transaksi.
 */
public class InvoiceDialog extends JDialog {

    /**
     * Menampilkan invoice transaksi pada dialog baru.
     *
     * @param pemilik frame induk dialog
     * @param invoice invoice yang akan ditampilkan
     */
    public InvoiceDialog(Frame pemilik, Invoice invoice) {
        super(pemilik, judul(invoice), true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBackground(Tema.PASIR);

        JTextArea area = new JTextArea(invoice != null ? invoice.keString() : "");
        area.setEditable(false);
        area.setFont(Tema.FONT_INVOICE);
        area.setBackground(Tema.KARTU);
        area.setForeground(Tema.TEKS);
        area.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Tema.KARTU);
        add(scroll, BorderLayout.CENTER);

        JButton cetak = Tema.tombol("Cetak", Tema.HIJAU_HUTAN_MUDA);
        JButton tutup = Tema.tombolSekunder("Tutup");

        javax.swing.JPanel kanan = new javax.swing.JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.RIGHT, 10, 10));
        kanan.setOpaque(false);
        kanan.add(cetak);
        kanan.add(tutup);

        javax.swing.JPanel kiri = new javax.swing.JPanel(new java.awt.FlowLayout(
                java.awt.FlowLayout.LEFT, 10, 10));
        kiri.setOpaque(false);
        javax.swing.ImageIcon logo = Gambar.logo(28);
        if (logo != null) {
            kiri.add(new javax.swing.JLabel(logo));
        }

        javax.swing.JPanel bawah = new javax.swing.JPanel(new BorderLayout());
        bawah.setBackground(Tema.KARTU);
        bawah.add(kiri, BorderLayout.WEST);
        bawah.add(kanan, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        cetak.addActionListener(e -> {
            try {
                area.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Cetak gagal: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        tutup.addActionListener(e -> dispose());

        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(640, layar.width - 80), Math.min(640, layar.height - 80));
        setLocationRelativeTo(pemilik);
    }

    private static String judul(Invoice invoice) {
        if (invoice == null || invoice.getTransaksi() == null) {
            return "Invoice";
        }
        return "Invoice " + invoice.getTransaksi().getId();
    }
}
