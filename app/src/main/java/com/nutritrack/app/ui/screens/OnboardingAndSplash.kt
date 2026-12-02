package com.nutritrack.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutritrack.app.R
import com.nutritrack.app.data.local.UserProfileEntity
import com.nutritrack.app.domain.model.*
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "NutriTrack Logo",
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
            )
            Text("NutriTrack", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Offline-first nutrition, fitness & lifestyle", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingFlow(vm: NutriTrackViewModel) {
    var step by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(UserProfileEntity()) }
    var calorieOverrideText by remember { mutableStateOf("") }
    var proteinOverrideText by remember { mutableStateOf("") }
    var carbsOverrideText by remember { mutableStateOf("") }
    var fatOverrideText by remember { mutableStateOf("") }

    val commonAllergies = listOf("Dairy", "Eggs", "Gluten", "Nuts", "Soy", "Seafood")
    var selectedAllergies by remember { mutableStateOf(setOf<String>()) }
    var exclusionsText by remember { mutableStateOf("") }

    val previewTargets = remember(draft, calorieOverrideText, proteinOverrideText, carbsOverrideText, fatOverrideText) {
        vm.computeTargetsFor(
            draft.copy(
                customCalorieTarget = calorieOverrideText.toIntOrNull(),
                customProteinG = proteinOverrideText.toIntOrNull(),
                customCarbsG = carbsOverrideText.toIntOrNull(),
                customFatG = fatOverrideText.toIntOrNull()
            )
        )
    }

    Scaffold(
        topBar = {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("Step ${step + 1} of 4", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(
                    progress = { (step + 1) / 4f },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (step) {
                0 -> {
                    Text("Personal Information", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = draft.fullName,
                        onValueChange = { draft = draft.copy(fullName = it) },
                        label = { Text("Full name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BiologicalSex.entries.forEach { sex ->
                            FilterChip(
                                selected = draft.sex == sex.name,
                                onClick = { draft = draft.copy(sex = sex.name) },
                                label = { Text(sex.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.age.toString(),
                            onValueChange = { draft = draft.copy(age = it.toIntOrNull()?.coerceIn(10, 110) ?: draft.age) },
                            label = { Text("Age") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = draft.country,
                            onValueChange = { draft = draft.copy(country = it) },
                            label = { Text("Country") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft.heightCm.toString(),
                            onValueChange = { draft = draft.copy(heightCm = it.toFloatOrNull() ?: draft.heightCm) },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = draft.currentWeightKg.toString(),
                            onValueChange = { draft = draft.copy(currentWeightKg = it.toFloatOrNull() ?: draft.currentWeightKg) },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = draft.targetWeightKg.toString(),
                        onValueChange = { draft = draft.copy(targetWeightKg = it.toFloatOrNull() ?: draft.targetWeightKg) },
                        label = { Text("Target weight (kg)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                1 -> {
                    Text("Activity & Fitness Goal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Activity Level", style = MaterialTheme.typography.titleMedium)
                    ActivityLevel.entries.forEach { level ->
                        Card(
                            onClick = { draft = draft.copy(activityLevel = level.name) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (draft.activityLevel == level.name)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = draft.activityLevel == level.name, onClick = { draft = draft.copy(activityLevel = level.name) })
                                Column(Modifier.padding(start = 8.dp)) {
                                    Text(level.label, fontWeight = FontWeight.SemiBold)
                                    Text(level.description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Text("Fitness Goal", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitnessGoal.entries.forEach { g ->
                            FilterChip(
                                selected = draft.fitnessGoal == g.name,
                                onClick = { draft = draft.copy(fitnessGoal = g.name) },
                                label = { Text(g.label) }
                            )
                        }
                    }

                    Text("Pace of Change", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeightPace.entries.forEach { pace ->
                            FilterChip(
                                selected = draft.weightPace == pace.name,
                                onClick = { draft = draft.copy(weightPace = pace.name) },
                                label = { Text(pace.label) }
                            )
                        }
                    }
                }

                2 -> {
                    Text("Diet & Allergies", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Dietary Preference", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DietaryPreference.entries.forEach { d ->
                            FilterChip(
                                selected = draft.dietaryPreference == d.name,
                                onClick = { draft = draft.copy(dietaryPreference = d.name) },
                                label = { Text(d.label) }
                            )
                        }
                    }
                    Text("Allergies", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        commonAllergies.forEach { allergy ->
                            val selected = allergy in selectedAllergies
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedAllergies = if (selected) selectedAllergies - allergy else selectedAllergies + allergy
                                },
                                label = { Text(allergy) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = exclusionsText,
                        onValueChange = { exclusionsText = it },
                        label = { Text("Other excluded foods (comma-separated)") },
                        placeholder = { Text("e.g. mushroom, brinjal") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                3 -> {
                    val bmi = NutritionCalculator.calculateBmi(draft.currentWeightKg, draft.heightCm)
                    Text("Your Daily Targets", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("BMI: ${"%.1f".format(bmi)} (${NutritionCalculator.bmiClassification(bmi)})", fontWeight = FontWeight.SemiBold)
                            Text("Estimated BMR: ${previewTargets.bmr} kcal/day (Mifflin-St Jeor estimate)", style = MaterialTheme.typography.bodySmall)
                            Text("Estimated TDEE: ${previewTargets.tdee} kcal/day", style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            Text("Daily Calorie Target: ${previewTargets.calories} kcal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Protein ${previewTargets.proteinG}g · Carbs ${previewTargets.carbsG}g · Fat ${previewTargets.fatG}g · Fiber ${previewTargets.fiberG}g")
                            Text("Recommended Water: ${previewTargets.waterMl} ml/day")
                            if (previewTargets.wasSafelyFloored) {
                                Text(
                                    "Note: Calorie target was safely raised to the minimum healthy floor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                    Text("Optional Manual Overrides", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(calorieOverrideText, { calorieOverrideText = it }, label = { Text("Kcal") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(proteinOverrideText, { proteinOverrideText = it }, label = { Text("Protein g") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(carbsOverrideText, { carbsOverrideText = it }, label = { Text("Carbs g") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(fatOverrideText, { fatOverrideText = it }, label = { Text("Fat g") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { step-- }) { Text("Back") }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Button(onClick = {
                    if (step < 3) {
                        step++
                    } else {
                        val finalProfile = draft.copy(
                            allergiesCsv = selectedAllergies.joinToString(","),
                            exclusionsCsv = exclusionsText,
                            customCalorieTarget = calorieOverrideText.toIntOrNull(),
                            customProteinG = proteinOverrideText.toIntOrNull(),
                            customCarbsG = carbsOverrideText.toIntOrNull(),
                            customFatG = fatOverrideText.toIntOrNull(),
                            onboarded = true
                        )
                        vm.saveProfile(finalProfile, recordHistory = true)
                        vm.addWeight(finalProfile.currentWeightKg, "Initial weight", isWeeklyCheckIn = true)
                    }
                }) {
                    Text(if (step < 3) "Continue" else "Start Tracking")
                }
            }
        }
    }
}
