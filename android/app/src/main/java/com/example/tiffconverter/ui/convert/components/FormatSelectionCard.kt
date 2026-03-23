package com.example.tiffconverter.ui.convert.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tiffconverter.data.model.ConversionFormat

@Composable
fun FormatSelectionCard(
    selected: ConversionFormat,
    onFormatChanged: (ConversionFormat) -> Unit,
    quality: Int,
    onQualityChanged: (Int) -> Unit,
    lossless: Boolean,
    onLosslessChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("출력 형식", style = MaterialTheme.typography.titleSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ConversionFormat.entries.forEach { format ->
                    FilterChip(
                        selected = selected == format,
                        onClick = { onFormatChanged(format) },
                        label = { Text(format.label) },
                    )
                }
            }

            when (selected) {
                ConversionFormat.JPEG -> {
                    Text("품질: $quality", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = quality.toFloat(),
                        onValueChange = { onQualityChanged(it.toInt()) },
                        valueRange = 60f..100f,
                        steps = 39,
                    )
                }
                ConversionFormat.WEBP -> {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("무손실(Lossless)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = lossless,
                            onCheckedChange = onLosslessChanged,
                        )
                    }
                    if (!lossless) {
                        Text("품질: $quality", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = quality.toFloat(),
                            onValueChange = { onQualityChanged(it.toInt()) },
                            valueRange = 60f..100f,
                            steps = 39,
                        )
                    }
                }
            }
        }
    }
}
