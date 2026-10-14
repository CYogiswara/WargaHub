package org.umn.uts_map_umn.data

// Status sinkronisasi laporan pending ke server.
// TODO: Saat Room diintegrasikan, simpan status ini sebagai kolom di Entity.
enum class SyncStatus {
    PENDING,    // Tersimpan lokal, belum dicoba upload
    UPLOADING,  // Sedang dalam proses upload
    SYNCED,     // Upload berhasil — laporan sudah live di server
    FAILED      // Upload gagal, akan dicoba ulang saat ada koneksi
}

// Model laporan yang belum tersinkronisasi ke server.
//
// TODO: Saat Room diintegrasikan, tambahkan anotasi berikut:
//   @Entity(tableName = "pending_laporan")
//   @PrimaryKey(autoGenerate = true) pada localId
data class PendingLaporan(
    val localId: Int = 0,
    val title: String,
    val location: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val tags: List<String> = emptyList(),
    val description: String = "",
    val localMediaPath: String? = null,
    val mediaType: String = "image",
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val lastError: String? = null
)
