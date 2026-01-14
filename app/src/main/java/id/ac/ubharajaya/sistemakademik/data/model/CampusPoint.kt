package id.ac.ubharajaya.sistemakademik.data.model

/**
 * Data class untuk merepresentasikan titik koordinat kampus
 */
data class CampusPoint(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * Result dari validasi lokasi
 */
data class LocationValidationResult(
    val isValid: Boolean,
    val nearestPoint: CampusPoint,
    val distanceInMeters: Float,
    val message: String
)

