# MASTER PROMPT: COMPLETE APPLICATION REDESIGN, BUG FIXING, INDIAN FOOD DATABASE EXPANSION & HYDRATION AUTOMATION

You are working on an existing Android nutrition, fitness, and lifestyle tracking application.

Your task is to take the EXISTING PROJECT and significantly improve its overall quality, functionality, visual design, reliability, and user experience.

This is not a request to create a new project from scratch.

You must first inspect the entire existing codebase, understand its architecture, identify existing functionality, locate bugs, and then implement the requested changes while preserving working features.

The ultimate objective is to transform the existing application into a premium-quality, commercially viable nutrition and lifestyle tracking application.

There are four primary priorities:

1. Complete premium neumorphic UI/UX redesign.
2. Comprehensive project-wide bug identification and resolution.
3. Extensive Indian food database expansion with accurate nutritional information.
4. Fully functional scheduled hydration notification system using the exact schedule specified below.

Do not merely provide recommendations or a proposed implementation. Make actual changes to the project files.

---

# PART 1 — COMPLETE PREMIUM NEUMORPHIC DESIGN SYSTEM

## 1.1 Design philosophy

Redesign the entire application using a sophisticated, premium neumorphic design language.

The application should feel like a high-end commercial health and fitness application rather than a generic Android application.

Use modern, carefully implemented neumorphism with:

- Soft extruded surfaces.
- Subtle dual-direction shadows.
- Recessed and inset surfaces.
- Softly elevated cards.
- Rounded corners.
- Smooth tonal transitions.
- Carefully controlled contrast.
- Minimal visual clutter.
- Premium typography.
- Refined spacing.
- Elegant progress indicators.
- Consistent component styling.

The design must be consistent throughout the entire application.

Do not apply neumorphism only to the dashboard. Every screen, including settings, food search, meal logging, analytics, hydration, weight tracking, and onboarding, must follow the same design system.

## 1.2 Light mode design

Create a sophisticated light neumorphic theme.

Suggested visual direction:

- Background: warm off-white or very light neutral grey.
- Surface: slightly lighter than the background.
- Elevated cards: soft white-grey surfaces.
- Shadows: subtle darker-grey bottom/right shadows and lighter upper/left highlights.
- Text: deep charcoal.
- Secondary text: muted grey.
- Accent: tasteful premium green, teal, or another consistent health-oriented accent.

Suggested base colors:

- Background: #E9EDF2
- Surface: #EDF1F5
- Primary text: #202833
- Secondary text: #748091
- Accent: #35A98A
- Success: #43A985
- Warning: #E6A64A
- Error: #D96868

These are initial design references, not mandatory hardcoded colors.

Implement a centralized color system that can be adjusted globally.

### Neumorphic components

Create reusable components for:

- Elevated cards.
- Recessed input fields.
- Neumorphic buttons.
- Circular progress indicators.
- Toggle switches.
- Navigation bar.
- Selection chips.
- Progress bars.
- Search fields.
- Dialogs.
- Bottom sheets.
- Food cards.
- Dashboard widgets.
- Notification settings.
- Chart containers.

Ensure that components remain readable and accessible.

## 1.3 Dark mode design

Dark mode must be designed independently and properly.

Do not simply invert the light-mode colors.

Use a sophisticated dark neumorphic visual language.

Suggested palette:

- Background: #171B23
- Surface: #1D232D
- Elevated surface: #242C38
- Primary text: #F1F4F8
- Secondary text: #A0AAB8
- Accent: #55C9A5

Use subtle shadows, slightly lighter highlights, and controlled tonal differences.

Neumorphism in dark mode should look refined rather than muddy, flat, or excessively contrasted.

Ensure that:

- Cards remain distinguishable.
- Input fields remain visible.
- Text remains readable.
- Charts remain legible.
- Progress indicators remain clear.
- Navigation remains understandable.
- Buttons have clear pressed and disabled states.

