# NutriTrack — Offline-First Nutrition, Fitness & Lifestyle Android App

NutriTrack is a native Kotlin + Jetpack Compose Android application designed for **Samsung Galaxy** smartphones and general Android devices (Android 8.0 / API 26+). It combines offline-first food, macro, and micronutrient tracking with personalized diet planning, oil-free high-protein salad bowl recipes, Gym & Home workout coaching, hydration reminders, weight/body measurement tracking, and Android Health Connect integration.

---

## Technology Stack

- **Language:** Kotlin 1.9.24
- **UI Framework:** Jetpack Compose + Material 3 (Light, Dark, and System themes)
- **Architecture:** MVVM + Clean Architecture + Repository Pattern
- **Dependency Injection:** Hilt (`dagger.hilt.android`, `hilt-navigation-compose`, `hilt-work`)
- **Local Database:** Room 2.6.1 (KSP) with foreign keys, indexes, and `MIGRATION_3_4`
- **Preferences:** Jetpack DataStore Preferences
- **Background Scheduling:** WorkManager + Android Notification Channels
- **Health Integration:** Android Health Connect (`androidx.health.connect:connect-client`)
- **Charts:** Interactive Compose Canvas Ring Gauges, Bar Charts, and Line Charts
- **Build System:** Gradle Kotlin DSL

---

## Opening in Android Studio & Building the APK

1. Open `NutriTrack/` in **Android Studio Koala+** (or newer).
2. Ensure `local.properties` points to your Android SDK (`sdk.dir=...`).
3. Let Gradle sync, then run on a Samsung Galaxy device or Android Emulator (API 26+).

To build from the command line:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Key Features Implemented

### 1. Onboarding & Metabolic Calculator (`NutritionCalculator`)
- **Mifflin-St Jeor BMR** (Male/Female) with clear estimate labeling.
- **TDEE** using 5 standard activity multipliers (`1.2` to `1.9`).
- **8 Fitness Goals** & configurable pace of change with **safe minimum calorie floors** (1200 kcal female / 1500 kcal male).
- **Macro & Age/Sex-Specific Micronutrient Targets** (18 vitamins & minerals + saturated fat & cholesterol) with manual overrides.
- **BMI** calculation & classification with explicit body-composition limitation notes.

### 2. Offline Food Database (`177` Preloaded Foods) & 15 High-Protein Salad Bowls
- Stored in `app/src/main/assets/foods.json` and seeded automatically on first launch (`FoodSeedLoader`).
- Covers **Indian staples** (Roti, Chapati, Paratha, Dal, Rajma, Chole, Paneer, Curd, Chaas, Idli, Dosa, Upma, Poha, Khichdi, Thepla, Dhokla, Samosa, Pav Bhaji, Khakhra, Biryani, Curries), **International foods**, and **15 oil-free High-Protein Salad Bowls** (`SaladBowlCatalog`) with estimated macros, 18 micronutrients, cup/beaker measurements, and Master Prep instructions.
- Supports **8 Meal Slots**, food search with category/tab/sort filters, recent searches, favorites, custom foods, and a multi-ingredient **Recipe Builder** with per-serving calculation.
- Approximate reference values (USDA FoodData Central / IFCT-style) are explicitly labeled as approximate.

### 3. Personalized Diet Planner
- Generates daily and recurring weekly (Mon–Sun) meal plans tailored to calorie/macro targets, dietary preference (Vegetarian, Vegan, Eggetarian, Non-Veg, Pescatarian, Keto, Low-Carb, High-Protein, Balanced), allergies, and food exclusions.
- Supports swapping individual meals, adjusting portion sizes, and deleting/regenerating plans.

### 4. Gym & Home (Zero-Equipment) Workout Plans (`WorkoutCatalog`)
- **Gym Plans:** Push-Pull-Legs (PPL) hypertrophy/strength split, Gym Cardio (incline treadmill walk, rowing/bike intervals), and Gym Fat-Loss & Core circuit.
- **Home Plans (Zero Weights):** Bodyweight Cardio (brisk indoor cardio, no-equipment intervals) and Fat-Loss & Tummy/Core conditioning (mountain climbers, planks, bicycle crunches, dead bugs, reverse crunches). Muscle-building splits are kept strictly in Gym mode.
- 1-tap workout logging with MET-based calorie estimation and distinction between estimated vs. Health Connect values.

### 5. Hydration, Weight, Body Measurements & Analytics
- Quick-add water (`+100`, `+200`, `+250`, `+500 ml`), custom beverages vs. plain water differentiation, and 7-day hydration chart.
- Weight tracker with weekly check-ins, start/current/target/remaining stats, and interactive trend chart.
- Body measurements (waist, chest, hips, neck, arms, thighs, calves + custom measurement).
- Daily, Weekly, and 30-Day nutrition & micronutrient reports plus Progress Analytics.

### 6. WorkManager Notifications (7 Categories)
- Separate Android Notification Channels for **Water, Idle/Movement, Meal, Weight, Daily Summary, Step Goal, and Weekly Progress**.
- Configurable enable/disable, interval (`>= 15 min`), quiet hours, and active day bitmask.
- Note: Android Doze mode and Samsung One UI battery optimization can delay periodic background reminders.

### 7. Samsung Health & Health Connect Setup
1. On your Samsung Galaxy phone, open **Samsung Health → Settings → Health Connect**.
2. Grant Samsung Health permission to write **Steps**, **Distance**, and **Exercise**.
3. In NutriTrack, go to **Activity → Health Connect** and tap **Grant Permissions**.
4. Manual step & workout entry always works offline if Health Connect is unavailable or revoked.

---

## Room Database Schema (`NutriTrackDatabase` v4)

Core entities: `UserProfileEntity`, `GoalHistoryEntity`, `FoodEntity`, `MealEntryEntity`, `RecipeEntity`, `RecipeIngredientEntity`, `DietPlanEntity`, `DietPlanMealEntity`, `WaterEntryEntity`, `WeightEntryEntity`, `BodyMeasurementEntity`, `ActivityEntryEntity`, `StepEntryEntity`, `ReminderSettingsEntity`, `NotificationLogEntity`, `RecentSearchEntity`.

---

## Known Limitations & Future Roadmap

- **Known Limitations:** Nutrient values in `foods.json` are compiled reference estimates (not lab-verified); release APK signing keystore is not included in source control.
- **Future Roadmap:** Barcode scanning (ML Kit), food image recognition, Wear OS / Galaxy Watch companion sync, exportable PDF reports, and optional encrypted cloud backup.
