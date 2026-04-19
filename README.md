# Nimons360, Location Sharing Application

Aplikasi pelacak lokasi keluarga berbasis Android yang memungkinkan pengguna memantau lokasi anggota keluarga secara real-time, bergabung ke grup keluarga, dan berinteraksi melalui peta interaktif. Dikembangkan menggunakan Kotlin-Android Native dengan XML (Halaman login, profile, create family, family details) dan Jetpack Compose (halaman home, map, families).

## Spesifikasi yang Diimplementasikan

### Fitur Wajib
- **Login** — Autentikasi pengguna dengan email dan password
- **Home** — Menampilkan daftar family yang diikuti dan ditemukan
- **Create Family** — Membuat family baru dengan nama dan ikon
- **Family Detail** — Detail family, daftar anggota, kode bergabung, leave family
- **Join & Leave Family** — Fungsional untuk masuk dan keluar family
- **Families** — Daftar semua family dengan fitur pencarian, pinned, dan filter
- **Map & GPS** — Peta interaktif dengan pelacakan lokasi real-time via WebSocket serta fitur pencarian
- **Profile** — Melihat dan mengubah nama profil pengguna serta logout
- **Network Sensing** — Deteksi koneksi internet dan notifikasi saat offline
- **Spesifikasi OpenAPI** — Spesifikasi OpenAPI untuk setiap kontrak OpenAPI

### Fitur Bonus
- **Search Family** — Pencarian family berdasarkan nama pada halaman Families dengan filter "All" dan "My Families"
- **Internet Status** — Mendeteksi dan mengirimkan status koneksi internet pengguna ("wifi" / "mobile") melalui WebSocket, ditampilkan pada detail pengguna lain di peta
- **Mark Favorite Location** — Menandai suatu lokasi sebagai Favorite Location dengan penanda bintang di map

## Library yang Digunakan

| Library | Fungsi |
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

| Keterangan | Screenshot | Keterangan | Screenshot |
|------------|------------|------------|------------|
| **Login** | <img src="./docs/images/Login.jpg" width="200"> | **Home** | <img src="./docs/images/Home.jpg" width="200"> |
| **Profile** | <img src="./docs/images/Profile.jpg" width="200"> | **Edit Profile** | <img src="./docs/images/Edit_Profile.jpg" width="200"> |
| **Families Tab & Pinned** | <img src="./docs/images/Families.jpg" width="200"> | **Search Family & Filter** | <img src="./docs/images/Family_Search.jpg" width="200">
| **Create Family** | <img src="./docs/images/Create_Family.jpg" width="200"> | **Network Sensing** | <img src="./docs/images/Network_Sensing.jpg" width="200"> |
| **Family Detail (Member)** | <img src="./docs/images/Family_Detail_Member.jpg" width="200"> | **Family Detail (Non-Member)** | <img src="./docs/images/Family_Detail_NonMember.jpg" width="200"> |
| **Join Family** | <img src="./docs/images/Join_Family.jpg" width="200"> | **Leave Family** | <img src="./docs/images/Leave_Family.jpg" width="200"> |
| **Map with User Info** | <img src="./docs/images/Map.jpg" width="200"> | **Map Search & Filter** | <img src="./docs/images/Map_Search_Filter.jpg" width="200"> |
| **Add Favorite Location** | <img src="./docs/images/Add_Location.jpg" width="200"> | **See, Edit, Delete Favorite Location** | <img src="./docs/images/See_Edit_Delete_Location.jpg" width="200"> |

## Kontributor

| NIM | Nama | Tugas | Jam Kerja |
|-----|------|-----|-----|
| 13523063 | Syahrizal Bani Khairan | auth, login, families tab, map, websocket, openapi, family search, internet status, map search | 20 |
| 13523111 | Muhammad Iqbal Haidar | create family, family detail, join family, leave family, websocket, mark favorite location | 20 |
| 13523117 | Ferdin Arsenarendra Purtadi | header, navbar, home, profile, logout, network sensing | 20 |

