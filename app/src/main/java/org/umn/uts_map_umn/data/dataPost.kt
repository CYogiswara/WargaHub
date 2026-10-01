package org.umn.uts_map_umn.data



data class LaporanItem(
    val idLaporan: Int,
    val title: String,
    val location: String,
    val tags: List<String>,
    val imgUrl: String,
    val description: String,
    val isActive: Boolean
)