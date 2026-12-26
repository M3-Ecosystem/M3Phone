package com.chooloo.www.chooloolib.ui.covers

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.chooloo.www.chooloolib.R

@Composable
fun CoverDialog(
    number: String,
    onDismiss: () -> Unit,
    viewModel: CoversViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val cover by remember(number) { viewModel.coverOf(number) }.collectAsStateWithLifecycle(null)
    val error by viewModel.error.collectAsStateWithLifecycle()
    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.onErrorShown()
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        it?.let { uri -> viewModel.onPicked(number, uri) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_cover)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.cover_explanation))
                cover?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(PREVIEW_RATIO)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                picker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            }) { Text(stringResource(R.string.cover_choose)) }
        },
        dismissButton = {
            DialogButtons(onDismiss, cover != null) { viewModel.onRemove(number) }
        },
    )
}

private const val PREVIEW_RATIO = 9f / 16f

@Composable
private fun DialogButtons(onDismiss: () -> Unit, hasCover: Boolean, onRemove: () -> Unit) {
    Row {
        if (hasCover) {
            TextButton(onClick = onRemove) { Text(stringResource(R.string.cover_remove)) }
        }
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
    }
}
