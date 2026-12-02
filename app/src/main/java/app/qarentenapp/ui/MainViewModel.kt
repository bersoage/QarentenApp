package app.qarentenapp.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.qarentenapp.BuildConfig
import app.qarentenapp.core.Freezer
import app.qarentenapp.core.GroupLock
import app.qarentenapp.core.Mode
import app.qarentenapp.core.Repo
import app.qarentenapp.core.Security
import app.qarentenapp.core.Updater
import app.qarentenapp.data.AppDetails
import app.qarentenapp.data.AppSettings
import app.qarentenapp.data.Config
import app.qarentenapp.data.Group
import app.qarentenapp.data.IconCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val ctx get() = getApplication<Application>()
    val icons = IconCache()

    val config = Repo.config
    /** Pedidos de huella o contraseña para grupos protegidos. */
    val auth = AuthState()
    val apps = Repo.apps
    val mode = Repo.mode
    val detecting = Repo.detecting
    val busy = Repo.busy
    val messages = Repo.messages

    private val _loaded = MutableStateFlow(false)
    val loaded = _loaded.asStateFlow()

    /** Bloqueado por contraseña. */
    private val _locked = MutableStateFlow(Security.appLocked(Repo.config.value.settings))
    val locked = _locked.asStateFlow()

    /** Backup recién importado, esperando confirmación. */
    private val _pendingImport = MutableStateFlow<Config?>(null)
    val pendingImport = _pendingImport.asStateFlow()

    /** Apps que deberían estar en cuarentena y están activas (tras reseteo o actualización). */
    private val _requarantine = MutableStateFlow<List<String>>(emptyList())
    val requarantine = _requarantine.asStateFlow()

    /** Permisos por app, cargados al usar el filtro por permisos. */
    private val _perms = MutableStateFlow<Map<String, Set<String>>?>(null)
    val perms = _perms.asStateFlow()

    init {
        // Con memoria de la última lista no hace falta pantalla de carga: se muestra y se actualiza sola
        if (Repo.apps.value.isNotEmpty()) _loaded.value = true
        viewModelScope.launch {
            // La lista no necesita root: se lee al toque.
            Repo.refresh()
            _loaded.value = true
            checkRequarantine()
            // Root o Shizuku se verifican en segundo plano, sin bloquear nada.
            Repo.detectMode()
            Repo.refreezeIfPending()
            prepareUpdateFiles()
            checkForUpdate(force = false)
        }
    }

    fun onResume() {
        // Recién abierta, la lectura inicial ya está en camino: no leer dos veces
        if (!_loaded.value || !Repo.fresh.value) return
        viewModelScope.launch {
            Repo.refresh()
            checkRequarantine()
            if (Repo.mode.value == Mode.NONE) Repo.detectMode()
        }
    }

    // ---------------- Versión nueva ----------------

    /** Beta nueva disponible para mostrar en el cartel (null si no hay o se descartó). */
    val updateBanner = Repo.config.map { c ->
        val n = c.settings.availableBeta
        if (c.settings.checkUpdates && n > BuildConfig.BETA && BuildConfig.BETA > 0 && n != c.settings.dismissedBeta) n else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _checkingUpdate = MutableStateFlow(false)
    val checkingUpdate = _checkingUpdate.asStateFlow()

    /** Consulta GitHub. Automático: como mucho una vez por día. [force]: botón «Buscar ahora». */
    fun checkForUpdate(force: Boolean) {
        val s = Repo.config.value.settings
        val now = System.currentTimeMillis()
        if (!force && (!s.checkUpdates || now - s.lastUpdateCheck < Updater.INTERVAL_MS)) return
        if (_checkingUpdate.value) return
        _checkingUpdate.value = true
        viewModelScope.launch {
            val latest = Updater.latestBeta()
            _checkingUpdate.value = false
            if (latest == null) { if (force) Repo.say("No se pudo consultar. Revisá la conexión."); return@launch }
            Repo.update(backup = false) {
                it.copy(settings = it.settings.copy(lastUpdateCheck = now, availableBeta = latest,
                    // «Buscar ahora» vuelve a mostrar un aviso descartado
                    dismissedBeta = if (force) 0 else it.settings.dismissedBeta))
            }
            if (force) Repo.say(if (latest > BuildConfig.BETA) "Hay una versión nueva: beta $latest" else "Ya tenés la última versión (beta ${BuildConfig.BETA})")
        }
    }

    fun dismissUpdate(beta: Int) = Repo.update(backup = false) { it.copy(settings = it.settings.copy(dismissedBeta = beta)) }

    fun openUpdateNotes(beta: Int) = Updater.openInChrome(ctx, Updater.releaseUrl(beta))
    /** Plan B si la descarga dentro de la app falla. */
    fun openUpdateInChrome(beta: Int) = Updater.openInChrome(ctx, Updater.apkUrl(beta))

    /** En qué paso está la actualización dentro de la app. */
    sealed interface UpdateStep {
        data object Idle : UpdateStep
        data class Downloading(val percent: Int) : UpdateStep
        data object Ready : UpdateStep
        data object Installing : UpdateStep
        data object Failed : UpdateStep
    }

    private val _updateStep = MutableStateFlow<UpdateStep>(UpdateStep.Idle)
    val updateStep = _updateStep.asStateFlow()

    /** Borra APK viejos y, si la beta nueva ya estaba bajada, la deja lista para instalar. */
    private fun prepareUpdateFiles() = viewModelScope.launch {
        val n = Repo.config.value.settings.availableBeta
        val ready = withContext(Dispatchers.IO) {
            Updater.cleanup(ctx)
            n > BuildConfig.BETA && Updater.apkFile(ctx, n).exists()
        }
        if (ready && _updateStep.value == UpdateStep.Idle) _updateStep.value = UpdateStep.Ready
    }

    fun downloadUpdate(beta: Int) {
        if (_updateStep.value is UpdateStep.Downloading || _updateStep.value == UpdateStep.Installing) return
        _updateStep.value = UpdateStep.Downloading(0)
        viewModelScope.launch {
            val f = Updater.download(ctx, beta) { p -> _updateStep.value = UpdateStep.Downloading(p) }
            _updateStep.value = if (f != null) UpdateStep.Ready else UpdateStep.Failed
            // Bajada: se instala directo (con root o Shizuku, sin preguntar; si no, con el instalador)
            if (f != null) installUpdate(beta)
        }
    }

    fun installUpdate(beta: Int) {
        if (_updateStep.value == UpdateStep.Installing) return
        val f = Updater.apkFile(ctx, beta)
        if (!f.exists()) { _updateStep.value = UpdateStep.Idle; downloadUpdate(beta); return }
        _updateStep.value = UpdateStep.Installing
        viewModelScope.launch {
            // Con root o Shizuku: sin el instalador. Si sale bien, Android cierra Q'App y la reemplaza.
            val m = Repo.ensureMode()
            if (m != Mode.NONE && Updater.installSilently(m, f)) return@launch
            _updateStep.value = UpdateStep.Ready
            if (!Updater.canInstall(ctx)) {
                Repo.say("Permití que Q'App instale apps y tocá «Instalar» de nuevo")
                Updater.openInstallPermission(ctx)
                return@launch
            }
            if (!Updater.openInstaller(ctx, f)) Repo.say("No se pudo abrir el instalador")
        }
    }

    fun onStop() {
        if (Security.appLocked(Repo.config.value.settings)) _locked.value = true
    }

    private fun checkRequarantine() {
        val c = Repo.requarantineCandidates()
        if (c.isNotEmpty() && Repo.config.value.settings.autoRequarantine) {
            viewModelScope.launch { Repo.setFrozen(c, true, silent = true) }
            _requarantine.value = emptyList()
        } else _requarantine.value = c
    }

    fun confirmRequarantine(yes: Boolean) {
        val list = _requarantine.value
        _requarantine.value = emptyList()
        if (yes) viewModelScope.launch { Repo.setFrozen(list, true) }
        else Repo.update(backup = true) { it.copy(quarantined = it.quarantined - list.toSet()) }
    }

    fun labelOf(pkg: String) = Repo.labelOf(pkg)

    fun redetect() = viewModelScope.launch { Repo.detectMode(); Repo.refreezeIfPending() }
    fun requestShizuku() = Freezer.requestShizukuPermission()
    fun refreshAsync() = viewModelScope.launch { Repo.refresh() }

    // ---------------- Íconos ----------------

    fun icon(pkg: String): ImageBitmap? = if (icons.has(pkg)) icons.get(pkg) else null

    suspend fun loadIcon(pkg: String): ImageBitmap? = withContext(Dispatchers.IO) {
        if (!icons.has(pkg)) icons.put(pkg, Repo.source.loadIconBitmap(pkg)?.asImageBitmap())
        icons.get(pkg)
    }

    // ---------------- Congelar ----------------

    /** Confirmación pendiente para congelar apps del sistema. */
    private val _confirm = MutableStateFlow<SystemConfirm?>(null)
    val confirm = _confirm.asStateFlow()
    fun dismissConfirm() { _confirm.value = null }

    /** Congela o activa; si hay apps del sistema, pide confirmación antes. */
    private fun guarded(pkgs: List<String>, frozen: Boolean) {
        val run = { viewModelScope.launch { Repo.setFrozen(pkgs, frozen) }; Unit }
        val sys = Repo.systemToConfirm(pkgs, frozen)
        if (sys.isEmpty()) run() else _confirm.value = SystemConfirm(pkgs, sys, run)
    }

    /**
     * [fromGroup]: grupo desde cuya pantalla se toca la app. Ahí manda solo ese grupo (ya te autenticaste al entrar);
     * desde cualquier otro lado se pide autenticación si la app está en un grupo protegido bloqueado.
     */
    fun toggle(pkg: String, fromGroup: String? = null) {
        val e = Repo.appMap()[pkg] ?: return
        val go = { guarded(listOf(pkg), !e.frozen) }
        if (fromGroup == null && GroupLock.needsForApps(listOf(pkg))) auth.ask("Desbloquear ${Repo.labelOf(pkg)}", GroupLock.methodForApps(listOf(pkg))) { go() } else go()
    }
    fun setFrozen(pkgs: List<String>, frozen: Boolean) {
        if (GroupLock.needsForApps(pkgs)) auth.ask("Desbloquear apps protegidas", GroupLock.methodForApps(pkgs)) { guarded(pkgs, frozen) } else guarded(pkgs, frozen)
    }
    fun setGroupFrozen(g: Group, frozen: Boolean) {
        val cur = Repo.config.value.groups.firstOrNull { it.id == g.id } ?: g
        if (GroupLock.needsForGroup(cur)) auth.ask("Desbloquear «${cur.name}»", GroupLock.methodOf(cur)) { GroupLock.grant(cur.id); guarded(cur.packages, frozen) }
        else guarded(cur.packages, frozen)
    }
    fun launch(pkg: String) = viewModelScope.launch { Repo.launch(pkg) }
    fun openStore(pkg: String) = Repo.openStore(pkg)

    fun details(pkg: String): AppDetails? = Repo.source.details(pkg)

    fun loadPermissions() {
        if (_perms.value != null) return
        viewModelScope.launch {
            _perms.value = withContext(Dispatchers.IO) { Repo.source.permissionsOf(Repo.apps.value.map { it.pkg }) }
        }
    }

    // ---------------- Favoritos ----------------

    fun toggleFavorite(pkg: String) = Repo.update { c ->
        c.copy(favorites = if (pkg in c.favorites) c.favorites - pkg else c.favorites + pkg)
    }

    fun setFavorites(list: List<String>) = Repo.update { it.copy(favorites = list.distinct()) }

    // ---------------- Grupos ----------------

    fun createGroup(name: String, icon: String, color: Int, lockMode: Int = 0, lockMethod: String = ""): String {
        val g = Group(id = UUID.randomUUID().toString(), name = name.trim(), icon = icon, color = color, lockMode = lockMode, lockMethod = lockMethod)
        Repo.update { it.copy(groups = it.groups + g) }
        return g.id
    }

    fun updateGroup(id: String, name: String, icon: String, color: Int, lockMode: Int = 0, lockMethod: String = "") =
        editGroup(id) { it.copy(name = name.trim(), icon = icon, color = color, lockMode = lockMode, lockMethod = lockMethod) }

    fun setGroupApps(id: String, pkgs: List<String>) = editGroup(id) { it.copy(packages = pkgs.distinct()) }
    fun addToGroup(id: String, pkg: String) = editGroup(id) { it.copy(packages = (it.packages + pkg).distinct()) }
    fun removeFromGroup(id: String, pkg: String) = editGroup(id) { it.copy(packages = it.packages - pkg) }

    /** Quita las apps pendientes (no instaladas). Con [groupId] null, de todos los grupos. */
    fun removePending(groupId: String?) {
        val installed = Repo.appMap().keys
        Repo.update { c ->
            c.copy(groups = c.groups.map { g ->
                if (groupId == null || g.id == groupId) g.copy(packages = g.packages.filter { it in installed }) else g
            })
        }
    }

    fun deleteGroup(id: String) = Repo.update { c -> c.copy(groups = c.groups.filterNot { it.id == id }) }

    fun moveGroup(id: String, delta: Int) = Repo.update { c ->
        val list = c.groups.toMutableList()
        val i = list.indexOfFirst { it.id == id }
        val j = i + delta
        if (i < 0 || j !in list.indices) c else { val g = list.removeAt(i); list.add(j, g); c.copy(groups = list) }
    }

    private fun editGroup(id: String, f: (Group) -> Group) =
        Repo.update { c -> c.copy(groups = c.groups.map { if (it.id == id) f(it) else it }) }

    /** Crea los grupos propuestos; si ya existe uno con el mismo nombre, suma las apps ahí. */
    fun applyAutoGroups(list: List<app.qarentenapp.core.Proposal>) {
        Repo.update { c ->
            val groups = c.groups.toMutableList()
            list.forEach { p ->
                val i = groups.indexOfFirst { it.name.equals(p.name, ignoreCase = true) }
                if (i >= 0) groups[i] = groups[i].copy(packages = (groups[i].packages + p.packages).distinct())
                else groups += Group(id = UUID.randomUUID().toString(), name = p.name, icon = p.icon, color = p.color, packages = p.packages)
            }
            c.copy(groups = groups)
        }
        Repo.say(if (list.size == 1) "Listo: 1 grupo armado" else "Listo: ${list.size} grupos armados")
    }

    fun markWelcomeShown() = updateSettings { it.copy(welcomeShown = true) }

    // ---------------- Ajustes ----------------

    fun updateSettings(f: (AppSettings) -> AppSettings) {
        val prev = Repo.config.value.settings.modePref
        Repo.update { it.copy(settings = f(it.settings)) }
        if (Repo.config.value.settings.modePref != prev) redetect()
    }

    // ---------------- Contraseña ----------------

    fun unlock(password: String): Boolean {
        val s = Repo.config.value.settings
        val ok = Security.check(password, s.passwordSalt, s.passwordHash)
        if (ok) _locked.value = false
        return ok
    }

    fun setPassword(password: String) {
        val salt = Security.newSalt()
        updateSettings { it.copy(passwordSalt = salt, passwordHash = Security.hash(password, salt), protectionEnabled = true) }
        Repo.say("Contraseña guardada")
    }

    /** Apaga el bloqueo de la app; la contraseña queda guardada porque los grupos protegidos también la usan. */
    fun disableProtection() = updateSettings { it.copy(protectionEnabled = false) }

    /** Contraseña solo para los grupos protegidos (no bloquea la app entera). */
    fun setGroupPassword(password: String) {
        val salt = Security.newSalt()
        updateSettings { it.copy(passwordSalt = salt, passwordHash = Security.hash(password, salt)) }
        Repo.say("Contraseña guardada")
    }

    /** Bloquear la app al abrirla (con el método general). */
    fun setProtection(on: Boolean) = updateSettings { it.copy(protectionEnabled = on) }

    /** La app se desbloqueó con huella o bloqueo del celular. */
    fun unlockApp() { _locked.value = false }

    fun hasPassword() = Repo.config.value.settings.passwordHash != null

    // ---------------- Backup ----------------

    fun exportBackup(uri: Uri) = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val ok = withContext(Dispatchers.IO) { Repo.store.exportTo(uri, Repo.store.toBackupText(Repo.config.value, now)) }
        if (ok) { Repo.markBackup(now); Repo.say("Backup guardado") } else Repo.say("No se pudo guardar el backup")
    }

    fun importBackup(uri: Uri) = viewModelScope.launch {
        val c = withContext(Dispatchers.IO) { Repo.store.importFrom(uri) }
        if (c == null) Repo.say("Ese archivo no es un backup de QarentenApp") else _pendingImport.value = c
    }

    fun confirmImport(refreeze: Boolean) {
        val imported = _pendingImport.value ?: return
        _pendingImport.value = null
        val current = Repo.config.value
        val next = imported.copy(
            active = emptySet(),
            recent = emptyList(),
            widgets = current.widgets,
            settings = imported.settings.copy(
                autoBackupTree = current.settings.autoBackupTree,
                lastBackupAt = current.settings.lastBackupAt,
                // la contraseña no viaja en el backup
                protectionEnabled = current.settings.protectionEnabled,
                passwordHash = current.settings.passwordHash,
                passwordSalt = current.settings.passwordSalt,
            ),
        )
        Repo.commit(next)
        viewModelScope.launch {
            Repo.detectMode()
            if (refreeze) Repo.setFrozen(next.quarantined, true, silent = true)
            val pending = next.groups.flatMap { it.packages }.distinct().count { it !in Repo.appMap() }
            Repo.say(if (pending > 0) "Backup restaurado · $pending apps pendientes de instalar" else "Backup restaurado")
        }
    }

    fun cancelImport() { _pendingImport.value = null }

    fun setAutoBackupTree(uri: Uri?) {
        if (uri != null) runCatching {
            ctx.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }
        updateSettings { it.copy(autoBackupTree = uri?.toString()) }
    }

    // ---------------- Reporte de error ----------------

    fun errorReport(): String {
        val s = Repo.config.value
        val lines = synchronized(Repo.log) { Repo.log.toList() }
        return buildString {
            appendLine("QarentenApp ${app.qarentenapp.BuildConfig.VERSION_NAME}")
            appendLine("Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
            appendLine("Equipo: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
            appendLine("Modo: ${Repo.mode.value} (preferencia ${s.settings.modePref})")
            appendLine("Grupos: ${s.groups.size} · En cuarentena: ${s.quarantined.size} · Activas: ${s.active.size}")
            appendLine()
            appendLine("Últimos comandos:")
            lines.forEach { appendLine(it) }
        }
    }
}
