package org.umn.wargahub.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface CachedUserProfileDao {

    @Query("""
        SELECT * FROM cached_user_profiles
        WHERE id = :userId
        LIMIT 1
    """)
    suspend fun findByUserId(userId: String): CachedUserProfile?

    @Upsert
    suspend fun upsert(profile: CachedUserProfile)

    @Query("DELETE FROM cached_user_profiles WHERE id = :userId")
    suspend fun deleteByUserId(userId: String)
}