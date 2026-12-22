package com.chooloo.www.chooloolib.ui.notes

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.chooloo.www.chooloolib.R
import kotlinx.coroutines.flow.first

@Composable
fun NoteDialog(number: String, onDismiss: () -> Unit, viewModel: NotesViewModel = hiltViewModel()) {
    var note by remember(number) { mutableStateOf<String?>(null) }
    LaunchedEffect(number) { note = viewModel.noteOf(number).first().orEmpty() }
    val text = note ?: return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_note)) },
        text = { OutlinedTextField(value = text, onValueChange = { note = it.take(200) }) },
        confirmButton = {
            TextButton(onClick = {
                viewModel.save(number, text)
                onDismiss()
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
