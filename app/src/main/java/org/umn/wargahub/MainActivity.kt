package org.umn.wargahub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.umn.wargahub.Pages.HomePage
import org.umn.wargahub.Pages.AddLaporanScreen
import org.umn.wargahub.ui.theme.WargaHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WargaHubTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun HomePage() {
    HomePage(
        laporanList = emptyList(),
        reporterList = emptyList(),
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