Do not use pure black backgrounds everywhere.

## 1.4 Theme switching

Implement proper theme management.

Provide three settings:

- Light.
- Dark.
- System default.

Requirements:

1. Theme selection must persist after application restart.
2. System default must follow the Android device's theme.
3. Switching themes must update the entire application.
4. No screen should retain outdated colors.
5. All dialogs, bottom sheets, navigation elements and charts must update.
6. Theme changes should happen without requiring application restart.
7. Store theme preferences using DataStore or the existing appropriate persistence layer.

## 1.5 Typography and iconography

Use a premium typography system.

Requirements:

- Consistent font hierarchy.
- Clear heading sizes.
- Readable body text.
- Proper numerical typography for calorie and macro values.
- Consistent icon dimensions.
- Consistent icon stroke weights.

Use Material Symbols or an appropriate consistent icon family.

Do not mix unrelated icon styles.

## 1.6 Animations and interactions

Add subtle and purposeful animations.

Examples:

- Smooth progress ring animation.
- Animated macro progress updates.
- Soft button press effects.
- Smooth bottom navigation transitions.
- Card expansion animations.
- Animated theme switching.
- Subtle loading transitions.
- Smooth chart rendering.

Keep animations lightweight and avoid excessive movement.

Support Android accessibility settings, including reduced motion where practical.

## 1.7 Neumorphism accessibility requirements

Neumorphism must never compromise usability.

Do not rely solely on shadows to communicate important information.

Every interactive control must have clear:

- Enabled state.
- Disabled state.
- Pressed state.
- Selected state.
- Focus state.

Maintain accessible contrast, touch target sizes and screen-reader descriptions.

Use at least approximately 48dp touch targets for important interactive elements.

---

# PART 2 — COMPLETE PROJECT-WIDE BUG AUDIT AND REPAIR

This section is extremely important.

The existing project currently contains bugs and errors.

Do not limit debugging to visible UI problems.

Perform a comprehensive audit of the entire application.

## 2.1 Initial codebase inspection

Before modifying anything:

1. Inspect the entire project directory.
2. Inspect all Kotlin source files.
3. Inspect all Compose UI files.
4. Inspect every ViewModel.
5. Inspect repositories.
6. Inspect database entities.
7. Inspect DAOs.
8. Inspect database migrations.
9. Inspect dependency injection.
10. Inspect navigation.
11. Inspect Gradle configuration.
12. Inspect notification scheduling.
13. Inspect Health Connect integration.
14. Inspect data models.
15. Inspect all existing calculations.
16. Inspect resources and themes.
17. Inspect existing tests.

Understand how the current application works.

Create an internal inventory of existing features and their implementation status.

Do not delete working functionality simply because it is inconvenient to modify.

## 2.2 Compilation and build errors

Identify and fix:

- Kotlin compilation errors.
- Gradle configuration errors.
- Dependency conflicts.
- Missing imports.
- Unresolved references.
- Incorrect package declarations.
- Invalid resource references.
- Manifest configuration problems.
- Compose compiler compatibility problems.
- Incorrect plugin versions.
- Build configuration inconsistencies.
- Resource merging errors.

Verify that the project builds successfully.

## 2.3 Asynchronous and concurrency bugs

Pay special attention to asynchronous operations and synchronization problems.

Inspect for:

- Incorrect coroutine scopes.
- Improper Dispatchers usage.
- Blocking main-thread operations.
- Unhandled coroutine exceptions.
- Race conditions.
- Duplicate database writes.
- Concurrent update conflicts.
- Incorrect Flow collection.
- StateFlow inconsistencies.
- SharedFlow misuse.
- Lifecycle-related bugs.
- Stale UI states.
- Multiple simultaneous requests.
- Incorrect cancellation handling.
- Background task conflicts.
- WorkManager scheduling issues.

Ensure that:

