# MASTER PROMPT: COMPLETE PREMIUM UI/UX DESIGN & NEUMORPHIC FRONTEND FOR THE NUTRITION, FITNESS & LIFESTYLE APP

## 1. YOUR ROLE AND PRIMARY OBJECTIVE

Act as a world-class product designer, senior Android UI/UX architect, interaction designer, motion designer, and Kotlin Jetpack Compose developer.

Your task is to design and implement a complete, premium-quality frontend for my existing nutrition, fitness, hydration, and lifestyle tracking Android application.

This is not a request for a basic theme change or a dashboard redesign. I want a complete application-wide transformation covering:

- Every screen and module.
- Navigation and information architecture.
- Layouts and visual hierarchy.
- Icons and illustrations.
- Neumorphic surfaces and components.
- Animations and micro-interactions.
- Charts, graphs, sliders, and progress indicators.
- Forms, dialogs, bottom sheets, and menus.
- Settings and personalization.
- Empty states, loading states, and error states.
- Light mode, dark mode, and system theme.
- Responsive layouts for different Android screen sizes.

**Important:** Modify the existing application and its architecture. Do not create a separate prototype, a static mockup, or a new application disconnected from the existing database and functionality.

All UI elements must be connected to real application data and existing business logic. Every button, slider, switch, card, and navigation item must perform its intended function.

The finished application should look and feel like a premium commercial wellness product.

---

# 2. DESIGN DIRECTION: PREMIUM NEUMORPHISM

Use a sophisticated, modern neumorphic design language throughout the application.

The interface should feel:
- Premium and elegant.
- Minimal but information-rich.
- Soft, tactile, and dimensional.
- Calm, motivating, and health-focused.
- Modern without looking futuristic or overly decorative.
- Consistent across every screen.

Do not make the interface look like an old-fashioned flat dashboard or a collection of generic Material Design cards.

### 2.1 Neumorphic visual language

Use:
- Soft raised surfaces.
- Soft recessed surfaces.
- Subtle dual-direction shadows.
- Smooth rounded corners.
- Gentle tonal differences.
- Carefully controlled highlights.
- Layered components.
- Subtle depth between background, cards, controls, and interactive elements.

Raised components should appear gently elevated from the background.

Recessed components should appear gently pressed into the background.

Use neumorphism intelligently. Do not apply heavy shadows to everything. Maintain clear visual hierarchy and sufficient contrast.

Avoid:
- Excessively dark shadows.
- Overly bright gradients.
- Excessive glassmorphism.
- Unnecessary outlines.
- Too many colors.
- Randomly different corner radii.
- Excessive card nesting.
- Decorative elements that reduce readability.

### 2.2 Color system

Create a centralized design token system.

**Light theme**

- Background: `#E9EDF2`
- Primary surface: `#EDF1F5`
- Secondary surface: `#E4E9EF`
- Elevated surface: `#F3F6F9`
- Primary text: `#202833`
- Secondary text: `#748091`
- Primary accent: `#35A98A`
- Secondary accent: `#5599D5`
- Warm accent: `#E8A85A`
- Warning: `#E6A34A`
- Error: `#D96C72`
- Success: `#35A98A`

**Dark theme**

- Background: `#171B23`
- Primary surface: `#1D232D`
- Secondary surface: `#202733`
- Elevated surface: `#242C38`
- Primary text: `#F1F4F8`
- Secondary text: `#A0AAB8`
- Primary accent: `#55C9A5`
- Secondary accent: `#76AFE8`
- Warm accent: `#EAB66F`
- Warning: `#E9AE5C`
- Error: `#E47B82`
- Success: `#55C9A5`

Create separate light and dark shadow specifications. Do not simply invert the light theme shadows.

### 2.3 Consistent component styling

Define reusable design components with standardized dimensions:

- Small card radius: 16dp.
- Standard card radius: 22dp.
- Large feature card radius: 28dp.
- Button radius: 16–20dp.
- Bottom sheet radius: 28dp at the top.
- Standard spacing: 8dp, 12dp, 16dp, 20dp, 24dp, 32dp.
- Minimum touch target: 48dp.
- Consistent typography scale.
- Consistent icon sizing.
- Consistent elevation and shadow levels.

