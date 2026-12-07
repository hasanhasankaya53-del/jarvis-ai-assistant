package com.jarvis.assistant.settings

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Sunucu adresi (düz), erişim token'ı (Android Keystore AES-GCM ile şifreli) ve rastgele istemci kimliği.
 * Token APK içinde yoktur; kullanıcı Ayarlar'dan girer. Yedeklenmez (allowBackup=false).
 */
class SecureStore(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_settings", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString("server_url", "") ?: ""
        set(v) { prefs.edit().putString("server_url", v.trim()).apply() }

    val clientId: String
        get() {
            prefs.getString("client_id", null)?.let { return it }
            val id = "android-" + UUID.randomUUID().toString().take(8)
            prefs.edit().putString("client_id", id).apply()
            return id
        }

    fun saveToken(token: String) {
        if (token.isBlank()) { prefs.edit().remove("token").apply(); return }
        val c = Cipher.getInstance(TRANSFORM)
        c.init(Cipher.ENCRYPT_MODE, key())
        val ct = c.doFinal(token.trim().toByteArray(Charsets.UTF_8))
        prefs.edit().putString("token", Base64.encodeToString(c.iv + ct, Base64.NO_WRAP)).apply()
    }

    fun loadToken(): String {
        val s = prefs.getString("token", null) ?: return ""
        return try {
            val raw = Base64.decode(s, Base64.NO_WRAP)
            val c = Cipher.getInstance(TRANSFORM)
            c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, raw, 0, 12))
            String(c.doFinal(raw, 12, raw.size - 12), Charsets.UTF_8)
        } catch (e: Exception) {
            "" // çözülemezse (anahtar sıfırlandı vb.) token yokmuş gibi davran; kullanıcı yeniden girer
        }
    }

    fun hasToken(): Boolean = prefs.getString("token", null) != null

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        kg.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return kg.generateKey()
    }

    private companion object {
        const val ALIAS = "jarvis_token_key"
        const val TRANSFORM = "AES/GCM/NoPadding"
    }
}
