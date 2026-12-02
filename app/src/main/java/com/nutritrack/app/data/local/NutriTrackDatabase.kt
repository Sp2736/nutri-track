package com.nutritrack.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        GoalHistoryEntity::class,
        FoodEntity::class,
        MealEntryEntity::class,
        RecipeEntity::class,
        RecipeIngredientEntity::class,
        DietPlanEntity::class,
        DietPlanMealEntity::class,
        WaterEntryEntity::class,
        HydrationSlotEntity::class,
        HydrationSlotLogEntity::class,
        WeightEntryEntity::class,
        BodyMeasurementEntity::class,
        ActivityEntryEntity::class,
        StepEntryEntity::class,
        ReminderSettingsEntity::class,
        NotificationLogEntity::class,
        RecentSearchEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class NutriTrackDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodDao(): FoodDao
    abstract fun mealDao(): MealDao
    abstract fun recipeDao(): RecipeDao
    abstract fun dietPlanDao(): DietPlanDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun bodyDao(): BodyDao
    abstract fun activityDao(): ActivityDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        /**
         * Preserves user data when upgrading from the v3 prototype schema to v4.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS user_profile (
                        id INTEGER NOT NULL PRIMARY KEY,
                        fullName TEXT NOT NULL, age INTEGER NOT NULL, sex TEXT NOT NULL,
                        heightCm REAL NOT NULL, currentWeightKg REAL NOT NULL, targetWeightKg REAL NOT NULL,
                        country TEXT NOT NULL, activityLevel TEXT NOT NULL, fitnessGoal TEXT NOT NULL,
                        weightPace TEXT NOT NULL, dietaryPreference TEXT NOT NULL,
                        allergiesCsv TEXT NOT NULL, exclusionsCsv TEXT NOT NULL,
                        customCalorieTarget INTEGER, customProteinG INTEGER, customCarbsG INTEGER,
                        customFatG INTEGER, customFiberG INTEGER, customWaterMl INTEGER,
                        stepGoal INTEGER NOT NULL, strideLengthMeters REAL NOT NULL,
                        addExerciseCaloriesToBudget INTEGER NOT NULL, onboarded INTEGER NOT NULL,
                        updatedAtEpochMs INTEGER NOT NULL
                    )"""
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE foods ADD COLUMN cuisine TEXT NOT NULL DEFAULT 'General'")
                db.execSQL("ALTER TABLE foods ADD COLUMN prepStyle TEXT NOT NULL DEFAULT 'Standard'")
                db.execSQL("ALTER TABLE water_entries ADD COLUMN source TEXT NOT NULL DEFAULT 'manual'")
                db.execSQL("ALTER TABLE water_entries ADD COLUMN slotId INTEGER")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS hydration_slots (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        hour INTEGER NOT NULL,
                        minute INTEGER NOT NULL,
                        amountMl INTEGER NOT NULL,
                        anchorHabit TEXT NOT NULL,
                        enabled INTEGER NOT NULL,
                        isDefault INTEGER NOT NULL,
                        sortOrder INTEGER NOT NULL
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_hydration_slots_hour_minute ON hydration_slots(hour, minute)")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS hydration_slot_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        date TEXT NOT NULL,
                        slotId INTEGER NOT NULL,
                        scheduledTimeLabel TEXT NOT NULL,
                        scheduledAmountMl INTEGER NOT NULL,
                        loggedAmountMl INTEGER NOT NULL,
                        completed INTEGER NOT NULL,
                        source TEXT NOT NULL,
                        loggedAtEpochMs INTEGER NOT NULL
                    )"""
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_hydration_slot_logs_date_slotId ON hydration_slot_logs(date, slotId)")
            }
        }
    }
}
