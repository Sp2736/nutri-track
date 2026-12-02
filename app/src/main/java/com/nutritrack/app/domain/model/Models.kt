package com.nutritrack.app.domain.model

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityLevel(val label: String, val description: String, val multiplier: Double) {
    SEDENTARY("Sedentary", "Little or no exercise, desk job", 1.2),
    LIGHTLY_ACTIVE("Lightly Active", "Light exercise 1–3 days/week", 1.375),
    MODERATELY_ACTIVE("Moderately Active", "Moderate exercise 3–5 days/week", 1.55),
    VERY_ACTIVE("Very Active", "Hard exercise 6–7 days/week", 1.725),
    EXTREMELY_ACTIVE("Extremely Active", "Very hard training or physical job", 1.9)
}

enum class FitnessGoal(val label: String, val defaultDeltaKcal: Int) {
    WEIGHT_LOSS("Weight Loss", -500),
    FAT_LOSS("Fat Loss", -400),
    WEIGHT_MAINTENANCE("Weight Maintenance", 0),
    WEIGHT_GAIN("Weight Gain", 350),
    MUSCLE_BUILDING("Muscle Building", 300),
    GENERAL_FITNESS("General Fitness", 0),
    IMPROVED_NUTRITION("Improved Nutrition", 0),
    IMPROVED_LIFESTYLE("Improved Lifestyle", 0)
}

enum class WeightPace(val label: String, val dailyKcalDelta: Int) {
    GENTLE("Gentle (~0.25 kg/week)", 250),
    MODERATE("Moderate (~0.5 kg/week)", 500),
    STEADY("Focused (~0.65 kg/week)", 650)
}

enum class DietaryPreference(val label: String) {
    VEGETARIAN("Vegetarian"),
    VEGAN("Vegan"),
    EGGETARIAN("Eggetarian"),
    NON_VEGETARIAN("Non-Vegetarian"),
    PESCATARIAN("Pescatarian"),
    KETO("Keto"),
    LOW_CARB("Low-Carb"),
    HIGH_PROTEIN("High-Protein"),
    BALANCED("Balanced Diet"),
    CUSTOM("Custom Diet")
}

enum class MealSlot(val label: String, val calorieShare: Double) {
    BREAKFAST("Breakfast", 0.25),
    MORNING_SNACK("Morning Snack", 0.08),
    LUNCH("Lunch", 0.30),
    EVENING_SNACK("Evening Snack", 0.07),
    HIGH_TEA("High Tea", 0.05),
    DINNER("Dinner", 0.25),
    LATE_NIGHT_SNACK("Late-Night Snack", 0.0),
    CUSTOM("Custom Meal", 0.0)
}

enum class WeightUnit(val label: String) { KG("kg"), LB("lb") }
enum class HeightUnit(val label: String) { CM("cm"), FT("ft/in") }
enum class VolumeUnit(val label: String) { ML("ml"), FL_OZ("fl oz") }
enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

enum class ReminderCategory(
    val label: String,
    val channelId: String,
    val defaultFrequencyMin: Int,
    val defaultHour: Int
) {
    WATER("Water Reminders", "nutritrack_water", 90, 9),
    IDLE("Idle & Movement Reminders", "nutritrack_idle", 60, 10),
    MEAL("Daily Meal Reminders", "nutritrack_meal", 240, 13),
    WEIGHT("Weight Check-in Reminders", "nutritrack_weight", 10080, 8),
    DAILY_SUMMARY("Daily Nutrition Summary", "nutritrack_summary", 1440, 20),
    STEP_GOAL("Step Goal Reminders", "nutritrack_steps", 360, 18),
    WEEKLY_PROGRESS("Weekly Progress Reminders", "nutritrack_weekly", 10080, 9)
}

