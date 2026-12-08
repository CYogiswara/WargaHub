package org.umn.wargahub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import org.umn.wargahub.Pages.HomePage
import org.umn.wargahub.ui.theme.AppThemeMode
import org.umn.wargahub.ui.theme.WargaHubTheme
import android.content.Intent
import io.github.jan.supabase.auth.handleDeeplinks
import org.umn.wargahub.configs.supabase
import androidx.lifecycle.ViewModelProvider
import org.umn.wargahub.viewmodels.PasswordRecoveryViewModel

class MainActivity : ComponentActivity() {

    private val passwordRecoveryViewModel by lazy {
        ViewModelProvider(this)[PasswordRecoveryViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleAuthCallback(intent)
        enableEdgeToEdge()
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(AppThemeMode.SYSTEM) }
            WargaHubTheme(themeMode = themeMode) {
                AppNavigation(
                    passwordRecoveryViewModel = passwordRecoveryViewModel,
                    currentThemeMode = themeMode,
                    onThemeModeChange = { themeMode = it },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthCallback(intent)
    }

    private fun handleAuthCallback(callbackIntent: Intent?) {
        val uri = callbackIntent?.data ?: return

        if (
            callbackIntent.action != Intent.ACTION_VIEW ||
            uri.scheme != "wargahub" ||
            uri.host != "auth"
        ) return

        when (uri.path) {
            "/callback" -> {
                supabase.handleDeeplinks(callbackIntent)
            }

            "/reset-password" -> {
                passwordRecoveryViewModel.handleCallback(
                    code = uri.getQueryParameter("code"),
                    error = uri.getQueryParameter("error")
                        ?: uri.getQueryParameter("error_code")
                )
            }
        }
    }
}

@Composable
fun HomePage() {
    HomePage(
        laporanList = emptyList(),
        currentRoute = "homepage",
        onNavigate = {},
        onLaporanClick = {}
    )
}

@Preview(showBackground = true)
@Composable
fun HomePagePreview() {
    WargaHubTheme {
        HomePage()
    }
}
