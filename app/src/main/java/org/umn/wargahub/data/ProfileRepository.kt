package org.umn.wargahub.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import org.umn.wargahub.configs.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.storage.storage
import org.umn.wargahub.configs.PROFILE_AVATAR_BUCKET
import android.util.Log
import kotlinx.coroutines.CancellationException
import org.umn.wargahub.BuildConfig
import org.umn.wargahub.data.local.CachedUserProfileDao
import org.umn.wargahub.data.local.toCachedUserProfile
import org.umn.wargahub.data.local.toUserProfile

class ProfileRepository(
    private val client: SupabaseClient = supabase,
    private val cacheDao: CachedUserProfileDao? = null
) {
    suspend fun fetchProfile(userId: String): UserProfile? {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        val profile = client.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeList<UserProfile>()
            .singleOrNull()

        cacheProfile(userId, profile)
        return profile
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

        val updatedProfile = client.from("profiles")
            .update(changes) {
                filter {
                    eq("id", userId)
                }
                select()
            }
            .decodeSingleOrNull<UserProfile>()
            ?: error("Profil tidak ditemukan atau perubahan tidak diizinkan.")

        cacheProfile(userId, updatedProfile)
        return updatedProfile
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

        val updatedProfile = client.from("profiles")
            .update(changes) {
                filter {
                    eq("id", userId)
                }
                select()
            }
            .decodeSingleOrNull<UserProfile>()
            ?: error("Profil tidak ditemukan atau perubahan avatar tidak diizinkan.")

        cacheProfile(userId, updatedProfile)
        return updatedProfile
    }

    suspend fun fetchProfiles(
        userIds: Collection<String>
    ): Map<String, UserProfile> {
        val uniqueIds = userIds
            .filter { it.isNotBlank() }
            .distinct()

        if (uniqueIds.isEmpty()) return emptyMap()

        val profiles = mutableMapOf<String, UserProfile>()

        for (batch in uniqueIds.chunked(50)) {
            val result = client.from("profiles")
                .select {
                    filter {
                        isIn("id", batch)
                    }
                }
                .decodeList<UserProfile>()

            for (profile in result) {
                profiles[profile.id] = profile
            }
        }

        return profiles
    }

    suspend fun getCachedProfile(userId: String): UserProfile? {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        return cacheDao
            ?.findByUserId(userId)
            ?.toUserProfile()
    }

    private suspend fun cacheProfile(
        userId: String,
        profile: UserProfile?
    ) {
        val dao = cacheDao ?: return

        try {
            if (profile == null) {
                dao.deleteByUserId(userId)
            } else {
                check(profile.id == userId) {
                    "Pemilik profil tidak sesuai dengan cache."
                }

                dao.upsert(profile.toCachedUserProfile())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(
                    "WargaHubProfileCache",
                    "Cache profil belum berhasil diperbarui.",
                    e
                )
            }
        }
    }
}