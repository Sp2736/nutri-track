package com.nutritrack.app.data.local

import com.nutritrack.app.domain.model.Micronutrients

data class SaladBowlRecipe(
    val id: Int,
    val name: String,
    val group: String,
    val assemblyMinutes: Int,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float,
    val sugarG: Float,
    val micros: Micronutrients,
    val ingredients: List<String>,
    val steps: List<String>,
    val tip: String
)

object SaladBowlCatalog {

    val masterPreps: List<Pair<String, String>> = listOf(
        "Boiled Soya Chunks" to "Boil 1 cup dry chunks in 4 cups salted water for 8–10 min, rinse cold 30 sec, squeeze dry twice (yields ~1.5 cups). Keeps 3 days refrigerated.",
        "Boiled Eggs & Whites" to "Boil, cover off heat 11–12 min, chill 3 min in cold water. Unpeeled eggs keep 5 days.",
        "Curd & Hung Curd Dressing" to "Use fresh low-fat (toned milk) curd, whisk 20–30 sec. For hung curd, strain 1/2 cup through muslin in fridge 1.5–2 hrs (~1/4 cup yield).",
        "Dry-Roasted Peanuts & Seeds" to "Dry-roast raw peanuts 3–4 min on medium-low pan (1–2 min for sunflower/pumpkin seeds). Zero oil.",
        "Chickpeas, Rajma & Moong Sprouts" to "Soak overnight, pressure cook chickpeas (5–6 whistles) or rajma (6–7 whistles) with salt only (no tadka). Steam sprouts 4–5 min.",
        "Oil-Free Green Chutney" to "Blend 1 cup coriander, 1/2 cup mint, 1–2 green chillies, 1 cm ginger, 1 tbsp lemon juice, 1/2 tsp roasted jeera, salt, 3–4 tbsp cold water."
    )

