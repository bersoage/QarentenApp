package app.qarentenapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.qarentenapp.R

// ---------------- Vidrio ciruela: la identidad visual de Q'App ----------------
// Capas y bordes finos (sin desenfoque real), así anda igual en todos los Android.

/** Cian: congelar. Siempre con texto al lado. */
val FreezeCyan = Color(0xFF5CD6F2)
/** Ámbar: apps activas. */
val ActiveAmber = Color(0xFFFFB547)
/** Degradé violeta a fucsia de «Nuevo grupo». */
val QViolet = Color(0xFF8B5CF6)
val QFuchsia = Color(0xFFE546C8)
val QGradient = Brush.linearGradient(listOf(QViolet, QFuchsia))
/** Texto sobre cian o ámbar. */
val QInk = Color(0xFF14121A)

@Composable
fun isLightUi(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

/** Panel de vidrio: capa de gris humo con un borde fino que brilla apenas arriba. */
fun Modifier.glass(shape: Shape = RoundedCornerShape(22.dp), raised: Boolean = false): Modifier = composed {
    val cs = MaterialTheme.colorScheme
    val light = cs.background.luminance() > 0.5f
    val top = when {
        light -> Color.White.copy(alpha = 0.94f)
        raised -> cs.surfaceContainerHighest.copy(alpha = 0.92f)
        else -> cs.surfaceContainerHigh.copy(alpha = 0.88f)
    }
    val bottom = when {
        light -> Color.White.copy(alpha = 0.80f)
        raised -> cs.surfaceContainerHigh.copy(alpha = 0.90f)
        else -> cs.surfaceContainer.copy(alpha = 0.82f)
    }
    val edge = if (light) Color.Black else Color.White
    this
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)), shape)
        .border(1.dp, Brush.verticalGradient(listOf(edge.copy(alpha = if (light) 0.08f else 0.14f), edge.copy(alpha = if (light) 0.05f else 0.05f))), shape)
}

/** Panel de vidrio con el texto en marfil (o el color de texto del tema). */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    padding: Dp = 0.dp,
    spacing: Dp = 0.dp,
    raised: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(modifier.glass(shape, raised).padding(padding), verticalArrangement = Arrangement.spacedBy(spacing), content = content)
    }
}

/** Fondo de las pantallas: el color del tema con un resplandor ciruela muy suave. */
fun Modifier.glassBackground(): Modifier = composed {
    val cs = MaterialTheme.colorScheme
    val light = cs.background.luminance() > 0.5f
    val glow = QViolet.copy(alpha = if (light) 0.06f else 0.12f)
    val glow2 = cs.primary.copy(alpha = if (light) 0.04f else 0.06f)
    this.background(cs.background).drawBehind {
        drawRect(Brush.radialGradient(listOf(glow, Color.Transparent), center = Offset(size.width * 0.95f, size.height * 0.02f), radius = size.width * 0.9f))
        drawRect(Brush.radialGradient(listOf(glow2, Color.Transparent), center = Offset(0f, size.height), radius = size.width * 0.8f))
    }
}

/** Botón principal con el degradé violeta a fucsia (texto blanco). */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .clip(RoundedCornerShape(18.dp))
            .background(QGradient)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Pastilla de estado: un puntito de color con su texto (el color nunca va solo). */
@Composable
fun StatusPill(color: Color, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(
            text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
            color = if (isLightUi()) MaterialTheme.colorScheme.onSurface else color,
        )
    }
}

/** Puntito + texto de estado, para filas compactas. */
@Composable
fun StatusLine(color: Color, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
