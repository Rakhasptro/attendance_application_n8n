package id.ac.ubharajaya.sistemakademik.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_history")
data class AttendanceEntity(
    @PrimaryKey
    val id: String, // UUID
    val studentId: String, // NPM
    val studentName: String, // Nama
    val courseName: String, // Mata Kuliah
    val photoPath: String, // Path foto di internal storage
    val dateTime: Long, // Timestamp
    val latitude: Double,
    val longitude: Double,
    val locationName: String, // Nama lokasi (misal: "Gedung A")
    val distanceMeter: Int, // Jarak dari titik kampus
    val attendanceStatus: String, // SUCCESS | FAILED
    val syncStatus: String, // PENDING | SYNCED
    val createdAt: Long = System.currentTimeMillis()
)

enum class AttendanceStatus {
    SUCCESS,
    FAILED
}

enum class SyncStatus {
    PENDING,
    SYNCED
}

