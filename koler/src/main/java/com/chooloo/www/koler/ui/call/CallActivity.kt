package com.chooloo.www.koler.ui.call

import android.app.KeyguardManager
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.chooloo.www.chooloolib.ui.common.BaseActivity
import com.chooloo.www.koler.ui.call.CallViewModel.Sheet
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CallActivity : BaseActivity() {
    private val callViewModel: CallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showWhenLocked()
        if (savedInstanceState == null) showKeypadIfRequested(intent)
        finishWhenCallsEnd()
        setChoolooContent {
            CallScreen(callViewModel = callViewModel, runUnlocked = ::runUnlocked)
        }
    }

    override fun onStart() {
        super.onStart()
        callViewModel.onScreenShown()
    }

    override fun onStop() {
        val isScreenOn = getSystemService(PowerManager::class.java).isInteractive
        // The dialer opened by "Add call" must not come back over the lock screen.
        if (!isScreenOn && callViewModel.uiState.value.sheet == Sheet.ADD_CALL) {
            callViewModel.onSheetDismiss()
        }
        callViewModel.onScreenHidden(isScreenOn)
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        showKeypadIfRequested(intent)
    }

    override fun finish() {
        finishAndRemoveTask()
    }

    private fun finishWhenCallsEnd() {
        lifecycleScope.launch {
            callViewModel.awaitCallsEnded()
            finish()
        }
    }

    private fun showWhenLocked() {
        setShowWhenLocked(true)
        setTurnScreenOn(true)
    }

    private fun runUnlocked(action: () -> Unit) {
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (!keyguard.isKeyguardLocked) return action()
        keyguard.requestDismissKeyguard(
            this,
            object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() = action()
            },
        )
    }

    private fun showKeypadIfRequested(intent: Intent) {
        if (intent.getBooleanExtra(EXTRA_SHOW_DIALPAD, false)) callViewModel.onShowKeypad()
    }

    companion object {
        const val EXTRA_SHOW_DIALPAD = "show_dialpad"
    }
}
