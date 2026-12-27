package com.chooloo.www.chooloolib.domain.model

import com.chooloo.www.chooloolib.domain.enum.ContactOrder
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ThemeMode

data class Settings(
    val defaultPage: Page = Page.CONTACTS,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val contactOrder: ContactOrder = ContactOrder.FIRST_NAME,
    val isGroupRecentsEnabled: Boolean = false,
    val isDialpadTonesEnabled: Boolean = true,
    val isDialpadVibrateEnabled: Boolean = true,
    val isSwipeToAnswerEnabled: Boolean = true,
    val isBlockHiddenEnabled: Boolean = false,
    val isBlockUnknownEnabled: Boolean = false,
    val isFlipToSilenceEnabled: Boolean = false,
    val isM3DesignSystemEnabled: Boolean = false,
    val m3PaletteIndex: Int = 0,
    val speedDial: Map<Char, String> = emptyMap(),
    val isNumberHidden: Boolean = false,
    val isCallerPhotoFullScreen: Boolean = false,
    val isContactFilterCustom: Boolean = false,
)
