package com.chooloo.www.koler.device

/** Spots the phone being turned over, so one already lying face down is not a flip. */
class FlipDetector {
    private var wasFaceUp = false

    fun onGravity(z: Float): Boolean {
        if (z > FACE_UP) wasFaceUp = true
        val isFlipped = wasFaceUp && z < FACE_DOWN
        if (isFlipped) wasFaceUp = false
        return isFlipped
    }

    fun reset() {
        wasFaceUp = false
    }

    private companion object {
        const val FACE_UP = 6f
        const val FACE_DOWN = -8f
    }
}
