package id.ac.ubharajaya.sistemakademik.data.local.dao

import androidx.room.*
import id.ac.ubharajaya.sistemakademik.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Query("SELECT * FROM attendance_history ORDER BY dateTime DESC")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_history WHERE syncStatus = 'PENDING' ORDER BY dateTime ASC")
    suspend fun getPendingAttendance(): List<AttendanceEntity>

    @Query("UPDATE attendance_history SET syncStatus = :status WHERE id = :attendanceId")
    suspend fun updateSyncStatus(attendanceId: String, status: String)

    @Query("SELECT * FROM attendance_history WHERE id = :attendanceId")
    suspend fun getAttendanceById(attendanceId: String): AttendanceEntity?

    @Query("DELETE FROM attendance_history WHERE id = :attendanceId")
    suspend fun deleteAttendance(attendanceId: String)

    @Query("SELECT COUNT(*) FROM attendance_history")
    suspend fun getAttendanceCount(): Int

    @Query("SELECT * FROM attendance_history WHERE studentId = :studentId ORDER BY dateTime DESC")
    fun getAttendanceByStudent(studentId: String): Flow<List<AttendanceEntity>>
}

