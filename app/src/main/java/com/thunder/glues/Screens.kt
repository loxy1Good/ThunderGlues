package com.thunder.glues

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun HomeScreen(prefs: Prefs, pad: PaddingValues, onOpenSettings: () -> Unit) {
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
                    pushStyle(SpanStyle(color = Orange))
                    append("Glues")
                    pop()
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

@Composable
fun PerfScreen(prefs: Prefs, pad: PaddingValues) {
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

@Composable
fun SettingsScreen(prefs: Prefs, pad: PaddingValues) {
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

@Composable
fun InfoScreen(pad: PaddingValues) {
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
