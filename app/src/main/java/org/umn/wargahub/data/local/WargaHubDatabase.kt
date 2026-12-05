package org.umn.wargahub.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.umn.wargahub.data.PendingLaporan
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PendingLaporan::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(PendingLaporanConverters::class)
abstract class WargaHubDatabase : RoomDatabase() {

    abstract fun pendingLaporanDao(): PendingLaporanDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE pending_laporan ADD COLUMN userId TEXT"
                )
            }
        }

        @Volatile
        private var instance: WargaHubDatabase? = null

        fun getInstance(context: Context): WargaHubDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WargaHubDatabase::class.java,
                    "wargahub.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}