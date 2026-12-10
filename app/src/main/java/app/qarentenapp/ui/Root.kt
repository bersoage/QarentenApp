package app.qarentenapp.ui

import app.qarentenapp.t

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.qarentenapp.R

@Composable
fun QRoot(vm: MainViewModel) {
    val loaded by vm.loaded.collectAsState()
    val locked by vm.locked.collectAsState()
    val config by vm.config.collectAsState()
    if (!loaded) { Splash(); return }
    if (locked && app.qarentenapp.core.Security.appLocked(config.settings)) {
        if (Biometrics.effective(null) == "PASSWORD") LockScreen(onUnlock = vm::unlock)
        else DeviceLockScreen(onUnlocked = vm::unlockApp)
        return
    }

    AuthGate(vm.auth)
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { vm.messages.collect { snack.showSnackbar(it) } }

    // Aviso antes de congelar apps del sistema
    val confirm by vm.confirm.collectAsState()
    confirm?.let { SystemConfirmDialog(it, onDismiss = { vm.dismissConfirm() }) }

    // Restaurar backup
    val pendingImport by vm.pendingImport.collectAsState()
    pendingImport?.let { imp ->
        AlertDialog(
            onDismissRequest = { vm.cancelImport() },
            title = { Text(t(R.string.restore_backup)) },
            text = {
                Text(t(R.string.restore_text, imp.groups.size, imp.quarantined.size))
            },
            confirmButton = { TextButton(onClick = { vm.confirmImport(true) }) { Text(t(R.string.restore_and_freeze)) } },
            dismissButton = { TextButton(onClick = { vm.confirmImport(false) }) { Text(t(R.string.restore_only)) } },
        )
    }

    // Apps que deberían estar en cuarentena (reseteo, restauración o actualización)
    val requarantine by vm.requarantine.collectAsState()
    if (requarantine.isNotEmpty()) {
        val names = requarantine.take(6).joinToString(", ") { vm.labelOf(it) } + if (requarantine.size > 6) "…" else ""
        AlertDialog(
            onDismissRequest = {},
            title = { Text(t(R.string.restore_quarantine)) },
            text = {
                Text(t(R.string.restore_quarantine_text, names))
            },
            confirmButton = { TextButton(onClick = { vm.confirmRequarantine(true) }) { Text(t(R.string.yes_freeze)) } },
            dismissButton = { TextButton(onClick = { vm.confirmRequarantine(false) }) { Text(t(R.string.no_keep_active)) } },
        )
    }

    // Cartel de bienvenida (solo la primera vez)
    if (!config.settings.welcomeShown) WelcomeDialog(
        onHelp = { vm.markWelcomeShown(); nav.navigate("autogroup") },
        onSelf = { vm.markWelcomeShown() },
    )

    Scaffold(
        modifier = Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.background),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
        snackbarHost = { SnackbarHost(snack) },
    ) { pad ->
      Column(Modifier.padding(pad)) {
        // Aviso de versión nueva
        val upd by vm.updateBanner.collectAsState()
        val step by vm.updateStep.collectAsState()
        upd?.let { n -> UpdateBanner(n, step, vm) }
        NavHost(nav, startDestination = "groups", modifier = Modifier.weight(1f)) {
            composable("groups") {
                GroupsScreen(vm,
                    menu = { nav.navigate(it) },
                    open = { nav.navigate("group/$it") },
                    created = { nav.navigate("group/$it"); nav.navigate("pick/$it") },
                    openApp = { nav.navigate("app/$it") },
                    autoGroup = { nav.navigate("autogroup") })
            }
            composable("apps") {
                Column { QTopBar(t(R.string.all_apps), onBack = { nav.popBackStack() }); AppsScreen(vm, openApp = { nav.navigate("app/$it") }) }
            }
            composable("settings") { SettingsScreen(vm, back = { nav.popBackStack() }, about = { nav.navigate("about") }) }
            composable("about") { AboutScreen(vm, back = { nav.popBackStack() }) }
            composable("group/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                val id = it.arguments?.getString("id") ?: return@composable
                GroupScreen(vm, id, back = { nav.popBackStack() }, pick = { nav.navigate("pick/$id") }, openApp = { p -> nav.navigate("app/$p") })
            }
            composable("pick/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                val id = it.arguments?.getString("id") ?: return@composable
                PickAppsScreen(vm, id, done = { nav.popBackStack() })
            }
            composable("autogroup") { AutoGroupScreen(vm, done = { nav.popBackStack() }) }
            composable("app/{pkg}", arguments = listOf(navArgument("pkg") { type = NavType.StringType })) {
                val pkg = it.arguments?.getString("pkg") ?: return@composable
                AppDetailScreen(vm, pkg, back = { nav.popBackStack() })
            }
        }
      }
    }
}

