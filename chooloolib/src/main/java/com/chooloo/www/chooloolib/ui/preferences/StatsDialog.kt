package com.chooloo.www.chooloolib.ui.preferences

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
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

@Composable
fun StatsDialog(onDismiss: () -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    var loaded by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf<CallStats?>(null) }
    LaunchedEffect(Unit) {
        stats = viewModel.load()
        loaded = true
    }
    if (!loaded) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pref_title_stats)) },
        text = {
            val current = stats
            if (current == null || current.total == 0) {
                Text(stringResource(R.string.stats_empty))
            } else {
                Column {
                    Text(
                        stringResource(
                            R.string.stats_calls,
                            current.total,
                            current.incoming,
                            current.outgoing,
                            current.missed,
                        ),
                    )
                    Text(
                        stringResource(
                            R.string.stats_talk_time,
                            DateUtils.formatElapsedTime(current.talkSeconds),
                        ),
                    )
                    Text(stringResource(R.string.stats_top))
                    current.top.forEach { (name, count) -> Text("$name: $count") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) }
        },
    )
}
