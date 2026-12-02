package com.nutritrack.app.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

enum class HealthConnectStatus {
    AVAILABLE,
    UPDATE_REQUIRED,
    NOT_SUPPORTED
}

data class HealthSyncSnapshot(
    val date: String,
    val steps: Int,
    val distanceMeters: Int,
    val activeCalories: Int,
    val exercises: List<SyncedExercise>
)

data class SyncedExercise(
    val externalId: String,
    val date: String,
    val title: String,
    val durationMinutes: Int,
    val caloriesBurned: Int
)

/**
 * Interoperability layer for Samsung Health and other fitness apps via Android Health Connect.
 * Always handles unavailable SDK, missing/revoked permissions, and empty data gracefully.
 */
@Singleton
class HealthConnectManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    )

    fun getStatus(): HealthConnectStatus = when (HealthConnectClient.getSdkStatus(context)) {
        HealthConnectClient.SDK_AVAILABLE -> HealthConnectStatus.AVAILABLE
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectStatus.UPDATE_REQUIRED
        else -> HealthConnectStatus.NOT_SUPPORTED
    }

    suspend fun getGrantedPermissions(): Set<String> {
        if (getStatus() != HealthConnectStatus.AVAILABLE) return emptySet()
        return runCatching {
            HealthConnectClient.getOrCreate(context).permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())
    }

    suspend fun hasStepPermission(): Boolean =
        getGrantedPermissions().contains(HealthPermission.getReadPermission(StepsRecord::class))

    suspend fun revokeAllPermissions() {
        if (getStatus() != HealthConnectStatus.AVAILABLE) return
        runCatching {
            HealthConnectClient.getOrCreate(context).permissionController.revokeAllPermissions()
        }
    }

    suspend fun readStepsInWindow(start: Instant, end: Instant): Int? {
        if (!hasStepPermission()) return null
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            )
            response[StepsRecord.COUNT_TOTAL]?.toInt()
        }.getOrNull()
    }

    suspend fun syncDate(date: LocalDate): HealthSyncSnapshot? {
        if (getStatus() != HealthConnectStatus.AVAILABLE) return null
        val granted = getGrantedPermissions()
        val canReadSteps = granted.contains(HealthPermission.getReadPermission(StepsRecord::class))
        if (!canReadSteps) return null

        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant()
        val end = if (date == LocalDate.now()) Instant.now() else date.plusDays(1).atStartOfDay(zone).toInstant()

        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val metrics = buildSet {
                add(StepsRecord.COUNT_TOTAL)
                if (granted.contains(HealthPermission.getReadPermission(DistanceRecord::class))) {
                    add(DistanceRecord.DISTANCE_TOTAL)
                }
                if (granted.contains(HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class))) {
                    add(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL)
                }
            }
            val agg = client.aggregate(
                AggregateRequest(metrics = metrics, timeRangeFilter = TimeRangeFilter.between(start, end))
            )
            val steps = agg[StepsRecord.COUNT_TOTAL]?.toInt() ?: 0
            val distance = agg[DistanceRecord.DISTANCE_TOTAL]?.inMeters?.toInt() ?: 0
            val activeKcal = agg[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories?.toInt() ?: 0

            val exercises = if (granted.contains(HealthPermission.getReadPermission(ExerciseSessionRecord::class))) {
                val res = client.readRecords(
                    ReadRecordsRequest(
                        recordType = ExerciseSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                res.records.map { rec ->
                    val mins = Duration.between(rec.startTime, rec.endTime).toMinutes().toInt().coerceAtLeast(1)
                    SyncedExercise(
                        externalId = rec.metadata.id,
                        date = date.toString(),
                        title = rec.title?.takeIf { it.isNotBlank() } ?: "Health Connect Workout",
                        durationMinutes = mins,
                        caloriesBurned = 0
                    )
                }
            } else {
                emptyList()
            }

            HealthSyncSnapshot(
                date = date.toString(),
                steps = steps,
                distanceMeters = distance,
                activeCalories = activeKcal,
                exercises = exercises
            )
        }.getOrNull()
    }

    fun openHealthConnectSettingsIntent(): Intent {
        val intent = Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    fun playStoreHealthConnectIntent(): Intent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=com.google.android.apps.healthdata")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
