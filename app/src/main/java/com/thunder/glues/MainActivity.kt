package com.thunder.glues

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent { ThunderApp(prefs) }
    }
}

enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Ana", Icons.Filled.Home),
    PERF("Performans", Icons.Filled.Build),
    SETTINGS("Ayarlar", Icons.Filled.Settings),
    INFO("Bilgi", Icons.Filled.Info)
}

@Composable
fun ThunderApp(prefs: Prefs) {
    MaterialTheme(colorScheme = DarkScheme) {
        var tab by remember { mutableStateOf(AppTab.HOME) }

        Scaffold(
            containerColor = Black,
            bottomBar = {
                NavigationBar(containerColor = CardBg) {
                    AppTab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(t.icon, contentDescription = t.label) },
                            label = { Text(t.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Orange,
                                selectedTextColor = Orange,
                                indicatorColor = Color(0xFF2A1400),
                                unselectedIconColor = Mute,
                                unselectedTextColor = Mute
                            )
                        )
                    }
                }
            }
        ) { pad ->
            when (tab) {
                AppTab.HOME -> HomeScreen(prefs, pad) { tab = AppTab.SETTINGS }
                AppTab.PERF -> PerfScreen(prefs, pad)
                AppTab.SETTINGS -> SettingsScreen(prefs, pad)
                AppTab.INFO -> InfoScreen(pad)
            }
        }
    }
}
