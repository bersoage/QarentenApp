package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import app.qarentenapp.core.Repo
import app.qarentenapp.data.AppSettings

val Navy = Color(0xFF001A5C)
val Ice = Color(0xFF3FD0F5)

/** Colores de acento: nombre, tono para fondo claro, tono para fondo oscuro. */
val Accents: List<Triple<String, Color, Color>> get() = listOf(
    Triple(t(R.string.accent_ice), Color(0xFF2F5E8E), Color(0xFF8CC0F2)),
    Triple(t(R.string.accent_sky), Color(0xFF0B6FA8), Color(0xFF7FD3F5)),
    Triple(t(R.string.accent_green), Color(0xFF2E7D3A), Color(0xFF8FD39A)),
    Triple(t(R.string.accent_violet), Color(0xFF6A4FB3), Color(0xFFC3B1F5)),
    Triple(t(R.string.accent_pink), Color(0xFFA3346B), Color(0xFFF5A8CB)),
    Triple(t(R.string.accent_orange), Color(0xFFB4531F), Color(0xFFF7B48A)),
    Triple(t(R.string.accent_red), Color(0xFFB3261E), Color(0xFFFFB4AB)),
    Triple(t(R.string.accent_gold), Color(0xFF8A6A12), Color(0xFFE8C66A)),
    Triple(t(R.string.accent_lavender), Color(0xFFCDB4F7), Color(0xFFCCB7F6)),
)

/** Lavanda: el color de la marca pastel (por defecto). */
const val LAVENDER_ACCENT = 8
/** Orden de los colores en Ajustes: lavanda primero. */
val AccentOrder = listOf(LAVENDER_ACCENT) + (0 until LAVENDER_ACCENT)

/** Fondos: tonos de superficie de cada estilo. */
private data class Bg(
    val background: Color, val lowest: Color, val low: Color, val container: Color, val high: Color, val highest: Color,
    val text: Color, val sub: Color, val outline: Color, val outlineVariant: Color,
)

private val Backgrounds = mapOf(
    "LIGHT" to Bg(Color(0xFFF0F6FC), Color.White, Color.White, Color(0xFFE6EEF7), Color(0xFFE1EBF6), Color(0xFFD8E3F0),
        Color(0xFF14202C), Color(0xFF56626F), Color(0xFF8A97A6), Color(0xFFC5CED8)),
    // Pastel (rediseño 2026-12): roles de la guía apps/qarentenapp-interfaz.md
    "PASTEL_LIGHT" to Bg(Color(0xFFF8F4FC), Color(0xFFF1E9FA), Color(0xFFF7F1FB), Color(0xFFF7F1FB), Color(0xFFECE3F5), Color(0xFFECE3F5),
        Color(0xFF2C173B), Color(0xFF5B4A64), Color(0xFFDED0EC), Color(0xFFDED0EC)),
    "PASTEL_DARK" to Bg(Color(0xFF1E1928), Color(0xFF292334), Color(0xFF302A3D), Color(0xFF302A3D), Color(0xFF383143), Color(0xFF383143),
        Color(0xFFF7F2FC), Color(0xFFC9BED5), Color(0xFF4C425B), Color(0xFF4C425B)),
    "NAVY" to Bg(Color(0xFF0C1830), Color(0xFF0A1428), Color(0xFF162646), Color(0xFF10203E), Color(0xFF1C2E52), Color(0xFF26395F),
        Color(0xFFE8F0FA), Color(0xFF96AAC8), Color(0xFF5E739A), Color(0xFF32466A)),
    "CHARCOAL" to Bg(Color(0xFF1A1A19), Color(0xFF151515), Color(0xFF262625), Color(0xFF20201F), Color(0xFF2C2C2A), Color(0xFF363634),
        Color(0xFFECECEA), Color(0xFFA0A09C), Color(0xFF6A6865), Color(0xFF3D3B39)),
    "OLED" to Bg(Color.Black, Color.Black, Color(0xFF121212), Color(0xFF0A0A0A), Color(0xFF1A1A1A), Color(0xFF242424),
        Color(0xFFEDEDED), Color(0xFF9E9E9E), Color(0xFF5A5A5A), Color(0xFF2A2A2A)),
)

/** Nombres de los fondos, en el orden de Ajustes. */
val BackgroundNames get() = listOf(
    "AUTO" to t(R.string.bg_auto), "PASTEL_LIGHT" to t(R.string.bg_pastel_light), "PASTEL_DARK" to t(R.string.bg_pastel_dark),
    "LIGHT" to t(R.string.bg_light), "NAVY" to t(R.string.bg_navy), "CHARCOAL" to t(R.string.bg_charcoal), "OLED" to t(R.string.bg_oled),
)
/** De noche (con «Según el sistema»): los fondos oscuros. */
val DarkStyleNames get() = BackgroundNames.filter { it.first in setOf("PASTEL_DARK", "NAVY", "CHARCOAL", "OLED") }

private fun isLightStyle(style: String) = style == "LIGHT" || style == "PASTEL_LIGHT"

/** El fondo elegido (con compatibilidad con la beta 6). */
fun effectiveBackground(s: AppSettings): String = s.background.ifEmpty {
    when (s.themeMode) { "LIGHT" -> "LIGHT"; "DARK" -> s.darkStyle; else -> "AUTO" }
}

