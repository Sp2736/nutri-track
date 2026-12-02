package com.nutritrack.app.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutritrack.app.data.local.*
import com.nutritrack.app.domain.model.MealSlot
import com.nutritrack.app.domain.model.Micronutrients
import com.nutritrack.app.domain.model.NutritionCalculator
import com.nutritrack.app.domain.model.ScaledNutrition
import com.nutritrack.app.ui.components.*
import com.nutritrack.app.ui.viewmodel.NutriTrackViewModel
import kotlin.math.roundToInt

@Composable
fun NutritionHubScreen(vm: NutriTrackViewModel) {
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf("Meals", "Search", "Salad Bowls", "Recipes", "Diet Plan", "Reports")

    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = section, edgePadding = 12.dp) {
            sections.forEachIndexed { idx, title ->
                Tab(selected = section == idx, onClick = { section = idx }, text = { Text(title) })
            }
        }
        when (section) {
            0 -> DailyMealLoggingScreen(vm, onOpenSearch = { section = 1 })
            1 -> FoodSearchScreen(vm)
            2 -> SaladBowlsScreen(vm)
            3 -> RecipeBuilderScreen(vm)
            4 -> DietPlannerScreen(vm)
            else -> NutritionReportsScreen(vm)
        }
    }
}

@Composable
fun SaladBowlsScreen(vm: NutriTrackViewModel) {
    val groups = listOf("All", "Soya Power Bowls", "Egg & Lean Paneer Bowls", "Legume & Seed Bowls")
    var selectedGroup by remember { mutableStateOf("All") }
    var selectedBowl by remember { mutableStateOf<SaladBowlRecipe?>(null) }
    var showPreps by remember { mutableStateOf(false) }

    val shown = SaladBowlCatalog.bowls.filter { selectedGroup == "All" || it.group == selectedGroup }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("15 High-Protein Salad Bowls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Oil-light, ghee-free cup/beaker recipes for fat loss & satiety.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { showPreps = true }) { Text("Master Preps") }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                groups.forEach { g ->
                    FilterChip(selected = selectedGroup == g, onClick = { selectedGroup = g }, label = { Text(g) })
                }
            }
        }
        items(shown, key = { it.id }) { bowl ->
            ElevatedCard(onClick = { selectedBowl = bowl }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${bowl.id}. ${bowl.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("~${bowl.calories} kcal", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        "P ${bowl.proteinG.roundToInt()}g · C ${bowl.carbsG.roundToInt()}g · F ${bowl.fatG.roundToInt()}g · Fiber ${bowl.fiberG}g · ${bowl.assemblyMinutes} min",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(bowl.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    selectedBowl?.let { bowl ->
        var mealSlot by remember(bowl) { mutableStateOf(MealSlot.DINNER.label) }
        AlertDialog(
            onDismissRequest = { selectedBowl = null },
            title = { Text(bowl.name) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("~${bowl.calories} kcal · P ${bowl.proteinG.roundToInt()}g · C ${bowl.carbsG.roundToInt()}g · F ${bowl.fatG.roundToInt()}g · Fiber ${bowl.fiberG}g", fontWeight = FontWeight.SemiBold)
                    val m = bowl.micros
                    Text(
                        "Micros (est.): Ca ${m.calciumMg.roundToInt()}mg · Fe ${"%.1f".format(m.ironMg)}mg · Mg ${m.magnesiumMg.roundToInt()}mg · K ${m.potassiumMg.roundToInt()}mg · Na ${m.sodiumMg.roundToInt()}mg · Vit C ${m.vitaminCMg.roundToInt()}mg · B12 ${"%.1f".format(m.vitaminB12Mcg)}mcg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider()
                    Text("Ingredients (1 cup = 240–250 ml):", fontWeight = FontWeight.SemiBold)
                    bowl.ingredients.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    Text("Method:", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                    bowl.steps.forEachIndexed { idx, s -> Text("${idx + 1}. $s", style = MaterialTheme.typography.bodySmall) }
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(MealSlot.LUNCH.label, MealSlot.EVENING_SNACK.label, MealSlot.DINNER.label).forEach { slot ->
                            FilterChip(selected = mealSlot == slot, onClick = { mealSlot = slot }, label = { Text(slot) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.logFood(mealSlot, SaladBowlCatalog.toFoodEntity(bowl), 1f)
                    selectedBowl = null
                }) { Text("Log to $mealSlot") }
            },
            dismissButton = { TextButton(onClick = { selectedBowl = null }) { Text("Close") } }
        )
    }

    if (showPreps) {
        AlertDialog(
            onDismissRequest = { showPreps = false },
            title = { Text("Master Preps (Oil-Free)") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SaladBowlCatalog.masterPreps.forEach { (title, desc) ->
                        Text(title, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPreps = false }) { Text("Done") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyMealLoggingScreen(vm: NutriTrackViewModel, onOpenSearch: () -> Unit) {
    val neu = com.nutritrack.app.ui.theme.LocalNeumorphicColors.current
    val selectedDate by vm.selectedNutritionDate.collectAsState()
    val meals by vm.selectedDateMeals.collectAsState()
    val targets by vm.targets.collectAsState()
    var editingEntry by remember { mutableStateOf<MealEntryEntity?>(null) }

    val totalKcal = meals.sumOf { it.calories }
    val remaining = (targets.calories - totalKcal).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeumorphicCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        NeumorphicIconButton(Icons.Filled.ChevronLeft, "Previous day", onClick = { vm.shiftNutritionDate(-1) })
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (selectedDate == vm.today) "Today ($selectedDate)" else selectedDate, fontWeight = FontWeight.Bold, color = neu.primaryText)
                            Text("$totalKcal / ${targets.calories} kcal ($remaining left)", style = MaterialTheme.typography.bodySmall, color = neu.accent)
                        }
                        NeumorphicIconButton(Icons.Filled.ChevronRight, "Next day", onClick = { vm.shiftNutritionDate(1) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeumorphicButton(onClick = onOpenSearch, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Search & Add")
                        }
                        NeumorphicButton(onClick = { vm.copyYesterdayMeals() }, accent = false) {
                            Text("Copy Prev")
                        }
                    }
                }
            }
        }

        MealSlot.entries.forEach { slot ->
            val slotMeals = meals.filter { it.mealSlot.equals(slot.label, ignoreCase = true) }
            val slotKcal = slotMeals.sumOf { it.calories }
            item {
                NeumorphicCard(lightweight = true, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(slot.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = neu.primaryText)
                            Text("$slotKcal kcal", style = MaterialTheme.typography.labelLarge, color = neu.accent)
                        }
                        if (slotMeals.isEmpty()) {
                            Text("No items logged", style = MaterialTheme.typography.bodySmall, color = neu.secondaryText)
                        } else {
                            slotMeals.forEach { entry ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(entry.foodName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = neu.primaryText)
                                        Text(
                                            "${entry.servings}x ${entry.servingLabel} · P${entry.proteinG.roundToInt()} C${entry.carbsG.roundToInt()} F${entry.fatG.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = neu.secondaryText
                                        )
                                    }
                                    Text("${entry.calories} kcal", style = MaterialTheme.typography.labelMedium, color = neu.accent)
                                    IconButton(onClick = { editingEntry = entry }) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = "Options", tint = neu.secondaryText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingEntry?.let { entry ->
        var servings by remember(entry) { mutableFloatStateOf(entry.servings) }
        var moveTarget by remember(entry) { mutableStateOf(entry.mealSlot) }
        ModalBottomSheet(
            onDismissRequest = { editingEntry = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(
                topStart = com.nutritrack.app.ui.theme.NutriRadii.Large,
                topEnd = com.nutritrack.app.ui.theme.NutriRadii.Large
            ),
            containerColor = neu.surfaceElevated
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(entry.foodName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = neu.primaryText)
                NeumorphicStepper(
                    label = "Quantity (${entry.servingLabel})",
                    valueText = "${"%.2f".format(servings)}x",
                    onDecrement = { servings = (servings - 0.5f).coerceAtLeast(0.5f) },
                    onIncrement = { servings = (servings + 0.5f).coerceAtMost(10f) }
                )
                NeumorphicSlider(
                    label = "Fine-tune servings",
                    value = servings,
                    valueRange = 0.25f..6f,
                    onValueChange = { servings = ((it * 4f).roundToInt() / 4f).coerceAtLeast(0.25f) },
                    valueText = "${"%.2f".format(servings)}x"
                )
                Text("Move to meal:", style = MaterialTheme.typography.labelLarge, color = neu.primaryText)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        NeumorphicChip(selected = moveTarget == slot.label, onClick = { moveTarget = slot.label }, label = slot.label)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NeumorphicButton(
                        onClick = {
                            vm.updateMealServings(entry, servings)
                            if (moveTarget != entry.mealSlot) vm.moveMealEntry(entry.copy(servings = servings), moveTarget)
                            editingEntry = null
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                    NeumorphicButton(
                        onClick = { vm.duplicateMealEntry(entry); editingEntry = null },
                        accent = false
                    ) { Text("Duplicate") }
                    IconButton(onClick = { vm.deleteMealEntry(entry); editingEntry = null }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = neu.error)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun FoodSearchScreen(vm: NutriTrackViewModel) {
    val allFoods by vm.allFoods.collectAsState()
    val favorites by vm.favoriteFoods.collectAsState()
    val recent by vm.recentFoods.collectAsState()
    val frequent by vm.frequentFoods.collectAsState()
    val customFoods by vm.customFoods.collectAsState()
    val recentSearches by vm.recentSearches.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 All, 1 Favs, 2 Recent, 3 Frequent, 4 Custom
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedMeal by remember { mutableStateOf(MealSlot.BREAKFAST.label) }
    var sortBy by remember { mutableIntStateOf(0) } // 0 Name, 1 Lowest kcal, 2 Highest protein
    var detailFood by remember { mutableStateOf<FoodEntity?>(null) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val baseList = when (selectedTab) {
        1 -> favorites
        2 -> recent
        3 -> frequent
        4 -> customFoods
        else -> allFoods
    }
    val categories = remember(allFoods) { listOf("All") + allFoods.map { it.category }.distinct().sorted() }
    val filtered = remember(baseList, query, selectedCategory, sortBy) {
        val q = query.trim()
        val list = baseList.filter { f ->
            (selectedCategory == "All" || f.category.equals(selectedCategory, true)) &&
                (q.isEmpty() || f.name.contains(q, ignoreCase = true) || f.category.contains(q, ignoreCase = true))
        }
        when (sortBy) {
            1 -> list.sortedBy { it.calories }
            2 -> list.sortedByDescending { it.proteinG }
            else -> list.sortedBy { it.name }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search ${allFoods.size} foods...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            IconButton(onClick = { vm.saveSearch(query) }) {
                                Icon(Icons.Filled.Check, contentDescription = "Save search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(onClick = { showCustomDialog = true }) { Text("+ Custom") }
            }
        }

        if (recentSearches.isNotEmpty() && query.isBlank()) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentSearches.forEach { s ->
                        AssistChip(onClick = { query = s.query }, label = { Text(s.query) })
                    }
                }
            }
        }

        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Favorites", "Recent", "Frequent", "Custom").forEachIndexed { idx, label ->
                    FilterChip(selected = selectedTab == idx, onClick = { selectedTab = idx }, label = { Text(label) })
                }
            }
        }

        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedMeal == slot.label,
                            onClick = { selectedMeal = slot.label },
                            label = { Text(slot.label) }
                        )
                    }
                }
                TextButton(onClick = { sortBy = (sortBy + 1) % 3 }) {
                    Text(when (sortBy) { 1 -> "Sort: Kcal"; 2 -> "Sort: Protein"; else -> "Sort: A-Z" })
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyChartCard("No matching foods found. Try another filter or create a custom food.") }
        } else {
            items(filtered.take(120), key = { it.id }) { food ->
                NeumorphicCard(
                    onClick = {
                        if (query.isNotBlank()) vm.saveSearch(query)
                        detailFood = food
                    },
                    modifier = Modifier.fillMaxWidth(),
                    lightweight = true,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(food.name + if (food.isApproximate) " ~" else "", fontWeight = FontWeight.SemiBold)
                            Text(
                                "${food.cuisine} · ${food.prepStyle} · ${food.servingSizeLabel} (${food.servingGrams.roundToInt()}g)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "${food.calories} kcal · P${food.proteinG}g C${food.carbsG}g F${food.fatG}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { vm.toggleFavorite(food) }) {
                            Icon(
                                if (food.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite"
                            )
                        }
                    }
                }
            }
        }
    }

    detailFood?.let { food ->
        FoodDetailsDialog(
            food = food,
            defaultMeal = selectedMeal,
            onDismiss = { detailFood = null },
            onAdd = { mealSlot, servings ->
                vm.logFood(mealSlot, food, servings)
                detailFood = null
            }
        )
    }

    if (showCustomDialog) {
        CustomFoodCreationDialog(
            defaultMeal = selectedMeal,
            onDismiss = { showCustomDialog = false },
            onSave = { customFood, alsoLog ->
                vm.addCustomFood(customFood, if (alsoLog) selectedMeal else null)
                showCustomDialog = false
            }
        )
    }
}

@Composable
fun FoodDetailsDialog(
    food: FoodEntity,
    defaultMeal: String,
    onDismiss: () -> Unit,
    onAdd: (String, Float) -> Unit
) {
    var byGrams by remember(food) { mutableStateOf(false) }
    var servingsText by remember(food) { mutableStateOf("1") }
    var gramsText by remember(food) { mutableStateOf(food.servingGrams.roundToInt().toString()) }
    var mealSlot by remember(food) { mutableStateOf(defaultMeal) }
    val servings = if (byGrams) {
        val g = gramsText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
        g / food.servingGrams.coerceAtLeast(1f)
    } else {
        servingsText.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    }
    val scaled = NutritionCalculator.scaleFood(
        food.calories, food.proteinG, food.carbsG, food.fatG, food.fiberG, food.sugarG,
        food.micros.sodiumMg, food.servingGrams, food.micros, servings
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(food.name) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${food.cuisine} · ${food.prepStyle} · ${food.category}")
                Text("${food.servingSizeLabel} (${food.servingGrams.roundToInt()}g)", style = MaterialTheme.typography.bodySmall)
                if (food.isApproximate) {
                    Text("Approximate reference value: ${food.provenance}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !byGrams, onClick = { byGrams = false }, label = { Text("By Servings") })
                    FilterChip(selected = byGrams, onClick = { byGrams = true }, label = { Text("By Grams") })
                }
                if (byGrams) {
                    OutlinedTextField(
                        value = gramsText,
                        onValueChange = { gramsText = it },
                        label = { Text("Weight (grams)") },
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text("Quantity (servings)") },
                        singleLine = true
                    )
                    NeumorphicSlider(
                        label = "Quick scale",
                        value = servings.coerceIn(0.25f, 5f),
                        valueRange = 0.25f..5f,
                        onValueChange = { servingsText = ((it * 4f).roundToInt() / 4f).toString() },
                        valueText = "${"%.2f".format(servings)}x"
                    )
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(selected = mealSlot == slot.label, onClick = { mealSlot = slot.label }, label = { Text(slot.label) })
                    }
                }
                HorizontalDivider()
                Text("Scaled Nutrition (${scaled.grams.roundToInt()}g)", fontWeight = FontWeight.Bold)
                Text("Calories: ${scaled.calories} kcal")
                Text("Protein: ${"%.1f".format(scaled.proteinG)}g · Carbs: ${"%.1f".format(scaled.carbsG)}g · Fat: ${"%.1f".format(scaled.fatG)}g")
                Text("Fiber: ${"%.1f".format(scaled.fiberG)}g · Sugar: ${"%.1f".format(scaled.sugarG)}g · Sodium: ${scaled.sodiumMg.roundToInt()} mg")
                val m = scaled.micronutrients
                Text(
                    "Calcium ${m.calciumMg.roundToInt()}mg · Iron ${"%.1f".format(m.ironMg)}mg · Magnesium ${m.magnesiumMg.roundToInt()}mg · Potassium ${m.potassiumMg.roundToInt()}mg · Zinc ${"%.1f".format(m.zincMg)}mg",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Vit A ${m.vitaminAMcg.roundToInt()}mcg · Vit C ${m.vitaminCMg.roundToInt()}mg · Vit D ${"%.1f".format(m.vitaminDMcg)}mcg · B12 ${"%.1f".format(m.vitaminB12Mcg)}mcg · Folate ${m.vitaminB9Mcg.roundToInt()}mcg",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(enabled = servings > 0f, onClick = { onAdd(mealSlot, servings) }) { Text("Add to $mealSlot") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun CustomFoodCreationDialog(
    defaultMeal: String,
    onDismiss: () -> Unit,
    onSave: (FoodEntity, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("1 serving") }
    var grams by remember { mutableStateOf("100") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }
    var sugar by remember { mutableStateOf("") }
    var sodium by remember { mutableStateOf("") }
    var alsoLog by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Food") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Food name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(serving, { serving = it }, label = { Text("Serving size") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(grams, { grams = it }, label = { Text("Grams") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(kcal, { kcal = it }, label = { Text("Calories") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(protein, { protein = it }, label = { Text("Protein g") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(carbs, { carbs = it }, label = { Text("Carbs g") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(fat, { fat = it }, label = { Text("Fat g") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(fiber, { fiber = it }, label = { Text("Fiber g") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(sugar, { sugar = it }, label = { Text("Sugar g") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(sodium, { sodium = it }, label = { Text("Sodium mg (optional)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alsoLog, onCheckedChange = { alsoLog = it })
                    Text("Also log to $defaultMeal now")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val entity = FoodEntity(
                        name = name.trim(),
                        category = "Custom",
                        mealType = defaultMeal,
                        servingSizeLabel = serving.ifBlank { "1 serving" },
                        servingGrams = grams.toFloatOrNull() ?: 100f,
                        calories = kcal.toIntOrNull() ?: 0,
                        proteinG = protein.toFloatOrNull() ?: 0f,
                        carbsG = carbs.toFloatOrNull() ?: 0f,
                        fatG = fat.toFloatOrNull() ?: 0f,
                        fiberG = fiber.toFloatOrNull() ?: 0f,
                        sugarG = sugar.toFloatOrNull() ?: 0f,
                        isApproximate = true,
                        provenance = "User-created custom food",
                        isCustom = true,
                        micros = Micronutrients(sodiumMg = sodium.toFloatOrNull() ?: 0f)
                    )
                    onSave(entity, alsoLog)
                }
            ) { Text("Save Food") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun RecipeBuilderScreen(vm: NutriTrackViewModel) {
    val recipes by vm.recipes.collectAsState()
    val allFoods by vm.allFoods.collectAsState()
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Build New Recipe")
            }
        }
        if (recipes.isEmpty()) {
            item { EmptyChartCard("No saved recipes yet. Combine ingredients to calculate per-serving nutrition.") }
        } else {
            items(recipes, key = { it.recipe.id }) { rw ->
                val totalKcal = rw.ingredients.sumOf { it.calories }
                val totalP = rw.ingredients.sumOf { it.proteinG.toDouble() }.toFloat()
                val perServingKcal = (totalKcal.toFloat() / rw.recipe.servings.coerceAtLeast(1)).roundToInt()
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rw.recipe.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { vm.deleteRecipe(rw.recipe) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete recipe")
                            }
                        }
                        Text("${rw.recipe.servings} servings · $perServingKcal kcal/serving · Total P ${totalP.roundToInt()}g")
                        rw.ingredients.forEach { ing ->
                            Text("• ${ing.foodName} (${ing.servings}x) — ${ing.calories} kcal", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(MealSlot.BREAKFAST.label, MealSlot.LUNCH.label, MealSlot.DINNER.label).forEach { slot ->
                                OutlinedButton(onClick = { vm.logRecipe(slot, rw, 1f) }) { Text("Log $slot") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("") }
        var servings by remember { mutableStateOf("2") }
        var search by remember { mutableStateOf("") }
        var ingredients by remember { mutableStateOf<List<RecipeIngredientEntity>>(emptyList()) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Recipe Builder") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Recipe name") }, singleLine = true)
                    OutlinedTextField(servings, { servings = it }, label = { Text("Number of servings") }, singleLine = true)
                    OutlinedTextField(search, { search = it }, label = { Text("Add ingredient") }, singleLine = true)
                    allFoods.filter { search.isNotBlank() && it.name.contains(search, true) }.take(5).forEach { f ->
                        TextButton(onClick = {
                            ingredients = ingredients + RecipeIngredientEntity(
                                recipeId = 0,
                                foodId = f.id,
                                foodName = f.name,
                                servings = 1f,
                                grams = f.servingGrams,
                                calories = f.calories,
                                proteinG = f.proteinG,
                                carbsG = f.carbsG,
                                fatG = f.fatG,
                                fiberG = f.fiberG,
                                sugarG = f.sugarG,
                                micros = f.micros
                            )
                            search = ""
                        }) { Text("+ ${f.name} (${f.calories} kcal)") }
                    }
                    if (ingredients.isNotEmpty()) {
                        val total = ingredients.sumOf { it.calories }
                        val srv = servings.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        Text("Total: $total kcal · Per serving: ${total / srv} kcal", fontWeight = FontWeight.SemiBold)
                        ingredients.forEach { ing -> Text("• ${ing.foodName}", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank() && ingredients.isNotEmpty(), onClick = {
                    vm.saveRecipe(name.trim(), servings.toIntOrNull() ?: 1, "", ingredients)
                    showCreate = false
                }) { Text("Save Recipe") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun DietPlannerScreen(vm: NutriTrackViewModel) {
    val plans by vm.dietPlans.collectAsState()
    val allFoods by vm.allFoods.collectAsState()
    val profile by vm.profile.collectAsState()
    var swapMeal by remember { mutableStateOf<DietPlanMealEntity?>(null) }
    var selectedDay by remember { mutableIntStateOf(0) } // 0 = Today, 1..7 = Mon..Sun
    val dayNames = listOf("Daily", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayNames.forEachIndexed { idx, label ->
                    FilterChip(selected = selectedDay == idx, onClick = { selectedDay = idx }, label = { Text(label) })
                }
            }
        }
        item {
            Button(
                onClick = {
                    val label = if (selectedDay == 0) "Personalized Daily Plan" else "${dayNames[selectedDay]} Recurring Plan"
                    vm.generateDietPlan(label, dayOfWeek = selectedDay, isRecurring = selectedDay > 0)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Generate ${dayNames[selectedDay]} Diet Plan")
            }
            Text(
                "Suggestions respect your dietary preference (${profile?.dietaryPreference ?: "BALANCED"}) and allergies. These are general estimates, not medical prescriptions.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        val shownPlans = plans.filter { it.plan.dayOfWeek == selectedDay }
        if (shownPlans.isEmpty()) {
            item { EmptyChartCard("No ${dayNames[selectedDay]} plan saved yet. Tap Generate above.") }
        } else {
            items(shownPlans, key = { it.plan.id }) { pw ->
                val planTotalKcal = pw.meals.sumOf { it.calories }
                val planTotalP = pw.meals.sumOf { it.proteinG.toDouble() }.roundToInt()
                val planTotalC = pw.meals.sumOf { it.carbsG.toDouble() }.roundToInt()
                val planTotalF = pw.meals.sumOf { it.fatG.toDouble() }.roundToInt()
                val actualMeals by vm.selectedDateMeals.collectAsState()
                val actualKcal = actualMeals.sumOf { it.calories }
                NeumorphicCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(pw.plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Planned: $planTotalKcal kcal · P${planTotalP}g C${planTotalC}g F${planTotalF}g", style = MaterialTheme.typography.bodySmall)
                                Text("Actual logged: $actualKcal kcal (diff ${actualKcal - planTotalKcal} kcal)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { vm.deleteDietPlan(pw.plan) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete plan")
                            }
                        }
                        pw.meals.forEach { m ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${m.mealSlot}: ${m.foodName}", fontWeight = FontWeight.Medium)
                                    Text("${m.portionLabel} · ${m.calories} kcal (P${m.proteinG.roundToInt()}g)", style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = { swapMeal = m }) { Text("Replace") }
                            }
                        }
                    }
                }
            }
        }
    }

    swapMeal?.let { target ->
        var q by remember { mutableStateOf("") }
        var servings by remember { mutableStateOf(target.servings.toString()) }
        AlertDialog(
            onDismissRequest = { swapMeal = null },
            title = { Text("Replace ${target.mealSlot}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(servings, { servings = it }, label = { Text("Servings") }, singleLine = true)
                    OutlinedTextField(q, { q = it }, label = { Text("Search replacement") }, singleLine = true)
                    allFoods.filter { q.isBlank() || it.name.contains(q, true) }.take(6).forEach { f ->
                        TextButton(onClick = {
                            vm.replaceDietPlanMeal(target, f, servings.toFloatOrNull() ?: 1f)
                            swapMeal = null
                        }) { Text("${f.name} (${f.calories} kcal)") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { swapMeal = null }) { Text("Close") } }
        )
    }
}

@Composable
fun NutritionReportsScreen(vm: NutriTrackViewModel) {
    val meals by vm.todayMeals.collectAsState()
    val summaries by vm.monthlySummaries.collectAsState()
    val targets by vm.targets.collectAsState()
    val waterMl by vm.todayWaterTotal.collectAsState()
    var range by remember { mutableIntStateOf(0) } // 0 Daily, 1 Weekly, 2 Monthly

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Daily", "Weekly", "Monthly").forEachIndexed { idx, label ->
                    FilterChip(selected = range == idx, onClick = { range = idx }, label = { Text(label) })
                }
            }
        }

        if (range == 0) {
            val totalMicros = meals.fold(Micronutrients()) { acc, m -> acc + m.micros }
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Daily Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Calories: ${meals.sumOf { it.calories }} / ${targets.calories} kcal")
                        Text("Protein: ${meals.sumOf { it.proteinG.toDouble() }.roundToInt()} / ${targets.proteinG}g")
                        Text("Carbs: ${meals.sumOf { it.carbsG.toDouble() }.roundToInt()} / ${targets.carbsG}g")
                        Text("Fat: ${meals.sumOf { it.fatG.toDouble() }.roundToInt()} / ${targets.fatG}g")
                        Text("Fiber: ${meals.sumOf { it.fiberG.toDouble() }.roundToInt()} / ${targets.fiberG}g")
                        Text("Water: $waterMl / ${targets.waterMl} ml")
                    }
                }
            }
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Micronutrients Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val ref = targets.micronutrients
                        MacroProgressBar("Calcium", totalMicros.calciumMg, ref.calciumMg, "mg")
                        MacroProgressBar("Iron", totalMicros.ironMg, ref.ironMg, "mg")
                        MacroProgressBar("Potassium", totalMicros.potassiumMg, ref.potassiumMg, "mg")
                        MacroProgressBar("Sodium (limit)", totalMicros.sodiumMg, ref.sodiumMg, "mg")
                        MacroProgressBar("Vitamin C", totalMicros.vitaminCMg, ref.vitaminCMg, "mg")
                        MacroProgressBar("Vitamin D", totalMicros.vitaminDMcg, ref.vitaminDMcg, "mcg")
                        MacroProgressBar("Vitamin B12", totalMicros.vitaminB12Mcg, ref.vitaminB12Mcg, "mcg")
                    }
                }
            }
        } else {
            val slice = if (range == 1) summaries.takeLast(7) else summaries
            val avgKcal = if (slice.isEmpty()) 0 else (slice.sumOf { it.totalCalories } / slice.size)
            val avgP = if (slice.isEmpty()) 0 else (slice.sumOf { it.totalProtein.toDouble() } / slice.size).roundToInt()
            val daysOnCal = slice.count { it.totalCalories in (targets.calories - 200)..(targets.calories + 200) }
            val daysOnProtein = slice.count { it.totalProtein >= targets.proteinG * 0.9f }

            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (range == 1) "Weekly Report" else "30-Day Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Average Calories: $avgKcal kcal/day")
                        Text("Average Protein: $avgP g/day")
                        Text("Days near calorie target: $daysOnCal / ${slice.size}")
                        Text("Days meeting protein goal: $daysOnProtein / ${slice.size}")
                    }
                }
            }
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Calorie Intake Over Time", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        InteractiveBarChart(
                            points = slice.map { ChartPoint(it.date.takeLast(5), it.totalCalories.toFloat()) },
                            unit = "kcal"
                        )
                    }
                }
            }
        }
    }
}
