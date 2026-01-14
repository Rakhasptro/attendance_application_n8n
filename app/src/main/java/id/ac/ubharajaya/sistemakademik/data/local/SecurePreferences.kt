package id.ac.ubharajaya.sistemakademik.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Secure storage menggunakan Encrypted SharedPreferences
 * untuk menyimpan credentials user secara terenkripsi
 */
class SecurePreferences(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val PREFS_NAME = "secure_auth_prefs"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IS_REGISTERED = "is_registered"
        private const val KEY_IS_LOGIN = "is_login"
    }

    // Simpan username
    fun saveUsername(username: String) {
        sharedPreferences.edit().putString(KEY_USERNAME, username).apply()
    }

    // Simpan password (terenkripsi otomatis)
    fun savePassword(password: String) {
        sharedPreferences.edit().putString(KEY_PASSWORD, password).apply()
    }

    // Get username
    fun getUsername(): String? {
        return sharedPreferences.getString(KEY_USERNAME, null)
    }

    // Get password
    fun getPassword(): String? {
        return sharedPreferences.getString(KEY_PASSWORD, null)
    }

    // Set flag registrasi
    fun setRegistered(isRegistered: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_IS_REGISTERED, isRegistered).apply()
    }

    // Cek apakah sudah terdaftar
    fun isRegistered(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_REGISTERED, false)
    }

    // Set status login
    fun setLogin(isLogin: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGIN, isLogin).apply()
    }

    // Cek status login
    fun isLogin(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGIN, false)
    }

    // Logout - hapus status login tapi tetap simpan credentials
    fun logout() {
        sharedPreferences.edit().putBoolean(KEY_IS_LOGIN, false).apply()
    }

    // Clear semua data (untuk reset aplikasi)
    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }
}

