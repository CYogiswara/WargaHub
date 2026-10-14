package org.umn.uts_map_umn.configs

// TODO: Inisialisasi Supabase client di sini saat integrasi backend
//
// import io.github.jan.supabase.createSupabaseClient
// import io.github.jan.supabase.postgrest.Postgrest
//
// val supabase = createSupabaseClient(
//     supabaseUrl = "YOUR_SUPABASE_URL",
//     supabaseKey = "YOUR_SUPABASE_KEY",
// ) { install(Postgrest) }

// Model data untuk laporan yang akan dikirim ke backend.
// Tambahkan @Serializable saat Supabase SDK sudah diintegrasikan.
data class ReportModel(
    val userId: String? = null,
    val title: String,
    val description: String,
    val locationName: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val tags: List<String> = emptyList(),
    val mediaUrl: String? = null,
    val mediaType: String = "image",
)
