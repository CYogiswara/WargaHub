package org.umn.uts_map_umn.data

/** Placeholder account content, isolated from UI for a future real data source. */
data class AccountProfile(
    val username: String,
    val displayName: String,
    val location: String,
    val totalReports: Int,
    val totalVotes: Int,
    val isVerified: Boolean,
    val latestReports: List<AccountReport>
) {
    val reportsLastSevenDays: Int
        get() = latestReports.count { it.daysAgo in 0..6 }
}

data class AccountReport(
    val id: Int,
    val tag: String,
    val title: String,
    val location: String,
    val timeLabel: String,
    val daysAgo: Int
)

val placeholderAccount = AccountProfile(
    username = "sucipto.strs",
    displayName = "Sucipto Sutarsono",
    location = "Tangerang, Indonesia",
    totalReports = 268,
    totalVotes = 1240,
    isVerified = true,
    latestReports = listOf(
        AccountReport(1, "Event", "Weekend Farmer’s Market Starts Early at Park",
            "Taman Kota Tangerang", "2 jam lalu", 0),
        AccountReport(2, "Traffic", "Perbaikan jalan di depan UMN, gunakan jalur alternatif",
            "Gading Serpong", "1 hari lalu", 1),
        AccountReport(3, "Lost Items", "Dompet ditemukan di area halte kampus",
            "Halte UMN", "3 hari lalu", 3),
        AccountReport(4, "Event", "Kerja bakti warga akhir pekan di taman lingkungan",
            "Tangerang", "5 hari lalu", 5)
    )
)
