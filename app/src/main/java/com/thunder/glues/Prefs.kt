package com.thunder.glues

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

const val APP_VERSION = "0.1.0"

val ANGLE_OPTS = listOf("Tercih et", "Her zaman açık", "Kapalı")
val ERR_OPTS = listOf("Otomatik", "Açık", "Kapalı")

enum class Profile(
    val label: String,
    val desc: String,
    val scale: Int,
    val fsr: Boolean,
    val cacheMb: Int
) {
    SAVER("Güç tasarrufu", "Düşük render ölçeği, küçük önbellek", 75, true, 16),
    BALANCED("Dengeli", "Varsayılan değerler", 100, false, 32),
    HIGH_CACHE("Yüksek önbellek", "Büyük shader önbelleği ve FSR", 85, true, 64)
}

fun next(list: List<String>, cur: String): String =
    list[(list.indexOf(cur) + 1) % list.size]

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("thunder_glues", Context.MODE_PRIVATE)

    var angle by mutableStateOf(sp.getString("angle", ANGLE_OPTS[0]) ?: ANGLE_OPTS[0])
        private set
    var err by mutableStateOf(sp.getString("err", ERR_OPTS[0]) ?: ERR_OPTS[0])
        private set
    var depthFix by mutableStateOf(sp.getBoolean("depthFix", false))
        private set
    var fsr by mutableStateOf(sp.getBoolean("fsr", false))
        private set
    var renderScale by mutableStateOf(sp.getInt("renderScale", 100))
        private set
    var cacheMb by mutableStateOf(sp.getInt("cacheMb", 32))
        private set

    fun saveAngle(v: String) { angle = v; sp.edit().putString("angle", v).apply() }
    fun saveErr(v: String) { err = v; sp.edit().putString("err", v).apply() }
    fun saveDepthFix(v: Boolean) { depthFix = v; sp.edit().putBoolean("depthFix", v).apply() }
    fun saveFsr(v: Boolean) { fsr = v; sp.edit().putBoolean("fsr", v).apply() }
    fun saveRenderScale(v: Int) { renderScale = v; sp.edit().putInt("renderScale", v).apply() }
    fun saveCacheMb(v: Int) { cacheMb = v; sp.edit().putInt("cacheMb", v).apply() }

    fun applyProfile(p: Profile) {
        saveRenderScale(p.scale)
        saveFsr(p.fsr)
        saveCacheMb(p.cacheMb)
    }
}
