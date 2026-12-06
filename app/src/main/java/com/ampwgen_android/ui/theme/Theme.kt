package com.ampwgen_android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.ampwgen_android.R

/**
 * Bundled Cascadia Mono (100% local, zero network calls) matching ampwgen-web's --font-mono.
 */
val AmpwGenMono: FontFamily = FontFamily(
    Font(R.font.cascadia_mono_regular, FontWeight.Normal),
    Font(R.font.cascadia_mono_bold, FontWeight.Bold),
)

/**
 * Design tokens ported 1:1 from ampwgen-web/styles.css.
 */
object AmpwGenColors {
    val BgLight = Color(0xFFD7F0B2)
    val BgDeep = Color(0xFF009933)

    val Surface = Color(0x70082412)       // rgba(8, 36, 18, 0.44)
    val SurfaceStrong = Color(0x8F061A0D) // rgba(6, 26, 13, 0.56)
    val SurfaceHover = Color(0xAD061A0D)  // rgba(6, 26, 13, 0.68)
    val SheetBg = Color(0xFF0A2A15)

    val BorderSubtle = Color(0x3DFFFFFF)  // rgba(255, 255, 255, 0.24)
    val BorderStrong = Color(0x6BFFFFFF)  // rgba(255, 255, 255, 0.42)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextMuted = Color(0xDBFFFFFF)     // rgba(255, 255, 255, 0.86)
    val DropdownBg = Color(0xFFFFFFFF)
    val DropdownText = Color(0xFF102A16)

    val Accent = Color(0xFFCC45A1)
    val AccentSoft = Color(0xFFE08FC7)
    val AccentHover = Color(0xFFB8338F)
    val AccentActive = Color(0xFFA8127A)
    val AccentBorder = Color(0xFFDF69BA)

    val ToastYellow = Color(0xFFFFF799)
    val WarnBg = Color(0xA6781414)        // rgba(120, 20, 20, 0.65)
    val WarnBorder = Color(0xB3FFDC78)    // rgba(255, 220, 120, 0.70)
}

private val AmpwGenColorScheme = darkColorScheme(
    primary = AmpwGenColors.Accent,
    onPrimary = AmpwGenColors.TextPrimary,
    secondary = AmpwGenColors.AccentSoft,
    onSecondary = AmpwGenColors.TextPrimary,
    background = AmpwGenColors.BgDeep,
    onBackground = AmpwGenColors.TextPrimary,
    surface = AmpwGenColors.SheetBg,
    onSurface = AmpwGenColors.TextPrimary,
)

@Composable
fun AmpwGenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmpwGenColorScheme,
        content = content,
    )
}
