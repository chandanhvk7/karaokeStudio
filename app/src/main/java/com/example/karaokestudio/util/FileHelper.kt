package com.example.karaokestudio.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

object FileHelper {

    fun getFileFromUri(context: Context, uri: Uri): File? {
        return try {
            // 1. Get the file name from the URI
            var fileName = "temp_audio_file.mp3" // Fallback name
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = it.getString(nameIndex)
                    }
                }
            }

            // 2. Create a temporary file in the app's cache directory
            val tempFile = File(context.cacheDir, fileName)

            // 3. Copy the data from the URI into our temporary file
            val inputStream = context.contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(tempFile)

            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }

            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}