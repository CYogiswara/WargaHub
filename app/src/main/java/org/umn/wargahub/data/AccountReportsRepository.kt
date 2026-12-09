package org.umn.wargahub.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import org.umn.wargahub.configs.REPORTS_TABLE
import org.umn.wargahub.configs.supabase
import java.time.Instant
import java.time.temporal.ChronoUnit

data class AccountReportsSummary(
    val userId: String,
    val totalReports: Long,
    val reportsLastSevenDays: Long,
    val totalLikes: Long = 0,
    val latestReports: List<LaporanItem>
)

class AccountReportsRepository(
    private val client: SupabaseClient = supabase
) {
    suspend fun fetchSummary(userId: String): AccountReportsSummary {
        require(userId.isNotBlank()) {
            "ID akun tidak boleh kosong."
        }

        val now = Instant.now()
        val sevenDaysAgo = now.minus(7, ChronoUnit.DAYS)

        val latestResult = client.from(REPORTS_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                }

                count(Count.EXACT)
                order("created_at", Order.DESCENDING)
                order("id", Order.DESCENDING)
                limit(5)
            }

        val recentCountResult = client.from(REPORTS_TABLE)
            .select(columns = Columns.raw("id")) {
                filter {
                    eq("user_id", userId)
                    gte("created_at", sevenDaysAgo.toString())
                    lte("created_at", now.toString())
                }

                count(Count.EXACT)
                limit(1)
            }

        val allUserReportsResult = client.from(REPORTS_TABLE)
            .select {
                filter {
                    eq("user_id", userId)
                }
            }

        val totalReports = checkNotNull(latestResult.countOrNull()) {
            "Jumlah seluruh laporan tidak tersedia."
        }

        val recentReports = checkNotNull(recentCountResult.countOrNull()) {
            "Jumlah laporan tujuh hari terakhir tidak tersedia."
        }

        val totalLikes = allUserReportsResult
            .decodeList<ReportRow>()
            .sumOf { it.likedBy.size.toLong() }

        return AccountReportsSummary(
            userId = userId,
            totalReports = totalReports,
            reportsLastSevenDays = recentReports,
            totalLikes = totalLikes,
            latestReports = latestResult
                .decodeList<ReportRow>()
                .map { it.toLaporanItem() }
        )
    }
}
