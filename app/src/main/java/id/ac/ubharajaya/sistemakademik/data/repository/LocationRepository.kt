package id.ac.ubharajaya.sistemakademik.data.repository

import android.location.Location
import id.ac.ubharajaya.sistemakademik.data.model.CampusPoint
import id.ac.ubharajaya.sistemakademik.data.model.LocationValidationResult

class LocationRepository {

    companion object {
        // Radius maksimum dalam meter untuk validasi lokasi
        private const val MAX_RADIUS_METERS = 500f
        private val CAMPUS_POINTS = listOf(
            CampusPoint("Kampus Ubhara Jaya", -6.224158637147388, 107.00926807316523),
            CampusPoint("Fakultas Ilmu Komputer", -6.2233250279671815, 107.00883769887214),
            CampusPoint("Fakultas Ekonomi dan Bisnis", -6.223034072255051, 107.0087474389664),
            CampusPoint("Lapangan Ubhara", -6.223098281906011, 107.00907009382797),
            CampusPoint("Work Caffe Bekasi", -6.222959404241003, 107.00945173918328),
            CampusPoint("Masjid Ulul Albab", -6.22282636356083, 107.00994136768242),
            CampusPoint("Grha Tanoto", -6.223321153904385, 107.00974833692445),
            CampusPoint("Perpustakaan Tanoto", -6.223445307823836, 107.00969434144955),
            CampusPoint("Fakultas Psikologi", -6.223532666210009, 107.00915032451451),
            CampusPoint("Sekretariat Kapal Baja", -6.223676072959635, 107.00914332180665),
            CampusPoint("Ruang Sedang Semu Ubhara Jaya", -6.22369905775531, 107.00937898193018),
            CampusPoint("ATM BRI Ubhara Jaya", -6.22388153867499, 107.0092023096524)
        )
    }
    private fun calculateDistance(
        userLat: Double,
        userLon: Double,
        campusPoint: CampusPoint
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            userLat,
            userLon,
            campusPoint.latitude,
            campusPoint.longitude,
            results
        )
        return results[0]
    }

    private fun findNearestCampusPoint(
        userLat: Double,
        userLon: Double
    ): Pair<CampusPoint, Float> {
        var nearestPoint = CAMPUS_POINTS[0]
        var minDistance = calculateDistance(userLat, userLon, nearestPoint)

        CAMPUS_POINTS.forEach { point ->
            val distance = calculateDistance(userLat, userLon, point)
            if (distance < minDistance) {
                minDistance = distance
                nearestPoint = point
            }
        }

        return Pair(nearestPoint, minDistance)
    }

    /**
     * Memvalidasi lokasi user apakah berada dalam radius kampus
     * @param userLatitude Latitude user
     * @param userLongitude Longitude user
     * @return LocationValidationResult berisi hasil validasi
     */
    fun validateLocation(
        userLatitude: Double,
        userLongitude: Double
    ): LocationValidationResult {
        val (nearestPoint, distance) = findNearestCampusPoint(userLatitude, userLongitude)

        val isValid = distance <= MAX_RADIUS_METERS
        val message = if (isValid) {
            "Anda berada di area ${nearestPoint.name} (${distance.toInt()}m)"
        } else {
            "Anda terlalu jauh dari ${nearestPoint.name} (${distance.toInt()}m). Maksimal ${MAX_RADIUS_METERS.toInt()}m"
        }

        return LocationValidationResult(
            isValid = isValid,
            nearestPoint = nearestPoint,
            distanceInMeters = distance,
            message = message
        )
    }

    /**
     * Mendapatkan semua titik kampus (untuk keperluan debugging/info)
     */
    fun getAllCampusPoints(): List<CampusPoint> = CAMPUS_POINTS
}

