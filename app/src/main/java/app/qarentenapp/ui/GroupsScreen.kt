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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.border
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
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

/** Nombre corto: Q’app (texto legible, en el color del texto). */
@Composable
fun buildShortBrand() = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)) { append("Q’app") }
}

@Composable
fun buildBrand() = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)) { append("Quarenten") }
    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)) { append("App") }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupsScreen(
    vm: MainViewModel, menu: (String) -> Unit, open: (String) -> Unit, created: (String) -> Unit,
    openApp: (String) -> Unit, autoGroup: () -> Unit,
) {
    var askAuto by rememberSaveable { mutableStateOf(false) }
    val config by vm.config.collectAsState()
    val apps by vm.apps.collectAsState()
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
    // Al volver a la app se revisa de nuevo el acceso (root o Shizuku)
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { vm.redetect(); onPauseOrDispose { } }

    Column(Modifier.fillMaxSize()) {
        BrandBar(vm, onMenu = { item -> if (item == "auto") askAuto = true else menu(item) })
        Box(Modifier.weight(1f)) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Título con la onda que sale de la cola de la Q
                        Box(Modifier.fillMaxWidth().height(48.dp)) {
                            Wave(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.62f).height(34.dp))
                            Text("Grupos", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterStart))
                        }
                        SearchField(filter, { filter = it }, "Buscar grupos")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterPill("Todos", !onlyActive) { onlyActive = false }
                            FilterPill("Con apps activas", onlyActive) { onlyActive = true }
                        }
                    }
                }
                if (favorites.isNotEmpty() && filter.isBlank() && !onlyActive) {
                    item {
                        Column {
                            Text("Favoritas", fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(favorites, key = { it }) { p ->
                                    val e = map[p]!!
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(64.dp).combinedClickable(
                                            onClick = { vm.toggle(p) }, onLongClick = { openApp(p) },
                                        ),
                                    ) {
                                        AppIcon(vm, p, 44.dp, frozen = e.frozen)
                                        Text(e.label, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
                if (config.groups.isNotEmpty() && groups.isEmpty()) item {
                    Text(
                        if (onlyActive && filter.isBlank()) "Todo congelado: ningún grupo tiene apps descongeladas. ❄️" else "Ningún grupo coincide con la búsqueda.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp),
                    )
                }
                if (config.groups.isEmpty()) item {
                    Text(
                        "Todavía no tenés grupos. Creá uno con «Nuevo grupo» y sumale las apps que querés congelar juntas.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp),
                    )
                }
                items(groups, key = { it.id }) { g -> GroupRow(vm, g, map, onOpen = { open(g.id) }) }
                // Al final, para no molestar: la app hermana
                if (!config.settings.hideG2bCard && filter.isBlank() && !onlyActive) item(key = "g2b") {
                    G2bCard(onHide = { vm.updateSettings { it.copy(hideG2bCard = true) } })
                }
            }
            PrimaryButton(
                "Nuevo grupo", onClick = { creating = true }, icon = Icons.Filled.Add,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            )
        }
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

/** Barra de marca: la Q, «QuarentenApp», el estado real del motor y, abajo, las secciones en fila. */
@Composable
private fun BrandBar(vm: MainViewModel, onMenu: (String) -> Unit) {
    val mode by vm.mode.collectAsState()
    val c = q
    val (txt, dot) = when (mode) {
        Mode.ROOT -> "Motor activo · Root" to c.motorOn
        Mode.SHIZUKU -> "Motor activo · Shizuku" to c.motorOn
        Mode.NONE -> "Motor inactivo" to c.motorOff
        null -> "Comprobando acceso" to MaterialTheme.colorScheme.outline
    }
    Column(Modifier.fillMaxWidth().background(c.bar).padding(top = 8.dp, bottom = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QSymbol(46.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickable(onClickLabel = "Revisar el acceso") { vm.redetect() }) {
                Text(buildBrand(), fontSize = 24.sp, maxLines = 1)
                MotorStatus(txt, dot)
            }
        }
        Spacer(Modifier.height(6.dp))
        // Secciones en fila (en vez del menú ⋮): Grupos es la pantalla actual.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionChip("Grupos", selected = true) {}
            SectionChip("Todas las apps") { onMenu("apps") }
            SectionChip("Auto agrupar") { onMenu("auto") }
            SectionChip("Ajustes") { onMenu("settings") }
            SectionChip("Acerca de") { onMenu("about") }
        }
    }
}

/** Pestaña de sección: pastilla con borde; la actual va rellena de lavanda. */
@Composable
private fun SectionChip(text: String, selected: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val c = q
    Box(
        Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) cs.primaryContainer else Color.Transparent)
            .border(1.dp, if (selected) cs.primaryContainer else c.border, RoundedCornerShape(12.dp))
            .clickable(role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text.uppercase(), fontSize = 13.sp, maxLines = 1, letterSpacing = 0.4.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (selected) cs.onPrimaryContainer else cs.onSurface,
        )
    }
}

/** Buscador compacto (46 dp) con lupa. */
@Composable
fun SearchField(value: String, onChange: (String) -> Unit, hint: String) {
    val c = q
    Row(
        Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(23.dp)).background(c.control)
            .border(1.dp, c.border, RoundedCornerShape(23.dp)).padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(hint, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp)
            androidx.compose.foundation.text.BasicTextField(
                value, onChange, singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = hint },
            )
        }
        if (value.isNotEmpty()) IconButton(onClick = { onChange("") }) { Icon(Icons.Outlined.Close, "Borrar búsqueda") }
    }
}

/** Filtro en pastilla (34 dp visibles, 48 dp para tocar). */
@Composable
fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = q
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier.heightIn(min = 48.dp).clickable(role = androidx.compose.ui.semantics.Role.Tab, onClick = onClick)
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, fontSize = 15.sp, fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (selected) cs.onPrimaryContainer else cs.onSurface,
            modifier = Modifier.clip(CircleShape)
                .background(if (selected) cs.primaryContainer else Color.Transparent)
                .border(1.dp, if (selected) cs.primaryContainer else c.border, CircleShape)
                .padding(horizontal = 16.dp, vertical = 7.dp),
        )
    }
}

/** Fila de un grupo: ícono pastel, nombre, contadores con copo y llama, chevrón. */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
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
        Row(
            Modifier.fillMaxWidth().qCard()
                .combinedClickable(onClick = onOpen, onLongClick = { menu = true }, onLongClickLabel = "Congelar o descongelar todo")
                .heightIn(min = 66.dp).padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GroupTile(g, allFrozen, 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(g.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    when {
                        installed.isEmpty() && pending == 0 -> Text("Sin apps", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        else -> {
                            if (active > 0) StateCount(false, active)
                            if (frozen > 0) StateCount(true, frozen)
                            if (pending > 0) Text(pendingText(pending), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text(if (allFrozen) "Descongelar todas" else "Congelar todas") },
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
                    app.qarentenapp.core.Bitmaps.groupPastel.forEachIndexed { i, base ->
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
                            "PASSWORD" to "Contraseña de Q'app",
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
