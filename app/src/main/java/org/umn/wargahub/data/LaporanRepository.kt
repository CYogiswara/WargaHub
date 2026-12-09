package org.umn.wargahub.data

import android.util.Log
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import org.umn.wargahub.BuildConfig
import org.umn.wargahub.configs.REPORTS_TABLE
import org.umn.wargahub.configs.REPORT_MEDIA_BUCKET
import org.umn.wargahub.configs.ReportModel
import org.umn.wargahub.configs.supabase
import java.io.File
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object FlexibleStringListSerializer : KSerializer<List<String>> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleStringList", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): List<String> {
        return try {
            if (decoder is JsonDecoder) {
                val element = decoder.decodeJsonElement()
                when {
                    element is JsonArray -> {
                        element.mapNotNull { item ->
                            runCatching { item.jsonPrimitive.content }.getOrNull()
                        }
                    }
                    element is JsonPrimitive && element.isString -> {
                        val content = element.content
                        if (content.isNotBlank()) listOf(content) else emptyList()
                    }
                    else -> emptyList()
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun serialize(encoder: Encoder, value: List<String>) {
        encoder.encodeSerializableValue(ListSerializer(String.serializer()), value)
    }
}

// Satu baris dari tabel `reports` saat dibaca (termasuk kolom yang diisi server).
@Serializable
data class ReportRow(
    @SerialName("id") val id: Long,
    @SerialName("created_at") val createdAt: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("location_name") val locationName: String? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("tags") val tags: List<String> = emptyList(),
    @SerialName("media_url") val mediaUrl: String? = null,
    @SerialName("media_type") val mediaType: String = "image",
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("liked_by") val likedBy: List<String> = emptyList(),
)

// Kolom laporan yang boleh diubah pemiliknya.
// Foto tidak bisa diganti lewat edit.
@Serializable
data class ReportUpdate(
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("location_name") val locationName: String?,
    @SerialName("latitude") val latitude: Double?,
    @SerialName("longitude") val longitude: Double?,
    @SerialName("tags") val tags: List<String>,
)

// Tampilan umum ketika profil pembuat laporan tidak tersedia.
val anonymousReporter = Reporter(
    idReporter = 0,
    pfpUrl = "",
    username = "warga",
    displayName = "Warga",
    followers = 0,
    details = "Warga Lokal",
    domicile = "",
)

private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)

private fun formatTimestamp(raw: String): String =
    runCatching { OffsetDateTime.parse(raw).format(dateFormatter) }.getOrDefault(raw)

fun ReportRow.toLaporanItem(
    profile: UserProfile? = null
): LaporanItem {
    val ownerProfile = profile?.takeIf {
        it.id == userId
    }

    val reporter = if (ownerProfile != null) {
        anonymousReporter.copy(
            pfpUrl = ownerProfile.avatarUrl.orEmpty(),
            username = ownerProfile.username
                ?.takeIf { it.isNotBlank() }
                ?: "warga",
            displayName = ownerProfile.displayName,
            domicile = ownerProfile.location.orEmpty()
        )
    } else {
        anonymousReporter
    }

    val uniqueLikers = likedBy.distinct().size

    return LaporanItem(
        idLaporan = id.toInt(),
        title = title,
        location = locationName.orEmpty(),
        tags = tags,
        imgUrl = mediaUrl.orEmpty(),
        description = description,
        isActive = true,
        likes = uniqueLikers,
        timestamp = formatTimestamp(createdAt),
        reporter = reporter,
        userId = userId,
        latitude = latitude,
        longitude = longitude,
        createdAt = createdAt,
        likedBy = likedBy
    )
}

object LaporanRepository {
    // Ambil semua laporan, terbaru lebih dulu.
    suspend fun fetchLaporan(): List<LaporanItem> {
        val reports = supabase.from(REPORTS_TABLE)
            .select {
                order("created_at", Order.DESCENDING)
                order("id", Order.DESCENDING)
            }
            .decodeList<ReportRow>()

        val ownerIds = reports
            .mapNotNull { it.userId }
            .distinct()

        val profiles: Map<String, UserProfile> = try {
            ProfileRepository().fetchProfiles(ownerIds)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(
                    "WargaHubProfiles",
                    "Profil pembuat belum dapat dimuat.",
                    e
                )
            }

            emptyMap()
        }

        return reports.map { report ->
            val profile = report.userId?.let { profiles[it] }
            report.toLaporanItem(profile)
        }
    }

    suspend fun updateLikedBy(id: Int, newLikedBy: List<String>) {
        try {
            val payloadValue: Any? = when {
                newLikedBy.isEmpty() -> null
                newLikedBy.size == 1 -> newLikedBy.first()
                else -> newLikedBy
            }
            supabase.from(REPORTS_TABLE)
                .update(mapOf("liked_by" to payloadValue)) {
                    filter {
                        eq("id", id)
                    }
                }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                supabase.from(REPORTS_TABLE)
                    .update(mapOf("liked_by" to newLikedBy)) {
                        filter {
                            eq("id", id)
                        }
                    }
            } catch (e2: CancellationException) {
                throw e2
            } catch (e2: Exception) {
                Log.w("LaporanRepository", "Gagal memperbarui liked_by di Supabase", e2)
            }
        }
    }

    suspend fun updateReport(id: Int, changes: ReportUpdate): LaporanItem {
        val ownerId = requireSignedInUserId()

        val updated = supabase.from(REPORTS_TABLE)
            .update(changes) {
                select()
                filter {
                    eq("id", id)
                    eq("user_id", ownerId)
                }
            }
            .decodeList<ReportRow>()

        val row = updated.firstOrNull()
            ?: throw IllegalStateException("Laporan tidak ditemukan atau bukan milik akun ini.")

        return row.toLaporanItem()
    }

    suspend fun deleteReport(laporan: LaporanItem) {
        val ownerId = requireSignedInUserId()

        check(laporan.userId == ownerId) {
            "Laporan ini bukan milik akun yang sedang masuk."
        }

        val deleted = supabase.from(REPORTS_TABLE)
            .delete {
                select()
                filter {
                    eq("id", laporan.idLaporan)
                    eq("user_id", ownerId)
                }
            }
            .decodeList<ReportRow>()

        check(deleted.isNotEmpty()) {
            "Laporan tidak ditemukan atau bukan milik akun ini."
        }

        val mediaPath = ownedMediaPath(ownerId, laporan.imgUrl) ?: return
        try {
            supabase.storage.from(REPORT_MEDIA_BUCKET).delete(mediaPath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("LaporanRepository", "Foto laporan gagal dihapus: $mediaPath", e)
        }
    }

    private suspend fun requireSignedInUserId(): String {
        supabase.auth.awaitInitialization()
        val userId = supabase.auth.currentUserOrNull()?.id
        check(!userId.isNullOrBlank()) {
            "Sesi akun belum tersedia. Silakan masuk terlebih dahulu."
        }
        return userId
    }

    private fun ownedMediaPath(ownerId: String, publicUrl: String): String? {
        if (publicUrl.isBlank()) return null

        val prefix = supabase.storage.from(REPORT_MEDIA_BUCKET).publicUrl("$ownerId/")
        if (!publicUrl.startsWith(prefix)) return null

        val fileName = publicUrl.removePrefix(prefix).substringBefore("?")
        if (fileName.isBlank() || fileName.contains("/")) return null

        return "$ownerId/$fileName"
    }

    suspend fun sendPendingReport(laporan: PendingLaporan) {
        supabase.auth.awaitInitialization()

        val ownerId = laporan.userId
        check(!ownerId.isNullOrBlank()) {
            "Laporan belum memiliki identitas pemilik."
        }

        check(supabase.auth.currentUserOrNull()?.id == ownerId) {
            "Akun aktif tidak sesuai dengan pemilik laporan."
        }

        val mediaUrl = laporan.localMediaPath?.let { path ->
            uploadMedia(
                ownerId = ownerId,
                submissionId = laporan.submissionId,
                path = path
            )
        }

        check(supabase.auth.currentUserOrNull()?.id == ownerId) {
            "Sesi akun berubah selama proses pengiriman."
        }

        val payload = ReportModel(
            submissionId = laporan.submissionId,
            userId = ownerId,
            title = laporan.title,
            description = laporan.description,
            locationName = laporan.location,
            latitude = laporan.latitude,
            longitude = laporan.longitude,
            tags = laporan.tags,
            mediaUrl = mediaUrl,
            mediaType = laporan.mediaType
        )

        supabase.from(REPORTS_TABLE).upsert(payload) {
            onConflict = "submission_id"
            ignoreDuplicates = true
        }
    }

    private suspend fun uploadMedia(
        ownerId: String,
        submissionId: String,
        path: String
    ): String? {
        val file = File(path)
        if (!file.exists()) return null

        val extension = file.extension.ifBlank { "jpg" }
        val objectPath = "$ownerId/$submissionId.$extension"

        val bucket = supabase.storage.from(REPORT_MEDIA_BUCKET)

        val bytes = withContext(Dispatchers.IO) {
            file.readBytes()
        }

        bucket.upload(objectPath, bytes) {
            upsert = true
        }

        return bucket.publicUrl(objectPath)
    }
}
