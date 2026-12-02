package com.nutritrack.app.work

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.nutritrack.app.data.local.*
import com.nutritrack.app.domain.model.ReminderCategory
import com.nutritrack.app.health.HealthConnectManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class HydrationSlot(
    val index: Int,
    val hour: Int,
    val minute: Int,
    val timeLabel: String,
    val amountMl: Int,
    val amountLabel: String,
    val runningTotalLabel: String,
    val anchorHabit: String,
    val notificationMessage: String
)

object HydrationSchedule {
    val slots: List<HydrationSlot> = listOf(
        HydrationSlot(0, 8, 0, "8:00 AM", 500, "500 ml", "500 ml", "Immediately after waking up", "Good morning! Time to hydrate. Drink 500 ml of water to start your day."),
        HydrationSlot(1, 9, 30, "9:30 AM", 250, "250 ml", "750 ml", "With or shortly after breakfast", "Hydration check! Have 250 ml of water with or after breakfast."),
        HydrationSlot(2, 11, 0, "11:00 AM", 250, "250 ml", "1,000 ml", "Mid-morning work break", "Take a short break and drink 250 ml of water."),
        HydrationSlot(3, 12, 30, "12:30 PM", 250, "250 ml", "1,250 ml", "Before lunch", "Your pre-lunch hydration reminder: 250 ml of water."),
        HydrationSlot(4, 14, 0, "2:00 PM", 250, "250 ml", "1,500 ml", "Afternoon hydration", "Time to hydrate. Add another 250 ml to your daily progress."),
        HydrationSlot(5, 15, 30, "3:30 PM", 250, "250 ml", "1,750 ml", "Afternoon break", "Afternoon hydration break! Drink 250 ml of water."),
        HydrationSlot(6, 17, 0, "5:00 PM", 250, "250 ml", "2,000 ml", "End of standard workday", "Workday hydration check: 250 ml of water."),
        HydrationSlot(7, 18, 30, "6:30 PM", 250, "250 ml", "2,250 ml", "Early evening / walk", "Before your evening walk or workout, remember your 250 ml of water."),
        HydrationSlot(8, 20, 0, "8:00 PM", 150, "150 ml", "2,400 ml", "Alongside dinner", "Enjoy your dinner and remember your 150 ml hydration reminder."),
        HydrationSlot(9, 21, 30, "9:30 PM", 100, "100 ml", "2,500 ml", "Small final drink before winding down", "Your final hydration reminder: 100 ml of water before winding down.")
    )

    fun formatTime(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "%d:%02d %s".format(h12, minute, amPm)
    }

    fun defaultEntities(): List<HydrationSlotEntity> = slots.map { s ->
        HydrationSlotEntity(
            hour = s.hour,
            minute = s.minute,
            amountMl = s.amountMl,
            anchorHabit = s.anchorHabit,
            enabled = true,
            isDefault = true,
            sortOrder = s.index
        )
    }

    fun initialDelayMillis(hour: Int, minute: Int, now: LocalDateTime = LocalDateTime.now()): Long {
        val targetToday = now.toLocalDate().atTime(hour, minute)
        val next = if (targetToday.isAfter(now)) targetToday else targetToday.plusDays(1)
        return Duration.between(now, next).toMillis().coerceAtLeast(0L)
    }

    fun messageForSlot(slot: HydrationSlotEntity): String {
        val match = slots.firstOrNull { it.hour == slot.hour && it.minute == slot.minute }
        return if (match != null && match.amountMl == slot.amountMl) {
            match.notificationMessage
        } else {
            "${slot.anchorHabit.ifBlank { "Hydration check" }}: Drink ${slot.amountMl} ml of water."
        }
    }
}

@HiltWorker
class NutriReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val reminderDao: ReminderDao,
    private val hydrationDao: HydrationDao,
    private val healthConnect: HealthConnectManager
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val catName = inputData.getString(KEY_CATEGORY) ?: return Result.failure()
        val category = runCatching { ReminderCategory.valueOf(catName) }.getOrNull() ?: return Result.failure()
        val settings = reminderDao.getReminder(category.name) ?: return Result.success()

        if (category == ReminderCategory.WATER) {
            val slotId = inputData.getLong(KEY_WATER_SLOT_ID, -1L)
            val slot = if (slotId > 0) hydrationDao.getHydrationSlot(slotId) else null
            if (slot == null || !slot.enabled) return Result.success()
            val today = LocalDate.now().toString()
            if (hydrationDao.getSlotLog(today, slot.id) != null) return Result.success()

            val checkTime = LocalTime.of(slot.hour, slot.minute)
            if (!NotificationHelper.isWithinAllowedWindow(settings, nowTime = checkTime)) return Result.success()

            val title = "Hydration (${HydrationSchedule.formatTime(slot.hour, slot.minute)}) · ${slot.amountMl} ml"
            val body = HydrationSchedule.messageForSlot(slot)
            val notifId = 2000 + slot.id.toInt()
            val shown = NotificationHelper.showHydrationNotification(
                context = applicationContext,
                notifId = notifId,
                slotId = slot.id,
                amountMl = slot.amountMl,
                title = title,
                message = body
            )
            if (shown) {
                reminderDao.insertNotificationLog(
                    NotificationLogEntity(category = category.name, title = title, message = body)
                )
            }
            return Result.success()
        }

        if (!NotificationHelper.isWithinAllowedWindow(settings)) return Result.success()

        val (title, body) = when (category) {
            ReminderCategory.IDLE -> {
                val mins = settings.frequencyMinutes.coerceAtLeast(15)
                val recentSteps = healthConnect.readStepsInWindow(
                    Instant.now().minusSeconds(mins * 60L),
                    Instant.now()
                )
                if (recentSteps != null && recentSteps >= 100) return Result.success()
                "Time to Stretch Your Legs" to "You've been inactive for a while. Take a short walk!"
            }
            ReminderCategory.MEAL ->
                "Meal Check-in" to "Remember to log your meal and keep your macro tracking accurate."
            ReminderCategory.WEIGHT ->
                "Weekly Weight Check-in" to "Log your weight today to keep your trend chart up to date."
            ReminderCategory.DAILY_SUMMARY ->
                "Daily Nutrition Summary" to "Review today's calories, protein, and water intake in NutriTrack."
            ReminderCategory.STEP_GOAL ->
                "Step Goal Check" to "Check your daily steps and get in a quick evening walk if needed."
            ReminderCategory.WEEKLY_PROGRESS ->
                "Weekly Progress Review" to "Your weekly nutrition, weight, and hydration analytics are ready."
            ReminderCategory.WATER -> "" to ""
        }

        val shown = NotificationHelper.show(applicationContext, category, category.ordinal + 100, title, body)
        if (shown) {
            reminderDao.insertNotificationLog(
                NotificationLogEntity(category = category.name, title = title, message = body)
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_CATEGORY = "reminder_category"
        const val KEY_WATER_SLOT_ID = "water_slot_id"
    }
}

