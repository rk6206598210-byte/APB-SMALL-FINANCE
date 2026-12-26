package com.example.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SelfieStorage {
    private const val DIR_NAME = "selfies"

    private fun selfieDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun createSelfieFile(context: Context): File {
        val fileName = "selfie_${System.currentTimeMillis()}.jpg"
        return File(selfieDir(context), fileName)
    }

    fun uriForFile(context: Context, file: File): Uri {
        val authority = "${context.packageName}.fileprovider"
        return FileProvider.getUriForFile(context, authority, file)
    }

    suspend fun copyPickedImageToSelfie(context: Context, sourceUri: Uri): String? {
        return withContext(Dispatchers.IO) {
            runCatching {
                val dest = createSelfieFile(context)
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }
    }

    fun deleteSelfieFile(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
