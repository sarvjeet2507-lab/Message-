package com.example.data.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.RequiresApi
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Protects private local backups and sensitive local records using
 * hardware-backed Android Keystore AES-256-GCM keys on Android 6.0+ (API 23+).
 * Gracefully reports unavailable on Android 5.0-5.1.
 */
class KeystoreCrypto(private val alias: String = DEFAULT_ALIAS) {

    private val keyStoreType = "AndroidKeyStore"
    private val transformation = "AES/GCM/NoPadding"
    private val gcmTagBits = 128

    @RequiresApi(Build.VERSION_CODES.M)
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(keyStoreType).apply { load(null) }
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, keyStoreType)
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun isKeystoreAvailable(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return false
        return runCatching {
            KeyStore.getInstance(keyStoreType).apply { load(null) }
            true
        }.getOrDefault(false)
    }

    /** Returns an encrypted envelope containing Base64 IV and ciphertext separated by ':'. */
    fun encrypt(plainText: String): Result<String> = runCatching {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            error("Android Keystore AES-GCM requires Android 6.0 or higher.")
        }
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        "LUMI_ENC_V1:$ivB64:$ctB64"
    }

    fun decrypt(envelope: String): Result<String> = runCatching {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            error("Encrypted backups require Android 6.0 or higher to decrypt.")
        }
        val parts = envelope.trim().split(":")
        require(parts.size == 3 && parts[0] == "LUMI_ENC_V1") {
            "Unrecognized encrypted backup format."
        }
        val iv = Base64.decode(parts[1], Base64.NO_WRAP)
        val ct = Base64.decode(parts[2], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(transformation)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(gcmTagBits, iv))
        String(cipher.doFinal(ct), Charsets.UTF_8)
    }

    companion object {
        const val DEFAULT_ALIAS = "lumi_messages_master_key_v1"
    }
}
