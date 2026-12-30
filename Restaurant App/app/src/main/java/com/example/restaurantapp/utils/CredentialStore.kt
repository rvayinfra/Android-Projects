package com.example.restaurantapp.utils

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.restaurantapp.model.request.Request
import com.google.gson.Gson
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * The login, kept to get a new token when the old one expires: the server has no refresh
 * API for restaurants. Encrypted with a key that never leaves this phone's Android Keystore.
 */
object CredentialStore {

    private const val PREFERENCE = "savedLogin"
    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "restaurant_login"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    /** If the phone can't encrypt it, nothing is saved and an expired token leads to the login screen. */
    fun save(login: Request) {
        clear()
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key() ?: createKey())
            val encrypted = cipher.iv + cipher.doFinal(Gson().toJson(login).toByteArray())
            SharedPrefManager.setStringPreference(
                PREFERENCE, Base64.encodeToString(encrypted, Base64.NO_WRAP)
            )
        }
    }

    /** Null when nothing is saved or it can't be read, e.g. after restoring a backup on a new phone. */
    fun load(): Request? = runCatching {
        val saved = SharedPrefManager.getStringPreference(PREFERENCE) ?: return null
        val bytes = Base64.decode(saved, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, bytes, 0, IV_BYTES))
        val json = String(cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES))
        Gson().fromJson(json, Request::class.java)
    }.getOrNull()

    fun clear() = SharedPrefManager.setStringPreference(PREFERENCE, null)

    private fun key(): SecretKey? =
        KeyStore.getInstance(KEYSTORE).apply { load(null) }.getKey(KEY_ALIAS, null) as? SecretKey

    private fun createKey(): SecretKey =
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply {
            init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
        }.generateKey()
}
