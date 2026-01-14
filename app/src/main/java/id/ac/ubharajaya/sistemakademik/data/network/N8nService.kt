package id.ac.ubharajaya.sistemakademik.data.network

import id.ac.ubharajaya.sistemakademik.data.model.AbsensiData
import id.ac.ubharajaya.sistemakademik.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class N8nService {

    suspend fun kirimAbsensi(data: AbsensiData): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val url = URL(ApiConfig.N8N_WEBHOOK_URL)
            val conn = url.openConnection() as HttpURLConnection

            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = ApiConfig.CONNECTION_TIMEOUT
            conn.readTimeout = ApiConfig.READ_TIMEOUT

            val json = JSONObject().apply {
                put("npm", data.npm)
                put("nama", data.nama)
                put("mata_kuliah", data.mataKuliah)
                put("latitude", data.latitude)
                put("longitude", data.longitude)
                put("timestamp", data.timestamp)
                put("foto_base64", ImageUtils.bitmapToBase64(data.foto))
            }

            conn.outputStream.use {
                it.write(json.toString().toByteArray())
            }

            val responseCode = conn.responseCode
            conn.disconnect()

            Result.success(responseCode == 200)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

