package org.umn.wargahub.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import org.umn.wargahub.configs.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.storage.storage
import org.umn.wargahub.configs.PROFILE_AVATAR_BUCKET

class ProfileRepository(
    private val client: SupabaseClient = supabase
) {
    suspend fun fetchProfile(userId: String): UserProfile? {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        return client.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeList<UserProfile>()
            .singleOrNull()
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        username: String,
        location: String
    ): UserProfile {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        val name = displayName.trim()

        require(name.isNotBlank()) {
            "Nama tidak boleh kosong."
        }

        client.auth.awaitInitialization()

        check(client.auth.currentUserOrNull()?.id == userId) {
            "Sesi akun tidak sesuai dengan pemilik profil."
        }

        val changes = buildJsonObject {
            put("display_name", name)
            put("username", username.trim().takeIf { it.isNotEmpty() })
            put("location", location.trim().takeIf { it.isNotEmpty() })
        }

        return client.from("profiles")
            .update(changes) {
                filter {
                    eq("id", userId)
                }
                select()
            }
            .decodeSingleOrNull<UserProfile>()
            ?: error("Profil tidak ditemukan atau perubahan tidak diizinkan.")
    }

    suspend fun updateAvatar(
        userId: String,
        avatar: UploadedAvatar
    ): UserProfile {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        require(avatar.ownerId == userId) {
            "Pemilik avatar tidak sesuai dengan profil."
        }

        val parts = avatar.objectPath.split("/")

        require(
            parts.size == 2 &&
                    parts[0] == userId &&
                    parts[1].isNotBlank() &&
                    parts[1] != "." &&
                    parts[1] != ".."
        ) {
            "Alamat avatar tidak sesuai dengan pemilik."
        }

        val expectedUrl = client.storage
            .from(PROFILE_AVATAR_BUCKET)
            .publicUrl(avatar.objectPath)

        require(avatar.publicUrl == expectedUrl) {
            "URL avatar tidak sesuai dengan file hasil upload."
        }

        client.auth.awaitInitialization()

        check(client.auth.currentUserOrNull()?.id == userId) {
            "Sesi akun tidak sesuai dengan pemilik profil."
        }

        val changes = buildJsonObject {
            put("avatar_url", expectedUrl)
        }

        return client.from("profiles")
            .update(changes) {
                filter {
                    eq("id", userId)
                }
                select()
            }
            .decodeSingleOrNull<UserProfile>()
            ?: error("Profil tidak ditemukan atau perubahan avatar tidak diizinkan.")
    }
}