package com.nutritrack.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutritrack.app.data.local.*
import com.nutritrack.app.data.prefs.AppPreferences
import com.nutritrack.app.data.prefs.UserPreferencesRepository
import com.nutritrack.app.data.repository.NutriTrackRepository
import com.nutritrack.app.domain.model.*
import com.nutritrack.app.health.HealthConnectManager
import com.nutritrack.app.health.HealthConnectStatus
import com.nutritrack.app.work.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class NutriTrackViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val repo: NutriTrackRepository,
    private val prefsRepo: UserPreferencesRepository,
    val healthConnect: HealthConnectManager
) : ViewModel() {

    val today: String = LocalDate.now().toString()
    private val thirtyDaysAgo: String = LocalDate.now().minusDays(29).toString()
    private val sevenDaysAgo: String = LocalDate.now().minusDays(6).toString()

    val selectedNutritionDate = MutableStateFlow(today)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedDateMeals = selectedNutritionDate.flatMapLatest { date ->
        repo.observeMealsForDate(date)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val profile: StateFlow<UserProfileEntity?> = repo.observeProfile()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isProfileLoaded = MutableStateFlow(false)

    val targets: StateFlow<NutritionTargets> = profile.map { p ->
        repo.computeTargetsFor(p ?: UserProfileEntity())
    }.stateIn(viewModelScope, SharingStarted.Eagerly, repo.computeTargetsFor(UserProfileEntity()))

    val goalHistory = repo.observeGoalHistory()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allFoods = repo.observeAllFoods().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val favoriteFoods = repo.observeFavorites().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val customFoods = repo.observeCustomFoods().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recentFoods = repo.observeRecentFoods().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val frequentFoods = repo.observeFrequentFoods().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val recentSearches = repo.observeRecentSearches().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val todayMeals = repo.observeMealsForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val monthlySummaries = repo.observeDailySummaries(thirtyDaysAgo, today)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recipes = repo.observeRecipes().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val dietPlans = repo.observeDietPlans().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val todayWaterEntries = repo.observeWaterForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val todayWaterTotal = repo.observeWaterTotalForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val todayPlainWater = repo.observePlainWaterTotalForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val weeklyWater = repo.observeWaterRange(sevenDaysAgo, today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val hydrationSlots = repo.observeHydrationSlots().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val todaySlotLogs = repo.observeSlotLogsForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val weights = repo.observeWeights().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val measurements = repo.observeMeasurements().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val todaySteps = repo.observeStepsForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val weeklySteps = repo.observeStepsInRange(sevenDaysAgo, today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val todayActivities = repo.observeActivitiesForDate(today).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val allActivities = repo.observeAllActivities().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val reminders = repo.observeReminders().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val notificationLogs = repo.observeNotificationLogs().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val healthConnectStatus = MutableStateFlow(HealthConnectStatus.NOT_SUPPORTED)
    val grantedHealthPermissions = MutableStateFlow<Set<String>>(emptySet())
    val statusMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            repo.observeProfile().first()
            isProfileLoaded.value = true
            refreshHealthConnectState()
        }
        viewModelScope.launch {
            combine(reminders, hydrationSlots) { rList, sList -> rList to sList }
                .collect { (rList, sList) ->
                    if (rList.isNotEmpty()) ReminderScheduler.scheduleAll(appContext, rList, sList)
                }
        }
    }

    fun clearStatusMessage() { statusMessage.value = null }

    fun computeTargetsFor(p: UserProfileEntity): NutritionTargets = repo.computeTargetsFor(p)

    fun saveProfile(p: UserProfileEntity, recordHistory: Boolean = true) = viewModelScope.launch {
        repo.saveProfile(p, recordHistory)
        statusMessage.value = "Profile and targets updated."
    }

    fun logFood(mealSlot: String, food: FoodEntity, servings: Float, date: String = selectedNutritionDate.value) = viewModelScope.launch {
        repo.logFood(date, mealSlot, food, servings)
        statusMessage.value = "Added ${food.name} to $mealSlot."
    }

    fun shiftNutritionDate(days: Long) {
        val current = runCatching { LocalDate.parse(selectedNutritionDate.value) }.getOrDefault(LocalDate.now())
        selectedNutritionDate.value = current.plusDays(days).toString()
    }

    fun duplicateMealEntry(entry: MealEntryEntity) = viewModelScope.launch {
        val food = entry.foodId?.let { id -> allFoods.value.firstOrNull { it.id == id } }
        if (food != null) {
            repo.logFood(entry.date, entry.mealSlot, food, entry.servings)
        } else {
            repo.addCustomFood(
                FoodEntity(
                    name = entry.foodName,
                    category = "Custom",
                    mealType = entry.mealSlot,
                    servingSizeLabel = entry.servingLabel,
                    servingGrams = entry.grams,
                    calories = entry.calories,
                    proteinG = entry.proteinG,
                    carbsG = entry.carbsG,
                    fatG = entry.fatG,
                    fiberG = entry.fiberG,
                    sugarG = entry.sugarG,
                    micros = entry.micros
                )
            )
            repo.logFood(
                entry.date,
                entry.mealSlot,
                FoodEntity(
                    name = entry.foodName,
                    category = "Custom",
                    mealType = entry.mealSlot,
                    servingSizeLabel = entry.servingLabel,
                    servingGrams = entry.grams,
                    calories = entry.calories,
                    proteinG = entry.proteinG,
                    carbsG = entry.carbsG,
                    fatG = entry.fatG,
                    fiberG = entry.fiberG,
                    sugarG = entry.sugarG,
                    micros = entry.micros
                ),
                1f
            )
        }
        statusMessage.value = "Duplicated ${entry.foodName}."
    }

    fun moveMealEntry(entry: MealEntryEntity, newSlot: String) = viewModelScope.launch {
        repo.deleteMealEntry(entry)
        val food = entry.foodId?.let { id -> allFoods.value.firstOrNull { it.id == id } }
        if (food != null) {
            repo.logFood(entry.date, newSlot, food, entry.servings)
        } else {
            repo.logFood(
                entry.date,
                newSlot,
                FoodEntity(
                    name = entry.foodName,
                    category = "Custom",
                    mealType = newSlot,
                    servingSizeLabel = entry.servingLabel,
                    servingGrams = entry.grams,
                    calories = entry.calories,
                    proteinG = entry.proteinG,
                    carbsG = entry.carbsG,
                    fatG = entry.fatG,
                    fiberG = entry.fiberG,
                    sugarG = entry.sugarG,
                    micros = entry.micros
                ),
                1f
            )
        }
        statusMessage.value = "Moved ${entry.foodName} to $newSlot."
    }

    fun updateMealServings(entry: MealEntryEntity, newServings: Float) = viewModelScope.launch {
        repo.updateMealEntryServings(entry, newServings)
    }

    fun deleteMealEntry(entry: MealEntryEntity) = viewModelScope.launch {
        repo.deleteMealEntry(entry)
    }

    fun copyYesterdayMeals() = viewModelScope.launch {
        val yesterday = LocalDate.now().minusDays(1).toString()
        repo.copyMealsFromDate(yesterday, today)
        statusMessage.value = "Copied meals from yesterday."
    }

    fun toggleFavorite(food: FoodEntity) = viewModelScope.launch {
        repo.toggleFavorite(food.id, !food.isFavorite)
    }

    fun saveSearch(query: String) = viewModelScope.launch {
        repo.saveSearchQuery(query)
    }

    fun addCustomFood(food: FoodEntity, alsoLogToSlot: String? = null) = viewModelScope.launch {
        val newId = repo.addCustomFood(food)
        if (alsoLogToSlot != null) {
            repo.logFood(today, alsoLogToSlot, food.copy(id = newId), 1f)
        }
        statusMessage.value = "Saved custom food '${food.name}'."
    }

    fun saveRecipe(name: String, servings: Int, notes: String, ingredients: List<RecipeIngredientEntity>) =
        viewModelScope.launch {
            repo.saveRecipe(name, servings, notes, ingredients)
            statusMessage.value = "Recipe '$name' saved."
        }

    fun logRecipe(mealSlot: String, recipe: RecipeWithIngredients, servingsEaten: Float) = viewModelScope.launch {
        repo.logRecipe(today, mealSlot, recipe, servingsEaten)
        statusMessage.value = "Logged ${recipe.recipe.name} to $mealSlot."
    }

    fun deleteRecipe(recipe: RecipeEntity) = viewModelScope.launch { repo.deleteRecipe(recipe) }

    fun generateDietPlan(name: String, dayOfWeek: Int = 0, isRecurring: Boolean = false) = viewModelScope.launch {
        val p = profile.value ?: UserProfileEntity()
        val foods = allFoods.value
        repo.generateAndSaveDietPlan(p, foods, name, dayOfWeek, isRecurring)
        statusMessage.value = "Generated diet plan '$name'."
    }

    fun replaceDietPlanMeal(meal: DietPlanMealEntity, replacement: FoodEntity, servings: Float = 1f) =
        viewModelScope.launch {
            repo.replaceDietPlanMeal(meal, replacement, servings)
        }

    fun deleteDietPlan(plan: DietPlanEntity) = viewModelScope.launch { repo.deleteDietPlan(plan) }

    fun addWater(amountMl: Int, beverageName: String = "Plain Water", isPlainWater: Boolean = true) =
        viewModelScope.launch {
            repo.addWater(today, amountMl, beverageName, isPlainWater)
            statusMessage.value = "Logged $amountMl ml ($beverageName)."
        }

    fun undoLastWater() = viewModelScope.launch {
        todayWaterEntries.value.firstOrNull()?.let {
            repo.deleteWater(it)
            statusMessage.value = "Removed last water entry (${it.amountMl} ml)."
        }
    }

    fun updateWater(entry: WaterEntryEntity) = viewModelScope.launch { repo.updateWater(entry) }

    fun deleteWater(entry: WaterEntryEntity) = viewModelScope.launch { repo.deleteWater(entry) }

    fun logHydrationSlot(slot: HydrationSlotEntity) = viewModelScope.launch {
        val logged = repo.logHydrationSlot(today, slot, "scheduled_reminder")
        statusMessage.value = if (logged) {
            "Logged ${slot.amountMl} ml for ${com.nutritrack.app.work.HydrationSchedule.formatTime(slot.hour, slot.minute)}."
        } else {
            "Already logged for this reminder today."
        }
    }

    fun upsertHydrationSlot(slot: HydrationSlotEntity) = viewModelScope.launch {
        repo.upsertHydrationSlot(slot)
    }

    fun deleteHydrationSlot(slot: HydrationSlotEntity) = viewModelScope.launch {
        repo.deleteHydrationSlot(slot)
    }

    fun addWeight(weightKg: Float, note: String = "", isWeeklyCheckIn: Boolean = false) = viewModelScope.launch {
        repo.addWeight(today, weightKg, note, isWeeklyCheckIn)
        statusMessage.value = "Weight entry saved."
    }

    fun addMeasurement(entry: BodyMeasurementEntity) = viewModelScope.launch {
        repo.addMeasurement(entry)
        statusMessage.value = "Body measurements saved."
    }

    fun saveManualSteps(steps: Int) = viewModelScope.launch {
        val stride = profile.value?.strideLengthMeters ?: 0.75f
        repo.saveManualSteps(today, steps, stride)
        statusMessage.value = "Step count updated."
    }

    fun addManualActivity(category: String, name: String, durationMin: Int, intensity: String, calories: Int, estimated: Boolean) =
        viewModelScope.launch {
            repo.addManualActivity(
                ActivityEntryEntity(
                    date = today,
                    category = category,
                    name = name,
                    durationMinutes = durationMin,
                    intensity = intensity,
                    caloriesBurned = calories,
                    isEstimated = estimated,
                    fromHealthConnect = false
                )
            )
            statusMessage.value = "Activity '$name' logged."
        }

    fun deleteActivity(entry: ActivityEntryEntity) = viewModelScope.launch { repo.deleteActivity(entry) }

    fun refreshHealthConnectState() = viewModelScope.launch {
        healthConnectStatus.value = healthConnect.getStatus()
        grantedHealthPermissions.value = healthConnect.getGrantedPermissions()
    }

    fun syncHealthConnect() = viewModelScope.launch {
        refreshHealthConnectState()
        val stride = profile.value?.strideLengthMeters ?: 0.75f
        val ok = repo.syncHealthConnectToday(stride)
        statusMessage.value = if (ok) {
            "Synced today's activity from Health Connect."
        } else {
            "Health Connect permission not granted or unavailable. Manual entry remains active."
        }
    }

    fun revokeHealthConnect() = viewModelScope.launch {
        healthConnect.revokeAllPermissions()
        refreshHealthConnectState()
        statusMessage.value = "Health Connect permissions revoked."
    }

    fun updateReminder(settings: ReminderSettingsEntity) = viewModelScope.launch {
        repo.updateReminder(settings)
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    fun setWeightUnit(unit: WeightUnit) = viewModelScope.launch { prefsRepo.setWeightUnit(unit) }
    fun setHeightUnit(unit: HeightUnit) = viewModelScope.launch { prefsRepo.setHeightUnit(unit) }
    fun setVolumeUnit(unit: VolumeUnit) = viewModelScope.launch { prefsRepo.setVolumeUnit(unit) }

    fun exportData(onReady: (File) -> Unit) = viewModelScope.launch {
        val file = repo.exportAllDataJson()
        statusMessage.value = "Exported backup to ${file.name}."
        onReady(file)
    }

    fun resetAllData() = viewModelScope.launch {
        repo.resetAllUserData()
        statusMessage.value = "All local data has been reset."
    }
}
