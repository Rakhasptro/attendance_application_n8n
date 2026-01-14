package id.ac.ubharajaya.sistemakademik.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import id.ac.ubharajaya.sistemakademik.data.local.dao.AttendanceDao
import id.ac.ubharajaya.sistemakademik.data.local.entity.AttendanceEntity
import id.ac.ubharajaya.sistemakademik.data.local.entity.AttendanceStatus
import id.ac.ubharajaya.sistemakademik.data.local.entity.SyncStatus
import id.ac.ubharajaya.sistemakademik.data.model.AbsensiData
import id.ac.ubharajaya.sistemakademik.data.network.N8nService
import id.ac.ubharajaya.sistemakademik.utils.ImageUtils
import id.ac.ubharajaya.sistemakademik.utils.NetworkUtils
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AttendanceRepository(
    private val context: Context,
    private val attendanceDao: AttendanceDao,
    private val n8nService: N8nService
) {

    companion object {
        private const val TAG = "AttendanceRepository"
    }

    /**
     * Submit attendance - Save to local DB first, then sync to backend if online
     * This ensures no data loss even when offline
     */
    suspend fun submitAttendance(
        studentId: String,
        studentName: String,
        courseName: String,
        photo: Bitmap,
        latitude: Double,
        longitude: Double,
        locationName: String,
        distanceMeter: Int,
        isLocationValid: Boolean
    ): Result<String> {
        return try {
            val attendanceId = UUID.randomUUID().toString()
            val timestamp = System.currentTimeMillis()

            // Save photo to internal storage
            val photoPath = ImageUtils.saveBitmapToInternalStorage(context, photo, attendanceId)

            // Create attendance entity
            val attendance = AttendanceEntity(
                id = attendanceId,
                studentId = studentId,
                studentName = studentName,
                courseName = courseName,
                photoPath = photoPath,
                dateTime = timestamp,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                distanceMeter = distanceMeter,
                attendanceStatus = if (isLocationValid) AttendanceStatus.SUCCESS.name else AttendanceStatus.FAILED.name,
                syncStatus = SyncStatus.PENDING.name,
                createdAt = timestamp
            )

            // Save to local database (SINGLE SOURCE OF TRUTH)
            attendanceDao.insertAttendance(attendance)
            Log.d(TAG, "Attendance saved to local DB: $attendanceId")

            // Try to sync to backend if online
            if (NetworkUtils.isNetworkAvailable(context)) {
                Log.d(TAG, "Network available, attempting to sync...")
                val syncResult = syncAttendanceToBackend(attendance)

                if (syncResult.isSuccess) {
                    // Update sync status to SYNCED
                    attendanceDao.updateSyncStatus(attendanceId, SyncStatus.SYNCED.name)
                    Log.d(TAG, "Attendance synced to backend successfully")
                } else {
                    Log.w(TAG, "Failed to sync to backend, will retry later")
                }
            } else {
                Log.d(TAG, "No network available, attendance will be synced later")
            }

            Result.success(attendanceId)

        } catch (e: Exception) {
            Log.e(TAG, "Error submitting attendance: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Sync single attendance to backend (n8n webhook)
     */
    suspend fun syncAttendanceToBackend(attendance: AttendanceEntity): Result<Boolean> {
        return try {
            // Load photo from storage
            val photo = ImageUtils.loadBitmapFromInternalStorage(attendance.photoPath)
                ?: return Result.failure(Exception("Photo not found"))

            // Create AbsensiData for n8n
            val absensiData = AbsensiData(
                npm = attendance.studentId,
                nama = attendance.studentName,
                mataKuliah = attendance.courseName,
                latitude = attendance.latitude,
                longitude = attendance.longitude,
                timestamp = attendance.dateTime,
                foto = photo
            )

            // Send to n8n webhook
            val result = n8nService.kirimAbsensi(absensiData)

            if (result.isSuccess && result.getOrNull() == true) {
                Log.d(TAG, "Successfully synced attendance ${attendance.id} to backend")
                Result.success(true)
            } else {
                Log.e(TAG, "Failed to sync attendance ${attendance.id}: ${result.exceptionOrNull()?.message}")
                Result.failure(result.exceptionOrNull() ?: Exception("Sync failed"))
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error syncing to backend: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all attendance history from local database
     */
    fun getAllAttendance(): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAllAttendance()
    }

    /**
     * Get attendance for specific student
     */
    fun getAttendanceByStudent(studentId: String): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAttendanceByStudent(studentId)
    }

    /**
     * Get pending attendance count
     */
    suspend fun getPendingAttendanceCount(): Int {
        return attendanceDao.getPendingAttendance().size
    }
}

