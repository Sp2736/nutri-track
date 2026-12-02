# MASTER DEVELOPMENT PROMPT — COMPLETE NUTRITION, FITNESS & LIFESTYLE TRACKING ANDROID APP

## 1. PROJECT OVERVIEW

I want you to design and develop a complete, functional Android mobile application focused on nutrition tracking, macro and micronutrient monitoring, personalized diet planning, fitness tracking, hydration tracking, and general health management.

This should be a production-minded MVP, not just a static prototype, wireframe, or collection of disconnected screens.

The application should initially be optimized for **Samsung Galaxy smartphones and Samsung's Android ecosystem**, but the architecture must support expansion to all Android smartphones in the future.

The application should feel like a combination of:
- MyFitnessPal — food, calorie and macro tracking.
- HealthifyMe — Indian food database and personalized diet planning.
- Samsung Health — activity, steps and lifestyle tracking.
- Cronometer — detailed macro and micronutrient tracking.
- Google Fit — health and activity integration.
- A personal nutritionist — personalized diet recommendations and progress monitoring.

The goal is to create one unified application that allows users to manage their daily nutrition, fitness, hydration, body measurements, weight management, and overall lifestyle.

**Project type:** Native Android application.

**Development priority:** Fully functional MVP with an extensible architecture.

**Initial target:** Samsung Galaxy devices.

**Future target:** Universal Android compatibility.

---

# 2. TECHNOLOGY STACK

Use a modern Android development stack.

Preferred technologies:

- Programming language: Kotlin.
- UI framework: Jetpack Compose.
- Architecture: MVVM with clean architecture principles.
- Database: Room Database.
- Preferences: DataStore.
- Background processing: WorkManager.
- Notifications: Android Notification Manager.
- Charts: Vico Charts or another suitable Jetpack Compose-compatible chart library.
- Dependency injection: Hilt.
- Asynchronous operations: Kotlin Coroutines and Flow.
- Health integration: Android Health Connect.
- Navigation: Navigation Compose.
- Image loading: Coil.
- Build system: Gradle with Kotlin DSL.

Use stable, compatible dependencies and document their versions.

The application should prioritize offline-first functionality. Users must be able to access their food database, record meals, track water, enter weight, and view their progress without an internet connection.

Do not make the application dependent on a paid API or subscription service.

---

# 3. APPLICATION DESIGN AND USER EXPERIENCE

Create a premium-looking, modern health and fitness application.

The interface should be clean, intuitive, responsive, and visually appealing.

Design requirements:

- Modern Material 3 design.
- Support for light and dark themes.
- Rounded cards and clean layouts.
- Interactive charts.
- Smooth navigation and transitions.
- Consistent typography.
- Proper spacing and visual hierarchy.
- Accessible controls and readable text.
- Responsive layouts for different Android screen sizes.
- Bottom navigation for major sections.
- Dashboard with customizable health widgets.

Suggested application navigation:

1. Home / Dashboard
2. Nutrition
3. Activity
4. Progress
5. Profile / Settings

Create a consistent visual design system with reusable components.

Avoid generic-looking template screens. The application should look like a commercially viable fitness and nutrition product.

---

# 4. USER REGISTRATION AND PERSONALIZATION

Create an onboarding system that collects the user's basic information.

### Personal information

- Full name.
- Age or date of birth.
- Biological sex for relevant metabolic calculations.
- Height.
- Current weight.
- Target weight.
- Preferred measurement units (kg/lb, cm/ft, ml/fl oz).
- Country.
- Food preferences.
- Dietary restrictions.
- Allergies.
- Activity level.

### Fitness goals

Allow users to select:

- Weight loss.
- Weight maintenance.
- Weight gain.
- Muscle building.
- Fat loss.
- General fitness.
- Improved nutrition.
- Improved lifestyle.

Allow users to specify their preferred pace of weight change.

### Dietary preferences

Support:

- Vegetarian.
- Vegan.
- Eggetarian.
- Non-vegetarian.
- Pescatarian.
- Keto.
- Low-carb.
- High-protein.
- Balanced diet.
- Custom diet.

Allow users to select multiple food exclusions and allergies.

