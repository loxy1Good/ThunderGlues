package com.thunder.glues

import androidx.compose.runtime.*

// Bu uygulamanın kendi ekranının kare hızını ölçer (Minecraft'ı değil).
@Composable
fun rememberFps(): State<Int> {
    val fps = remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        var frames = 0
        var windowStart = 0L
        while (true) {
            withFrameNanos { t ->
                if (windowStart == 0L) windowStart = t
                frames++
                if (t - windowStart >= 1_000_000_000L) {
                    fps.intValue = frames
                    frames = 0
                    windowStart = t
                }
            }
        }
    }
    return fps
}
