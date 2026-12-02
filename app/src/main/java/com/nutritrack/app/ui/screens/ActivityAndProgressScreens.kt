package com.nutritrack.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutritrack.app.data.local.BodyMeasurementEntity
import com.nutritrack.app.domain.model.NutritionCalculator
import com.nutritrack.app.domain.model.WorkoutCatalog
import com.nutritrack.app.domain.model.WorkoutEnvironment
import com.nutritrack.app.domain.model.WorkoutFocus
import com.nutritrack.app.health.HealthConnectStatus
import com.nutritrack.app.ui.components.*
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel
import kotlin.math.roundToInt

@Composable
fun ActivityHubScreen(
    vm: NutriTrackViewModel,
    onRequestHealthPermissions: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Steps & Sync") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Coach Plans") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Workouts") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Health Connect") })
        }
        when (tab) {
            0 -> StepTrackerScreen(vm)
            1 -> CoachWorkoutPlansScreen(vm)
            2 -> WorkoutLoggerScreen(vm)
            else -> HealthConnectScreen(vm, onRequestHealthPermissions)
        }
    }
}

@Composable
fun CoachWorkoutPlansScreen(vm: NutriTrackViewModel) {
    val profile by vm.profile.collectAsState()
    var env by remember { mutableStateOf(WorkoutEnvironment.GYM) }
    var focus by remember { mutableStateOf<WorkoutFocus?>(null) }

    val availableFocuses = if (env == WorkoutEnvironment.GYM) {
        listOf(WorkoutFocus.MUSCLE_PPL, WorkoutFocus.CARDIO, WorkoutFocus.FAT_LOSS_CORE)
    } else {
        // Muscle-builder split is strictly Gym-only; Home focuses on Cardio + Fat Loss & Core (no weights)
        listOf(WorkoutFocus.CARDIO, WorkoutFocus.FAT_LOSS_CORE)
    }
    LaunchedEffect(env) {
        if (focus !in availableFocuses) focus = null
    }

    val shown = WorkoutCatalog.routines.filter {
        it.environment == env && (focus == null || it.focus == focus)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Gym & Home Workout Plans", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                if (env == WorkoutEnvironment.GYM) {
                    "Gym mode includes the Push-Pull-Legs muscle split, Cardio, and Fat-Loss & Core conditioning."
                } else {
                    "Home mode requires zero weights or equipment — focused on Cardio and Fat-Loss & Tummy/Core conditioning."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkoutEnvironment.entries.forEach { e ->
                    FilterChip(selected = env == e, onClick = { env = e }, label = { Text(e.label) })
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = focus == null, onClick = { focus = null }, label = { Text("All") })
                availableFocuses.forEach { f ->
                    FilterChip(selected = focus == f, onClick = { focus = f }, label = { Text(f.label) })
                }
            }
        }
        items(shown, key = { it.id }) { routine ->
            val estKcal = NutritionCalculator.estimateActivityCalories(
                weightKg = profile?.currentWeightKg ?: 70f,
                durationMinutes = routine.durationMinutes,
                metValue = routine.metValue
            )
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(routine.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${routine.focus.label} · ${routine.durationMinutes} min · ~$estKcal kcal (est.)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        FilledTonalButton(onClick = {
                            vm.addManualActivity(
                                category = routine.categoryForLog,
                                name = routine.title,
                                durationMin = routine.durationMinutes,
                                intensity = "Moderate",
                                calories = estKcal,
                                estimated = true
                            )
                        }) { Text("Log") }
                    }
                    Text(routine.coachSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(Modifier.padding(vertical = 2.dp))
                    routine.exercises.forEach { ex ->
                        Column(Modifier.padding(vertical = 2.dp)) {
                            Text("• ${ex.name} — ${ex.prescription}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("  ${ex.targetMuscle}: ${ex.coachingCue}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepTrackerScreen(vm: NutriTrackViewModel) {
    val profile by vm.profile.collectAsState()
    val todaySteps by vm.todaySteps.collectAsState()
    val weeklySteps by vm.weeklySteps.collectAsState()
    var showStepDialog by remember { mutableStateOf(false) }

    val steps = todaySteps?.steps ?: 0
    val goal = profile?.stepGoal ?: 8000
    val progress = if (goal > 0) (steps.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val distKm = (todaySteps?.distanceMeters ?: 0) / 1000f
    val weeklyAvg = if (weeklySteps.isEmpty()) 0 else (weeklySteps.sumOf { it.steps } / weeklySteps.size)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RingGauge(
                        progress = progress,
                        centerTitle = "$steps",
                        centerSubtitle = "/ $goal steps"
                    )
                    Text(
                        "${"%.2f".format(distKm)} km ${if (todaySteps?.isDistanceEstimated != false) "(estimated)" else "(Health Connect)"} · ${todaySteps?.activeMinutes ?: 0} active min",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.syncHealthConnect() }) { Text("Sync Steps") }
                        OutlinedButton(onClick = { showStepDialog = true }) { Text("Manual Entry") }
                    }
                }
            }
        }

        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Step Goal Presets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3000, 5000, 8000, 10000).forEach { preset ->
                            FilterChip(
                                selected = goal == preset,
                                onClick = { profile?.let { vm.saveProfile(it.copy(stepGoal = preset), recordHistory = false) } },
                                label = { Text("$preset") }
                            )
                        }
                    }
                    Text("7-Day Average: $weeklyAvg steps/day", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("7-Day Step History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    InteractiveBarChart(
                        points = weeklySteps.map { ChartPoint(it.date.takeLast(5), it.steps.toFloat()) },
                        unit = "steps",
                        emptyMessage = "Enter or sync steps to see your 7-day trend."
                    )
                }
            }
        }
    }

    if (showStepDialog) {
        var stepText by remember { mutableStateOf(steps.toString()) }
        AlertDialog(
            onDismissRequest = { showStepDialog = false },
            title = { Text("Enter Today's Steps") },
            text = { OutlinedTextField(stepText, { stepText = it }, label = { Text("Steps") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    stepText.toIntOrNull()?.let { vm.saveManualSteps(it) }
                    showStepDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showStepDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun WorkoutLoggerScreen(vm: NutriTrackViewModel) {
    val activities by vm.allActivities.collectAsState()
    val profile by vm.profile.collectAsState()
    val categories = listOf(
        "Walking" to 3.5f, "Running" to 8.5f, "Cycling" to 7.0f, "Swimming" to 7.5f,
        "Gym Workout" to 5.5f, "Weight Training" to 5.0f, "Yoga" to 3.0f, "Stretching" to 2.3f,
        "Sports" to 6.5f, "Hiking" to 6.0f, "Other" to 4.0f
    )
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.FitnessCenter, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Log Exercise / Activity")
            }
        }
        if (activities.isEmpty()) {
            item { EmptyChartCard("No workouts logged yet.") }
        } else {
            items(activities, key = { it.id }) { act ->
                ListItem(
                    headlineContent = { Text("${act.name} (${act.category})") },
                    supportingContent = {
                        val tag = if (act.fromHealthConnect) "Health Connect" else if (act.isEstimated) "Estimated" else "Measured"
                        Text("${act.date} · ${act.durationMinutes} min · ${act.intensity} · $tag")
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${act.caloriesBurned} kcal", fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { vm.deleteActivity(act) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }

    if (showAdd) {
        var selectedCat by remember { mutableStateOf(categories.first()) }
        var customName by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("30") }
        var intensity by remember { mutableStateOf("Moderate") }
        var kcalOverride by remember { mutableStateOf("") }
        val estKcal = NutritionCalculator.estimateActivityCalories(
            weightKg = profile?.currentWeightKg ?: 70f,
            durationMinutes = duration.toIntOrNull() ?: 0,
            metValue = selectedCat.second * when (intensity) { "Light" -> 0.8f; "Vigorous" -> 1.25f; else -> 1f }
        )

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Log Activity") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat.first) })
                        }
                    }
                    OutlinedTextField(customName, { customName = it }, label = { Text("Activity name (optional)") }, singleLine = true)
                    OutlinedTextField(duration, { duration = it }, label = { Text("Duration (minutes)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Light", "Moderate", "Vigorous").forEach { lvl ->
                            FilterChip(selected = intensity == lvl, onClick = { intensity = lvl }, label = { Text(lvl) })
                        }
                    }
                    OutlinedTextField(kcalOverride, { kcalOverride = it }, label = { Text("Calories burned (est: $estKcal)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val dur = duration.toIntOrNull()?.coerceAtLeast(1) ?: 30
                    val manualKcal = kcalOverride.toIntOrNull()
                    vm.addManualActivity(
                        category = selectedCat.first,
                        name = customName.ifBlank { selectedCat.first },
                        durationMin = dur,
                        intensity = intensity,
                        calories = manualKcal ?: estKcal,
                        estimated = manualKcal == null
                    )
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun HealthConnectScreen(
    vm: NutriTrackViewModel,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    val status by vm.healthConnectStatus.collectAsState()
    val granted by vm.grantedHealthPermissions.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Samsung Health & Health Connect", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Status: ${status.name.replace('_', ' ')}", color = MaterialTheme.colorScheme.primary)
                    Text(
                        "NutriTrack uses Android Health Connect to read daily steps, walking distance, active calories, and exercise sessions. Data stays on your device.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Granted permissions: ${granted.size} / ${vm.healthConnect.requiredPermissions.size}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (status == HealthConnectStatus.AVAILABLE) {
                            Button(onClick = onRequestPermissions) { Text("Grant Permissions") }
                            OutlinedButton(onClick = { vm.syncHealthConnect() }) { Text("Sync Now") }
                        } else if (status == HealthConnectStatus.UPDATE_REQUIRED) {
                            Button(onClick = {
                                runCatching { context.startActivity(vm.healthConnect.playStoreHealthConnectIntent()) }
                            }) { Text("Install / Update Health Connect") }
                        }
                    }
                    if (granted.isNotEmpty()) {
                        TextButton(onClick = { vm.revokeHealthConnect() }) { Text("Revoke Health Connect Access") }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Samsung Galaxy Setup Guide", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("1. Open Samsung Health → Settings → Health Connect.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Allow Samsung Health to write Steps and Exercise to Health Connect.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Tap 'Grant Permissions' above and select NutriTrack.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Manual step & workout entry always works offline if Health Connect is unavailable.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(vm.healthConnect.openHealthConnectSettingsIntent()) }
                    }) { Text("Open Health Connect Settings") }
                }
            }
        }
    }
}

@Composable
fun ProgressHubScreen(vm: NutriTrackViewModel, initialTab: Int = 0) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Weight") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Body") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Water") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Analytics") })
        }
        when (tab) {
            0 -> WeightTrackerScreen(vm)
            1 -> BodyMeasurementsScreen(vm)
            2 -> WaterTrackerScreen(vm)
            else -> ProgressAnalyticsScreen(vm)
        }
    }
}

