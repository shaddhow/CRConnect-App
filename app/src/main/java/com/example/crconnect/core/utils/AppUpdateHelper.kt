package com.example.crconnect.core.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object AppUpdateHelper {
    private const val TAG = "AppUpdateHelper"
    private const val APK_FILE_NAME = "CRConnect-latest.apk"
    private const val UPDATES_SUBDIR = "updates"

    private val ALLOWED_UPDATE_HOSTS = setOf(
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    internal fun isAllowedUpdateUrl(rawUrl: String): Boolean {
        return try {
            val url = URL(rawUrl.trim())
            if (!url.protocol.equals("https", ignoreCase = true)) return false
            val host = url.host.lowercase()
            ALLOWED_UPDATE_HOSTS.any { allowed ->
                host == allowed || host.endsWith(".$allowed")
            }
        } catch (e: Exception) {
            false
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to open unknown app sources settings", e)
            }
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (progress: Float, downloadedMb: Float, totalMb: Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null

        try {
            var currentUrl = downloadUrl.trim()
            if (!isAllowedUpdateUrl(currentUrl)) {
                return@withContext Result.failure(SecurityException("Untrusted update URL"))
            }

            var redirectCount = 0
            val maxRedirects = 6

            // Follow only validated HTTPS redirects on allowlisted GitHub hosts
            while (redirectCount < maxRedirects) {
                if (!isAllowedUpdateUrl(currentUrl)) {
                    return@withContext Result.failure(SecurityException("Untrusted update redirect"))
                }
                val url = URL(currentUrl)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "CRConnect-App-Updater")
                    setRequestProperty("Accept", "application/octet-stream, application/vnd.android.package-archive, */*")
                }

                val status = connection.responseCode
                if (status == HttpURLConnection.HTTP_MOVED_TEMP ||
                    status == HttpURLConnection.HTTP_MOVED_PERM ||
                    status == HttpURLConnection.HTTP_SEE_OTHER ||
                    status == 307 || status == 308
                ) {
                    val newLocation = connection.getHeaderField("Location")
                    connection.disconnect()
                    if (newLocation.isNullOrBlank()) {
                        return@withContext Result.failure(Exception("Invalid redirect location"))
                    }
                    currentUrl = URL(url, newLocation).toString()
                    redirectCount++
                    continue
                }
                break
            }

            if (connection == null || connection.responseCode != HttpURLConnection.HTTP_OK) {
                val code = connection?.responseCode ?: -1
                return@withContext Result.failure(Exception("Server returned HTTP $code"))
            }

            val totalBytes = connection.contentLength.toLong()
            val destDir = File(context.filesDir, UPDATES_SUBDIR).apply { mkdirs() }
            val destFile = File(destDir, APK_FILE_NAME)

            if (destFile.exists()) {
                destFile.delete()
            }

            inputStream = connection.inputStream
            outputStream = FileOutputStream(destFile)

            val buffer = ByteArray(8 * 1024)
            var bytesRead: Int
            var totalRead: Long = 0L
            var lastReportTime = 0L

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalRead += bytesRead

                val now = System.currentTimeMillis()
                if (now - lastReportTime > 80 || totalRead == totalBytes) {
                    lastReportTime = now
                    val progress = if (totalBytes > 0) totalRead.toFloat() / totalBytes.toFloat() else 0f
                    val downloadedMb = totalRead / (1024f * 1024f)
                    val totalMb = if (totalBytes > 0) totalBytes / (1024f * 1024f) else 0f
                    withContext(Dispatchers.Main) {
                        onProgress(progress.coerceIn(0f, 1f), downloadedMb, totalMb)
                    }
                }
            }

            outputStream.flush()
            if (!verifyDownloadedApkSignature(context, destFile)) {
                destFile.delete()
                return@withContext Result.failure(SecurityException("APK signature verification failed"))
            }
            Result.success(destFile)
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading APK", e)
            Result.failure(e)
        } finally {
            try {
                inputStream?.close()
                outputStream?.close()
                connection?.disconnect()
            } catch (ignored: Exception) {}
        }
    }

    private fun verifyDownloadedApkSignature(context: Context, apkFile: File): Boolean {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val currentInfo = pm.getPackageInfo(context.packageName, flags)
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false
            if (archiveInfo.packageName != context.packageName) return false

            val currentDigests = extractSigningCertDigests(currentInfo)
            val archiveDigests = extractSigningCertDigests(archiveInfo)
            currentDigests.isNotEmpty() && currentDigests == archiveDigests
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify downloaded APK signature", e)
            false
        }
    }

    private fun extractSigningCertDigests(packageInfo: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = packageInfo.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            packageInfo.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    fun launchPackageInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || apkFile.length() == 0L || !verifyDownloadedApkSignature(context, apkFile)) {
            Log.e(TAG, "Cannot install: APK missing, empty, or signature mismatch")
            return false
        }

        return try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch package installer", e)
            false
        }
    }
}
