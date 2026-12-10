package app.qarentenapp.ui

import app.qarentenapp.t
import app.qarentenapp.tp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qarentenapp.R

// ---------------- Pastel: la identidad visual de Q'app ----------------
// Valores de apps/qarentenapp-interfaz.md (repo android-recauchutado).

/** Colores de estado y de superficies propios de Q'app (además del ColorScheme). */
@Immutable
data class QColors(
    val bar: Color,
    val card: Color,
    val control: Color,
    val border: Color,
    val frozenBg: Color,
    val frozenFg: Color,
    val activeBg: Color,
    val activeFg: Color,
    val flame: Color,
    val motorOn: Color,
    val motorOff: Color,
    val wave1: Color,
    val wave2: Color,
    val iceAction: Color,
    val onIceAction: Color,
)

val PastelLight = QColors(
    bar = Color(0xFFF1E9FA), card = Color(0xFFF7F1FB), control = Color(0xFFECE3F5), border = Color(0xFFDED0EC),
    frozenBg = Color(0xFFDFEBFC), frozenFg = Color(0xFF235C87),
    activeBg = Color(0xFFFCE8D1), activeFg = Color(0xFF7A410A), flame = Color(0xFFF08A1C),
    motorOn = Color(0xFF267953), motorOff = Color(0xFF985214),
    wave1 = Color(0xFFC1A1F0), wave2 = Color(0xFFE4DAFA),
    iceAction = Color(0xFFB9DCFA), onIceAction = Color(0xFF14304A),
)

val PastelDark = QColors(
    bar = Color(0xFF292334), card = Color(0xFF302A3D), control = Color(0xFF383143), border = Color(0xFF4C425B),
    frozenBg = Color(0xFF2D435A), frozenFg = Color(0xFFB0DEFF),
    activeBg = Color(0xFF4D3828), activeFg = Color(0xFFFFD292), flame = Color(0xFFFFB054),
    motorOn = Color(0xFF78D9A0), motorOff = Color(0xFFFFC171),
    wave1 = Color(0xFFA894D2), wave2 = Color(0xFFC1DFFF),
    iceAction = Color(0xFFB0DEFF), onIceAction = Color(0xFF14304A),
)

val LocalQColors = staticCompositionLocalOf { PastelDark }

/** Atajo: los colores pastel del tema actual. */
val q: QColors @Composable get() = LocalQColors.current

