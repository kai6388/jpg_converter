package com.example.tiffconverter.ui.convert.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tiffconverter.R
import com.example.tiffconverter.data.model.ConversionState

@Composable
fun ProgressSection(
    state: ConversionState,
    onConvertClicked: () -> Unit,
    onRetryClicked: () -> Unit,
    hasFileSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (state) {
            is ConversionState.Idle -> {
                Button(
                    onClick = onConvertClicked,
                    enabled = hasFileSelected,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.convert))
                }
            }

            is ConversionState.Uploading -> {
                Text(stringResource(R.string.uploading))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("${(state.progress * 100).toInt()}%")
            }

            is ConversionState.Converting -> {
                Text(stringResource(R.string.converting))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            is ConversionState.Downloading -> {
                Text(stringResource(R.string.downloading))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            is ConversionState.Success -> {
                Text(
                    "완료! ${state.fileCount}개 파일 저장됨",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    "Downloads/TiffConverter/",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = onRetryClicked,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("새 파일 변환")
                }
            }

            is ConversionState.Error -> {
                Text(
                    state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = onRetryClicked,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}
