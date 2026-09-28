package org.umn.uts_map_umn.configs

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

val supabase = createSupabaseClient(
    supabaseUrl = "https://iqlpzfetgbqtlvgapaqj.supabase.co",
    supabaseKey = "sb_publishable_0oaErHadVXlMYtx0UkK6WA_nc2hWgNA",
) {
    install(Postgrest)
}
@Serializable
data class ReportModel(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("location_name") val locationName: String? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("tags") val tags: List<String> = emptyList(),
    @SerialName("media_url") val mediaUrl: String? = null,
    @SerialName("media_type") val mediaType: String = "image",
)
