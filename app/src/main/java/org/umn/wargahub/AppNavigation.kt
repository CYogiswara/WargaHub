package org.umn.wargahub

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
import org.umn.wargahub.Pages.AccountPage
import org.umn.wargahub.Pages.AddLaporanScreen
import org.umn.wargahub.Pages.ExplorePage
import org.umn.wargahub.Pages.HomePage
import org.umn.wargahub.Pages.LaporanDetailPage
import org.umn.wargahub.Pages.LaporanPage
import org.umn.wargahub.Pages.MockCameraScreen
import org.umn.wargahub.data.Reporter
import org.umn.wargahub.viewmodels.FeedViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import org.umn.wargahub.data.PendingLaporanRepository
import org.umn.wargahub.data.local.WargaHubDatabase
import org.umn.wargahub.viewmodels.InputFormViewmodel
import org.umn.wargahub.viewmodels.LaporanViewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.work.await
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.umn.wargahub.sync.PendingReportSyncScheduler
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.flow.first
import org.umn.wargahub.data.SyncStatus
import org.umn.wargahub.ui.theme.AppThemeMode
import org.umn.wargahub.Pages.ReportMapPage
import org.umn.wargahub.Pages.ReportsMapPage
import org.umn.wargahub.Pages.ReportLocationUnavailablePage
import org.umn.wargahub.Pages.LocationPickerPage
import org.umn.wargahub.data.AuthRepository
import org.umn.wargahub.viewmodels.AuthViewModel
import org.umn.wargahub.Pages.AuthPage

@Composable
fun AppNavigation(
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    val authRepository = remember {
        AuthRepository()
    }

    val authViewModel = viewModel<AuthViewModel> {
        AuthViewModel(authRepository)
    }

    fun scheduleSync(submissionId: String, successMessage: String) {
        scope.launch {
            val message = try {
                PendingReportSyncScheduler.enqueue(context, submissionId).await()
                successMessage
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                context.getString(R.string.report_schedule_failed)
            }

            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val pendingRepository = remember(context) {
        val dao = WargaHubDatabase.getInstance(context).pendingLaporanDao()
        PendingLaporanRepository(dao)
    }

    LaunchedEffect(pendingRepository) {
        try {
            val pendingReports = pendingRepository.observePending().first()

            for (report in pendingReports) {
                if (report.syncStatus == SyncStatus.PENDING) {
                    PendingReportSyncScheduler
                        .enqueue(context, report.submissionId)
                        .await()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Toast.makeText(
                context,
                R.string.report_schedule_recovery_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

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
    val feedViewModel = viewModel<FeedViewModel> {
        FeedViewModel(pendingRepository)
    }
    val laporanViewModel = viewModel<LaporanViewModel> {
        LaporanViewModel(pendingRepository)
    }

    NavHost(
        navController = navController,
        startDestination = "homepage",
    ) {

        composable(
            "auth"
        ) {
            AuthPage(
                viewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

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
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange,
                username = reporterList.firstOrNull()?.displayName ?: "User",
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
                onLaporanSaved = { submissionId ->
                    scheduleSync(submissionId, context.getString(R.string.report_saved_scheduled))
                    if (navController.currentDestination?.route == "add_laporan") {
                        navController.popBackStack()
                    }
                },
                viewModel = viewModel<InputFormViewmodel> {
                    InputFormViewmodel(pendingRepository)
                },
                onPickLocation = {
                    navController.navigate("pick_report_location")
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
                userLaporanList = feedViewModel.laporanList,
                onLaporanClick = { idLaporan ->
                    navController.navigate("detail/$idLaporan")
                },
                viewModel = laporanViewModel,
                onSyncRequested = { submissionId ->
                    scheduleSync(submissionId, context.getString(R.string.report_sync_scheduled))
                }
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
                    onViewOnMapClick = {
                        navController.navigate("report_map/${laporan.idLaporan}")
                    },
                )
            }
        }

        composable(
            route = "report_map/{idLaporan}",
            arguments = listOf(
                navArgument("idLaporan") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val idLaporan = backStackEntry.arguments?.getInt("idLaporan")
            val laporan = idLaporan?.let { feedViewModel.findById(it) }

            val latitude = laporan?.latitude
            val longitude = laporan?.longitude

            if (
                laporan != null &&
                latitude != null &&
                longitude != null &&
                latitude.isFinite() &&
                longitude.isFinite() &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
            ) {
                ReportMapPage(
                    latitude = latitude,
                    longitude = longitude,
                    title = laporan.title,
                    locationName = laporan.location,
                    tags = laporan.tags,
                    timestamp = laporan.createdAt ?: laporan.timestamp,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                ReportLocationUnavailablePage(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable("reports_map") {
            ReportsMapPage(
                reports = feedViewModel.laporanList,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("pick_report_location") { backStackEntry ->
            val formEntry = remember(backStackEntry) {
                navController.getBackStackEntry("add_laporan")
            }

            val formViewModel = viewModel<InputFormViewmodel>(
                viewModelStoreOwner = formEntry
            ) {
                InputFormViewmodel(pendingRepository)
            }

            LocationPickerPage(
                initialLatitude = formViewModel.latitude,
                initialLongitude = formViewModel.longitude,
                onBackClick = {
                    navController.popBackStack()
                },
                onConfirm = { name, latitude, longitude ->
                    formViewModel.updateIncidentLocation(
                        name = name,
                        lat = latitude,
                        lng = longitude
                    )

                    navController.popBackStack()
                }
            )
        }
    }
}
