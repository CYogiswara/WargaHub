package org.umn.wargahub.data.local

import androidx.room.TypeConverter
import org.json.JSONArray
import org.umn.wargahub.data.SyncStatus

class PendingLaporanConverters {

    @TypeConverter
    fun tagsToJson(tags: List<String>): String =
        JSONArray(tags).toString()

    @TypeConverter
    fun jsonToTags(json: String): List<String> {
        val array = JSONArray(json)
        return List(array.length()) { index -> array.getString(index) }
    }

    @TypeConverter
    fun statusToString(status: SyncStatus): String = status.name

    @TypeConverter
    fun stringToStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}