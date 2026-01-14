package id.ac.ubharajaya.sistemakademik.presentation.auth

/**
 * State untuk UI Login/Register
 */
data class AuthState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistered: Boolean = false,
    val isLoggedIn: Boolean = false,
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false
)

