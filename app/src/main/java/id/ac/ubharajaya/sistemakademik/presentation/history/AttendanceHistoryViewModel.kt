package id.ac.ubharajaya.sistemakademik.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ubharajaya.sistemakademik.data.local.entity.AttendanceEntity
import id.ac.ubharajaya.sistemakademik.data.repository.AttendanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class AttendanceHistoryState(
    val attendanceList: List<AttendanceEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val pendingCount: Int = 0
)

class AttendanceHistoryViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AttendanceHistoryState())
    val state: StateFlow<AttendanceHistoryState> = _state.asStateFlow()

    init {
        loadAttendanceHistory()
        loadPendingCount()
    }

    private fun loadAttendanceHistory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            try {
                repository.getAllAttendance().collect { attendanceList ->
                    _state.value = _state.value.copy(
                        attendanceList = attendanceList,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Gagal memuat riwayat: ${e.message}"
                )
            }
        }
    }

    private fun loadPendingCount() {
        viewModelScope.launch {
            try {
                val count = repository.getPendingAttendanceCount()
                _state.value = _state.value.copy(pendingCount = count)
            } catch (e: Exception) {
                // Ignore error for pending count
            }
        }
    }

    fun refreshHistory() {
        loadAttendanceHistory()
        loadPendingCount()
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        return sdf.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        return sdf.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale("id", "ID"))
        return sdf.format(Date(timestamp))
    }
}

