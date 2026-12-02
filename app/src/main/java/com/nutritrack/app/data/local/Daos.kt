package com.nutritrack.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class DayCaloriesSummary(
    val date: String,
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float,
    val totalFiber: Float
)

data class DayWaterSummary(
    val date: String,
    val totalMl: Int
)

data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val ingredients: List<RecipeIngredientEntity>
)

data class DietPlanWithMeals(
    @Embedded val plan: DietPlanEntity,
    @Relation(parentColumn = "id", entityColumn = "planId")
    val meals: List<DietPlanMealEntity>
)

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Insert
    suspend fun insertGoalHistory(history: GoalHistoryEntity)

    @Query("SELECT * FROM goal_history ORDER BY recordedAtEpochMs DESC LIMIT 30")
    fun observeGoalHistory(): Flow<List<GoalHistoryEntity>>
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY name ASC")
    fun observeAllFoods(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavorites(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE isCustom = 1 ORDER BY name ASC")
    fun observeCustomFoods(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE lastUsedEpochMs > 0 ORDER BY lastUsedEpochMs DESC LIMIT 20")
    fun observeRecentFoods(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE useCount > 0 ORDER BY useCount DESC LIMIT 20")
    fun observeFrequentFoods(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE id = :id")
    suspend fun getFoodById(id: Long): FoodEntity?

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun countFoods(): Int

    @Query("SELECT name FROM foods")
    suspend fun getAllFoodNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodEntity): Long

    @Update
    suspend fun updateFood(food: FoodEntity)

    @Query("UPDATE foods SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Long, fav: Boolean)

    @Query("UPDATE foods SET useCount = useCount + 1, lastUsedEpochMs = :ts WHERE id = :id")
    suspend fun recordFoodUsage(id: Long, ts: Long = System.currentTimeMillis())

    @Query("SELECT * FROM recent_searches ORDER BY searchedAtEpochMs DESC LIMIT 10")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearchQuery(entry: RecentSearchEntity)
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY loggedAtEpochMs ASC")
    fun observeMealsForDate(date: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY loggedAtEpochMs ASC")
    suspend fun getMealsForDate(date: String): List<MealEntryEntity>

    @Query(
        "SELECT date, SUM(calories) AS totalCalories, SUM(proteinG) AS totalProtein, " +
            "SUM(carbsG) AS totalCarbs, SUM(fatG) AS totalFat, SUM(fiberG) AS totalFiber " +
            "FROM meal_entries WHERE date BETWEEN :startDate AND :endDate " +
            "GROUP BY date ORDER BY date ASC"
    )
    fun observeDailySummaries(startDate: String, endDate: String): Flow<List<DayCaloriesSummary>>

    @Insert
    suspend fun insertMealEntry(entry: MealEntryEntity): Long

    @Update
    suspend fun updateMealEntry(entry: MealEntryEntity)

    @Delete
    suspend fun deleteMealEntry(entry: MealEntryEntity)
}

@Dao
interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY createdAtEpochMs DESC")
    fun observeRecipes(): Flow<List<RecipeWithIngredients>>

    @Insert
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert
    suspend fun insertIngredients(ingredients: List<RecipeIngredientEntity>)

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)
}

@Dao
interface DietPlanDao {
    @Transaction
    @Query("SELECT * FROM diet_plans ORDER BY dayOfWeek ASC, createdAtEpochMs DESC")
    fun observeDietPlans(): Flow<List<DietPlanWithMeals>>

    @Insert
    suspend fun insertPlan(plan: DietPlanEntity): Long

    @Insert
    suspend fun insertPlanMeals(meals: List<DietPlanMealEntity>)

    @Update
    suspend fun updatePlanMeal(meal: DietPlanMealEntity)

    @Delete
    suspend fun deletePlan(plan: DietPlanEntity)
}

@Dao
interface HydrationDao {
    @Query("SELECT * FROM water_entries WHERE date = :date ORDER BY loggedAtEpochMs DESC")
    fun observeWaterForDate(date: String): Flow<List<WaterEntryEntity>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_entries WHERE date = :date")
    fun observeWaterTotalForDate(date: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_entries WHERE date = :date AND isPlainWater = 1")
    fun observePlainWaterTotalForDate(date: String): Flow<Int>

    @Query(
        "SELECT date, SUM(amountMl) AS totalMl FROM water_entries " +
            "WHERE date BETWEEN :startDate AND :endDate GROUP BY date ORDER BY date ASC"
    )
    fun observeWaterRange(startDate: String, endDate: String): Flow<List<DayWaterSummary>>

    @Insert
    suspend fun insertWater(entry: WaterEntryEntity)

    @Update
    suspend fun updateWater(entry: WaterEntryEntity)

    @Delete
    suspend fun deleteWater(entry: WaterEntryEntity)

    @Query("SELECT * FROM hydration_slots ORDER BY hour ASC, minute ASC")
    fun observeHydrationSlots(): Flow<List<HydrationSlotEntity>>

    @Query("SELECT * FROM hydration_slots ORDER BY hour ASC, minute ASC")
    suspend fun getHydrationSlots(): List<HydrationSlotEntity>

    @Query("SELECT * FROM hydration_slots WHERE id = :id")
    suspend fun getHydrationSlot(id: Long): HydrationSlotEntity?

    @Query("SELECT COUNT(*) FROM hydration_slots")
    suspend fun countHydrationSlots(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydrationSlots(slots: List<HydrationSlotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHydrationSlot(slot: HydrationSlotEntity): Long

    @Delete
    suspend fun deleteHydrationSlot(slot: HydrationSlotEntity)

    @Query("SELECT * FROM hydration_slot_logs WHERE date = :date ORDER BY loggedAtEpochMs ASC")
    fun observeSlotLogsForDate(date: String): Flow<List<HydrationSlotLogEntity>>

    @Query("SELECT * FROM hydration_slot_logs WHERE date = :date AND slotId = :slotId LIMIT 1")
    suspend fun getSlotLog(date: String, slotId: Long): HydrationSlotLogEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSlotLog(log: HydrationSlotLogEntity): Long

    @Transaction
    suspend fun logHydrationSlotOnce(
        date: String,
        slot: HydrationSlotEntity,
        timeLabel: String,
        source: String
    ): Boolean {
        if (getSlotLog(date, slot.id) != null) return false
        val rowId = insertSlotLog(
            HydrationSlotLogEntity(
                date = date,
                slotId = slot.id,
                scheduledTimeLabel = timeLabel,
                scheduledAmountMl = slot.amountMl,
                loggedAmountMl = slot.amountMl,
                completed = true,
                source = source
            )
        )
        if (rowId <= 0L) return false
        insertWater(
            WaterEntryEntity(
                date = date,
                amountMl = slot.amountMl,
                beverageName = "Plain Water",
                isPlainWater = true,
                source = source,
                slotId = slot.id
            )
        )
        return true
    }
}

@Dao
interface BodyDao {
    @Query("SELECT * FROM weight_entries ORDER BY date ASC")
    fun observeWeights(): Flow<List<WeightEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeight(entry: WeightEntryEntity)

    @Delete
    suspend fun deleteWeight(entry: WeightEntryEntity)

    @Query("SELECT * FROM body_measurements ORDER BY date DESC, id DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert
    suspend fun insertMeasurement(entry: BodyMeasurementEntity)

    @Delete
    suspend fun deleteMeasurement(entry: BodyMeasurementEntity)
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_entries WHERE date = :date ORDER BY loggedAtEpochMs DESC")
    fun observeActivitiesForDate(date: String): Flow<List<ActivityEntryEntity>>

    @Query("SELECT * FROM activity_entries ORDER BY date DESC, loggedAtEpochMs DESC LIMIT 50")
    fun observeAllActivities(): Flow<List<ActivityEntryEntity>>

    @Query("SELECT * FROM activity_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun observeActivitiesInRange(startDate: String, endDate: String): Flow<List<ActivityEntryEntity>>

    @Query("SELECT COUNT(*) FROM activity_entries WHERE externalId = :externalId")
    suspend fun countByExternalId(externalId: String): Int

    @Insert
    suspend fun insertActivity(entry: ActivityEntryEntity)

    @Delete
    suspend fun deleteActivity(entry: ActivityEntryEntity)

    @Query("SELECT * FROM step_entries WHERE date = :date")
    fun observeStepsForDate(date: String): Flow<StepEntryEntity?>

    @Query("SELECT * FROM step_entries WHERE date = :date")
    suspend fun getStepsForDate(date: String): StepEntryEntity?

    @Query("SELECT * FROM step_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun observeStepsInRange(startDate: String, endDate: String): Flow<List<StepEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSteps(entry: StepEntryEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder_settings ORDER BY category ASC")
    fun observeReminders(): Flow<List<ReminderSettingsEntity>>

    @Query("SELECT * FROM reminder_settings WHERE category = :category")
    suspend fun getReminder(category: String): ReminderSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(settings: ReminderSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRemindersIfMissing(list: List<ReminderSettingsEntity>)

    @Insert
    suspend fun insertNotificationLog(log: NotificationLogEntity)

    @Query("SELECT * FROM notification_logs ORDER BY sentAtEpochMs DESC LIMIT 30")
    fun observeNotificationLogs(): Flow<List<NotificationLogEntity>>
}
