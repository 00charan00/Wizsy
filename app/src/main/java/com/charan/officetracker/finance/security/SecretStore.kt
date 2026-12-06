package com.charan.officetracker.finance.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Small secrets (database key, backup passphrase) wrapped with a non-exportable AES-256-GCM key in the
 * Android Keystore. Only the wrapped bytes are written to disk, in a prefs file excluded from Android
 * cloud/device-transfer backup (see res/xml/data_extraction_rules.xml) because it can't be unwrapped elsewhere.
 */
class SecretStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(name: String): ByteArray? {
        val stored = prefs.getString(name, null) ?: return null
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        val iv = bytes.copyOfRange(0, IV_SIZE)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, masterKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE)
    }

    fun put(name: String, secret: ByteArray) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, masterKey())
        val out = cipher.iv + cipher.doFinal(secret)
        // commit(): the database key must be on disk before the database is created with it.
        check(prefs.edit().putString(name, Base64.encodeToString(out, Base64.NO_WRAP)).commit()) { "Couldn't save key" }
    }

    fun remove(name: String) { prefs.edit().remove(name).commit() }

    fun contains(name: String) = prefs.contains(name)

    /** Returns the stored secret, creating [size] random bytes the first time. */
    fun getOrCreate(name: String, size: Int = 32): ByteArray =
        get(name) ?: ByteArray(size).also { SecureRandom().nextBytes(it); put(name, it) }

    private fun masterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    companion object {
        const val PREFS = "finance_secrets"
        const val DB_KEY = "finance_db_key"
        const val BACKUP_PASSPHRASE = "backup_passphrase"
        private const val ALIAS = "officetracker_finance_master"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12
    }
}
