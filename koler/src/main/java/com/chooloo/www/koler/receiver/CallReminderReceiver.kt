package com.chooloo.www.koler.receiver

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.chooloo.www.chooloolib.R as LibR
import com.chooloo.www.koler.R
import com.chooloo.www.koler.notification.MissedCallNotification

class CallReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val number = intent.getStringExtra(EXTRA_NUMBER) ?: return
        val name = intent.getStringExtra(EXTRA_NAME) ?: number
        when (intent.action) {
            ACTION_SCHEDULE -> schedule(context, number, name)
            ACTION_REMIND -> remind(context, number, name)
        }
    }

    // Inexact on purpose: no exact alarm permission is needed. A reboot drops the reminder.
    private fun schedule(context: Context, number: String, name: String) {
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + AlarmManager.INTERVAL_HOUR,
            intent(context, ACTION_REMIND, number, name),
        )
        NotificationManagerCompat.from(context)
            .cancel(MissedCallNotification.MISSED_CALL_ID)
    }

    @SuppressLint("MissingPermission")
    private fun remind(context: Context, number: String, name: String) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(
                CHANNEL_ID,
                NotificationManagerCompat.IMPORTANCE_HIGH,
            ).setName(context.getString(LibR.string.call_reminder_channel_name)).build(),
        )
        val dial = PendingIntent.getActivity(
            context,
            number.hashCode(),
            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                .setPackage(context.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_call_missed)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentTitle(context.getString(LibR.string.call_reminder_title, name))
            .setContentIntent(dial)
            .setAutoCancel(true)
            .build()
        manager.notify(number, REMINDER_ID, notification)
    }

    companion object {
        private const val ACTION_SCHEDULE = "schedule"
        private const val ACTION_REMIND = "remind"
        private const val EXTRA_NUMBER = "number"
        private const val EXTRA_NAME = "name"
        private const val CHANNEL_ID = "call_reminders"
        private const val REMINDER_ID = 1

        fun scheduleIntent(context: Context, number: String, name: String) =
            intent(context, ACTION_SCHEDULE, number, name)

        // The data makes each number's reminder a distinct PendingIntent.
        private fun intent(context: Context, action: String, number: String, name: String) =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, CallReminderReceiver::class.java)
                    .setAction(action)
                    .setData(Uri.fromParts("tel", number, null))
                    .putExtra(EXTRA_NUMBER, number)
                    .putExtra(EXTRA_NAME, name),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