Build reusable Compose components instead of manually recreating cards and buttons on each screen.

---

# 3. APPLICATION INFORMATION ARCHITECTURE

Design the entire application around five primary navigation destinations.

Use a premium bottom navigation bar with five destinations:

1. Home
2. Nutrition
3. Activity
4. Progress
5. Profile

Use attractive custom vector icons with consistent stroke weight and proportions.

The selected navigation item should have:
- A subtle raised or recessed background.
- An accent-colored icon.
- A small animated selection indicator.
- A short label.
- A smooth transition when switching destinations.

The bottom navigation bar should be integrated naturally into the neumorphic design.

Do not overcrowd it with too many items.

Secondary modules should be accessible through relevant screens, contextual actions, and the Profile/More area.

Use Navigation Compose with proper navigation state preservation, deep links where appropriate, and back-stack handling.

---

# 4. HOME DASHBOARD — THE MOST IMPORTANT SCREEN

The home screen must immediately communicate the user's daily health status.

It should be visually impressive but not overwhelming.

Design it as a vertically scrollable dashboard with carefully arranged sections.

## 4.1 Header section

At the top, display:

- Greeting based on time of day.
- User's first name, if available.
- Current date and day.
- Small profile avatar.
- Notification icon with unread indicator.
- Optional daily motivational message.

Example:

"Good morning!"
"Let's make today a healthy one."

Use subtle entrance animation.

## 4.2 Daily calorie overview

Create a premium calorie progress card.

Display:

- Calories consumed.
- Daily calorie target.
- Calories remaining.
- Calories burned, if available.
- Optional net calories.

Use a large animated circular progress indicator.

The center should display the remaining calories or consumed calories, with a clear label.

Use a visually balanced layout:

Consumed | Remaining | Target

The progress ring should animate when food is logged or the daily target changes.

Prevent misleading progress when the user exceeds the target. Show over-target status clearly.

## 4.3 Macronutrient overview

Display three attractive macro cards:

- Protein.
- Carbohydrates.
- Fat.

Each card should include:
- Current intake.
- Daily target.
- Remaining amount.
- Percentage completed.
- Animated horizontal progress bar or circular indicator.
- Individual accent color.

Use consistent visual styling, not three unrelated designs.

Allow users to tap a macro card to open its detailed breakdown.

## 4.4 Micronutrient overview

Include a compact micronutrient section showing selected important nutrients, such as:

- Fiber.
- Sugar.
- Sodium.
- Calcium.
- Iron.
- Potassium.
- Vitamin C.
- Vitamin D.
- Vitamin B12.

Show progress against configured daily reference targets where available.

Use horizontal progress bars and clear values.

Do not imply that an untracked or unknown nutrient has zero intake.

Add a "View all nutrients" action that opens the full micronutrient report.

## 4.5 Hydration widget

Create a visually attractive hydration card.

Display:
- Daily water target: 2,500 ml by default.
- Current water intake.
- Remaining water.
- Percentage completed.
- Water progress illustration.
- Quick-add buttons: 100 ml, 150 ml, 250 ml, 500 ml.
- Custom amount action.
- View hydration history.

Use an animated water-fill progress indicator.

When the user logs water:
- Animate the water level.
- Update the total immediately.
- Show a small success animation.
- Persist the entry.
- Prevent accidental duplicate logging.

Provide access to hydration reminders and schedule settings.

## 4.6 Today's activity

Create an activity card displaying:

- Steps.
- Walking distance, when available.
- Active minutes.
- Calories burned, when available.
- Daily step target.
- Progress ring or circular indicator.

Provide a source label such as Health Connect, connected device, or manual entry.

Do not display fabricated activity data.

## 4.7 Today's meals

Show a meal timeline with four or five categories:

- Breakfast.
- Lunch.
- Dinner.
- Snacks.
- High tea.

Each meal section should display:
- Meal icon.
- Meal name.
- Calories consumed.
- Number of food items.
- Add food button.
- Expand/collapse control.

Show an attractive empty state when no food is logged.

Allow quick access to the food search screen.

## 4.8 Weight and body progress preview

Display:
- Latest weight.
- Previous measurement.
- Change over the selected period.
- Goal weight.
- Small trend chart.

