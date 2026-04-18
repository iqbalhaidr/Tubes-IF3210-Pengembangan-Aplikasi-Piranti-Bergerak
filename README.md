# Nimons360

Aplikasi pelacak lokasi keluarga berbasis Android yang memungkinkan pengguna memantau lokasi anggota keluarga secara real-time, bergabung ke grup keluarga, dan berinteraksi melalui peta interaktif.

## Anggota Kelompok

| Nama | NIM |
|------|-----|
| SyahRizal Bani Khairan | 13523063 |
| Muhammad Iqbal Haidar | 13523111 |
| Ferdin Arsenarendra Purtadi | 13523117 |

## Pembagian Tugas

| Fitur | Pengerjaan |
|-------|------------|
| | |

## Fitur yang Diimplementasikan

### Fitur Wajib
- **Login** — Autentikasi pengguna dengan email dan password
- **Profile** — Melihat dan mengubah nama profil pengguna
- **Home** — Menampilkan daftar family yang diikuti dan ditemukan
- **Map** — Peta interaktif dengan pelacakan lokasi real-time via WebSocket
- **Families** — Daftar semua family dengan fitur pencarian dan filter
- **Family Detail** — Detail family, daftar anggota, kode bergabung, leave family
- **Create Family** — Membuat family baru dengan nama dan ikon
- **Network Sensing** — Deteksi koneksi internet dan notifikasi saat offline

### Fitur Bonus
- **Mark Favorite** — Pin/unpin family ke bagian atas daftar (disimpan lokal dengan Room)
- **Accessibility Testing** — Pengujian aksesibilitas menggunakan Accessibility Scanner dengan perbaikan kontras, touch target, dan screen reader

## Library yang Digunakan

| Library | Kegunaan |
|---------|----------|
| Jetpack Compose + Material3 | UI framework deklaratif |
| Navigation Compose | Navigasi antar screen |
| ViewBinding | Binding layout XML ke kode Kotlin |
| Retrofit + OkHttp | HTTP client untuk komunikasi dengan REST API |
| Kotlinx Serialization | Serialisasi/deserialisasi JSON |
| DataStore Preferences | Penyimpanan token dan info user secara persisten |
| Room Database | Database lokal untuk menyimpan data family yang di-pin |
| Coil | Loading dan caching gambar dari URL |
| OSMDroid | Peta interaktif berbasis OpenStreetMap |
| Google Play Services Location | Mendapatkan lokasi GPS perangkat |
| OkHttp WebSocket | Komunikasi real-time untuk live tracking lokasi |
| AndroidX Security Crypto | Enkripsi token autentikasi |

## Screenshot

<!-- Tambahkan screenshot aplikasi di sini -->

| Login | Home | Map |
|-------|------|-----|
| | | |

| Families | Family Detail | Profile |
|----------|---------------|---------|
| | | |

## Jumlah Jam Pengerjaan

| Nama | Jam |
|------|-----|
| Rizal Bani Khairan | |
| Muhammad Iqbal Haidar | |
| Ferdin Arsenarendra Purtadi | |
