# WargaHub — Konteks Proyek MAP

> File ini merangkum seluruh konteks aplikasi Android **WargaHub** untuk digunakan sebagai referensi oleh AI agent.

---

## 1. Gambaran Umum

**WargaHub** adalah aplikasi Android berbasis komunitas yang memungkinkan warga untuk **melaporkan, membaca, dan merespons kejadian di lingkungan sekitar** — mulai dari kemacetan, kecelakaan, barang hilang, hingga informasi cuaca dan acara lokal.

| Atribut | Detail |
|---|---|
| Proyek | MAP (UTS dan UAS) |
| Package Name | `org.umn.wargahub` |
| Application ID | `org.umn.wargahub` |
| Min SDK | 27 (Android 8.1) |
| Target SDK | 37 |
| Bahasa | Kotlin |
| UI Framework | Jetpack Compose + Material 3 |
| Backend | Supabase (PostgreSQL via `postgrest-kt`) |
| Version | 1.0 (versionCode 1) |

---

## 2. Tech Stack & Dependensi

| Library | Versi | Kegunaan |
|---|---|---|
| Jetpack Compose BOM | latest | UI framework utama |
| Material 3 | via BOM | Design system |
| Navigation Compose | via libs | Navigasi antar screen |
| Coil Compose | 2.7.0 | Load gambar dari URL |
| Supabase BOM | 2.4.0 | Backend client |
| `postgrest-kt` | via BOM | Query database Supabase |
| `realtime-kt` | via BOM | Realtime subscription (terpasang, belum dipakai) |
| Ktor Client Android | 2.3.10 | HTTP engine untuk Supabase |
| KotlinX Serialization | 1.6.3 | Serialisasi JSON |
| Material Icons Extended | latest | Ikon tambahan (LocationOn, BookmarkBorder, dll.) |

**Build Config:**
- Java compatibility: Java 11
- Kotlin serialization plugin: `1.9.23`
- Dynamic color: **dimatikan** (menggunakan custom Maroon theme)

---

## 3. Arsitektur & Struktur Paket

```
org.umn.wargahub/
├── MainActivity.kt              # Entry point, memanggil AppNavigation()
├── AppNavigation.kt             # NavHost + master state (laporanList, reporterList)
│
├── Pages/
│   ├── HomePage.kt              # Feed laporan utama + LaporanCard composable
│   ├── FormAddLaporan.kt        # Form posting laporan baru
│   ├── LaporanDetailPage.kt     # Halaman detail satu laporan
│   └── LaporanPage.kt           # Tab Laporan Pending & Laporan Kamu
│
├── data/
│   ├── dataPost.kt              # Data class: Reporter, LaporanItem
│   └── PendingLaporan.kt        # Data class: PendingLaporan + SyncStatus enum
│
├── configs/
│   └── supabaseConfig.kt        # Inisialisasi Supabase client + ReportModel
│
├── util/
│   ├── BottomNavbar.kt          # Custom bottom navigation bar
│   └── LaporanCard.kt           # (Placeholder — LaporanCard masih di HomePage.kt)
│
├── viewmodels/
│   ├── InputFormViewmodel.kt    # ViewModel untuk form input (belum diintegrasikan)
│   └── LaporanViewModel.kt      # ViewModel untuk LaporanPage (pending list + sync state)
│
└── ui/theme/
    ├── Color.kt                 # Definisi warna (Maroon palette)
    ├── Theme.kt                 # WargaHubTheme (Light + Dark)
    └── Type.kt                  # Typography
```

**Pola arsitektur:** Saat ini hybrid — state utama dikelola di `AppNavigation` (hoisted state), ada `ViewModel` untuk form tapi belum diintegrasikan ke `FormAddLaporan.kt`.

---

## 4. Data Model

### `Reporter`
```kotlin
data class Reporter(
    val idReporter: Int,
    val pfpUrl: String,       // URL foto profil
    val username: String,
    val displayName: String,
    val followers: Int,
    val details: String,      // Misal: "Warga Lokal"
    val domicile: String      // Misal: "Gading Serpong"
)
```

