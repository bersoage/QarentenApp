package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t
import app.qarentenapp.tp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.qarentenapp.core.GroupLock
import app.qarentenapp.core.Origin
import app.qarentenapp.core.Security
import app.qarentenapp.data.Group
import app.qarentenapp.core.Repo
import kotlinx.coroutines.launch

/**
 * Ventanas flotantes:
 *  - Cajón de cuarentena: las apps congeladas, para abrirlas de un toque.
 *  - Menú rápido: favoritas, activas y grupos, para congelar o activar sin abrir la app.
 *  - Grupo: las apps de un grupo, para abrirlas (widget con "lanzamiento directo").
 */
class PopupActivity : androidx.fragment.app.FragmentActivity() {
    override fun attachBaseContext(base: android.content.Context) { super.attachBaseContext(app.qarentenapp.Lang.wrap(base)) }


    companion object {
        const val EXTRA_MODE = "mode"
        const val EXTRA_ID = "id"
        const val MODE_DRAWER = "drawer"
        const val MODE_QUICK = "quick"
        const val MODE_GROUP = "group"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repo.init(this)
        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_DRAWER
        val groupId = intent.getStringExtra(EXTRA_ID)
        val s = Repo.config.value.settings
        lifecycleScope.launch {
            // Se muestra la memoria (o, si no hay, primero solo las apps del grupo) y después la lista real
            if (!Repo.fresh.value) {
                if (mode == MODE_GROUP) Repo.config.value.groups.firstOrNull { it.id == groupId }?.let { Repo.preload(it.packages) }
                Repo.refresh()
            }
        }
        setContent {
            QTheme {
                // Grupo protegido: su huella o contraseña reemplaza a la contraseña general
                val g = Repo.config.value.groups.firstOrNull { it.id == groupId }
                val entryLocked = mode == MODE_GROUP && g != null && GroupLock.needsEntry(g)
                var entered by remember { mutableStateOf(!entryLocked) }
                LaunchedEffect(Unit) {
                    if (entryLocked) auth.ask(t(R.string.unlock_named, g!!.name), GroupLock.methodOf(g), onDenied = { finish() }) { GroupLock.enter(g.id); entered = true }
                }
                AuthGate(auth)
                val appLocked = Security.appLocked(s) && !entryLocked
                var unlocked by remember { mutableStateOf(!appLocked) }
                LaunchedEffect(Unit) { if (appLocked) auth.ask(t(R.string.unlock_app), onDenied = { finish() }) { unlocked = true } }
                if (!entered || !unlocked) { /* esperando la autenticación */ }
                else PopupContent(mode, groupId, fullscreen = mode == MODE_DRAWER && s.drawerFullscreen, close = { finish() })
            }
        }
    }

    /** Pedido de confirmación de apps del sistema dentro de las ventanas flotantes. */
    private val confirmState = mutableStateOf<SystemConfirm?>(null)

    private val auth = AuthState()

    override fun onDestroy() {
        if (intent.getStringExtra(EXTRA_MODE) == MODE_GROUP) intent.getStringExtra(EXTRA_ID)?.let { GroupLock.leave(it) }
        super.onDestroy()
    }

    /**
     * [group]: acción sobre el grupo entero (todas / un toque). [scoped]: acción sobre una app desde la ventana
     * de su grupo (ya entraste). Sin ninguno, se pide autenticación si la app está en un grupo protegido bloqueado.
     */
    private fun guarded(pkgs: List<String>, frozen: Boolean, origin: Origin, group: Group? = null, scoped: Boolean = false) {
        val run = { lifecycleScope.launch { Repo.setFrozen(pkgs, frozen, origin) }; Unit }
        val go = {
            val sys = Repo.systemToConfirm(pkgs, frozen)
            if (sys.isEmpty()) run() else confirmState.value = SystemConfirm(pkgs, sys, run)
        }
        val need = when { group != null -> GroupLock.needsForGroup(group); scoped -> false; else -> GroupLock.needsForApps(pkgs) }
        val method = if (group != null) GroupLock.methodOf(group) else GroupLock.methodForApps(pkgs)
        if (need) auth.ask(if (group != null) t(R.string.unlock_named, group.name) else t(R.string.unlock_protected), method) {
            group?.let { GroupLock.grant(it.id) }; go()
        } else go()
    }

