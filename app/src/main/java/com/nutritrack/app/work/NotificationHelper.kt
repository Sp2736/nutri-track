package com.nutritrack.app.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.nutritrack.app.MainActivity
import com.nutritrack.app.data.local.ReminderSettingsEntity
import com.nutritrack.app.domain.model.ReminderCategory
import java.time.LocalDate
import java.time.LocalTime

object NotificationHelper {

    fun createAllChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        ReminderCategory.entries.forEach { cat ->
            val channel = NotificationChannel(
                cat.channelId,
                cat.label,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Scheduled ${cat.label.lowercase()} from NutriTrack"
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isWithinAllowedWindow(
        settings: ReminderSettingsEntity,
        nowTime: LocalTime = LocalTime.now(),
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (!settings.enabled) return false
        val dayBit = 1 shl (today.dayOfWeek.value - 1)
        if ((settings.daysMask and dayBit) == 0) return false

        val hour = nowTime.hour
        val inQuietHours = if (settings.quietStartHour > settings.quietEndHour) {
            hour >= settings.quietStartHour || hour < settings.quietEndHour
        } else if (settings.quietStartHour < settings.quietEndHour) {
            hour in settings.quietStartHour until settings.quietEndHour
        } else {
            false
        }
        if (inQuietHours) return false

        return hour in settings.startHour..settings.endHour
    }

    fun show(context: Context, category: ReminderCategory, id: Int, title: String, message: String): Boolean {
        if (!hasNotificationPermission(context)) return false
        createAllChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, category.channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openPi)
            .setAutoCancel(true)
            .build()
        nm.notify(id, notification)
        return true
    }

    fun showHydrationNotification(
        context: Context,
        notifId: Int,
        slotId: Long,
        amountMl: Int,
        title: String,
        message: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createAllChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, "progress_water")
        }
        val openPi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val logIntent = Intent(context, HydrationActionReceiver::class.java).apply {
            action = HydrationActionReceiver.ACTION_LOG_HYDRATION
            putExtra(HydrationActionReceiver.EXTRA_SLOT_ID, slotId)
            putExtra(HydrationActionReceiver.EXTRA_NOTIF_ID, notifId)
            putExtra(HydrationActionReceiver.EXTRA_AMOUNT_ML, amountMl)
        }
        val logPi = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 1,
            logIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, HydrationActionReceiver::class.java).apply {
            action = HydrationActionReceiver.ACTION_SNOOZE_HYDRATION
            putExtra(HydrationActionReceiver.EXTRA_SLOT_ID, slotId)
            putExtra(HydrationActionReceiver.EXTRA_NOTIF_ID, notifId)
            putExtra(HydrationActionReceiver.EXTRA_AMOUNT_ML, amountMl)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            notifId * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderCategory.WATER.channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openPi)
            .addAction(0, "Logged (${amountMl} ml)", logPi)
            .addAction(0, "Remind me later", snoozePi)
            .addAction(0, "Open app", openPi)
            .setAutoCancel(true)
            .build()

        nm.notify(notifId, notification)
        return true
    }

    const val EXTRA_TARGET_TAB = "nutritrack_target_tab"
}