Use a clear distinction between positive, negative, and neutral changes. Do not assume weight loss is always desirable.

## 4.9 Daily insights

Add a compact insights section that can show meaningful observations derived from actual data, for example:

- Protein intake is below today's target.
- Hydration is progressing well.
- You have not logged lunch yet.
- Your weekly activity is improving.

Never generate fake personalized insights.

---

# 5. NUTRITION MODULE

Create a dedicated Nutrition destination.

This should be a comprehensive area for food logging, calorie tracking, macros, micronutrients, recipes, and meal planning.

## 5.1 Nutrition overview

At the top display:
- Selected date.
- Daily calorie intake.
- Macro distribution.
- Micronutrient summary.
- Meal completion status.

Include a date selector with previous and next day controls.

## 5.2 Food diary

Create a premium food diary interface.

Organize entries into:
- Breakfast.
- Lunch.
- Dinner.
- Snacks.
- High tea.

Each meal should be an expandable section.

Each food entry should display:
- Food name.
- Serving size.
- Quantity.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Small food image or category icon where available.

Provide actions to:
- Edit.
- Duplicate.
- Delete.
- Change quantity.
- Move to another meal.

Use a bottom sheet for quick editing.

## 5.3 Add food screen

Create a dedicated food search and selection interface.

Include:
- Prominent search bar.
- Search history.
- Recently used foods.
- Favorites.
- Popular foods.
- Category filters.
- Regional Indian food categories.
- Custom food creation.

Include Indian household dishes such as:
- Chapati.
- Rotli.
- Bajra rotla.
- Jowar bhakri.
- Rumali roti.
- Thepla.
- Bhindi sabzi.
- Baingan bharta.
- Gujarati dal.
- Khichdi.
- Undhiyu.
- Poha.
- Idli.
- Dosa.
- Dal makhani.
- Rajma.
- Chole.
- Paneer dishes.
- Rice preparations.
- Regional snacks and sweets.

The food database should remain connected to the actual nutritional data.

Do not use decorative sample values as real nutrition information.

## 5.4 Food details screen

When a food is selected, show:

- Food name.
- Category.
- Food image or illustration.
- Serving size.
- Serving unit.
- Quantity selector.
- Calories.
- Protein.
- Carbohydrates.
- Total fat.
- Saturated fat, if known.
- Fiber.
- Sugar.
- Sodium.
- Available vitamins and minerals.
- Data source or nutritional-data provenance where appropriate.

Use an attractive nutritional facts layout.

Include a quantity slider or stepper.

For example, changing the quantity from one serving to two servings should update every nutrient value immediately.

Provide a meal selector and a prominent "Add to diary" button.

## 5.5 Custom food creation

Design a clean multi-section form for entering:

- Food name.
- Brand, optional.
- Serving size.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Fiber.
- Sugar.
- Sodium.
- Micronutrients.
- Food category.

Use proper numeric keyboards, validation, helper text, and unit selection.

## 5.6 Recipes

Create a Recipes module containing:

- Saved recipes.
- Favorite recipes.
- Recently prepared recipes.
- Search.
- Categories.
- Recipe creation.

Each recipe card should show:
- Recipe image.
- Name.
- Preparation time.
- Servings.
- Calories per serving.
- Macro summary.

Recipe detail screen:
- Ingredients.
- Ingredient quantities.
- Preparation instructions.
- Total nutrition.
- Per-serving nutrition.
- Serving adjustment.
- Add entire recipe to meal diary.

## 5.7 Meal planner

Create a weekly meal-planning interface.

Use a horizontal date selector and a clean weekly overview.

Allow users to:
- Plan breakfast, lunch, dinner, snacks, and high tea.
- Add saved recipes.
- Add foods.
- Copy meals between days.
- Create reusable meal templates.
- Review planned calories and macros.
- Compare planned and actual intake.

Include an attractive weekly calendar and meal cards.

---

# 6. ACTIVITY MODULE

Create a dedicated Activity destination.

## 6.1 Activity overview

Show:
- Steps today.
- Step goal.
- Distance.
- Active minutes.
- Calories burned, if available.
- Weekly activity summary.

Use large but restrained progress indicators.

## 6.2 Step tracking

