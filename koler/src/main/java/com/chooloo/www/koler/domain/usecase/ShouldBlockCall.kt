package com.chooloo.www.koler.domain.usecase

import com.chooloo.www.chooloolib.domain.model.Settings
import javax.inject.Inject

class ShouldBlockCall @Inject constructor() {
    /** [isContact] is null when the contacts could not be read: such a call is let through. */
    operator fun invoke(settings: Settings, isHidden: Boolean, isContact: Boolean?): Boolean =
        if (isHidden) {
            settings.isBlockHiddenEnabled
        } else {
            settings.isBlockUnknownEnabled && isContact == false
        }
}