- UI operations remain responsive.
- Database operations do not block the main thread.
- Coroutines are lifecycle-aware.
- Errors are properly propagated.
- State changes are consistent.
- Repeated actions do not create duplicate records.
- Background work can recover from failure.

## 2.4 Database integrity

Audit the Room database thoroughly.

Check:

- Entity relationships.
- Foreign keys.
- Primary keys.
- Unique constraints.
- DAO queries.
- Transaction boundaries.
- Database migrations.
- Type converters.
- Nullability.
- Data validation.
- Indexes.
- Duplicate records.
- Incorrect delete/update behavior.

Do not simply destroy and recreate the database to solve migration problems.

Preserve existing user data.

Implement proper migrations for all schema changes.

Where destructive migration is unavoidable in a development-only environment, clearly explain it and obtain explicit approval before using it on an existing database containing user information.

## 2.5 Nutrition calculation bugs

Verify every calculation.

Check:

- BMR.
- TDEE.
- BMI.
- Calorie targets.
- Macronutrient targets.
- Food quantity scaling.
- Meal nutrition totals.
- Recipe calculations.
- Daily nutrition totals.
- Weekly averages.
- Micronutrient totals.
- Hydration totals.
- Weight changes.
- Activity summaries.

Test decimal values and different serving sizes.

For example:

If a food contains 200 kcal per 100 g, entering 150 g must produce 300 kcal.

Ensure that all meal totals update immediately and correctly.

Avoid floating-point precision errors where they could affect displayed nutrition totals.

Use appropriate decimal or numeric representations for calculations and persistence.

## 2.6 UI and navigation bugs

Check for:

- Broken navigation.
- Incorrect back navigation.
- Blank screens.
- Crashes during screen transitions.
- Incorrect recomposition.
- Incorrect state restoration.
- Keyboard covering input fields.
- Dialog rendering problems.
- Bottom navigation inconsistencies.
- Incorrect scrolling.
- Screen overflow.
- Layout issues on different screen sizes.
- Theme inconsistencies.

All existing major features must remain accessible.

## 2.7 Notification bugs

Audit the existing notification system.

Check:

- Notification channels.
- Runtime notification permissions.
- Scheduling.
- Rescheduling after reboot.
- Time-zone changes.
- Duplicate reminders.
- Cancelled reminders.
- Quiet hours.
- Background restrictions.
- WorkManager execution.
- Exact alarm requirements where applicable.

Fix all issues.

## 2.8 Error handling and logging

Implement consistent error handling.

Use:

- Meaningful error states.
- User-friendly messages.
- Appropriate logging.
- Retry mechanisms where appropriate.
- Input validation.
- Graceful failure handling.

Do not silently swallow exceptions.

Do not display raw stack traces to users.

Do not catch every exception and pretend the operation succeeded.

## 2.9 Testing and verification

Create or improve automated tests for the critical functionality.

At minimum:

- Calculation unit tests.
- Food database tests.
- Repository tests.
- ViewModel tests.
- DAO tests.
- Migration tests.
- Notification scheduling tests.
- Navigation tests.
- UI tests for critical flows.

Run:

- Gradle compilation.
- Unit tests.
- Instrumented tests where an emulator/device is available.
- Static analysis where configured.
- APK generation.

Maintain a bug-fix report containing:

| Issue | Root cause | Fix implemented | Verification |
|---|---|---|---|

Do not claim a bug has been fixed without verifying the relevant behavior.

---

# PART 3 — EXTENSIVE INDIAN FOOD DATABASE

This is another major priority.

The food database must be significantly expanded to include the foods Indians actually consume in everyday household cooking.

Do not limit Indian food coverage to a handful of generic entries such as roti, rice, dal and paneer.

I want an extensive database covering regional Indian cuisines, everyday household meals, traditional dishes, snacks, beverages and different preparation methods.

## 3.1 Indian food coverage

Organize foods by regional cuisine and food category.

Include:

- Gujarati cuisine.
- Punjabi cuisine.
- Rajasthani cuisine.
- Maharashtrian cuisine.
- South Indian cuisine.
- Bengali cuisine.
- Assamese cuisine.
- Odia cuisine.
- Bihari cuisine.
- Uttar Pradesh cuisine.
- Kashmiri cuisine.
- Himachali cuisine.
- Goan cuisine.
- Kerala cuisine.
- Tamil cuisine.
- Andhra cuisine.
- Telangana cuisine.
- Karnataka cuisine.
- Northeastern Indian cuisines.

Ensure that common household dishes are represented across these regions.

## 3.2 Rotis, breads and flatbreads

Include separate food entries for:

- Whole wheat chapati.
- Phulka.
- Roti.
- Gujarati rotli.
- Bajra rotla.
- Jowar rotla.
- Makki di roti.
- Ragi roti.
- Nachni bhakri.
- Jowar bhakri.
- Bajra bhakri.
- Missi roti.
- Tandoori roti.
- Rumali roti.
- Roomali roti.
- Plain paratha.
- Aloo paratha.
- Methi paratha.
- Gobi paratha.
- Paneer paratha.
- Lachha paratha.
- Thepla.
- Methi thepla.
- Dhebra.
- Khakhra.
- Puri.
- Bhatura.
- Naan.
- Garlic naan.
- Kulcha.
- Appam.
- Neer dosa.
- Ragi dosa.

Differentiate preparation methods, flour types and added fats.

## 3.3 Indian sabzis and vegetable dishes

Include separate entries for:

- Bhindi sabzi.
- Bhindi masala.
- Aloo bhindi.
- Baingan bharta.
- Baingan bharta with mustard oil.
- Aloo baingan.
- Bharwa baingan.
- Sev tameta.
- Ringan bateta.
- Undhiyu.
- Gujarati ringan no olo.
- Tinda sabzi.
- Lauki sabzi.
- Dudhi chana dal.
- Turai sabzi.
- Tori sabzi.
- Karela sabzi.
- Stuffed karela.
- Gobi aloo.
- Aloo matar.
- Matar paneer.
- Palak paneer.
- Paneer bhurji.
- Cabbage sabzi.
- Beans sabzi.
- Carrot peas sabzi.
- Mixed vegetable sabzi.
- Drumstick sabzi.
- Pumpkin sabzi.
- Chana saag.
- Sarson ka saag.
- Methi aloo.
- Palak corn.
- Mushroom masala.
- Vegetable korma.

Include regional variations and differences in oil usage.

## 3.4 Dal, legumes and pulses

Include:

- Gujarati dal.
- Toor dal.
- Moong dal.
- Moong dal tadka.
- Masoor dal.
- Urad dal.
- Chana dal.
- Panchmel dal.
- Dal fry.
- Dal makhani.
- Dal dhokli.
- Khichdi.
- Moong khichdi.
- Masala khichdi.
- Kadhi khichdi.
- Rajma.
- Rajma masala.
- Chole.
- Chana masala.
- Kala chana.
- White chana.
- Sprouted moong.
- Sprouted moth beans.
- Matki usal.
- Gujarati vaghareli dal.

## 3.5 Rice and grain-based dishes

Include:

- Plain steamed rice.
- Jeera rice.
- Ghee rice.
- Brown rice.
- Hand-pounded rice.
- Lemon rice.
- Curd rice.
- Tomato rice.
- Vegetable pulao.
- Peas pulao.
- Biryani.
- Vegetable biryani.
- Chicken biryani.
- Khichdi.
- Pongal.
- Bisi bele bath.
- Tamarind rice.
- Coconut rice.
- Poha.
- Kanda poha.
- Batata poha.
- Upma.
- Daliya.
- Millet khichdi.

## 3.6 Gujarati household food database

Give special attention to Gujarati household meals.

Include:

- Rotli.
- Bajra rotla.
- Jowar rotla.
- Thepla.
- Methi thepla.
- Dhebra.
- Khakhra.
- Handvo.
- Khaman.
- Dhokla.
- Khandvi.
- Fafda.
- Patra.
- Muthiya.
- Sev tameta.
- Undhiyu.
- Gujarati dal.
- Gujarati kadhi.
- Dal dhokli.
- Vaghareli khichdi.
- Moong khichdi.
- Vagharelo rotlo.
- Ringan no olo.
- Bateta nu shaak.
- Bhinda nu shaak.
- Tindora nu shaak.
- Dudhi nu shaak.
- Tuvar lilva nu shaak.
- Valor papdi.
- Gujarati kadhi khichdi.
- Doodhpak.
- Shrikhand.
- Basundi.
- Mohanthal.
- Sukhdi.
- Lapsi.
- Gol papdi.
- Sev usal.

Include common Gujarati thali combinations as well.

## 3.7 Breakfast foods

Include:

- Idli.
- Rava idli.
- Masala dosa.
- Plain dosa.
- Uttapam.
- Medu vada.
- Poha.
- Upma.
- Sabudana khichdi.
- Aloo paratha.
- Methi paratha.
- Besan chilla.
- Moong dal chilla.
- Pesarattu.
- Appam.
- Puttu.
- Vegetable sandwich.
- Bread omelette.
- Boiled eggs.
- Omelette.
- Oats.
- Milk porridge.
- Daliya.
- Sprouts salad.

## 3.8 Indian snacks and high-tea foods

Include:

- Samosa.
- Kachori.
- Dhokla.
- Khaman.
- Fafda.
- Jalebi.
- Pakora.
- Bhajiya.
- Onion pakora.
- Mirchi bhajiya.
- Batata vada.
- Vada pav.
- Dabeli.
- Misal pav.
- Pav bhaji.
- Sev puri.
- Bhel puri.
- Pani puri.
- Dahi puri.
- Chana chaat.
- Corn chaat.
- Roasted chana.
- Makhana.
- Peanuts.
- Khakhra.
- Chakli.
- Mathri.
- Namkeen.
- Banana chips.

## 3.9 Indian dairy, beverages and desserts

Include:

- Cow milk.
- Buffalo milk.
- Skimmed milk.
- Toned milk.
- Buttermilk.
- Chaas.
- Lassi.
- Sweet lassi.
- Salted lassi.
- Plain curd.
- Greek yogurt.
- Paneer.
- Homemade paneer.
- Ghee.
- Butter.
- Tea with milk.
- Masala chai.
- Black tea.
- Coffee.
- Filter coffee.
- Nimbu pani.
- Coconut water.
- Sugarcane juice.
- Aam panna.

Desserts:

- Gulab jamun.
- Rasgulla.
- Rasmalai.
- Kheer.
- Payasam.
- Halwa.
- Gajar halwa.
- Moong dal halwa.
- Sooji halwa.
- Shrikhand.
- Basundi.
- Ladoo.
- Besan ladoo.
- Motichoor ladoo.
- Peda.
- Barfi.
- Jalebi.
- Malpua.
- Mysore pak.

## 3.10 Food preparation variations

This is critical.

The same dish can have significantly different nutritional values depending on preparation.

For example:

- Bhindi sabzi cooked with 1 teaspoon of oil.
- Bhindi sabzi cooked with 2 tablespoons of oil.
- Bhindi sabzi without oil.
- Bhindi masala with onion and tomato.
- Restaurant-style bhindi masala.

These must not all be treated as nutritionally identical.

Where useful, provide variants such as:

- Homemade.
- Restaurant-style.
- Low-oil.
- Standard preparation.
- High-oil.
- With ghee.
- Without ghee.

Store recipe ingredients and preparation assumptions where possible.

## 3.11 Nutritional information for every food

Each food should contain:

### Identification