### Onboarding calculations

Automatically calculate:

- BMI.
- BMR.
- Estimated TDEE.
- Daily calorie target.
- Protein target.
- Carbohydrate target.
- Fat target.
- Water intake recommendation.

Allow users to manually override their calorie and macro targets.

---

# 5. BMR, TDEE AND NUTRITION CALCULATOR

Implement actual working calculations.

### BMR calculation

Use the Mifflin-St Jeor equation:

Male:

BMR = (10 × weight in kg) + (6.25 × height in cm) - (5 × age) + 5

Female:

BMR = (10 × weight in kg) + (6.25 × height in cm) - (5 × age) - 161

Clearly explain that this is an estimate and allow an alternative calculation method to be added later.

### TDEE calculation

Calculate Total Daily Energy Expenditure using activity multipliers.

- Sedentary: 1.2
- Lightly active: 1.375
- Moderately active: 1.55
- Very active: 1.725
- Extremely active: 1.9

TDEE = BMR × Activity Multiplier.

### Calorie goals

Calculate calorie targets based on the selected goal.

Allow users to configure their calorie deficit or surplus within sensible limits.

Never recommend extreme calorie restrictions.

### Macronutrient targets

Calculate daily targets for:

- Protein.
- Carbohydrates.
- Fat.
- Fiber.

Allow users to customize macro ratios or enter exact gram targets.

Display both consumed and remaining quantities.

### Micronutrient targets

Track:

- Calcium.
- Iron.
- Magnesium.
- Potassium.
- Sodium.
- Zinc.
- Phosphorus.
- Vitamin A.
- Vitamin B1.
- Vitamin B2.
- Vitamin B3.
- Vitamin B6.
- Vitamin B9 (folate).
- Vitamin B12.
- Vitamin C.
- Vitamin D.
- Vitamin E.
- Vitamin K.

Include cholesterol and saturated fat where food data is available.

Nutritional targets should use suitable age- and sex-specific reference values where applicable. Allow custom targets.

---

# 6. HOME DASHBOARD

Create a personalized dashboard that displays the user's daily health summary.

The dashboard should include:

### Daily nutrition summary

- Calories consumed.
- Daily calorie target.
- Remaining calories.
- Protein consumed.
- Carbohydrates consumed.
- Fat consumed.
- Fiber consumed.

Display macro progress using circular progress indicators or horizontal bars.

### Hydration summary

- Total water consumed.
- Daily water target.
- Remaining water.
- Quick-add water buttons.

### Activity summary

- Daily steps.
- Distance walked.
- Active minutes.
- Calories burned, where reliable data is available.

### Weight summary

- Current weight.
- Target weight.
- Weight difference.
- Weekly weight change.

### Dashboard widgets

Allow users to see:

- Today's meals.
- Upcoming hydration reminders.
- Step count.
- Nutrition progress.
- Weekly activity.
- Weight progress.
- Daily completion percentage.

Every dashboard element must retrieve real application data rather than displaying hardcoded sample values.

---

# 7. FOOD DATABASE AND MEAL TRACKING

This is one of the most important parts of the application.

Build a locally available food database containing pre-added foods and meals.

The database should include Indian and international foods.

### Food categories

- Breakfast.
- Lunch.
- Dinner.
- Snacks.
- High tea.
- Beverages.
- Fruits.
- Vegetables.
- Dairy.
- Grains.
- Cereals.
- Pulses and legumes.
- Meat.
- Seafood.
- Eggs.
- Nuts and seeds.
- Desserts.
- Bakery products.
- Fast food.

### Indian food database

Include commonly consumed Indian foods, such as:

- Roti.
- Chapati.
- Paratha.
- Rice.
- Dal.
- Rajma.
- Chole.
- Paneer.
- Curd.
- Buttermilk.
- Idli.
- Dosa.
- Upma.
- Poha.
- Khichdi.
- Thepla.
- Dhokla.
- Samosa.
- Pav bhaji.
- Khakhra.
- Sabzi.
- Biryani.
- Various Indian curries.

Include commonly consumed beverages, snacks, fruits and regional foods.

### International food database

