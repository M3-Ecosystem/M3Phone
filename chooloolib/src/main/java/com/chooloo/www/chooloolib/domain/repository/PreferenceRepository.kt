package com.chooloo.www.chooloolib.domain.repository

import com.chooloo.www.chooloolib.domain.enum.ContactOrder
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.chooloo.www.chooloolib.domain.model.Settings
import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {
    val settings: Flow<Settings>

    suspend fun setDefaultPage(page: Page)
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setContactOrder(contactOrder: ContactOrder)
    suspend fun setIsGroupRecentsEnabled(isEnabled: Boolean)
    suspend fun setIsDialpadTonesEnabled(isEnabled: Boolean)
    suspend fun setIsDialpadVibrateEnabled(isEnabled: Boolean)
    suspend fun setIsSwipeToAnswerEnabled(isEnabled: Boolean)
    suspend fun setIsBlockHiddenEnabled(isEnabled: Boolean)
    suspend fun setIsBlockUnknownEnabled(isEnabled: Boolean)
    suspend fun setIsFlipToSilenceEnabled(isEnabled: Boolean)
    suspend fun setIsM3DesignSystemEnabled(isEnabled: Boolean)
    suspend fun setM3PaletteIndex(index: Int)
    suspend fun setSpeedDial(key: Char, number: String)
    suspend fun clearSpeedDial()
    suspend fun setIsNumberHidden(isHidden: Boolean)
    suspend fun setIsCallerPhotoFullScreen(isFullScreen: Boolean)
    suspend fun setIsContactFilterCustom(isCustom: Boolean)
}