    val bowls: List<SaladBowlRecipe> = listOf(
        SaladBowlRecipe(
            id = 1,
            name = "The Classic Soya Chaat",
            group = "Soya Power Bowls",
            assemblyMinutes = 10,
            calories = 315,
            proteinG = 33f,
            carbsG = 28f,
            fatG = 7f,
            fiberG = 8f,
            sugarG = 6f,
            micros = Micronutrients(
                calciumMg = 290f, ironMg = 4.8f, magnesiumMg = 115f, potassiumMg = 680f,
                sodiumMg = 380f, zincMg = 2.6f, phosphorusMg = 390f, vitaminAMcg = 85f,
                vitaminB1Mg = 0.25f, vitaminB2Mg = 0.38f, vitaminB3Mg = 2.2f, vitaminB6Mg = 0.35f,
                vitaminB9Mcg = 110f, vitaminB12Mcg = 1.1f, vitaminCMg = 22f, vitaminDMcg = 1.1f,
                vitaminEMg = 0.8f, vitaminKMcg = 18f, saturatedFatG = 2.2f, cholesterolMg = 190f
            ),
            ingredients = listOf(
                "1.5 cups boiled soya chunks (360 ml mark, squeezed dry)",
                "1 boiled whole egg, chopped",
                "1/2 cup cucumber, finely diced (120 ml)",
                "1/4 cup onion & tomato combined (60 ml)",
                "1–2 green chillies, finely chopped",
                "1/2 cup low-fat curd, whisked smooth (120 ml)",
                "1/2 tsp chaat masala, juice of 1/2 lemon, salt"
            ),
            steps = listOf(
                "Whisk curd with chaat masala and a pinch of salt.",
                "Combine dry-squeezed soya, cucumber, onion, chilli (add tomato last).",
                "Toss with curd dressing, top with chopped egg and lemon juice."
            ),
            tip = "Squeeze soya completely dry twice so it absorbs the spiced curd instead of watering down."
        ),
        SaladBowlRecipe(
            id = 2,
            name = "Soya Peanut Crunch",
            group = "Soya Power Bowls",
            assemblyMinutes = 10,
            calories = 350,
            proteinG = 31f,
            carbsG = 26f,
            fatG = 12f,
            fiberG = 9f,
            sugarG = 6f,
            micros = Micronutrients(
                calciumMg = 240f, ironMg = 4.6f, magnesiumMg = 140f, potassiumMg = 720f,
                sodiumMg = 260f, zincMg = 2.5f, phosphorusMg = 360f, vitaminAMcg = 460f,
                vitaminB1Mg = 0.28f, vitaminB2Mg = 0.26f, vitaminB3Mg = 4.8f, vitaminB6Mg = 0.32f,
                vitaminB9Mcg = 135f, vitaminB12Mcg = 0.4f, vitaminCMg = 18f, vitaminEMg = 2.2f,
                vitaminKMcg = 48f, saturatedFatG = 2.1f, cholesterolMg = 6f
            ),
            ingredients = listOf(
                "1.5 cups boiled soya chunks (360 ml)",
                "1.5 tbsp dry-roasted peanuts, crushed (~22 ml)",
                "1/2 cup grated carrot (120 ml)",
                "1 cup torn lettuce",
                "1/4 cup hung curd (60 ml)",
                "Juice of 1/2 lemon, salt, crushed black pepper"
            ),
            steps = listOf(
                "Whisk hung curd with lemon, salt, and black pepper (loosen with 1–2 tsp cold water if thick).",
                "Toss soya with dressing, fold in grated carrot.",
                "Serve over lettuce bed and scatter crushed peanuts right before eating."
            ),
            tip = "Use plain dry-roasted peanuts without oil or masala coating."
        ),
        SaladBowlRecipe(
            id = 3,
            name = "Spicy Soya & Sweetcorn",
            group = "Soya Power Bowls",
            assemblyMinutes = 12,
            calories = 250,
            proteinG = 28f,
            carbsG = 27f,
            fatG = 3f,
            fiberG = 7.5f,
            sugarG = 5f,
            micros = Micronutrients(
                calciumMg = 210f, ironMg = 4.1f, magnesiumMg = 110f, potassiumMg = 590f,
                sodiumMg = 290f, zincMg = 2.1f, phosphorusMg = 320f, vitaminAMcg = 95f,
                vitaminB1Mg = 0.24f, vitaminB2Mg = 0.22f, vitaminB3Mg = 2.4f, vitaminB6Mg = 0.29f,
                vitaminB9Mcg = 115f, vitaminB12Mcg = 0.3f, vitaminCMg = 34f, vitaminEMg = 0.6f,
                vitaminKMcg = 14f, saturatedFatG = 0.9f, cholesterolMg = 4f
            ),
            ingredients = listOf(
                "1.5 cups boiled soya chunks (360 ml)",
                "1/4 cup steamed sweetcorn kernels (60 ml)",
                "1/4 cup diced capsicum & onion (60 ml)",
                "1/2 tsp chilli flakes, 1/2 tsp dried oregano",
                "1/4 cup curd dressing (60 ml)",
                "1–2 tbsp water for oil-free sauté, salt"
            ),
            steps = listOf(
                "Heat non-stick pan, sauté onion & capsicum using 1 tbsp water splashes instead of oil.",
                "Toss in soya & corn for 2–3 min until lightly golden; add chilli flakes, oregano, salt.",
                "Cool 2 min off heat, then spoon curd dressing over and serve warm."
            ),
            tip = "Water-sautéing on a hot non-stick pan saves ~40 kcal of oil without losing flavor."
        ),
        SaladBowlRecipe(
            id = 4,
            name = "Soya & Apple Slaw",
            group = "Soya Power Bowls",
            assemblyMinutes = 10,
            calories = 300,
            proteinG = 26f,
            carbsG = 30f,
            fatG = 8f,
            fiberG = 8.5f,
            sugarG = 13f,
            micros = Micronutrients(
                calciumMg = 250f, ironMg = 3.9f, magnesiumMg = 125f, potassiumMg = 640f,
                sodiumMg = 240f, zincMg = 2.3f, phosphorusMg = 340f, vitaminAMcg = 45f,
                vitaminB1Mg = 0.29f, vitaminB2Mg = 0.26f, vitaminB3Mg = 2.1f, vitaminB6Mg = 0.34f,
                vitaminB9Mcg = 105f, vitaminB12Mcg = 0.5f, vitaminCMg = 28f, vitaminEMg = 4.2f,
                vitaminKMcg = 36f, saturatedFatG = 1.4f, cholesterolMg = 6f
            ),
            ingredients = listOf(
                "1.25 cups boiled soya chunks (300 ml)",
                "1/2 crisp apple, small cubes (skin on)",
                "1/2 cup finely shredded cabbage (120 ml)",
                "1 tbsp dry-toasted sunflower seeds",
                "1/2 cup low-fat curd (120 ml)",
                "Black pepper, salt, squeeze of lemon"
            ),
            steps = listOf(
                "Dry-toast sunflower seeds 1–2 min and cool.",
                "Whisk curd with pepper, salt, and lemon juice.",
                "Toss soya, thinly shredded cabbage, and apple; top with seeds and chill 10 min."
            ),
            tip = "Use a crisp, tart apple and chop it last with lemon so it stays crunchy."
        ),
        SaladBowlRecipe(
            id = 5,
            name = "Soya Mint Splash",
            group = "Soya Power Bowls",
            assemblyMinutes = 10,
            calories = 230,
            proteinG = 29f,
            carbsG = 20f,
            fatG = 3f,
            fiberG = 6.5f,
            sugarG = 6f,
            micros = Micronutrients(
                calciumMg = 270f, ironMg = 4.5f, magnesiumMg = 110f, potassiumMg = 610f,
                sodiumMg = 390f, zincMg = 2.1f, phosphorusMg = 330f, vitaminAMcg = 110f,
                vitaminB1Mg = 0.21f, vitaminB2Mg = 0.26f, vitaminB3Mg = 1.8f, vitaminB6Mg = 0.25f,
                vitaminB9Mcg = 115f, vitaminB12Mcg = 0.5f, vitaminCMg = 16f, vitaminKMcg = 22f,
                saturatedFatG = 1.1f, cholesterolMg = 6f
            ),
            ingredients = listOf(
                "1.5 cups boiled soya chunks (360 ml)",
                "1/2 cup cucumber & onion, diced (120 ml)",
                "1/2 cup fresh mint leaves, finely chopped",
                "1/2 cup low-fat curd (120 ml)",
                "1/2 tsp roasted cumin powder, 1/4 tsp black salt"
            ),
            steps = listOf(
                "Whisk curd with roasted jeera, black salt, and chopped mint.",
                "Fold in dry-squeezed soya, cucumber, and onion.",
                "Chill 10 min so the soya absorbs the mint raita dressing."
            ),
            tip = "Lightest soya bowl on the list — zero nuts, seeds, or egg."
        ),
        SaladBowlRecipe(
            id = 6,
            name = "The 3-Egg Volumizer",
            group = "Egg & Lean Paneer Bowls",
            assemblyMinutes = 10,
            calories = 300,
            proteinG = 21f,
            carbsG = 12f,
            fatG = 18f,
            fiberG = 2.5f,
            sugarG = 7f,
            micros = Micronutrients(
                calciumMg = 210f, ironMg = 2.9f, magnesiumMg = 42f, potassiumMg = 490f,
                sodiumMg = 410f, zincMg = 2.1f, phosphorusMg = 360f, vitaminAMcg = 340f,
                vitaminB1Mg = 0.12f, vitaminB2Mg = 0.85f, vitaminB3Mg = 0.5f, vitaminB6Mg = 0.28f,
                vitaminB9Mcg = 95f, vitaminB12Mcg = 2.1f, vitaminCMg = 18f, vitaminDMcg = 3.3f,
                vitaminEMg = 1.7f, vitaminKMcg = 75f, saturatedFatG = 5.4f, cholesterolMg = 560f
            ),
            ingredients = listOf(
                "3 boiled whole eggs, quartered",
                "2 cups torn lettuce (480 ml)",
                "1/2 cup diced cucumber & tomato (120 ml)",
                "1/4 cup thinly sliced onion (60 ml)",
                "1/2 cup low-fat curd (120 ml)",
                "1 tsp plain prepared mustard, black pepper, salt"
            ),
            steps = listOf(
                "Whisk curd, plain mustard, pepper, and salt into a smooth dressing.",
                "Layer lettuce, cucumber, tomato, and onion in a wide bowl.",
                "Arrange quartered eggs on top and spoon dressing over."
            ),
            tip = "Use plain mustard (vinegar + mustard seed), not mayo-based mustard sauce."
        ),
        SaladBowlRecipe(
            id = 7,
            name = "Low-Fat Paneer Tikka Bowl",
            group = "Egg & Lean Paneer Bowls",
            assemblyMinutes = 15,
            calories = 280,
            proteinG = 20f,
            carbsG = 14f,
            fatG = 15f,
            fiberG = 2.5f,
            sugarG = 7f,
            micros = Micronutrients(
                calciumMg = 480f, ironMg = 1.1f, magnesiumMg = 38f, potassiumMg = 340f,
                sodiumMg = 430f, zincMg = 2.2f, phosphorusMg = 380f, vitaminAMcg = 135f,
                vitaminB2Mg = 0.35f, vitaminB6Mg = 0.22f, vitaminB12Mcg = 1.2f,
                vitaminCMg = 48f, saturatedFatG = 7.8f, cholesterolMg = 36f
            ),
            ingredients = listOf(
                "3/4 cup low-fat paneer, 2 cm cubes (180 ml)",
                "1/2 cup capsicum & onion chunks (120 ml)",
                "1/2 cup curd (split: 1/4 cup marinade, 1/4 cup dip)",
                "1 tsp tandoori masala, lemon juice, salt"
            ),
            steps = listOf(
                "Marinate paneer, capsicum, and onion in 1/4 cup curd + tandoori masala + lemon + salt for 20 min.",
                "Sear on a hot dry non-stick tawa 2–3 min per side until golden-charred.",
                "Serve hot with the remaining 1/4 cup spiced curd dip."
            ),
            tip = "Do not overcook low-fat paneer (2–3 min per side keeps it tender)."
        ),
        SaladBowlRecipe(
            id = 8,
            name = "Egg White & Paneer Mix",
            group = "Egg & Lean Paneer Bowls",
            assemblyMinutes = 10,
            calories = 290,
            proteinG = 24f,
            carbsG = 14f,
            fatG = 14f,
            fiberG = 3.0f,
            sugarG = 8f,
            micros = Micronutrients(
                calciumMg = 340f, ironMg = 1.2f, magnesiumMg = 36f, potassiumMg = 440f,
                sodiumMg = 390f, zincMg = 1.5f, phosphorusMg = 310f, vitaminAMcg = 320f,
                vitaminB2Mg = 0.65f, vitaminB12Mcg = 0.9f, vitaminCMg = 8f,
                vitaminKMcg = 12f, saturatedFatG = 7.5f, cholesterolMg = 38f
            ),
            ingredients = listOf(
                "4 boiled egg whites, chopped",
                "1/3 cup regular paneer, diced 1 cm (80 ml)",
                "1/2 cup grated beetroot & carrot (120 ml)",
                "1/4 cup curd (60 ml), 1/2 tsp chaat masala, salt, lemon"
            ),
            steps = listOf(
                "Soak cold paneer cubes in warm water 5 min and drain for soft texture.",
                "Whisk curd with chaat masala and salt.",
                "Toss egg whites, paneer, and carrot with dressing; fold beetroot in last."
            ),
            tip = "Add beetroot right before eating if you want to keep the dressing white."
        ),
        SaladBowlRecipe(
            id = 9,
            name = "The \"Heavy Lunch\" Savior",
            group = "Egg & Lean Paneer Bowls",
            assemblyMinutes = 5,
            calories = 120,
            proteinG = 16f,
            carbsG = 8f,
            fatG = 2f,
            fiberG = 2.0f,
            sugarG = 5f,
            micros = Micronutrients(
                calciumMg = 115f, ironMg = 0.8f, magnesiumMg = 28f, potassiumMg = 410f,
                sodiumMg = 290f, zincMg = 0.4f, phosphorusMg = 135f, vitaminAMcg = 90f,
                vitaminB2Mg = 0.55f, vitaminB12Mcg = 0.4f, vitaminCMg = 14f,
                vitaminKMcg = 42f, saturatedFatG = 0.8f, cholesterolMg = 4f
            ),
            ingredients = listOf(
                "4 boiled egg whites, chopped",
                "1 cup torn lettuce (240 ml)",
                "1/2 cup diced cucumber & tomato (120 ml)",
                "1/4 cup curd (60 ml), 1 tsp lemon juice, 1 green chilli, pepper, salt"
            ),
            steps = listOf(
                "Whisk curd with lemon juice, chopped green chilli, salt, and pepper.",
                "Layer lettuce, cucumber, and tomato; top with egg whites and spoon dressing over."
            ),
            tip = "Ideal light dinner (~120 kcal, 16g protein) after a calorie-dense lunch."
        ),
        SaladBowlRecipe(
            id = 10,
            name = "Sweet & Salty Paneer",
            group = "Egg & Lean Paneer Bowls",
            assemblyMinutes = 8,
            calories = 280,
            proteinG = 17f,
            carbsG = 18f,
            fatG = 15f,
            fiberG = 5.5f,
            sugarG = 9f,
            micros = Micronutrients(
                calciumMg = 330f, ironMg = 1.0f, magnesiumMg = 44f, potassiumMg = 420f,
                sodiumMg = 260f, zincMg = 1.6f, phosphorusMg = 290f, vitaminAMcg = 75f,
                vitaminB3Mg = 2.2f, vitaminB12Mcg = 0.7f, vitaminCMg = 115f,
                vitaminEMg = 1.1f, saturatedFatG = 5.6f, cholesterolMg = 26f
            ),
            ingredients = listOf(
                "1/2 cup low-fat paneer, diced (120 ml)",
                "1/2 firm ripe guava, chopped",
                "1/2 cup cucumber, diced (120 ml)",
                "1 tbsp dry-roasted peanuts, crushed",
                "1/4 cup curd (60 ml), 1/2 tsp chaat masala"
            ),
            steps = listOf(
                "Soak paneer in warm water 5 min if chilled, then drain and dice.",
                "Whisk curd with chaat masala; mix with paneer, guava, and cucumber.",
                "Top with crushed peanuts right before serving."
            ),
            tip = "Pick a firm, fragrant guava so the bowl stays crisp."
        ),
        SaladBowlRecipe(
            id = 11,
            name = "Chickpea (Chana) & Egg",
            group = "Legume & Seed Bowls",
            assemblyMinutes = 8,
            calories = 430,
            proteinG = 23f,
            carbsG = 38f,
            fatG = 18f,
            fiberG = 8.5f,
            sugarG = 6f,
            micros = Micronutrients(
                calciumMg = 165f, ironMg = 4.2f, magnesiumMg = 72f, potassiumMg = 540f,
                sodiumMg = 320f, zincMg = 2.4f, phosphorusMg = 340f, vitaminAMcg = 220f,
                vitaminB2Mg = 0.55f, vitaminB9Mcg = 165f, vitaminB12Mcg = 1.4f,
                vitaminCMg = 15f, vitaminDMcg = 2.2f, saturatedFatG = 4.2f, cholesterolMg = 375f
            ),
            ingredients = listOf(
                "1/2 cup boiled chickpeas (120 ml)",
                "2 boiled whole eggs, halved",
                "1/4 cup onion & tomato, finely chopped (60 ml)",
                "2 tbsp fresh coriander, 1/4 cup curd (60 ml)",
                "1/2 tsp roasted cumin powder, lemon juice, salt"
            ),
            steps = listOf(
                "Lightly mash 4–5 chickpeas so the spiced curd clings evenly.",
                "Whisk curd with roasted cumin, lemon, and salt; toss with chickpeas and veggies.",
                "Top with halved eggs and extra cumin."
            ),
            tip = "Heaviest bowl on the list — swap 1 whole egg for 2 egg whites to lighten it."
        ),
        SaladBowlRecipe(
            id = 12,
            name = "Sprouts & Soya Mix",
            group = "Legume & Seed Bowls",
            assemblyMinutes = 8,
            calories = 220,
            proteinG = 23f,
            carbsG = 25f,
            fatG = 2f,
            fiberG = 8.0f,
            sugarG = 4f,
            micros = Micronutrients(
                calciumMg = 145f, ironMg = 4.1f, magnesiumMg = 95f, potassiumMg = 580f,
                sodiumMg = 250f, zincMg = 2.0f, phosphorusMg = 280f, vitaminAMcg = 65f,
                vitaminB1Mg = 0.25f, vitaminB9Mcg = 185f, vitaminCMg = 24f,
                vitaminKMcg = 38f, saturatedFatG = 0.3f, cholesterolMg = 0f
            ),
            ingredients = listOf(
                "1 cup steamed moong sprouts (240 ml)",
                "1 cup boiled soya chunks (240 ml)",
                "1/2 cup diced cucumber & onion (120 ml)",
                "1 tbsp oil-free green chutney, juice of 1/2 lemon, salt"
            ),
            steps = listOf(
                "Steam or blanch sprouts 4–5 min and cool.",
                "Combine sprouts, soya, cucumber, and onion; toss with green chutney and lemon."
            ),
            tip = "100% dairy-free & vegan high-protein bowl."
        ),
        SaladBowlRecipe(
            id = 13,
            name = "Rajma (Kidney Bean) Salad",
            group = "Legume & Seed Bowls",
            assemblyMinutes = 8,
            calories = 310,
            proteinG = 15f,
            carbsG = 35f,
            fatG = 9f,
            fiberG = 8.0f,
            sugarG = 5f,
            micros = Micronutrients(
                calciumMg = 150f, ironMg = 3.4f, magnesiumMg = 68f, potassiumMg = 590f,
                sodiumMg = 310f, zincMg = 1.6f, phosphorusMg = 260f, vitaminAMcg = 130f,
                vitaminB9Mcg = 140f, vitaminB12Mcg = 0.8f, vitaminCMg = 32f,
                vitaminDMcg = 1.1f, saturatedFatG = 2.4f, cholesterolMg = 190f
            ),
            ingredients = listOf(
                "1/2 cup boiled rajma (120 ml)",
                "1 boiled whole egg, chopped",
                "1/4 cup diced capsicum & onion (60 ml)",
                "1/4 cup curd (60 ml), 1/2 tsp chaat masala, salt, lemon"
            ),
            steps = listOf(
                "Cool boiled rajma (no tadka/oil).",
                "Whisk curd with chaat masala and salt, fold in rajma and veggies.",
                "Top with chopped egg and lemon juice."
            ),
            tip = "If using canned rajma, rinse under running water for 1 minute."
        ),
        SaladBowlRecipe(
            id = 14,
            name = "Boiled Peanut & Egg White",
            group = "Legume & Seed Bowls",
            assemblyMinutes = 8,
            calories = 330,
            proteinG = 21f,
            carbsG = 16f,
            fatG = 19f,
            fiberG = 5.5f,
            sugarG = 5f,
            micros = Micronutrients(
                calciumMg = 65f, ironMg = 2.1f, magnesiumMg = 88f, potassiumMg = 480f,
                sodiumMg = 280f, zincMg = 1.5f, phosphorusMg = 210f, vitaminAMcg = 390f,
                vitaminB2Mg = 0.45f, vitaminB3Mg = 5.5f, vitaminB9Mcg = 95f,
                vitaminCMg = 14f, vitaminEMg = 3.1f, saturatedFatG = 2.6f, cholesterolMg = 0f
            ),
            ingredients = listOf(
                "1/3 cup boiled shelled peanuts (80 ml)",
                "3 boiled egg whites, chopped",
                "1/2 cup grated carrot & cucumber (120 ml)",
                "Juice of 1/2 lemon, 1/4 tsp red chilli powder, salt"
            ),
            steps = listOf(
                "Lightly press grated cucumber in palm to remove excess water.",
                "Toss boiled peanuts, egg whites, carrot, and cucumber with lemon, chilli, and salt."
            ),
            tip = "Zero curd — great dairy-free high-protein option."
        ),
        SaladBowlRecipe(
            id = 15,
            name = "The Fiber Bomb",
            group = "Legume & Seed Bowls",
            assemblyMinutes = 8,
            calories = 350,
            proteinG = 14f,
            carbsG = 42f,
            fatG = 12f,
            fiberG = 11.5f,
            sugarG = 9f,
            micros = Micronutrients(
                calciumMg = 140f, ironMg = 3.8f, magnesiumMg = 145f, potassiumMg = 640f,
                sodiumMg = 240f, zincMg = 2.4f, phosphorusMg = 290f, vitaminAMcg = 35f,
                vitaminB9Mcg = 175f, vitaminCMg = 28f, vitaminKMcg = 42f,
                saturatedFatG = 2.4f, cholesterolMg = 5f
            ),
            ingredients = listOf(
                "1/2 cup boiled chickpeas (120 ml)",
                "1/2 cup grated beetroot (120 ml)",
                "1/2 cup finely shredded cabbage (120 ml)",
                "1 tbsp dry-toasted pumpkin seeds",
                "1/4 cup curd (60 ml), freshly crushed black pepper, salt"
            ),
            steps = listOf(
                "Dry-toast pumpkin seeds 1–2 min until they puff and pop; cool.",
                "Whisk curd with black pepper and salt, fold in chickpeas, cabbage, and beetroot.",
                "Top with pumpkin seeds just before eating."
            ),
            tip = "Mix beetroot in last if you want to avoid turning the curd pink."
        )
    )