/** Cartel arriba de todo: hay una beta nueva de Q'app, y se baja e instala desde acá mismo. */
@Composable
private fun UpdateBanner(beta: Int, step: MainViewModel.UpdateStep, vm: MainViewModel) {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    androidx.compose.material3.Surface(color = cs.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                val title = when (step) {
                    is MainViewModel.UpdateStep.Downloading -> if (step.percent >= 0) t(R.string.downloading_beta_pct, beta, step.percent) else t(R.string.downloading_beta, beta)
                    MainViewModel.UpdateStep.Ready -> t(R.string.beta_ready, beta)
                    MainViewModel.UpdateStep.Installing -> t(R.string.installing_beta, beta)
                    MainViewModel.UpdateStep.Failed -> t(R.string.beta_download_failed, beta)
                    MainViewModel.UpdateStep.Idle -> t(R.string.beta_available, beta)
                }
                Text(title, fontWeight = FontWeight.SemiBold, color = cs.onPrimaryContainer, modifier = Modifier.weight(1f))
                when (step) {
                    MainViewModel.UpdateStep.Idle -> {
                        TextButton(onClick = { vm.openUpdateNotes(beta) }) { Text(t(R.string.whats_new)) }
                        TextButton(onClick = { vm.downloadUpdate(beta) }) { Text(t(R.string.update)) }
                    }
                    MainViewModel.UpdateStep.Ready -> TextButton(onClick = { vm.installUpdate(beta) }) { Text(t(R.string.install)) }
                    MainViewModel.UpdateStep.Failed -> {
                        TextButton(onClick = { vm.downloadUpdate(beta) }) { Text(t(R.string.retry)) }
                        TextButton(onClick = { vm.openUpdateInChrome(beta) }) { Text("Chrome") }
                    }
                    else -> Spacer(Modifier.width(12.dp))
                }
                if (step !is MainViewModel.UpdateStep.Downloading && step != MainViewModel.UpdateStep.Installing) {
                    androidx.compose.material3.IconButton(onClick = { vm.dismissUpdate(beta) }) {
                        Icon(Icons.Filled.Close, contentDescription = t(R.string.dismiss_notice), tint = cs.onPrimaryContainer)
                    }
                }
            }
            when (step) {
                is MainViewModel.UpdateStep.Downloading ->
                    if (step.percent >= 0) androidx.compose.material3.LinearProgressIndicator(
                        progress = { step.percent / 100f }, modifier = Modifier.fillMaxWidth())
                    else androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                MainViewModel.UpdateStep.Installing -> androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
                else -> {}
            }
        }
    }
}

private fun NavController.tab(route: String) = navigate(route) {
    popUpTo("groups") { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun Splash() {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().background(cs.background).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        QSymbol(140.dp)
        Spacer(Modifier.height(28.dp))
        BrandFull()
        Spacer(Modifier.height(24.dp))
        Text(
            t(R.string.tagline),
            color = cs.onSurfaceVariant, fontSize = 16.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(36.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), color = cs.primary, strokeWidth = 2.5.dp)
            Spacer(Modifier.width(10.dp))
            Text(t(R.string.loading_apps), color = cs.onSurfaceVariant, fontSize = 13.sp)
        }
        Spacer(Modifier.height(48.dp))
        Text(t(R.string.by_author), color = cs.onSurfaceVariant, fontSize = 12.sp)
    }
}

/** Encabezado con el logo, usado en la pantalla de grupos. */
@Composable
fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Image(painterResource(R.drawable.marca_q), contentDescription = null, modifier = Modifier.height(28.dp))
        Spacer(Modifier.width(8.dp))
        Text(buildBrand(), fontSize = 16.sp)
    }
}

/** Cartel de bienvenida: explica Q'app y ofrece ayuda para armar los grupos. */
@Composable
fun WelcomeDialog(onHelp: () -> Unit, onSelf: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(t(R.string.welcome_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(t(R.string.welcome_1))
                Text(t(R.string.welcome_2), fontWeight = FontWeight.SemiBold)
                Text(t(R.string.welcome_3))
                Text(t(R.string.welcome_4))
                Text(t(R.string.welcome_5), fontWeight = FontWeight.SemiBold)
                Text(t(R.string.welcome_6),
                    fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onHelp) { Text(t(R.string.welcome_yes)) } },
        dismissButton = { TextButton(onClick = onSelf) { Text(t(R.string.welcome_no)) } },
    )
}
