# Dapurku

Aplikasi Android berbasis **Jetpack Compose** untuk manajemen stok bahan dapur dan daftar belanja: mencatat bahan beserta jumlah, satuan, dan kategorinya, memantau bahan yang hampir habis (status Aman / Menipis / Habis dihitung otomatis), membuat daftar belanja manual maupun otomatis dari bahan yang menipis, sampai mencatat riwayat belanja beserta bukti transaksinya.

Dokumen kebutuhan lengkap ada di `DapurKU_SRS_0249.pdf` (SRS-DAPURKU-v1.0) — aplikasi dan backend di repository ini dibangun mengikuti dokumen tersebut.

## Fitur

- Autentikasi (register/login) dengan JWT Access Token + Refresh Token, satu peran Admin/Pemilik Dapur
- CRUDS Kategori Bahan (warna, ikon, urutan, atribut dinamis)
- CRUDS Bahan & Stok (filter status/kategori, pencarian, urutan nama/jumlah, penyesuaian stok cepat)
- Daftar Belanja manual dan **otomatis** dari bahan Menipis/Habis (pratinjau dulu, anti-duplikat, filter rentang tanggal rencana)
- Item Belanja (checklist, harga estimasi, subtotal, penawaran penyesuaian stok)
- Riwayat Belanja (ringkasan pengeluaran bulanan, filter rentang tanggal dan nominal, bukti transaksi)
- Dashboard Beranda (total bahan, daftar aktif, pengeluaran bulan ini, bahan yang perlu perhatian)

## Struktur Repository

```
.
├── app/                  Aplikasi Android (Kotlin + Jetpack Compose, MVVM)
├── backend/              REST API PHP 8.2 native + mysqli (dijalankan di XAMPP)
│   ├── koneks.php        Koneksi MySQL dapurku
│   ├── helpers.php       Envelope JSON, JWT HS256 manual, CORS, pagination
│   ├── sql/schema.sql    Skema 6 tabel utama + tabel sesi
│   └── v1/               Endpoint per modul (auth, kategori, bahan, ...)
└── DapurKU_SRS_0249.pdf  Dokumen SRS
```

Backend yang sama juga diarsipkan di repository khusus API: https://github.com/sheilloputratama/0249_API_Dapurku

## Cara Menjalankan Backend

Prasyarat: XAMPP dengan PHP 8.2, Apache, dan MySQL.

1. Nyalakan Apache dan MySQL di XAMPP. Apache disetel `Listen 1913`
   di `C:\xampp\apache\conf\httpd.conf`.
2. Import `backend/sql/schema.sql` ke MySQL (phpMyAdmin atau CLI) — membuat
   database `dapurku` beserta tabel dan 7 kategori awal.
3. Salin isi folder `backend/` ke `C:\xampp\htdocs\umyTI\`, lalu salin
   `config_local.example.php` menjadi `config_local.php` di folder yang sama
   dan isi secret JWT acak di dalamnya. File `config_local.php` **tidak**
   ikut ke repository karena berisi secret.
4. Cek API hidup lewat `http://localhost:1913/umyTI/v1/health`.

Konvensi API: base URL `http://localhost:1913/umyTI/v1`, format JSON,
amplop `success/message/data/errors/meta`, autentikasi header
`Authorization: Bearer <access_token>`. Rincian endpoint ada di Appendix D SRS.

## Cara Menjalankan Aplikasi Android

Prasyarat: Android Studio (JDK 17) dan emulator Android / perangkat Android 8.0+.

1. Buka folder repository ini di Android Studio, tunggu Gradle sync.
2. `BASE_URL` diatur di `app/build.gradle.kts` (`BuildConfig.BASE_URL`).
   Default untuk emulator: `http://10.0.2.2:1913/umyTI/v1/`
   (10.0.2.2 adalah alamat laptop dari emulator). Untuk HP fisik, ganti
   dengan IP LAN laptop yang satu jaringan Wi-Fi dengan HP.
3. Jalankan aplikasi ke emulator/perangkat.
4. Akun uji lokal (disimpan di database MySQL lokal, bukan kredensial produksi):
   email `dapur@dapurku.id`, password `rahasia123` — atau daftar baru lewat
   layar Register.

## Teknologi

| Lapisan | Isi |
|---|---|
| Android | Kotlin, Jetpack Compose + Material 3, Navigation Compose, MVVM, Retrofit + OkHttp + kotlinx.serialization, Coil, DataStore |
| Backend | PHP 8.2 native, mysqli (prepared statement), JWT HS256 manual, tanpa framework |
| Database | MySQL/MariaDB (6 tabel, atribut dinamis JSON) |
| Lingkungan | Apache/XAMPP port 1913 |

Struktur folder Android mengikuti pola praktikum pertemuan 12
(`modeldata`, `apiservice`, `repositori`, `uicontroller/{route,view,viewmodel}`),
dengan tambahan `SesiManager` (DataStore) serta interceptor/authenticator token.

## Catatan Keputusan Penting

- Access Token berlaku unlimited dan Refresh Token berlaku sampai dicabut
  saat logout (keputusan ISS-06 di SRS); field `expires_in` bernilai null.
- Jumlah saran daftar otomatis minimal 1 mengikuti BR-03, karena jumlah
  item belanja wajib > 0 (REQ-3.4.8).
- Nama (pengguna, kategori, bahan, daftar, item, toko) tidak boleh
  mengandung angka — divalidasi di aplikasi dan di server.
- Tanggal belanja tidak boleh melebihi hari ini (date picker dibatasi
  maksimal hari ini); tanggal rencana minimal hari ini sesuai SRS 5.2.

## Progres Pengembangan

- Backend REST API selesai: skema database, auth JWT, lima modul CRUDS,
  daftar otomatis, dashboard, upload bukti transaksi — teruji end-to-end.
- Aplikasi Android: fondasi + auth, lalu kategori dan bahan, lalu belanja
  (daftar otomatis, item, checklist), riwayat dan profil — seluruh
  15 layar SRS terimplementasi dan terverifikasi di emulator.
- Penyesuaian terakhir: date picker di semua field tanggal, validasi nama
  tanpa angka di UI dan backend, dan batas lebar konten responsif.
