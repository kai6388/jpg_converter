package com.example.tiffconverter.data.model

import android.net.Uri

sealed class ConversionState {
    data object Idle : ConversionState()
    data class Uploading(val progress: Float) : ConversionState()
    data object Converting : ConversionState()
    data class Downloading(val progress: Float) : ConversionState()
    data class Success(val savedDir: String, val fileCount: Int) : ConversionState()
    data class Error(val message: String) : ConversionState()
}
