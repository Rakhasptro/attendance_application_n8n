package id.ac.ubharajaya.sistemakademik.data.repository

import id.ac.ubharajaya.sistemakademik.data.local.SecurePreferences

class AuthRepository(
    private val securePreferences: SecurePreferences
) {
    fun isRegistered(): Boolean {
        return securePreferences.isRegistered()
    }
    fun isLoggedIn(): Boolean {
        return securePreferences.isLogin()
    }

    fun register(username: String, password: String): Result<Boolean> {
        return try {
            // Validasi input
            if (username.isBlank() || password.isBlank()) {
                return Result.failure(Exception("Username dan password tidak boleh kosong"))
            }

            if (username.length < 3) {
                return Result.failure(Exception("Username minimal 3 karakter"))
            }

            if (password.length < 6) {
                return Result.failure(Exception("Password minimal 6 karakter"))
            }

            // Simpan credentials terenkripsi
            securePreferences.saveUsername(username)
            securePreferences.savePassword(password)
            securePreferences.setRegistered(true)
            securePreferences.setLogin(true) // Auto login setelah register

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    fun login(username: String, password: String): Result<Boolean> {
        return try {
            // Validasi input
            if (username.isBlank() || password.isBlank()) {
                return Result.failure(Exception("Username dan password tidak boleh kosong"))
            }

            // Ambil credentials tersimpan
            val savedUsername = securePreferences.getUsername()
            val savedPassword = securePreferences.getPassword()

            // Validasi
            if (savedUsername == null || savedPassword == null) {
                return Result.failure(Exception("Akun tidak ditemukan"))
            }

            if (username != savedUsername) {
                return Result.failure(Exception("Username salah"))
            }

            if (password != savedPassword) {
                return Result.failure(Exception("Password salah"))
            }

            // Login berhasil
            securePreferences.setLogin(true)
            Result.success(true)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        securePreferences.logout()
    }

    fun getCurrentUsername(): String? {
        return if (isLoggedIn()) {
            securePreferences.getUsername()
        } else {
            null
        }
    }

    fun resetApp() {
        securePreferences.clearAll()
    }
}

