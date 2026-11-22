package com.kelompok3.rentalcamping.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.Locale;

/**
 * Kelas utilitas untuk pemformatan nilai mata uang rupiah dan pembuatan ID berurutan.
 */
public final class FormatUtil {

    private static final DecimalFormatSymbols SIMBOL_RUPIAH;

    static {
        SIMBOL_RUPIAH = new DecimalFormatSymbols();
        SIMBOL_RUPIAH.setGroupingSeparator('.');
    }

    private FormatUtil() {
    }

    /**
     * Memformat angka nominal menjadi teks mata uang rupiah dengan pemisah ribuan titik.
     * Nominal dibulatkan ke rupiah terdekat sebelum diformat. Contoh: 50000 menjadi
     * "Rp50.000", -15000 menjadi "-Rp15.000".
     *
     * @param nominal nilai uang yang akan diformat
     * @return teks nominal dalam format rupiah
     */
    public static String formatRupiah(double nominal) {
        long nilaiBulat = Math.round(nominal);
        DecimalFormat formatter = new DecimalFormat("#,##0", SIMBOL_RUPIAH);
        if (nilaiBulat < 0) {
            return "-Rp" + formatter.format(Math.abs(nilaiBulat));
        }
        return "Rp" + formatter.format(nilaiBulat);
    }

    /**
     * Membuat ID baru berpola awalan diikuti 3 digit angka berdasarkan ID terbesar yang sudah ada.
     *
     * @param daftarId kumpulan ID yang sudah terdaftar
     * @param awalan awalan ID (misalnya "B", "P", atau "TRX")
     * @return ID baru berformat awalan + 3 digit nomor urut
     */
    public static String buatIdBerikutnya(Collection<String> daftarId, String awalan) {
        int maks = 0;
        if (daftarId != null) {
            for (String id : daftarId) {
                if (id != null && id.startsWith(awalan)) {
                    try {
                        int nomor = Integer.parseInt(id.substring(awalan.length()));
                        if (nomor > maks) {
                            maks = nomor;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format(Locale.ROOT, "%s%03d", awalan, maks + 1);
    }
}
