package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t
import app.qarentenapp.tp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column as Col

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(vm: MainViewModel, id: String, back: () -> Unit, pick: () -> Unit, openApp: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val config by vm.config.collectAsState()
    val apps by vm.apps.collectAsState()
    val g = config.groups.firstOrNull { it.id == id }
    if (g == null) { androidx.compose.runtime.LaunchedEffect(Unit) { back() }; return }
    // Grupo protegido: una sola autenticación al entrar; adentro nada vuelve a pedirse
    var allowed by androidx.compose.runtime.remember(id) { mutableStateOf(!app.qarentenapp.core.GroupLock.needsEntry(g)) }
    if (!allowed) {
        androidx.compose.runtime.LaunchedEffect(id) {
            vm.auth.ask(t(R.string.unlock_named, g.name), app.qarentenapp.core.GroupLock.methodOf(g), onDenied = back) { app.qarentenapp.core.GroupLock.enter(id); allowed = true }
        }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth())
        return
    }
    androidx.compose.runtime.DisposableEffect(id) { onDispose { app.qarentenapp.core.GroupLock.leave(id) } }
    val map = apps.associateBy { it.pkg }
    val installed = g.packages.mapNotNull { map[it] }
    val pending = g.packages.filter { it !in map }
    val frozenCount = installed.count { it.frozen }
    val allFrozen = installed.isNotEmpty() && installed.filterNot { it.protected }.all { it.frozen }

    var editing by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    Col {
        TopAppBar(
            title = {},
            navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t(R.string.back)) } },
            actions = {
                IconButton(onClick = pick) { Icon(Icons.Outlined.PlaylistAdd, t(R.string.choose_apps)) }
                if (app.qarentenapp.core.Shortcuts.canPin(ctx)) IconButton(onClick = { app.qarentenapp.core.Shortcuts.pinGroup(ctx, g) }) {
                    Icon(Icons.Outlined.AddToHomeScreen, t(R.string.add_to_home))
                }
                IconButton(onClick = { editing = true }) { Icon(Icons.Outlined.Edit, t(R.string.edit_group)) }
                IconButton(onClick = { deleting = true }) { Icon(Icons.Outlined.Delete, t(R.string.delete_group)) }
            },
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            // Encabezado: ícono, nombre y estado
            item {
                Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GroupTile(g, allFrozen, 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        if (installed.isEmpty()) {
                            Text(t(R.string.no_installed_apps), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                            androidx.compose.foundation.layout.FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (frozenCount > 0) StateCount(true, frozenCount)
                                if (installed.size > frozenCount) StateCount(false, installed.size - frozenCount)
                            }
                        }
                        val extra = listOfNotNull(
                            if (pending.isNotEmpty()) tp(R.plurals.pending_n, pending.size, pending.size) else null,
                            when (g.lockMode) { 1 -> t(R.string.locked_badge); 2 -> t(R.string.locked_all_badge); else -> null },
                        ).joinToString(" · ")
                        if (extra.isNotEmpty()) Text(extra, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
            // Congelar todas (azul hielo) / Descongelar todas (borde con llama ámbar)
            item {
                val qc = q
                val canFreeze = installed.any { !it.frozen && !it.protected }
                val canThaw = installed.any { it.frozen }
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { vm.setGroupFrozen(g, true) },
                        enabled = canFreeze,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = qc.iceAction, contentColor = qc.onIceAction),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Glyph(GLYPH_SNOW, 18.dp, if (canFreeze) qc.onIceAction else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(t(R.string.freeze_all), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = { vm.setGroupFrozen(g, false) },
                        enabled = canThaw,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, qc.border),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Glyph(GLYPH_FLAME, 18.dp, if (canThaw) qc.flame else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(t(R.string.unfreeze_all), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            if (g.packages.isEmpty()) item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(t(R.string.group_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = pick) { Text(t(R.string.choose_apps)) }
                }
            }

            items(installed.sortedBy { it.label.lowercase() }, key = { it.pkg }) { e ->
                AppRow(
                    vm, e,
                    onOpen = { vm.launch(e.pkg) },
                    others = groupNamesOf(config.groups, e.pkg, g.id),
                    onToggle = { vm.toggle(e.pkg, g.id) },
                    menu = listOf(
                        t(R.string.open) to { vm.launch(e.pkg); Unit },
                        (if (e.frozen) t(R.string.unfreeze) else t(R.string.freeze)) to { vm.toggle(e.pkg, g.id); Unit },
                        t(R.string.app_details) to { openApp(e.pkg) },
                        (if (e.pkg in config.favorites) t(R.string.fav_remove) else t(R.string.fav_add)) to { vm.toggleFavorite(e.pkg) },
                        t(R.string.shortcut_to_open) to { app.qarentenapp.core.Shortcuts.pinApp(ctx, e.pkg); Unit },
                        t(R.string.remove_from_group) to { vm.removeFromGroup(g.id, e.pkg) },
                    ),
                )
            }

            if (pending.isNotEmpty()) {
                item {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t(R.string.pending_title, pending.size), fontWeight = FontWeight.SemiBold)
                            Text(t(R.string.pending_hint),
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { vm.removePending(g.id) }) { Text(t(R.string.remove)) }
                    }
                }
                items(pending, key = { "p:$it" }) { p ->
                    PendingRow(vm, p, onTap = { vm.openStore(p) }, onRemove = { vm.removeFromGroup(g.id, p) })
                }
            }

            item {
                Text(
                    t(R.string.group_help),
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp),
                )
            }
        }
    }

    if (editing) GroupDialog(t(R.string.edit_group), g.name, g.icon, g.color, onDismiss = { editing = false }, groupApps = g.packages, vm = vm, initialLock = g.lockMode, initialMethod = g.lockMethod) { n, i, c, l, m ->
        editing = false; vm.updateGroup(g.id, n, i, c, l, m)
    }
    if (deleting) AlertDialog(
        onDismissRequest = { deleting = false },
        title = { Text(t(R.string.delete_named_q, g.name)) },
        text = { Text(t(R.string.delete_group_text)) },
        confirmButton = { TextButton(onClick = { deleting = false; vm.deleteGroup(g.id); back() }) { Text(t(R.string.delete)) } },
        dismissButton = { TextButton(onClick = { deleting = false }) { Text(t(R.string.cancel)) } },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppTile(
    vm: MainViewModel,
    pkg: String,
    label: String,
    frozen: Boolean,
    pending: Boolean,
    onTap: () -> Unit,
    menu: List<Pair<String, () -> Unit>>,
    others: List<String> = emptyList(),
) {
    var open by rememberSaveable(pkg) { mutableStateOf(false) }
    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .combinedClickable(onClick = onTap, onLongClick = { open = true })
                .padding(4.dp),
        ) {
            AppIcon(vm, pkg, 60.dp, frozen = frozen, pending = pending)
            Spacer(Modifier.size(6.dp))
            Text(label, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            menu.forEach { (text, action) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; action() })
            }
        }
    }
}

