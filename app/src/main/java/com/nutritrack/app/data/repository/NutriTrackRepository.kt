package com.nutritrack.app.data.repository

import android.content.Context
import com.nutritrack.app.data.local.*
import com.nutritrack.app.data.prefs.UserPreferencesRepository
import com.nutritrack.app.domain.model.*
import com.nutritrack.app.health.HealthConnectManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class NutriTrackRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: NutriTrackDatabase,
    private val userDao: UserDao,
    private val foodDao: FoodDao,
    private val mealDao: MealDao,
    private val recipeDao: RecipeDao,
    private val dietPlanDao: DietPlanDao,
    private val hydrationDao: HydrationDao,
    private val bodyDao: BodyDao,
    private val activityDao: ActivityDao,
    private val reminderDao: ReminderDao,
    private val prefsRepo: UserPreferencesRepository,
    private val healthConnect: HealthConnectManager
) {
    // --- Profile & Goals ---
    fun observeProfile(): Flow<UserProfileEntity?> = userDao.observeProfile()
    fun observeGoalHistory(): Flow<List<GoalHistoryEntity>> = userDao.observeGoalHistory()

    suspend fun saveProfile(profile: UserProfileEntity, recordHistory: Boolean = true) {
        val updated = profile.copy(updatedAtEpochMs = System.currentTimeMillis())
        userDao.upsertProfile(updated)
        if (recordHistory) {
            val targets = computeTargetsFor(updated)
            userDao.insertGoalHistory(
                GoalHistoryEntity(
                    fitnessGoal = updated.fitnessGoal,
                    weightKg = updated.currentWeightKg,
                    targetWeightKg = updated.targetWeightKg,
                    calorieTarget = targets.calories,
                    proteinG = targets.proteinG,
                    carbsG = targets.carbsG,
                    fatG = targets.fatG,
                    waterMl = targets.waterMl
                )
            )
        }
    }

    fun computeTargetsFor(p: UserProfileEntity): NutritionTargets {
        val sex = runCatching { BiologicalSex.valueOf(p.sex) }.getOrDefault(BiologicalSex.MALE)
        val act = runCatching { ActivityLevel.valueOf(p.activityLevel) }.getOrDefault(ActivityLevel.LIGHTLY_ACTIVE)
        val goal = runCatching { FitnessGoal.valueOf(p.fitnessGoal) }.getOrDefault(FitnessGoal.WEIGHT_MAINTENANCE)
        val pace = runCatching { WeightPace.valueOf(p.weightPace) }.getOrDefault(WeightPace.MODERATE)
        val diet = runCatching { DietaryPreference.valueOf(p.dietaryPreference) }.getOrDefault(DietaryPreference.BALANCED)
        return NutritionCalculator.calculateTargets(
            sex = sex,
            weightKg = p.currentWeightKg,
            heightCm = p.heightCm,
            ageYears = p.age,
            activityLevel = act,
            goal = goal,
            pace = pace,
            dietaryPreference = diet,
            customCalorieOverride = p.customCalorieTarget,
            customProteinG = p.customProteinG,
            customCarbsG = p.customCarbsG,
            customFatG = p.customFatG,
            customFiberG = p.customFiberG,
            customWaterMl = p.customWaterMl
        )
    }

    // --- Seed & Food Database ---
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingNames = foodDao.getAllFoodNames().map { it.lowercase() }.toHashSet()
        val seedFoods = FoodSeedLoader.loadFromAssets(context)
        val missingFoods = seedFoods.filter { it.name.lowercase() !in existingNames }
        if (missingFoods.isNotEmpty()) {
            foodDao.insertFoods(missingFoods)
        }
        if (hydrationDao.countHydrationSlots() == 0) {
            hydrationDao.insertHydrationSlots(
                com.nutritrack.app.work.HydrationSchedule.defaultEntities()
            )
        }
        val defaultReminders = ReminderCategory.entries.map { cat ->
            ReminderSettingsEntity(
                category = cat.name,
                enabled = cat == ReminderCategory.WATER || cat == ReminderCategory.MEAL,
                frequencyMinutes = cat.defaultFrequencyMin,
                scheduledHour = cat.defaultHour
            )
        }
        reminderDao.insertRemindersIfMissing(defaultReminders)
    }

    fun observeAllFoods(): Flow<List<FoodEntity>> = foodDao.observeAllFoods()
    fun observeFavorites(): Flow<List<FoodEntity>> = foodDao.observeFavorites()
    fun observeCustomFoods(): Flow<List<FoodEntity>> = foodDao.observeCustomFoods()
    fun observeRecentFoods(): Flow<List<FoodEntity>> = foodDao.observeRecentFoods()
    fun observeFrequentFoods(): Flow<List<FoodEntity>> = foodDao.observeFrequentFoods()
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>> = foodDao.observeRecentSearches()

    suspend fun toggleFavorite(id: Long, favorite: Boolean) = foodDao.setFavorite(id, favorite)
    suspend fun saveSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.length >= 2) foodDao.saveSearchQuery(RecentSearchEntity(clean))
    }

    suspend fun addCustomFood(food: FoodEntity): Long = foodDao.insertFood(food.copy(isCustom = true, isApproximate = true))

    // --- Meal Logging ---
    fun observeMealsForDate(date: String): Flow<List<MealEntryEntity>> = mealDao.observeMealsForDate(date)
    fun observeDailySummaries(startDate: String, endDate: String): Flow<List<DayCaloriesSummary>> =
        mealDao.observeDailySummaries(startDate, endDate)

    suspend fun logFood(date: String, mealSlot: String, food: FoodEntity, servings: Float) {
        val safeServings = servings.coerceAtLeast(0.1f)
        val scaled = NutritionCalculator.scaleFood(
            calories = food.calories,
            proteinG = food.proteinG,
            carbsG = food.carbsG,
            fatG = food.fatG,
            fiberG = food.fiberG,
            sugarG = food.sugarG,
            sodiumMg = food.micros.sodiumMg,
            baseGrams = food.servingGrams,
            micros = food.micros,
            servings = safeServings
        )
        mealDao.insertMealEntry(
            MealEntryEntity(
                date = date,
                mealSlot = mealSlot,
                foodId = food.id,
                foodName = food.name,
                servingLabel = food.servingSizeLabel,
                servings = safeServings,
                grams = scaled.grams,
                calories = scaled.calories,
                proteinG = scaled.proteinG,
                carbsG = scaled.carbsG,
                fatG = scaled.fatG,
                fiberG = scaled.fiberG,
                sugarG = scaled.sugarG,
                micros = scaled.micronutrients
            )
        )
        if (food.id > 0) foodDao.recordFoodUsage(food.id)
    }

    suspend fun updateMealEntryServings(entry: MealEntryEntity, newServings: Float) {
        if (newServings <= 0f || entry.servings <= 0f) return
        val ratio = newServings / entry.servings
        mealDao.updateMealEntry(
            entry.copy(
                servings = newServings,
                grams = entry.grams * ratio,
                calories = (entry.calories * ratio).roundToInt(),
                proteinG = entry.proteinG * ratio,
                carbsG = entry.carbsG * ratio,
                fatG = entry.fatG * ratio,
                fiberG = entry.fiberG * ratio,
                sugarG = entry.sugarG * ratio,
                micros = entry.micros.scaled(ratio)
            )
        )
    }

    suspend fun deleteMealEntry(entry: MealEntryEntity) = mealDao.deleteMealEntry(entry)

    suspend fun copyMealsFromDate(sourceDate: String, targetDate: String) {
        val items = mealDao.getMealsForDate(sourceDate)
        items.forEach { item ->
            mealDao.insertMealEntry(
                item.copy(id = 0, date = targetDate, loggedAtEpochMs = System.currentTimeMillis())
            )
        }
    }

    // --- Recipes ---
    fun observeRecipes(): Flow<List<RecipeWithIngredients>> = recipeDao.observeRecipes()

    suspend fun saveRecipe(name: String, servings: Int, notes: String, ingredients: List<RecipeIngredientEntity>) {
        val id = recipeDao.insertRecipe(RecipeEntity(name = name, servings = servings.coerceAtLeast(1), notes = notes))
        recipeDao.insertIngredients(ingredients.map { it.copy(id = 0, recipeId = id) })
    }

    suspend fun logRecipe(date: String, mealSlot: String, recipe: RecipeWithIngredients, servingsEaten: Float) {
        val total = recipe.ingredients.fold(
            ScaledNutrition(0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, Micronutrients())
        ) { acc, ing ->
            ScaledNutrition(
                calories = acc.calories + ing.calories,
                proteinG = acc.proteinG + ing.proteinG,
                carbsG = acc.carbsG + ing.carbsG,
                fatG = acc.fatG + ing.fatG,
                fiberG = acc.fiberG + ing.fiberG,
                sugarG = acc.sugarG + ing.sugarG,
                sodiumMg = acc.sodiumMg + ing.micros.sodiumMg,
                grams = acc.grams + ing.grams,
                micronutrients = acc.micronutrients + ing.micros
            )
        }
        val perServing = NutritionCalculator.divideRecipePerServing(total, recipe.recipe.servings)
        val factor = servingsEaten.coerceAtLeast(0.25f)
        mealDao.insertMealEntry(
            MealEntryEntity(
                date = date,
                mealSlot = mealSlot,
                foodName = "${recipe.recipe.name} (Recipe)",
                servingLabel = "1 recipe serving",
                servings = factor,
                grams = perServing.grams * factor,
                calories = (perServing.calories * factor).roundToInt(),
                proteinG = perServing.proteinG * factor,
                carbsG = perServing.carbsG * factor,
                fatG = perServing.fatG * factor,
                fiberG = perServing.fiberG * factor,
                sugarG = perServing.sugarG * factor,
                micros = perServing.micronutrients.scaled(factor)
            )
        )
    }

    suspend fun deleteRecipe(recipe: RecipeEntity) = recipeDao.deleteRecipe(recipe)

    // --- Personalized Diet Planner ---
    fun observeDietPlans(): Flow<List<DietPlanWithMeals>> = dietPlanDao.observeDietPlans()

    fun isFoodAllowedForProfile(food: FoodEntity, profile: UserProfileEntity): Boolean {
        val diet = runCatching { DietaryPreference.valueOf(profile.dietaryPreference) }.getOrDefault(DietaryPreference.BALANCED)
        val dietOk = when (diet) {
            DietaryPreference.VEGAN -> food.isVegan
            DietaryPreference.VEGETARIAN -> food.isVegetarian && !food.containsEgg
            DietaryPreference.EGGETARIAN -> food.isVegetarian
            DietaryPreference.PESCATARIAN -> !food.isMeat
            DietaryPreference.KETO -> food.carbsG <= 15f
            DietaryPreference.LOW_CARB -> food.carbsG <= 25f
            else -> true
        }
        if (!dietOk) return false

        val allergies = (profile.allergiesCsv + "," + profile.exclusionsCsv)
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }

        for (term in allergies) {
            if (term in listOf("dairy", "milk", "lactose") && food.containsDairy) return false
            if (term in listOf("egg", "eggs") && food.containsEgg) return false
            if (term in listOf("gluten", "wheat") && food.containsGluten) return false
            if (term in listOf("nut", "nuts", "peanut", "peanuts", "almond") && food.containsNuts) return false
            if (term in listOf("soy", "soya") && food.containsSoy) return false
            if (term in listOf("seafood", "fish") && food.isSeafood) return false
            if (food.name.lowercase().contains(term)) return false
        }
        return true
    }

    suspend fun generateAndSaveDietPlan(
        profile: UserProfileEntity,
        foods: List<FoodEntity>,
        name: String,
        dayOfWeek: Int = 0,
        isRecurring: Boolean = false
    ) {
        val targets = computeTargetsFor(profile)
        val allowed = foods.filter { isFoodAllowedForProfile(it, profile) && it.calories > 20 }
        val pool = allowed.ifEmpty { foods.filter { it.calories > 20 } }
        val slots = listOf(
            MealSlot.BREAKFAST,
            MealSlot.MORNING_SNACK,
            MealSlot.LUNCH,
            MealSlot.HIGH_TEA,
            MealSlot.DINNER
        )

        val planId = dietPlanDao.insertPlan(
            DietPlanEntity(
                name = name,
                dayOfWeek = dayOfWeek,
                isRecurring = isRecurring,
                targetCalories = targets.calories
            )
        )

        val meals = slots.flatMap { slot ->
            val budget = (targets.calories * slot.calorieShare).roundToInt().coerceAtLeast(100)
            val candidates = pool
                .filter { it.mealType.equals(slot.label, ignoreCase = true) || it.calories <= budget }
                .sortedByDescending { it.proteinG }
                .shuffled()
            val chosen = candidates.firstOrNull { it.calories <= budget } ?: candidates.firstOrNull()
            if (chosen != null) {
                val servings = (budget.toFloat() / chosen.calories.coerceAtLeast(1)).coerceIn(0.5f, 2.0f)
                val roundedServings = ((servings * 2f).roundToInt() / 2f).coerceAtLeast(0.5f)
                listOf(
                    DietPlanMealEntity(
                        planId = planId,
                        mealSlot = slot.label,
                        foodId = chosen.id,
                        foodName = chosen.name,
                        portionLabel = "${roundedServings}x ${chosen.servingSizeLabel}",
                        servings = roundedServings,
                        calories = (chosen.calories * roundedServings).roundToInt(),
                        proteinG = chosen.proteinG * roundedServings,
                        carbsG = chosen.carbsG * roundedServings,
                        fatG = chosen.fatG * roundedServings,
                        fiberG = chosen.fiberG * roundedServings
                    )
                )
            } else emptyList()
        }
        dietPlanDao.insertPlanMeals(meals)
    }

    suspend fun replaceDietPlanMeal(meal: DietPlanMealEntity, replacement: FoodEntity, servings: Float = 1f) {
        val safeServings = servings.coerceAtLeast(0.5f)
        dietPlanDao.updatePlanMeal(
            meal.copy(
                foodId = replacement.id,
                foodName = replacement.name,
                portionLabel = "${safeServings}x ${replacement.servingSizeLabel}",
                servings = safeServings,
                calories = (replacement.calories * safeServings).roundToInt(),
                proteinG = replacement.proteinG * safeServings,
                carbsG = replacement.carbsG * safeServings,
                fatG = replacement.fatG * safeServings,
                fiberG = replacement.fiberG * safeServings
            )
        )
    }

    suspend fun deleteDietPlan(plan: DietPlanEntity) = dietPlanDao.deletePlan(plan)

    // --- Hydration ---
    fun observeWaterForDate(date: String): Flow<List<WaterEntryEntity>> = hydrationDao.observeWaterForDate(date)
    fun observeWaterTotalForDate(date: String): Flow<Int> = hydrationDao.observeWaterTotalForDate(date)
    fun observePlainWaterTotalForDate(date: String): Flow<Int> = hydrationDao.observePlainWaterTotalForDate(date)
    fun observeWaterRange(start: String, end: String): Flow<List<DayWaterSummary>> = hydrationDao.observeWaterRange(start, end)

    suspend fun addWater(
        date: String,
        amountMl: Int,
        beverageName: String = "Plain Water",
        isPlainWater: Boolean = true,
        source: String = "manual"
    ) {
        if (amountMl <= 0) return
        hydrationDao.insertWater(
            WaterEntryEntity(
                date = date,
                amountMl = amountMl,
                beverageName = beverageName,
                isPlainWater = isPlainWater,
                source = source
            )
        )
    }

    suspend fun updateWater(entry: WaterEntryEntity) = hydrationDao.updateWater(entry)

    suspend fun deleteWater(entry: WaterEntryEntity) = hydrationDao.deleteWater(entry)

    fun observeHydrationSlots(): Flow<List<HydrationSlotEntity>> = hydrationDao.observeHydrationSlots()
    fun observeSlotLogsForDate(date: String): Flow<List<HydrationSlotLogEntity>> = hydrationDao.observeSlotLogsForDate(date)
    suspend fun upsertHydrationSlot(slot: HydrationSlotEntity): Long = hydrationDao.upsertHydrationSlot(slot)
    suspend fun deleteHydrationSlot(slot: HydrationSlotEntity) = hydrationDao.deleteHydrationSlot(slot)
    suspend fun logHydrationSlot(date: String, slot: HydrationSlotEntity, source: String = "manual"): Boolean {
        val label = com.nutritrack.app.work.HydrationSchedule.formatTime(slot.hour, slot.minute)
        return hydrationDao.logHydrationSlotOnce(date, slot, label, source)
    }

    // --- Weight & Body Measurements ---
    fun observeWeights(): Flow<List<WeightEntryEntity>> = bodyDao.observeWeights()
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>> = bodyDao.observeMeasurements()

    suspend fun addWeight(date: String, weightKg: Float, note: String = "", isWeeklyCheckIn: Boolean = false) {
        if (weightKg <= 0f) return
        bodyDao.upsertWeight(WeightEntryEntity(date = date, weightKg = weightKg, note = note, isWeeklyCheckIn = isWeeklyCheckIn))
        userDao.getProfile()?.let { current ->
            userDao.upsertProfile(current.copy(currentWeightKg = weightKg, updatedAtEpochMs = System.currentTimeMillis()))
        }
    }

    suspend fun addMeasurement(entry: BodyMeasurementEntity) = bodyDao.insertMeasurement(entry)

    // --- Activity & Steps ---
    fun observeActivitiesForDate(date: String): Flow<List<ActivityEntryEntity>> = activityDao.observeActivitiesForDate(date)
    fun observeAllActivities(): Flow<List<ActivityEntryEntity>> = activityDao.observeAllActivities()
    fun observeActivitiesInRange(start: String, end: String): Flow<List<ActivityEntryEntity>> =
        activityDao.observeActivitiesInRange(start, end)

    fun observeStepsForDate(date: String): Flow<StepEntryEntity?> = activityDao.observeStepsForDate(date)
    fun observeStepsInRange(start: String, end: String): Flow<List<StepEntryEntity>> =
        activityDao.observeStepsInRange(start, end)

    suspend fun addManualActivity(entry: ActivityEntryEntity) = activityDao.insertActivity(entry)
    suspend fun deleteActivity(entry: ActivityEntryEntity) = activityDao.deleteActivity(entry)

    suspend fun saveManualSteps(date: String, steps: Int, strideMeters: Float = 0.75f) {
        if (steps < 0) return
        val dist = NutritionCalculator.estimateDistanceMeters(steps, strideMeters)
        activityDao.upsertSteps(
            StepEntryEntity(
                date = date,
                steps = steps,
                distanceMeters = dist,
                isDistanceEstimated = true,
                activeMinutes = (steps / 100).coerceAtLeast(0),
                isManualOverride = true,
                fromHealthConnect = false
            )
        )
    }

    suspend fun syncHealthConnectToday(strideMeters: Float = 0.75f): Boolean {
        val today = LocalDate.now()
        val snap = healthConnect.syncDate(today) ?: return false
        val existing = activityDao.getStepsForDate(snap.date)
        val finalSteps = if (existing?.isManualOverride == true && existing.steps > snap.steps) existing.steps else snap.steps
        val hasMeasuredDist = snap.distanceMeters > 0
        val finalDist = if (hasMeasuredDist) snap.distanceMeters else NutritionCalculator.estimateDistanceMeters(finalSteps, strideMeters)

        activityDao.upsertSteps(
            StepEntryEntity(
                date = snap.date,
                steps = finalSteps,
                distanceMeters = finalDist,
                isDistanceEstimated = !hasMeasuredDist,
                activeMinutes = (finalSteps / 100).coerceAtLeast(0),
                isManualOverride = false,
                fromHealthConnect = true
            )
        )

        snap.exercises.forEach { ex ->
            if (activityDao.countByExternalId(ex.externalId) == 0) {
                activityDao.insertActivity(
                    ActivityEntryEntity(
                        date = ex.date,
                        category = "Health Connect",
                        name = ex.title,
                        durationMinutes = ex.durationMinutes,
                        intensity = "Synced",
                        caloriesBurned = ex.caloriesBurned,
                        isEstimated = false,
                        fromHealthConnect = true,
                        externalId = ex.externalId
                    )
                )
            }
        }
        prefsRepo.setLastHealthSync(System.currentTimeMillis())
        return true
    }

    // --- Reminders ---
    fun observeReminders(): Flow<List<ReminderSettingsEntity>> = reminderDao.observeReminders()
    fun observeNotificationLogs(): Flow<List<NotificationLogEntity>> = reminderDao.observeNotificationLogs()
    suspend fun updateReminder(settings: ReminderSettingsEntity) = reminderDao.upsertReminder(settings)

    // --- Data Export & Reset ---
    suspend fun exportAllDataJson(): File = withContext(Dispatchers.IO) {
        val root = JSONObject()
        userDao.getProfile()?.let { p ->
            root.put(
                "profile",
                JSONObject().apply {
                    put("fullName", p.fullName)
                    put("age", p.age)
                    put("sex", p.sex)
                    put("heightCm", p.heightCm)
                    put("currentWeightKg", p.currentWeightKg)
                    put("targetWeightKg", p.targetWeightKg)
                    put("fitnessGoal", p.fitnessGoal)
                    put("dietaryPreference", p.dietaryPreference)
                    put("stepGoal", p.stepGoal)
                }
            )
        }
        val today = LocalDate.now().toString()
        val mealsArr = JSONArray()
        mealDao.getMealsForDate(today).forEach { m ->
            mealsArr.put(JSONObject().apply {
                put("date", m.date)
                put("mealSlot", m.mealSlot)
                put("foodName", m.foodName)
                put("calories", m.calories)
                put("proteinG", m.proteinG)
                put("carbsG", m.carbsG)
                put("fatG", m.fatG)
            })
        }
        root.put("todayMeals", mealsArr)
        root.put("exportedAtEpochMs", System.currentTimeMillis())

        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(outDir, "nutritrack_backup_${System.currentTimeMillis()}.json")
        outFile.writeText(root.toString(2))
        outFile
    }

    suspend fun resetAllUserData() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        prefsRepo.clearAll()
        ensureSeeded()
    }
}