    /**
     * Ventana de un grupo (acceso directo y widget de grupo), en gris carbón:
     * «Congelar todas» (azul) y «Descongelar todas» (rojo), y la lista de apps con ❄️ o 🔥.
     * Tocar la app la abre (se descongela sola); tocar ❄️/🔥 la congela o la activa.
     */
    @Composable
    @OptIn(ExperimentalLayoutApi::class)
    private fun GroupWindow(vm: MainViewModel, groupId: String?, close: () -> Unit) {
        // Colores del tema elegido (con «Gris carbón» queda igual que el diseño original)
        val cs = MaterialTheme.colorScheme
        val line = cs.onSurface.copy(alpha = 0.08f)
        val txt = cs.onSurface; val sub = cs.onSurfaceVariant
        val apps by Repo.apps.collectAsState()
        val fresh by Repo.fresh.collectAsState()
        val config by Repo.config.collectAsState()
        val busy by Repo.busy.collectAsState()
        val confirm by confirmState
        val map = apps.associateBy { it.pkg }
        val g = config.groups.firstOrNull { it.id == groupId }
        val rows = g?.packages?.mapNotNull { map[it] }?.sortedBy { it.label.lowercase() } ?: emptyList()
        // Hasta tener la lista real no se sabe qué falta: no mostrar «pendientes» de mentira
        val pending = if (!fresh) 0 else g?.packages?.count { it !in map } ?: 0
        val loading = rows.isEmpty() && !fresh

        confirm?.let { SystemConfirmDialog(it, onDismiss = { confirmState.value = null }) }

        Box(
            Modifier.fillMaxSize().clickable(onClick = close).systemBarsPadding().padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.fillMaxWidth().heightIn(max = 660.dp).popupPanel(RoundedCornerShape(20.dp)).clickable(enabled = false) {},
            ) {
                Column {
                    // Encabezado: ícono, nombre, contadores y cerrar
                    Row(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (g != null) GroupTile(g, rows.isNotEmpty() && rows.filterNot { it.protected }.all { it.frozen }, 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(g?.name ?: t(R.string.group_deleted), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = txt,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (rows.isNotEmpty()) {
                                val nf = rows.count { it.frozen }; val na = rows.size - nf
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (na > 0) StateCount(false, na, small = true)
                                    if (nf > 0) StateCount(true, nf, small = true)
                                }
                            }
                        }
                        IconButton(onClick = close) { Icon(Icons.Filled.Close, t(R.string.close), tint = sub) }
                    }
                    HorizontalDivider(color = line)
                    if (loading && g != null) {
                        // Primera vez de todas, sin memoria: no mostrar el grupo «vacío»
                        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text(t(R.string.loading), color = sub, modifier = Modifier.padding(20.dp))
                    } else if (rows.isEmpty()) Text(
                        if (g == null) t(R.string.group_gone_dot) else t(R.string.group_no_installed),
                        color = sub, modifier = Modifier.padding(20.dp),
                    )
                    LazyColumn(Modifier.weight(1f, fill = false)) {
                        items(rows, key = { it.pkg }) { e ->
                            val system = e.isSystem && !e.protected
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = e.hasLauncher, onClickLabel = t(R.string.open_named, e.label)) {
                                            lifecycleScope.launch { if (Repo.launch(e.pkg, Origin.SHORTCUT)) close() }
                                        }
                                        .heightIn(min = 56.dp)
                                        .padding(start = 16.dp, top = 6.dp, bottom = 6.dp),
                                ) {
                                    AppIcon(vm, e.pkg, 36.dp, frozen = false, badge = false)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text((if (system) "⚠️ " else "") + e.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = txt,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (e.protected) Text(t(R.string.protected_), fontSize = 12.sp, color = sub)
                                        else if (system) Text(t(R.string.system_app_careful2), fontSize = 12.sp, color = sub)
                                    }
                                }
                                // La etiqueta de estado también es el botón para cambiarlo
                                if (e.protected) Icon(Icons.Filled.Lock, t(R.string.protected_), tint = sub, modifier = Modifier.padding(end = 18.dp))
                                else Box(
                                    Modifier.heightIn(min = 48.dp).clickable(
                                        enabled = !busy, onClickLabel = if (e.frozen) t(R.string.unfreeze_named, e.label) else t(R.string.freeze_named, e.label),
                                    ) { guarded(listOf(e.pkg), !e.frozen, Origin.SHORTCUT, scoped = true) }.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) { StatePill(e.frozen, if (e.frozen) t(R.string.frozen) else t(R.string.unfrozen)) }
                            }
                            HorizontalDivider(Modifier.padding(start = 64.dp), color = line)
                        }
                    }
                    if (pending > 0) Text(
                        tp(R.plurals.pending_install, pending, pending),
                        fontSize = 12.sp, color = sub, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    // Acciones, abajo: Congelar todas (azul hielo) y Descongelar todas (borde, llama ámbar)
                    if (g != null) Column(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val qc = q
                        val canFreeze = !busy && rows.any { !it.frozen && !it.protected }
                        val canThaw = !busy && rows.any { it.frozen }
                        Button(
                            onClick = { guarded(g.packages, true, Origin.SHORTCUT, group = g) },
                            enabled = canFreeze,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = qc.iceAction, contentColor = qc.onIceAction),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Glyph(GLYPH_SNOW, 20.dp, if (canFreeze) qc.onIceAction else sub)
                            Spacer(Modifier.width(8.dp))
                            Text(t(R.string.freeze_all), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = { guarded(g.packages, false, Origin.SHORTCUT, group = g) },
                            enabled = canThaw,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, qc.border),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Glyph(GLYPH_FLAME, 20.dp, if (canThaw) qc.flame else sub)
                            Spacer(Modifier.width(8.dp))
                            Text(t(R.string.unfreeze_all), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = txt.copy(alpha = if (canThaw) 1f else 0.5f))
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
    @Composable
    private fun PopupContent(mode: String, groupId: String?, fullscreen: Boolean, close: () -> Unit) {
        val vm: MainViewModel = viewModel()
        val apps by Repo.apps.collectAsState()
        val config by Repo.config.collectAsState()
        val map = apps.associateBy { it.pkg }

        if (mode == MODE_GROUP) {
            GroupWindow(vm, groupId, close)
            return
        }
        val pendingConfirm by confirmState
        pendingConfirm?.let { SystemConfirmDialog(it, onDismiss = { confirmState.value = null }) }

        val title: String
        val list: List<String>
        when (mode) {
            MODE_GROUP -> {
                val g = config.groups.firstOrNull { it.id == groupId }
                title = g?.name ?: t(R.string.group)
                list = g?.packages?.filter { it in map } ?: emptyList()
            }
            MODE_QUICK -> {
                title = t(R.string.tile_quick)
                list = (config.favorites + config.active).distinct().filter { it in map }
            }
            else -> {
                title = t(R.string.tile_drawer)
                list = apps.filter { it.frozen && it.hasLauncher }.map { it.pkg }
            }
        }

        Box(
            Modifier.fillMaxSize().clickable(onClick = close).systemBarsPadding().padding(if (fullscreen) 0.dp else 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .then(if (fullscreen) Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background) else Modifier.heightIn(max = 560.dp).popupPanel(RoundedCornerShape(20.dp)))
                    .clickable(enabled = false) {},
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(76.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = close) { Icon(Icons.Filled.Close, t(R.string.close)) }
                        }
                    }
                    if (mode == MODE_QUICK && config.groups.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                config.groups.forEach { g ->
                                    val frozen = remember(apps, g) { Repo.groupFrozen(g) }
                                    FilterChip(
                                        selected = frozen,
                                        onClick = { guarded(g.packages, !Repo.groupFrozen(g), Origin.WIDGET, group = g) },
                                        label = { Text(g.name) },
                                        leadingIcon = { if (frozen) Icon(Icons.Filled.AcUnit, null, Modifier.size(18.dp)) else GroupGlyph(g.icon, 18.dp, MaterialTheme.colorScheme.onSurfaceVariant) },
                                    )
                                }
                            }
                        }
                    }
                    if (list.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                when (mode) {
                                    MODE_QUICK -> t(R.string.fav_empty)
                                    MODE_GROUP -> t(R.string.group_no_installed)
                                    else -> t(R.string.no_quarantined)
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp),
                            )
                        }
                    }
                    items(list, key = { it }) { p ->
                        val e = map[p] ?: return@items
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    lifecycleScope.launch {
                                        if (mode == MODE_QUICK) guarded(listOf(p), !e.frozen, Origin.WIDGET)
                                        else { Repo.launch(p, Origin.WIDGET); close() }
                                    }
                                },
                                onLongClick = {
                                    lifecycleScope.launch {
                                        if (mode == MODE_QUICK) { Repo.launch(p, Origin.WIDGET); close() }
                                        else guarded(listOf(p), !e.frozen, Origin.WIDGET)
                                    }
                                },
                            ).padding(4.dp),
                        ) {
                            AppIcon(vm, p, 56.dp, frozen = e.frozen)
                            Spacer(Modifier.size(4.dp))
                            Text((if (e.isSystem && !e.protected) "⚠️ " else "") + e.label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            if (mode == MODE_QUICK) t(R.string.popup_help_toggle)
                            else t(R.string.popup_help_open),
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Panel flotante: superficie lisa del tema con borde fino. Todo queda adentro del contorno;
 * afuera no se oscurece, no se filtra ni se desenfoca nada (ver Theme.QApp.Translucent).
 */
private fun Modifier.popupPanel(shape: androidx.compose.ui.graphics.Shape): Modifier = composed {
    val c = LocalQColors.current
    this.clip(shape).background(MaterialTheme.colorScheme.background, shape).border(1.dp, c.border, shape)
}
