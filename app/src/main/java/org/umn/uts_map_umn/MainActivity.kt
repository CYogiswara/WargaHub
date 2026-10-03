package org.umn.uts_map_umn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.umn.uts_map_umn.Pages.HomePage
import org.umn.uts_map_umn.Pages.AddLaporanScreen
import org.umn.uts_map_umn.ui.theme.UtsmapumnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UtsmapumnTheme {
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
    UtsmapumnTheme {
        HomePage()
    }
}
