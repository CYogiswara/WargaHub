package org.umn.wargahub.data

import android.content.Context
import android.net.Uri
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.umn.wargahub.configs.PROFILE_AVATAR_BUCKET
import org.umn.wargahub.configs.supabase
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.UUID

data class UploadedAvatar(
    val ownerId: String,
    val objectPath: String,
    val publicUrl: String
)

class AvatarRepository(
    private val client: SupabaseClient = supabase
) {
    suspend fun upload(
        context: Context,
        ownerId: String,
        uri: Uri
    ): UploadedAvatar {
        requireOwner(ownerId)

        val resolver = context.applicationContext.contentResolver

        val photo = withContext(Dispatchers.IO) {
            val mimeType = resolver.getType(uri)
                ?.lowercase(Locale.ROOT)

            val extension = when (mimeType) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> throw IllegalArgumentException(
                    "Gunakan foto JPEG, PNG, atau WebP."
                )
            }

            val bytes = resolver.openInputStream(uri)?.use { input ->
                ByteArrayOutputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0

                    while (true) {
                        currentCoroutineContext().ensureActive()

                        val read = input.read(buffer)
                        if (read == -1) break

                        total += read

                        require(total <= MAX_AVATAR_BYTES) {
                            "Ukuran foto maksimal 5 MiB."
                        }

                        output.write(buffer, 0, read)
                    }

                    output.toByteArray()
                }
            } ?: error("Foto tidak dapat dibaca.")

            require(bytes.isNotEmpty()) {
                "File foto kosong."
            }

            Triple(bytes, requireNotNull(mimeType), extension)
        }

        // Periksa lagi setelah pembacaan file.
        requireOwner(ownerId)

        val objectPath = "$ownerId/${UUID.randomUUID()}.${photo.third}"
        val bucket = client.storage.from(PROFILE_AVATAR_BUCKET)

        bucket.upload(objectPath, photo.first) {
            upsert = false
            contentType = ContentType.parse(photo.second)
        }

        return UploadedAvatar(
            ownerId = ownerId,
            objectPath = objectPath,
            publicUrl = bucket.publicUrl(objectPath)
        )
    }

    fun ownedObjectPathOrNull(
        ownerId: String,
        publicUrl: String?
    ): String? {
        if (ownerId.isBlank() || publicUrl.isNullOrBlank()) return null

        val prefix = client.storage
            .from(PROFILE_AVATAR_BUCKET)
            .publicUrl("$ownerId/")

        if (!publicUrl.startsWith(prefix)) return null

        val fileName = publicUrl.removePrefix(prefix)

        if (
            fileName.isBlank() ||
            fileName == "." ||
            fileName == ".." ||
            fileName.any { it == '/' || it == '\\' || it == '?' || it == '#' }
        ) return null

        return "$ownerId/$fileName"
    }

    suspend fun deleteOwnedAvatar(
        ownerId: String,
        objectPath: String
    ) {
        requireOwner(ownerId)

        val parts = objectPath.split("/")

        require(
            parts.size == 2 &&
                    parts[0] == ownerId &&
                    parts[1].isNotBlank() &&
                    parts[1] != "." &&
                    parts[1] != ".."
        ) {
            "Alamat avatar tidak sesuai dengan pemilik."
        }

        client.storage.from(PROFILE_AVATAR_BUCKET)
            .delete(objectPath)
    }

    private suspend fun requireOwner(ownerId: String) {
        require(ownerId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        client.auth.awaitInitialization()

        check(client.auth.currentUserOrNull()?.id == ownerId) {
            "Sesi akun tidak sesuai dengan pemilik avatar."
        }
    }

    companion object {
        private const val MAX_AVATAR_BYTES = 5 * 1024 * 1024
    }
}