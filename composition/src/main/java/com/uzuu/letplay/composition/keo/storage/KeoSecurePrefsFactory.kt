package com.uzuu.letplay.composition.keo.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Creates Android Keystore-backed [EncryptedSharedPreferences] for sensitive Kèo tokens.
 */
internal object KeoSecurePrefsFactory { // tạo đối tượng mã hóa
    @Suppress("DEPRECATION")
    fun create(context: Context, fileName: String): SharedPreferences { // tạo
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            fileName,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, // để mã hóa key
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM // để mã hóa value
        )
    }
}
