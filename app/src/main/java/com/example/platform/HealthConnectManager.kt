package com.example.platform

import android.content.Context
import android.os.Build
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Length
import androidx.health.connect.client.units.Volume
import com.example.data.ActivityRecord
import com.example.data.ActivityType
import com.example.data.WorkoutSession
import java.time.Instant
import java.time.ZoneOffset

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(DistanceRecord::class),
        HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getWritePermission(HydrationRecord::class)
    )

    fun checkAvailability(): HealthConnectAvailability {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return HealthConnectAvailability.UNAVAILABLE
        return try {
            when (HealthConnectClient.getSdkStatus(context)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
                else -> HealthConnectAvailability.UNAVAILABLE
            }
        } catch (_: Exception) {
            HealthConnectAvailability.UNAVAILABLE
        }
    }

    fun getClientOrNull(): HealthConnectClient? {
        return if (checkAvailability() == HealthConnectAvailability.AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else null
    }

    suspend fun hasAllPermissions(): Boolean {
        val client = getClientOrNull() ?: return false
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredPermissions)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun syncActivity(activity: ActivityRecord): Result<Unit> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return Result.failure(IllegalStateException("Health Connect requires Android 8.0 or newer."))
        }
        val client = getClientOrNull()
            ?: return Result.failure(IllegalStateException("Health Connect is not available on this device. Export GPX/CSV below instead."))
        return try {
            val start = Instant.ofEpochMilli(activity.startedAtMillis.takeIf { it > 0 } ?: System.currentTimeMillis() - 1800_000L)
            val end = start.plusSeconds(activity.durationSeconds.coerceAtLeast(60L))
            val zone = ZoneOffset.systemDefault().rules.getOffset(start)
            val exerciseType = when (ActivityType.fromRaw(activity.type)) {
                ActivityType.RUN -> ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
                ActivityType.WALK -> ExerciseSessionRecord.EXERCISE_TYPE_WALKING
                ActivityType.CYCLE -> ExerciseSessionRecord.EXERCISE_TYPE_BIKING
            }
            val metadata = Metadata.manualEntry()
            val records = listOf(
                ExerciseSessionRecord(
                    startTime = start,
                    startZoneOffset = zone,
                    endTime = end,
                    endZoneOffset = zone,
                    exerciseType = exerciseType,
                    title = activity.title,
                    notes = activity.notes.ifBlank { null },
                    metadata = metadata
                ),
                DistanceRecord(
                    startTime = start,
                    startZoneOffset = zone,
                    endTime = end,
                    endZoneOffset = zone,
                    distance = Length.meters(activity.distanceMeters.coerceAtLeast(1.0)),
                    metadata = metadata
                ),
                TotalCaloriesBurnedRecord(
                    startTime = start,
                    startZoneOffset = zone,
                    endTime = end,
                    endZoneOffset = zone,
                    energy = Energy.kilocalories(activity.caloriesBurned.coerceAtLeast(1.0)),
                    metadata = metadata
                )
            )
            client.insertRecords(records)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncWorkout(workout: WorkoutSession): Result<Unit> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return Result.failure(IllegalStateException("Health Connect requires Android 8.0 or newer."))
        }
        val client = getClientOrNull()
            ?: return Result.failure(IllegalStateException("Health Connect is not installed or unavailable on this device."))
        return try {
            val end = Instant.now()
            val start = end.minusSeconds(workout.durationSeconds.coerceAtLeast(60L))
            val zone = ZoneOffset.systemDefault().rules.getOffset(start)
            val metadata = Metadata.manualEntry()
            val records = listOf(
                ExerciseSessionRecord(
                    startTime = start,
                    startZoneOffset = zone,
                    endTime = end,
                    endZoneOffset = zone,
                    exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                    title = workout.title,
                    metadata = metadata
                ),
                TotalCaloriesBurnedRecord(
                    startTime = start,
                    startZoneOffset = zone,
                    endTime = end,
                    endZoneOffset = zone,
                    energy = Energy.kilocalories(workout.caloriesBurned.coerceAtLeast(1.0)),
                    metadata = metadata
                )
            )
            client.insertRecords(records)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncHydrationMl(amountMl: Double): Result<Unit> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return Result.failure(IllegalStateException("Health Connect requires Android 8.0 or newer."))
        }
        val client = getClientOrNull()
            ?: return Result.failure(IllegalStateException("Health Connect is not available on this device."))
        return try {
            val now = Instant.now()
            val zone = ZoneOffset.systemDefault().rules.getOffset(now)
            val record = HydrationRecord(
                startTime = now.minusSeconds(10),
                startZoneOffset = zone,
                endTime = now,
                endZoneOffset = zone,
                volume = Volume.milliliters(amountMl.coerceAtLeast(1.0)),
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
