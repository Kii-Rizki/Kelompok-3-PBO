# Panduan demo singkat

Urutan ini mengikuti alur aplikasi pada soal. Total waktu kurang lebih 5 menit.

## Akun yang dipakai

| Peran | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `admin123` |
| Penyewa | `andi` | `andi123` |
| Penyewa | `sari` | `sari123` |
| Penyewa | `budi` | `budi123` |

## Persiapan

```bash
./build.sh
./run.sh
```

Di layar login, klik **Isi data demo**. Tombol ini menambahkan tiga transaksi
contoh jika belum ada (aman diklik berulang):

- `DEMO01` — pengajuan Sari, menunggu persetujuan admin.
- `DEMO02` — sewa Budi, jatuh tempo sudah lewat 3 hari, siap dikonfirmasi kembali.
- `DEMO03` — sewa Andi yang sudah selesai dengan denda.

## Alur demo

1. **Login admin** (`admin` / `admin123`).
   Halaman pertama adalah **Dashboard**: total barang, barang tersedia, sedang
   disewa, menunggu persetujuan, total nilai sewa, dan total denda.

2. Buka **Transaksi**, pilih `DEMO01`, klik **Terima**.
   Invoice otomatis muncul. Status barang berubah menjadi `DISEWA`.

3. Buka **Pengembalian**, pilih `DEMO02`, klik **Konfirmasi Pengembalian**.
   Biarkan tanggal hari ini, maka pratinjau menunjukkan **3 hari terlambat** dan
   denda `Rp75.000` (B002 Rp15.000 + B004 Rp10.000 per hari). Setelah dikonfirmasi,
   status menjadi `SELESAI` dan barang kembali `TERSEDIA`.

4. Buka **Kelola Barang**: coba ketik `Kompor` pada kolom pencarian, lalu tambah,
   edit, dan hapus satu barang. Tampilkan juga filter status `DISEWA`.

5. **Logout**, lalu **login sebagai andi** (`andi` / `andi123`).
   Dashboard penyewa menampilkan ringkasan milik Andi.

6. Buka **Katalog Barang**, cari/filter kategori, pilih dua barang, klik
   **Tambah ke Daftar Sewa**. Ulangi untuk menunjukkan bahwa satu transaksi boleh
   berisi lebih dari satu barang.

7. Buka **Daftar Sewa**, atur lama sewa 3 hari, pilih metode pembayaran
   (`Transfer Bank`, `QRIS`, atau `Tunai`), lalu klik **Ajukan Transaksi**.
   Ringkasan biaya berubah langsung saat lama sewa/metode diubah.

8. Buka **Status Pengajuan** untuk melihat transaksi berstatus `MENUNGGU`.
  Logout, login admin, terima pengajuan tersebut, lalu login lagi sebagai Andi
  dan buka **Riwayat Sewa** — transaksi masuk ke riwayat dan invoice bisa dilihat.

9. Untuk menunjukkan aturan "barang DISEWA tidak bisa disewa lagi": setelah admin
  menerima transaksi Andi, barang tersebut tidak lagi muncul di katalog penyewa
  lain, dan admin akan menolak transaksi lain yang memakai barang yang sama.

## Catatan

- Data tersimpan di `data/akun.txt`, `data/barang.txt`, dan `data/transaksi.txt`.
- Untuk mengulang demo dari kondisi awal, hapus ketiga file tersebut lalu jalankan
  aplikasi; data awal akan dibuat otomatis.
