package com.example.tiffconverter.ui.convert

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tiffconverter.R
import com.example.tiffconverter.ui.convert.components.FilePickerCard
import com.example.tiffconverter.ui.convert.components.FormatSelectionCard
import com.example.tiffconverter.ui.convert.components.ProgressSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: ConvertViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val selectedFilename by viewModel.selectedFilename.collectAsState()
    val selectedUri by viewModel.selectedUri.collectAsState()
    val format by viewModel.format.collectAsState()
    val quality by viewModel.quality.collectAsState()
    val lossless by viewModel.lossless.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FilePickerCard(
                selectedFilename = selectedFilename,
                onFilePicked = { uri, filename -> viewModel.onFileSelected(uri, filename) },
            )

            FormatSelectionCard(
                selected = format,
                onFormatChanged = viewModel::onFormatChanged,
                quality = quality,
                onQualityChanged = viewModel::onQualityChanged,
                lossless = lossless,
                onLosslessChanged = viewModel::onLosslessChanged,
            )

            ProgressSection(
                state = state,
                onConvertClicked = viewModel::convert,
                onRetryClicked = viewModel::reset,
                hasFileSelected = selectedUri != null,
            )
        }
    }
}
