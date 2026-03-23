package com.example.tiffconverter.ui.convert

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiffconverter.data.model.ConversionFormat
import com.example.tiffconverter.data.model.ConversionState
import com.example.tiffconverter.data.repository.ConversionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class ConvertViewModel @Inject constructor(
    private val repository: ConversionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ConversionState>(ConversionState.Idle)
    val state: StateFlow<ConversionState> = _state.asStateFlow()

    private val _selectedUri = MutableStateFlow<Uri?>(null)
    val selectedUri: StateFlow<Uri?> = _selectedUri.asStateFlow()

    private val _selectedFilename = MutableStateFlow<String?>(null)
    val selectedFilename: StateFlow<String?> = _selectedFilename.asStateFlow()

    private val _format = MutableStateFlow(ConversionFormat.JPEG)
    val format: StateFlow<ConversionFormat> = _format.asStateFlow()

    private val _quality = MutableStateFlow(85)
    val quality: StateFlow<Int> = _quality.asStateFlow()

    private val _lossless = MutableStateFlow(false)
    val lossless: StateFlow<Boolean> = _lossless.asStateFlow()

    fun onFileSelected(uri: Uri, filename: String?) {
        _selectedUri.value = uri
        _selectedFilename.value = filename
        _state.value = ConversionState.Idle
    }

    fun onFormatChanged(format: ConversionFormat) {
        _format.value = format
    }

    fun onQualityChanged(quality: Int) {
        _quality.value = quality
    }

    fun onLosslessChanged(lossless: Boolean) {
        _lossless.value = lossless
    }

    fun convert() {
        val uri = _selectedUri.value ?: return
        repository.convert(
            fileUri = uri,
            format = _format.value,
            quality = _quality.value,
            lossless = _lossless.value,
        ).onEach { newState ->
            _state.value = newState
        }.launchIn(viewModelScope)
    }

    fun reset() {
        _state.value = ConversionState.Idle
    }
}
