package id.ac.ubharajaya.sistemakademik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import id.ac.ubharajaya.sistemakademik.data.local.SecurePreferences
import id.ac.ubharajaya.sistemakademik.data.repository.AuthRepository
import id.ac.ubharajaya.sistemakademik.presentation.absensi.AbsensiScreen
import id.ac.ubharajaya.sistemakademik.presentation.absensi.AbsensiViewModel
import id.ac.ubharajaya.sistemakademik.presentation.auth.AuthScreen
import id.ac.ubharajaya.sistemakademik.presentation.auth.AuthViewModel
import id.ac.ubharajaya.sistemakademik.ui.theme.SistemAkademikTheme

/* ================= ACTIVITY ================= */

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize dependencies
        val securePreferences = SecurePreferences(this)
        val authRepository = AuthRepository(securePreferences)

        setContent {
            SistemAkademikTheme {
                // Track login state
                var isLoggedIn by remember { mutableStateOf(authRepository.isLoggedIn()) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (isLoggedIn) {
                        // Halaman Absensi
                        val absensiViewModel = remember {
                            AbsensiViewModel(authRepository = authRepository)
                        }

                        AbsensiScreen(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = absensiViewModel,
                            onLogout = {
                                isLoggedIn = false
                            }
                        )
                    } else {
                        // Halaman Login/Register
                        val authViewModel = remember {
                            AuthViewModel(authRepository)
                        }

                        AuthScreen(
                            viewModel = authViewModel,
                            onLoginSuccess = {
                                isLoggedIn = true
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

