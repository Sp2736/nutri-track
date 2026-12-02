package com.nutritrack.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutritrack.app.BuildConfig
import com.nutritrack.app.data.local.UserProfileEntity
import com.nutritrack.app.domain.model.*
import com.nutritrack.app.ui.components.*
import com.nutritrack.app.ui.theme.LocalNeumorphicColors
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel
import com.nutritrack.app.work.NotificationHelper
import kotlin.math.roundToInt

@Composable
fun SettingsHubScreen(
    vm: NutriTrackViewModel,
    onRequestNotificationPermission: () -> Unit,
    onOpenHealthConnect: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Profile") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Notifications") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("App & Data") })
        }
        when (tab) {
            0 -> ProfileEditorScreen(vm)
            1 -> NotificationSettingsScreen(vm, onRequestNotificationPermission)
            else -> ApplicationSettingsScreen(vm, onOpenHealthConnect)
        }
    }
}

@Composable
fun ProfileEditorScreen(vm: NutriTrackViewModel) {
    val neu = LocalNeumorphicColors.current
    val current by vm.profile.collectAsState()
    val targets by vm.targets.collectAsState()
    val history by vm.goalHistory.collectAsState()
    var draft by remember(current) { mutableStateOf(current ?: UserProfileEntity(onboarded = true)) }
    val previewTargets = remember(draft) { vm.computeTargetsFor(draft) }
    val bmi = NutritionCalculator.calculateBmi(draft.currentWeightKg, draft.heightCm)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeumorphicCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape).background(neu.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = neu.accent, modifier = Modifier.size(30.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(draft.fullName.ifBlank { "Your Profile" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                        Text("${draft.age} yrs · ${draft.heightCm.roundToInt()} cm · ${draft.currentWeightKg} kg", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                        Text("BMI ${"%.1f".format(bmi)} (${NutritionCalculator.bmiClassification(bmi)})", style = MaterialTheme.typography.labelMedium, color = neu.accent)
                    }
                }
            }
        }
        item {
            NeumorphicCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("BMR, TDEE & Target Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
                    Text("BMR (Mifflin-St Jeor estimate): ${previewTargets.bmr} kcal/day", color = neu.primaryText)
                    Text("TDEE (BMR × Activity): ${previewTargets.tdee} kcal/day", color = neu.secondaryText)
                    Text("Target: ${previewTargets.calories} kcal · P${previewTargets.proteinG}g C${previewTargets.carbsG}g F${previewTargets.fatG}g · Water ${previewTargets.waterMl} ml", fontWeight = FontWeight.SemiBold, color = neu.accent)
                    Text("BMR estimates resting energy needs; TDEE scales this by daily movement.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                }
            }
        }
        item {
            OutlinedTextField(draft.fullName, { draft = draft.copy(fullName = it) }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(draft.age.toString(), { draft = draft.copy(age = it.toIntOrNull() ?: draft.age) }, label = { Text("Age") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(draft.heightCm.toString(), { draft = draft.copy(heightCm = it.toFloatOrNull() ?: draft.heightCm) }, label = { Text("Height cm") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(draft.currentWeightKg.toString(), { draft = draft.copy(currentWeightKg = it.toFloatOrNull() ?: draft.currentWeightKg) }, label = { Text("Weight kg") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(draft.targetWeightKg.toString(), { draft = draft.copy(targetWeightKg = it.toFloatOrNull() ?: draft.targetWeightKg) }, label = { Text("Target kg") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Text("Fitness Goal", style = MaterialTheme.typography.titleSmall)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FitnessGoal.entries.forEach { g ->
                    FilterChip(selected = draft.fitnessGoal == g.name, onClick = { draft = draft.copy(fitnessGoal = g.name) }, label = { Text(g.label) })
                }
            }
        }
        item {
            Text("Dietary Preference", style = MaterialTheme.typography.titleSmall)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DietaryPreference.entries.forEach { d ->
                    FilterChip(selected = draft.dietaryPreference == d.name, onClick = { draft = draft.copy(dietaryPreference = d.name) }, label = { Text(d.label) })
                }
            }
        }
        item {
            OutlinedTextField(draft.allergiesCsv, { draft = draft.copy(allergiesCsv = it) }, label = { Text("Allergies (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(draft.exclusionsCsv, { draft = draft.copy(exclusionsCsv = it) }, label = { Text("Food exclusions (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            Button(onClick = { vm.saveProfile(draft.copy(onboarded = true), recordHistory = true) }, modifier = Modifier.fillMaxWidth()) {
                Text("Save & Recalculate Targets")
            }
        }
        if (history.isNotEmpty()) {
            item { Text("Goal Change History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
            items(history.take(8)) { h ->
                ListItem(
                    headlineContent = { Text("${h.fitnessGoal.replace('_', ' ')} — ${h.calorieTarget} kcal") },
                    supportingContent = { Text("Weight ${h.weightKg}kg -> Target ${h.targetWeightKg}kg · P${h.proteinG}g C${h.carbsG}g F${h.fatG}g") }
                )
            }
        }
    }
}

@Composable
fun NotificationSettingsScreen(
    vm: NutriTrackViewModel,
    onRequestPermission: () -> Unit
) {
    val context = LocalContext.current
    val reminders by vm.reminders.collectAsState()
    val logs by vm.notificationLogs.collectAsState()
    val hasPerm = NotificationHelper.hasNotificationPermission(context)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!hasPerm) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Notification Permission Required", fontWeight = FontWeight.Bold)
                        Text("Allow notifications to receive water, meal, idle, and progress reminders.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = onRequestPermission) { Text("Grant Notification Permission") }
                    }
                }
            }
        }

        item {
            Text(
                "Note: Android battery optimization and Doze mode on Samsung One UI may delay periodic background reminders.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(reminders, key = { it.category }) { r ->
            val cat = runCatching { ReminderCategory.valueOf(r.category) }.getOrNull()
            var freqText by remember(r) { mutableStateOf(r.frequencyMinutes.toString()) }
            var quietStart by remember(r) { mutableStateOf(r.quietStartHour.toString()) }
            var quietEnd by remember(r) { mutableStateOf(r.quietEndHour.toString()) }

            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(cat?.label ?: r.category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Switch(checked = r.enabled, onCheckedChange = { vm.updateReminder(r.copy(enabled = it)) })
                    }
                    if (r.enabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = freqText,
                                onValueChange = {
                                    freqText = it
                                    it.toIntOrNull()?.takeIf { m -> m >= 15 }?.let { m -> vm.updateReminder(r.copy(frequencyMinutes = m)) }
                                },
                                label = { Text("Freq (min >=15)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quietStart,
                                onValueChange = {
                                    quietStart = it
                                    it.toIntOrNull()?.takeIf { h -> h in 0..23 }?.let { h -> vm.updateReminder(r.copy(quietStartHour = h)) }
                                },
                                label = { Text("Quiet Start (h)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quietEnd,
                                onValueChange = {
                                    quietEnd = it
                                    it.toIntOrNull()?.takeIf { h -> h in 0..23 }?.let { h -> vm.updateReminder(r.copy(quietEndHour = h)) }
                                },
                                label = { Text("Quiet End (h)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            dayLetters.forEachIndexed { idx, letter ->
                                val bit = 1 shl idx
                                val active = (r.daysMask and bit) != 0
                                FilterChip(
                                    selected = active,
                                    onClick = { vm.updateReminder(r.copy(daysMask = r.daysMask xor bit)) },
                                    label = { Text(letter) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (logs.isNotEmpty()) {
            item { Text("Recent Notifications", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold) }
            items(logs.take(10)) { log ->
                ListItem(headlineContent = { Text(log.title) }, supportingContent = { Text(log.message) })
            }
        }
    }
}

@Composable
fun ApplicationSettingsScreen(
    vm: NutriTrackViewModel,
    onOpenHealthConnect: () -> Unit
) {
    val neu = LocalNeumorphicColors.current
    val prefs by vm.preferences.collectAsState()
    val profile by vm.profile.collectAsState()
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Appearance (Live Preview)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = neu.primaryText)
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple(ThemeMode.LIGHT, "Light", Color(0xFFE9EDF2) to Color(0xFF202833)),
                    Triple(ThemeMode.DARK, "Dark", Color(0xFF171B23) to Color(0xFFF1F4F8)),
                    Triple(ThemeMode.SYSTEM, "System", neu.surfaceElevated to neu.primaryText)
                ).forEach { (mode, label, colors) ->
                    val selected = prefs.themeMode == mode
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.first)
                            .border(if (selected) 2.dp else 1.dp, if (selected) neu.accent else neu.borderHighlight, RoundedCornerShape(16.dp))
                            .clickable { vm.setThemeMode(mode) }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(neu.accent))
                        Spacer(Modifier.height(6.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge, color = colors.second, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Text("Measurement Units", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WeightUnit.entries.forEach { u ->
                    FilterChip(selected = prefs.weightUnit == u, onClick = { vm.setWeightUnit(u) }, label = { Text(u.label) })
                }
                VolumeUnit.entries.forEach { u ->
                    FilterChip(selected = prefs.volumeUnit == u, onClick = { vm.setVolumeUnit(u) }, label = { Text(u.label) })
                }
            }
        }
        item {
            profile?.let { p ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Add Exercise Calories to Food Budget", fontWeight = FontWeight.Medium)
                        Text("Off by default to prevent overestimating calorie allowance.", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = p.addExerciseCaloriesToBudget,
                        onCheckedChange = { vm.saveProfile(p.copy(addExerciseCaloriesToBudget = it), recordHistory = false) }
                    )
                }
            }
        }
        item {
            OutlinedButton(onClick = onOpenHealthConnect, modifier = Modifier.fillMaxWidth()) {
                Text("Manage Health Connect & Samsung Health")
            }
        }
        item {
            Button(onClick = { vm.exportData { } }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Export Local JSON Backup")
            }
        }
        item {
            OutlinedButton(
                onClick = { confirmReset = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset All Local Application Data")
            }
        }
        item {
            NeumorphicCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("About NutriTrack · v${BuildConfig.VERSION_NAME}", fontWeight = FontWeight.Bold, color = neu.primaryText)
                    Text("• 100% offline-first Room + DataStore local storage; no cloud account or paid API required.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                    Text("• FAQ: Nutrition values are compiled from USDA FoodData Central & ICMR-NIN IFCT references and marked approximate.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                    Text("• Privacy: Health Connect & nutrition logs stay strictly on your device unless you export a JSON backup.", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all data?") },
            text = { Text("This deletes your profile, logged meals, water, weight, and custom foods from this device.") },
            confirmButton = {
                TextButton(onClick = { vm.resetAllData(); confirmReset = false }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}
