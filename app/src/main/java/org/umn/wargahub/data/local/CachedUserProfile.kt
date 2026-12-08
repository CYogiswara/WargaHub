package org.umn.wargahub.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.umn.wargahub.data.UserProfile

@Entity(tableName = "cached_user_profiles")
data class CachedUserProfile(
    @PrimaryKey
    val id: String,
    val displayName: String,
    val username: String?,
    val location: String?,
    val avatarUrl: String?,
    val cachedAt: Long
)

fun CachedUserProfile.toUserProfile(): UserProfile =
    UserProfile(
        id = id,
        displayName = displayName,
        username = username,
        location = location,
        avatarUrl = avatarUrl
    )

fun UserProfile.toCachedUserProfile(
    cachedAt: Long = System.currentTimeMillis()
): CachedUserProfile =
    CachedUserProfile(
        id = id,
        displayName = displayName,
        username = username,
        location = location,
        avatarUrl = avatarUrl,
        cachedAt = cachedAt
    )