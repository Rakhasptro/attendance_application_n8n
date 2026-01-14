package id.ac.ubharajaya.sistemakademik.presentation.absensi

import android.graphics.Bitmap
import id.ac.ubharajaya.sistemakademik.data.model.LocationValidationResult

data class AbsensiState(
    val npm: String = "",
    val nama: String = "",
    val mataKuliah: String = "",
    val lokasi: String = "Koordinat: -",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val foto: Bitmap? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val lastSubmitTime: Long = 0L,
    val canSubmit: Boolean = true,
    // Location validation
    val locationValidation: LocationValidationResult? = null,
    val isLocationValid: Boolean = false,
    val isMockLocation: Boolean = false
)

