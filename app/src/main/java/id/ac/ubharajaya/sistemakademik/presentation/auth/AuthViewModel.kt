package id.ac.ubharajaya.sistemakademik.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ubharajaya.sistemakademik.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Login/Register
 * Menangani logic autentikasi dengan Encrypted SharedPreferences
 */
class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    init {
        checkAuthStatus()
    }

    /**
     * Cek status autentikasi saat init
     */
    private fun checkAuthStatus() {
        _state.update {
            it.copy(
                isRegistered = authRepository.isRegistered(),
                isLoggedIn = authRepository.isLoggedIn()
            )
        }
    }

    /**
     * Update username input
     */
    fun updateUsername(username: String) {
        _state.update { it.copy(username = username) }
    }

    /**
     * Update password input
     */
    fun updatePassword(password: String) {
        _state.update { it.copy(password = password) }
    }

    /**
     * Update confirm password input (untuk register)
     */
    fun updateConfirmPassword(confirmPassword: String) {
        _state.update { it.copy(confirmPassword = confirmPassword) }
    }

    /**
     * Toggle visibility password
     */
    fun togglePasswordVisibility() {
        _state.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    /**
     * Toggle visibility confirm password
     */
    fun toggleConfirmPasswordVisibility() {
        _state.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    /**
     * Register user baru (first-time setup)
     */
    fun register() {
        val currentState = _state.value

        // Validasi confirm password
        if (currentState.password != currentState.confirmPassword) {
            _state.update { it.copy(error = "Password tidak sama") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            authRepository.register(currentState.username, currentState.password)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRegistered = true,
                            isLoggedIn = true,
                            error = null
                        )
                    }
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message
                        )
                    }
                }
        }
    }

    /**
     * Login user dengan validasi credentials
     */
    fun login() {
        val currentState = _state.value

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            authRepository.login(currentState.username, currentState.password)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            error = null
                        )
                    }
                }
                .onFailure { exception ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message
                        )
                    }
                }
        }
    }

    /**
     * Logout user
     */
    fun logout() {
        authRepository.logout()
        _state.update {
            it.copy(
                isLoggedIn = false,
                username = "",
                password = "",
                confirmPassword = ""
            )
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    /**
     * Reset aplikasi (hapus semua data)
     * Hanya untuk development/testing
     */
    fun resetApp() {
        authRepository.resetApp()
        _state.update {
            AuthState()
        }
    }
}