@AndroidEntryPoint
class HydrationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var hydrationDao: HydrationDao

    override fun onReceive(context: Context, intent: Intent) {
        val slotId = intent.getLongExtra(EXTRA_SLOT_ID, -1L)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        val nm = context.getSystemService(NotificationManager::class.java)
        if (notifId > 0) nm?.cancel(notifId)

        when (intent.action) {
            ACTION_LOG_HYDRATION -> {
                if (slotId <= 0L) return
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val slot = hydrationDao.getHydrationSlot(slotId)
                        if (slot != null) {
                            val today = LocalDate.now().toString()
                            val label = HydrationSchedule.formatTime(slot.hour, slot.minute)
                            hydrationDao.logHydrationSlotOnce(today, slot, label, "notification")
                        }
                    } finally {
                        pending.finish()
                    }
                }
            }
            ACTION_SNOOZE_HYDRATION -> {
                if (slotId <= 0L) return
                val snoozeReq = OneTimeWorkRequestBuilder<NutriReminderWorker>()
                    .setInitialDelay(15, TimeUnit.MINUTES)
                    .setInputData(
                        workDataOf(
                            NutriReminderWorker.KEY_CATEGORY to ReminderCategory.WATER.name,
                            NutriReminderWorker.KEY_WATER_SLOT_ID to slotId
                        )
                    )
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "nutritrack_water_snooze_$slotId",
                    ExistingWorkPolicy.REPLACE,
                    snoozeReq
                )
            }
        }
    }

    companion object {
        const val ACTION_LOG_HYDRATION = "com.nutritrack.app.ACTION_LOG_HYDRATION"
        const val ACTION_SNOOZE_HYDRATION = "com.nutritrack.app.ACTION_SNOOZE_HYDRATION"
        const val EXTRA_SLOT_ID = "extra_slot_id"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_AMOUNT_ML = "extra_amount_ml"
    }
}

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderDao: ReminderDao
    @Inject lateinit var hydrationDao: HydrationDao

    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reminders = ReminderCategory.entries.mapNotNull { reminderDao.getReminder(it.name) }
                val slots = hydrationDao.getHydrationSlots()
                ReminderScheduler.scheduleAll(context, reminders, slots)
            } finally {
                pending.finish()
            }
        }
    }
}

object ReminderScheduler {
    fun scheduleAll(
        context: Context,
        reminders: List<ReminderSettingsEntity>,
        hydrationSlots: List<HydrationSlotEntity> = emptyList()
    ) {
        val wm = WorkManager.getInstance(context)
        reminders.forEach { r ->
            if (r.category == ReminderCategory.WATER.name) {
                wm.cancelUniqueWork("nutritrack_reminder_${r.category}")
                hydrationSlots.forEach { slot ->
                    val slotWorkName = "nutritrack_water_slot_${slot.id}"
                    if (!r.enabled || !slot.enabled) {
                        wm.cancelUniqueWork(slotWorkName)
                    } else {
                        val delayMs = HydrationSchedule.initialDelayMillis(slot.hour, slot.minute)
                        val req = PeriodicWorkRequestBuilder<NutriReminderWorker>(24, TimeUnit.HOURS)
                            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                            .setInputData(
                                workDataOf(
                                    NutriReminderWorker.KEY_CATEGORY to r.category,
                                    NutriReminderWorker.KEY_WATER_SLOT_ID to slot.id
                                )
                            )
                            .build()
                        wm.enqueueUniquePeriodicWork(slotWorkName, ExistingPeriodicWorkPolicy.UPDATE, req)
                    }
                }
            } else {
                val workName = "nutritrack_reminder_${r.category}"
                if (!r.enabled) {
                    wm.cancelUniqueWork(workName)
                } else {
                    val intervalMinutes = r.frequencyMinutes.coerceAtLeast(15).toLong()
                    val req = PeriodicWorkRequestBuilder<NutriReminderWorker>(intervalMinutes, TimeUnit.MINUTES)
                        .setInputData(workDataOf(NutriReminderWorker.KEY_CATEGORY to r.category))
                        .build()
                    wm.enqueueUniquePeriodicWork(workName, ExistingPeriodicWorkPolicy.UPDATE, req)
                }
            }
        }
    }
}
