package org.umn.uts_map_umn.data

// ============================================================
// PendingLaporan.kt
//
// Model untuk laporan yang tersimpan secara lokal (offline).
// Dirancang agar mudah dimigrasi ke Room Entity di masa depan:
//
//   @Entity(tableName = "pending_laporan")
//   data class PendingLaporan(
//       @PrimaryKey(autoGenerate = true) val localId: Int = 0,
//       ...
//   )
// ============================================================

/**
 * Status sinkronisasi laporan pending.
 */
enum class SyncStatus {
    /** Tersimpan lokal, belum pernah dicoba upload. */
    PENDING,

    /** Sedang dalam proses upload ke Supabase. */
    UPLOADING,

    /** Upload berhasil — laporan sudah live di server. */
    SYNCED,

    /** Upload gagal, akan dicoba ulang saat ada koneksi. */
    FAILED
}

/**
 * Representasi laporan yang belum tersinkronisasi ke server.
 *
 * Saat Room diintegrasikan, tambahkan:
 *   @Entity(tableName = "pending_laporan")
 * dan anotasi @PrimaryKey, @ColumnInfo sesuai kebutuhan.
 */
data class PendingLaporan(
    /** ID unik lokal (akan menjadi primary key Room). */
    val localId: Int = 0,

    /** Judul laporan — wajib diisi. */
    val title: String,

    /** Nama lokasi kejadian (teks bebas). */
    val location: String = "",

    /** Koordinat GPS latitude — null jika tidak dideteksi. */
    val latitude: Double? = null,

    /** Koordinat GPS longitude — null jika tidak dideteksi. */
    val longitude: Double? = null,

    /** Daftar tag yang dipilih user. */
    val tags: List<String> = emptyList(),

    /** Deskripsi detail laporan. */
    val description: String = "",

    /**
     * Path atau URI file media lokal (foto/video).
     * Saat offline, simpan path local storage; saat online upload ke Supabase Storage
     * lalu ganti dengan URL remote.
     */
    val localMediaPath: String? = null,

    /** Jenis media: "image" atau "video". */
    val mediaType: String = "image",

    /** Timestamp saat laporan dibuat (epoch millis). */
    val createdAt: Long = System.currentTimeMillis(),

    /** Status sinkronisasi laporan ini. */
    val syncStatus: SyncStatus = SyncStatus.PENDING,

    /**
     * Pesan error terakhir saat upload gagal.
     * Berguna untuk debugging & menampilkan info ke user.
     */
    val lastError: String? = null
)
