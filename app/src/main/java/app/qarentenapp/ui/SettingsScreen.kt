package app.qarentenapp.ui

import app.qarentenapp.R
import app.qarentenapp.t

import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qarentenapp.BuildConfig
import app.qarentenapp.core.Freezer
import app.qarentenapp.core.Mode
import app.qarentenapp.core.ModePref
import app.qarentenapp.core.Shortcuts
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: MainViewModel, back: () -> Unit, about: () -> Unit) {
    val config by vm.config.collectAsState()
    val mode by vm.mode.collectAsState()
    val s = config.settings
    val ctx = LocalContext.current
    var warnSystem by rememberSaveable { mutableStateOf(false) }
    var warnServices by rememberSaveable { mutableStateOf(false) }
    var setPassword by rememberSaveable { mutableStateOf(false) }
    var setGroupPw by rememberSaveable { mutableStateOf(false) }
    var report by rememberSaveable { mutableStateOf(false) }
    var langDialog by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) vm.exportBackup(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importBackup(uri)
    }
    val treeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setAutoBackupTree(uri)
    }

    Column {
    QTopBar(t(R.string.settings), onBack = back)
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp)) {
        // Tarjeta de marca: isologo completo con la onda
        Box(Modifier.padding(16.dp).fillMaxWidth().qCard(RoundedCornerShape(18.dp)).height(110.dp)) {
            Wave(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.65f).height(56.dp), maxAlpha = 0.24f)
            BrandFull(Modifier.align(Alignment.Center).padding(horizontal = 20.dp))
        }

        // ---------- Idioma (2026-12-10) ----------
        Section(t(R.string.language))
        run {
            val cur = app.qarentenapp.Lang.current()
            val i = app.qarentenapp.Lang.CODES.indexOf(cur).coerceAtLeast(0)
            Row(Modifier.fillMaxWidth().clickable { langDialog = true }.heightIn(min = 52.dp).padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.ic_language), null, Modifier.size(28.dp))
                Spacer(Modifier.width(16.dp))
                Text(if (i == 0) t(R.string.language_system) else app.qarentenapp.Lang.NATIVE[i], Modifier.weight(1f))
                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
            }
        }

        // ---------- Modo ----------
        Section(t(R.string.how_it_freezes))
        val detecting by vm.detecting.collectAsState()
        val status = if (detecting && mode != Mode.ROOT && mode != Mode.SHIZUKU) t(R.string.checking_root) else when (mode) {
            null -> t(R.string.checking_root)
            Mode.ROOT -> t(R.string.using_root)
            Mode.SHIZUKU -> t(R.string.using_shizuku)
            Mode.NONE -> t(R.string.no_engine_cant_freeze)
        }
        Text(status, color = if (mode == Mode.NONE && !detecting) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
        ModePref.entries.forEach { p ->
            val label = when (p) {
                ModePref.AUTO -> t(R.string.mode_auto)
                ModePref.ROOT -> t(R.string.mode_root)
                ModePref.SHIZUKU -> t(R.string.mode_shizuku)
            }
            Radio(label, s.modePref == p.name) { vm.updateSettings { it.copy(modePref = p.name) } }
        }
        if (mode == Mode.NONE && !detecting) {
            Text(t(R.string.shizuku_off), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp))
            Row(Modifier.padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Freezer.shizukuRunning()) {
                    Button(onClick = { vm.requestShizuku() }) { Text(t(R.string.shizuku_grant)) }
                } else {
                    Button(onClick = {
                        val i = ctx.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                            ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api"))
                        runCatching { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }) { Text(t(R.string.shizuku_open)) }
                }
                OutlinedButton(onClick = { vm.redetect() }) { Text(t(R.string.retry)) }
            }
        }

        // ---------- Backup ----------
        Section(t(R.string.backup_title))
        Text(
            if (s.lastBackupAt == 0L) t(R.string.no_backup_yet)
            else t(R.string.last_backup, DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(s.lastBackupAt))),
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 24.dp),
        )
        Row(Modifier.padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val stamp = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(Date())
                exportLauncher.launch("qarentenapp-backup_$stamp.json")
            }) { Text(t(R.string.export)) }
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) }) { Text(t(R.string.import_)) }
        }
        ToggleRow(
            t(R.string.auto_backup),
            if (s.autoBackupTree == null) t(R.string.auto_backup_off)
            else t(R.string.auto_backup_on),
            checked = s.autoBackupTree != null,
        ) { on -> if (on) treeLauncher.launch(null) else vm.setAutoBackupTree(null) }
        Note(t(R.string.android_backup))
        TextButton(onClick = { vm.removePending(null) }, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(t(R.string.remove_all_pending))
        }

        // ---------- Apariencia ----------
        Section(t(R.string.appearance))
        Text(t(R.string.background), modifier = Modifier.padding(horizontal = 24.dp))
        val bg = effectiveBackground(s)
        FlowRow(Modifier.padding(horizontal = 24.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BackgroundNames
                .forEach { (key, label) ->
                    FilterChip(selected = bg == key, onClick = { vm.updateSettings { it.copy(background = key) } }, label = { Text(label) })
                }
        }
        if (bg == "AUTO") {
            Text(t(R.string.at_night_use), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 24.dp))
            FlowRow(Modifier.padding(horizontal = 24.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DarkStyleNames.forEach { (key, label) ->
                    FilterChip(selected = s.darkStyle == key, onClick = { vm.updateSettings { it.copy(darkStyle = key) } }, label = { Text(label) })
                }
            }
        }
        Text(t(R.string.accent_color), modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp))
        FlowRow(Modifier.padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentOrder.forEach { i -> val (name, light, dark) = Accents[i]
                androidx.compose.material3.Surface(
                    onClick = { vm.updateSettings { it.copy(accent = i) } },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = if (androidx.compose.foundation.isSystemInDarkTheme()) dark else light,
                    border = if (s.accent == i) androidx.compose.foundation.BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                    modifier = Modifier.size(40.dp),
                ) {}
            }
        }
        Text(Accents[s.accent.coerceIn(0, Accents.lastIndex)].first, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp))
        Text(t(R.string.icon_theme), modifier = Modifier.padding(horizontal = 24.dp))
        FlowRow(Modifier.padding(horizontal = 24.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconThemes.forEach { (key, label) ->
                FilterChip(selected = s.iconTheme == key, onClick = { vm.updateSettings { it.copy(iconTheme = key) } }, label = { Text(label) })
            }
        }

        // ---------- Cajón de cuarentena ----------
        Section(t(R.string.tile_drawer))
        Note(t(R.string.drawer_desc))
        ToggleRow(t(R.string.full_screen), t(R.string.full_screen_sub), s.drawerFullscreen) { on ->
            vm.updateSettings { it.copy(drawerFullscreen = on) }
        }
        if (Shortcuts.canPin(ctx)) Row(Modifier.padding(horizontal = 24.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { Shortcuts.pinDrawer(ctx) }) { Text(t(R.string.shortcut)) }
            OutlinedButton(onClick = {
                ctx.startActivity(Intent(ctx, PopupActivity::class.java).putExtra(PopupActivity.EXTRA_MODE, PopupActivity.MODE_DRAWER))
            }) { Text(t(R.string.try_now)) }
        }

        // ---------- Notificación ----------
        Section(t(R.string.notification))
        ToggleRow(t(R.string.enable_notification), t(R.string.notification_sub), s.notifyActive) { on ->
            vm.updateSettings { it.copy(notifyActive = on) }
        }
        if (s.notifyActive) {
            Text(t(R.string.style), modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
            Radio(t(R.string.style_auto), s.notifStyle == "AUTO") { vm.updateSettings { it.copy(notifStyle = "AUTO") } }
            Radio(t(R.string.style_grid), s.notifStyle == "GRID") { vm.updateSettings { it.copy(notifStyle = "GRID") } }
            Radio(t(R.string.style_list), s.notifStyle == "LIST") { vm.updateSettings { it.copy(notifStyle = "LIST") } }
            ToggleRow(t(R.string.persistent), t(R.string.persistent_sub), s.notifOngoing) { on -> vm.updateSettings { it.copy(notifOngoing = on) } }
            ToggleRow(t(R.string.one_tap_grid), t(R.string.one_tap_grid_sub), s.notifSingleClick) { on ->
                vm.updateSettings { it.copy(notifSingleClick = on) }
            }
            ToggleRow(t(R.string.only_active), t(R.string.only_active_sub), s.notifActiveOnly) { on ->
                vm.updateSettings { it.copy(notifActiveOnly = on) }
            }
        }

        // ---------- Widgets y accesos ----------
        Section(t(R.string.widgets_shortcuts))
        Note(t(R.string.widgets_help))
        Row(Modifier.padding(horizontal = 24.dp, vertical = 4.dp)) {
            OutlinedButton(onClick = {
                ctx.startActivity(Intent(ctx, PopupActivity::class.java).putExtra(PopupActivity.EXTRA_MODE, PopupActivity.MODE_QUICK))
            }) { Text(t(R.string.open_quick_menu)) }
        }

        // ---------- Seguridad ----------
        Section(t(R.string.security))
        ToggleRow(t(R.string.lock_app), t(R.string.lock_app_sub), s.protectionEnabled) { on ->
            if (on && Biometrics.effective(null) == "PASSWORD" && s.passwordHash == null) setPassword = true
            else vm.setProtection(on)
        }

        // ---------- Protección de grupos ----------
        Section(t(R.string.group_protection))
        Note(t(R.string.group_protection_text))
        Text(t(R.string.how_to_unlock), modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
        val m = Biometrics.effective(null)
        Radio(t(R.string.method_device), m == "DEVICE") { vm.updateSettings { it.copy(lockMethod = "DEVICE") } }
        Radio(t(R.string.method_fingerprint), m == "BIOMETRIC") { vm.updateSettings { it.copy(lockMethod = "BIOMETRIC") } }
        Radio(t(R.string.method_password), m == "PASSWORD") { vm.updateSettings { it.copy(lockMethod = "PASSWORD") } }
        Text(t(R.string.unlock_duration), modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
        listOf(0 to t(R.string.until_leave), 1 to t(R.string.min_1), 5 to t(R.string.min_5), 15 to t(R.string.min_15)).forEach { (m, l) ->
            Radio(l, s.unlockMinutes == m) { vm.updateSettings { it.copy(unlockMinutes = m) } }
        }
        TextButton(onClick = { setGroupPw = true }, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(if (s.passwordHash == null) t(R.string.create_password) else t(R.string.change_password))
        }

        // ---------- Actualizaciones ----------
        Section(t(R.string.updates_boot))
        ToggleRow(t(R.string.watch_updates), t(R.string.watch_updates_sub), s.monitorUpdates) { on ->
            vm.updateSettings { it.copy(monitorUpdates = on) }
        }
        ToggleRow(t(R.string.auto_refreeze), t(R.string.auto_refreeze_sub), s.autoRequarantine) { on ->
            vm.updateSettings { it.copy(autoRequarantine = on) }
        }
        ToggleRow(t(R.string.refreeze_boot), t(R.string.refreeze_boot_sub), s.refreezeOnBoot) { on ->
            vm.updateSettings { it.copy(refreezeOnBoot = on) }
        }

        // ---------- Versiones nuevas de Q'app ----------
        Section(t(R.string.new_versions))
        ToggleRow(t(R.string.notify_versions), t(R.string.notify_versions_sub), s.checkUpdates) { on ->
            vm.updateSettings { it.copy(checkUpdates = on) }
        }
        val checking by vm.checkingUpdate.collectAsState()
        Note(if (BuildConfig.BETA > 0) t(R.string.installed_beta, BuildConfig.BETA) else t(R.string.dev_version))
        OutlinedButton(onClick = { vm.checkForUpdate(force = true) }, enabled = !checking,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text(if (checking) t(R.string.searching) else t(R.string.check_now))
        }

        // ---------- Avanzado ----------
        Section(t(R.string.advanced))
        ToggleRow(t(R.string.include_services), t(R.string.include_services_sub), s.showServices) { on ->
            if (on) warnServices = true else vm.updateSettings { it.copy(showServices = false) }
        }
        ToggleRow(t(R.string.show_package), t(R.string.show_package_sub), s.showPackageName) { on ->
            vm.updateSettings { it.copy(showPackageName = on) }
        }
        ToggleRow(t(R.string.restart_launcher), t(R.string.restart_launcher_sub), s.forceRestartLauncher) { on ->
            vm.updateSettings { it.copy(forceRestartLauncher = on) }
        }

        // ---------- GestuBernS (si se ocultó de Grupos, queda acá) ----------
        if (s.hideG2bCard) {
            Section(t(R.string.g2b_title))
            G2bCard(onShow = { vm.updateSettings { it.copy(hideG2bCard = false) } },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        // ---------- Acerca de ----------
        Section("Q’app")
        Row(
            Modifier.fillMaxWidth().clickable(onClick = about).heightIn(min = 52.dp).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t(R.string.about))
                Text(t(R.string.version_credits, BuildConfig.VERSION_NAME), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
        }

        // ---------- Apoyo (2026-12-10, mismo texto que FlareBelt beta 117): solo acá, sin avisos ni recordatorios (REGLAS.md, regla 6) ----------
        Section(Apoyo.title("Q’app"))
        Column(Modifier.padding(horizontal = 24.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(Apoyo.text("Q’app"))
            ApoyoButtons()
            Text(Apoyo.where, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = { report = true }, modifier = Modifier.padding(horizontal = 12.dp)) { Text(t(R.string.send_bug_report)) }
        TextButton(onClick = {
            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/bersoage/QarentenApp/issues")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }, modifier = Modifier.padding(horizontal = 12.dp)) { Text(t(R.string.translation_help)) }
    }
    }

    if (langDialog) AlertDialog(
        onDismissRequest = { langDialog = false },
        icon = { androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.ic_language), null, Modifier.size(40.dp)) },
        title = { Text(t(R.string.language)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val cur = app.qarentenapp.Lang.current()
                app.qarentenapp.Lang.CODES.forEachIndexed { i, code ->
                    Radio(if (i == 0) t(R.string.language_system) else app.qarentenapp.Lang.NATIVE[i], code == cur) {
                        langDialog = false
                        if (code != cur) {
                            app.qarentenapp.Lang.set(code)
                            if (android.os.Build.VERSION.SDK_INT < 33) (ctx as? android.app.Activity)?.recreate()
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { langDialog = false }) { Text(t(R.string.cancel)) } },
    )

    if (warnSystem) AlertDialog(
        onDismissRequest = { warnSystem = false },
        title = { Text(t(R.string.system_apps)) },
        text = { Text(t(R.string.system_apps_text)) },
        confirmButton = {
            TextButton(onClick = { warnSystem = false; vm.updateSettings { it.copy(showSystem = true, showSystemWarned = true) } }) { Text(t(R.string.understood_show)) }
        },
        dismissButton = { TextButton(onClick = { warnSystem = false }) { Text(t(R.string.cancel)) } },
    )
    if (warnServices) AlertDialog(
        onDismissRequest = { warnServices = false },
        title = { Text(t(R.string.system_services)) },
        text = { Text(t(R.string.system_services_text)) },
        confirmButton = {
            TextButton(onClick = { warnServices = false; vm.updateSettings { it.copy(showServices = true) } }) { Text(t(R.string.understood_show)) }
        },
        dismissButton = { TextButton(onClick = { warnServices = false }) { Text(t(R.string.cancel)) } },
    )
    if (setGroupPw) SetPasswordDialog(onDismiss = { setGroupPw = false }) { p -> setGroupPw = false; vm.setGroupPassword(p) }
    if (setPassword) SetPasswordDialog(onDismiss = { setPassword = false }) { p -> setPassword = false; vm.setPassword(p) }
    if (report) {
        val text = vm.errorReport()
        AlertDialog(
            onDismissRequest = { report = false },
            title = { Text(t(R.string.bug_report)) },
            text = { Text(t(R.string.bug_report_text)) },
            confirmButton = {
                TextButton(onClick = {
                    report = false
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_SUBJECT, t(R.string.bug_report_subject, BuildConfig.VERSION_NAME))
                        .putExtra(Intent.EXTRA_TEXT, text)
                    runCatching { ctx.startActivity(Intent.createChooser(send, t(R.string.send_report)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }) { Text(t(R.string.share)) }
            },
            dismissButton = { TextButton(onClick = { report = false }) { Text(t(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Section(title: String) {
    HorizontalDivider(Modifier.padding(top = 16.dp))
    Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 4.dp))
}

@Composable
private fun Note(text: String) {
    Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
}

@Composable
private fun Radio(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

@Composable
private fun ToggleRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 24.dp, vertical = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/**
 * El ícono de Q'app en grande, igual al del launcher: fondo + frente del ícono adaptativo.
 * Las capas miden 108 y el launcher muestra el centro (72): por eso se amplían ×1,5 y se recortan.
 */
@Composable
private fun AppIconLarge(size: androidx.compose.ui.unit.Dp = 120.dp) {
    androidx.compose.foundation.layout.Box(
        Modifier.size(size).clip(androidx.compose.foundation.shape.RoundedCornerShape(size * 0.24f)),
        contentAlignment = Alignment.Center,
    ) {
        val layer = Modifier.requiredSize(size * 1.5f)
        androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(app.qarentenapp.R.drawable.ic_launcher_bg), null, layer,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(app.qarentenapp.R.drawable.ic_launcher_foreground), t(R.string.app_icon_desc), layer,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit)
    }
}

/** Isologo completo «QuarentenApp» (de 210 a 240 dp de ancho). */
@Composable
fun BrandFull(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        androidx.compose.ui.res.painterResource(app.qarentenapp.R.drawable.marca_completa), contentDescription = "QuarentenApp",
        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        modifier = modifier.widthIn(max = 240.dp).fillMaxWidth(),
    )
}

/** Acerca de: isologo, versión real, firma y el ícono grande a la derecha. */
@Composable
fun AboutScreen(vm: MainViewModel, back: () -> Unit) {
    val ctx = LocalContext.current
    Column {
        QTopBar(t(R.string.about), onBack = back)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BrandFull(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp))
            Box(Modifier.fillMaxWidth().qCard(RoundedCornerShape(18.dp))) {
                Wave(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.65f).height(64.dp), maxAlpha = 0.24f)
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            t(R.string.version_n, BuildConfig.VERSION_NAME), fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        Text(t(R.string.created_by), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp))
                        Text(t(R.string.made_in), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(12.dp))
                    AppIconLarge(60.dp)
                }
            }
            Text(
                t(R.string.g2b_combo), fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { G2b.openOrGet(ctx) }.padding(vertical = 8.dp),
            )
        }
    }
}