Include:

- Oats.
- Eggs.
- Bread.
- Peanut butter.
- Chicken breast.
- Fish.
- Salmon.
- Tuna.
- Pasta.
- Potatoes.
- Sweet potatoes.
- Greek yogurt.
- Milk.
- Cheese.
- Tofu.
- Protein shakes.
- Salads.
- Sandwiches.
- Cereals.
- Nuts.

### Nutritional information

Each food item must have a nutritional profile containing:

- Food name.
- Category.
- Serving size.
- Weight in grams.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Fiber.
- Sugar.
- Sodium.
- Available micronutrients.

Use credible nutritional data sources such as USDA FoodData Central and suitable Indian food composition references.

Do not invent nutritional values and present them as verified facts.

Mark approximate or incomplete nutritional information appropriately.

### Meal logging

Users should be able to:

1. Search for food.
2. Select a food item.
3. Choose a serving size.
4. Enter the quantity.
5. Automatically calculate nutritional values.
6. Add the food to a meal.
7. Edit or delete an entry.

### Custom food creation

Allow users to manually enter:

- Food name.
- Serving size.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Fiber.
- Sugar.
- Micronutrients.

Save custom foods to the user's personal database.

### Meal categories

Provide separate meal logging sections for:

- Breakfast.
- Morning snack.
- Lunch.
- Evening snack.
- High tea.
- Dinner.
- Late-night snack.
- Custom meal.

### Custom recipes

Allow users to create recipes using multiple ingredients.

Calculate total recipe nutrition based on ingredient quantities.

Allow users to specify the number of servings.

Automatically calculate nutrition per serving.

### Frequently consumed foods

Include:

- Recent foods.
- Favorite foods.
- Saved meals.
- Saved recipes.
- Frequently consumed items.

Make meal logging fast and convenient.

---

# 8. DAILY, WEEKLY AND MONTHLY NUTRITION REPORTS

Create detailed nutrition reports.

### Daily report

Display:

- Total calories.
- Total protein.
- Total carbohydrates.
- Total fat.
- Total fiber.
- Micronutrient intake.
- Water consumption.
- Meals consumed.
- Remaining calorie budget.

### Weekly report

Display:

- Average daily calorie intake.
- Average protein consumption.
- Average carbohydrate consumption.
- Average fat consumption.
- Average water intake.
- Nutritional consistency.
- Days meeting calorie targets.
- Days meeting protein targets.

### Monthly report

Display nutritional trends and consistency over time.

Create interactive charts showing daily and weekly consumption.

Allow users to switch between day, week, month and custom date ranges.

---

# 9. PERSONALIZED DIET PLANNER

Create a dedicated diet planning module.

The application should automatically generate suggested daily meal plans based on:

- User's calorie target.
- Macro targets.
- Dietary preference.
- Food allergies.
- Food exclusions.
- Fitness goal.
- Preferred meal timings.
- Available food database.

### Meal plan structure

Generate plans containing:

- Breakfast.
- Morning snack.
- Lunch.
- Evening snack / High tea.
- Dinner.

Each meal should contain:

- Food name.
- Portion size.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Fiber.

The daily meal plan should display total calories and macros.

### Diet plan functionality

Allow users to:

- Generate a new diet plan.
- Replace individual meals.
- Replace individual food items.
- Change portion sizes.
- Save a diet plan.
- Edit a diet plan.
- Create their own meal plans.
- Create recurring weekly plans.
- Copy meals from previous days.

The system should recalculate all nutrition values whenever a meal is changed.

Make sure that recommendations respect allergies and dietary restrictions.

Do not present automated meal suggestions as medical prescriptions.

---

# 10. WATER AND HYDRATION TRACKER

Build a complete water tracking module.

### Functionality

- Daily water intake goal.
- Quick-add buttons (100 ml, 200 ml, 250 ml, 500 ml).
- Custom water quantity.
- Water consumption history.
- Daily progress visualization.
- Weekly hydration chart.
- Custom beverage logging.

Differentiate plain water from other beverages.

### Hydration reminders

Allow users to configure:

- Reminder frequency.
- Start time.
- End time.
- Quiet hours.
- Reminder days.
- Daily hydration target.