data class Micronutrients(
    val calciumMg: Float = 0f,
    val ironMg: Float = 0f,
    val magnesiumMg: Float = 0f,
    val potassiumMg: Float = 0f,
    val sodiumMg: Float = 0f,
    val zincMg: Float = 0f,
    val phosphorusMg: Float = 0f,
    val vitaminAMcg: Float = 0f,
    val vitaminB1Mg: Float = 0f,
    val vitaminB2Mg: Float = 0f,
    val vitaminB3Mg: Float = 0f,
    val vitaminB6Mg: Float = 0f,
    val vitaminB9Mcg: Float = 0f,
    val vitaminB12Mcg: Float = 0f,
    val vitaminCMg: Float = 0f,
    val vitaminDMcg: Float = 0f,
    val vitaminEMg: Float = 0f,
    val vitaminKMcg: Float = 0f,
    val saturatedFatG: Float = 0f,
    val cholesterolMg: Float = 0f
) {
    operator fun plus(other: Micronutrients) = Micronutrients(
        calciumMg = calciumMg + other.calciumMg,
        ironMg = ironMg + other.ironMg,
        magnesiumMg = magnesiumMg + other.magnesiumMg,
        potassiumMg = potassiumMg + other.potassiumMg,
        sodiumMg = sodiumMg + other.sodiumMg,
        zincMg = zincMg + other.zincMg,
        phosphorusMg = phosphorusMg + other.phosphorusMg,
        vitaminAMcg = vitaminAMcg + other.vitaminAMcg,
        vitaminB1Mg = vitaminB1Mg + other.vitaminB1Mg,
        vitaminB2Mg = vitaminB2Mg + other.vitaminB2Mg,
        vitaminB3Mg = vitaminB3Mg + other.vitaminB3Mg,
        vitaminB6Mg = vitaminB6Mg + other.vitaminB6Mg,
        vitaminB9Mcg = vitaminB9Mcg + other.vitaminB9Mcg,
        vitaminB12Mcg = vitaminB12Mcg + other.vitaminB12Mcg,
        vitaminCMg = vitaminCMg + other.vitaminCMg,
        vitaminDMcg = vitaminDMcg + other.vitaminDMcg,
        vitaminEMg = vitaminEMg + other.vitaminEMg,
        vitaminKMcg = vitaminKMcg + other.vitaminKMcg,
        saturatedFatG = saturatedFatG + other.saturatedFatG,
        cholesterolMg = cholesterolMg + other.cholesterolMg
    )

    fun scaled(factor: Float) = Micronutrients(
        calciumMg = calciumMg * factor,
        ironMg = ironMg * factor,
        magnesiumMg = magnesiumMg * factor,
        potassiumMg = potassiumMg * factor,
        sodiumMg = sodiumMg * factor,
        zincMg = zincMg * factor,
        phosphorusMg = phosphorusMg * factor,
        vitaminAMcg = vitaminAMcg * factor,
        vitaminB1Mg = vitaminB1Mg * factor,
        vitaminB2Mg = vitaminB2Mg * factor,
        vitaminB3Mg = vitaminB3Mg * factor,
        vitaminB6Mg = vitaminB6Mg * factor,
        vitaminB9Mcg = vitaminB9Mcg * factor,
        vitaminB12Mcg = vitaminB12Mcg * factor,
        vitaminCMg = vitaminCMg * factor,
        vitaminDMcg = vitaminDMcg * factor,
        vitaminEMg = vitaminEMg * factor,
        vitaminKMcg = vitaminKMcg * factor,
        saturatedFatG = saturatedFatG * factor,
        cholesterolMg = cholesterolMg * factor
    )
}

data class NutritionTargets(
    val bmr: Int,
    val tdee: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val waterMl: Int,
    val micronutrients: Micronutrients,
    val wasSafelyFloored: Boolean = false
)

data class ScaledNutrition(
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float,
    val sugarG: Float,
    val sodiumMg: Float,
    val grams: Float,
    val micronutrients: Micronutrients
)
