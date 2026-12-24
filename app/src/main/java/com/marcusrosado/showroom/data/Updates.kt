package com.marcusrosado.showroom.data

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.FileProvider
import androidx.core.content.edit
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** A version on GitHub. [notes] is the HTML GitHub makes of the release text. */
data class Release(val version: String, val notes: String, val page: String, val apk: String) {
    companion object {
        /** Reads GitHub's answer. Null when the release has no APK to install. */
        fun parse(json: String): Release? {
            val o = JSONObject(json)
            val assets = o.getJSONArray("assets")
            val apk = (0 until assets.length()).map(assets::getJSONObject)
                .firstOrNull { it.getString("name").endsWith(".apk") } ?: return null
            return Release(
                version = o.getString("tag_name"),
                notes = o.optString("body_html"),
                page = o.getString("html_url"),
                apk = apk.getString("browser_download_url"),
            )
        }
    }
}

/** Whether version [candidate] comes after [current]. Reads names such as v1.2.0. */
fun isNewer(candidate: String, current: String): Boolean {
    fun parts(s: String) = Regex("""\d+(\.\d+)*""").find(s)?.value.orEmpty().split('.').map { it.toIntOrNull() ?: 0 }
    val a = parts(candidate)
    val b = parts(current)
    for (i in 0 until maxOf(a.size, b.size)) {
        val order = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
        if (order != 0) return order > 0
    }
    return false
}

enum class Stage { Available, Downloading, Downloaded, Failed }

/** The newer version on offer and how far its download is. */
data class Offer(val release: Release, val stage: Stage = Stage.Available, val percent: Int = 0)

/**
 * Finds a newer version among the app's GitHub releases, downloads it and hands it to Android's
 * installer. It works the way Mihon's does: a look when the app opens and once a day while it stays
 * open, a page for what it finds, and silence about a version that was skipped.
 */
class Updates(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val memory = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val file = File(context.cacheDir, "update/showroom.apk")
    private var download: Job? = null
    private var lastLook: Long? = null

    /** The version [file] holds, once all of it is there. */
    private var ready: String? = null

    val version: String = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    private val _offer = MutableStateFlow<Offer?>(null)

    /** What the update page shows. Null while there is no such page. */
    val offer: StateFlow<Offer?> = _offer.asStateFlow()

    /** Asks GitHub. True when there is a newer version, which is then on [offer]. Throws when it cannot ask. */
    suspend fun check(): Boolean {
        val release = latest()?.takeIf { isNewer(it.version, version) } ?: return false
        show(release)
        return true
    }

    /** Looks now and then for as long as the app is on screen. */
    suspend fun keepLooking() {
        while (true) {
            lastLook?.let { delay(it + 1.days.inWholeMilliseconds - SystemClock.elapsedRealtime()) }
            try {
                val release = latest()
                lastLook = SystemClock.elapsedRealtime()
                if (release != null && isNewer(release.version, version) && release.version != memory.getString(Skipped, null)) show(release)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Nobody asked, so nobody is told. Coming back to the app tries again at once.
                delay(15.minutes)
            }
        }
    }

    private fun show(release: Release) {
        // A page that is already open keeps its download.
        if (_offer.value?.release?.version == release.version) return
        download?.cancel()
        _offer.value = if (ready == release.version && file.exists()) Offer(release, Stage.Downloaded, 100) else Offer(release)
    }

    fun download() {
        val release = _offer.value?.release ?: return
        val before = download
        if (before?.isActive == true) return
        ready = null
        _offer.value = Offer(release, Stage.Downloading)
        download = scope.launch(Dispatchers.IO) {
            // One that was called off may still be letting go of the file.
            before?.join()
            fun tell(change: (Offer) -> Offer) = _offer.update { if (isActive && it?.release == release) change(it) else it }
            try {
                fetch(release.apk) { percent -> tell { it.copy(percent = percent) } }
                ready = release.version
                tell { it.copy(stage = Stage.Downloaded, percent = 100) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                file.delete()
                tell { it.copy(stage = Stage.Failed) }
            }
        }
    }

    /** Android asks for the permission to install, if it needs to, and then about the update itself. */
    fun install() {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
    }

    fun notNow() {
        download?.cancel()
        _offer.value = null
    }

    fun skip() {
        _offer.value?.let { memory.edit { putString(Skipped, it.release.version) } }
        notNow()
    }

    private suspend fun latest(): Release? = withContext(Dispatchers.IO) {
        open(Latest, "application/vnd.github.html+json").use { Release.parse(it.inputStream.bufferedReader().readText()) }
    }

    private suspend fun fetch(url: String, onPercent: (Int) -> Unit) = withContext(Dispatchers.IO) {
        open(url, "*/*").use { c ->
            file.parentFile?.mkdirs()
            val total = c.contentLengthLong
            var done = 0L
            var shown = 0
            file.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    ensureActive()
                    val n = c.inputStream.read(buffer)
                    if (n < 0) break
                    out.write(buffer, 0, n)
                    done += n
                    val percent = if (total > 0) (100 * done / total).toInt() else 0
                    if (percent > shown) {
                        shown = percent
                        onPercent(percent)
                    }
                }
            }
            if (total > 0 && done != total) throw IOException("Download ended early")
        }
    }

    private fun open(url: String, accept: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000
        c.readTimeout = 30_000
        c.useCaches = false
        c.setRequestProperty("Accept", accept)
        // Android's own would name the phone.
        c.setRequestProperty("User-Agent", "Showroom")
        if (c.responseCode !in 200..299) {
            val code = c.responseCode
            c.disconnect()
            throw IOException("HTTP error $code")
        }
        return c
    }

    private inline fun <T> HttpURLConnection.use(block: (HttpURLConnection) -> T): T = try { block(this) } finally { disconnect() }

    companion object {
        const val Repo = "https://github.com/marcusbandit/showroom"
        private const val Latest = "https://api.github.com/repos/marcusbandit/showroom/releases/latest"
        private const val Skipped = "skipped"
    }
}
