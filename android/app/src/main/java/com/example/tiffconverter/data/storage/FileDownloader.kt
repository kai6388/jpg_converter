package com.example.tiffconverter.data.storage

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Saves converted files from a ZIP response directly to Downloads/TiffConverter/.
 * The user never interacts with the ZIP — files are extracted and saved individually.
 */
@Singleton
class FileDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val outputSubDir = "TiffConverter"

    /**
     * Extract all entries from [zipStream] and save each to Downloads/TiffConverter/.
     * Returns the number of files saved.
     */
    fun extractAndSave(zipStream: InputStream): Int {
        var count = 0
        ZipInputStream(zipStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    saveFile(entry.name, zis)
                    count++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return count
    }

    private fun saveFile(filename: String, inputStream: InputStream) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStore(filename, inputStream)
        } else {
            saveLegacy(filename, inputStream)
        }
    }

    private fun saveViaMediaStore(filename: String, inputStream: InputStream) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, mimeTypeFor(filename))
            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$outputSubDir")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("MediaStore insert returned null for $filename")

        resolver.openOutputStream(uri)!!.use { out ->
            inputStream.copyTo(out)
        }

        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }

    @Suppress("DEPRECATION")
    private fun saveLegacy(filename: String, inputStream: InputStream) {
        val dir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            outputSubDir,
        )
        dir.mkdirs()
        File(dir, filename).outputStream().use { out ->
            inputStream.copyTo(out)
        }
    }

    private fun mimeTypeFor(filename: String): String = when {
        filename.endsWith(".jpg", ignoreCase = true) ||
                filename.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
        filename.endsWith(".webp", ignoreCase = true) -> "image/webp"
        else -> "application/octet-stream"
    }

    fun outputPath(): String = "${Environment.DIRECTORY_DOWNLOADS}/$outputSubDir"
}