    fun toFoodEntity(bowl: SaladBowlRecipe): FoodEntity = FoodEntity(
        name = bowl.name,
        category = "Salad Bowls",
        mealType = "Dinner",
        servingSizeLabel = "1 bowl (${bowl.assemblyMinutes} min)",
        servingGrams = 300f,
        calories = bowl.calories,
        proteinG = bowl.proteinG,
        carbsG = bowl.carbsG,
        fatG = bowl.fatG,
        fiberG = bowl.fiberG,
        sugarG = bowl.sugarG,
        isVegetarian = !bowl.name.contains("Egg", true) && !bowl.name.contains("Chaat", true) && !bowl.name.contains("Rajma", true) && !bowl.name.contains("Volumizer", true) && !bowl.name.contains("Heavy Lunch", true),
        isVegan = bowl.id == 12,
        containsEgg = bowl.id in listOf(1, 6, 8, 9, 11, 13, 14),
        containsDairy = bowl.id !in listOf(12, 14),
        containsNuts = bowl.id in listOf(2, 10, 14),
        containsSoy = bowl.id in listOf(1, 2, 3, 4, 5, 12),
        isApproximate = true,
        provenance = "Oil-free high-protein salad bowl (USDA/IFCT estimate)",
        micros = bowl.micros
    )
}