Display:
- Current steps.
- Daily target.
- Progress percentage.
- Weekly step chart.
- Data source.
- Last synchronization time.

Support:
- Health Connect integration.
- Compatible device data through supported integrations.
- Manual entry.

Clearly distinguish manual entries from synchronized measurements.

## 6.3 Activity history

Create a chronological activity log.

Each entry should display:
- Activity type.
- Duration.
- Distance, if applicable.
- Calories, if available.
- Date and time.
- Data source.

## 6.4 Sedentary reminders

Design a dedicated sedentary reminder screen.

Include:
- Enable/disable switch.
- Reminder interval slider.
- Start time.
- End time.
- Quiet hours.
- Workday selection.
- Notification preview.

Example reminder:

"You've been sitting for a while. Time for a short movement break!"

Use a friendly illustration and subtle animation.

---

# 7. HYDRATION MODULE

Create a full hydration screen, not merely a small dashboard card.

## 7.1 Hydration dashboard

Display:
- Daily target.
- Current intake.
- Remaining amount.
- Percentage completed.
- Today's water log.
- Weekly hydration chart.

Use a large animated water container or droplet progress visualization.

## 7.2 Default hydration schedule

Implement the existing default 2,500 ml reminder schedule:

| Time | Amount |
|---|---:|
| 8:00 AM | 500 ml |
| 9:30 AM | 250 ml |
| 11:00 AM | 250 ml |
| 12:30 PM | 250 ml |
| 2:00 PM | 250 ml |
| 3:30 PM | 250 ml |
| 5:00 PM | 250 ml |
| 6:30 PM | 250 ml |
| 8:00 PM | 150 ml |
| 9:30 PM | 100 ml |

The interface must allow users to:
- Edit reminder times.
- Edit water quantities.
- Enable or disable individual reminders.
- Add custom reminders.
- Change daily target.
- Set quiet hours.
- Select active weekdays.
- Snooze reminders.
- Review completed and missed reminders.

Do not force users to drink a particular amount or follow this schedule. Treat it as an editable default.

## 7.3 Water logging interface

Create:
- Quick-add water buttons.
- Custom quantity input.
- Water container selector, if supported.
- Daily log timeline.
- Edit and delete actions.
- Undo action after logging.

Use smooth water-fill animations.

---

# 8. PROGRESS MODULE

This screen should make long-term improvements easy to understand.

## 8.1 Progress overview

Display:
- Current weight.
- Starting weight.
- Goal weight.
- Total change.
- BMI, if calculated and appropriate.
- Progress toward goal.
- Selected date range.

## 8.2 Weight tracking

Create a dedicated weight screen.

Features:
- Add measurement.
- Edit measurement.
- Delete measurement.
- Measurement date and time.
- Weight unit selection.
- Weekly trend.
- Monthly trend.
- Yearly trend.
- Goal-weight visualization.

Use a clean line chart with:
- Date labels.
- Interactive data points.
- Value tooltips.
- Smooth chart transitions.
- Proper handling of missing days.

## 8.3 Body measurements

Support optional tracking for:
- Waist.
- Chest.
- Hips.
- Neck.
- Arms.
- Thighs.

Use individual measurement history charts.

## 8.4 Nutrition analytics

Include:
- Average daily calories.
- Protein consistency.
- Carbohydrate and fat distribution.
- Fiber intake.
- Micronutrient trends.
- Meal consistency.

## 8.5 Activity analytics

Include:
- Daily steps.
- Weekly averages.
- Active minutes.
- Activity frequency.
- Step goal completion.

## 8.6 Hydration analytics

Include:
- Daily water consumption.
- Weekly average.
- Goal completion rate.
- Reminder completion rate.

## 8.7 Reports

Create a premium report screen with:
- Weekly report.
- Monthly report.
- Custom date range.
- Nutrition summary.
- Weight trend.
- Activity summary.
- Hydration summary.

Allow export or sharing where supported.

Do not display unsupported metrics or misleading conclusions.

---

# 9. BMR, TDEE AND GOAL CALCULATOR

Create a dedicated health calculations section accessible from Profile and Nutrition.

Display:
- BMR.
- TDEE.
- BMI, when appropriate.
- Daily calorie target.
- Protein target.
- Carbohydrate target.
- Fat target.

Provide a clear explanation of each calculation.

