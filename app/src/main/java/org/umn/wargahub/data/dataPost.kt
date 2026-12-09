package org.umn.wargahub.data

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
    val reporter: Reporter,
    val userId: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: String? = null,
    val likedBy: List<String> = emptyList()
)