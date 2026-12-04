package app.qarentenapp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qarentenapp.core.Mode
import app.qarentenapp.core.Shortcuts
import app.qarentenapp.data.AppEntry
import app.qarentenapp.data.Group
import java.text.DateFormat
import java.util.Date

/** Nombre corto: Q'App, con «App» en el color de resaltado. */
@Composable
fun buildShortBrand() = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)) { append("Q’") }
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = if (isLightUi()) androidx.compose.ui.graphics.Color(0xFF0B7FA8) else FreezeCyan)) { append("App") }
}

@Composable
fun buildBrand() = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)) { append("Qarenten") }
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)) { append("App") }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupsScreen(vm: MainViewModel, open: (String) -> Unit, created: (String) -> Unit, openApp: (String) -> Unit, autoGroup: () -> Unit) {
    var askAuto by rememberSaveable { mutableStateOf(false) }
    val config by vm.config.collectAsState()
    val apps by vm.apps.collectAsState()
    val mode by vm.mode.collectAsState()
    val map = remember(apps) { apps.associateBy { it.pkg } }
    var creating by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf("") }
    var onlyActive by rememberSaveable { mutableStateOf(false) }
    fun hasActive(g: Group) = g.packages.any { p -> map[p]?.let { !it.frozen } == true }
    // Siguen en orden alfabético (vienen así de Repo)
    val groups = config.groups.filter {
        (filter.isBlank() || it.name.contains(filter.trim(), ignoreCase = true)) && (!onlyActive || hasActive(it))
    }
    val favorites = config.favorites.filter { it in map }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Encabezado compacto: la Q y el nombre corto
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            androidx.compose.ui.res.painterResource(app.qarentenapp.R.drawable.logo_candado), contentDescription = null,
                            modifier = Modifier.height(32.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(buildShortBrand(), fontSize = 22.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { askAuto = true }) { Text("✨ Auto agrupar") }
                    }
                    StatusChips(vm, mode, config.settings.lastBackupAt, config.settings.autoBackupTree != null)
                    // Buscador y filtro, pegados a la lista
                    OutlinedTextField(
                        filter, { filter = it }, singleLine = true,
                        placeholder = { Text("Buscar grupo") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        trailingIcon = if (filter.isNotEmpty()) { { IconButton(onClick = { filter = "" }) { Icon(Icons.Outlined.Close, "Borrar búsqueda") } } } else null,
                        shape = RoundedCornerShape(16.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Grupos", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        androidx.compose.material3.FilterChip(
                            selected = onlyActive, onClick = { onlyActive = !onlyActive },
                            label = { Text("Con apps activas") },
                            leadingIcon = { Box(Modifier.size(8.dp).clip(CircleShape).background(ActiveAmber)) },
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }
            if (favorites.isNotEmpty() && filter.isBlank()) {
                item {
                    Column {
                        Text("Favoritas", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(horizontal = 8.dp)) {
                            items(favorites, key = { it }) { p ->
                                val e = map[p]!!
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(64.dp).combinedClickable(
                                        onClick = { vm.toggle(p) }, onLongClick = { openApp(p) },
                                    ),
                                ) {
                                    AppIcon(vm, p, 48.dp, frozen = e.frozen)
                                    Text(e.label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
            if (config.groups.isNotEmpty() && groups.isEmpty()) {
                item {
                    Text(
                        if (onlyActive && filter.isBlank()) "Todo congelado. Ningún grupo tiene apps activas. ❄️" else "Ningún grupo coincide con la búsqueda.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp),
                    )
                }
            }
            if (config.groups.isEmpty()) {
                item {
                    Text(
                        "Todavía no tenés grupos. Creá uno con el botón de abajo y sumale las apps que querés congelar juntas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            items(groups, key = { it.id }) { g ->
                GroupRow(vm, g, map, onOpen = { open(g.id) })
            }
            // Al final, para no molestar: la app hermana
            if (!config.settings.hideG2bCard && filter.isBlank() && !onlyActive) item(key = "g2b") {
                G2bCard(onHide = { vm.updateSettings { it.copy(hideG2bCard = true) } })
            }
        }
        GradientButton(
            "Nuevo grupo", onClick = { creating = true }, icon = Icons.Filled.Add,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }

    if (askAuto) AlertDialog(
        onDismissRequest = { askAuto = false },
        title = { Text("¿Querés auto agrupar?") },
        text = { Text("Vamos a revisar tus apps y proponerte grupos por rubro. Vas a poder elegir cuáles aceptar. No se congela nada.") },
        confirmButton = { TextButton(onClick = { askAuto = false; autoGroup() }) { Text("Sí") } },
        dismissButton = { TextButton(onClick = { askAuto = false }) { Text("No") } },
    )

    if (creating) GroupDialog(
        title = "Nuevo grupo", initialName = "", initialIcon = "folder", initialColor = config.groups.size % GroupColorPairs.size,
        onDismiss = { creating = false },
        vm = vm,
        onSave = { name, icon, color, lock, method -> creating = false; created(vm.createGroup(name, icon, color, lock, method)) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusChips(vm: MainViewModel, mode: Mode?, lastBackup: Long, auto: Boolean) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // La verificación corre de fondo: el chip solo lo cuenta, sin bloquear nada
        val detecting by vm.detecting.collectAsState()
        val (label, color) = if (detecting && mode != Mode.ROOT && mode != Mode.SHIZUKU) "Verificando…" to MaterialTheme.colorScheme.outline
        else when (mode) {
            null -> "Verificando…" to MaterialTheme.colorScheme.outline
            Mode.ROOT -> "Root activo" to androidx.compose.ui.graphics.Color(0xFF2E7D3A)
            Mode.SHIZUKU -> "Shizuku activo" to androidx.compose.ui.graphics.Color(0xFF2E7D3A)
            Mode.NONE -> "Sin root ni Shizuku" to MaterialTheme.colorScheme.error
        }
        AssistChip(
            onClick = { vm.redetect() },
            label = { Text(label) },
            leadingIcon = { Surface(Modifier.size(8.dp), shape = CircleShape, color = color) {} },
        )
        val text = if (lastBackup == 0L) "Sin backup" else "Backup: " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(lastBackup))
        AssistChip(
            onClick = {},
            label = { Text(text) },
            leadingIcon = {
                Icon(if (auto || lastBackup > 0) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff, null, Modifier.size(AssistChipDefaults.IconSize))
            },
        )
    }
}

/** Fila compacta de un grupo: ícono de cristal, nombre, estado real (con color y texto) e interruptor de congelar. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupRow(vm: MainViewModel, g: Group, map: Map<String, AppEntry>, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    val installed = g.packages.mapNotNull { map[it] }
    val frozen = installed.count { it.frozen }
    val active = installed.size - frozen
    val pending = g.packages.size - installed.size
    val allFrozen = installed.isNotEmpty() && installed.filterNot { it.protected }.all { it.frozen }
    var menu by remember { mutableStateOf(false) }

    Box {
        GlassPanel(
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .combinedClickable(onClick = onOpen, onLongClick = { menu = true }, onLongClickLabel = "Más opciones"),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(start = 12.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GroupTile(g, allFrozen, 32.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val (c, t) = when {
                        installed.isEmpty() && pending == 0 -> MaterialTheme.colorScheme.outline to "Sin apps"
                        installed.isEmpty() -> MaterialTheme.colorScheme.outline to pendingText(pending)
                        active == 0 -> FreezeCyan to (if (frozen == 1) "Congelada" else "Todas congeladas · $frozen")
                        frozen == 0 -> ActiveAmber to (if (active == 1) "1 activa" else "Todas activas · $active")
                        else -> ActiveAmber to "$active ${if (active == 1) "activa" else "activas"} · $frozen ${if (frozen == 1) "congelada" else "congeladas"}"
                    }
                    StatusLine(c, t + if (pending > 0 && installed.isNotEmpty()) " · " + pendingText(pending) else "")
                }
                Switch(
                    checked = allFrozen,
                    onCheckedChange = { vm.setGroupFrozen(g, it) },
                    enabled = installed.isNotEmpty(),
                    thumbContent = if (allFrozen) { { Icon(Icons.Filled.AcUnit, null, Modifier.size(16.dp)) } } else null,
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedTrackColor = FreezeCyan, checkedThumbColor = QInk, checkedIconColor = FreezeCyan,
                    ),
                    modifier = Modifier.semantics { contentDescription = if (allFrozen) "Congelado. Tocá para activar ${g.name}" else "Congelar ${g.name}" },
                )
            }
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text(if (allFrozen) "Activar todo" else "Congelar todo") },
                onClick = { menu = false; vm.setGroupFrozen(g, !allFrozen) })
            if (Shortcuts.canPin(ctx)) DropdownMenuItem(text = { Text("Agregar a pantalla de inicio") },
                onClick = { menu = false; Shortcuts.pinGroup(ctx, g) })
        }
    }
}

private fun pendingText(n: Int) = if (n == 1) "1 pendiente" else "$n pendientes"

/** Diálogo para crear o editar un grupo: nombre, ícono y color, con vista previa. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupDialog(
    title: String,
    initialName: String,
    initialIcon: String,
    initialColor: Int,
    onDismiss: () -> Unit,
    groupApps: List<String> = emptyList(),
    vm: MainViewModel? = null,
    initialLock: Int = 0,
    initialMethod: String = "",
    onSave: (String, String, Int, Int, String) -> Unit,
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var lock by rememberSaveable { mutableStateOf(initialLock) }
    var method by rememberSaveable { mutableStateOf(initialMethod) }
    var askPw by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    var icon by rememberSaveable { mutableStateOf(initialIcon) }
    var color by rememberSaveable { mutableStateOf(initialColor) }
    // Si el usuario no eligió ícono a mano, se sugiere según el nombre
    var iconTouched by rememberSaveable { mutableStateOf(initialName.isNotBlank()) }
    var picking by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(40)
                        if (!iconTouched) suggestIcon(name)?.let { k -> icon = k }
                    },
                    label = { Text("Nombre") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GroupTile(Group(id = "preview", name = name, icon = icon, color = color), frozen = true, size = 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (icon.startsWith("app:")) "Ícono de una app" else iconDef(icon).label, fontWeight = FontWeight.Medium)
                        TextButton(onClick = { picking = true }, contentPadding = PaddingValues(0.dp)) { Text("Cambiar ícono") }
                    }
                }
                Text("Color", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    app.qarentenapp.core.Bitmaps.groupBase.forEachIndexed { i, base ->
                        Surface(onClick = { color = i }, shape = CircleShape, color = androidx.compose.ui.graphics.Color(base), modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                if (color == i) Icon(Icons.Filled.Check, "Elegido", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                if (vm != null) {
                    Text("Protección", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(
                        0 to "Sin protección",
                        1 to "Todo el grupo (huella o contraseña al entrar)",
                        2 to "Solo «Congelar/Descongelar todas» y los toques de un paso",
                    ).forEach { (v, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { lock = v }) {
                            androidx.compose.material3.RadioButton(selected = lock == v, onClick = { lock = v })
                            Text(label, fontSize = 14.sp)
                        }
                    }
                    if (lock != 0) {
                        Text("Cómo se desbloquea", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        listOf(
                            "" to "El método general (Ajustes)",
                            "DEVICE" to "Huella o bloqueo del celular (patrón, PIN)",
                            "BIOMETRIC" to "Solo huella",
                            "PASSWORD" to "Contraseña de Q'App",
                        ).forEach { (v, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { method = v }) {
                                androidx.compose.material3.RadioButton(selected = method == v, onClick = { method = v })
                                Text(label, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = {
            val s = app.qarentenapp.core.Repo.config.value.settings
            val noWay = s.passwordHash == null && when (Biometrics.effective(method.ifEmpty { null })) {
                "PASSWORD" -> true
                "BIOMETRIC" -> !Biometrics.available(ctx)
                else -> !Biometrics.deviceAvailable(ctx)
            }
            if (lock != 0 && noWay) askPw = true else onSave(name, icon, color, lock, if (lock == 0) "" else method)
        }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
    if (askPw && vm != null) SetPasswordDialog(onDismiss = { askPw = false }) { p ->
        askPw = false; vm.setGroupPassword(p); onSave(name, icon, color, lock, if (lock == 0) "" else method)
    }
    if (picking) IconPickerDialog(current = icon, groupApps = groupApps, onDismiss = { picking = false }) {
        icon = it; iconTouched = true; picking = false
    }
}
