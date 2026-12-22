package com.chooloo.www.koler.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.chooloo.www.chooloolib.domain.enum.ContactOrder
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.domain.repository.ContactRepository
import com.chooloo.www.koler.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.chooloo.www.chooloolib.R as LibR

/** Up to four favourite contacts, one tap away from a call. */
@AndroidEntryPoint
class FavoritesWidget : AppWidgetProvider() {
    @Inject lateinit var contactRepository: ContactRepository

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val favorites = loadFavorites()
                appWidgetIds.forEach { id ->
                    appWidgetManager.updateAppWidget(id, views(context, favorites))
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun loadFavorites() = try {
        contactRepository.contacts("", ContactOrder.FIRST_NAME, false).first()
            .filter { it.isFavorite && !it.number.isNullOrBlank() }
            .take(SLOTS.size)
    } catch (error: SecurityException) {
        emptyList()
    }

    private fun views(context: Context, favorites: List<Contact>) =
        RemoteViews(context.packageName, R.layout.widget_favorites).also { views ->
            SLOTS.forEachIndexed { index, slot ->
                val contact = favorites.getOrNull(index)
                val text = when {
                    contact != null -> firstName(contact)
                    index == 0 -> context.getString(LibR.string.widget_no_favorites)
                    else -> ""
                }
                views.setTextViewText(slot, text)
                val number = contact?.number
                if (number != null) {
                    views.setOnClickPendingIntent(
                        slot,
                        PendingIntent.getActivity(
                            context,
                            index,
                            Intent(Intent.ACTION_CALL, Uri.fromParts("tel", number, null)),
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                        ),
                    )
                }
            }
        }

    private fun firstName(contact: Contact) =
        contact.name.orEmpty().substringBefore(' ').ifEmpty { contact.number.orEmpty() }

    private companion object {
        val SLOTS = listOf(R.id.slot1, R.id.slot2, R.id.slot3, R.id.slot4)
    }
}