@Composable
fun WeightTrackerScreen(vm: NutriTrackViewModel) {
    val profile by vm.profile.collectAsState()
    val weights by vm.weights.collectAsState()
    var weightInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var weeklyCheckIn by remember { mutableStateOf(true) }

    val startW = weights.firstOrNull()?.weightKg ?: profile?.currentWeightKg ?: 0f
    val currW = weights.lastOrNull()?.weightKg ?: profile?.currentWeightKg ?: 0f
    val targetW = profile?.targetWeightKg ?: currW
    val bmi = NutritionCalculator.calculateBmi(currW, profile?.heightCm ?: 0f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Weight Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Starting: ${"%.1f".format(startW)} kg · Current: ${"%.1f".format(currW)} kg · Target: ${"%.1f".format(targetW)} kg")
                    Text("Total change: ${"%+.1f".format(currW - startW)} kg · Remaining to target: ${"%.1f".format(kotlin.math.abs(currW - targetW))} kg")
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("BMI: ${"%.1f".format(bmi)} (${NutritionCalculator.bmiClassification(bmi)})", fontWeight = FontWeight.Medium)
                    Text(
                        "BMI is a simple height-to-weight screening estimate and does not distinguish muscle mass from body fat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(weightInput, { weightInput = it }, label = { Text("Weight (kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(noteInput, { noteInput = it }, label = { Text("Notes (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = weeklyCheckIn, onCheckedChange = { weeklyCheckIn = it })
                            Text("Weekly check-in")
                        }
                        Button(onClick = {
                            weightInput.toFloatOrNull()?.takeIf { it > 0f }?.let {
                                vm.addWeight(it, noteInput, weeklyCheckIn)
                                weightInput = ""
                                noteInput = ""
                            }
                        }) { Text("Save Weight") }
                    }
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Weight Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    InteractiveLineChart(
                        points = weights.map { ChartPoint(it.date.takeLast(5), it.weightKg) },
                        unit = "kg"
                    )
                }
            }
        }
        items(weights.reversed().take(15)) { w ->
            ListItem(
                headlineContent = { Text("${w.weightKg} kg" + if (w.isWeeklyCheckIn) " · Weekly Check-in" else "") },
                supportingContent = { Text(w.date + if (w.note.isNotBlank()) " — ${w.note}" else "") }
            )
        }
    }
}

