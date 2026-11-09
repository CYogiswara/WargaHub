package org.umn.wargahub.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import org.umn.wargahub.data.PendingLaporan

@Database(entities = [PendingLaporan::class], version = 1, exportSchema = true)
@TypeConverters(PendingLaporanConverters::class)
abstract class WargaHubDatabase : RoomDatabase() {

    abstract fun pendingLaporanDao(): PendingLaporanDao

    companion object {
        @Volatile
        private var instance: WargaHubDatabase? = null

        fun getInstance(context: Context): WargaHubDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WargaHubDatabase::class.java,
                    "wargahub.db"
                ).build().also { instance = it }
            }
    }
}