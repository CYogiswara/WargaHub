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
    entities = [
        PendingLaporan::class,
        CachedUserProfile::class
    ],
    version = 3,
    exportSchema = true
)


@TypeConverters(PendingLaporanConverters::class)
abstract class WargaHubDatabase : RoomDatabase() {

    abstract fun pendingLaporanDao(): PendingLaporanDao
    abstract fun cachedUserProfileDao(): CachedUserProfileDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE pending_laporan ADD COLUMN userId TEXT"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS cached_user_profiles (
                id TEXT NOT NULL,
                displayName TEXT NOT NULL,
                username TEXT,
                location TEXT,
                avatarUrl TEXT,
                cachedAt INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent()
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}