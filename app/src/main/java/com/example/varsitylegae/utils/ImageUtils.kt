package com.example.varsitylegae.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ImageUtils {
    fun compressImage(context: Context, uri: Uri): File? {
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null
        
        val fileName = "compressed_${System.currentTimeMillis()}.jpg"
        val compressedFile = File(context.cacheDir, fileName)
        
        return try {
            FileOutputStream(compressedFile).use { outputStream ->
                originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            }
            compressedFile
        } catch (e: Exception) {
            null
        }
    }
}
