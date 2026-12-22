package com.chooloo.www.koler.device

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlipDetectorTest {
    private val detector = FlipDetector()

    @Test
    fun `turning the phone over is a flip, once`() {
        assertFalse(detector.onGravity(9.8f))
        assertTrue(detector.onGravity(-9.8f))
        assertFalse(detector.onGravity(-9.8f))
    }

    @Test
    fun `a phone already face down is not a flip`() {
        assertFalse(detector.onGravity(-9.8f))
    }
}
