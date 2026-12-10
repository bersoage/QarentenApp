package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qarentenapp.core.Updater

/** GestuBernS (G2B): la app hermana que abre con gestos lo que Q'app congela. */
object G2b {
    const val PKG = "app.gestuberns"
    const val RELEASES = "https://github.com/bersoage/GestuBernS/releases/latest"

    fun installed(ctx: Context): Boolean = ctx.packageManager.getLaunchIntentForPackage(PKG) != null

    /** Abre GestuBernS si está instalada; si no, su página de descargas en Chrome. */
    fun openOrGet(ctx: Context) {
        val launch = ctx.packageManager.getLaunchIntentForPackage(PKG)
        if (launch != null) runCatching { ctx.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        else Updater.openInChrome(ctx, RELEASES)
    }
}

/**
 * Tarjeta «Mejor con GestuBernS». En Grupos se puede ocultar ([onHide]) y entonces pasa a Ajustes,
 * donde se puede volver a mostrar ([onShow]).
 */
@Composable
fun G2bCard(onHide: (() -> Unit)? = null, onShow: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val installed = remember { G2b.installed(ctx) }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(t(R.string.g2b_title_hand), fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(
                t(R.string.g2b_text),
                fontSize = 14.sp, color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { G2b.openOrGet(ctx) }) { Text(if (installed) t(R.string.g2b_open) else t(R.string.g2b_get)) }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    if (onHide != null) TextButton(onClick = onHide) { Text(t(R.string.hide)) }
                    if (onShow != null) TextButton(onClick = onShow) { Text(t(R.string.show_in_groups)) }
                }
            }
        }
    }
}
