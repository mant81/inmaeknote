package com.sschoi.inmaeknote.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageUtils {
    /**
     * Resizes and compresses a bitmap to stay within a target size and quality.
     */
    fun compressImage(bitmap: Bitmap, maxWidth: Int = 1024, maxHeight: Int = 1024, quality: Int = 80): Bitmap {
        var width = bitmap.width
        var height = bitmap.height

        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()
        if (width > height) {
            width = maxWidth
            height = (width / ratio).toInt()
        } else {
            height = maxHeight
            width = (height * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    /**
     * Saves a bitmap to the app's internal storage and returns the file path.
     */
    fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String? {
        val filename = "${UUID.randomUUID()}.jpg"
        val directory = File(context.filesDir, "business_cards")
        if (!directory.exists()) {
            directory.mkdirs()
        }

        val file = File(directory, filename)
        return try {
            val out = FileOutputStream(file)
            val compressedBitmap = compressImage(bitmap)
            compressedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            out.flush()
            out.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
