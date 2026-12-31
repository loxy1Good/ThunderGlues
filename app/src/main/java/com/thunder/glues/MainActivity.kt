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
    Column(
        Modifier
            .fillMaxSize()
            .padding(pad)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        content = content
    )
}

@Composable
private fun PageTitle(t: String) {
    Text(t, fontSize = 34.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun Section(t: String) {
    Text(
        t,
        color = Mute,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 6.dp, top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun ThunderCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg),
        content = content
    )
}

@Composable
private fun SettingRow(
    title: String,
    sub: String? = null,
    value: String? = null,
    valueColor: Color = Mute,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val base = Modifier.fillMaxWidth().heightIn(min = 60.dp)
    val mod = if (onClick != null) base.clickable(onClick = onClick) else base
    Row(
        mod.padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (sub != null) Text(sub, color = Mute, fontSize = 14.sp)
        }
        if (value != null) {
            Text(
                value,
                color = valueColor,
                fontSize = 15.sp,
                fontWeight = if (valueColor == Orange) FontWeight.Bold else FontWeight.Normal
            )
        }
        trailing?.invoke()
    }
}

@Composable
private fun ThunderSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Black,
            checkedTrackColor = Orange,
            uncheckedThumbColor = White,
            uncheckedTrackColor = Color(0xFF2C2C2C)
        )
    )
}

private fun totalRam(ctx: Context): String {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo()
    am.getMemoryInfo(mi)
    return "%.1f GB".format(mi.totalMem / 1_073_741_824.0)
}

// ---------- Ana ekran ----------

@Composable
private fun HomeScreen(prefs: Prefs, pad: PaddingValues, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    val ram = remember { totalRam(ctx) }

    Page(pad) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                buildAnnotatedString {
                    append("Thunder")
                    withStyle(SpanStyle(color = Orange)) { append("Glues") }
                },
                fontSize = 44.sp,
                fontWeight = FontWeight.Black
            )
            Text("v$APP_VERSION", color = Mute, fontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Orange)
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Text("Hazır", color = Black, fontWeight = FontWeight.ExtraBold)
            }
        }

        ThunderCard {
            SettingRow("Cihaz", value = android.os.Build.MODEL)
            SettingRow(
                "Android",
                value = "${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})"
            )
            SettingRow("RAM", value = ram)
        }

        ThunderCard {
            SettingRow(
                "Renderer ayarları",
                sub = "ANGLE ${prefs.angle} · Önbellek ${prefs.cacheMb} MiB",
                onClick = onOpenSettings
            )
        }

        Text(
            "Ayarlar kaydedilir. Minecraft'ın render işlemine uygulanması için MobileGlues gibi bir renderer gerekir.",
            color = Mute,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 6.dp, top = 6.dp)
        )
    }
}

// ---------- Performans ----------

@Composable
private fun PerfScreen(prefs: Prefs, pad: PaddingValues) {
    val fps by rememberFps()

    Page(pad) {
        PageTitle("Performans")

        Section("Uygulama kare hızı")
        ThunderCard {
            SettingRow(
                "Anlık FPS",
                sub = "Yalnızca bu uygulamanın ekranı ölçülür",
                value = "$fps",
                valueColor = Orange
            )
        }

        Section("Profiller")
        Profile.entries.forEach { p ->
            val active = prefs.renderScale == p.scale &&
                    prefs.fsr == p.fsr &&
                    prefs.cacheMb == p.cacheMb
            ThunderCard {
                SettingRow(
                    p.label,
                    sub = p.desc,
                    value = if (active) "Seçili" else null,
                    valueColor = Orange,
                    onClick = { prefs.applyProfile(p) }
                )
            }
        }
    }
}

// ---------- Ayarlar ----------

@Composable
private fun SettingsScreen(prefs: Prefs, pad: PaddingValues) {
    Page(pad) {
        PageTitle("Ayarlar")

        Section("Render")
        ThunderCard {
            SettingRow(
                "ANGLE OpenGL ES sürücüsü",
                value = prefs.angle,
                onClick = { prefs.saveAngle(next(ANGLE_OPTS, prefs.angle)) }
            )
            SettingRow(
                "OpenGL hata ayarı",
                value = prefs.err,
                onClick = { prefs.saveErr(next(ERR_OPTS, prefs.err)) }
            )
            SettingRow(
                "ANGLE derinlik temizleme düzeltmesi",
                trailing = { ThunderSwitch(prefs.depthFix) { prefs.saveDepthFix(it) } }
            )
            SettingRow(
                "Deneysel: yerleşik FSR1",
                sub = "Görüntüyü yükseltir, performansı etkileyebilir",
                trailing = { ThunderSwitch(prefs.fsr) { prefs.saveFsr(it) } }
            )
        }

        Section("Render ölçeği")
        ThunderCard {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("%${prefs.renderScale}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Slider(
                    value = prefs.renderScale.toFloat(),
                    onValueChange = { prefs.saveRenderScale((it / 5f).roundToInt() * 5) },
                    valueRange = 50f..100f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = Orange,
                        activeTrackColor = Orange
                    )
                )
            }
        }

        Section("Shader önbelleği")
        ThunderCard {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    "En fazla GLSL önbelleği: ${prefs.cacheMb} MiB",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Slider(
                    value = prefs.cacheMb.toFloat(),
                    onValueChange = { prefs.saveCacheMb((it / 8f).roundToInt() * 8) },
                    valueRange = 8f..256f,
                    steps = 30,
                    colors = SliderDefaults.colors(
                        thumbColor = Orange,
                        activeTrackColor = Orange
                    )
                )
            }
        }
    }
}

// ---------- Bilgi ----------

@Composable
private fun InfoScreen(pad: PaddingValues) {
    Page(pad) {
        PageTitle("Bilgi")

        Section("Uygulama")
        ThunderCard {
            SettingRow("Sürüm", value = APP_VERSION)
            SettingRow(
                "Kapsam",
                sub = "Ayar ekranı ve FPS sayacı. Renderer çekirdeği bu projede yok."
            )
        }

        Section("Hedef başlatıcılar")
        ThunderCard {
            SettingRow("Zalith Launcher")
            SettingRow("Fold Craft Launcher")
            SettingRow("Pojav Glow·Worm")
        }
    }
}
