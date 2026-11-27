# Rental Alat Camping (GUI)

Project UAS Praktikum Pemrograman Berorientasi Objek Kelas B.

Sistem penyewaan alat camping berbasis **Java Swing** (GUI). Penyewa dapat melihat
katalog, menyusun daftar sewa, mengajukan transaksi dengan pilihan metode pembayaran,
serta memantau riwayat dan status pengajuan. Admin dapat mengelola barang, menerima
atau menolak transaksi, mengonfirmasi pengembalian, menghitung denda, dan menambah
akun penyewa.

Repository: https://github.com/Kii-Rizki/Kelompok-3-PBO

## Anggota

| Nama | NPM | Jobdesk |
| --- | --- | --- |
| Muhammad Rizki | 250810701100049 | Model, aturan bisnis, pembayaran, dan bootstrap aplikasi |
| Muhammad Rauyan | 250810701100048 | GUI Swing, interaksi pengguna, aset visual, dan screenshot |
| Muhammad Rafie Al Ghifari | 250810701100013 | Service/persistensi, utilitas UI, build, dan dokumentasi |

## Akun demo

| Peran | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Penyewa | `andi` | `andi123` |
| Penyewa | `sari` | `sari123` |
| Penyewa | `budi` | `budi123` |
| Penyewa | `virzi` | `virzi123` |

Tombol **Isi akun admin**, **Isi akun penyewa**, dan **Isi data demo** pada layar login
tersedia untuk mempercepat demo. Batas percobaan login adalah 3 kali.

## Tampilan

Screenshot berikut diambil dari tampilan final.

| Login | Dashboard admin |
| --- | --- |
| ![Layar login](docs/screenshots/01-login.png) | ![Dashboard admin](docs/screenshots/02-dashboard-admin.png) |

| Transaksi admin | Katalog penyewa |
| --- | --- |
| ![Transaksi admin](docs/screenshots/03-transaksi-admin.png) | ![Katalog penyewa](docs/screenshots/04-katalog-penyewa.png) |

Invoice dapat dilihat dan dicetak dari tabel transaksi/riwayat:

![Invoice](docs/screenshots/05-invoice.png)

## Menjalankan aplikasi

Butuh JDK 17 atau lebih baru. Aplikasi ini berjalan di Linux, macOS, dan Windows.
Skrip build mengompilasi dengan `--release 17`, sehingga hasil build tetap bisa
dijalankan di JDK 17 sampai versi terbaru (diuji di JDK 17, 21, dan 26). Jika
`javac` yang terpasang terlalu lama, skrip berhenti dengan pesan yang jelas.

### Linux / macOS

```bash
./build.sh   # kompilasi, salin resources/, dan generate Javadoc
./run.sh     # jalankan GUI
```

Tanpa skrip (butuh `sources.txt` yang dibuat otomatis oleh `build.sh`):

```bash
javac --release 17 -encoding UTF-8 -d out @sources.txt
_JAVA_AWT_WM_NONREPARENTING=1 java -cp out com.kelompok3.rentalcamping.main.Main
```

### Windows

```bat
build.bat    :: kompilasi, salin resources\, dan generate Javadoc
run.bat      :: jalankan GUI
```

Tanpa skrip (Command Prompt; butuh `sources.txt` dari `build.bat`):

```bat
javac --release 17 -encoding UTF-8 -d out @sources.txt
java -cp out com.kelompok3.rentalcamping.main.Main
```

Data tersimpan dalam file teks di folder `data/` (`akun.txt`, `barang.txt`,
`transaksi.txt`). File akan dibuat otomatis beserta data awal jika belum ada.

## Fitur utama

### Umum
- Dashboard berisi kartu statistik dan pintasan menu sesuai peran.
- Setiap tabel memiliki kolom pencarian; sebagian juga memiliki filter status/kategori.
  Tabel menampilkan ikon kategori dan empty state saat data atau hasil filter kosong.
- Logo aplikasi tampil di header login, header utama, dan invoice.
- Tombol **Isi data demo** membuat 3 transaksi contoh: menunggu persetujuan,
  sedang disewa (terlambat), dan selesai. Aman dipencet berulang.
- Tombol **Keluar** di header menyimpan data lalu menutup aplikasi. **Logout**
  hanya kembali ke layar login. Layar login juga punya tautan **Keluar aplikasi**.

