package com.example.crconnect.core.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.example.crconnect.BuildConfig
import java.io.File
import java.security.MessageDigest

/**
 * Lightweight runtime anti-tamper and anti-debug guard for release builds.
 */
object AppIntegrityGuard {

    data class IntegrityReport(
        val isCompromised: Boolean,
        val reasons: List<String>
    )

    private val SU_PATHS = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/data/local/su"
    )

    @JvmStatic
    fun evaluate(context: Context, expectedCertSha256: String? = null): IntegrityReport {
        if (BuildConfig.DEBUG) {
            return IntegrityReport(isCompromised = false, reasons = emptyList())
        }

        val reasons = mutableListOf<String>()

        if (isDebuggableFlagSet(context) || Debug.isDebuggerConnected() || Debug.waitingForDebugger()) {
            reasons.add("debugger_or_debuggable")
        }

        if (hasRootOrHookArtifacts()) {
            reasons.add("root_or_hook_detected")
        }

        if (!expectedCertSha256.isNullOrBlank() && !matchesSigningCertSha256(context, expectedCertSha256)) {
            reasons.add("signature_mismatch")
        }

        return IntegrityReport(
            isCompromised = reasons.isNotEmpty(),
            reasons = reasons
        )
    }

    internal fun isDebuggableFlagSet(context: Context): Boolean {
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    internal fun hasRootOrHookArtifacts(): Boolean {
        if (SU_PATHS.any { File(it).exists() }) return true
        val tags = Build.TAGS
        if (tags != null && tags.contains("test-keys")) return true
        return hasFridaInProcMaps()
    }

    private fun hasFridaInProcMaps(): Boolean {
        return try {
            File("/proc/self/maps").bufferedReader().useLines { lines ->
                lines.any { line ->
                    line.contains("frida", ignoreCase = true) ||
                        line.contains("gum-js-loop", ignoreCase = true)
                }
            }
        } catch (_: Exception) {
            false
        }
    }

    internal fun matchesSigningCertSha256(context: Context, expectedSha256: String): Boolean {
        val actualDigests = getSigningCertSha256Digests(context)
        return isExpectedDigestPresent(actualDigests, expectedSha256)
    }

    internal fun isExpectedDigestPresent(actualDigests: Set<String>, expectedSha256: String): Boolean {
        val normalizedExpected = expectedSha256.replace(":", "").trim().lowercase()
        if (normalizedExpected.isBlank()) return false
        return actualDigests.any { it.equals(normalizedExpected, ignoreCase = true) }
    }

    @JvmStatic
    fun getSigningCertSha256Digests(context: Context): Set<String> {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val info = pm.getPackageInfo(context.packageName, flags)
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = info.signingInfo ?: return emptySet()
                if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
            } else {
                @Suppress("DEPRECATION")
                info.signatures
            } ?: return emptySet()

            val md = MessageDigest.getInstance("SHA-256")
            signatures.map { sig ->
                md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
            }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }
}
