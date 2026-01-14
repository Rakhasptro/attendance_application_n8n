package id.ac.ubharajaya.sistemakademik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.work.*
import id.ac.ubharajaya.sistemakademik.data.local.SecurePreferences
import id.ac.ubharajaya.sistemakademik.data.local.database.AppDatabase
import id.ac.ubharajaya.sistemakademik.data.network.N8nService
import id.ac.ubharajaya.sistemakademik.data.repository.AttendanceRepository
import id.ac.ubharajaya.sistemakademik.data.repository.AuthRepository
import id.ac.ubharajaya.sistemakademik.data.worker.AttendanceSyncWorker
import id.ac.ubharajaya.sistemakademik.presentation.absensi.AbsensiScreen
import id.ac.ubharajaya.sistemakademik.presentation.absensi.AbsensiViewModel
import id.ac.ubharajaya.sistemakademik.presentation.auth.AuthScreen
import id.ac.ubharajaya.sistemakademik.presentation.auth.AuthViewModel
import id.ac.ubharajaya.sistemakademik.presentation.history.AttendanceHistoryScreen
import id.ac.ubharajaya.sistemakademik.presentation.history.AttendanceHistoryViewModel
import id.ac.ubharajaya.sistemakademik.ui.theme.SistemAkademikTheme
import java.util.concurrent.TimeUnit

/* ================= ACTIVITY ================= */

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize dependencies
        val securePreferences = SecurePreferences(this)
        val authRepository = AuthRepository(securePreferences)
        val database = AppDatabase.getDatabase(this)
        val attendanceDao = database.attendanceDao()
        val n8nService = N8nService()
        val attendanceRepository = AttendanceRepository(this, attendanceDao, n8nService)

        // Setup WorkManager for background sync
        setupBackgroundSync()

        setContent {
            SistemAkademikTheme {
                // Navigation state
                var currentScreen by remember { mutableStateOf("auth") }
                var isLoggedIn by remember { mutableStateOf(authRepository.isLoggedIn()) }

                // Update current screen when login state changes
                LaunchedEffect(isLoggedIn) {
                    currentScreen = if (isLoggedIn) "absensi" else "auth"
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        "auth" -> {
                            // Halaman Login/Register
                            val authViewModel = remember {
                                AuthViewModel(authRepository)
                            }

                            AuthScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = {
                                    isLoggedIn = true
                                    currentScreen = "absensi"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }

                        "absensi" -> {
                            // Halaman Absensi
                            val absensiViewModel = remember {
                                AbsensiViewModel(
                                    context = this@MainActivity,
                                    attendanceRepository = attendanceRepository,
                                    authRepository = authRepository
                                )
                            }

                            AbsensiScreen(
                                modifier = Modifier.padding(innerPadding),
                                viewModel = absensiViewModel,
                                onLogout = {
                                    isLoggedIn = false
                                    currentScreen = "auth"
                                },
                                onNavigateToHistory = {
                                    currentScreen = "history"
                                }
                            )
                        }

                        "history" -> {
                            // Halaman Riwayat Absensi
                            val historyViewModel = remember {
                                AttendanceHistoryViewModel(attendanceRepository)
                            }

                            AttendanceHistoryScreen(
                                viewModel = historyViewModel,
                                onBackClick = {
                                    currentScreen = "absensi"
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun setupBackgroundSync() {
        // Create periodic work request for syncing pending attendance
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncWorkRequest = PeriodicWorkRequestBuilder<AttendanceSyncWorker>(
            repeatInterval = 15, // Minimum interval is 15 minutes
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()

        // Enqueue unique periodic work
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            AttendanceSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncWorkRequest
        )
    }
}

