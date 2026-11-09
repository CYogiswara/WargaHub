package org.umn.uts_map_umn

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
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
import org.umn.uts_map_umn.data.Reporter
import org.umn.uts_map_umn.viewmodels.FeedViewModel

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
                domicile = "Gading Serpong",
            ),
        )
    }

    // Feed laporan dari Supabase (scope Activity, dipakai bersama antar screen)
    val feedViewModel: FeedViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "homepage",
    ) {
        composable(
            "homepage",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition,
        ) {
            HomePage(
                laporanList = feedViewModel.laporanList,
                reporterList = reporterList,
                isLoading = feedViewModel.isLoading,
                errorMessage = feedViewModel.error,
                onRefresh = { feedViewModel.refresh() },
                currentRoute = "homepage",
                onNavigate = { route -> navController.navigate(route) },
                onLaporanClick = { idLaporan ->
                    navController.navigate("detail/$idLaporan")
                },
            )
        }

        composable(
            "add_laporan",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition,
        ) {
            AddLaporanScreen(
                onBackClicked = { navController.popBackStack() },
                onOpenCamera = { navController.navigate("mock_camera") },
                onAddLaporan = { _, _, _, _, _ ->
                    // Laporan sudah tersimpan di Supabase; muat ulang feed.
                    feedViewModel.refresh()
                    navController.popBackStack()
                },
            )
        }

        composable("mock_camera") {
            MockCameraScreen(
                { navController.popBackStack() },
                { navController.popBackStack() },
            )
        }

        composable(
            "laporan",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition,
        ) {
            LaporanPage(
                currentRoute = "laporan",
                onNavigate = { route -> navController.navigate(route) },
            )
        }

        composable(
            "explore",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition,
        ) {
            ExplorePage(
                laporanList = feedViewModel.laporanList,
                currentRoute = "explore",
                onNavigate = { route -> navController.navigate(route) },
                onLaporanClick = { id -> navController.navigate("detail/$id") },
            )
        }

        composable(
            "account",
            enterTransition = navbarEnterTransition,
            exitTransition = navbarExitTransition,
            popEnterTransition = navbarEnterTransition,
            popExitTransition = navbarExitTransition,
        ) {
            AccountPage(
                currentRoute = "account",
                onNavigate = { route -> navController.navigate(route) },
            )
        }

        composable(
            route = "detail/{idLaporan}",
            arguments = listOf(navArgument("idLaporan") { type = NavType.IntType }),
        ) { backStackEntry ->
            val idLaporan = backStackEntry.arguments?.getInt("idLaporan")
            val laporan = idLaporan?.let { feedViewModel.findById(it) }

            if (laporan != null) {
                LaporanDetailPage(
                    laporan = laporan,
                    onBackClick = { navController.popBackStack() },
                    onViewOnMapClick = { location ->
                        // Intent Map / Navigasi ke Map
                    },
                )
            }
        }
    }
}
