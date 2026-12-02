package com.nutritrack.app

import com.nutritrack.app.data.local.ReminderSettingsEntity
import com.nutritrack.app.data.local.SaladBowlCatalog
import com.nutritrack.app.domain.model.*
import com.nutritrack.app.work.NotificationHelper
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class NutritionCalculatorTest {

    @Test
    fun bmrMaleAndFemaleMifflinStJeor() {
        assertEquals(1643, NutritionCalculator.calculateBmr(BiologicalSex.MALE, 70f, 170f, 25))
        assertEquals(1477, NutritionCalculator.calculateBmr(BiologicalSex.FEMALE, 70f, 170f, 25))
    }

    @Test
    fun bmrHandlesInvalidOrEmptyProfile() {
        assertEquals(0, NutritionCalculator.calculateBmr(BiologicalSex.MALE, 0f, 170f, 25))
        assertEquals(0, NutritionCalculator.calculateBmr(BiologicalSex.FEMALE, 60f, 0f, 25))
        assertEquals(0, NutritionCalculator.calculateBmr(BiologicalSex.MALE, 60f, 170f, 0))
    }

    @Test
    fun tdeeMultipliersWorkCorrectly() {
        val bmr = 1600
        assertEquals(1920, NutritionCalculator.calculateTdee(bmr, ActivityLevel.SEDENTARY))
        assertEquals(2200, NutritionCalculator.calculateTdee(bmr, ActivityLevel.LIGHTLY_ACTIVE))
        assertEquals(2480, NutritionCalculator.calculateTdee(bmr, ActivityLevel.MODERATELY_ACTIVE))
        assertEquals(2760, NutritionCalculator.calculateTdee(bmr, ActivityLevel.VERY_ACTIVE))
        assertEquals(3040, NutritionCalculator.calculateTdee(bmr, ActivityLevel.EXTREMELY_ACTIVE))
    }

    @Test
    fun calorieGoalRespectsSafeFloor() {
        val targets = NutritionCalculator.calculateTargets(
            sex = BiologicalSex.FEMALE,
            weightKg = 45f,
            heightCm = 152f,
            ageYears = 30,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoal.WEIGHT_LOSS,
            pace = WeightPace.STEADY
        )
        assertTrue(targets.calories >= NutritionCalculator.MIN_SAFE_CALORIES_FEMALE)
        assertTrue(targets.wasSafelyFloored)
    }

    @Test
    fun foodScalingAndZeroQuantity() {
        val micros = Micronutrients(calciumMg = 100f, ironMg = 2f, sodiumMg = 200f)
        val scaled = NutritionCalculator.scaleFood(200, 10f, 30f, 5f, 4f, 2f, 200f, 100f, micros, 1.5f)
        assertEquals(300, scaled.calories)
        assertEquals(15f, scaled.proteinG, 0.01f)
        assertEquals(150f, scaled.micronutrients.calciumMg, 0.01f)

        val zero = NutritionCalculator.scaleFood(200, 10f, 30f, 5f, 4f, 2f, 200f, 100f, micros, 0f)
        assertEquals(0, zero.calories)
        assertEquals(0f, zero.proteinG, 0.01f)
    }

    @Test
    fun recipePerServingDividesEvenly() {
        val total = ScaledNutrition(600, 30f, 60f, 20f, 9f, 6f, 450f, 300f, Micronutrients(ironMg = 6f))
        val per = NutritionCalculator.divideRecipePerServing(total, 3)
        assertEquals(200, per.calories)
        assertEquals(10f, per.proteinG, 0.01f)
        assertEquals(2f, per.micronutrients.ironMg, 0.01f)
    }

    @Test
    fun bmiCalculationAndZeroHeightEdgeCase() {
        assertEquals(24.22f, NutritionCalculator.calculateBmi(70f, 170f), 0.05f)
        assertEquals("Normal weight", NutritionCalculator.bmiClassification(24.22f))
        assertEquals(0f, NutritionCalculator.calculateBmi(70f, 0f), 0f)
        assertEquals("Unavailable", NutritionCalculator.bmiClassification(0f))
    }

    @Test
    fun activityCaloriesAndDistanceEstimates() {
        val kcal = NutritionCalculator.estimateActivityCalories(70f, 30, 5.0f)
        assertTrue(kcal > 150)
        assertEquals(6000, NutritionCalculator.estimateDistanceMeters(8000, 0.75f))
    }

    @Test
    fun reminderQuietHoursAndDaysMask() {
        val monday = LocalDate.of(2026, 11, 23) // Monday
        val settings = ReminderSettingsEntity(
            category = "WATER",
            enabled = true,
            startHour = 8,
            endHour = 21,
            quietStartHour = 22,
            quietEndHour = 7,
            daysMask = 0b1111111
        )
        assertTrue(NotificationHelper.isWithinAllowedWindow(settings, LocalTime.of(10, 0), monday))
        assertFalse(NotificationHelper.isWithinAllowedWindow(settings, LocalTime.of(23, 0), monday))
        assertFalse(NotificationHelper.isWithinAllowedWindow(settings.copy(enabled = false), LocalTime.of(10, 0), monday))
        assertFalse(NotificationHelper.isWithinAllowedWindow(settings.copy(daysMask = 0b0000000), LocalTime.of(10, 0), monday))
    }

    @Test
    fun saladBowlsAndWorkoutCatalogRules() {
        assertEquals(15, SaladBowlCatalog.bowls.size)
        assertTrue(SaladBowlCatalog.bowls.all { it.calories > 0 && it.proteinG > 0f && it.micros.potassiumMg > 0f })

        val homeRoutines = WorkoutCatalog.routines.filter { it.environment == WorkoutEnvironment.HOME }
        val gymRoutines = WorkoutCatalog.routines.filter { it.environment == WorkoutEnvironment.GYM }
        assertTrue(homeRoutines.any { it.focus == WorkoutFocus.CARDIO })
        assertTrue(homeRoutines.any { it.focus == WorkoutFocus.FAT_LOSS_CORE })
        assertTrue(homeRoutines.none { it.focus == WorkoutFocus.MUSCLE_PPL })
        assertTrue(gymRoutines.any { it.focus == WorkoutFocus.MUSCLE_PPL })
        assertTrue(gymRoutines.any { it.focus == WorkoutFocus.CARDIO })
        assertTrue(gymRoutines.any { it.focus == WorkoutFocus.FAT_LOSS_CORE })

        assertEquals(10, com.nutritrack.app.work.HydrationSchedule.slots.size)
        assertEquals(2500, com.nutritrack.app.work.HydrationSchedule.slots.sumOf { it.amountMl })

        // Verify 200 kcal / 100g at 150g (1.5 servings) = 300 kcal
        val scaled150 = NutritionCalculator.scaleFood(200, 10f, 20f, 5f, 2f, 1f, 100f, 100f, Micronutrients(), 1.5f)
        assertEquals(300, scaled150.calories)
        assertEquals(150f, scaled150.grams, 0.01f)

        // Verify all 10 hydration slots fall inside default allowed window (8..21, quiet 22..7)
        val monday = LocalDate.of(2026, 11, 23)
        val defaultWaterSettings = ReminderSettingsEntity(category = "WATER", enabled = true)
        assertTrue(
            com.nutritrack.app.work.HydrationSchedule.slots.all { slot ->
                NotificationHelper.isWithinAllowedWindow(defaultWaterSettings, LocalTime.of(slot.hour, slot.minute), monday)
            }
        )
    }
}