Send local notifications reminding users to drink water.

Users must be able to enable, disable and customize reminders.

Avoid sending notifications during configured sleeping hours.

---

# 11. ACTIVITY AND STEP TRACKING

Create a dedicated activity tracking module.

### Manual step entry

Allow users to enter their daily step count manually.

Allow them to update or correct previous entries.

### Samsung Health integration

Prioritize integration with Samsung Health.

Investigate the supported Samsung Health integration options and use Android Health Connect as the preferred interoperability layer where available.

Implement:

- Health Connect availability checks.
- Permission requests.
- Step data reading.
- Daily step totals.
- Historical step retrieval where supported.
- Synchronization.
- Permission revocation handling.
- Duplicate prevention.

If direct Samsung Health integration requires additional configuration or approval, document the requirements.

Do not pretend that Samsung Health synchronization works if the integration has not actually been implemented or tested.

### General Android compatibility

Support Health Connect-compatible applications and devices where possible.

### Activity dashboard

Display:

- Total daily steps.
- Daily step goal.
- Distance walked.
- Active minutes.
- Activity history.
- Weekly average steps.
- Monthly activity trends.

### Step goals

Allow users to set custom goals such as:

- 3,000 steps.
- 5,000 steps.
- 8,000 steps.
- 10,000 steps.
- Custom step goal.

### Walking progress

Include a visual progress ring and historical step charts.

If actual distance is unavailable, calculate an estimate using configurable stride length and label it as estimated.

---

# 12. IDLE AND MOVEMENT REMINDERS

Implement a sedentary lifestyle reminder system.

The application should remind users to move after extended periods of inactivity.

Features:

- Custom inactivity interval.
- Default reminder interval.
- Start and end time.
- Quiet hours.
- Daily reminder schedule.
- Enable/disable setting.

Example notifications:

- "You've been inactive for a while. Take a short walk!"
- "Time to stretch your legs."
- "A few minutes of movement can help break up your sitting time."

Use Android background scheduling appropriately.

Be transparent that Android background restrictions and battery optimization may affect reminder timing.

Do not claim to detect continuous physical inactivity unless a reliable activity data source is actually available.

---

# 13. WEIGHT AND BODY MEASUREMENT TRACKER

Build a comprehensive body measurement module.

### Weight tracking

Users should be able to enter:

- Current weight.
- Date.
- Optional notes.

Automatically display:

- Starting weight.
- Current weight.
- Target weight.
- Total weight lost or gained.
- Remaining weight to target.

### Weekly measurements

Include weekly check-in functionality.

Allow users to record their weight every week.

Create a historical record.

### Body measurements

Allow users to manually track:

- Waist.
- Chest.
- Hips.
- Neck.
- Arms.
- Thighs.
- Calves.

Allow custom measurement fields.

### Progress visualization

Create interactive charts for:

- Weight changes.
- Waist changes.
- Body measurements.
- Weekly averages.
- Monthly trends.

Allow users to select date ranges.

### BMI

Calculate BMI using height and current weight.

Display the corresponding standard BMI classification with a clear explanation of its limitations.

Do not treat BMI as a complete assessment of body composition.

---

# 14. FITNESS AND CALORIE EXPENDITURE

Create an activity logging section.

Include pre-added activity categories:

- Walking.
- Running.
- Cycling.
- Swimming.
- Gym workouts.
- Weight training.
- Yoga.
- Stretching.
- Sports.
- Hiking.
- Other activities.

Allow manual entry of:

- Activity name.
- Duration.
- Intensity.
- Estimated calories burned.
- Date and time.

Display historical activity logs.

Where possible, retrieve exercise information through Health Connect.

Clearly differentiate estimated calorie expenditure from measured or externally provided values.

Avoid automatically adding estimated exercise calories to the user's food calorie budget without an explicit setting.

---

# 15. NOTIFICATION AND REMINDER CENTER

Create a centralized notification settings page.

Include:

1. Water reminders.
2. Idle reminders.
3. Daily meal reminders.
4. Weight measurement reminders.
5. Daily nutrition summary.
6. Step goal reminders.
7. Weekly progress reminders.

