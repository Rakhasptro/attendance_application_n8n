package id.ac.ubharajaya.sistemakademik.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.*

object ImageUtils {
    fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Save bitmap to internal storage and return file path
     */
    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap, filename: String = UUID.randomUUID().toString()): String {
        val directory = File(context.filesDir, "attendance_photos")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val file = File(directory, "$filename.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }

        return file.absolutePath
    }

    /**
     * Load bitmap from internal storage
     */
    fun loadBitmapFromInternalStorage(path: String): Bitmap? {
        return try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Delete image file from internal storage
     */
    fun deleteImageFile(path: String): Boolean {
        return try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}


