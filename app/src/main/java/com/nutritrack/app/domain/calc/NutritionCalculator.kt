package com.nutritrack.app.domain.model

import kotlin.math.roundToInt

/**
 * Pure metabolic, macronutrient, micronutrient, scaling, and activity calculations.
 * Uses Mifflin-St Jeor for BMR (estimate only) and standard safe calorie floors.
 */
object NutritionCalculator {

    const val MIN_SAFE_CALORIES_FEMALE = 1200
    const val MIN_SAFE_CALORIES_MALE = 1500
    const val MAX_SAFE_SURPLUS = 800

    fun calculateBmr(
        sex: BiologicalSex,
        weightKg: Float,
        heightCm: Float,
        ageYears: Int
    ): Int {
        if (weightKg <= 0f || heightCm <= 0f || ageYears <= 0) return 0
        val base = 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears
        val adjusted = base + if (sex == BiologicalSex.MALE) 5.0 else -161.0
        return adjusted.roundToInt().coerceAtLeast(0)
    }

    fun calculateTdee(bmr: Int, activityLevel: ActivityLevel): Int {
        if (bmr <= 0) return 0
        return (bmr * activityLevel.multiplier).roundToInt()
    }

    fun calculateTargets(
        sex: BiologicalSex,
        weightKg: Float,
        heightCm: Float,
        ageYears: Int,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        pace: WeightPace = WeightPace.MODERATE,
        dietaryPreference: DietaryPreference = DietaryPreference.BALANCED,
        customCalorieOverride: Int? = null,
        customProteinG: Int? = null,
        customCarbsG: Int? = null,
        customFatG: Int? = null,
        customFiberG: Int? = null,
        customWaterMl: Int? = null
    ): NutritionTargets {
        val bmr = calculateBmr(sex, weightKg, heightCm, ageYears)
        val tdee = calculateTdee(bmr, activityLevel)

        val rawDelta = when (goal) {
            FitnessGoal.WEIGHT_LOSS, FitnessGoal.FAT_LOSS -> -pace.dailyKcalDelta
            FitnessGoal.WEIGHT_GAIN, FitnessGoal.MUSCLE_BUILDING -> pace.dailyKcalDelta.coerceAtMost(MAX_SAFE_SURPLUS)
            else -> goal.defaultDeltaKcal
        }

        val floor = if (sex == BiologicalSex.MALE) MIN_SAFE_CALORIES_MALE else MIN_SAFE_CALORIES_FEMALE
        val unclampedTarget = (tdee + rawDelta).coerceAtLeast(0)
        val computedKcal = if (tdee == 0) floor else unclampedTarget.coerceAtLeast(floor)
        val wasFloored = tdee > 0 && unclampedTarget < floor && customCalorieOverride == null
        val finalKcal = (customCalorieOverride ?: computedKcal).coerceAtLeast(floor)

        // Macro split adapted to dietary preference & goal
        val (proteinPerKg, fatRatio) = when (dietaryPreference) {
            DietaryPreference.KETO -> 1.8 to 0.70
            DietaryPreference.LOW_CARB -> 1.9 to 0.45
            DietaryPreference.HIGH_PROTEIN -> 2.1 to 0.25
            else -> when (goal) {
                FitnessGoal.MUSCLE_BUILDING, FitnessGoal.FAT_LOSS -> 2.0 to 0.25
                FitnessGoal.WEIGHT_LOSS -> 1.8 to 0.27
                else -> 1.6 to 0.28
            }
        }

        val defaultProtein = if (dietaryPreference == DietaryPreference.KETO) {
            ((finalKcal * 0.22) / 4.0).roundToInt()
        } else {
            (weightKg.coerceAtLeast(40f) * proteinPerKg).roundToInt()
                .coerceAtMost(((finalKcal * 0.40) / 4.0).roundToInt())
        }

        val proteinG = (customProteinG ?: defaultProtein).coerceAtLeast(0)
        val defaultFat = ((finalKcal * fatRatio) / 9.0).roundToInt()
        val fatG = (customFatG ?: defaultFat).coerceAtLeast(0)
        val remainingKcal = (finalKcal - (proteinG * 4) - (fatG * 9)).coerceAtLeast(0)
        val carbsG = (customCarbsG ?: (remainingKcal / 4.0).roundToInt()).coerceAtLeast(0)
        val fiberG = customFiberG ?: ((finalKcal / 1000.0) * 14.0).roundToInt().coerceIn(20, 45)

        val activityWaterBonus = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 0
            ActivityLevel.LIGHTLY_ACTIVE -> 250
            ActivityLevel.MODERATELY_ACTIVE -> 500
            ActivityLevel.VERY_ACTIVE -> 750
            ActivityLevel.EXTREMELY_ACTIVE -> 1000
        }
        val waterMl = customWaterMl ?: ((weightKg.coerceAtLeast(40f) * 35f).roundToInt() + activityWaterBonus).coerceAtLeast(2500)

