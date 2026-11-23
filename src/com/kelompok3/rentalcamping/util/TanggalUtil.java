package com.kelompok3.rentalcamping.util;

import com.kelompok3.rentalcamping.exception.InputTidakValidException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Kelas utilitas untuk pemformatan dan parsing tanggal pada aplikasi dan file data.
 */
public final class TanggalUtil {

    private static final DateTimeFormatter FORMAT_TAMPIL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_FILE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private TanggalUtil() {
    }

    /**
     * Memformat tanggal menjadi string dd-MM-yyyy untuk tampilan antarmuka dan invoice.
     *
     * @param tanggal objek LocalDate yang akan diformat
     * @return string tanggal berformat dd-MM-yyyy, atau "-" jika null
     */
    public static String formatTampil(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(FORMAT_TAMPIL);
    }

    /**
     * Memformat tanggal menjadi string yyyy-MM-dd untuk disimpan ke file data.
     *
     * @param tanggal objek LocalDate yang akan diformat
     * @return string tanggal berformat yyyy-MM-dd, atau "-" jika null
     */
    public static String formatFile(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.format(FORMAT_FILE);
    }

    /**
     * Mem-parsing input tanggal pengguna dengan format ketat dd-MM-yyyy.
     *
     * @param teks string tanggal dari input pengguna
     * @return objek LocalDate hasil parsing
     * @throws InputTidakValidException jika input kosong atau format/nilai tanggal tidak valid
     */
    public static LocalDate parseInput(String teks) throws InputTidakValidException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new InputTidakValidException("Tanggal tidak boleh kosong.");
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TAMPIL);
        } catch (DateTimeParseException e) {
            throw new InputTidakValidException(
                    "Format tanggal tidak valid. Gunakan format dd-MM-yyyy (contoh: 20-11-2026).");
        }
    }

    /**
     * Mem-parsing tanggal dari file data dengan format ketat yyyy-MM-dd.
     *
     * @param teks string tanggal dari file data
     * @return objek LocalDate hasil parsing
     * @throws InputTidakValidException jika format tanggal pada file tidak valid
     */
    public static LocalDate parseFile(String teks) throws InputTidakValidException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new InputTidakValidException("Data tanggal di file kosong.");
        }
        try {
            return LocalDate.parse(teks.trim(), FORMAT_FILE);
        } catch (DateTimeParseException e) {
            throw new InputTidakValidException("Format tanggal di file tidak valid: " + teks);
        }
    }
}
