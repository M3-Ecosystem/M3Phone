package com.chooloo.www.koler.service

import android.Manifest.permission.READ_CONTACTS
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.koler.domain.usecase.ShouldBlockCall
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class ScreeningService : CallScreeningService() {
    @Inject lateinit var preferenceRepository: PreferenceRepository

    @Inject lateinit var shouldBlockCall: ShouldBlockCall

    private val scope: CoroutineScope = MainScope()

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }
        scope.launch {
            val number = callDetails.handle?.schemeSpecificPart.orEmpty()
            val isHidden = number.isBlank() ||
                callDetails.handlePresentation != TelecomManager.PRESENTATION_ALLOWED
            val isContact = if (isHidden) null else withContext(Dispatchers.IO) { find(number) }
            val isBlocked =
                shouldBlockCall(preferenceRepository.settings.first(), isHidden, isContact)
            val response = CallResponse.Builder()
                .setDisallowCall(isBlocked)
                .setRejectCall(isBlocked)
                .build()
            respondToCall(callDetails, response)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun find(number: String): Boolean? {
        if (checkSelfPermission(READ_CONTACTS) != PERMISSION_GRANTED) return null
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        return runCatching {
            contentResolver.query(uri, arrayOf(PhoneLookup._ID), null, null, null)
                ?.use { it.count > 0 }
        }.getOrNull()
    }
}
