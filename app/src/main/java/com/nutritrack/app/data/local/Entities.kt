package com.nutritrack.app.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.nutritrack.app.domain.model.Micronutrients

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val age: Int = 25,
    val sex: String = "MALE",
    val heightCm: Float = 170f,
    val currentWeightKg: Float = 70f,
    val targetWeightKg: Float = 70f,
    val country: String = "India",
    val activityLevel: String = "LIGHTLY_ACTIVE",
    val fitnessGoal: String = "WEIGHT_MAINTENANCE",
    val weightPace: String = "MODERATE",
    val dietaryPreference: String = "BALANCED",
    val allergiesCsv: String = "",
    val exclusionsCsv: String = "",
    val customCalorieTarget: Int? = null,
    val customProteinG: Int? = null,
    val customCarbsG: Int? = null,
    val customFatG: Int? = null,
    val customFiberG: Int? = null,
    val customWaterMl: Int? = null,
    val stepGoal: Int = 8000,
    val strideLengthMeters: Float = 0.75f,
    val addExerciseCaloriesToBudget: Boolean = false,
    val onboarded: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "goal_history", indices = [Index("recordedAtEpochMs")])
data class GoalHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordedAtEpochMs: Long = System.currentTimeMillis(),
    val fitnessGoal: String,
    val weightKg: Float,
    val targetWeightKg: Float,
    val calorieTarget: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val waterMl: Int
)

@Entity(
    tableName = "foods",
    indices = [Index("name"), Index("category"), Index("isCustom"), Index("isFavorite")]
)
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val mealType: String,
    val servingSizeLabel: String,
    val servingGrams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float = 0f,
    val sugarG: Float = 0f,
    val isVegetarian: Boolean = true,
    val isVegan: Boolean = false,
    val containsEgg: Boolean = false,
    val containsDairy: Boolean = false,
    val containsGluten: Boolean = false,
    val containsNuts: Boolean = false,
    val containsSoy: Boolean = false,
    val isSeafood: Boolean = false,
    val isMeat: Boolean = false,
    val isApproximate: Boolean = true,
    val provenance: String = "Estimated / USDA & IFCT reference",
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val lastUsedEpochMs: Long = 0L,
    val useCount: Int = 0,
    val cuisine: String = "General",
    val prepStyle: String = "Standard",
    @Embedded val micros: Micronutrients = Micronutrients()
)

@Entity(
    tableName = "meal_entries",
    indices = [Index("date"), Index("mealSlot")]
)
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealSlot: String,
    val foodId: Long? = null,
    val foodName: String,
    val servingLabel: String,
    val servings: Float,
    val grams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float = 0f,
    val sugarG: Float = 0f,
    @Embedded val micros: Micronutrients = Micronutrients(),
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val servings: Int = 1,
    val notes: String = "",
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recipeId")]
)
data class RecipeIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val foodId: Long? = null,
    val foodName: String,
    val servings: Float,
    val grams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float = 0f,
    val sugarG: Float = 0f,
    @Embedded val micros: Micronutrients = Micronutrients()
)

@Entity(tableName = "diet_plans", indices = [Index("dayOfWeek")])
data class DietPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dayOfWeek: Int = 0, // 0 = general daily plan, 1..7 = Mon..Sun
    val isRecurring: Boolean = false,
    val targetCalories: Int,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "diet_plan_meals",
    foreignKeys = [
        ForeignKey(
            entity = DietPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class DietPlanMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val mealSlot: String,
    val foodId: Long? = null,
    val foodName: String,
    val portionLabel: String,
    val servings: Float = 1f,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float = 0f
)

@Entity(tableName = "water_entries", indices = [Index("date")])
data class WaterEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val amountMl: Int,
    val beverageName: String = "Plain Water",
    val isPlainWater: Boolean = true,
    val source: String = "manual",
    val slotId: Long? = null,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "hydration_slots", indices = [Index("hour", "minute")])
data class HydrationSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val amountMl: Int,
    val anchorHabit: String,
    val enabled: Boolean = true,
    val isDefault: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "hydration_slot_logs",
    indices = [Index(value = ["date", "slotId"], unique = true)]
)
data class HydrationSlotLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val slotId: Long,
    val scheduledTimeLabel: String,
    val scheduledAmountMl: Int,
    val loggedAmountMl: Int,
    val completed: Boolean = true,
    val source: String = "manual",
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_entries", indices = [Index("date", unique = true)])
data class WeightEntryEntity(
    @PrimaryKey val date: String,
    val weightKg: Float,
    val note: String = "",
    val isWeeklyCheckIn: Boolean = false,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements", indices = [Index("date")])
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val waistCm: Float? = null,
    val chestCm: Float? = null,
    val hipsCm: Float? = null,
    val neckCm: Float? = null,
    val armsCm: Float? = null,
    val thighsCm: Float? = null,
    val calvesCm: Float? = null,
    val customLabel: String = "",
    val customValueCm: Float? = null
)

@Entity(tableName = "activity_entries", indices = [Index("date"), Index("externalId")])
data class ActivityEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val category: String,
    val name: String,
    val durationMinutes: Int,
    val intensity: String = "Moderate",
    val caloriesBurned: Int,
    val isEstimated: Boolean = true,
    val fromHealthConnect: Boolean = false,
    val externalId: String? = null,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "step_entries")
data class StepEntryEntity(
    @PrimaryKey val date: String,
    val steps: Int,
    val distanceMeters: Int,
    val isDistanceEstimated: Boolean = true,
    val activeMinutes: Int = 0,
    val isManualOverride: Boolean = false,
    val fromHealthConnect: Boolean = false,
    val syncedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminder_settings")
data class ReminderSettingsEntity(
    @PrimaryKey val category: String,
    val enabled: Boolean = true,
    val frequencyMinutes: Int = 90,
    val scheduledHour: Int = 9,
    val scheduledMinute: Int = 0,
    val startHour: Int = 8,
    val endHour: Int = 21,
    val quietStartHour: Int = 22,
    val quietEndHour: Int = 7,
    val daysMask: Int = 0b1111111 // Mon..Sun bitmask
)

@Entity(tableName = "notification_logs", indices = [Index("sentAtEpochMs")])
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val message: String,
    val sentAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAtEpochMs: Long = System.currentTimeMillis()
)
