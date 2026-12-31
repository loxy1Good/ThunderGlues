package com.thunder.glues

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Orange = Color(0xFFFF6A00)
private val Black = Color(0xFF0A0A0A)
private val CardBg = Color(0xFF161616)
private val Mute = Color(0xFF9A9892)
private val White = Color(0xFFF5F3EE)

private val DarkScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Black,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = CardBg,
    onSurfaceVariant = Mute,
    secondaryContainer = Color(0xFF2A2A2A),
    onSecondaryContainer = White
)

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

// ---------- Ortak parçalar ----------

@Composable
private fun Page(pad: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
