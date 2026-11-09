================================================================================
  WARGAHUB — Aplikasi Pelaporan Warga Berbasis Komunitas
  Proyek MAP (UTS dan UAS) - IF570L Lab Mobile Application Programming
  Universitas Multimedia Nusantara (UMN) — Program Studi Informatika
================================================================================


--------------------------------------------------------------------------------
  DESKRIPSI APLIKASI
--------------------------------------------------------------------------------

WargaHub adalah aplikasi Android untuk pelaporan dan berbagi informasi antar
warga di suatu area. Pengguna dapat melihat laporan kejadian terbaru (kemacetan,
kecelakaan, event, dll), menambahkan laporan baru dengan foto dan lokasi, serta
memantau status laporan yang sudah dikirim.

Aplikasi dibangun menggunakan Jetpack Compose dengan Material 3, menerapkan
custom theme (Color Scheme, Typography, Shape), state management bertingkat,
navigasi antar layar dengan argumen, dan validasi form input.

Teknologi: Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, NavHost


--------------------------------------------------------------------------------
  ANGGOTA KELOMPOK
--------------------------------------------------------------------------------

  1. Muhammad Daniel Azmi               (00000113459)
  2. Christopher Yogiswara Leandro S.   (00000113604)
  3. Bagus Kuncoro Adi Yuwono           (00000113628)
  4. Dheryl Christofer Yahya            (00000113470)


--------------------------------------------------------------------------------
  SISTEM KERJA KELOMPOK
--------------------------------------------------------------------------------

Kelompok bekerja secara asynchronous — setiap anggota mengerjakan bagian yang
sudah disepakati secara mandiri, kemudian hasil pekerjaan digabungkan melalui
version control (Git). Koordinasi dilakukan untuk memastikan konsistensi tema,
navigasi, dan data dummy yang digunakan antar layar.


--------------------------------------------------------------------------------
  PEMBAGIAN TUGAS
--------------------------------------------------------------------------------

  Muhammad Daniel Azmi (00000113459)
  - LaporanPage (tab Laporan Pending & Laporan Kamu)
  - LaporanViewModel (state management halaman laporan)
  - Implementasi StateFlow dan UI state untuk status offline & sinkronisasi

  Christopher Yogiswara Leandro S. (00000113604)
  - FormAddLaporan (form input + validasi)
  - MockCamera (simulasi UI kamera)
  - HomePage (daftar laporan & filter tag)
  - Dummy data realistis untuk seluruh layar

  Bagus Kuncoro Adi Yuwono (00000113628)
  - Prototype desain awal aplikasi
  - ExplorePage & AccountPage (placeholder layar navigasi)
  - Video demo aplikasi

  Dheryl Christofer Yahya (00000113470)
  - LaporanDetailPage (halaman detail laporan)
  - Data class & model data (LaporanItem, Reporter, dll)


================================================================================