Allow users to adjust:
- Activity level.
- Goal type.
- Goal pace.
- Dietary preferences.
- Macro distribution.

Use sliders for configurable values, with visible numeric values.

When settings change, recalculate targets using the existing calculation engine.

Never silently change the user's goals.

---

# 10. PROFILE AND SETTINGS

Design a complete premium Profile destination.

## 10.1 Profile overview

Show:
- Profile image or avatar.
- Name.
- Age.
- Height.
- Weight.
- Goal.
- Activity level.
- Dietary preference.

Provide a prominent Edit Profile action.

## 10.2 Personal information

Include:
- Name.
- Date of birth.
- Sex, where required by the selected calculation method.
- Height.
- Weight.
- Units.
- Activity level.

Explain why information is requested and allow users to edit it.

## 10.3 Goals and preferences

Include:
- Weight goal.
- Calorie goal.
- Macro targets.
- Step target.
- Hydration target.
- Dietary preferences.
- Allergies and exclusions.

## 10.4 Appearance settings

Provide:
- Light mode.
- Dark mode.
- Follow system.

Show attractive live previews of the selected appearance.

Persist the preference and update the entire app immediately.

## 10.5 Notification settings

Separate notification categories:

- Hydration reminders.
- Meal reminders.
- Activity reminders.
- Sedentary reminders.
- Daily summaries.
- Progress notifications.

Each category should have:
- Enable/disable switch.
- Schedule.
- Frequency.
- Quiet hours.
- Notification preview.

## 10.6 Health Connect settings

Display:
- Connection status.
- Available permissions.
- Data types being read.
- Last synchronization time.
- Permission management action.
- Disconnect option.

Do not imply that data is connected if permissions are not granted.

## 10.7 Data and privacy

Include:
- Export personal data.
- Backup options, if implemented.
- Restore options, if implemented.
- Delete individual records.
- Clear app data, with confirmation.
- Privacy policy.
- Data source information.

Never make destructive actions easy to trigger accidentally.

## 10.8 About and support

Include:
- App version.
- About the application.
- Help and FAQ.
- Contact/support.
- Privacy policy.
- Terms and conditions.

---

# 11. ICONOGRAPHY AND ILLUSTRATIONS

Use a cohesive icon system throughout the application.

Prefer:
- Material Symbols or Material Icons.
- Carefully selected Lucide-style vector icons where compatible.
- Custom vector illustrations for important health modules.

Use consistent:
- Stroke thickness.
- Icon proportions.
- Corner treatment.
- Visual weight.
- Selected/unselected states.

Create clear icon representations for:

- Home.
- Nutrition.
- Calories.
- Protein.
- Carbohydrates.
- Fat.
- Vitamins.
- Minerals.
- Water.
- Steps.
- Walking.
- Activity.
- Weight.
- Progress.
- Breakfast.
- Lunch.
- Dinner.
- Snacks.
- High tea.
- Recipes.
- Meal planner.
- Goals.
- Notifications.
- Settings.
- Profile.
- Health Connect.

Do not mix unrelated icon styles.

Use accent-colored icons selectively.

Use custom illustrations only where they improve understanding, such as empty food diaries, hydration, achievements, and onboarding.

Do not use random emoji as the main icon system.

---

# 12. ANIMATIONS AND MICRO-INTERACTIONS

Animations should feel refined and purposeful.

They must improve feedback and usability rather than slow down the application.

## 12.1 Navigation animations

- Smooth screen transitions.
- Subtle fade and slide effects.
- Animated bottom navigation selection.
- Preserve scroll position when switching tabs where appropriate.

## 12.2 Progress animations

Animate:
- Calorie progress ring.
- Macro progress bars.
- Water level.
- Step progress.
- Goal completion.
- Weight chart transitions.

Avoid restarting animations unnecessarily during recomposition.

## 12.3 Button interactions

Implement:
- Subtle press-in effect.
- Gentle scale feedback.
- Smooth release.
- Selected-state transition.
- Loading state for asynchronous operations.

Buttons must not feel unresponsive.

## 12.4 Card interactions

Use subtle:
- Press feedback.
- Elevation changes.
- Expand/collapse animations.
- Content transitions.

## 12.5 Success feedback

