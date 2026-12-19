package com.example.crconnect.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed Android Keystore AES-GCM helper for encrypting remembered credentials.
 */
object CredentialVault {
    private const val TAG = "CredentialVault"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "crconnect_remember_cred_aes_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val PREFIX = "v1:"

    @JvmStatic
    fun encrypt(plainText: String?): String {
        if (plainText.isNullOrEmpty()) return ""
        return try {
            val key = getOrCreateSecretKey() ?: return ""
            encryptWithKey(plainText, key)
        } catch (e: Exception) {
            Log.w(TAG, "Credential encryption failed", e)
            ""
        }
    }

    @JvmStatic
    fun decrypt(storedValue: String?): String {
        if (storedValue.isNullOrBlank() || !storedValue.startsWith(PREFIX)) return ""
        return try {
            val key = getOrCreateSecretKey() ?: return ""
            decryptWithKey(storedValue, key)
        } catch (e: Exception) {
            Log.w(TAG, "Credential decryption failed", e)
            ""
        }
    }

    internal fun encryptWithKey(plainText: String, key: SecretKey): String {
        if (plainText.isEmpty()) return ""
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val ivHex = bytesToHex(iv)
        val dataHex = bytesToHex(encrypted)
        return "$PREFIX$ivHex:$dataHex"
    }

    internal fun decryptWithKey(payload: String, key: SecretKey): String {
        if (!payload.startsWith(PREFIX)) return ""
        val parts = payload.removePrefix(PREFIX).split(":")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) return ""
        val iv = hexToBytes(parts[0]) ?: return ""
        val cipherBytes = hexToBytes(parts[1]) ?: return ""
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, StandardCharsets.UTF_8)
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(String.format("%02x", b.toInt() and 0xFF))
        }
        return sb.toString()
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return try {
            ByteArray(hex.length / 2) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        } catch (_: NumberFormatException) {
            null
        }
    }

    private fun getOrCreateSecretKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGen.init(spec)
            keyGen.generateKey()
        } catch (e: Exception) {
            Log.w(TAG, "Keystore unavailable", e)
            null
        }
    }
}
