package com.pranika

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

data class AppUpdateRelease(
    val versionName: String,
    val downloadUrl: String,
    val releaseNotes: String
)

object AppUpdateManager {
    private const val RELEASE_API = "https://api.github.com/repos/rath0darya/fundniti/releases/latest"
    private const val WORK_NAME = "pranithya-daily-update-check"
    private const val CHANNEL_ID = "pranithya_app_updates"
    private const val TRUSTED_CERT_SHA256 = "EC7587726B3CB85D596D065192626442F0C55800868EEEB39EAB58F11FAA8B93"

    fun configureAutomaticChecks(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<AppUpdateWorker>(24, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun findUpdate(context: Context): AppUpdateRelease? {
        val connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "PRANITHYA-Android")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            if (connection.responseCode !in 200..299) error("GitHub release check returned HTTP ${connection.responseCode}")
            val payload = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val release = JSONObject(payload)
            val tag = release.optString("tag_name")
            val versionPattern = Regex("""v?(\d+\.\d+\.\d+)""")
            val version = versionPattern.find(tag)?.groupValues?.get(1)
                ?: versionPattern.find(release.optString("name"))?.groupValues?.get(1)
                ?: error("Latest release does not contain a valid app version")
            val installedVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName
                ?: error("Installed app version could not be read")
            if (!isNewerVersion(version, installedVersion)) return null
            val assets = release.optJSONArray("assets") ?: error("Release APK is missing")
            var apkUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url").takeIf { it.startsWith("https://") }
                    break
                }
            }
            return AppUpdateRelease(
                versionName = version,
                downloadUrl = apkUrl ?: error("Release APK download link is missing"),
                releaseNotes = release.optString("body")
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun isNewerVersion(remote: String, local: String): Boolean {
        val remoteParts = remote.split(".").mapNotNull { it.toIntOrNull() }
        val localParts = local.split(".").mapNotNull { it.toIntOrNull() }
        for (index in 0 until maxOf(remoteParts.size, localParts.size)) {
            val remotePart = remoteParts.getOrElse(index) { 0 }
            val localPart = localParts.getOrElse(index) { 0 }
            if (remotePart != localPart) return remotePart > localPart
        }
        return false
    }

    fun downloadAndInstall(context: Context, release: AppUpdateRelease): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return "Allow PRANITHYA to install updates, then tap Download and install update again."
        }

        val updateDirectory = File(context.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updateDirectory, "pranithya-${release.versionName}.apk")
        val connection = (URL(release.downloadUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 20000
            readTimeout = 60000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "PRANITHYA-Android")
        }
        try {
            if (connection.responseCode !in 200..299) error("APK download returned HTTP ${connection.responseCode}")
            val size = connection.contentLengthLong
            if (size > 200L * 1024L * 1024L) error("APK exceeds the permitted download size")
            connection.inputStream.use { input ->
                apkFile.outputStream().buffered().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }

        try {
            verifyDownloadedApk(context, apkFile, release.versionName)
            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
            val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            return "APK verified. Android is opening the installer."
        } catch (error: Exception) {
            apkFile.delete()
            throw error
        }
    }

    @Suppress("DEPRECATION")
    private fun verifyDownloadedApk(context: Context, apkFile: File, expectedVersionName: String) {
        val signingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val packageInfo = context.packageManager.getPackageArchiveInfo(
            apkFile.absolutePath,
            signingFlags
        ) ?: error("Downloaded file is not a valid Android package")
        if (packageInfo.packageName != context.packageName) error("Downloaded APK belongs to a different app")
        if (packageInfo.versionName != expectedVersionName) error("Downloaded APK version does not match the published release")
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.signingInfo?.apkContentsSigners
        } else {
            packageInfo.signatures
        } ?: error("APK signing certificate could not be read")
        if (signatures.size != 1) error("Unexpected APK signing certificate count")
        val fingerprint = MessageDigest.getInstance("SHA-256")
            .digest(signatures[0].toByteArray())
            .joinToString("") { "%02X".format(it) }
        if (fingerprint != TRUSTED_CERT_SHA256) error("APK signing certificate does not match the trusted PRANITHYA release key")
    }

    fun notifyUpdateAvailable(context: Context, release: AppUpdateRelease) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "App updates", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val openApp = PendingIntent.getActivity(
            context,
            4101,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("PRANITHYA update available")
            .setContentText("Version ${release.versionName} is ready to download. Open the app to install.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("PRANITHYA ${release.versionName} is available. Open Settings → App updates to download and install it."))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(4101, notification) }
    }
}

class AppUpdateWorker(
    context: Context,
    parameters: WorkerParameters
) : Worker(context, parameters) {
    override fun doWork(): Result = try {
        val release = AppUpdateManager.findUpdate(applicationContext)
        if (release != null) AppUpdateManager.notifyUpdateAvailable(applicationContext, release)
        Result.success()
    } catch (_: Exception) {
        Result.retry()
    }
}
