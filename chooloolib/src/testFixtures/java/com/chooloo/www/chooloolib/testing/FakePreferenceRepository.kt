package com.chooloo.www.chooloolib.testing

import com.chooloo.www.chooloolib.domain.enum.ContactOrder
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePreferenceRepository(initial: Settings = Settings()) : PreferenceRepository {
    private val state = MutableStateFlow(initial)

    override val settings: Flow<Settings> = state

    override suspend fun setDefaultPage(page: Page) = state.update { it.copy(defaultPage = page) }

    override suspend fun setThemeMode(themeMode: ThemeMode) = state.update {
        it.copy(themeMode = themeMode)
    }

    override suspend fun setContactOrder(contactOrder: ContactOrder) = state.update {
        it.copy(contactOrder = contactOrder)
    }

    override suspend fun setIsGroupRecentsEnabled(isEnabled: Boolean) = state.update {
        it.copy(isGroupRecentsEnabled = isEnabled)
    }

    override suspend fun setIsDialpadTonesEnabled(isEnabled: Boolean) = state.update {
        it.copy(isDialpadTonesEnabled = isEnabled)
    }

    override suspend fun setIsDialpadVibrateEnabled(isEnabled: Boolean) =
        state.update { it.copy(isDialpadVibrateEnabled = isEnabled) }

    override suspend fun setIsSwipeToAnswerEnabled(isEnabled: Boolean) =
        state.update { it.copy(isSwipeToAnswerEnabled = isEnabled) }

    override suspend fun setIsM3DesignSystemEnabled(isEnabled: Boolean) =
        state.update { it.copy(isM3DesignSystemEnabled = isEnabled) }

    override suspend fun setM3PaletteIndex(index: Int) =
        state.update { it.copy(m3PaletteIndex = index) }

    override suspend fun setIsFlipToSilenceEnabled(isEnabled: Boolean) =
        state.update { it.copy(isFlipToSilenceEnabled = isEnabled) }

    override suspend fun setSpeedDial(key: Char, number: String) =
        state.update { it.copy(speedDial = it.speedDial + (key to number)) }

    override suspend fun clearSpeedDial() = state.update { it.copy(speedDial = emptyMap()) }

    override suspend fun setIsBlockHiddenEnabled(isEnabled: Boolean) =
        state.update { it.copy(isBlockHiddenEnabled = isEnabled) }

    override suspend fun setIsBlockUnknownEnabled(isEnabled: Boolean) =
        state.update { it.copy(isBlockUnknownEnabled = isEnabled) }

    override suspend fun setIsNumberHidden(isHidden: Boolean) =
        state.update { it.copy(isNumberHidden = isHidden) }

    override suspend fun setIsCallerPhotoFullScreen(isFullScreen: Boolean) =
        state.update { it.copy(isCallerPhotoFullScreen = isFullScreen) }

    override suspend fun setIsContactFilterCustom(isCustom: Boolean) = state.update {
        it.copy(isContactFilterCustom = isCustom)
    }
}
