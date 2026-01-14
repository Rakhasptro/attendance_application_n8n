package id.ac.ubharajaya.sistemakademik.data.model

import android.graphics.Bitmap

data class AbsensiData(
    val npm: String,
    val nama: String,
    val mataKuliah: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val foto: Bitmap
)

