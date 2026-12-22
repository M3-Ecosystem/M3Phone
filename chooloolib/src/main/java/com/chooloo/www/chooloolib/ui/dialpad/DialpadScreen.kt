package com.chooloo.www.chooloolib.ui.dialpad

import android.Manifest
import android.content.Intent
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.common.rememberExternalActions
import com.chooloo.www.chooloolib.ui.components.MessageToast
import com.chooloo.www.chooloolib.ui.components.Permissioned

@Composable
fun DialpadScreen(dialpadViewModel: DialpadViewModel = hiltViewModel()) {
    val externalActions = rememberExternalActions()
    val uiState by dialpadViewModel.uiState.collectAsStateWithLifecycle()
    val suggestions by dialpadViewModel.suggestions.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val number = result.data?.data?.let { uri ->
            context.contentResolver
                .query(uri, arrayOf(Phone.NUMBER), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null }
        }
        dialpadViewModel.onSpeedDialPicked(number)
    }
    LaunchedEffect(uiState.speedDialKey) {
        if (uiState.speedDialKey != null) {
            picker.launch(Intent(Intent.ACTION_PICK, Phone.CONTENT_URI))
        }
    }

    MessageToast(message = uiState.message, onShown = dialpadViewModel::onMessageShown)

    Permissioned(
        permissions = listOf(Manifest.permission.CALL_PHONE),
        rationaleRes = R.string.permission_rationale_phone,
    ) {
        Dialpad(
            input = uiState.input,
            isHiddenCallOffered = uiState.isHiddenCallOffered,
            suggestions = suggestions,
            onSuggestionClick = dialpadViewModel::onSuggestionClick,
            onInputChange = dialpadViewModel::onInputChange,
            onCallClick = dialpadViewModel::onCallClick,
            onCallHiddenClick = dialpadViewModel::onCallHiddenClick,
            onDeleteClick = dialpadViewModel::onDeleteClick,
            onAddContactClick = { externalActions.createContact(uiState.input.text) },
            onDeleteLongClick = dialpadViewModel::onDeleteLongClick,
            onKeyClick = dialpadViewModel::onKeyClick,
            onKeyLongClick = dialpadViewModel::onKeyLongClick,
        )
    }
}