private fun scheme(style: String, accent: Int): ColorScheme {
    val bg = Backgrounds[style] ?: Backgrounds.getValue("PASTEL_DARK")
    val a = accent.coerceIn(0, Accents.lastIndex)
    val (_, aLight0, aDark0) = Accents[a]
    // Lavanda en texto: un tono firme (el de la guía, #CDB4F7, se usa de relleno en primaryContainer)
    val lav = a == LAVENDER_ACCENT
    val aLight = if (lav) Color(0xFF6E4BB0) else aLight0
    val aDark = if (lav) Color(0xFFCCB7F6) else aDark0
    val onAction = Color(0xFF261534)
    if (style.startsWith("PASTEL")) {
        val light = style == "PASTEL_LIGHT"
        val action = if (lav) (if (light) Color(0xFFCDB4F7) else Color(0xFFCCB7F6)) else lerp(aDark0, Color.White, 0.25f)
        val common = { cs: ColorScheme -> cs }
        return if (light) lightColorScheme(
            primary = aLight, onPrimary = Color.White,
            primaryContainer = action, onPrimaryContainer = onAction,
            secondary = aLight, onSecondary = Color.White,
            secondaryContainer = action.copy(alpha = 1f), onSecondaryContainer = onAction,
            background = bg.background, onBackground = bg.text, surface = bg.background, onSurface = bg.text,
            surfaceVariant = bg.highest, onSurfaceVariant = bg.sub,
            surfaceContainerLowest = bg.lowest, surfaceContainerLow = bg.low, surfaceContainer = bg.container,
            surfaceContainerHigh = bg.high, surfaceContainerHighest = bg.highest,
            outline = Color(0xFFB9A8CC), outlineVariant = bg.outlineVariant, error = Color(0xFFB3261E),
        ).let(common) else darkColorScheme(
            primary = aDark, onPrimary = onAction,
            primaryContainer = action, onPrimaryContainer = onAction,
            secondary = aDark, onSecondary = onAction,
            secondaryContainer = action, onSecondaryContainer = onAction,
            background = bg.background, onBackground = bg.text, surface = bg.background, onSurface = bg.text,
            surfaceVariant = bg.highest, onSurfaceVariant = bg.sub,
            surfaceContainerLowest = bg.lowest, surfaceContainerLow = bg.low, surfaceContainer = bg.container,
            surfaceContainerHigh = bg.high, surfaceContainerHighest = bg.highest,
            outline = Color(0xFF7D7090), outlineVariant = bg.outlineVariant, error = Color(0xFFFFB4AB),
        )
    }
    val pL = if (lav) Color(0xFF6A4FB3) else aLight0
    val pD = if (lav) Color(0xFFC3B1F5) else aDark0
    return if (isLightStyle(style)) lightColorScheme(
        primary = pL, onPrimary = Color.White,
        primaryContainer = lerp(pL, Color.White, 0.82f), onPrimaryContainer = lerp(pL, Color.Black, 0.4f),
        secondary = pL, onSecondary = Color.White,
        secondaryContainer = lerp(pL, Color.White, 0.86f), onSecondaryContainer = lerp(pL, Color.Black, 0.45f),
        background = bg.background, onBackground = bg.text, surface = bg.background, onSurface = bg.text,
        surfaceVariant = bg.highest, onSurfaceVariant = bg.sub,
        surfaceContainerLowest = bg.lowest, surfaceContainerLow = bg.low, surfaceContainer = bg.container,
        surfaceContainerHigh = bg.high, surfaceContainerHighest = bg.highest,
        outline = bg.outline, outlineVariant = bg.outlineVariant, error = Color(0xFFB3261E),
    ) else darkColorScheme(
        primary = pD, onPrimary = lerp(pL, Color.Black, 0.6f),
        primaryContainer = lerp(pL, bg.background, 0.35f), onPrimaryContainer = lerp(pD, Color.White, 0.6f),
        secondary = pD, onSecondary = lerp(pL, Color.Black, 0.6f),
        secondaryContainer = lerp(pL, bg.background, 0.5f), onSecondaryContainer = lerp(pD, Color.White, 0.6f),
        background = bg.background, onBackground = bg.text, surface = bg.background, onSurface = bg.text,
        surfaceVariant = bg.highest, onSurfaceVariant = bg.sub,
        surfaceContainerLowest = bg.lowest, surfaceContainerLow = bg.low, surfaceContainer = bg.container,
        surfaceContainerHigh = bg.high, surfaceContainerHighest = bg.highest,
        outline = bg.outline, outlineVariant = bg.outlineVariant, error = Color(0xFFFFB4AB),
    )
}

/** Colores propios de Q'app: fondo (claro, azul noche, gris carbón, negro OLED o según el celular) y acento. */
@Composable
fun QTheme(content: @Composable () -> Unit) {
    val s = Repo.config.collectAsState().value.settings
    val style = when (val b = effectiveBackground(s)) {
        "AUTO" -> if (isSystemInDarkTheme()) s.darkStyle.let { if (it == "GLASS") "PASTEL_DARK" else it } else "PASTEL_LIGHT"
        "GLASS" -> "PASTEL_DARK"
        else -> b
    }
    val cs = scheme(style, s.accent)
    androidx.compose.runtime.CompositionLocalProvider(LocalQColors provides if (isLightStyle(style)) PastelLight else PastelDark) {
        MaterialTheme(colorScheme = cs, typography = QTypography, content = content)
    }
}
