package com.kelompok3.rentalcamping.main;

import com.kelompok3.rentalcamping.app.AplikasiRental;
import com.kelompok3.rentalcamping.ui.LoginFrame;
import com.kelompok3.rentalcamping.ui.Tema;
import javax.swing.SwingUtilities;

/**
 * Titik masuk utama aplikasi GUI Sistem Rental Alat Camping.
 * Kelas ini hanya menyiapkan tampilan dan menyerahkan kontrol ke {@link LoginFrame}.
 */
public final class Main {

    private Main() {
    }

    /**
     * Menjalankan aplikasi rental berbasis GUI.
     *
     * @param args argumen baris perintah (tidak digunakan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.install();
            AplikasiRental aplikasi = new AplikasiRental();
            new LoginFrame(aplikasi).setVisible(true);
        });
    }
}