@Composable
fun BodyMeasurementsScreen(vm: NutriTrackViewModel) {
    val list by vm.measurements.collectAsState()
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var hips by remember { mutableStateOf("") }
    var neck by remember { mutableStateOf("") }
    var arms by remember { mutableStateOf("") }
    var thighs by remember { mutableStateOf("") }
    var calves by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customVal by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Log Body Measurements (cm)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(waist, { waist = it }, label = { Text("Waist") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(chest, { chest = it }, label = { Text("Chest") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(hips, { hips = it }, label = { Text("Hips") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(neck, { neck = it }, label = { Text("Neck") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(arms, { arms = it }, label = { Text("Arms") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(thighs, { thighs = it }, label = { Text("Thighs") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(calves, { calves = it }, label = { Text("Calves") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(customName, { customName = it }, label = { Text("Custom field") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    if (customName.isNotBlank()) {
                        OutlinedTextField(customVal, { customVal = it }, label = { Text("$customName (cm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            vm.addMeasurement(
                                BodyMeasurementEntity(
                                    date = vm.today,
                                    waistCm = waist.toFloatOrNull(),
                                    chestCm = chest.toFloatOrNull(),
                                    hipsCm = hips.toFloatOrNull(),
                                    neckCm = neck.toFloatOrNull(),
                                    armsCm = arms.toFloatOrNull(),
                                    thighsCm = thighs.toFloatOrNull(),
                                    calvesCm = calves.toFloatOrNull(),
                                    customLabel = customName.trim(),
                                    customValueCm = customVal.toFloatOrNull()
                                )
                            )
                            waist = ""; chest = ""; hips = ""; neck = ""; arms = ""; thighs = ""; calves = ""; customName = ""; customVal = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Measurements") }
                }
            }
        }
        val waistPoints = list.reversed().mapNotNull { m -> m.waistCm?.let { ChartPoint(m.date.takeLast(5), it) } }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Waist Trend", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    InteractiveLineChart(points = waistPoints, unit = "cm", emptyMessage = "Log waist measurements twice to view trend.")
                }
            }
        }
        items(list) { m ->
            val parts = listOfNotNull(
                m.waistCm?.let { "Waist $it" },
                m.chestCm?.let { "Chest $it" },
                m.hipsCm?.let { "Hips $it" },
                m.armsCm?.let { "Arms $it" },
                m.customValueCm?.let { "${m.customLabel.ifBlank { "Custom" }} $it" }
            ).joinToString(" · ")
            ListItem(headlineContent = { Text(m.date) }, supportingContent = { Text(parts.ifBlank { "Recorded" }) })
        }
    }
}

@Composable
fun WaterTrackerScreen(vm: NutriTrackViewModel) {
    val neu = com.nutritrack.app.ui.theme.LocalNeumorphicColors.current
    val totalMl by vm.todayWaterTotal.collectAsState()
    val plainMl by vm.todayPlainWater.collectAsState()
    val entries by vm.todayWaterEntries.collectAsState()
    val weeklyWater by vm.weeklyWater.collectAsState()
    val targets by vm.targets.collectAsState()
    val slots by vm.hydrationSlots.collectAsState()
    val slotLogs by vm.todaySlotLogs.collectAsState()

    var customMl by remember { mutableStateOf("") }
    var beverage by remember { mutableStateOf("Plain Water") }
    var isPlain by remember { mutableStateOf(true) }
    var editingSlot by remember { mutableStateOf<com.nutritrack.app.data.local.HydrationSlotEntity?>(null) }
    var showAddSlot by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<com.nutritrack.app.data.local.WaterEntryEntity?>(null) }

    val completedSlotIds = remember(slotLogs) { slotLogs.filter { it.completed }.map { it.slotId }.toSet() }
    val enabledSlots = slots.filter { it.enabled }
    val completedCount = enabledSlots.count { it.id in completedSlotIds }
    val nextSlot = enabledSlots.firstOrNull { it.id !in completedSlotIds }
    val pct = if (targets.waterMl > 0) (totalMl.toFloat() / targets.waterMl).coerceIn(0f, 1f) else 0f
    val remainingMl = (targets.waterMl - totalMl).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Hydration Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        Text("${(pct * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.accentSecondary)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        RingGauge(
                            progress = pct,
                            centerTitle = "${"%.2f".format(totalMl / 1000f)} L",
                            centerSubtitle = "/ ${"%.2f".format(targets.waterMl / 1000f)} L",
                            size = 132.dp,
                            ringColor = neu.accentSecondary
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Consumed: $totalMl ml (${"%.2f".format(totalMl / 1000f)} L)", fontWeight = FontWeight.SemiBold, color = neu.primaryText)
                            Text("Remaining: $remainingMl ml (${"%.2f".format(remainingMl / 1000f)} L)", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                            Text("Plain water: $plainMl ml · Other: ${(totalMl - plainMl).coerceAtLeast(0)} ml", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                            Text("Reminders completed: $completedCount / ${enabledSlots.size}", style = MaterialTheme.typography.labelMedium, color = neu.accent)
                            nextSlot?.let {
                                Text(
                                    "Next: ${com.nutritrack.app.work.HydrationSchedule.formatTime(it.hour, it.minute)} (${it.amountMl} ml)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = neu.accentSecondary
                                )
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100, 200, 250, 500).forEach { ml ->
                            NeumorphicChip(selected = false, onClick = { vm.addWater(ml) }, label = "+$ml", modifier = Modifier.weight(1f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(customMl, { customMl = it }, label = { Text("Custom ml") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(beverage, { beverage = it; isPlain = it.equals("Plain Water", true) }, label = { Text("Beverage") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isPlain, onCheckedChange = { isPlain = it })
                            Text("Plain water", color = neu.primaryText)
                        }
                        NeumorphicButton(onClick = {
                            customMl.toIntOrNull()?.takeIf { it > 0 }?.let {
                                vm.addWater(it, beverage.ifBlank { "Water" }, isPlain)
                                customMl = ""
                            }
                        }) { Text("Add Fluid") }
                    }
                }
            }
        }
        item {
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            val scheduleTotal = enabledSlots.sumOf { it.amountMl }
                            Text("Daily Hydration Schedule ($scheduleTotal ml)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = neu.primaryText)
                            Text("Configurable habit template — customize times, quantities, or add reminders.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                        }
                        TextButton(onClick = { showAddSlot = true }) { Text("+ Add") }
                    }
                    var running = 0
                    slots.forEach { slot ->
                        if (slot.enabled) running += slot.amountMl
                        val isDone = slot.id in completedSlotIds
                        val timeStr = com.nutritrack.app.work.HydrationSchedule.formatTime(slot.hour, slot.minute)
                        NeumorphicInsetBox(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "$timeStr · ${slot.amountMl} ml" + if (slot.enabled) " → $running ml" else " (Paused)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDone) neu.success else neu.primaryText
                                    )
                                    Text(slot.anchorHabit, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
                                }
                                Switch(
                                    checked = slot.enabled,
                                    onCheckedChange = { vm.upsertHydrationSlot(slot.copy(enabled = it)) }
                                )
                                IconButton(onClick = { editingSlot = slot }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit slot")
                                }
                                TextButton(
                                    enabled = !isDone,
                                    onClick = { vm.logHydrationSlot(slot) }
                                ) {
                                    Text(if (isDone) "Done" else "Log")
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("7-Day Hydration", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = neu.primaryText)
                    InteractiveBarChart(
                        points = weeklyWater.map { ChartPoint(it.date.takeLast(5), it.totalMl.toFloat()) },
                        unit = "ml",
                        barColor = neu.accentSecondary
                    )
                }
            }
        }
        items(entries, key = { it.id }) { e ->
            NeumorphicCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${e.amountMl} ml — ${e.beverageName}", fontWeight = FontWeight.Medium, color = neu.primaryText)
                        Text("${if (e.isPlainWater) "Plain water" else "Other beverage"} · source: ${e.source}", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                    }
                    IconButton(onClick = { editingEntry = e }) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                    IconButton(onClick = { vm.deleteWater(e) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                }
            }
        }
    }

    editingSlot?.let { slot ->
        var hText by remember(slot) { mutableStateOf(slot.hour.toString()) }
        var mText by remember(slot) { mutableStateOf(slot.minute.toString()) }
        var mlText by remember(slot) { mutableStateOf(slot.amountMl.toString()) }
        var habitText by remember(slot) { mutableStateOf(slot.anchorHabit) }
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            title = { Text("Edit Hydration Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(hText, { hText = it }, label = { Text("Hour (0-23)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(mText, { mText = it }, label = { Text("Min (0-59)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(mlText, { mlText = it }, label = { Text("Amount (ml)") }, singleLine = true)
                    OutlinedTextField(habitText, { habitText = it }, label = { Text("Habit / Label") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.upsertHydrationSlot(
                        slot.copy(
                            hour = hText.toIntOrNull()?.coerceIn(0, 23) ?: slot.hour,
                            minute = mText.toIntOrNull()?.coerceIn(0, 59) ?: slot.minute,
                            amountMl = mlText.toIntOrNull()?.coerceIn(25, 2000) ?: slot.amountMl,
                            anchorHabit = habitText.ifBlank { slot.anchorHabit }
                        )
                    )
                    editingSlot = null
                }) { Text("Save") }
            },
            dismissButton = {
                Row {
                    if (!slot.isDefault) {
                        TextButton(onClick = { vm.deleteHydrationSlot(slot); editingSlot = null }) { Text("Delete") }
                    }
                    TextButton(onClick = { editingSlot = null }) { Text("Cancel") }
                }
            }
        )
    }

    if (showAddSlot) {
        var hText by remember { mutableStateOf("16") }
        var mText by remember { mutableStateOf("0") }
        var mlText by remember { mutableStateOf("250") }
        var habitText by remember { mutableStateOf("Custom hydration reminder") }
        AlertDialog(
            onDismissRequest = { showAddSlot = false },
            title = { Text("Add Hydration Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(hText, { hText = it }, label = { Text("Hour (0-23)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(mText, { mText = it }, label = { Text("Min (0-59)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(mlText, { mlText = it }, label = { Text("Amount (ml)") }, singleLine = true)
                    OutlinedTextField(habitText, { habitText = it }, label = { Text("Habit / Label") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.upsertHydrationSlot(
                        com.nutritrack.app.data.local.HydrationSlotEntity(
                            hour = hText.toIntOrNull()?.coerceIn(0, 23) ?: 16,
                            minute = mText.toIntOrNull()?.coerceIn(0, 59) ?: 0,
                            amountMl = mlText.toIntOrNull()?.coerceIn(25, 2000) ?: 250,
                            anchorHabit = habitText.ifBlank { "Custom hydration" },
                            enabled = true,
                            isDefault = false,
                            sortOrder = slots.size
                        )
                    )
                    showAddSlot = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddSlot = false }) { Text("Cancel") } }
        )
    }

    editingEntry?.let { entry ->
        var mlText by remember(entry) { mutableStateOf(entry.amountMl.toString()) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("Edit Water Entry") },
            text = { OutlinedTextField(mlText, { mlText = it }, label = { Text("Amount (ml)") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    mlText.toIntOrNull()?.takeIf { it > 0 }?.let { vm.updateWater(entry.copy(amountMl = it)) }
                    editingEntry = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ProgressAnalyticsScreen(vm: NutriTrackViewModel) {
    val summaries by vm.monthlySummaries.collectAsState()
    val weights by vm.weights.collectAsState()
    val weeklySteps by vm.weeklySteps.collectAsState()
    val weeklyWater by vm.weeklyWater.collectAsState()
    val targets by vm.targets.collectAsState()

    val avgKcal = if (summaries.isEmpty()) 0 else summaries.sumOf { it.totalCalories } / summaries.size
    val avgProtein = if (summaries.isEmpty()) 0 else (summaries.sumOf { it.totalProtein.toDouble() } / summaries.size).roundToInt()
    val avgSteps = if (weeklySteps.isEmpty()) 0 else weeklySteps.sumOf { it.steps } / weeklySteps.size
    val hydrationConsistency = if (weeklyWater.isEmpty()) 0 else (weeklyWater.count { it.totalMl >= targets.waterMl * 0.8f } * 100 / weeklyWater.size)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Summary Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Avg Calories: $avgKcal kcal/day · Avg Protein: $avgProtein g/day")
                    Text("Weekly Step Avg: $avgSteps steps/day · Hydration Consistency: $hydrationConsistency%")
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Calories (30 Days)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    InteractiveBarChart(points = summaries.map { ChartPoint(it.date.takeLast(5), it.totalCalories.toFloat()) }, unit = "kcal")
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Weight Progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    InteractiveLineChart(points = weights.map { ChartPoint(it.date.takeLast(5), it.weightKg) }, unit = "kg")
                }
            }
        }
        item {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Weekly Steps", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    InteractiveBarChart(points = weeklySteps.map { ChartPoint(it.date.takeLast(5), it.steps.toFloat()) }, unit = "steps")
                }
            }
        }
    }
}
