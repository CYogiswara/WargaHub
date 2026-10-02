package org.umn.uts_map_umn.data

data class Reporter(
    val idReporter: Int,
    val pfpUrl: String,
    val username: String,
    val displayName: String,
    val followers: Int,
    val details: String,
    val domicile: String
)

data class LaporanItem(
    val idLaporan: Int,
    val title: String,
    val location: String,
    val tags: List<String>,
    val imgUrl: String,
    val description: String,
    val isActive: Boolean,
    val likes: Int,
    val timestamp: String,
    val reporter: Reporter
)