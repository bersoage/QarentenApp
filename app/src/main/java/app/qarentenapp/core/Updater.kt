package app.qarentenapp.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import app.qarentenapp.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Aviso de versión nueva: pregunta a GitHub cuál es la última beta publicada.
 * Solo lee la página pública de Releases; no manda ningún dato.
 */
object Updater {

    private const val REPO = "bersoage/QarentenApp"
    const val INTERVAL_MS = 24L * 60 * 60 * 1000

    fun apkUrl(beta: Int) = "https://github.com/$REPO/releases/download/beta-$beta/QarentenApp-beta-$beta.apk"
    fun releaseUrl(beta: Int) = "https://github.com/$REPO/releases/tag/beta-$beta"

    /** Número de la última beta publicada, o null si no se pudo consultar. */
    suspend fun latestBeta(): Int? = withContext(Dispatchers.IO) {
        runCatching {
            val c = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
            try {
                c.connectTimeout = 10_000
                c.readTimeout = 10_000
                c.setRequestProperty("Accept", "application/vnd.github+json")
                c.setRequestProperty("User-Agent", "QuarentenApp")
                if (c.responseCode != 200) return@runCatching null
                val text = c.inputStream.bufferedReader().use { it.readText() }
                val tag = Json.parseToJsonElement(text).jsonObject["tag_name"]?.jsonPrimitive?.content ?: return@runCatching null
                tag.removePrefix("beta-").toIntOrNull()
            } finally {
                c.disconnect()
            }
        }.getOrNull()
    }

    /** Abre el link en Chrome (el navegador de algunas apps no instala APK); si no está, en el navegador que haya. */
    fun openInChrome(ctx: Context, url: String) {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(Intent(i).setPackage("com.android.chrome"))
        } catch (e: ActivityNotFoundException) {
            runCatching { ctx.startActivity(i) }
        }
    }

    // ---------------- Descarga e instalación dentro de la app ----------------

    private fun dir(ctx: Context) = File(ctx.cacheDir, "updates").apply { mkdirs() }
    fun apkFile(ctx: Context, beta: Int) = File(dir(ctx), "QarentenApp-beta-$beta.apk")

    /** Borra los APK ya instalados (o viejos). */
    fun cleanup(ctx: Context) {
        dir(ctx).listFiles()?.forEach { f ->
            val n = f.name.removePrefix("QarentenApp-beta-").removeSuffix(".apk").toIntOrNull()
            if (n == null || n <= BuildConfig.BETA || f.name.endsWith(".part")) f.delete()
        }
    }

    /**
     * Baja el APK de la beta [beta]. [progress] recibe 0..100 (o -1 si no se sabe el tamaño).
     * Devuelve el archivo, o null si falló.
     */
    suspend fun download(ctx: Context, beta: Int, progress: (Int) -> Unit): File? = withContext(Dispatchers.IO) {
        val out = apkFile(ctx, beta)
        val part = File(out.path + ".part")
        runCatching {
            // GitHub redirige (https → https) al servidor de archivos: HttpURLConnection lo sigue solo
            val c = URL(apkUrl(beta)).openConnection() as HttpURLConnection
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.instanceFollowRedirects = true
            c.setRequestProperty("User-Agent", "QuarentenApp")
            try {
                if (c.responseCode != 200) return@runCatching null
                val total = c.contentLengthLong
                var done = 0L
                var last = -2
                c.inputStream.use { inp ->
                    part.outputStream().use { o ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val n = inp.read(buf)
                            if (n < 0) break
                            o.write(buf, 0, n)
                            done += n
                            val pct = if (total > 0) (done * 100 / total).toInt() else -1
                            if (pct != last) { last = pct; progress(pct) }
                        }
                    }
                }
                if (total > 0 && done != total) return@runCatching null
                out.delete()
                if (!part.renameTo(out)) return@runCatching null
                out
            } finally {
                c.disconnect()
            }
        }.getOrNull().also { if (it == null) part.delete() }
    }

    /**
     * Instala sin preguntar con root o Shizuku (`pm install -r`, el APK entra por la entrada estándar).
     * Si sale bien, Android cierra Q'app y la reemplaza. Devuelve false si no se pudo.
     */
    suspend fun installSilently(mode: Mode, apk: File): Boolean {
        if (mode == Mode.NONE) return false
        val r = Freezer.runWithInput(mode, "pm install -r -S ${apk.length()}", apk)
        return r.ok && r.output.contains("Success")
    }

    /** ¿Android ya deja que Q'app instale apps? (permiso «instalar apps desconocidas»). */
    fun canInstall(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || ctx.packageManager.canRequestPackageInstalls()

    /** Abre el ajuste de Android para permitir que Q'app instale apps. */
    fun openInstallPermission(ctx: Context) {
        runCatching {
            ctx.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    /** Abre el instalador de Android con el APK bajado. */
    fun openInstaller(ctx: Context, apk: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.updates", apk)
        @Suppress("DEPRECATION")
        val i = Intent(Intent.ACTION_INSTALL_PACKAGE)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        true
    }.getOrDefault(false)
}