### `LaporanItem` (data UI lokal)
```kotlin
data class LaporanItem(
    val idLaporan: Int,
    val title: String,
    val location: String,      // Nama lokasi (teks)
    val tags: List<String>,    // Misal: ["Traffic", "Accident"]
    val imgUrl: String,        // URL gambar
    val description: String,
    val isActive: Boolean,
    val likes: Int,
    val timestamp: String,     // Format: "20 August 2026" atau "Just now"
    val reporter: Reporter
)
```

### `ReportModel` (model Supabase / DB)
```kotlin
@Serializable
data class ReportModel(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("location_name") val locationName: String? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("tags") val tags: List<String> = emptyList(),
    @SerialName("media_url") val mediaUrl: String? = null,
    @SerialName("media_type") val mediaType: String = "image",
)
```

> **Catatan:** `LaporanItem` (UI model) dan `ReportModel` (DB model) adalah dua entitas terpisah. Belum ada layer mapping/repository yang menghubungkan keduanya.

---

## 5. Navigasi

Dikelola oleh `AppNavigation.kt` menggunakan `NavHost` dari Navigation Compose.

| Route | Screen | Keterangan |
|---|---|---|
| `homepage` | `HomePage` | Start destination, feed utama |
| `add_laporan` | `AddLaporanScreen` | Form posting laporan |
| `detail/{idLaporan}` | `LaporanDetailPage` | Detail laporan, param: `idLaporan: Int` |
| `laporan` | `LaporanPage` | Tab Pending & Laporan Kamu |
| `explore` | *(belum ada)* | Terdaftar di navbar, belum ada screen |
| `account` | *(belum ada)* | Terdaftar di navbar, belum ada screen |

**State Management di Navigation:**
- `laporanList: SnapshotStateList<LaporanItem>` — list master semua laporan
- `reporterList: SnapshotStateList<Reporter>` — list master semua reporter
- State di-hoist ke `AppNavigation` dan di-pass down ke setiap screen

---

## 6. Screens

### 6.1 `HomePage`
**File:** `Pages/HomePage.kt`

**Fungsi:**
- Menampilkan feed laporan dalam `LazyColumn`
- Filter berdasarkan tag via horizontal scrollable chip bar
- Klik laporan navigasi ke `detail/{idLaporan}`

**Tag filter yang tersedia:**
`All Alerts`, `Traffic`, `Lost Items`, `Accident`, `Crime`, `Weather`, `Event`

**Composable utama:**
- `HomePage(laporanList, reporterList, currentRoute, onNavigate, onLaporanClick)`
- `LaporanCard(laporan, onClick)` — card ringkasan laporan (didefinisikan di file ini)

---

### 6.2 `AddLaporanScreen` (FormAddLaporan)
**File:** `Pages/FormAddLaporan.kt`

**Fungsi:** Form untuk membuat laporan baru

**Fields:**

| Field | Tipe Input | Keterangan |
|---|---|---|
| Media | Box clickable | Upload foto/video (UI sudah ada, logika belum) |
| Title | `OutlinedTextField` | Judul kejadian |
| Incident Location | `OutlinedTextField` + GPS button | Lokasi (GPS button belum diimplementasi) |
| Tags | Multi-select chip (`FlowRow`) | Pilihan: `Trend`, `Lost Items`, `Traffic`, `Accident`, `Crime`, `Weather`, `Event` |
| Detailed Description | `OutlinedTextField` multi-line | Deskripsi detail |

**Submit:** Button "Publish Community Alert" memanggil `onAddLaporan(title, location, tags, imgUrl, description)`

**Validasi:** Hanya cek `title.isNotEmpty()` sebelum submit

**Warna khusus (hardcoded):**
- `PrimaryDarkRed = Color(0xFFA32A2A)` — warna primary form
- Tidak menggunakan `MaterialTheme`, warna di-hardcode

---

### 6.3 `LaporanDetailPage`
**File:** `Pages/LaporanDetailPage.kt`

**Fungsi:** Menampilkan detail lengkap satu laporan

**Konten:**
- Hero image header (280dp, `ContentScale.Crop`)
- Floating back button + bookmark button di atas gambar
- Tag badges (maksimal 2 tag ditampilkan)
- Likes/votes badge
- Judul laporan
- Lokasi dengan icon pin
- Info reporter (foto profil, nama, detail, timestamp, domicile)
- Button "View on Maps" callback `onViewOnMapClick(location)` (**belum diimplementasi**)
- Divider + deskripsi lengkap

