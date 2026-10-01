package org.umn.uts_map_umn

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.umn.uts_map_umn.Pages.AddLaporanScreen
import org.umn.uts_map_umn.Pages.HomePage
import org.umn.uts_map_umn.data.LaporanItem

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val laporanList = remember {
        mutableStateListOf(
            LaporanItem(
                idLaporan = 1,
                title = "ada perbaikan jalan deket UMN",
                location = "Depan UMN",
                tags = listOf("Traffic"),
                imgUrl = "https://dvgddkosknh6r.cloudfront.net/live/media/img/1760941075-perbaikan-jalan.jpeg",
                description = "lagi ada Perbaikan jalan di depan umn jadi agak macet",
                isActive = true,
            ),
            LaporanItem(
                idLaporan = 2,
                title = "spot ngopi baru di dekat symphonia",
                location = "Ruko symphonia",
                tags = listOf("Destination"),
                imgUrl = "https://uinsgd.ac.id/wp-content/uploads/2024/01/2-Grind-Joe-Coffee.jpg",
                description = "Tempat ngopi nyaman baru deket symphonia, enak nih buat WFC",
                isActive = true,
            ),
            LaporanItem(
                idLaporan = 3,
                title = "Dompet saya hilang waktu membantu korban kecelakaan",
                location = "Jalan Serpong",
                tags = listOf("Barang hilang", "Crime", "Event", "Accident"),
                imgUrl = "https://p16-oec-sg.ibyteimg.com/tos-alisg-i-aphluv4xwc-sg/img/VqbcmM/2024/2/4/ec9d126b-3ca4-4a57-b9cf-7bd81c81ce7c.jpg~tplv-aphluv4xwc-resize-jpeg:700:0.jpg",
                description = "Bentuknya sama seperti di gambar. Bagi yang menemukan mohon kontak saya di: 5328782981, akan saya berikan insentif.",
                isActive = true,
            ),
        )
    }

    NavHost(navController = navController, startDestination = "homepage") {
        composable("homepage") {
            HomePage(
                laporanList = laporanList,
                currentRoute = "homepage",
                onNavigate = {route -> navController.navigate(route)}
            )
        }
        composable("add_laporan") {
            AddLaporanScreen(
                onBackClicked = { navController.popBackStack() },
                onAddLaporan = { title, location, tags, imgUrl, description ->
                    val newId = (laporanList.maxOfOrNull { it.idLaporan } ?: 0) + 1
                    laporanList.add(
                        LaporanItem(
                            idLaporan = newId,
                            title = title,
                            location = location,
                            tags = tags,
                            imgUrl = imgUrl,
                            description = description,
                            isActive = true,
                        ),
                    )
                    navController.popBackStack()
                },
            )
        }
    }
}
