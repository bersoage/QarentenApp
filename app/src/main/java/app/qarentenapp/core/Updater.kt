package app.qarentenapp.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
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
                c.setRequestProperty("User-Agent", "QarentenApp")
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
}