---

## 7. Komponen Reusable

### `CustomBottomNavigationBar`
**File:** `util/BottomNavbar.kt`

Navigasi bawah kustom dengan 5 item:

| Item | Route | Icon |
|---|---|---|
| Home | `homepage` | `Icons.Outlined.Home` |
| Explore | `explore` | `Icons.Outlined.GridView` |
| **Add** | `add_laporan` | `Icons.Default.Add` (FAB merah, terangkat ke atas) |
| Laporan | `laporan` | `Icons.Outlined.Description` |
| Account | `account` | `Icons.Outlined.Person` |

Warna aktif: `ActiveRed = Color(0xFFA32A2A)`, warna inaktif: `InactiveGray = Color(0xFF9CA3AF)`

---

## 8. Supabase Configuration

**File:** `configs/supabaseConfig.kt`

```
Supabase URL: https://iqlpzfetgbqtlvgapaqj.supabase.co
Plugin yang diinstall: Postgrest
```

> **Status:** Supabase client sudah terkonfigurasi, tapi **belum digunakan** di screens manapun. Semua data saat ini masih menggunakan dummy data hardcoded di `AppNavigation.kt`.

---

## 9. Tema & Design System

**Theme:** `WargaHubTheme` (mendukung Light & Dark mode)

**Palet warna utama (Maroon):**

| Token | Light | Dark |
|---|---|---|
| Primary | `#8C1D18` (Maroon) | `#FFB4AB` |
| Surface | `#FFFBFF` | `#201A19` |
| Secondary | `#77574F` | sama |
| Error | `#BA1A1A` | sama |

**Dynamic color:** Dimatikan secara eksplisit (`dynamicColor = false`)

---

## 10. Status Implementasi & TODOs

| Fitur | Status | Keterangan |
|---|---| ---|
| Feed laporan (HomePage) | Done | Dengan filter tag |
| Detail laporan | Done | Tampilan lengkap |
| Form tambah laporan | UI Done | Submit ke local state saja |
| Bottom Navigation | Done | 5 tab, kustom |
| **LaporanPage (tab UI)** | **Done** | **Tab Pending + Laporan Kamu (placeholder)** |
| **PendingLaporan model** | **Done** | **Siap migrasi ke Room Entity** |
| **LaporanViewModel** | **Done** | **StateFlow + TODO stubs untuk Room & WorkManager** |
| Upload media (foto/video) | Belum | UI ada, logika belum |
| GPS / detect location | Belum | Button ada, logika belum |
| View on Maps | Belum | Callback kosong |
| Integrasi Supabase | Belum | Client siap, belum dihubungkan |
| InputFormViewmodel | Belum diintegrasikan | Ada tapi belum dipakai di form |
| Offline: Room DB | Belum | Struktur folder `data/local` sudah ada |
| Offline: SyncWorker | Belum | Folder `worker` sudah ada |
| Offline: NetworkMonitor | Belum | Akan inject ke LaporanViewModel |
| Screen: Explore | Belum ada | Route terdaftar di navbar |
| Screen: Laporan Kamu | Placeholder | Tab ada di LaporanPage, konten belum |
| Screen: Account/Profile | Belum ada | Route terdaftar di navbar |
| Autentikasi user | Belum ada | `user_id` ada di `ReportModel` |
| Mapping LaporanItem ke ReportModel | Belum ada | Dua model terpisah tanpa koneksi |
| LaporanCard di `util/LaporanCard.kt` | Placeholder | Implementasi masih di `HomePage.kt` |

---

## 11. Konvensi Kode

- **Bahasa UI:** Campuran Indonesia & Inggris (judul screen bahasa Indonesia, kode bahasa Inggris)
- **Dummy data:** Hardcoded di `AppNavigation.kt` menggunakan reporter "Budi Man" dan 3 laporan contoh
- **State hoisting:** State di-lift ke `AppNavigation`, bukan ke ViewModel (kecuali `InputFormViewmodel` yang belum dipakai)
- **Warna hardcoded:** `FormAddLaporan.kt` dan `BottomNavbar.kt` menggunakan warna hardcoded, tidak melalui `MaterialTheme`
