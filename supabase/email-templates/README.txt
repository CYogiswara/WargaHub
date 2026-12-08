TEMPLATE EMAIL AUTH WARGAHUB

1. Confirm sign up
Subject: Konfirmasikan emailmu | WargaHub
Body: salin seluruh isi confirm-signup.html.

2. Reset password
Subject: Atur ulang password akunmu | WargaHub
Body: salin seluruh isi reset-password.html.

PEMASANGAN
Buka proyek Supabase > Authentication > Email > Templates
(atau halaman Email Templates pada dashboard).
Pilih jenis email, isi Subject dan Source/HTML, lalu simpan.
File lokal ini tidak otomatis mengubah konfigurasi Supabase.

PENTING
Pertahankan {{ .ConfirmationURL }} pada tombol dan tautan cadangan.
Jangan menggantinya dengan deep link wargahub:// langsung:
tautan Supabase harus memverifikasi permintaan sebelum mengarahkan ke aplikasi.
Tidak ada perubahan pada redirect URL, masa berlaku token, SMTP, atau kode Android.
Gunakan alur nyata dari aplikasi untuk menguji email dan tautan pada HP yang sama.
Jangan memakai tautan produksi dalam preview yang dibagikan.

DESAIN
Warna mengikuti Color.kt saat template dibuat:
merah #D91425, putih #FFFFFF, teks #181818, abu-abu netral.
Warna inline sengaja disalin agar kompatibel dengan klien email;
template Supabase tidak membaca tema Kotlin secara langsung.
Lebar maksimal 520px, tata letak tabel, tanpa font atau gambar eksternal.
Mode gelap email dapat menyesuaikan warna menurut klien penerima.

CHECKPOINT
- Konfirmasi akun: email terbaca, tombol membuka alur konfirmasi aplikasi.
- Reset password: tombol membuka pemulihan, password baru dapat disimpan.
- Uji juga link cadangan dan tampilan email pada layar HP.