/** Fila de app: tocar la abre, la etiqueta de estado la congela o descongela, mantener presionado muestra opciones. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    vm: MainViewModel,
    e: app.qarentenapp.data.AppEntry,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    menu: List<Pair<String, () -> Unit>>,
    others: List<String> = emptyList(),
) {
    var open by rememberSaveable(e.pkg) { mutableStateOf(false) }
    val system = e.isSystem && !e.protected
    Box {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
                    .combinedClickable(enabled = true, onClick = { if (e.hasLauncher) onOpen() }, onLongClick = { open = true })
                    .padding(start = 16.dp, top = 10.dp, bottom = 10.dp),
            ) {
                AppIcon(vm, e.pkg, 40.dp, frozen = false, badge = false)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text((if (system) "⚠️ " else "") + e.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val extra = listOfNotNull(
                        when { e.protected -> t(R.string.protected_); system -> t(R.string.system_app_careful2); else -> null },
                        groupsText(others),
                    ).joinToString(" · ")
                    if (extra.isNotEmpty()) Text(extra, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                }
            }
            // La etiqueta de estado es también el botón para cambiarlo
            if (e.protected) Icon(Icons.Outlined.Lock, t(R.string.protected_), tint = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(end = 18.dp))
            else Box(
                Modifier.heightIn(min = 48.dp).clickable(onClickLabel = if (e.frozen) t(R.string.unfreeze_named, e.label) else t(R.string.freeze_named, e.label), onClick = onToggle)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) { StatePill(e.frozen, if (e.frozen) t(R.string.frozen) else t(R.string.unfrozen)) }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            menu.forEach { (text, action) -> DropdownMenuItem(text = { Text(text) }, onClick = { open = false; action() }) }
        }
        HorizontalDivider(Modifier.align(Alignment.BottomStart).padding(start = 76.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PendingRow(vm: MainViewModel, pkg: String, onTap: () -> Unit, onRemove: () -> Unit) {
    var open by rememberSaveable(pkg) { mutableStateOf(false) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onTap, onLongClick = { open = true })
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            AppIcon(vm, pkg, 46.dp, frozen = false, pending = true)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(pkg.substringAfterLast('.'), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(t(R.string.pending_install_pkg, pkg), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text(t(R.string.search_play)) }, onClick = { open = false; onTap() })
            DropdownMenuItem(text = { Text(t(R.string.remove_from_group)) }, onClick = { open = false; onRemove() })
        }
    }
}
