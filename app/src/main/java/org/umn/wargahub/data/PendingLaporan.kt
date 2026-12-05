package org.umn.wargahub.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// Status sinkronisasi laporan pending ke server.
// TODO: Saat Room diintegrasikan, simpan status ini sebagai kolom di Entity.
enum class SyncStatus {
    PENDING,    // Tersimpan lokal, belum dicoba upload
    WAITING_AUTH, // Menunggu sesi akun pemilik laporan
    UPLOADING,  // Sedang dalam proses upload
    SYNCED,     // Upload berhasil — laporan sudah live di server
    FAILED      // Upload gagal, akan dicoba ulang saat ada koneksi
}

@Entity(
    tableName = "pending_laporan",
    indices = [Index(value = ["submissionId"], unique = true)]
)
data class PendingLaporan(
    @PrimaryKey(autoGenerate = true)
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
    val lastError: String? = null,
    val submissionId: String = UUID.randomUUID().toString(),
    val userId: String? = null
)
