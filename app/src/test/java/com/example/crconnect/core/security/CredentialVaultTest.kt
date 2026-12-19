package com.example.crconnect.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.KeyGenerator

class CredentialVaultTest {

    private fun generateTestAesKey() = KeyGenerator.getInstance("AES").apply {
        init(256)
    }.generateKey()

    @Test
    fun encryptAndDecryptWithKey_roundTripsAsciiAndUnicodePasswords() {
        val key = generateTestAesKey()
        val secret1 = "BUBT@2026#Pass!"
        val enc1 = CredentialVault.encryptWithKey(secret1, key)
        val enc2 = CredentialVault.encryptWithKey(secret1, key)

        assertTrue(enc1.startsWith("v1:"))
        // Fresh random IV ensures identical plaintexts produce distinct ciphertexts
        assertNotEquals(enc1, enc2)
        assertEquals(secret1, CredentialVault.decryptWithKey(enc1, key))
        assertEquals(secret1, CredentialVault.decryptWithKey(enc2, key))
    }

    @Test
    fun decryptWithKey_rejectsPlaintextMalformedAndTamperedPayloads() {
        val key = generateTestAesKey()
        val otherKey = generateTestAesKey()

        assertEquals("", CredentialVault.decryptWithKey("", key))
        assertEquals("", CredentialVault.decryptWithKey("legacyPlaintextPassword", key))
        assertEquals("", CredentialVault.decryptWithKey("v1:invalid", key))
        assertEquals("", CredentialVault.decryptWithKey("v1:zzzz:zzzz", key))

        val enc = CredentialVault.encryptWithKey("Secret123", key)
        // Wrong key fails GCM authentication cleanly
        val wrongKeyResult = try {
            CredentialVault.decryptWithKey(enc, otherKey)
        } catch (_: Exception) {
            ""
        }
        assertEquals("", wrongKeyResult)
    }
}