After adding a meal, water entry, weight measurement, or activity:

- Show a small success animation.
- Update the relevant totals.
- Provide a brief confirmation message.
- Offer undo where appropriate.

Avoid excessive confetti or distracting animations.

## 12.6 Loading animations

Create polished loading states for:
- Food searches.
- Nutrition calculations.
- Health Connect synchronization.
- Reports.
- Database operations.

Use skeleton placeholders where appropriate.

## 12.7 Accessibility

Respect Android animation and reduced-motion preferences.

Do not rely only on animation, color, or visual effects to communicate status.

---

# 13. SLIDERS, INPUTS AND INTERACTIVE CONTROLS

Every interactive control should be visually consistent.

### Sliders

Use neumorphic sliders for:
- Food serving quantity.
- Water amount.
- Calorie goals.
- Macro distribution.
- Activity level, where appropriate.
- Reminder intervals.

Display the current numeric value clearly.

Use sensible minimums, maximums, and increments.

Ensure sliders are accessible and can also be controlled through numeric input.

### Steppers

Use plus/minus controls for:
- Food servings.
- Water amounts.
- Recipe servings.
- Measurement quantities.

### Switches

Use premium neumorphic switches for:
- Notifications.
- Theme preferences.
- Reminder categories.
- Feature preferences.

### Date selectors

Use:
- Horizontal date strips.
- Previous/next day controls.
- Calendar picker.
- Selected-date highlight.

### Forms

Use:
- Clear labels.
- Helper text.
- Validation messages.
- Correct numeric keyboards.
- Appropriate unit selectors.
- Clear Save and Cancel actions.

### Bottom sheets

Use bottom sheets for:
- Quick-add food.
- Quick-add water.
- Quantity editing.
- Meal selection.
- Date selection.
- Confirmation actions.

Avoid opening a separate screen for every small operation.

---

# 14. ONBOARDING EXPERIENCE

Create a polished onboarding flow.

The onboarding should introduce the app without overwhelming users.

Suggested sequence:

1. Welcome screen.
2. Personal information.
3. Height and weight.
4. Activity level.
5. Health and fitness goal.
6. Dietary preferences.
7. Allergies and exclusions.
8. Initial calorie and macro calculation.
9. Hydration target.
10. Notification preferences.
11. Health Connect permissions, with clear explanation.
12. Personalized dashboard.

Use progress indicators and smooth transitions.

Allow users to skip optional steps.

Do not request permissions before explaining why they are needed.

Do not fabricate personalized recommendations.

---

# 15. EMPTY STATES, ERROR STATES AND EDGE CASES

Design every module for all possible states.

Examples:

**Empty food diary**

Illustration plus:
"Your meals will appear here."
"Start by adding your first meal."

**No weight measurements**

"Start tracking your progress."
"Add your first measurement."

**Health Connect not connected**

"Connect your health data."
Explain the benefits and provide a clear connection action.

**No internet connection**

Show an offline indicator and continue supporting available offline functionality.

**Loading**

Use skeleton cards and progress indicators.

**Error**

Use clear, human-readable messages with retry actions.

**Permission denied**

Explain what permission is missing and provide a settings shortcut when appropriate.

Never leave users on blank screens.

---

# 16. RESPONSIVE DESIGN

Optimize for:
- Compact Android phones.
- Standard Android phones.
- Large-screen phones.
- Tablets, where supported.

Use adaptive layouts.

Do not hardcode screen widths or heights.

For larger screens:
- Use wider content containers.
- Use two-column layouts where appropriate.
- Keep navigation accessible.
- Prevent excessive stretching of cards.

Ensure layouts work with:
- Different font sizes.
- Display scaling.
- Keyboard visibility.
- System bars.
- Edge-to-edge layouts.
- Portrait and supported landscape configurations.

---

# 17. TECHNICAL IMPLEMENTATION REQUIREMENTS

Use the existing technology stack and project architecture.

Preferred implementation:
- Kotlin.
- Jetpack Compose.
- Material 3 foundations where useful.
- Navigation Compose.
- Existing ViewModels and repositories.
- Existing Room database.
- Existing DataStore settings.
- Existing WorkManager notification scheduling.
- Existing Health Connect integration.
- Kotlin Coroutines and Flow.

