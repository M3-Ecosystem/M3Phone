package com.chooloo.www.chooloolib.ui.preferences

import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.AppLanguage
import com.chooloo.www.chooloolib.ui.common.rememberExternalActions
import com.chooloo.www.chooloolib.ui.components.ConfirmDialog
import com.chooloo.www.chooloolib.ui.components.MessageToast
import com.chooloo.www.chooloolib.ui.components.ScreenTopBar

@Composable
fun PreferencesScreen(
    showDialerPreferences: Boolean,
    viewModel: PreferencesViewModel = hiltViewModel(),
    backupViewModel: BackupViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    // Per-app languages are managed by the system from Android 13.
    val localeManager = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)
        } else {
            null
        }
    }
    var appLanguage by remember {
        mutableStateOf(
            AppLanguage.fromTags(localeManager?.applicationLocales?.toLanguageTags().orEmpty()),
        )
    }
    val backupResult by backupViewModel.result.collectAsStateWithLifecycle()
    LaunchedEffect(backupResult) {
        backupResult?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            backupViewModel.onResultShown()
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(backupViewModel::onExport) }
    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let(backupViewModel::onRestore) }
    var isStatsShown by rememberSaveable { mutableStateOf(false) }
    if (isStatsShown) StatsDialog(onDismiss = { isStatsShown = false })
    val externalActions = rememberExternalActions()
    val bugReportUrl = stringResource(R.string.app_bug_reporting_url)
    val donationUrl = stringResource(R.string.donation_link)
    val message by viewModel.message.collectAsStateWithLifecycle()
    val contactAccounts by viewModel.contactAccounts.collectAsStateWithLifecycle()
    MessageToast(message = message, onShown = viewModel::onMessageShown)
    val settings = viewModel.settings.collectAsStateWithLifecycle().value ?: return
    var isClearConfirming by rememberSaveable { mutableStateOf(false) }

    if (isClearConfirming) {
        ConfirmDialog(
            title = stringResource(R.string.action_clear_recents),
            text = stringResource(R.string.explain_clear_recents),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = viewModel::onClearRecentsClick,
            onDismiss = { isClearConfirming = false },
        )
    }

    Column {
        ScreenTopBar(title = stringResource(R.string.settings))
        Preferences(
            defaultPage = settings.defaultPage,
            themeMode = settings.themeMode,
            appLanguage = appLanguage,
            isM3DesignSystemEnabled = settings.isM3DesignSystemEnabled,
            m3PaletteIndex = settings.m3PaletteIndex,
            isLanguagePickerAvailable = localeManager != null,
            contactOrder = settings.contactOrder,
            isContactFilterCustom = settings.isContactFilterCustom,
            contactAccounts = contactAccounts,
            isGroupRecentsEnabled = settings.isGroupRecentsEnabled,
            isDialpadTonesEnabled = settings.isDialpadTonesEnabled,
            isDialpadVibrateEnabled = settings.isDialpadVibrateEnabled,
            isSwipeToAnswerEnabled = settings.isSwipeToAnswerEnabled,
            isBlockHiddenEnabled = settings.isBlockHiddenEnabled,
            isBlockUnknownEnabled = settings.isBlockUnknownEnabled,
            isFlipToSilenceEnabled = settings.isFlipToSilenceEnabled,
            isNumberHidden = settings.isNumberHidden,
            isCallerPhotoFullScreen = settings.isCallerPhotoFullScreen,
            showDialerPreferences = showDialerPreferences,
            onDefaultPage = viewModel::onDefaultPage,
            onThemeMode = viewModel::onThemeMode,
            onAppLanguage = { language ->
                appLanguage = language
                localeManager?.applicationLocales = LocaleList.forLanguageTags(language.tag)
            },
            onIsM3DesignSystemEnabled = viewModel::onIsM3DesignSystemEnabled,
            onM3PaletteIndex = viewModel::onM3PaletteIndex,
            onContactOrder = viewModel::onContactOrder,
            onIsContactFilterCustom = viewModel::onIsContactFilterCustom,
            onIsContactAccountVisible = viewModel::onIsContactAccountVisible,
            onIsGroupRecentsEnabled = viewModel::onIsGroupRecentsEnabled,
            onIsDialpadTonesEnabled = viewModel::onIsDialpadTonesEnabled,
            onIsDialpadVibrateEnabled = viewModel::onIsDialpadVibrateEnabled,
            onIsSwipeToAnswerEnabled = viewModel::onIsSwipeToAnswerEnabled,
            onIsBlockHiddenEnabled = viewModel::onIsBlockHiddenEnabled,
            onIsBlockUnknownEnabled = viewModel::onIsBlockUnknownEnabled,
            onIsFlipToSilenceEnabled = viewModel::onIsFlipToSilenceEnabled,
            onClearSpeedDialClick = viewModel::onClearSpeedDial,
            onStatsClick = { isStatsShown = true },
            onBackupExportClick = { exportLauncher.launch("m3phone-backup.json") },
            onBackupRestoreClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
            onIsNumberHidden = viewModel::onIsNumberHidden,
            onIsCallerPhotoFullScreen = viewModel::onIsCallerPhotoFullScreen,
            onManageBlockedClick = externalActions::openManageBlockedNumbers,
            onClearRecentsClick = { isClearConfirming = true },
            onRateClick = externalActions::openStoreListing,
            onEmailClick = externalActions::sendSupportEmail,
            onReportBugsClick = { externalActions.openUrl(bugReportUrl) },
            onDonateClick = { externalActions.openUrl(donationUrl) },
        )
    }
}
