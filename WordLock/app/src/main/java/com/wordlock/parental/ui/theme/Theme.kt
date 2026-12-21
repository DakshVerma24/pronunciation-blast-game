package com.wordlock.parental.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SkyTop = Color(0xFF38BDF8)
val SkyMid = Color(0xFF7DD3FC)
val SkyBottom = Color(0xFFBAE6FD)
val SkyPrimary = Color(0xFF0284C7)
val BlastOrange = Color(0xFFF97316)
val BlastAmber = Color(0xFFFACC15)
val BlastEmerald = Color(0xFF10B981)
val BlastRose = Color(0xFFF43F5E)

private val WordLockColorScheme = lightColorScheme(
    primary = SkyPrimary,
    secondary = BlastOrange,
    tertiary = BlastEmerald,
    background = Color(0xFFF0F9FF),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

@Composable
fun WordLockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WordLockColorScheme,
        content = content
    )
}
