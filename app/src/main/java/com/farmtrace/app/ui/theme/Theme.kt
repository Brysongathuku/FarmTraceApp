// ui/theme/Theme.kt
package com.farmtrace.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand Colors ──────────────────────────────────────────────────────────────
val Green900 = Color(0xFF1B5E20)
val Green800 = Color(0xFF2E7D32)
val Green700 = Color(0xFF388E3C)
val Green600 = Color(0xFF43A047)
val Green500 = Color(0xFF4CAF50)
val Green100 = Color(0xFFC8E6C9)
val Green50  = Color(0xFFE8F5E9)

val BgPrimary = Color(0xFFF5F7F5)
val BgCard    = Color(0xFFFFFFFF)
val BgInput   = Color(0xFFF0F4F0)

val TextPrimary   = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF555555)
val TextHint      = Color(0xFF9E9E9E)

val StatusPending    = Color(0xFFFF8F00)
val StatusPendingBg  = Color(0xFFFFF8E1)
val StatusApproved   = Color(0xFF2E7D32)
val StatusApprovedBg = Color(0xFFE8F5E9)
val StatusRejected   = Color(0xFFC62828)
val StatusRejectedBg = Color(0xFFFFEBEE)

val ErrorRed = Color(0xFFD32F2F)
val Divider  = Color(0xFFE0E0E0)

// ── Light Color Scheme ────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary            = Green800,
    onPrimary          = Color.White,
    primaryContainer   = Green100,
    onPrimaryContainer = Green900,
    secondary          = Green600,
    onSecondary        = Color.White,
    background         = BgPrimary,
    onBackground       = TextPrimary,
    surface            = BgCard,
    onSurface          = TextPrimary,
    error              = ErrorRed,
    onError            = Color.White,
)

@Composable
fun FarmTraceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = Typography(),
        content     = content
    )
}