@Composable
fun isLightUi(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

// ---------------- Letra: Nunito (redondeada, como la maqueta). Licencia OFL en licenses/. ----------------

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun nunito(w: Int) = Font(R.font.nunito, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Nunito = FontFamily(nunito(400), nunito(500), nunito(600), nunito(700), nunito(800))

val QTypography: Typography = Typography().let { t ->
    fun TextStyle.n() = copy(fontFamily = Nunito)
    Typography(
        displayLarge = t.displayLarge.n(), displayMedium = t.displayMedium.n(), displaySmall = t.displaySmall.n(),
        headlineLarge = t.headlineLarge.n(), headlineMedium = t.headlineMedium.n(), headlineSmall = t.headlineSmall.n(),
        titleLarge = t.titleLarge.n(), titleMedium = t.titleMedium.n(), titleSmall = t.titleSmall.n(),
        bodyLarge = t.bodyLarge.n(), bodyMedium = t.bodyMedium.n(), bodySmall = t.bodySmall.n(),
        labelLarge = t.labelLarge.n(), labelMedium = t.labelMedium.n(), labelSmall = t.labelSmall.n(),
    )
}

// ---------------- Superficies ----------------

/** Tarjeta o fila: superficie lisa con borde fino de 1 dp. */
fun Modifier.qCard(shape: Shape = RoundedCornerShape(14.dp)): Modifier = composed {
    val c = LocalQColors.current
    this.clip(shape).background(c.card, shape).border(1.dp, c.border, shape)
}

/** Acción principal: botón lavanda de 48 dp con texto ciruela. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(RoundedCornerShape(16.dp))
            .background(cs.primaryContainer)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, color = cs.onPrimaryContainer, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}

// ---------------- Estados: copo celeste (congeladas) y llama ámbar (descongeladas) ----------------

const val GLYPH_SNOW = ""
const val GLYPH_FLAME = ""

/** Contador con símbolo y texto, en pastilla: «❄ 4 congeladas» o «🔥 2 descongeladas». */
@Composable
fun StateCount(frozen: Boolean, n: Int, modifier: Modifier = Modifier, small: Boolean = false) {
    val c = q
    val text = if (frozen) tp(R.plurals.frozen_n, n, n) else tp(R.plurals.unfrozen_n, n, n)
    StatePill(frozen, text, modifier, small)
}

/** Pastilla de estado con su símbolo. */
@Composable
fun StatePill(frozen: Boolean, text: String, modifier: Modifier = Modifier, small: Boolean = false) {
    val c = q
    Row(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (frozen) c.frozenBg else c.activeBg)
            .padding(start = 6.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph(if (frozen) GLYPH_SNOW else GLYPH_FLAME, if (small) 13.dp else 15.dp, if (frozen) c.frozenFg else c.flame)
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = if (small) 12.sp else 13.sp, fontWeight = FontWeight.SemiBold, color = if (frozen) c.frozenFg else c.activeFg, maxLines = 1)
    }
}

/** Puntito de estado del motor + texto. */
@Composable
fun MotorStatus(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

// ---------------- Ondas: dos curvas suaves que salen de la cola de la Q ----------------

/**
 * Onda decorativa. Empieza disipada hacia la izquierda y sube hacia la esquina derecha.
 * [maxAlpha] es la opacidad más fuerte (15–24 %).
 */
@Composable
fun Wave(modifier: Modifier = Modifier, maxAlpha: Float = 0.22f) {
    val c = q
    Canvas(modifier) {
        val w = size.width; val h = size.height
        fun curve(lift: Float, color: Color, stroke: Float) {
            val p = Path().apply {
                moveTo(0f, h * 0.95f)
                cubicTo(w * 0.35f, h * (0.95f - lift * 0.1f), w * 0.6f, h * (0.85f - lift * 0.2f), w * 0.78f, h * (0.5f - lift * 0.15f))
                cubicTo(w * 0.86f, h * (0.3f - lift * 0.1f), w * 0.94f, h * 0.12f, w, h * 0.04f)
            }
            drawPath(
                p, Brush.horizontalGradient(0f to Color.Transparent, 0.45f to color.copy(alpha = maxAlpha * 0.35f), 1f to color.copy(alpha = maxAlpha), startX = 0f, endX = w),
                style = Stroke(stroke),
            )
        }
        // relleno suave bajo la curva principal
        val fill = Path().apply {
            moveTo(0f, h); cubicTo(w * 0.4f, h, w * 0.65f, h * 0.75f, w * 0.8f, h * 0.45f)
            cubicTo(w * 0.9f, h * 0.25f, w * 0.95f, h * 0.1f, w, 0f); lineTo(w, h); close()
        }
        drawPath(fill, Brush.horizontalGradient(0f to Color.Transparent, 0.5f to c.wave2.copy(alpha = maxAlpha * 0.25f), 1f to c.wave2.copy(alpha = maxAlpha * 0.6f)))
        curve(0f, c.wave1, 2.5.dp.toPx())
        curve(1f, c.wave2, 1.5.dp.toPx())
        curve(0.5f, c.wave1, 1.dp.toPx())
    }
}

/** La Q escarchada (símbolo de marca). */
@Composable
fun QSymbol(size: Dp, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        androidx.compose.ui.res.painterResource(R.drawable.marca_q), contentDescription = null,
        modifier = modifier.size(size),
    )
}

/** Barra superior compacta (56 dp): volver, título y acciones. */
@Composable
fun QTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().background(q.bar).heightIn(min = 56.dp).padding(start = if (onBack == null) 16.dp else 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) androidx.compose.material3.IconButton(onClick = onBack) {
            Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t(R.string.back))
        }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
        actions()
    }
}