- Food ID.
- Food name.
- English name.
- Original/regional name where relevant.
- Alternative spellings.
- Regional cuisine.
- Food category.
- Preparation style.
- Vegetarian/non-vegetarian classification.
- Dietary tags.

### Serving information

- Standard serving size.
- Serving unit.
- Weight in grams.
- Number of pieces where appropriate.
- Household serving description.

Examples:

- 1 medium chapati.
- 1 medium rotli.
- 1 medium bajra rotla.
- 1 katori dal.
- 1 bowl sabzi.
- 1 glass chaas.
- 1 tablespoon ghee.

Allow users to convert servings to grams where reliable weights are available.

### Macronutrients

- Calories.
- Protein.
- Carbohydrates.
- Total fat.
- Saturated fat.
- Monounsaturated fat where available.
- Polyunsaturated fat where available.
- Fiber.
- Total sugars.

### Micronutrients

Where data is available, include:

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
- Vitamin B9.
- Vitamin B12.
- Vitamin C.
- Vitamin D.
- Vitamin E.
- Vitamin K.

Never fabricate exact micronutrient information when a reliable source is unavailable.

Use null/unknown values for missing data and distinguish them from actual zero values.

## 3.12 Data sources and accuracy

Use reliable nutritional sources.

Prioritize:

- Indian Food Composition Tables from ICMR-NIN.
- USDA FoodData Central.
- Credible published food composition datasets.
- Verified ingredient-based recipe calculations.

Every database record should ideally contain:

- Source.
- Source reference.
- Data quality status.
- Preparation assumptions.
- Whether values are measured, sourced or estimated.

For homemade composite dishes, calculate nutrition from ingredients when possible.

Do not assign the nutritional values of a generic food to a different regional dish without justification.

## 3.13 Food database scale

Aim for a substantial initial Indian food database, preferably 500 or more distinct food and preparation entries over time.

Prioritize completeness and accuracy over artificially inflating the entry count.

Do not create hundreds of duplicate foods simply by changing their names.

The food database must be:

- Searchable.
- Categorized.
- Offline-accessible.
- Expandable.
- Editable through custom entries.
- Properly seeded.
- Compatible with the existing Room database.

Do not overwrite users' existing custom foods.

---

# PART 4 — CUSTOM HYDRATION NOTIFICATION SYSTEM

Implement a dedicated hydration reminder system using the exact default schedule below.

The application should provide a preconfigured daily hydration routine totaling 2,500 ml.

This must be a real working notification system, not merely a visual schedule.

## 4.1 Default hydration schedule

Use the following exact schedule:

| Time | Amount | Running total | Daily anchor / habit |
|---|---:|---:|---|
| 8:00 AM | 500 ml | 500 ml | Immediately after waking up |
| 9:30 AM | 250 ml | 750 ml | With or shortly after breakfast |
| 11:00 AM | 250 ml | 1,000 ml | Mid-morning work break |
| 12:30 PM | 250 ml | 1,250 ml | Before lunch |
| 2:00 PM | 250 ml | 1,500 ml | Afternoon hydration |
| 3:30 PM | 250 ml | 1,750 ml | Afternoon break |
| 5:00 PM | 250 ml | 2,000 ml | End of standard workday |
| 6:30 PM | 250 ml | 2,250 ml | Early evening / walk |
| 8:00 PM | 150 ml | 2,400 ml | Alongside dinner |
| 9:30 PM | 100 ml | 2,500 ml | Small final drink before winding down |

The default daily target must therefore be 2.5 litres.

## 4.2 Hydration reminder screen

Create a dedicated hydration page.

It must display:

- Daily hydration target.
- Water consumed today.
- Remaining water.
- Percentage completed.
- Number of completed reminders.
- Upcoming reminder.
- Daily schedule.
- Historical hydration data.

Use an attractive neumorphic progress visualization.

Display the water progress in both millilitres and litres.

## 4.3 Notification content

Create meaningful notification messages.