### Architecture rules

1. Do not duplicate existing business logic.
2. Do not create a second database.
3. Do not introduce a second source of truth for health data.
4. Do not use hardcoded dashboard values.
5. Connect all UI to existing repositories and ViewModels.
6. Keep UI state lifecycle-aware.
7. Use immutable UI state models.
8. Handle asynchronous operations safely.
9. Preserve user data.
10. Avoid unnecessary dependencies.

### Component architecture

Build reusable components such as:

- NeumorphicCard.
- RaisedCard.
- PressedCard.
- NeumorphicButton.
- NeumorphicIconButton.
- NeumorphicSwitch.
- NeumorphicSlider.
- NeumorphicProgressBar.
- NeumorphicProgressRing.
- NutritionMacroCard.
- CalorieOverviewCard.
- HydrationProgressCard.
- ActivityProgressCard.
- WeightTrendCard.
- SectionHeader.
- EmptyState.
- ErrorState.
- LoadingSkeleton.
- PremiumBottomNavigation.
- NeumorphicBottomSheet.

Use centralized theme files for:
- Colors.
- Typography.
- Shapes.
- Spacing.
- Elevation.
- Shadows.
- Animation specifications.

---

# 18. PERFORMANCE AND QUALITY REQUIREMENTS

The interface must remain smooth on mid-range Android devices, including Samsung phones.

Requirements:

- Avoid unnecessary recompositions.
- Use stable state models.
- Use lazy lists for long food databases and diaries.
- Load images efficiently.
- Avoid expensive shadow rendering on large scrolling lists.
- Keep animations lightweight.
- Avoid blocking the main thread.
- Preserve state across configuration changes.
- Handle process recreation where appropriate.
- Avoid memory leaks.
- Ensure database updates appear correctly in the UI.
- Prevent duplicated event handling.

Do not sacrifice performance for decorative effects.

---

# 19. FINAL IMPLEMENTATION AND TESTING

Do not stop after designing the dashboard.

Implement the entire frontend and connect every module.

Before declaring completion, verify:

- All five primary navigation destinations.
- All secondary screens.
- All settings screens.
- Light theme.
- Dark theme.
- Theme persistence.
- All buttons and controls.
- All forms and validation.
- All sliders and switches.
- All charts and progress indicators.
- Food diary integration.
- Recipe and meal planner integration.
- Hydration logging and reminders.
- Activity and Health Connect states.
- Weight and measurement tracking.
- Notification settings.
- Navigation and back-stack behavior.
- Empty, loading, error, and permission states.
- Responsive layouts.
- Accessibility and touch targets.

Run:
- Gradle clean.
- Debug build.
- Unit tests.
- UI tests where available.
- Lint checks.
- APK generation.

Fix all errors introduced by the redesign.

Do not claim that something works unless it has actually been implemented and tested.

---

# 20. EXPECTED FINAL DELIVERABLES

Provide:

1. Fully redesigned Android application frontend.
2. Complete light and dark neumorphic themes.
3. All five primary navigation destinations.
4. All nutrition, hydration, activity, and progress screens.
5. Complete profile and settings experience.
6. Onboarding redesign.
7. Reusable UI component library.
8. Custom icon system.
9. Animations and micro-interactions.
10. Responsive layouts.
11. Connected and functional charts.
12. Updated navigation implementation.
13. Updated tests.
14. Screenshots of all major screens in light and dark modes.
15. A list of modified and newly created files.
16. A concise implementation report.
17. A working debug APK.
18. A complete ZIP of the updated Android Studio project.

## FINAL DESIGN INSTRUCTION

Think like a premium product design team building a serious nutrition and wellness application, not like someone decorating a generic Android app.

The interface must be visually cohesive from onboarding to the deepest settings screen.

Every screen should feel like it belongs to the same product.

Use neumorphism with restraint, strong typography, excellent spacing, intuitive navigation, meaningful visualizations, attractive icons, polished animations, and clear information hierarchy.

The dashboard should create an excellent first impression, but the food diary, food database, recipe screens, hydration module, activity module, analytics, and settings must receive the same level of design attention.

**Most importantly: build the actual frontend inside the existing application. Do not return only a design proposal, screenshots, or a prototype.**