package com.chooloo.www.koler.ui.call

import android.app.Activity
import android.content.ContextWrapper
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.core.view.WindowCompat
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing
import com.chooloo.www.koler.domain.enum.CallsState

@Composable
fun CallContent(
    callerName: String,
    number: String?,
    company: String?,
    avatarName: String?,
    status: String?,
    phoneAccountLabel: String?,
    callerPhotoUri: String?,
    isSpam: Boolean,
    fullScreenPhotoUri: String?,
    callsState: CallsState,
    actions: List<CallAction>,
    onActionClick: (CallActionType) -> Unit,
    callId: String?,
    isSwipeToAnswerEnabled: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onHangup: () -> Unit,
    onManage: () -> Unit,
    onQuickReply: (() -> Unit)?,
    note: String?,
) {
    var isPhotoLoaded by remember(fullScreenPhotoUri) { mutableStateOf(false) }
    val isOverPhoto = fullScreenPhotoUri != null && isPhotoLoaded
    LightSystemBarIcons(isOverPhoto)
    val colors = MaterialTheme.colorScheme
    val contentColors = if (isOverPhoto) {
        colors.copy(
            onSurface = Color.White,
            onBackground = Color.White,
            onSurfaceVariant = Color.White.copy(alpha = ON_PHOTO_SECONDARY_ALPHA),
        )
    } else {
        colors
    }

    Box(modifier = Modifier.fillMaxSize()) {
        fullScreenPhotoUri?.let { CallerPhotoBackground(it, onLoaded = { isPhotoLoaded = true }) }

        MaterialTheme(colorScheme = contentColors) {
            CompositionLocalProvider(
                LocalContentColor provides
                    if (isOverPhoto) Color.White else LocalContentColor.current,
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(Spacing.Screen),
                ) {
                    val header = @Composable {
                        CallerHeader(
                            callerName,
                            number,
                            company,
                            avatarName,
                            status,
                            phoneAccountLabel,
                            callerPhotoUri,
                            isSpam,
                            isAvatarShown = !isPhotoLoaded,
                        )
                    }
                    // One group, anchored at the bottom: the controls stay within thumb reach and
                    // the message button sits right above them.
                    val buttons = @Composable {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
                        ) {
                            if (callsState.hasActions) {
                                CallActions(actions = actions, onActionClick = onActionClick)
                            }
                            note?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (callsState == CallsState.INCOMING && onQuickReply != null) {
                                TextButton(
                                    onClick = onQuickReply,
                                    colors = if (isOverPhoto) {
                                        ButtonDefaults.textButtonColors(contentColor = Color.White)
                                    } else {
                                        ButtonDefaults.textButtonColors()
                                    },
                                ) {
                                    Text(stringResource(R.string.action_reply_by_message))
                                }
                            }
                            if (!callsState.isEnded) {
                                CallControls(
                                    callsState,
                                    callId,
                                    isSwipeToAnswerEnabled,
                                    onAccept,
                                    onDecline,
                                    onHangup,
                                    onManage,
                                )
                            }
                        }
                    }

                    val height = maxHeight
                    if (maxWidth > height) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.weight(1f),
                            ) {
                                header()
                            }
                            ScrollingColumn(minHeight = height, modifier = Modifier.weight(1f)) {
                                buttons()
                            }
                        }
                    } else {
                        ScrollingColumn(minHeight = height, modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.padding(top = Spacing.ExtraLarge)) { header() }
                            buttons()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollingColumn(minHeight: Dp, modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(vertical = Spacing.ExtraLarge),
    ) {
        content()
    }
}

@Composable
private fun CallerHeader(
    name: String,
    number: String?,
    company: String?,
    avatarName: String?,
    status: String?,
    phoneAccountLabel: String?,
    photoUri: String?,
    isSpam: Boolean,
    isAvatarShown: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        if (isAvatarShown) {
            Avatar(name = avatarName, photoUri = photoUri, size = Sizes.AvatarLarge)
        }
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        number?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        company?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isSpam) {
            Text(
                text = stringResource(R.string.label_spam),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        status?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        phoneAccountLabel?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun callStatus(elapsedSeconds: Long?, stateLabel: String?): String? =
    elapsedSeconds?.let(DateUtils::formatElapsedTime) ?: stateLabel

private const val ON_PHOTO_SECONDARY_ALPHA = 0.8f

/** White system bar icons while a photo fills the screen, restored afterwards. */
@Composable
private fun LightSystemBarIcons(isEnabled: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode || !isEnabled) return
    DisposableEffect(Unit) {
        var context = view.context
        while (context is ContextWrapper && context !is Activity) context = context.baseContext
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNavigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            previousStatus?.let { controller?.isAppearanceLightStatusBars = it }
            previousNavigation?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }
}
