package com.nutritrack.app.di

import android.content.Context
import androidx.room.Room
import com.nutritrack.app.data.local.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NutriTrackDatabase {
        return Room.databaseBuilder(
            context,
            NutriTrackDatabase::class.java,
            "nutritrack.db"
        )
            .addMigrations(NutriTrackDatabase.MIGRATION_3_4, NutriTrackDatabase.MIGRATION_4_5)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }

    @Provides fun provideUserDao(db: NutriTrackDatabase): UserDao = db.userDao()
    @Provides fun provideFoodDao(db: NutriTrackDatabase): FoodDao = db.foodDao()
    @Provides fun provideMealDao(db: NutriTrackDatabase): MealDao = db.mealDao()
    @Provides fun provideRecipeDao(db: NutriTrackDatabase): RecipeDao = db.recipeDao()
    @Provides fun provideDietPlanDao(db: NutriTrackDatabase): DietPlanDao = db.dietPlanDao()
    @Provides fun provideHydrationDao(db: NutriTrackDatabase): HydrationDao = db.hydrationDao()
    @Provides fun provideBodyDao(db: NutriTrackDatabase): BodyDao = db.bodyDao()
    @Provides fun provideActivityDao(db: NutriTrackDatabase): ActivityDao = db.activityDao()
    @Provides fun provideReminderDao(db: NutriTrackDatabase): ReminderDao = db.reminderDao()
}
