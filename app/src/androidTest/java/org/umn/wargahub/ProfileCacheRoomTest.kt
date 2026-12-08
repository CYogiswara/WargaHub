package org.umn.wargahub

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.umn.wargahub.data.local.CachedUserProfile
import org.umn.wargahub.data.local.WargaHubDatabase
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ProfileCacheRoomTest {

    private val instrumentation =
        InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation,
        WargaHubDatabase::class.java
    )

    @Test
    fun migrasi2Ke3MempertahankanLaporan() {
        val databaseName = "profile-migration-${UUID.randomUUID()}.db"

        try {
            val before = helper.createDatabase(databaseName, 2).use { db ->
                db.execSQL(
                    """
                    INSERT INTO pending_laporan (
                        localId, title, location, latitude, longitude,
                        tags, description, localMediaPath, mediaType,
                        createdAt, syncStatus, lastError, submissionId, userId
                    ) VALUES (
                        1,
                        'Laporan sebelum cache profil',
                        'UMN',
                        -6.256,
                        106.618,
                        '["Traffic"]',
                        'Data laporan harus tetap utuh',
                        '/contoh/foto.jpg',
                        'image',
                        1700000000000,
                        'WAITING_AUTH',
                        'Menunggu akun pemilik',
                        '11111111-1111-4111-8111-111111111111',
                        'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa'
                    )
                    """.trimIndent()
                )

                readPendingReport(db)
            }

            helper.runMigrationsAndValidate(
                databaseName,
                3,
                true,
                WargaHubDatabase.MIGRATION_2_3
            ).use { db ->
                assertEquals(3, db.version)
                assertEquals(before, readPendingReport(db))

                db.query(
                    "SELECT COUNT(*) FROM cached_user_profiles"
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0L, cursor.getLong(0))
                }
            }
        } finally {
            instrumentation.targetContext.deleteDatabase(databaseName)
        }
    }

    @Test
    fun cacheTetapTersimpanDanTerpisahAntarAkun() = runBlocking {
        val context = instrumentation.targetContext.applicationContext
        val databaseName = "profile-cache-${UUID.randomUUID()}.db"

        val profileA = CachedUserProfile(
            id = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
            displayName = "Akun A",
            username = "akun.a",
            location = "Tangerang",
            avatarUrl = "https://example.com/avatar-a.jpg",
            cachedAt = 1000L
        )

        val profileB = CachedUserProfile(
            id = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
            displayName = "Akun B",
            username = null,
            location = null,
            avatarUrl = null,
            cachedAt = 1000L
        )

        val updatedA = profileA.copy(
            displayName = "Nama terbaru A",
            cachedAt = 2000L
        )

        suspend fun withDatabase(
            block: suspend (WargaHubDatabase) -> Unit
        ) {
            val database = Room.databaseBuilder(
                context,
                WargaHubDatabase::class.java,
                databaseName
            ).build()

            try {
                block(database)
            } finally {
                database.close()
            }
        }

        try {
            withDatabase { database ->
                val dao = database.cachedUserProfileDao()

                dao.upsert(profileA)
                dao.upsert(profileB)
                dao.upsert(updatedA)
            }

            // Buka ulang file database setelah koneksi sebelumnya ditutup.
            withDatabase { database ->
                val dao = database.cachedUserProfileDao()

                assertEquals(
                    updatedA,
                    dao.findByUserId(profileA.id)
                )

                assertEquals(
                    profileB,
                    dao.findByUserId(profileB.id)
                )

                assertNull(
                    dao.findByUserId("akun-yang-tidak-tersimpan")
                )
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }

    private fun readPendingReport(
        db: SupportSQLiteDatabase
    ): Map<String, String?> {
        return db.query("SELECT * FROM pending_laporan").use { cursor ->
            assertEquals(1, cursor.count)
            assertTrue(cursor.moveToFirst())

            cursor.columnNames.associateWith { column ->
                val index = cursor.getColumnIndexOrThrow(column)

                if (cursor.isNull(index)) null
                else cursor.getString(index)
            }
        }
    }
}