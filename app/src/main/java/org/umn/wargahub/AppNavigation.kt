package org.umn.wargahub

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.umn.wargahub.data.AuthState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.umn.wargahub.data.ProfileRepository
import org.umn.wargahub.viewmodels.AccountViewModel
import org.umn.wargahub.data.AccountReportsRepository
import org.umn.wargahub.Pages.EditProfilePage
import org.umn.wargahub.viewmodels.EditProfileViewModel
import org.umn.wargahub.data.AvatarRepository
import org.umn.wargahub.Pages.EditLaporanPage
import org.umn.wargahub.viewmodels.EditLaporanViewModel
import org.umn.wargahub.Pages.ForgotPasswordPage
import org.umn.wargahub.viewmodels.ForgotPasswordViewModel
import org.umn.wargahub.Pages.ResetPasswordPage
import org.umn.wargahub.data.PasswordRecoveryState
import org.umn.wargahub.viewmodels.PasswordRecoveryViewModel
import org.umn.wargahub.Pages.AuthIntroductionPage
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import org.umn.wargahub.Pages.ManageAccountPage

@Composable
fun AppNavigation(
    passwordRecoveryViewModel: PasswordRecoveryViewModel,
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {}
) {
    val navController = rememberNavController()
    val recoveryState by passwordRecoveryViewModel.recoveryState.collectAsState()
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    val authRepository = remember {
        AuthRepository()
    }

    val authViewModel = viewModel<AuthViewModel> {
        AuthViewModel(authRepository)
    }
    val authState by authViewModel.authState.collectAsState()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    val profileRepository = remember(context) {
        val database = WargaHubDatabase.getInstance(context)

        ProfileRepository(
            cacheDao = database.cachedUserProfileDao()
        )
    }

    val avatarRepository = remember {
        AvatarRepository()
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

    val accountReportsRepository = remember {
        AccountReportsRepository()
    }

    val accountViewModel = viewModel<AccountViewModel> {
        AccountViewModel(
            authState = authViewModel.authState,
            repository = profileRepository,
            reportsRepository = accountReportsRepository,
            pendingRepository = pendingRepository
        )
    }

    LaunchedEffect(pendingRepository, authViewModel) {
        authViewModel.authState
            .map { state ->
                (state as? AuthState.SignedIn)?.userId
            }
            .distinctUntilChanged()
            .collectLatest { userId ->
                if (userId == null) return@collectLatest

                try {
                    val reports = pendingRepository.observePending().first()

                    val resumableReports = reports.filter { report ->
                        report.userId == userId &&
                                (
                                        report.syncStatus == SyncStatus.PENDING ||
                                                report.syncStatus == SyncStatus.WAITING_AUTH
                                        )
                    }

                    for (report in resumableReports) {
                        PendingReportSyncScheduler
                            .resume(context, report.submissionId)
                            .await()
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

    // Feed laporan dari Supabase (scope Activity, dipakai bersama antar screen)
    val feedViewModel = viewModel<FeedViewModel> {
        FeedViewModel(pendingRepository)
    }
    val laporanViewModel = viewModel<LaporanViewModel> {
        LaporanViewModel(pendingRepository)
    }

    NavHost(
        navController = navController,
        startDestination = "session_gate",
    ) {

        composable("session_gate") {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        composable("auth_introduction") {
            AuthIntroductionPage(
                onSignIn = {
                    authViewModel.setRegistering(false)
                    navController.navigate("auth") {
                        launchSingleTop = true
                    }
                },
                onSignUp = {
                    authViewModel.setRegistering(true)
                    navController.navigate("auth") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            "auth"
        ) {
            AuthPage(
                viewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onForgotPassword = {
                    navController.navigate("forgot_password") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("forgot_password") { backStackEntry ->
            val forgotPasswordViewModel = viewModel<ForgotPasswordViewModel>(
                viewModelStoreOwner = backStackEntry
            ) {
                ForgotPasswordViewModel(authRepository)
            }

            ForgotPasswordPage(
                viewModel = forgotPasswordViewModel,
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

            val homeAuthState by authViewModel.authState.collectAsState()
            val homeAccountState by accountViewModel.uiState.collectAsState()

            val activeUserId = when (val state = homeAuthState) {
                is AuthState.SignedIn -> state.userId
                is AuthState.SessionUnavailable -> state.userId
                else -> null
            }

            val activeDisplayName = homeAccountState.profile
                ?.takeIf { activeUserId != null && it.id == activeUserId }
                ?.displayName

            HomePage(
                laporanList = feedViewModel.laporanList,
                isLoading = feedViewModel.isLoading,
                errorMessage = feedViewModel.error,
                onRefresh = { feedViewModel.refresh() },
                currentRoute = "homepage",
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange,
                username = activeDisplayName,
                likedReportIds = feedViewModel.likedReportIds,
                onLikeClick = { idLaporan ->
                    feedViewModel.toggleLike(idLaporan, activeUserId)
                },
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
                    InputFormViewmodel(
                        repository = pendingRepository,
                        authRepository = authRepository
                    )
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

            val authState by authViewModel.authState.collectAsState()

            val currentUserId = when (val state = authState) {
                is AuthState.SignedIn -> state.userId
                is AuthState.SessionUnavailable -> state.userId
                else -> null
            }

            LaporanPage(
                currentRoute = "laporan",
                currentUserId = currentUserId,
                isLoading = feedViewModel.isLoading,
                onRefresh = { feedViewModel.refresh() },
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
                isLoading = feedViewModel.isLoading,
                onRefresh = { feedViewModel.refresh() },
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
            val accountState by accountViewModel.uiState.collectAsState()

            AccountPage(
                currentRoute = "account",
                onNavigate = { route -> navController.navigate(route) },
                uiState = accountState,
                onRetry = accountViewModel::refresh,
                onRefresh = {
                    accountViewModel.refresh()
                    feedViewModel.refresh()
                },
                onEditProfile = {
                    val userId = (authViewModel.authState.value as? AuthState.SignedIn)
                        ?.userId

                    if (userId != null) {
                        navController.navigate("edit_profile/$userId") {
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate("auth") {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable("manage_account") {
            ManageAccountPage(
                viewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable("reset_password") {
            ResetPasswordPage(
                viewModel = passwordRecoveryViewModel,
                onClose = {
                    passwordRecoveryViewModel.dismissRecovery()
                    navController.popBackStack()
                },
                onRequestNewLink = {
                    passwordRecoveryViewModel.dismissRecovery()

                    navController.navigate("forgot_password") {
                        popUpTo("reset_password") {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onDone = {
                    passwordRecoveryViewModel.dismissRecovery()
                    accountViewModel.refresh()

                    navController.navigate("account") {
                        popUpTo("homepage") {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "edit_profile/{userId}",
            arguments = listOf(
                navArgument("userId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val userId = requireNotNull(
                backStackEntry.arguments?.getString("userId")
            )

            val editProfileViewModel = viewModel<EditProfileViewModel>(
                viewModelStoreOwner = backStackEntry
            ) {
                EditProfileViewModel(
                    ownerId = userId,
                    repository = profileRepository,
                    authState = authViewModel.authState,
                    avatarRepository = avatarRepository
                )
            }

            EditProfilePage(
                viewModel = editProfileViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSaved = {
                    accountViewModel.refresh()
                    feedViewModel.refresh()

                    if (
                        navController.currentDestination?.route ==
                        "edit_profile/{userId}"
                    ) {
                        navController.popBackStack()
                    }
                },
                onAvatarSaved = {
                    accountViewModel.refresh()
                    feedViewModel.refresh()
                }
            )
        }

        composable(
            route = "detail/{idLaporan}",
            arguments = listOf(navArgument("idLaporan") { type = NavType.IntType }),
        ) { backStackEntry ->
            val idLaporan = backStackEntry.arguments?.getInt("idLaporan")
            val laporan = idLaporan?.let { feedViewModel.findById(it) }
            val authState by authViewModel.authState.collectAsState()
            val signedInUserId = (authState as? AuthState.SignedIn)?.userId

            if (laporan != null) {
                // Hanya pemilik laporan online yang boleh edit/hapus.
                val isOwner = signedInUserId != null && laporan.userId == signedInUserId
                val isLiked = (signedInUserId != null && laporan.likedBy.contains(signedInUserId)) ||
                        feedViewModel.likedReportIds.contains(laporan.idLaporan)

                LaporanDetailPage(
                    laporan = laporan,
                    onBackClick = { navController.popBackStack() },
                    onViewOnMapClick = {
                        navController.navigate("report_map/${laporan.idLaporan}")
                    },
                    isOwner = isOwner,
                    isDeleting = feedViewModel.deletingId == laporan.idLaporan,
                    deleteError = feedViewModel.deleteError,
                    isLiked = isLiked,
                    onLikeClick = {
                        feedViewModel.toggleLike(laporan.idLaporan, signedInUserId)
                    },
                    onEditClick = {
                        navController.navigate("edit_laporan/${laporan.idLaporan}") {
                            launchSingleTop = true
                        }
                    },
                    onDeleteConfirm = {
                        feedViewModel.deleteLaporan(laporan) {
                            accountViewModel.refresh()
                            Toast.makeText(context, R.string.report_deleted, Toast.LENGTH_SHORT).show()
                            if (navController.currentDestination?.route == "detail/{idLaporan}") {
                                navController.popBackStack()
                            }
                        }
                    },
                    onDeleteErrorShown = feedViewModel::clearDeleteError
                )
            }
        }

        composable(
            route = "edit_laporan/{idLaporan}",
            arguments = listOf(navArgument("idLaporan") { type = NavType.IntType }),
        ) { backStackEntry ->
            val idLaporan = backStackEntry.arguments?.getInt("idLaporan")
            val laporan = remember(idLaporan) {
                idLaporan?.let { feedViewModel.findById(it) }
            }
            val signedInUserId = (authViewModel.authState.collectAsState().value as? AuthState.SignedIn)?.userId

            // Laporan hilang dari feed atau bukan milik akun aktif: tutup halaman.
            if (laporan == null || signedInUserId == null || laporan.userId != signedInUserId) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }

            val editViewModel = viewModel<EditLaporanViewModel>(
                viewModelStoreOwner = backStackEntry
            ) {
                EditLaporanViewModel(laporan)
            }

            EditLaporanPage(
                viewModel = editViewModel,
                onBackClick = { navController.popBackStack() },
                onPickLocation = {
                    navController.navigate("pick_edit_location") {
                        launchSingleTop = true
                    }
                },
                onSaved = { updated ->
                    feedViewModel.replaceLaporan(updated)
                    accountViewModel.refresh()
                    Toast.makeText(context, R.string.report_edit_saved, Toast.LENGTH_SHORT).show()
                    if (navController.currentDestination?.route == "edit_laporan/{idLaporan}") {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable("pick_edit_location") {
            val editEntry = remember(it) {
                navController.getBackStackEntry("edit_laporan/{idLaporan}")
            }
            val idLaporan = editEntry.arguments?.getInt("idLaporan")

            val editViewModel = viewModel<EditLaporanViewModel>(
                viewModelStoreOwner = editEntry
            ) {
                EditLaporanViewModel(requireNotNull(idLaporan?.let(feedViewModel::findById)))
            }

            LocationPickerPage(
                initialLatitude = editViewModel.latitude,
                initialLongitude = editViewModel.longitude,
                onBackClick = { navController.popBackStack() },
                onConfirm = { name, latitude, longitude ->
                    editViewModel.updateIncidentLocation(name, latitude, longitude)
                    navController.popBackStack()
                }
            )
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
                    reporter = laporan.reporter,
                    latitude = latitude,
                    longitude = longitude,
                    title = laporan.title,
                    locationName = laporan.location,
                    tags = laporan.tags,
                    timestamp = laporan.createdAt ?: laporan.timestamp,
                    onBackClick = { navController.popBackStack() },
                    onOpenReport = {
                        val previousEntry = navController.previousBackStackEntry

                        val previousIsSameReport =
                            previousEntry?.destination?.route == "detail/{idLaporan}" &&
                                    previousEntry.arguments?.getInt("idLaporan") ==
                                    laporan.idLaporan

                        if (previousIsSameReport) {
                            navController.popBackStack()
                        } else {
                            navController.navigate("detail/${laporan.idLaporan}") {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            } else {
                ReportLocationUnavailablePage(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(
            "reports_map") {
            ReportsMapPage(
                reports = feedViewModel.laporanList,
                onBackClick = {
                    navController.popBackStack()
                },
                onOpenReport = { reportId ->
                    navController.navigate("detail/$reportId") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            "pick_report_location") { backStackEntry ->
            val formEntry = remember(backStackEntry) {
                navController.getBackStackEntry("add_laporan")
            }

            val formViewModel = viewModel<InputFormViewmodel>(
                viewModelStoreOwner = formEntry
            ) {
                InputFormViewmodel(
                    repository = pendingRepository,
                    authRepository = authRepository
                )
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

    LaunchedEffect(authState, recoveryState, currentRoute) {
        // Tautan reset password mendapat prioritas.
        if (recoveryState != PasswordRecoveryState.Idle) {
            if (currentRoute != null && currentRoute != "reset_password") {
                navController.navigate("reset_password") {
                    launchSingleTop = true
                }
            }
            return@LaunchedEffect
        }

        if (
            authState == AuthState.SignedOut &&
            currentRoute == "manage_account"
        ) {
            navController.navigate("auth_introduction") {
                popUpTo(navController.graph.id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
            return@LaunchedEffect
        }

        if (currentRoute == "session_gate") {
            val destination = when (val state = authState) {
                AuthState.Initializing -> null
                AuthState.SignedOut -> "auth_introduction"
                is AuthState.SignedIn -> "homepage"

                is AuthState.SessionUnavailable -> {
                    if (state.userId != null) {
                        "homepage"
                    } else {
                        "auth_introduction"
                    }
                }
            }

            if (destination != null) {
                navController.navigate(destination) {
                    popUpTo("session_gate") {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        } else if (
            authState is AuthState.SignedIn &&
            currentRoute in setOf("auth", "auth_introduction")
        ) {
            // Setelah berhasil masuk, bersihkan halaman auth.
            navController.navigate("homepage") {
                popUpTo(navController.graph.id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }
}
