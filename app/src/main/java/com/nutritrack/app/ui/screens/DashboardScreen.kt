package com.nutritrack.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutritrack.app.domain.model.MealSlot
import com.nutritrack.app.domain.model.Micronutrients
import com.nutritrack.app.ui.components.*
import com.nutritrack.app.ui.theme.LocalNeumorphicColors
import com.nutritrack.app.ui.theme.NutriRadii
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    vm: NutriTrackViewModel,
    onOpenWater: () -> Unit,
    onOpenLogMeal: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenWeight: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit = onOpenNotifications,
    onOpenMicrosReport: () -> Unit = onOpenLogMeal
) {
    val neu = LocalNeumorphicColors.current
    val profile by vm.profile.collectAsState()
    val targets by vm.targets.collectAsState()
    val meals by vm.todayMeals.collectAsState()
    val waterMl by vm.todayWaterTotal.collectAsState()
    val stepEntry by vm.todaySteps.collectAsState()
    val activities by vm.todayActivities.collectAsState()
    val weights by vm.weights.collectAsState()
    val weeklySteps by vm.weeklySteps.collectAsState()
    val reminders by vm.reminders.collectAsState()

    var selectedMacroSheet by remember { mutableStateOf<String?>(null) }
    var showCustomWaterSheet by remember { mutableStateOf(false) }

    val consumedKcal = meals.sumOf { it.calories }
    val consumedProtein = meals.sumOf { it.proteinG.toDouble() }.toFloat()
    val consumedCarbs = meals.sumOf { it.carbsG.toDouble() }.toFloat()
    val consumedFat = meals.sumOf { it.fatG.toDouble() }.toFloat()
    val consumedFiber = meals.sumOf { it.fiberG.toDouble() }.toFloat()
    val consumedSugar = meals.sumOf { it.sugarG.toDouble() }.toFloat()
    val totalMicros = remember(meals) { meals.fold(Micronutrients()) { acc, m -> acc + m.micros } }

    val exerciseBurned = activities.sumOf { it.caloriesBurned }
    val effectiveBudget = if (profile?.addExerciseCaloriesToBudget == true) {
        targets.calories + exerciseBurned
    } else {
        targets.calories
    }
    val isOverTarget = consumedKcal > effectiveBudget
    val diffKcal = kotlin.math.abs(effectiveBudget - consumedKcal)
    val calProgress = if (effectiveBudget > 0) (consumedKcal.toFloat() / effectiveBudget).coerceIn(0f, 1f) else 0f

    val steps = stepEntry?.steps ?: 0
    val stepGoal = profile?.stepGoal ?: 8000
    val distanceKm = (stepEntry?.distanceMeters ?: 0) / 1000f
    val activeMin = (stepEntry?.activeMinutes ?: 0) + activities.sumOf { it.durationMinutes }

    val currentWeight = weights.lastOrNull()?.weightKg ?: profile?.currentWeightKg ?: 0f
    val prevWeight = if (weights.size >= 2) weights[weights.size - 2].weightKg else currentWeight
    val weightDelta = currentWeight - prevWeight
    val targetWeight = profile?.targetWeightKg ?: currentWeight

    val waterPct = if (targets.waterMl > 0) (waterMl.toFloat() / targets.waterMl).coerceIn(0f, 1f) else 0f
    val activeRemindersCount = reminders.count { it.enabled }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    val firstName = profile?.fullName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
    val dateLabel = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 4.1 Header Section
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (firstName != null) "$greeting, $firstName!" else "$greeting!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = neu.primaryText
                    )
                    Text(
                        "$dateLabel · Let's make today a healthy one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = neu.secondaryText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeumorphicIconButton(
                        icon = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        onClick = onOpenNotifications,
                        badgeCount = activeRemindersCount
                    )
                    NeumorphicIconButton(
                        icon = Icons.Filled.Person,
                        contentDescription = "Profile",
                        onClick = onOpenProfile,
                        tint = neu.accent
                    )
                }
            }
        }

        // 4.2 Daily Calorie Overview
        item {
            NeumorphicCard(cornerRadius = NutriRadii.Large, elevation = 8.dp) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Daily Calories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        if (isOverTarget) {
                            Text("Over target", style = MaterialTheme.typography.labelMedium, color = neu.error, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    RingGauge(
                        progress = calProgress,
                        centerTitle = "$diffKcal",
                        centerSubtitle = if (isOverTarget) "kcal over" else "kcal left",
                        size = 160.dp,
                        ringColor = if (isOverTarget) neu.error else neu.accent
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CalorieStatColumn("Consumed", "$consumedKcal", neu.primaryText)
                        CalorieStatColumn(if (isOverTarget) "Over" else "Remaining", "$diffKcal", if (isOverTarget) neu.error else neu.accent)
                        CalorieStatColumn("Target", "$effectiveBudget", neu.secondaryText)
                    }
                    if (exerciseBurned > 0) {
                        NeumorphicInsetBox(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                            Text(
                                "Activity burned: $exerciseBurned kcal (${if (profile?.addExerciseCaloriesToBudget == true) "added to target" else "not added to food budget"})",
                                style = MaterialTheme.typography.labelMedium,
                                color = neu.secondaryText
                            )
                        }
                    }
                }
            }
        }

        // 4.3 Macronutrient Overview (3 uniform tappable cards)
        item {
            SectionHeader("Macronutrients")
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MacroMiniCard("Protein", consumedProtein, targets.proteinG.toFloat(), neu.accent, Modifier.weight(1f)) {
                    selectedMacroSheet = "Protein"
                }
                MacroMiniCard("Carbs", consumedCarbs, targets.carbsG.toFloat(), neu.accentSecondary, Modifier.weight(1f)) {
                    selectedMacroSheet = "Carbs"
                }
                MacroMiniCard("Fat", consumedFat, targets.fatG.toFloat(), neu.warmAccent, Modifier.weight(1f)) {
                    selectedMacroSheet = "Fat"
                }
            }
        }

        // 4.4 Compact Micronutrient Overview
        item {
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader("Key Nutrients", actionText = "View all nutrients", onAction = onOpenMicrosReport)
                    val ref = targets.micronutrients
                    MacroProgressBar("Fiber", consumedFiber, targets.fiberG.toFloat(), "g", neu.success)
                    MacroProgressBar("Potassium", totalMicros.potassiumMg, ref.potassiumMg, "mg", neu.accentSecondary)
                    MacroProgressBar("Calcium", totalMicros.calciumMg, ref.calciumMg, "mg", neu.accent)
                    MacroProgressBar("Iron", totalMicros.ironMg, ref.ironMg, "mg", neu.warmAccent)
                    MacroProgressBar("Sodium (limit)", totalMicros.sodiumMg, ref.sodiumMg, "mg", neu.warning)
                    Text(
                        "Sugars: ${consumedSugar.roundToInt()}g · Vit C ${totalMicros.vitaminCMg.roundToInt()}mg · Vit D ${"%.1f".format(totalMicros.vitaminDMcg)}mcg · B12 ${"%.1f".format(totalMicros.vitaminB12Mcg)}mcg",
                        style = MaterialTheme.typography.labelSmall,
                        color = neu.secondaryText
                    )
                }
            }
        }

        // 4.5 Hydration Widget
        item {
            NeumorphicCard(onClick = onOpenWater, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Hydration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                            Text(
                                "${waterMl} / ${targets.waterMl} ml (${"%.2f".format(waterMl / 1000f)} L)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = neu.accentSecondary
                            )
                            Text(
                                "Remaining: ${(targets.waterMl - waterMl).coerceAtLeast(0)} ml (${(waterPct * 100).roundToInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = neu.secondaryText
                            )
                        }
                        WaterFillGauge(
                            progress = waterPct,
                            centerTitle = "${(waterPct * 100).roundToInt()}%",
                            centerSubtitle = "hydrated",
                            size = 94.dp
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100, 150, 250, 500).forEach { ml ->
                            NeumorphicChip(selected = false, onClick = { vm.addWater(ml) }, label = "+$ml", modifier = Modifier.weight(1f))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { showCustomWaterSheet = true }) { Text("+ Custom amount", color = neu.accentSecondary) }
                        TextButton(onClick = { vm.undoLastWater() }) { Text("Undo last", color = neu.secondaryText) }
                        TextButton(onClick = onOpenWater) { Text("History", color = neu.accent) }
                    }
                }
            }
        }

        // 4.6 Today's Activity + 4.8 Weight Preview
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeumorphicCard(onClick = onOpenActivity, modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, tint = neu.accent, modifier = Modifier.size(18.dp))
                            Text("Activity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        }
                        Text("$steps / $stepGoal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        Text("${"%.2f".format(distanceKm)} km · $activeMin min", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                        Text(
                            if (stepEntry?.fromHealthConnect == true) "Source: Health Connect" else "Source: Manual Entry",
                            style = MaterialTheme.typography.labelSmall,
                            color = neu.accent
                        )
                    }
                }
                NeumorphicCard(onClick = onOpenWeight, modifier = Modifier.weight(1f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.MonitorWeight, contentDescription = null, tint = neu.warmAccent, modifier = Modifier.size(18.dp))
                            Text("Weight", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        }
                        Text("${"%.1f".format(currentWeight)} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        val deltaLabel = when {
                            weightDelta > 0.05f -> "+${"%.1f".format(weightDelta)} kg"
                            weightDelta < -0.05f -> "${"%.1f".format(weightDelta)} kg"
                            else -> "Steady (0.0 kg)"
                        }
                        Text("Change: $deltaLabel", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                        Text("Goal: ${"%.1f".format(targetWeight)} kg", style = MaterialTheme.typography.labelSmall, color = neu.warmAccent)
                    }
                }
            }
        }

        // 4.7 Today's Meals Timeline (Expandable)
        item {
            SectionHeader("Today's Meals", actionText = "+ Add Food", onAction = onOpenLogMeal)
            Spacer(Modifier.height(8.dp))
            val timelineSlots = listOf(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.DINNER, MealSlot.MORNING_SNACK, MealSlot.HIGH_TEA)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                timelineSlots.forEach { slot ->
                    val slotItems = meals.filter { it.mealSlot.equals(slot.label, true) }
                    val slotKcal = slotItems.sumOf { it.calories }
                    var expanded by remember { mutableStateOf(slotItems.isNotEmpty()) }
                    NeumorphicCard(lightweight = true, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clickable { expanded = !expanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    when (slot) {
                                        MealSlot.BREAKFAST -> Icons.Filled.WbSunny
                                        MealSlot.LUNCH -> Icons.Filled.Restaurant
                                        MealSlot.DINNER -> Icons.Filled.NightsStay
                                        else -> Icons.Filled.LocalCafe
                                    },
                                    contentDescription = null,
                                    tint = neu.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(slot.label, fontWeight = FontWeight.SemiBold, color = neu.primaryText)
                                    Text("${slotItems.size} items · $slotKcal kcal", style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onOpenLogMeal) { Icon(Icons.Filled.Add, contentDescription = "Add to ${slot.label}", tint = neu.accent) }
                                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = neu.secondaryText)
                            }
                        }
                        AnimatedVisibility(visible = expanded) {
                            Column(Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (slotItems.isEmpty()) {
                                    Text("No foods logged for ${slot.label} yet.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                                } else {
                                    slotItems.forEach { entry ->
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("• ${entry.foodName} (${entry.servings}x)", style = MaterialTheme.typography.bodySmall, color = neu.primaryText, modifier = Modifier.weight(1f))
                                            Text("${entry.calories} kcal", style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4.9 Real Data-Derived Daily Insights
        item {
            val insights = buildList {
                if (meals.isEmpty()) {
                    add("Start by logging your first meal today to unlock live calorie and macro tracking.")
                } else {
                    if (consumedProtein < targets.proteinG * 0.7f) {
                        add("Protein intake is ${(targets.proteinG - consumedProtein).roundToInt()}g below today's target.")
                    } else {
                        add("Protein intake is on track (${consumedProtein.roundToInt()} / ${targets.proteinG}g).")
                    }
                    if (meals.none { it.mealSlot.equals(MealSlot.LUNCH.label, true) } && LocalTime.now().hour >= 13) {
                        add("You haven't logged Lunch yet today.")
                    }
                }
                if (waterPct >= 0.75f) {
                    add("Hydration is progressing well (${(waterPct * 100).roundToInt()}% of target).")
                } else {
                    add("Drink ${(targets.waterMl - waterMl).coerceAtLeast(0)} ml more water to reach today's target.")
                }
                if (weeklySteps.size >= 2 && weeklySteps.last().steps > weeklySteps.dropLast(1).map { it.steps }.average()) {
                    add("Today's step count is above your recent daily average.")
                }
            }
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Daily Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                    insights.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                    }
                }
            }
        }
    }

    selectedMacroSheet?.let { macro ->
        ModalBottomSheet(
            onDismissRequest = { selectedMacroSheet = null },
            shape = RoundedCornerShape(topStart = NutriRadii.Large, topEnd = NutriRadii.Large),
            containerColor = neu.surfaceElevated
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("$macro Breakdown", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = neu.primaryText)
                val (c, t) = when (macro) {
                    "Protein" -> consumedProtein to targets.proteinG.toFloat()
                    "Carbs" -> consumedCarbs to targets.carbsG.toFloat()
                    else -> consumedFat to targets.fatG.toFloat()
                }
                MacroProgressBar(macro, c, t, "g", neu.accent)
                Text("Top contributors today:", fontWeight = FontWeight.SemiBold, color = neu.primaryText)
                val top = meals.sortedByDescending {
                    when (macro) {
                        "Protein" -> it.proteinG
                        "Carbs" -> it.carbsG
                        else -> it.fatG
                    }
                }.take(5)
                if (top.isEmpty()) {
                    Text("No meals logged yet today.", color = neu.secondaryText)
                } else {
                    top.forEach { m ->
                        val v = when (macro) {
                            "Protein" -> m.proteinG
                            "Carbs" -> m.carbsG
                            else -> m.fatG
                        }
                        Text("• ${m.foodName}: ${"%.1f".format(v)}g (${m.mealSlot})", color = neu.secondaryText)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showCustomWaterSheet) {
        var amount by remember { mutableStateOf("250") }
        ModalBottomSheet(
            onDismissRequest = { showCustomWaterSheet = false },
            shape = RoundedCornerShape(topStart = NutriRadii.Large, topEnd = NutriRadii.Large),
            containerColor = neu.surfaceElevated
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Quick Add Water", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                NeumorphicSlider(
                    label = "Amount",
                    value = amount.toFloatOrNull() ?: 250f,
                    valueRange = 50f..1000f,
                    onValueChange = { amount = ((it / 25f).roundToInt() * 25).toString() },
                    valueText = "${amount.toIntOrNull() ?: 250} ml"
                )
                NeumorphicButton(
                    onClick = {
                        amount.toIntOrNull()?.takeIf { it > 0 }?.let { vm.addWater(it) }
                        showCustomWaterSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add ${amount} ml") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CalorieStatColumn(label: String, value: String, color: Color) {
    val neu = LocalNeumorphicColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
    }
}

@Composable
private fun MacroMiniCard(
    label: String,
    consumed: Float,
    target: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val neu = LocalNeumorphicColors.current
    val pct = if (target > 0f) (consumed / target).coerceIn(0f, 1f) else 0f
    NeumorphicCard(onClick = onClick, modifier = modifier, cornerRadius = NutriRadii.Small, contentPadding = PaddingValues(12.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = accent)
        Text("${consumed.roundToInt()} / ${target.roundToInt()}g", style = MaterialTheme.typography.bodySmall, color = neu.primaryText)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(neu.surfaceInset)) {
            Box(Modifier.fillMaxWidth(pct).fillMaxHeight().clip(CircleShape).background(accent))
        }
        Spacer(Modifier.height(4.dp))
        Text("${(pct * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
    }
}
