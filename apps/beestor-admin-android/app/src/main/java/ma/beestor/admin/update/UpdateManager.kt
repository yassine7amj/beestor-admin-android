package ma.beestor.admin.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ma.beestor.admin.BuildConfig
import ma.beestor.admin.core.AppConfig
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Built-in updater. Two channels work together:
 *
 *  1. Instant channel — the owner edits `advanced/main` on the website and the
 *     app reacts live (announcement banner + minimum supported version). No
 *     rebuild, no reinstall.
 *  2. APK channel — update.json (published next to the APK by CI) announces a
 *     newer versionCode; the app downloads the APK and hands it to the system
 *     package installer, honouring mandatory vs. optional releases.
 *
 * The APK is written to cacheDir/updates and shared through the FileProvider
 * declared in the manifest.
 */
class UpdateManager(private val app: Context) {

    private val currentCode: Int get() = BuildConfig.VERSION_CODE

    /** Reads update.json. Returns null when offline/unchanged/the manifest is missing. */
    suspend fun fetch(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(AppConfig.UPDATE_MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val o = JSONObject(body)
                val code = o.optInt("versionCode", 0)
                if (code <= currentCode) return@runCatching null
                UpdateInfo(
                    versionCode = code,
                    versionName = o.optString("versionName", ""),
                    url = o.optString("url", ""),
                    notes = o.optString("notes", ""),
                    mandatory = o.optBoolean("mandatory", false),
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    /** Downloads the APK to the private cache and returns the file. */
    suspend fun download(info: UpdateInfo, onProgress: (Int) -> Unit): File = withContext(Dispatchers.IO) {
        require(info.hasUrl) { "no url" }
        val dir = File(app.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "beestor-${info.versionCode}.apk")
        val conn = (URL(info.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 30000
            instanceFollowRedirects = true
        }
        try {
            val total = conn.contentLength
            conn.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    var read: Int
                    var sum = 0L
                    while (input.read(buf).also { read = it } > 0) {
                        output.write(buf, 0, read)
                        sum += read
                        if (total > 0) onProgress((sum * 100 / total).toInt().coerceIn(0, 100))
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        onProgress(100)
        target
    }

    /** Launches the system installer for the downloaded APK. */
    fun install(apk: File) {
        val uri: Uri = FileProvider.getUriForFile(app, "${BuildConfig.APPLICATION_ID}.fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        app.startActivity(intent)
    }

    /** True when the OS still needs the user to allow installing unknown apps. */
    fun canInstall(): Boolean =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            app.packageManager.canRequestPackageInstalls()
        } else true

    /** Opens the "install unknown apps" settings page for this app. */
    fun openInstallSettings() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            runCatching {
                app.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .setData(Uri.parse("package:${BuildConfig.APPLICATION_ID}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }
}
