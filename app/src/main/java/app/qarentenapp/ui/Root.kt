package app.qarentenapp.ui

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
            title = { Text("Restaurar backup") },
            text = {
                Text("Se van a reemplazar tus grupos, favoritas y ajustes por los del backup (${imp.groups.size} grupos).\n\n¿Querés además volver a congelar las ${imp.quarantined.size} apps que tenías en cuarentena?")
            },
            confirmButton = { TextButton(onClick = { vm.confirmImport(true) }) { Text("Restaurar y congelar") } },
            dismissButton = { TextButton(onClick = { vm.confirmImport(false) }) { Text("Solo restaurar") } },
        )
    }

    // Apps que deberían estar en cuarentena (reseteo, restauración o actualización)
    val requarantine by vm.requarantine.collectAsState()
    if (requarantine.isNotEmpty()) {
        val names = requarantine.take(6).joinToString(", ") { vm.labelOf(it) } + if (requarantine.size > 6) "…" else ""
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Restaurar cuarentena") },
            text = {
                Text("Estas apps estaban en cuarentena y ahora están activas (por un reseteo del sistema o una actualización):\n\n$names\n\n¿Las volvés a poner en cuarentena?")
            },
            confirmButton = { TextButton(onClick = { vm.confirmRequarantine(true) }) { Text("Sí, congelar") } },
            dismissButton = { TextButton(onClick = { vm.confirmRequarantine(false) }) { Text("No, dejarlas activas") } },
        )
    }

    // Cartel de bienvenida (solo la primera vez)
    if (!config.settings.welcomeShown) WelcomeDialog(
        onHelp = { vm.markWelcomeShown(); nav.navigate("autogroup") },
        onSelf = { vm.markWelcomeShown() },
    )

    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "groups"
    val tabs = listOf("groups", "apps", "settings")

    Scaffold(
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            if (route in tabs) NavigationBar {
                NavigationBarItem(route == "groups", { nav.tab("groups") }, { Icon(Icons.Outlined.GridView, null) }, label = { Text("Grupos") })
                NavigationBarItem(route == "apps", { nav.tab("apps") }, { Icon(Icons.AutoMirrored.Outlined.List, null) }, label = { Text("Todas las apps") })
                NavigationBarItem(route == "settings", { nav.tab("settings") }, { Icon(Icons.Outlined.Settings, null) }, label = { Text("Ajustes") })
            }
        },
    ) { pad ->
      Column(Modifier.padding(pad)) {
        // Aviso de versión nueva
        val upd by vm.updateBanner.collectAsState()
        upd?.let { n -> UpdateBanner(n, onNotes = { vm.openUpdateNotes(n) }, onDownload = { vm.openUpdateDownload(n) }, onDismiss = { vm.dismissUpdate(n) }) }
        NavHost(nav, startDestination = "groups", modifier = Modifier.weight(1f)) {
            composable("groups") {
                GroupsScreen(vm,
                    open = { nav.navigate("group/$it") },
                    created = { nav.navigate("group/$it"); nav.navigate("pick/$it") },
                    openApp = { nav.navigate("app/$it") },
                    autoGroup = { nav.navigate("autogroup") })
            }
            composable("apps") { AppsScreen(vm, openApp = { nav.navigate("app/$it") }) }
            composable("settings") { SettingsScreen(vm) }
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

/** Cartel arriba de todo: hay una beta nueva de Q'App. */
@Composable
private fun UpdateBanner(beta: Int, onNotes: () -> Unit, onDownload: () -> Unit, onDismiss: () -> Unit) {
    androidx.compose.material3.Surface(
        color = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("❄️ Hay beta $beta", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
            TextButton(onClick = onNotes) { Text("Novedades") }
            TextButton(onClick = onDownload) { Text("Descargar") }
            androidx.compose.material3.IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar aviso",
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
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
    Column(
        Modifier.fillMaxSize().background(Navy).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(R.drawable.logo_candado), contentDescription = null, modifier = Modifier.height(220.dp))
        Spacer(Modifier.height(32.dp))
        Image(
            painterResource(R.drawable.logo_texto), contentDescription = "QarentenApp",
            modifier = Modifier.width(300.dp),
        )
        Spacer(Modifier.height(28.dp))
        Text(
            "Congelá lo que no usás.\nActivalo cuando lo necesitás.",
            color = Color(0xFFBFD3F2), fontSize = 16.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(18.dp), color = Ice, strokeWidth = 2.5.dp)
            Spacer(Modifier.width(10.dp))
            Text("Cargando tus apps…", color = Color(0xFFBFD3F2), fontSize = 13.sp)
        }
        Spacer(Modifier.height(48.dp))
        Text("por Bernardo Soage", color = Color(0xFF7F95C2), fontSize = 12.sp)
    }
}

/** Encabezado con el logo, usado en la pantalla de grupos. */
@Composable
fun BrandMark() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Image(painterResource(R.drawable.logo_candado), contentDescription = null, modifier = Modifier.height(28.dp))
        Spacer(Modifier.width(8.dp))
        Text(buildBrand(), fontSize = 16.sp)
    }
}

/** Cartel de bienvenida: explica Q'App y ofrece ayuda para armar los grupos. */
@Composable
fun WelcomeDialog(onHelp: () -> Unit, onSelf: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("¡Bienvenido a Q'App! ❄️") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Congelá las apps que no usás todo el tiempo. Una app congelada no consume batería ni datos, no te manda notificaciones y desaparece del cajón de aplicaciones hasta que la necesites.")
                Text("Podés hacerlo de dos formas:", fontWeight = FontWeight.SemiBold)
                Text("• App por app: congelás y descongelás cada una cuando quieras.")
                Text("• Por grupos: armás grupos a tu gusto (Bancos, Juegos, Trabajo…) y congelás o activás todo el grupo de un toque, desde la app, un widget o un acceso directo.")
                Text("¿Querés que te ayudemos a armar tus grupos?", fontWeight = FontWeight.SemiBold)
                Text("Revisamos tus apps y te proponemos grupos por rubro. Vos elegís qué aceptar y no se congela nada sin tu permiso.",
                    fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onHelp) { Text("✨ Sí, ayudame") } },
        dismissButton = { TextButton(onClick = onSelf) { Text("Prefiero armarlos yo") } },
    )
}
