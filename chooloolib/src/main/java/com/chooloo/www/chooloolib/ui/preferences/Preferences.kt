package com.chooloo.www.chooloolib.ui.preferences

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AccountBox
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.AppLanguage
import com.chooloo.www.chooloolib.domain.enum.ContactOrder
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.chooloo.www.chooloolib.domain.model.ContactAccount
import com.chooloo.www.chooloolib.ui.common.Labels
import com.chooloo.www.chooloolib.ui.components.list.ItemList
import com.m3.designsystem.components.M3PalettePicker
import com.m3.designsystem.theme.palette.dynamic.extractTonalPalettesFromUserWallpaper

private enum class PreferenceSection(@StringRes val titleRes: Int) {
    APPEARANCE(R.string.pref_section_appearance),
    DIALER(R.string.pref_section_dialer),
    BLOCKING(R.string.pref_section_blocking),
    DATA(R.string.pref_section_data),
    ABOUT(R.string.pref_section_about),
}

private enum class PreferenceItem(
    val section: PreferenceSection,
    val icon: ImageVector,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int? = null,
    val isDialerOnly: Boolean = false,
) {
    THEME_MODE(PreferenceSection.APPEARANCE, Icons.Rounded.Palette, R.string.pref_title_theme_mode),
    LANGUAGE(PreferenceSection.APPEARANCE, Icons.Rounded.Language, R.string.pref_title_language),
    M3_DESIGN_SYSTEM(
        PreferenceSection.APPEARANCE,
        Icons.Rounded.AutoAwesome,
        R.string.pref_title_m3_design_system,
        R.string.explain_m3_design_system,
    ),
    M3_PALETTE(
        PreferenceSection.APPEARANCE,
        Icons.Rounded.Palette,
        R.string.pref_title_m3_palette,
    ),
    CONTACT_ORDER(
        PreferenceSection.APPEARANCE,
        Icons.Rounded.SortByAlpha,
        R.string.pref_title_contact_order,
    ),
    CONTACT_FILTER(
        PreferenceSection.APPEARANCE,
        Icons.Rounded.ManageAccounts,
        R.string.pref_title_contact_filter,
    ),
    DEFAULT_PAGE(
        PreferenceSection.DIALER,
        Icons.Rounded.Home,
        R.string.pref_title_default_page,
        isDialerOnly = true,
    ),
    GROUP_RECENTS_ENABLED(
        PreferenceSection.DIALER,
        Icons.AutoMirrored.Rounded.ViewList,
        R.string.pref_title_group_recents,
        isDialerOnly = true,
    ),
    DIALPAD_TONES_ENABLED(
        PreferenceSection.DIALER,
        Icons.Rounded.MusicNote,
        R.string.pref_title_dialpad_tones,
        isDialerOnly = true,
    ),
    DIALPAD_VIBRATE_ENABLED(
        PreferenceSection.DIALER,
        Icons.Rounded.Vibration,
        R.string.pref_title_dialpad_vibrate,
        isDialerOnly = true,
    ),
    SWIPE_TO_ANSWER_ENABLED(
        PreferenceSection.DIALER,
        Icons.Rounded.SwipeVertical,
        R.string.pref_title_swipe_to_answer,
        R.string.explain_swipe_to_answer,
        isDialerOnly = true,
    ),
    NUMBER_HIDDEN(
        PreferenceSection.DIALER,
        Icons.Rounded.VisibilityOff,
        R.string.pref_title_hide_number,
        R.string.explain_hide_number,
        isDialerOnly = true,
    ),
    CALLER_PHOTO_FULL_SCREEN(
        PreferenceSection.DIALER,
        Icons.Rounded.AccountBox,
        R.string.pref_title_caller_photo_full_screen,
        isDialerOnly = true,
    ),
    CLEAR_RECENTS(
        PreferenceSection.DIALER,
        Icons.Rounded.DeleteSweep,
        R.string.action_clear_recents,
        R.string.explain_clear_recents,
        isDialerOnly = true,
    ),
    FLIP_TO_SILENCE(
        PreferenceSection.DIALER,
        Icons.Rounded.ScreenRotation,
        R.string.pref_title_flip_to_silence,
        isDialerOnly = true,
    ),
    CLEAR_SPEED_DIAL(
        PreferenceSection.DIALER,
        Icons.Rounded.Speed,
        R.string.pref_title_clear_speed_dial,
        isDialerOnly = true,
    ),
    BLOCK_HIDDEN(
        PreferenceSection.BLOCKING,
        Icons.Rounded.VisibilityOff,
        R.string.pref_title_block_hidden,
        isDialerOnly = true,
    ),
    BLOCK_UNKNOWN(
        PreferenceSection.BLOCKING,
        Icons.Rounded.PersonOff,
        R.string.pref_title_block_unknown,
        isDialerOnly = true,
    ),
    MANAGE_BLOCKED(
        PreferenceSection.BLOCKING,
        Icons.Rounded.Block,
        R.string.pref_title_manage_blocked,
        isDialerOnly = true,
    ),
    STATS(
        PreferenceSection.DATA,
        Icons.Rounded.BarChart,
        R.string.pref_title_stats,
        isDialerOnly = true,
    ),
    BACKUP_EXPORT(
        PreferenceSection.DATA,
        Icons.Rounded.Upload,
        R.string.pref_title_backup_export,
        isDialerOnly = true,
    ),
    BACKUP_RESTORE(
        PreferenceSection.DATA,
        Icons.Rounded.Download,
        R.string.pref_title_backup_restore,
        isDialerOnly = true,
    ),
    RATE(PreferenceSection.ABOUT, Icons.Rounded.Star, R.string.pref_title_rate),
    EMAIL(PreferenceSection.ABOUT, Icons.Rounded.Email, R.string.pref_title_email),
    REPORT_BUGS(PreferenceSection.ABOUT, Icons.Rounded.BugReport, R.string.pref_title_report_bugs),
    DONATE(PreferenceSection.ABOUT, Icons.Rounded.Favorite, R.string.pref_title_donate),
}