### Penyewa
- Katalog barang tersedia lengkap dengan ikon kategori, tarif, dan tarif denda.
- Daftar sewa: menambah, menghapus, atau mengosongkan pilihan barang.
- Pengajuan transaksi: lama sewa (1-30 hari), tanggal sewa, metode pembayaran,
  dan ringkasan biaya yang diperbarui secara langsung.
- Riwayat sewa (DISEWA/SELESAI) dan status pengajuan (MENUNGGU/DITOLAK).
- Invoice dapat dilihat dan dicetak dari tabel transaksi.

### Admin
- Tambah, edit, dan hapus barang (kategori tidak dapat diubah saat edit).
- Terima atau tolak transaksi yang menunggu; status barang otomatis berubah.
- Konfirmasi pengembalian dengan pratinjau denda sebelum disetujui.
- Tambah akun penyewa baru dan melihat daftar penyewa.
- Melihat seluruh transaksi dan invoice terkait.

## Kategori dan perhitungan biaya

| Kategori | Cara hitung biaya | Contoh barang |
| --- | --- | --- |
| Perlengkapan Dasar | Tarif harian biasa | Tenda, matras |
| Perlengkapan Masak | Tarif harian + biaya perlengkapan masak | Kompor, nesting |
| Perlengkapan Pendakian | Tarif harian + biaya asuransi pendakian | Carrier, sleeping bag |

Metode pembayaran: Transfer Bank (biaya admin tetap), QRIS (persentase), dan
Tunai (tanpa biaya admin). Denda dihitung per hari keterlambatan dengan tarif
denda masing-masing barang.

## Struktur proyek

```text
src/com/kelompok3/rentalcamping/
├── app/        AplikasiRental (state pusat + autentikasi)
├── exception/  Hierarchy RentalException
├── main/       Main (entry point GUI)
├── model/      Akun, Admin, Penyewa, Barang + subclass, Transaksi, Invoice
├── pembayaran/ Interface Pembayaran + TransferBank, Qris, Tunai
├── service/    DaftarAkun, DaftarBarang, DaftarTransaksi, KeranjangSewa, PenyimpananData
├── ui/         LoginFrame, MainFrame, panel-panel role, dialog invoice, tema
├── resources/  logo dan ilustrasi PNG yang dimuat lewat classpath
└── util/       FormatUtil, TanggalUtil
```

## Penerapan konsep OOP

- **Abstraction/Interface**: `Akun`, `Barang`, `Pembayaran`, `DapatDisimpan`, dan
  `Refreshable` (kontrak panel GUI).
- **Inheritance**: `Admin`/`Penyewa` dari `Akun`; tiga kategori barang dari
  `Barang`; tiga metode bayar dari `Pembayaran`.
- **Polymorphism**: `hitungBiaya()`, `hitungBiayaAdmin()`, dan `getPeran()`
  dipanggil lewat tipe induknya.
- **Encapsulation**: field private dengan getter/setter dan validasi pada
  `DaftarBarang`, `DaftarAkun`, serta `KeranjangSewa`.
- **Collection**: `ArrayList`, `HashMap`, dan `Set` digunakan untuk daftar barang,
  transaksi, indeks, serta pengecekan data demo. Navigasi panel memakai `CardLayout`.
- **Exception**: `RentalException` dan turunannya dipakai untuk validasi login,
  barang, input, dan ketersediaan; GUI menampilkannya lewat dialog.

## Troubleshooting

- **`Invalid filename: C:Kuliah...` saat build** — `sources.txt` berisi path
  dengan `\`, dan parser `@argfile` javac memperlakukan `\` sebagai escape.
  Skrip build sudah menulis path dengan `/`; jangan diubah kembali. Hapus
  `sources.txt` lalu jalankan ulang skrip build.
- **`UnsupportedClassVersionError`** — class file dikompilasi dengan JDK yang
  lebih baru daripada JDK yang dipakai menjalankan. Skrip build sudah memakai
  `--release 17`, jadi cukup build dan run dengan skrip yang sama.
- **`release version 17 not supported`** — JDK terlalu lama; pasang JDK 17+.

Build juga dicek otomatis oleh GitHub Actions (`.github/workflows/build.yml`)
di JDK 17, 21, dan 26 pada Linux dan Windows, termasuk verifikasi bahwa hasil
kompilasi tetap bertarget Java 17.
