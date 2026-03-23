package com.example.tiffconverter.ui.convert.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tiffconverter.R

@Composable
fun FilePickerCard(
    selectedFilename: String?,
    onFilePicked: (uri: Uri, filename: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            // Resolve display name
            var filename: String? = null
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) filename = cursor.getString(idx)
                }
            }
            onFilePicked(uri, filename)
        }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = selectedFilename ?: stringResource(R.string.no_file_selected),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = {
                    // Accept TIFF MIME types and */* fallback (MIME type varies by device)
                    launcher.launch(arrayOf("image/tiff", "image/x-tiff", "*/*"))
                },
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(R.string.select_file))
            }
        }
    }
}
