package com.nutritrack.app.data.local

import android.content.Context
import com.nutritrack.app.domain.model.Micronutrients
import org.json.JSONObject

object FoodSeedLoader {
    fun loadFromAssets(context: Context): List<FoodEntity> {
        val raw = context.assets.open("foods.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val defaultSource = root.optString("source", "USDA FoodData Central / IFCT-style reference (approximate)")
        val arr = root.getJSONArray("foods")
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val m = o.optJSONObject("micros")
                val micros = if (m != null) {
                    Micronutrients(
                        calciumMg = m.optDouble("ca", 0.0).toFloat(),
                        ironMg = m.optDouble("fe", 0.0).toFloat(),
                        magnesiumMg = m.optDouble("mg", 0.0).toFloat(),
                        potassiumMg = m.optDouble("k", 0.0).toFloat(),
                        sodiumMg = m.optDouble("na", o.optDouble("na", 0.0)).toFloat(),
                        zincMg = m.optDouble("zn", 0.0).toFloat(),
                        phosphorusMg = m.optDouble("p", 0.0).toFloat(),
                        vitaminAMcg = m.optDouble("va", 0.0).toFloat(),
                        vitaminB1Mg = m.optDouble("b1", 0.0).toFloat(),
                        vitaminB2Mg = m.optDouble("b2", 0.0).toFloat(),
                        vitaminB3Mg = m.optDouble("b3", 0.0).toFloat(),
                        vitaminB6Mg = m.optDouble("b6", 0.0).toFloat(),
                        vitaminB9Mcg = m.optDouble("b9", 0.0).toFloat(),
                        vitaminB12Mcg = m.optDouble("b12", 0.0).toFloat(),
                        vitaminCMg = m.optDouble("vc", 0.0).toFloat(),
                        vitaminDMcg = m.optDouble("vd", 0.0).toFloat(),
                        vitaminEMg = m.optDouble("ve", 0.0).toFloat(),
                        vitaminKMcg = m.optDouble("vk", 0.0).toFloat(),
                        saturatedFatG = m.optDouble("sf", 0.0).toFloat(),
                        cholesterolMg = m.optDouble("chol", 0.0).toFloat()
                    )
                } else {
                    Micronutrients(sodiumMg = o.optDouble("na", 0.0).toFloat())
                }

                add(
                    FoodEntity(
                        name = o.getString("name"),
                        category = o.optString("cat", "Other"),
                        mealType = o.optString("meal", "Lunch"),
                        servingSizeLabel = o.optString("serving", "1 serving"),
                        servingGrams = o.optDouble("g", 100.0).toFloat(),
                        calories = o.optInt("kcal", 0),
                        proteinG = o.optDouble("p", 0.0).toFloat(),
                        carbsG = o.optDouble("c", 0.0).toFloat(),
                        fatG = o.optDouble("f", 0.0).toFloat(),
                        fiberG = o.optDouble("fib", 0.0).toFloat(),
                        sugarG = o.optDouble("sug", 0.0).toFloat(),
                        isVegetarian = o.optBoolean("veg", true),
                        isVegan = o.optBoolean("vegan", false),
                        containsEgg = o.optBoolean("egg", false),
                        containsDairy = o.optBoolean("dairy", false),
                        containsGluten = o.optBoolean("gluten", false),
                        containsNuts = o.optBoolean("nuts", false),
                        containsSoy = o.optBoolean("soy", false),
                        isSeafood = o.optBoolean("seafood", false),
                        isMeat = o.optBoolean("meat", false),
                        isApproximate = o.optBoolean("approx", true),
                        provenance = o.optString("src", defaultSource),
                        cuisine = o.optString("cuisine", "General"),
                        prepStyle = o.optString("prep", "Standard"),
                        micros = micros
                    )
                )
            }
        }
    }
}
