package id.ac.ubharajaya.sistemakademik.presentation.absensi

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ubharajaya.sistemakademik.data.model.AbsensiData
import id.ac.ubharajaya.sistemakademik.data.repository.AbsensiRepository
import id.ac.ubharajaya.sistemakademik.data.repository.AuthRepository
import id.ac.ubharajaya.sistemakademik.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AbsensiViewModel(
    private val repository: AbsensiRepository = AbsensiRepository(),
    private val authRepository: AuthRepository,
    private val locationRepository: LocationRepository = LocationRepository()
) : ViewModel() {

    companion object {
        private const val FIXED_NPM = "202310715083"
        private const val FIXED_NAMA = "Rakha Adi Saputro"

        // Cooldown 5 menit (300000 ms) antara absensi
        private const val COOLDOWN_TIME_MS = 300000L // 5 menit
        // Untuk testing bisa diubah jadi lebih kecil:
        // private const val COOLDOWN_TIME_MS = 30000L // 30 detik
    }

    private val _state = MutableStateFlow(AbsensiState())
    val state: StateFlow<AbsensiState> = _state.asStateFlow()

    init {
        loadUserInfo()
    }

    private fun loadUserInfo() {
        // Set NPM dan Nama yang sudah fixed
        _state.update {
            it.copy(
                npm = FIXED_NPM,
                nama = FIXED_NAMA
            )
        }
    }

    fun updateLocation(latitude: Double, longitude: Double, isMock: Boolean = false) {
        // Validasi lokasi
        val validation = locationRepository.validateLocation(latitude, longitude)

        val locationText = if (validation.isValid) {
            "${validation.nearestPoint.name}\n${validation.distanceInMeters.toInt()}m dari titik pusat"
        } else {
            validation.message
        }

        _state.update {
            it.copy(
                latitude = latitude,
                longitude = longitude,
                lokasi = locationText,
                locationValidation = validation,
                isLocationValid = validation.isValid,
                isMockLocation = isMock
            )
        }
    }

    fun updateLocationError(message: String) {
        _state.update {
            it.copy(lokasi = message)
        }
    }

    fun updateFoto(foto: Bitmap) {
        _state.update {
            it.copy(
                foto = foto,
                canSubmit = true // Enable submit button saat foto baru diambil
            )
        }
    }

    fun updateMataKuliah(mataKuliah: String) {
        _state.update {
            it.copy(mataKuliah = mataKuliah)
        }
    }

    fun kirimAbsensi() {
        val currentState = _state.value
        val currentTime = System.currentTimeMillis()

        // Validasi data lengkap
        if (currentState.latitude == null || currentState.longitude == null || currentState.foto == null) {
            _state.update {
                it.copy(error = "Lokasi atau foto belum lengkap")
            }
            return
        }

        // Validasi mata kuliah
        if (currentState.mataKuliah.isBlank()) {
            _state.update {
                it.copy(error = "Pilih mata kuliah terlebih dahulu")
            }
            return
        }

        // Validasi mock location (fake GPS)
        if (currentState.isMockLocation) {
            _state.update {
                it.copy(error = "Fake GPS terdeteksi! Matikan aplikasi lokasi palsu")
            }
            return
        }

        // Validasi lokasi - harus berada dalam radius kampus
        if (!currentState.isLocationValid) {
            _state.update {
                it.copy(
                    error = currentState.locationValidation?.message
                        ?: "Anda berada di luar area kampus"
                )
            }
            return
        }

        // Validasi cooldown - cegah spam absensi
        val timeSinceLastSubmit = currentTime - currentState.lastSubmitTime
        if (currentState.lastSubmitTime > 0 && timeSinceLastSubmit < COOLDOWN_TIME_MS) {
            val remainingSeconds = ((COOLDOWN_TIME_MS - timeSinceLastSubmit) / 1000).toInt()
            val remainingMinutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60

            _state.update {
                it.copy(
                    error = "Tunggu ${remainingMinutes}:${seconds.toString().padStart(2, '0')} untuk absensi berikutnya"
                )
            }
            return
        }

        val data = AbsensiData(
            npm = currentState.npm,
            nama = currentState.nama,
            mataKuliah = currentState.mataKuliah,
            latitude = currentState.latitude,
            longitude = currentState.longitude,
            timestamp = currentTime,
            foto = currentState.foto
        )

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.kirimAbsensi(data)
                .onSuccess { success ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (success) "Absensi diterima" else "Absensi ditolak",
                            error = null,
                            // Reset foto setelah berhasil kirim untuk mencegah spam
                            foto = if (success) null else it.foto,
                            // Update timestamp untuk cooldown
                            lastSubmitTime = if (success) currentTime else it.lastSubmitTime,
                            canSubmit = !success // Disable submit jika berhasil (sampai ambil foto baru)
                        )
                    }
                }
                .onFailure { _ ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Absensi Gagal Terkirim",
                            successMessage = null
                            // Foto TIDAK di-reset jika gagal, bisa coba kirim ulang
                        )
                    }
                }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun clearMessages() {
        _state.update {
            it.copy(error = null, successMessage = null)
        }
    }
}