Each notification category must have its own settings.

Allow users to configure:

- Notification enable/disable.
- Frequency.
- Time.
- Quiet hours.
- Notification days.

Implement Android notification channels.

Request notification permissions appropriately.

Use WorkManager or other suitable Android scheduling mechanisms, taking Android background restrictions into account.

---

# 16. ANALYTICS AND VISUALIZATION

Create a dedicated analytics section with attractive and interactive charts.

Required charts:

### Nutrition charts

- Daily calorie intake.
- Protein intake.
- Carbohydrate intake.
- Fat intake.
- Fiber intake.
- Micronutrient consumption.

### Weight charts

- Daily weight records.
- Weekly weight averages.
- Monthly weight trends.
- Progress toward target weight.

### Activity charts

- Daily steps.
- Weekly step averages.
- Activity duration.
- Estimated calories burned.

### Hydration charts

- Daily water intake.
- Weekly average.
- Progress toward hydration goal.

### Dashboard statistics

Display meaningful statistics such as:

- Current weight change.
- Average calorie intake.
- Average protein intake.
- Weekly step average.
- Hydration consistency.
- Nutrition goal completion rate.

All charts must use real stored application data.

Provide useful empty states when insufficient data exists.

---

# 17. PROFILE AND SETTINGS

Create a complete user profile section.

Include:

- Personal information.
- Fitness goals.
- Dietary preferences.
- Allergies.
- Calorie targets.
- Macro targets.
- Water target.
- Step target.
- Activity level.
- Measurement units.
- Theme preferences.
- Notification settings.
- Health Connect permissions.
- Data export.
- Data backup.
- Reset application data.

Allow users to update their information.

Recalculate relevant recommendations when personal information changes.

Maintain historical records when goals change.

---

# 18. DATA MANAGEMENT AND DATABASE STRUCTURE

Use Room Database with a well-structured relational schema.

Create appropriate entities and relationships.

Suggested database entities:

1. UserProfile
2. FitnessGoal
3. Food
4. FoodCategory
5. NutrientProfile
6. Meal
7. MealEntry
8. Recipe
9. RecipeIngredient
10. DietPlan
11. DietPlanMeal
12. WaterEntry
13. WeightEntry
14. BodyMeasurement
15. ActivityEntry
16. StepEntry
17. ReminderSettings
18. NotificationLog
19. DailyNutritionSummary
20. FavoriteFood
21. CustomFood

Use appropriate primary keys, foreign keys and database indexes.

Include:

- Database migrations.
- Data validation.
- Error handling.
- Repository pattern.
- DAO interfaces.
- Appropriate relationships.
- Reliable persistence.

The application should retain its data after restarting.

Avoid using temporary in-memory data for core functionality.

---

# 19. PRIVACY, SECURITY AND DATA OWNERSHIP

Health and nutrition information is personal data.

Implement privacy-conscious functionality.

Requirements:

- Store user data locally by default.
- Request only necessary permissions.
- Explain why Health Connect permissions are needed.
- Allow users to revoke access.
- Allow users to export their data.
- Allow users to delete their data.
- Do not transmit health information to external services without explicit consent.
- Do not hardcode API keys or secrets.
- Keep sensitive configuration out of source control.

Do not introduce unnecessary account registration or cloud dependencies in the initial MVP.

Design the architecture so that optional account synchronization and cloud backups can be introduced later.

---

# 20. FOOD DATABASE SEEDING

The initial application must not launch with an empty food database.

Create a meaningful preloaded database.

Requirements:

- Include at least 150 food entries.
- Include a substantial selection of Indian foods.
- Include international foods.
- Include common beverages.
- Include snacks and packaged-food placeholders where nutritional data is available.
- Include serving sizes and nutritional information.
- Include appropriate food categories.

Create seed data in a maintainable JSON, CSV or database format.

Allow future food database expansion without modifying the entire application.

Include a clear mechanism for users to create their own foods and meals.

Do not fabricate nutritional values to reach the target entry count. Label approximate data and include sources or provenance where available.

---

# 21. SEARCH AND FOOD DISCOVERY

