package org.umn.wargahub

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.umn.wargahub.data.local.WargaHubDatabase
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PendingLaporanMigrationTest {

    private val instrumentation =
        InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation,
        WargaHubDatabase::class.java
    )

    @Test
    fun migrasi1Ke2MempertahankanDataDanMenambahkanPemilikKosong() {
        val databaseName = "migration-test-${UUID.randomUUID()}.db"

        try {
            val before = helper.createDatabase(databaseName, 1).use { db ->
                db.execSQL(
                    """
                    INSERT INTO pending_laporan (
                        localId,
                        title,
                        location,
                        latitude,
                        longitude,
                        tags,
                        description,
                        localMediaPath,
                        mediaType,
                        createdAt,
                        syncStatus,
                        lastError,
                        submissionId
                    ) VALUES (
                        1,
                        'Laporan sebelum migrasi',
                        'UMN',
                        -6.256,
                        106.618,
                        '["Traffic"]',
                        'Data lama harus tetap tersimpan',
                        '/contoh/foto.jpg',
                        'image',
                        1700000000000,
                        'FAILED',
                        'Timeout simulasi',
                        '11111111-1111-4111-8111-111111111111'
                    )
                    """.trimIndent()
                )

                readReport(db)
            }

            helper.runMigrationsAndValidate(
                databaseName,
                2,
                true,
                WargaHubDatabase.MIGRATION_1_2
            ).use { db ->
                val after = readReport(db)

                assertEquals(2, db.version)

                // Semua nilai kolom lama harus sama persis.
                assertEquals(before, after - "userId")

                // Kolom baru tersedia, tanpa mengubah pemilik data lama.
                assertTrue(after.containsKey("userId"))
                assertNull(after["userId"])
            }
        } finally {
            instrumentation.targetContext.deleteDatabase(databaseName)
        }
    }

    private fun readReport(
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