Examples:

8:00 AM:

"Good morning! Time to hydrate. Drink 500 ml of water to start your day."

9:30 AM:

"Hydration check! Have 250 ml of water with or after breakfast."

11:00 AM:

"Take a short break and drink 250 ml of water."

12:30 PM:

"Your pre-lunch hydration reminder: 250 ml of water."

2:00 PM:

"Time to hydrate. Add another 250 ml to your daily progress."

3:30 PM:

"Afternoon hydration break! Drink 250 ml of water."

5:00 PM:

"Workday hydration check: 250 ml of water."

6:30 PM:

"Before your evening walk or workout, remember your 250 ml of water."

8:00 PM:

"Enjoy your dinner and remember your 150 ml hydration reminder."

9:30 PM:

"Your final hydration reminder: 100 ml of water before winding down."

Use the actual scheduled quantity in the notification.

## 4.4 Notification actions

Each hydration notification should provide useful actions where supported.

At minimum:

- "Logged"
- "Remind me later"
- "Open app"

When the user selects "Logged":

1. Record the scheduled quantity.
2. Update the daily hydration total.
3. Update the progress visualization.
4. Mark that reminder as completed.
5. Prevent duplicate logging.

When the user selects "Remind me later":

- Reschedule the reminder for a configurable short delay.
- Do not accidentally create duplicate scheduled reminders.

When the user selects "Open app":

- Open the hydration tracker.

All notification actions must work correctly even if the application is not currently open.

## 4.5 Schedule customization

Allow users to:

- Enable or disable the full schedule.
- Enable or disable individual reminders.
- Change individual reminder times.
- Change individual water quantities.
- Change the daily hydration target.
- Add new reminders.
- Delete reminders.
- Adjust quiet hours.
- Select active weekdays.

When the daily target is changed, update the schedule's running totals and progress calculations.

Do not automatically assume the user must consume exactly 2.5 litres.

The default schedule is a configurable habit template, not a universal medical hydration prescription.

Allow users to customize intake based on their individual needs and clinician guidance where relevant.

## 4.6 Dynamic scheduling

Implement scheduling using appropriate Android background scheduling APIs.

Requirements:

- Use WorkManager or an appropriate scheduling mechanism.
- Use exact alarms only where genuinely necessary and permitted.
- Handle notification permissions.
- Handle Android battery optimization limitations.
- Reschedule reminders after reboot where necessary.
- Handle time-zone changes.
- Handle daylight-saving changes.
- Handle app updates.
- Avoid duplicate reminders.
- Cancel obsolete scheduled reminders.
- Recover from scheduling failures.
- Persist reminder configurations in Room or the existing appropriate data layer.

Do not rely on a continuously running background service.

Do not promise exact delivery times where Android does not guarantee them.

## 4.7 Hydration history

Store:

- Date.
- Reminder ID.
- Scheduled time.
- Scheduled quantity.
- Actual logged quantity.
- Completion status.
- Logging timestamp.
- Source (notification, manual entry, scheduled reminder).

Support:

- Manual water entry.
- Editing incorrect entries.
- Deleting entries.
- Historical day selection.
- Daily summaries.
- Weekly charts.

Prevent the same reminder from being logged twice.

## 4.8 Hydration behavior

When a user manually records water:

- Update the daily total immediately.
- Update the progress indicator.
- Recalculate the remaining target.
- Preserve the scheduled reminder history.

Do not automatically log water simply because a notification was displayed.

Only record intake after an explicit user action.

Do not encourage excessive consumption or force users to drink water late at night.

---

# PART 5 — FULL APPLICATION INTEGRATION

All requested improvements must integrate with the existing application.

The following areas must be reviewed:

