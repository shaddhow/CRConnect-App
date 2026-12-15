package com.example.crconnect.core.security

import com.example.crconnect.core.utils.AppUpdateHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSecurityHardeningTest {

    @Test
    fun isAllowedUpdateUrl_acceptsTrustedGitHubHttpsUrls() {
        assertTrue(AppUpdateHelper.isAllowedUpdateUrl("https://github.com/shaddhow/CRConnect-App/releases/download/v1.5.0/app-release.apk"))
        assertTrue(AppUpdateHelper.isAllowedUpdateUrl("https://objects.githubusercontent.com/github-production-release-asset-2e65be/app.apk"))
        assertTrue(AppUpdateHelper.isAllowedUpdateUrl("https://release-assets.githubusercontent.com/asset.apk"))
    }

    @Test
    fun isAllowedUpdateUrl_rejectsCleartextAndUntrustedHosts() {
        assertFalse(AppUpdateHelper.isAllowedUpdateUrl("http://github.com/shaddhow/CRConnect-App/releases/download/v1.5.0/app.apk"))
        assertFalse(AppUpdateHelper.isAllowedUpdateUrl("https://evil-github.com/app.apk"))
        assertFalse(AppUpdateHelper.isAllowedUpdateUrl("https://example.com/malicious.apk"))
        assertFalse(AppUpdateHelper.isAllowedUpdateUrl("file:///sdcard/Download/app.apk"))
        assertFalse(AppUpdateHelper.isAllowedUpdateUrl(""))
    }

    @Test
    fun isExpectedDigestPresent_normalizesColonsAndCase() {
        val actual = setOf("a1b2c3d4e5f60718293a4b5c6d7e8f90")
        assertTrue(AppIntegrityGuard.isExpectedDigestPresent(actual, "A1:B2:C3:D4:E5:F6:07:18:29:3A:4B:5C:6D:7E:8F:90"))
        assertTrue(AppIntegrityGuard.isExpectedDigestPresent(actual, "a1b2c3d4e5f60718293a4b5c6d7e8f90"))
        assertFalse(AppIntegrityGuard.isExpectedDigestPresent(actual, "deadbeef"))
        assertFalse(AppIntegrityGuard.isExpectedDigestPresent(emptySet(), "a1b2c3d4e5f60718293a4b5c6d7e8f90"))
        assertFalse(AppIntegrityGuard.isExpectedDigestPresent(actual, ""))
    }
}