Implement an efficient food search system.

Include:

- Search by food name.
- Search by category.
- Recent searches.
- Favorites.
- Recently consumed foods.
- Custom foods.
- Saved recipes.

Provide filtering and sorting.

Search should be responsive and work offline.

---

# 22. MVP SCREEN LIST

Build all of the following screens with working navigation:

1. Splash Screen.
2. Onboarding Screen.
3. User Profile Setup.
4. Fitness Goal Selection.
5. Dietary Preference Selection.
6. Calorie and Macro Goal Setup.
7. Home Dashboard.
8. Daily Nutrition Screen.
9. Food Search Screen.
10. Food Details Screen.
11. Add Food Screen.
12. Custom Food Creation Screen.
13. Recipe Builder.
14. Meal Logging Screen.
15. Diet Planner.
16. Weekly Meal Plan Screen.
17. Water Tracker.
18. Hydration History.
19. Activity Dashboard.
20. Step Tracker.
21. Health Connect Integration Screen.
22. Weight Tracker.
23. Body Measurements Screen.
24. Progress Analytics.
25. Nutrition Reports.
26. Notification Settings.
27. User Profile.
28. Application Settings.

You may combine closely related screens when it improves usability, but do not remove their underlying functionality.

---

# 23. FUNCTIONAL REQUIREMENTS AND ACCEPTANCE CRITERIA

The MVP will only be considered functional if the following scenarios work.

### Scenario 1: New user

A new user can:

- Complete onboarding.
- Enter personal information.
- Select a fitness goal.
- Calculate BMR and TDEE.
- Receive calorie and macro targets.
- Access the dashboard.

### Scenario 2: Food tracking

A user can:

- Search for a food.
- Select a serving size.
- Add it to breakfast.
- See updated calorie and macro totals.
- Edit or delete the entry.

### Scenario 3: Custom food

A user can create a custom food, save it and use it in future meals.

### Scenario 4: Diet planning

A user can generate a daily meal plan, replace meals, change serving sizes and see recalculated nutritional values.

### Scenario 5: Hydration

A user can add water, view their remaining target and receive scheduled reminders.

### Scenario 6: Activity

A user can manually enter steps and view activity history.

When Health Connect is available and authorized, the application should be able to retrieve supported step data.

### Scenario 7: Weight tracking

A user can record weekly weight, view previous entries and see progress on a chart.

### Scenario 8: Notifications

A user can configure and receive water, meal and idle reminders subject to Android scheduling and permission restrictions.

### Scenario 9: Persistence

All important user data must remain available after closing and reopening the application.

### Scenario 10: Analytics

All charts and statistics must reflect actual logged information.

---

# 24. TESTING AND QUALITY ASSURANCE

Implement proper testing.

Include:

- Unit tests for BMR calculations.
- Unit tests for TDEE calculations.
- Unit tests for macro calculations.
- Unit tests for food quantity scaling.
- Unit tests for recipe calculations.
- Unit tests for calorie totals.
- Unit tests for BMI.
- Repository tests.
- Database tests.
- ViewModel tests.
- UI navigation tests.
- Basic notification scheduling tests.

Test edge cases:

- Empty user profile.
- Invalid weight.
- Missing height.
- Zero food quantity.
- Missing nutrient information.
- Duplicate activity entries.
- Missing Health Connect permissions.
- Database migration.
- Notification permission denied.

Fix compilation errors and major runtime issues before delivery.

---

# 25. DEVELOPMENT PHASES

Develop the application in the following phases.

### Phase 1 — Foundation

- Android project setup.
- Material 3 theme.
- Navigation.
- Room database.
- User onboarding.
- Profile management.
- BMR and TDEE calculations.

### Phase 2 — Nutrition

- Food database.
- Food search.
- Meal logging.
- Macro tracking.
- Micronutrient tracking.
- Recipe builder.
- Nutrition dashboard.

### Phase 3 — Diet planning

- Personalized meal plans.
- Food substitutions.
- Meal scheduling.
- Weekly diet plans.
- Saved recipes.

### Phase 4 — Health tracking

