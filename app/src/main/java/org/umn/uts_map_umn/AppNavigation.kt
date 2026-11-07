package org.umn.uts_map_umn

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.umn.uts_map_umn.Pages.AccountPage
import org.umn.uts_map_umn.Pages.AddLaporanScreen
import org.umn.uts_map_umn.Pages.ExplorePage
import org.umn.uts_map_umn.Pages.HomePage
import org.umn.uts_map_umn.Pages.LaporanDetailPage
import org.umn.uts_map_umn.Pages.LaporanPage
import org.umn.uts_map_umn.Pages.MockCameraScreen
import org.umn.uts_map_umn.data.LaporanItem
import org.umn.uts_map_umn.data.Reporter

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navbarRoutes = setOf("homepage", "explore", "add_laporan", "laporan", "account")
    val navbarEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? = {
        if (initialState.destination.route in navbarRoutes && targetState.destination.route in navbarRoutes) {
            EnterTransition.None
        } else null
    }
    val navbarExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition? = {
        if (initialState.destination.route in navbarRoutes && targetState.destination.route in navbarRoutes) {
            ExitTransition.None
        } else null
    }

    // Master Reporter List
    val reporterList = remember {
        mutableStateListOf(
            Reporter(
                idReporter = 1,
                pfpUrl = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQgTI2hzQjkjhHQCVdLwHdG4JP8r5aJ9LS64ju3Qq-1vvWGGkmBhI3ZMQP9&s=10",
                username = "budi.man",
                displayName = "Budi Man",
                followers = 293,
                details = "Warga Lokal",
                domicile = "Gading Serpong"
            )
        )
    }

    // Helper to get the primary reporter
    val defaultReporter = reporterList.first { it.idReporter == 1 }

    // Master Laporan List with all 3 report items
    val laporanList = remember {
        mutableStateListOf(
            LaporanItem(
                idLaporan = 1,
                title = "ada perbaikan jalan deket UMN",
                location = "Depan UMN",
                tags = listOf("Traffic"),
                imgUrl = "https://dvgddkosknh6r.cloudfront.net/live/media/img/1760941075-perbaikan-jalan.jpeg",
                description = "lagi ada Perbaikan jalan di depan umn jadi agak macet. Harap ambil jalur alternatif.",
                isActive = true,
                likes = 142,
                timestamp = "20 August 2026",
                reporter = defaultReporter
            ),
            LaporanItem(
                idLaporan = 2,
                title = "Lampu lalu lintas mati di perempatan Gading Serpong",
                location = "Perempatan Gading Serpong",
                tags = listOf("Traffic", "Accident"),
                imgUrl = "https://images.unsplash.com/photo-1508873696983-2df515122519",
                description = "Lampu lalu lintas padam sejak pagi ini, kendaraan saling berebut melintas dan berpotensi memicu kecelakaan.",
                isActive = true,
                likes = 89,
                timestamp = "21 August 2026",
                reporter = defaultReporter
            ),
            LaporanItem(
                idLaporan = 3,
                title = "Dompet saya hilang waktu membantu korban kecelakaan",
                location = "Jalan Serpong",
                tags = listOf("Lost Items", "Crime", "Event", "Accident"),
                imgUrl = "https://p16-oec-sg.ibyteimg.com/tos-alisg-i-aphluv4xwc-sg/img/VqbcmM/2024/2/4/ec9d126b-3ca4-4a57-b9cf-7bd81c81ce7c.jpg~tplv-aphluv4xwc-resize-jpeg:700:0.jpg",
                description = "Bentuknya sama seperti di gambar. Bagi yang menemukan mohon kontak saya di: 5328782981, akan saya berikan insentif.",
                isActive = true,
                likes = 215,
                timestamp = "22 August 2026",
                reporter = defaultReporter
            )
        )
    }

    NavHost(
        navController = navController,
        startDestination = "homepage"
    ) {
        composable(
            "homepage",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition
        ) {
            HomePage(
                laporanList = laporanList,
                reporterList = reporterList,
                currentRoute = "homepage",
                onNavigate = { route -> navController.navigate(route) },
                onLaporanClick = { idLaporan ->
                    navController.navigate("detail/$idLaporan")
                }
            )
        }

        composable(
            "add_laporan",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition
        ) {
            AddLaporanScreen(
                onBackClicked = { navController.popBackStack() },
                onOpenCamera = {navController.navigate("mock_camera")},
                onAddLaporan = { title, location, tags, imgUrl, description ->
                    val newReport = LaporanItem(
                        idLaporan = laporanList.size + 1,
                        title = title,
                        location = location,
                        tags = tags,
                        imgUrl = imgUrl,
                        description = description,
                        isActive = true,
                        likes = 0,
                        timestamp = "Just now",
                        reporter = reporterList.first()
                    )
                    laporanList.add(newReport)
                    navController.popBackStack()
                }
            )
        }

        composable("mock_camera"){
            MockCameraScreen(
                {navController.popBackStack()},
                {navController.popBackStack()}
            )
        }

        composable(
            "laporan",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition
        ) {
            LaporanPage(
                currentRoute = "laporan",
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            "explore",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition
        ) {
            ExplorePage(
                laporanList = laporanList,
                currentRoute = "explore",
                onNavigate = { route -> navController.navigate(route) },
                onLaporanClick = { id -> navController.navigate("detail/$id") }
            )
        }

        composable(
            "account",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition
        ) {
            AccountPage(
                currentRoute = "account",
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = "detail/{idLaporan}",
            arguments = listOf(navArgument("idLaporan") { type = NavType.IntType })
        ) { backStackEntry ->
            val idLaporan = backStackEntry.arguments?.getInt("idLaporan")
            val laporan = laporanList.find { it.idLaporan == idLaporan }

            if (laporan != null) {
                LaporanDetailPage(
                    laporan = laporan,
                    onBackClick = { navController.popBackStack() },
                    onViewOnMapClick = { location ->
                        // Intent Map / Navigasi ke Map
                    }
                )
            }
        }
    }
}