        return NutritionTargets(
            bmr = bmr,
            tdee = tdee,
            calories = finalKcal,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            fiberG = fiberG,
            waterMl = waterMl.coerceIn(1500, 6000),
            micronutrients = referenceMicronutrients(sex, ageYears, finalKcal),
            wasSafelyFloored = wasFloored
        )
    }

    fun referenceMicronutrients(sex: BiologicalSex, ageYears: Int, targetKcal: Int): Micronutrients {
        val isMale = sex == BiologicalSex.MALE
        val over50 = ageYears >= 51
        return Micronutrients(
            calciumMg = if (ageYears >= 71 || (!isMale && over50)) 1200f else 1000f,
            ironMg = if (isMale || over50) 8f else 18f,
            magnesiumMg = if (isMale) (if (ageYears <= 30) 400f else 420f) else (if (ageYears <= 30) 310f else 320f),
            potassiumMg = if (isMale) 3400f else 2600f,
            sodiumMg = 2300f,
            zincMg = if (isMale) 11f else 8f,
            phosphorusMg = 700f,
            vitaminAMcg = if (isMale) 900f else 700f,
            vitaminB1Mg = if (isMale) 1.2f else 1.1f,
            vitaminB2Mg = if (isMale) 1.3f else 1.1f,
            vitaminB3Mg = if (isMale) 16f else 14f,
            vitaminB6Mg = if (over50) (if (isMale) 1.7f else 1.5f) else 1.3f,
            vitaminB9Mcg = 400f,
            vitaminB12Mcg = 2.4f,
            vitaminCMg = if (isMale) 90f else 75f,
            vitaminDMcg = if (ageYears > 70) 20f else 15f,
            vitaminEMg = 15f,
            vitaminKMcg = if (isMale) 120f else 90f,
            saturatedFatG = ((targetKcal * 0.10f) / 9f),
            cholesterolMg = 300f
        )
    }

    fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (weightKg <= 0f || heightCm <= 0f) return 0f
        val heightM = heightCm / 100f
        return weightKg / (heightM * heightM)
    }

    fun bmiClassification(bmi: Float): String = when {
        bmi <= 0f -> "Unavailable"
        bmi < 18.5f -> "Underweight"
        bmi < 25f -> "Normal weight"
        bmi < 30f -> "Overweight"
        else -> "Obesity"
    }

    fun scaleFood(
        calories: Int,
        proteinG: Float,
        carbsG: Float,
        fatG: Float,
        fiberG: Float,
        sugarG: Float,
        sodiumMg: Float,
        baseGrams: Float,
        micros: Micronutrients,
        servings: Float
    ): ScaledNutrition {
        val safeServings = servings.coerceAtLeast(0f)
        return ScaledNutrition(
            calories = (calories * safeServings).roundToInt(),
            proteinG = proteinG * safeServings,
            carbsG = carbsG * safeServings,
            fatG = fatG * safeServings,
            fiberG = fiberG * safeServings,
            sugarG = sugarG * safeServings,
            sodiumMg = sodiumMg * safeServings,
            grams = baseGrams * safeServings,
            micronutrients = micros.scaled(safeServings)
        )
    }

    fun divideRecipePerServing(total: ScaledNutrition, servings: Int): ScaledNutrition {
        val count = servings.coerceAtLeast(1).toFloat()
        return ScaledNutrition(
            calories = (total.calories / count).roundToInt(),
            proteinG = total.proteinG / count,
            carbsG = total.carbsG / count,
            fatG = total.fatG / count,
            fiberG = total.fiberG / count,
            sugarG = total.sugarG / count,
            sodiumMg = total.sodiumMg / count,
            grams = total.grams / count,
            micronutrients = total.micronutrients.scaled(1f / count)
        )
    }

    fun estimateActivityCalories(
        weightKg: Float,
        durationMinutes: Int,
        metValue: Float
    ): Int {
        if (weightKg <= 0f || durationMinutes <= 0 || metValue <= 0f) return 0
        return (metValue * 3.5 * weightKg / 200.0 * durationMinutes).roundToInt()
    }

    fun estimateDistanceMeters(steps: Int, strideMeters: Float = 0.75f): Int {
        if (steps <= 0 || strideMeters <= 0f) return 0
        return (steps * strideMeters).roundToInt()
    }

    // Unit conversion helpers
    fun kgToLb(kg: Float): Float = kg * 2.20462f
    fun lbToKg(lb: Float): Float = lb / 2.20462f
    fun mlToFlOz(ml: Int): Float = ml * 0.033814f
    fun flOzToMl(flOz: Float): Int = (flOz / 0.033814f).roundToInt()
    fun cmToFeetInches(cm: Float): Pair<Int, Int> {
        val totalInches = (cm / 2.54f).roundToInt()
        return (totalInches / 12) to (totalInches % 12)
    }
    fun feetInchesToCm(feet: Int, inches: Int): Float = ((feet * 12) + inches) * 2.54f
}