- Water tracker.
- Notifications.
- Manual step tracking.
- Health Connect integration.
- Weight tracking.
- Body measurements.
- Activity logging.

### Phase 5 — Analytics

- Nutrition charts.
- Weight charts.
- Activity charts.
- Hydration charts.
- Weekly and monthly reports.

### Phase 6 — Polish and testing

- UI refinement.
- Error handling.
- Performance improvements.
- Database validation.
- Unit testing.
- Integration testing.
- Build verification.

Do not stop after creating the foundation or the first few screens.

The objective is to deliver the entire defined MVP.

---

# 26. FUTURE-READY FEATURES (ARCHITECTURE PREPARATION)

These features do not need to be fully implemented in the initial MVP, but the architecture should make them possible without major restructuring.

- Barcode scanning for packaged food.
- Food image recognition.
- AI-powered meal recommendations.
- AI nutrition assistant.
- Meal suggestions based on remaining macros.
- Wear OS companion application.
- Samsung Galaxy Watch integration.
- Smart scale integration.
- Cloud synchronization.
- Multiple user profiles.
- Dietitian or coach dashboard.
- Grocery shopping lists.
- Restaurant food database.
- Exportable PDF nutrition reports.
- Photo-based weight and body transformation journal.
- Additional health data integrations.

Do not build fake buttons or nonfunctional placeholders for these features. Clearly distinguish future functionality from completed MVP functionality.

---

# 27. FINAL DELIVERABLES — VERY IMPORTANT

I want the actual project, not just an explanation of how to build it.

Deliver the following:

### A. Complete Android Studio project

Provide the entire source code with:

- Kotlin files.
- Jetpack Compose UI.
- Gradle configuration.
- Room database.
- Data models.
- Repositories.
- ViewModels.
- Navigation.
- Notification implementation.
- Health Connect integration.
- Seed food database.
- Assets and resources.
- Tests.

### B. Buildable Android application

Generate:

- Debug APK.
- Release APK if signing configuration permits.
- Complete Android Studio project.

### C. Project documentation

Include a README.md explaining:

- Project overview.
- Technology stack.
- Installation instructions.
- How to open the project in Android Studio.
- How to build the APK.
- Database structure.
- Food database format.
- How notifications work.
- Health Connect setup.
- Samsung Health integration requirements.
- Known limitations.
- Future development roadmap.

### D. Project ZIP

Package the complete project into one ZIP file.

The ZIP must contain the Android Studio project and all required source files.

Do not include unnecessary build caches or massive generated directories.

### E. Build verification

Before delivery:

1. Verify the Gradle project structure.
2. Run the available compilation tasks.
3. Resolve compilation errors.
4. Run relevant automated tests.
5. Verify the APK generation.
6. Confirm that the project can be opened in Android Studio.
7. Verify that the ZIP contains all required source files.

If you cannot execute a build or test, explicitly disclose that limitation rather than claiming it passed.

---

# 28. IMPORTANT DEVELOPMENT INSTRUCTIONS

Follow these instructions throughout development:

1. Build a real application, not a static visual prototype.
2. Do not use hardcoded values for dynamic dashboard information.
3. Every major button must perform its intended action.
4. All calculations must be functional.
5. All core information must persist in the database.
6. All charts must be connected to actual data.
7. The food database must contain preloaded entries.
8. Manual entry must remain available even when external integrations are unavailable.
9. Samsung Health integration must be implemented honestly and tested where possible.
10. The application must remain usable offline.
11. Follow proper Android development conventions.
12. Maintain clean, modular and maintainable code.
13. Avoid unnecessary complexity and paid services.
14. Never silently omit a requested feature.
15. Clearly document anything that cannot be implemented within the MVP.

If the entire project cannot fit into one response, work across multiple development stages while maintaining the same project structure and implementation decisions.

Do not replace implementation with lengthy explanations.

Do not stop at a feature list, UI mockup, architecture diagram or boilerplate.

**BUILD THE ACTUAL APPLICATION.**

The final goal is a working, polished, extensible Android nutrition and lifestyle tracking MVP that I can download, open in Android Studio, build, install on a Samsung Galaxy smartphone, and continue developing.