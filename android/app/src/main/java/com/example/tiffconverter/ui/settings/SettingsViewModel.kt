package com.example.tiffconverter.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiffconverter.data.repository.ConversionRepository
import com.example.tiffconverter.data.storage.SecurePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ConnectionTestState {
    data object Idle : ConnectionTestState()
    data object Testing : ConnectionTestState()
    data object Success : ConnectionTestState()
    data object Failure : ConnectionTestState()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: SecurePreferences,
    private val repository: ConversionRepository,
) : ViewModel() {

    private val _serverUrl = MutableStateFlow(prefs.serverUrl)
    val serverUrl: StateFlow<String> = _serverUrl.asStateFlow()

    private val _apiKey = MutableStateFlow(prefs.apiKey)
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val connectionState: StateFlow<ConnectionTestState> = _connectionState.asStateFlow()

    fun onServerUrlChanged(url: String) {
        _serverUrl.value = url
    }

    fun onApiKeyChanged(key: String) {
        _apiKey.value = key
    }

    fun save() {
        prefs.serverUrl = _serverUrl.value.trim()
        prefs.apiKey = _apiKey.value.trim()
    }

    fun testConnection() {
        save()
        viewModelScope.launch {
            _connectionState.value = ConnectionTestState.Testing
            _connectionState.value = if (repository.testConnection()) {
                ConnectionTestState.Success
            } else {
                ConnectionTestState.Failure
            }
        }
    }
}
