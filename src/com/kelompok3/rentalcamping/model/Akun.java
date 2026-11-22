package com.kelompok3.rentalcamping.model;

/**
 * Kelas abstrak dasar untuk semua akun pengguna pada sistem rental alat camping.
 */
public abstract class Akun implements DapatDisimpan {

    private String id;
    private String nama;
    private String username;
    private String password;

    /**
     * Membuat instance akun pengguna.
     *
     * @param id kode unik akun
     * @param nama nama lengkap pengguna
     * @param username username untuk login
     * @param password password untuk login
     */
    public Akun(String id, String nama, String username, String password) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
    }

    /**
     * Mengambil ID akun.
     *
     * @return ID akun
     */
    public String getId() {
        return id;
    }

    /**
     * Mengubah ID akun.
     *
     * @param id ID akun baru
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Mengambil nama pengguna.
     *
     * @return nama pengguna
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengubah nama pengguna.
     *
     * @param nama nama pengguna baru
     */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /**
     * Mengambil username akun.
     *
     * @return username akun
     */
    public String getUsername() {
        return username;
    }

    /**
     * Mengubah username akun.
     *
     * @param username username baru
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengambil password akun.
     *
     * @return password akun
     */
    public String getPassword() {
        return password;
    }

    /**
     * Mengubah password akun.
     *
     * @param password password baru
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Memeriksa kecocokan username dan password terhadap data akun ini.
     *
     * @param username username yang dimasukkan
     * @param password password yang dimasukkan
     * @return true jika username dan password cocok, false jika tidak
     */
    public boolean login(String username, String password) {
        return this.username != null && this.password != null
                && this.username.equals(username)
                && this.password.equals(password);
    }

    /**
     * Mengembalikan nama peran akun (ADMIN atau PENYEWA).
     *
     * @return kode peran akun
     */
    public abstract String getPeran();

    /**
     * Mengubah data akun menjadi satu baris teks dengan pemisah "|".
     * Format: id|nama|username|password|peran.
     *
     * @return baris teks representasi akun
     */
    @Override
    public String keBaris() {
        return id + "|" + nama + "|" + username + "|" + password + "|" + getPeran();
    }
}
