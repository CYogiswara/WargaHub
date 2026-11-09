package org.umn.wargahub

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.umn.wargahub.data.PendingLaporan
import org.umn.wargahub.data.SyncStatus
import org.umn.wargahub.data.local.WargaHubDatabase
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PendingLaporanRoomTest {

    @Test
    fun laporanTetapAdaSetelahDatabaseDibukaUlang() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation()
            .targetContext.applicationContext
        val databaseName = "pending-test-${UUID.randomUUID()}.db"

        fun openDatabase() = Room.databaseBuilder(
            context,
            WargaHubDatabase::class.java,
            databaseName
        ).build()

        suspend fun withDatabase(block: suspend (WargaHubDatabase) -> Unit) {
            val database = openDatabase()
            try {
                block(database)
            } finally {
                database.close()
            }
        }

        val laporan = PendingLaporan(
            title = "Uji penyimpanan lokal",
            location = "UMN",
            description = "Laporan khusus pengujian Room",
            tags = listOf("Traffic", "Event")
        )

        try {
            withDatabase { database ->
                val rowId = database.pendingLaporanDao().insert(laporan)
                assertTrue(rowId > 0)
            }

            withDatabase { database ->
                val dao = database.pendingLaporanDao()
                val tersimpan = dao.observePending().first().single()

                assertEquals(laporan.submissionId, tersimpan.submissionId)
                assertEquals(laporan.title, tersimpan.title)
                assertEquals(laporan.tags, tersimpan.tags)
                assertEquals(SyncStatus.PENDING, tersimpan.syncStatus)

                assertEquals(
                    1,
                    dao.updateSyncStatus(
                        laporan.submissionId,
                        SyncStatus.FAILED,
                        "Timeout simulasi"
                    )
                )

                val gagal = dao.observePending().first().single()
                assertEquals(SyncStatus.FAILED, gagal.syncStatus)
                assertEquals("Timeout simulasi", gagal.lastError)

                assertEquals(
                    1,
                    dao.updateSyncStatus(laporan.submissionId, SyncStatus.SYNCED, null)
                )
                assertTrue(dao.observePending().first().isEmpty())
            }
        } finally {
            context.deleteDatabase(databaseName)
        }
    }
}