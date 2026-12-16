package io.github.brianknauss.gbx100tides

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.brianknauss.gbx100tides.ui.diagnostics.DiagnosticsScreen
import io.github.brianknauss.gbx100tides.ui.theme.Gbx100Theme

private object Routes {
    const val DIAGNOSTICS = "diagnostics"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Gbx100Theme {
                val nav = rememberNavController()
                // M0: diagnostics is the only route. Search, preview, sync and
                // time/zone picker routes arrive with M1–M4.
                NavHost(navController = nav, startDestination = Routes.DIAGNOSTICS) {
                    composable(Routes.DIAGNOSTICS) { DiagnosticsScreen() }
                }
            }
        }
    }
}
