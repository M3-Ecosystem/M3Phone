package com.chooloo.www.koler.ui.call

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.common.forceLtr
import com.chooloo.www.chooloolib.ui.components.BottomSheet
import com.chooloo.www.chooloolib.ui.components.DialpadNumber
import com.chooloo.www.chooloolib.ui.components.Keypad
import com.chooloo.www.chooloolib.ui.components.MessageToast
import com.chooloo.www.chooloolib.ui.components.list.ItemList
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.components.list.RadioListItem
import com.chooloo.www.chooloolib.ui.covers.CoversViewModel
import com.chooloo.www.chooloolib.ui.notes.NotesViewModel
import com.chooloo.www.koler.domain.enum.CallState
import com.chooloo.www.koler.domain.enum.CallsState
import com.chooloo.www.koler.ui.call.CallViewModel.Sheet
import com.chooloo.www.koler.ui.common.CallLabels

@Composable
fun CallScreen(
    runWhenUnlocked: (action: () -> Unit) -> Unit,
    callViewModel: CallViewModel = hiltViewModel(),
    notesViewModel: NotesViewModel = hiltViewModel(),
    coversViewModel: CoversViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by callViewModel.uiState.collectAsStateWithLifecycle()
    val call = uiState.call

    MessageToast(message = uiState.message, onShown = callViewModel::onMessageShown)

    BottomSheet(
        visible = uiState.sheet == Sheet.ADD_CALL,
        skipPartiallyExpanded = true,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        AddCallSheet(
            search = uiState.addCallSearch,
            onSearchOpen = callViewModel::onAddCallSearchOpen,
            onSearchChange = callViewModel::onAddCallSearchChange,
            onSearchClose = callViewModel::onAddCallSearchClose,
            onContactClick = callViewModel::onAddCallContactClick,
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.KEYPAD,
        skipPartiallyExpanded = true,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        Column {
            DialpadNumber(number = uiState.keypadValue)
            Keypad(onKeyClick = callViewModel::onKeypadKeyClick)
        }
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.MANAGE,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        CallsList(
            items = uiState.calls,
            onHangupCallClick = callViewModel::onHangupCall,
            onSeparateCallClick = callViewModel::onSeparateCall,
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.AUDIO_ROUTE,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        ItemList(
            items = uiState.audio.outputs,
            key = { it.bluetoothDevice?.id ?: it.route.name },
            item = { output ->
                RadioListItem(
                    title = output.bluetoothDevice?.name
                        ?: stringResource(CallLabels.labelRes(output.route)),
                    isSelected = output.isActive,
                ) {
                    callViewModel.onAudioOutputSelected(output)
                }
            },
        )
    }

    BottomSheet(
        visible = call?.state == CallState.SELECT_PHONE_ACCOUNT,
        onDismiss = callViewModel::onPhoneAccountDismiss,
    ) {
        ItemList(
            items = call?.phoneAccounts.orEmpty(),
            key = { it.id },
            item = { account ->
                ListItem(
                    title = account.label,
                    onClick = { callViewModel.onPhoneAccountSelected(account) },
                )
            },
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.QUICK_REPLY && uiState.callsState == CallsState.INCOMING,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        ItemList(
            items = stringArrayResource(R.array.quick_replies).toList(),
            key = { it },
            item = { message ->
                ListItem(title = message) { callViewModel.onQuickReplySelected(message) }
            },
        )
    }

    val number = call?.number.orEmpty()
    val note by remember(number) { notesViewModel.noteOf(number) }
        .collectAsStateWithLifecycle(null)
    // A cover chosen for this number wins over the contact photo, in every call state.
    val cover by remember(number) { coversViewModel.coverOf(number) }
        .collectAsStateWithLifecycle(null)

    CallContent(
        note = note.takeIf { number.isNotEmpty() },
        onQuickReply = callViewModel::onQuickReply.takeUnless { call?.number.isNullOrBlank() },
        callerName = call?.let { CallLabels.title(it, context) }
            ?: stringResource(R.string.caller_unknown),
        number = call?.number
            ?.takeIf { call.caller?.label != null && !call.isConference }
            ?.forceLtr(),
        company = call?.caller?.contact?.company?.takeUnless { call.isConference },
        status = callStatus(
            uiState.elapsedSeconds,
            call?.state?.let { stringResource(CallLabels.labelRes(it)) },
        ),
        phoneAccountLabel = call?.phoneAccount?.label,
        avatarName = call?.caller?.name?.takeUnless { call.isConference },
        callerPhotoUri = call?.caller?.contact?.photoUri,
        isSpam = call?.isSpam == true,
        fullScreenPhotoUri = cover.takeIf { call?.isConference != true }
            ?: uiState.fullScreenPhotoUri,
        callsState = uiState.callsState,
        actions = uiState.actions,
        onActionClick = { type ->
            if (type.requiresUnlock) {
                runWhenUnlocked { callViewModel.onCallActionClick(type) }
            } else {
                callViewModel.onCallActionClick(type)
            }
        },
        callId = call?.id,
        isSwipeToAnswerEnabled = uiState.isSwipeToAnswerEnabled,
        onAccept = { call?.let(callViewModel::onAnswerCall) },
        onDecline = { call?.let(callViewModel::onHangupCall) },
        onHangup = callViewModel::onHangup,
        onManage = callViewModel::onManage,
    )
}
