package com.chooloo.www.koler.domain.usecase

import com.chooloo.www.chooloolib.domain.model.Settings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShouldBlockCallTest {
    private val shouldBlockCall = ShouldBlockCall()
    private val all = Settings(isBlockHiddenEnabled = true, isBlockUnknownEnabled = true)

    @Test
    fun `nothing is blocked by default`() {
        assertFalse(shouldBlockCall(Settings(), isHidden = true, isContact = false))
        assertFalse(shouldBlockCall(Settings(), isHidden = false, isContact = false))
    }

    @Test
    fun `hidden and unknown numbers are blocked when asked`() {
        assertTrue(shouldBlockCall(all, isHidden = true, isContact = null))
        assertTrue(shouldBlockCall(all, isHidden = false, isContact = false))
    }

    @Test
    fun `contacts and unreadable contacts are let through`() {
        assertFalse(shouldBlockCall(all, isHidden = false, isContact = true))
        assertFalse(shouldBlockCall(all, isHidden = false, isContact = null))
    }
}
