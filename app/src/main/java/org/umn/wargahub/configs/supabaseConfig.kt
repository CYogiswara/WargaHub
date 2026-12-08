package org.umn.wargahub.configs

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.umn.wargahub.BuildConfig
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType

// Nama tabel laporan di Supabase.
const val REPORTS_TABLE = "reports"

// Supabase client (singleton). URL & key diambil dari local.properties via BuildConfig.
const val REPORT_MEDIA_BUCKET = "report-media"
const val PROFILE_AVATAR_BUCKET = "profile-avatars"
const val AUTH_REDIRECT_URL = "wargahub://auth/callback"
const val PASSWORD_RESET_REDIRECT_URL =
    "wargahub://auth/reset-password"

val supabase: SupabaseClient by lazy {
    createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY,
    ) {
        install(Auth) {
            autoLoadFromStorage = true
            autoSaveToStorage = true
            alwaysAutoRefresh = true

            scheme = "wargahub"
            host = "auth"
            defaultRedirectUrl = AUTH_REDIRECT_URL
            flowType = FlowType.PKCE
        }

        install(Postgrest)
        install(Storage)
    }
}

// Model data untuk laporan yang dikirim ke tabel `reports`.
@Serializable
data class ReportModel(
    @SerialName("submission_id") val submissionId: String,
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
