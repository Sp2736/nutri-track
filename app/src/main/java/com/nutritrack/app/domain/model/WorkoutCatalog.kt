package com.nutritrack.app.domain.model

enum class WorkoutEnvironment(val label: String) {
    GYM("Gym"),
    HOME("Home (No Weights)")
}

enum class WorkoutFocus(val label: String) {
    FAT_LOSS_CORE("Fat Loss & Core"),
    CARDIO("Cardio"),
    MUSCLE_PPL("Gym Muscle Split (PPL)")
}

data class ExercisePrescription(
    val name: String,
    val targetMuscle: String,
    val prescription: String,
    val coachingCue: String
)

data class WorkoutRoutine(
    val id: String,
    val title: String,
    val environment: WorkoutEnvironment,
    val focus: WorkoutFocus,
    val durationMinutes: Int,
    val metValue: Float,
    val categoryForLog: String,
    val coachSummary: String,
    val exercises: List<ExercisePrescription>
)

/**
 * Coach-designed Gym & Home workout library.
 * - Muscle-building hypertrophy PPL split is strictly Gym-only as requested.
 * - Home plans require zero weights/equipment and focus on Cardio + Fat Loss & Core Conditioning.
 */
object WorkoutCatalog {

    val routines: List<WorkoutRoutine> = listOf(
        // --- GYM: PPL MUSCLE SPLIT ---
        WorkoutRoutine(
            id = "gym_push",
            title = "Gym Push (Chest, Shoulders, Triceps)",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.MUSCLE_PPL,
            durationMinutes = 55,
            metValue = 5.5f,
            categoryForLog = "Weight Training",
            coachSummary = "Progressive overload hypertrophy session. Rest 90–120s on compounds, 60s on isolations.",
            exercises = listOf(
                ExercisePrescription("Flat Dumbbell Bench Press", "Chest", "4 x 8–10 (Heavy)", "Control 2s eccentric, drive feet into floor."),
                ExercisePrescription("Dumbbell Shoulder Press", "Shoulders", "3 x 10–12", "Keep ribs down; avoid arching lower back."),
                ExercisePrescription("Incline Dumbbell Press / Chest Fly", "Upper Chest", "3 x 10–12", "30-degree bench angle for upper pec stretch."),
                ExercisePrescription("Lateral Raises (DB or Cable)", "Side Delts", "3 x 12–15", "Lead with elbows, slight forward torso lean."),
                ExercisePrescription("Cable Triceps Pushdown", "Triceps", "3 x 12–15", "Lock elbows at sides, full extension."),
                ExercisePrescription("Overhead Triceps Extension", "Triceps Long Head", "3 x 10–15", "Deep stretch behind head before pressing up.")
            )
        ),
        WorkoutRoutine(
            id = "gym_pull",
            title = "Gym Pull (Back, Biceps, Rear Delts)",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.MUSCLE_PPL,
            durationMinutes = 55,
            metValue = 5.5f,
            categoryForLog = "Weight Training",
            coachSummary = "Posterior chain & upper-back width/thickness focus. Pair with 20 min incline walk post-session.",
            exercises = listOf(
                ExercisePrescription("Deadlift or Heavy Dumbbell RDL", "Back / Hamstrings", "3 x 8 (Heavy)", "Brace core, hinge at hips, bar/DBs close to shins."),
                ExercisePrescription("Lat Pulldown", "Lats", "4 x 8–12", "Pull elbows down toward pockets; avoid swinging."),
                ExercisePrescription("Seated Cable Row / T-Bar Row", "Mid-Back", "4 x 8–12", "Pause 1s with shoulder blades squeezed together."),
                ExercisePrescription("Face Pulls or Rear Delt Fly", "Rear Delts", "3 x 12–15", "External rotation at top for shoulder health."),
                ExercisePrescription("Dumbbell Bicep Curls", "Biceps", "3 x 10–12", "No momentum; control the lowering phase."),
                ExercisePrescription("Hammer Curls", "Brachialis / Forearms", "3 x 10–12", "Neutral grip, steady wrists.")
            )
        ),
        WorkoutRoutine(
            id = "gym_legs",
            title = "Gym Legs & Core (Quads, Glutes, Abs)",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.MUSCLE_PPL,
            durationMinutes = 60,
            metValue = 6.0f,
            categoryForLog = "Weight Training",
            coachSummary = "High-output lower-body & core day that drives strong caloric burn while preserving lean mass.",
            exercises = listOf(
                ExercisePrescription("Weighted Squat (Barbell or Goblet)", "Quads / Glutes", "4 x 8 (Heavy)", "Knees track toes, hit parallel depth cleanly."),
                ExercisePrescription("Leg Press", "Quads / Glutes", "4 x 10", "Keep lower back pressed against the pad."),
                ExercisePrescription("Leg Curl Machine", "Hamstrings", "3 x 10–12", "Full knee flexion, slow 2s return."),
                ExercisePrescription("Walking Lunges / Bulgarian Split Squat", "Quads / Glutes", "3 x 10–12 / leg", "Tall torso, push through front heel."),
                ExercisePrescription("Standing Calf Raises", "Calves", "3 x 15–20", "Pause at bottom stretch and top contraction."),
                ExercisePrescription("Hanging Leg Raises / Cable Crunches", "Core", "3 x 15–20", "Curl pelvis upward rather than swinging legs.")
            )
        ),

        // --- GYM: CARDIO ---
        WorkoutRoutine(
            id = "gym_cardio_incline",
            title = "Gym Zone-2 Incline Treadmill Walk",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.CARDIO,
            durationMinutes = 30,
            metValue = 6.5f,
            categoryForLog = "Walking",
            coachSummary = "Low-impact, joint-friendly fat-loss staple. Keeps heart rate in fat-oxidation zone without fatiguing recovery.",
            exercises = listOf(
                ExercisePrescription("Warm-up Flat Walk", "Cardiovascular", "5 min @ 4.5 km/h (0–2% incline)", "Set steady nasal-breathing rhythm."),
                ExercisePrescription("Steep Incline Brisk Walk", "Posterior Chain / Cardio", "20 min @ 10–12% incline, 4.5–5.0 km/h", "Avoid holding handrails; drive arms naturally."),
                ExercisePrescription("Cool-down Walk", "Recovery", "5 min @ 3.5 km/h (0% incline)", "Gradually bring heart rate down.")
            )
        ),
        WorkoutRoutine(
            id = "gym_cardio_erg",
            title = "Gym Rowing & Bike Intervals",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.CARDIO,
            durationMinutes = 25,
            metValue = 8.0f,
            categoryForLog = "Cycling",
            coachSummary = "Time-efficient cardiovascular conditioning combining full-body rowing with stationary bike intervals.",
            exercises = listOf(
                ExercisePrescription("Rowing Machine Steady Pace", "Full Body / Cardio", "10 min moderate stroke rate (22–24 spm)", "Drive with legs first, then lean and pull."),
                ExercisePrescription("Stationary Bike Intervals", "Legs / Cardio", "10 rounds: 30s fast / 30s easy", "Keep cadence smooth without bouncing."),
                ExercisePrescription("Easy Spin Cool-Down", "Recovery", "5 min low resistance", "Flush legs and normalize breathing.")
            )
        ),

        // --- GYM: FAT LOSS & TUMMY/CORE ---
        WorkoutRoutine(
            id = "gym_fatloss_core",
            title = "Gym Fat-Loss Metabolic & Core Circuit",
            environment = WorkoutEnvironment.GYM,
            focus = WorkoutFocus.FAT_LOSS_CORE,
            durationMinutes = 35,
            metValue = 7.2f,
            categoryForLog = "Gym Workout",
            coachSummary = "High-output conditioning + weighted core work. Combined with a calorie deficit, this accelerates overall and midsection fat loss.",
            exercises = listOf(
                ExercisePrescription("Kettlebell Swings", "Posterior Chain / Conditioning", "4 x 15–20", "Explosive hip snap; arms only guide the bell."),
                ExercisePrescription("Battle Rope Alternating Waves", "Shoulders / Cardio", "4 x 30s on / 30s rest", "Athletic half-squat stance, braced abs."),
                ExercisePrescription("Cable Woodchoppers", "Obliques / Core", "3 x 12 / side", "Rotate through torso with ribs stacked over pelvis."),
                ExercisePrescription("Hanging Knee / Leg Raises", "Lower Abs", "3 x 12–15", "Zero momentum; tuck pelvis at the top."),
                ExercisePrescription("Farmer's Carry (Heavy DBs)", "Core / Grip / Traps", "3 x 40 meters", "Tall posture, anti-tilt core bracing.")
            )
        ),

        // --- HOME: CARDIO (ZERO WEIGHTS) ---
        WorkoutRoutine(
            id = "home_cardio_liss",
            title = "Home Brisk Cardio & Step Booster",
            environment = WorkoutEnvironment.HOME,
            focus = WorkoutFocus.CARDIO,
            durationMinutes = 30,
            metValue = 4.8f,
            categoryForLog = "Walking",
            coachSummary = "Zero-equipment indoor cardio routine to boost daily NEAT and step count cleanly from home.",
            exercises = listOf(
                ExercisePrescription("Brisk Marching / Spot Walk", "Cardio", "8 min steady pace", "Pump arms actively and lift knees comfortably."),
                ExercisePrescription("Step-Touch + Arm Swings", "Cardio / Coordination", "6 min continuous", "Stay light on balls of feet."),
                ExercisePrescription("Shadow Boxing (Jab-Cross)", "Upper Body / Cardio", "3 x 2 min (30s rest)", "Rotate hips and keep guard up."),
                ExercisePrescription("Indoor Stair Climb / Fast March", "Legs / Cardio", "6 min steady", "Use stairs if available, otherwise brisk high-march."),
                ExercisePrescription("Slow Walk & Deep Breathing", "Recovery", "4 min", "Lower heart rate smoothly.")
            )
        ),
        WorkoutRoutine(
            id = "home_cardio_hiit",
            title = "Home No-Equipment Cardio Burn",
            environment = WorkoutEnvironment.HOME,
            focus = WorkoutFocus.CARDIO,
            durationMinutes = 22,
            metValue = 7.5f,
            categoryForLog = "Other",
            coachSummary = "40s work / 20s rest x 3–4 rounds. High calorie burn with zero gear; step-back options keep it joint-friendly.",
            exercises = listOf(
                ExercisePrescription("Jumping Jacks (or Step Jacks)", "Full Body Cardio", "4 x 40s", "Soft knee landings; step side-to-side if low-impact needed."),
                ExercisePrescription("High Knees (or Fast March)", "Cardio / Hip Flexors", "4 x 40s", "Drive knees to hip height, tall chest."),
                ExercisePrescription("Step-Back Burpees (No Push-up)", "Full Body", "4 x 40s", "Step back to plank, step forward, stand tall."),
                ExercisePrescription("Skater Hops / Lateral Steps", "Glutes / Cardio", "4 x 40s", "Control each landing before pushing off.")
            )
        ),

        // --- HOME: FAT LOSS & TUMMY/CORE (ZERO WEIGHTS) ---
        WorkoutRoutine(
            id = "home_fatloss_core",
            title = "Home Fat-Loss & Tummy/Core Conditioning",
            environment = WorkoutEnvironment.HOME,
            focus = WorkoutFocus.FAT_LOSS_CORE,
            durationMinutes = 25,
            metValue = 6.2f,
            categoryForLog = "Stretching",
            coachSummary = "Pairs full-body bodyweight calorie burn with deep core stabilization. (Coach note: fat loss happens body-wide via calorie deficit; these tighten and strengthen your midsection.)",
            exercises = listOf(
                ExercisePrescription("Bodyweight Squat-to-Reach", "Full Body / Burn", "3 x 15", "Sit hips back, reach overhead at top to elevate heart rate."),
                ExercisePrescription("Mountain Climbers", "Core / Fat Loss", "3 x 35s", "Hands under shoulders, drive knees briskly without hips bouncing."),
                ExercisePrescription("Forearm Plank", "Deep Transverse Abs", "3 x 35–45s", "Squeeze glutes and pull belly button toward spine."),
                ExercisePrescription("Side Plank (Left & Right)", "Obliques", "3 x 25s / side", "Keep hips stacked; drop bottom knee for regression."),
                ExercisePrescription("Bicycle Crunches (Controlled)", "Abs / Obliques", "3 x 16 / side", "Slow 2-second rotation; shoulder to opposite knee."),
                ExercisePrescription("Dead Bug", "Lower Abs / Spine Stability", "3 x 12 / side", "Press lower back flat into the floor throughout."),
                ExercisePrescription("Reverse Crunches & Glute Bridges", "Lower Abs / Glutes", "3 x 15 each", "Lift hips slightly off floor with core, not momentum.")
            )
        )
    )
}
