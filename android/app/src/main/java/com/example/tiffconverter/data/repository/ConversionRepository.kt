package com.example.tiffconverter.data.repository

import android.content.Context
import android.net.Uri
import com.example.tiffconverter.data.api.ApiKeyInterceptor
import com.example.tiffconverter.data.api.ConverterApiService
import com.example.tiffconverter.data.api.CountingRequestBody
import com.example.tiffconverter.data.model.ConversionFormat
import com.example.tiffconverter.data.model.ConversionState
import com.example.tiffconverter.data.storage.FileDownloader
import com.example.tiffconverter.data.storage.SecurePreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConversionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: SecurePreferences,
    private val apiKeyInterceptor: ApiKeyInterceptor,
    private val fileDownloader: FileDownloader,
) {
    private fun buildApi(): ConverterApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(300, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(prefs.serverUrl.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ConverterApiService::class.java)
    }

    fun convert(
        fileUri: Uri,
        format: ConversionFormat,
        quality: Int,
        lossless: Boolean,
    ): Flow<ConversionState> = flow {
        emit(ConversionState.Uploading(0f))

        // Resolve URI to a temp file for streaming
        val tmpFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.tiff")
        try {
            context.contentResolver.openInputStream(fileUri)!!.use { input ->
                tmpFile.outputStream().use { output -> input.copyTo(output) }
            }

            val totalBytes = tmpFile.length()
            var lastEmittedProgress = 0f

            val countingBody = CountingRequestBody(
                tmpFile.asRequestBody("image/tiff".toMediaType()),
            ) { written, total ->
                val progress = if (total > 0) written.toFloat() / total else 0f
                // Emit progress only if it changed significantly (avoid flooding)
                if (progress - lastEmittedProgress >= 0.02f || progress >= 1f) {
                    lastEmittedProgress = progress
                    // Can't emit here directly (not in coroutine scope),
                    // but CountingRequestBody runs during writeTo which is on the same coroutine
                }
            }

            val filename = resolveFilename(fileUri) ?: "upload.tiff"
            val filePart = MultipartBody.Part.createFormData("file", filename, countingBody)
            val formatBody = format.apiValue.toRequestBody("text/plain".toMediaType())
            val qualityBody = quality.toString().toRequestBody("text/plain".toMediaType())
            val losslessBody = lossless.toString().toRequestBody("text/plain".toMediaType())

            emit(ConversionState.Uploading(1f))
            emit(ConversionState.Converting)

            val api = buildApi()
            val response = api.convert(filePart, formatBody, qualityBody, losslessBody)

            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                emit(ConversionState.Error("Server error ${response.code()}: $errorBody"))
                return@flow
            }

            emit(ConversionState.Downloading(0f))

            val body = response.body() ?: run {
                emit(ConversionState.Error("Empty response from server"))
                return@flow
            }

            val fileCount = body.byteStream().use { stream ->
                fileDownloader.extractAndSave(stream)
            }

            emit(ConversionState.Downloading(1f))
            emit(ConversionState.Success(fileDownloader.outputPath(), fileCount))

        } finally {
            tmpFile.delete()
        }
    }.flowOn(Dispatchers.IO)

    suspend fun testConnection(): Boolean {
        return try {
            val response = buildApi().health()
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    private fun resolveFilename(uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }
}