1. Home dashboard.
2. Nutrition tracking.
3. Food search.
4. Food details.
5. Meal logging.
6. Recipe builder.
7. Diet planner.
8. Macro tracking.
9. Micronutrient tracking.
10. Water tracker.
11. Hydration reminders.
12. Activity tracking.
13. Steps.
14. Health Connect.
15. Weight tracking.
16. Body measurements.
17. Analytics.
18. Notifications.
19. Profile.
20. Settings.

The neumorphic design must be applied consistently to every area.

All data must flow through the existing application architecture correctly.

Avoid introducing a second database, duplicate repositories or parallel state-management systems without a genuine architectural reason.

---

# PART 6 — PERFORMANCE AND OPTIMIZATION

Optimize the application for real Samsung Galaxy smartphones.

Requirements:

- Smooth scrolling.
- Efficient food database search.
- Lazy rendering for long lists.
- Efficient chart rendering.
- Avoid unnecessary recompositions.
- Avoid memory leaks.
- Avoid blocking the UI thread.
- Efficient database queries.
- Proper pagination or incremental loading where useful.
- Stable state management.
- Lightweight animations.
- Responsive layouts.

Test on different screen sizes and Android versions where possible.

Ensure the application remains usable on mid-range Android devices.

---

# PART 7 — FINAL VERIFICATION AND DELIVERABLES

After completing all modifications:

## 7.1 Build verification

Run the appropriate Gradle commands.

At minimum, attempt:

- Clean build.
- Debug compilation.
- Unit tests.
- Relevant instrumented tests.
- Lint/static analysis.
- Debug APK generation.

Resolve all errors that can be reproduced and fixed.

## 7.2 Feature verification

Verify the following:

- Light mode works.
- Dark mode works.
- System theme works.
- Theme persists after restart.
- All major screens follow neumorphic styling.
- Food search works.
- Indian food entries are available offline.
- Food nutritional values calculate correctly.
- Meal logging works.
- Recipes calculate correctly.
- Macro tracking works.
- Micronutrient tracking works where data is available.
- Hydration schedule contains all ten default reminders.
- The schedule totals exactly 2,500 ml.
- Notification actions work.
- Hydration entries persist.
- No duplicate hydration logging occurs.
- Manual step entry works.
- Health Connect integration handles missing permissions.
- Weight tracking works.
- Analytics use real database information.
- No major navigation crashes occur.
- Existing user data is preserved.

## 7.3 Bug-fix report

Provide a concise report documenting:

- Bugs discovered.
- Root causes.
- Files modified.
- Fixes implemented.
- Tests performed.
- Remaining known limitations.

Do not claim zero bugs simply because compilation succeeded.

## 7.4 Final project delivery

Deliver:

1. Complete modified Android Studio project.
2. All updated Kotlin source files.
3. All updated Compose UI components.
4. Updated theme and design system.
5. Database schema and migrations.
6. Expanded Indian food seed database.
7. Hydration notification implementation.
8. Updated tests.
9. README documentation.
10. Debug APK.
11. Release APK if signing configuration permits.
12. Complete project ZIP.

Do not provide only code snippets.

Do not provide only a visual prototype.

Do not omit source files.

The ZIP must contain everything required to open the project in Android Studio and continue development.

---

# FINAL INSTRUCTIONS TO THE DEVELOPMENT AGENT

Work directly on the existing project.

First inspect and understand the project. Then create an implementation plan, but do not stop at the plan.

Implement the requested changes, verify them, and deliver the actual updated project.

Preserve all working existing features.

Do not use fake data for live dashboard functionality.

Do not use fake notification behavior.

Do not fabricate nutritional information.

Do not silently skip broken functionality.

Do not introduce unnecessary dependencies.

Do not destroy existing user data.

Do not claim that Samsung Health or Android notifications work unless the integration has actually been implemented and tested.

Prioritize functional correctness, maintainability, accessibility, visual consistency and performance.

The final result must be a polished, premium, fully functional neumorphic Android nutrition and lifestyle tracking application.

**The expected result is an actual upgraded application that can be installed and used, not a design concept or demonstration.**