@Composable
fun Preferences(
    defaultPage: Page,
    themeMode: ThemeMode,
    appLanguage: AppLanguage,
    isLanguagePickerAvailable: Boolean,
    isM3DesignSystemEnabled: Boolean,
    m3PaletteIndex: Int,
    contactOrder: ContactOrder,
    isContactFilterCustom: Boolean,
    contactAccounts: List<ContactAccount>,
    isGroupRecentsEnabled: Boolean,
    isDialpadTonesEnabled: Boolean,
    isDialpadVibrateEnabled: Boolean,
    isSwipeToAnswerEnabled: Boolean,
    isBlockHiddenEnabled: Boolean,
    isBlockUnknownEnabled: Boolean,
    isFlipToSilenceEnabled: Boolean,
    isNumberHidden: Boolean,
    isCallerPhotoFullScreen: Boolean,
    showDialerPreferences: Boolean,
    onDefaultPage: (Page) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onAppLanguage: (AppLanguage) -> Unit,
    onIsM3DesignSystemEnabled: (Boolean) -> Unit,
    onM3PaletteIndex: (Int) -> Unit,
    onContactOrder: (ContactOrder) -> Unit,
    onIsContactFilterCustom: (Boolean) -> Unit,
    onIsContactAccountVisible: (ContactAccount, Boolean) -> Unit,
    onIsGroupRecentsEnabled: (Boolean) -> Unit,
    onIsDialpadTonesEnabled: (Boolean) -> Unit,
    onIsDialpadVibrateEnabled: (Boolean) -> Unit,
    onIsSwipeToAnswerEnabled: (Boolean) -> Unit,
    onIsBlockHiddenEnabled: (Boolean) -> Unit,
    onIsBlockUnknownEnabled: (Boolean) -> Unit,
    onIsFlipToSilenceEnabled: (Boolean) -> Unit,
    onClearSpeedDialClick: () -> Unit,
    onStatsClick: () -> Unit,
    onBackupExportClick: () -> Unit,
    onBackupRestoreClick: () -> Unit,
    onIsNumberHidden: (Boolean) -> Unit,
    onIsCallerPhotoFullScreen: (Boolean) -> Unit,
    onManageBlockedClick: () -> Unit,
    onClearRecentsClick: () -> Unit,
    onRateClick: () -> Unit,
    onEmailClick: () -> Unit,
    onReportBugsClick: () -> Unit,
    onDonateClick: () -> Unit,
) {
    val isM3Available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    val preferences = PreferenceItem.entries.filter {
        (showDialerPreferences || !it.isDialerOnly) &&
            (isLanguagePickerAvailable || it != PreferenceItem.LANGUAGE) &&
            (isM3Available || it != PreferenceItem.M3_DESIGN_SYSTEM) &&
            ((isM3Available && isM3DesignSystemEnabled) || it != PreferenceItem.M3_PALETTE)
    }
    val sectionTitles = PreferenceSection.entries.associateWith { stringResource(it.titleRes) }

    ItemList(
        items = preferences,
        key = { it.name },
        header = { sectionTitles.getValue(it.section) },
        item = { preference ->
            val title = stringResource(preference.titleRes)
            val icon = preference.icon
            val description = preference.descriptionRes?.let { stringResource(it) }

            when (preference) {
                PreferenceItem.THEME_MODE -> ChoicePreferenceListItem(
                    icon = icon,
                    title = title,
                    values = ThemeMode.entries,
                    selectedValue = themeMode,
                    label = { stringResource(Labels.titleRes(it)) },
                    onValueSelected = onThemeMode,
                )

                PreferenceItem.LANGUAGE -> ChoicePreferenceListItem(
                    icon = icon,
                    title = title,
                    values = AppLanguage.entries,
                    selectedValue = appLanguage,
                    label = {
                        stringResource(
                            when (it) {
                                AppLanguage.SYSTEM -> R.string.language_system
                                AppLanguage.FRENCH -> R.string.language_french
                                AppLanguage.ENGLISH -> R.string.language_english
                            },
                        )
                    },
                    onValueSelected = onAppLanguage,
                )

                PreferenceItem.M3_DESIGN_SYSTEM -> SwitchPreferenceListItem(
                    icon,
                    title,
                    isM3DesignSystemEnabled,
                    onIsM3DesignSystemEnabled,
                    description,
                )

                PreferenceItem.M3_PALETTE -> M3PalettePicker(
                    palettes = extractTonalPalettesFromUserWallpaper(),
                    selectedIndex = m3PaletteIndex,
                    onSelected = onM3PaletteIndex,
                )

                PreferenceItem.CONTACT_ORDER -> ChoicePreferenceListItem(
                    icon = icon,
                    title = title,
                    values = ContactOrder.entries,
                    selectedValue = contactOrder,
                    label = { stringResource(Labels.titleRes(it)) },
                    onValueSelected = onContactOrder,
                )

                PreferenceItem.CONTACT_FILTER -> ContactFilterPreferenceListItem(
                    icon = icon,
                    title = title,
                    isCustom = isContactFilterCustom,
                    accounts = contactAccounts,
                    onIsCustom = onIsContactFilterCustom,
                    onIsAccountVisible = onIsContactAccountVisible,
                )

                PreferenceItem.DEFAULT_PAGE -> ChoicePreferenceListItem(
                    icon = icon,
                    title = title,
                    values = Page.entries,
                    selectedValue = defaultPage,
                    label = { stringResource(Labels.titleRes(it)) },
                    onValueSelected = onDefaultPage,
                )

                PreferenceItem.GROUP_RECENTS_ENABLED ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isGroupRecentsEnabled,
                        onIsGroupRecentsEnabled,
                    )

                PreferenceItem.DIALPAD_TONES_ENABLED ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isDialpadTonesEnabled,
                        onIsDialpadTonesEnabled,
                    )

                PreferenceItem.DIALPAD_VIBRATE_ENABLED ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isDialpadVibrateEnabled,
                        onIsDialpadVibrateEnabled,
                    )

                PreferenceItem.SWIPE_TO_ANSWER_ENABLED ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isSwipeToAnswerEnabled,
                        onIsSwipeToAnswerEnabled,
                        description,
                    )

                PreferenceItem.NUMBER_HIDDEN ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isNumberHidden,
                        onIsNumberHidden,
                        description,
                    )

                PreferenceItem.CALLER_PHOTO_FULL_SCREEN ->
                    SwitchPreferenceListItem(
                        icon,
                        title,
                        isCallerPhotoFullScreen,
                        onIsCallerPhotoFullScreen,
                    )

                PreferenceItem.BLOCK_HIDDEN -> SwitchPreferenceListItem(
                    icon,
                    title,
                    isBlockHiddenEnabled,
                    onIsBlockHiddenEnabled,
                )

                PreferenceItem.BLOCK_UNKNOWN -> SwitchPreferenceListItem(
                    icon,
                    title,
                    isBlockUnknownEnabled,
                    onIsBlockUnknownEnabled,
                )

                PreferenceItem.FLIP_TO_SILENCE -> SwitchPreferenceListItem(
                    icon,
                    title,
                    isFlipToSilenceEnabled,
                    onIsFlipToSilenceEnabled,
                )

                PreferenceItem.CLEAR_SPEED_DIAL -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onClearSpeedDialClick,
                )

                PreferenceItem.STATS -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onStatsClick,
                )

                PreferenceItem.BACKUP_EXPORT -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onBackupExportClick,
                )

                PreferenceItem.BACKUP_RESTORE -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onBackupRestoreClick,
                )

                PreferenceItem.MANAGE_BLOCKED -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onManageBlockedClick,
                )

                PreferenceItem.CLEAR_RECENTS -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onClearRecentsClick,
                )

                PreferenceItem.RATE -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onRateClick,
                )

                PreferenceItem.EMAIL -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onEmailClick,
                )

                PreferenceItem.REPORT_BUGS -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onReportBugsClick,
                )

                PreferenceItem.DONATE -> ActionPreferenceListItem(
                    icon,
                    title,
                    description,
                    onDonateClick,
                )
            }
        },
    )
}
