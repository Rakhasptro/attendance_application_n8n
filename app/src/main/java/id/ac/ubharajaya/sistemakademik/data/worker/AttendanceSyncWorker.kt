package id.ac.ubharajaya.sistemakademik.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import id.ac.ubharajaya.sistemakademik.data.local.database.AppDatabase
import id.ac.ubharajaya.sistemakademik.data.local.entity.SyncStatus
import id.ac.ubharajaya.sistemakademik.data.network.N8nService
import id.ac.ubharajaya.sistemakademik.data.repository.AttendanceRepository
import id.ac.ubharajaya.sistemakademik.utils.NetworkUtils

class AttendanceSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val TAG = "AttendanceSyncWorker"
        const val WORK_NAME = "attendance_sync_work"
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting attendance sync...")

        // Check internet connection
        if (!NetworkUtils.isNetworkAvailable(applicationContext)) {
            Log.d(TAG, "No internet connection, skipping sync")
            return Result.retry()
        }

        return try {
            val database = AppDatabase.getDatabase(applicationContext)
            val attendanceDao = database.attendanceDao()
            val n8nService = N8nService()
            val repository = AttendanceRepository(applicationContext, attendanceDao, n8nService)

            // Get all pending attendance records
            val pendingAttendances = attendanceDao.getPendingAttendance()

            if (pendingAttendances.isEmpty()) {
                Log.d(TAG, "No pending attendance to sync")
                return Result.success()
            }

            Log.d(TAG, "Found ${pendingAttendances.size} pending attendance records")

            var successCount = 0
            var failCount = 0

            // Sync each pending attendance
            for (attendance in pendingAttendances) {
                val result = repository.syncAttendanceToBackend(attendance)

                if (result.isSuccess) {
                    // Update sync status to SYNCED
                    attendanceDao.updateSyncStatus(attendance.id, SyncStatus.SYNCED.name)
                    successCount++
                    Log.d(TAG, "Successfully synced attendance: ${attendance.id}")
                } else {
                    failCount++
                    Log.e(TAG, "Failed to sync attendance: ${attendance.id}")
                }
            }

            Log.d(TAG, "Sync completed: $successCount success, $failCount failed")

            // If all failed, retry later
            if (successCount == 0 && failCount > 0) {
                Result.retry()
            } else {
                Result.success()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error during sync: ${e.message}", e)
            Result.retry()
        }
    }
}

