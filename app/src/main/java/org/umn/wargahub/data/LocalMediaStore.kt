package org.umn.wargahub.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object LocalMediaStore {
    private const val DIR = "pending_media"

    suspend fun copyToAppStorage(context: Context, uri: Uri, submissionId: String): String =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val ext = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(resolver.getType(uri)) ?: "jpg"
            val dir = File(context.filesDir, DIR).apply { mkdirs() }
            val target = File(dir, "$submissionId.$ext")
            resolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IOException("Foto tidak bisa dibaca")
            target.absolutePath
        }

    fun delete(path: String?) {
        if (path != null) File(path).delete()
    }
}