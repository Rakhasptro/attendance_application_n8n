package id.ac.ubharajaya.sistemakademik.data.repository

import id.ac.ubharajaya.sistemakademik.data.model.AbsensiData
import id.ac.ubharajaya.sistemakademik.data.network.N8nService

class AbsensiRepository(
    private val n8nService: N8nService = N8nService()
) {

    suspend fun kirimAbsensi(data: AbsensiData): Result<Boolean> {
        return n8nService.kirimAbsensi(data)
    }
}

