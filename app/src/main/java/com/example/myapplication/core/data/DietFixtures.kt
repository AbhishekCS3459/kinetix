package com.example.myapplication.core.data

import androidx.compose.runtime.Immutable
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.DietTargets
import com.example.myapplication.core.model.FoodItem
import com.example.myapplication.core.model.FoodSubstitution
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MealSlot

@Immutable
data class QuickFoodOption(
    val id: String,
    val name: String,
    val baseServingLabel: String,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val allergens: List<String> = emptyList(),
)

/**
 * Balanced sample meals whose live computed totals match the daily trainer target:
 * Breakfast (465) + Mid-Morning (530) + Lunch (630) + Pre-Workout (215) + Dinner (605) = 2,445 kcal
 * Target: 2,450 kcal | 155g P | 265g C | 72g F
 * Computed live: 156g P | 263g C | 71g F
 */
object DietFixtures {

    val quickFoods: List<QuickFoodOption> = listOf(
        QuickFoodOption("qf-eggs", "Boiled Eggs", "2 large eggs", 155, 13, 1, 11, listOf("Eggs")),
        QuickFoodOption("qf-yogurt", "Greek Yogurt Bowl", "180 g", 145, 16, 12, 3, listOf("Dairy")),
        QuickFoodOption("qf-shake", "Whey Isolate Shake", "1 scoop (32 g)", 125, 27, 2, 1, listOf("Dairy")),
        QuickFoodOption("qf-paneer", "Grilled Paneer Cubes", "120 g", 240, 20, 4, 16, listOf("Dairy")),
        QuickFoodOption("qf-banana", "Fresh Banana", "1 medium", 105, 1, 27, 0),
        QuickFoodOption("qf-almonds", "Roasted Almonds", "28 g (handful)", 164, 6, 6, 14, listOf("Tree Nuts")),
        QuickFoodOption("qf-rice", "Steamed Basmati Rice", "180 g cooked", 230, 5, 50, 1),
        QuickFoodOption("qf-oats", "Overnight Oats Cup", "220 g", 290, 12, 46, 6, listOf("Gluten")),
    )

    val weeklyAdherencePercent: List<Pair<String, Int>> = listOf(
        "M" to 92,
        "T" to 88,
        "W" to 84,
        "T" to 95,
        "F" to 86,
        "S" to 78,
        "S" to 0,
    )

    val dailySnapshot: DietDailySnapshot = DietDailySnapshot(
        targets = DietTargets(
            caloriesKcal = 2450,
            proteinGrams = 155,
            carbsGrams = 265,
            fatsGrams = 72,
            waterGlasses = 10,
            assignedByTrainer = "Coach Maya Nair",
            updatedLabel = "Updated 2 days ago",
            trainerGuidance = "Focus on hitting at least 30g of protein per main meal and steady hydration before evening training. All plans are trainer guidance, not medical prescriptions.",
        ),
        waterLoggedGlasses = 6,
        meals = listOf(
            MealEntry(
                id = "meal-1",
                slot = MealSlot.BREAKFAST,
                timeLabel = "08:00 AM",
                title = "Protein Berry Oats Bowl",
                summary = "Rolled oats, whey isolate, blueberries & chia seeds",
                trainerNote = "Slow-release carbs to fuel morning recovery.",
                isLogged = true,
                foods = listOf(
                    FoodItem(
                        id = "fd-oats",
                        name = "Rolled Oats with Skim Milk",
                        portion = "70 g dry + 200 ml",
                        kcal = 340,
                        proteinGrams = 14,
                        carbsGrams = 54,
                        fatsGrams = 7,
                        fiberGrams = 7,
                        tags = listOf("Gluten", "Dairy"),
                        prepNote = "Simmer 4 minutes or soak overnight.",
                        substitutions = listOf(
                            FoodSubstitution("sub-quinoa", "Warm Quinoa Flakes", "65 g dry", "Gluten-free swap", -10, 2),
                            FoodSubstitution("sub-sourdough", "Sourdough Toast (2 slices)", "85 g", "Quick morning option", -35, -3),
                        ),
                    ),
                    FoodItem(
                        id = "fd-whey",
                        name = "Whey Protein Isolate",
                        portion = "1 scoop (32 g)",
                        kcal = 125,
                        proteinGrams = 27,
                        carbsGrams = 2,
                        fatsGrams = 1,
                        fiberGrams = 0,
                        tags = listOf("Dairy"),
                        prepNote = "Stir in once oats cool slightly.",
                        substitutions = listOf(
                            FoodSubstitution("sub-greek", "Low-Fat Greek Yogurt", "200 g", "Whole-food dairy swap", 15, -7),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-mid",
                slot = MealSlot.MID_MORNING,
                timeLabel = "10:45 AM",
                title = "Almond Butter Toast & Eggs",
                summary = "Whole-grain toast, 2 boiled eggs & sliced apple",
                trainerNote = "Keeps steady energy between breakfast and lunch.",
                isLogged = true,
                foods = listOf(
                    FoodItem(
                        id = "fd-eggs-toast",
                        name = "Whole-Grain Toast & Almond Butter",
                        portion = "2 slices + 1.5 tbsp",
                        kcal = 375,
                        proteinGrams = 13,
                        carbsGrams = 38,
                        fatsGrams = 19,
                        fiberGrams = 6,
                        tags = listOf("Gluten", "Tree Nuts"),
                        prepNote = "Toast crisp and top lightly with sea salt.",
                        substitutions = listOf(
                            FoodSubstitution("sub-seeds", "Seeded GF Toast + Sunflower Butter", "2 slices", "Nut-free & GF swap", -15, -1),
                        ),
                    ),
                    FoodItem(
                        id = "fd-eggs",
                        name = "Boiled Eggs",
                        portion = "2 large eggs",
                        kcal = 155,
                        proteinGrams = 13,
                        carbsGrams = 1,
                        fatsGrams = 11,
                        fiberGrams = 0,
                        tags = listOf("Eggs"),
                        prepNote = "Hard-boiled 8 minutes.",
                        substitutions = listOf(
                            FoodSubstitution("sub-cottage", "Low-Fat Paneer Cubes", "90 g", "Vegetarian egg-free swap", 20, 2),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-2",
                slot = MealSlot.LUNCH,
                timeLabel = "01:15 PM",
                title = "Chargrilled Chicken & Rice Bowl",
                summary = "Herb chicken breast, jasmine rice & cucumber slaw",
                trainerNote = "Swap rice for millet on lower-activity days.",
                isLogged = true,
                foods = listOf(
                    FoodItem(
                        id = "fd-chicken",
                        name = "Grilled Herb Chicken Breast",
                        portion = "180 g cooked",
                        kcal = 295,
                        proteinGrams = 54,
                        carbsGrams = 0,
                        fatsGrams = 7,
                        fiberGrams = 0,
                        tags = listOf("High Protein"),
                        prepNote = "Rest 3 minutes before slicing.",
                        substitutions = listOf(
                            FoodSubstitution("sub-paneer", "Low-Fat Paneer Tikka", "180 g", "Vegetarian swap", 65, -14),
                            FoodSubstitution("sub-tofu", "Extra-Firm Spiced Tofu", "220 g", "Plant-based swap", -20, -22),
                        ),
                    ),
                    FoodItem(
                        id = "fd-rice",
                        name = "Steamed Jasmine Rice & Slaw",
                        portion = "220 g cooked + 120 g veg",
                        kcal = 335,
                        proteinGrams = 7,
                        carbsGrams = 68,
                        fatsGrams = 4,
                        fiberGrams = 4,
                        tags = listOf("Complex Carb"),
                        prepNote = "Dress cucumber slaw with lime juice.",
                        substitutions = listOf(
                            FoodSubstitution("sub-brown-rice", "Brown Rice Pilaf", "210 g cooked", "Higher fiber option", -15, 1),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-3",
                slot = MealSlot.PRE_WORKOUT,
                timeLabel = "05:00 PM",
                title = "Banana Espresso Energy Snack",
                summary = "Ripe banana, rice cakes & honey drizzle",
                trainerNote = "Eat 45–60 min before Upper Body Power.",
                isLogged = false,
                foods = listOf(
                    FoodItem(
                        id = "fd-banana",
                        name = "Ripe Banana & Rice Cakes",
                        portion = "1 large + 2 cakes",
                        kcal = 215,
                        proteinGrams = 4,
                        carbsGrams = 49,
                        fatsGrams = 1,
                        fiberGrams = 3,
                        tags = listOf("Quick Carb"),
                        prepNote = "Pair with water or black coffee.",
                        substitutions = listOf(
                            FoodSubstitution("sub-dates", "Medjool Dates (3)", "70 g", "Portable pre-workout carb", -15, -2),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-4",
                slot = MealSlot.DINNER,
                timeLabel = "08:30 PM",
                title = "Baked Salmon & Sweet Potato",
                summary = "Omega-rich salmon fillet, roasted wedges & broccoli",
                trainerNote = "Supports overnight recovery and healthy fats.",
                isLogged = false,
                foods = listOf(
                    FoodItem(
                        id = "fd-salmon",
                        name = "Lemon-Garlic Baked Salmon",
                        portion = "170 g fillet",
                        kcal = 355,
                        proteinGrams = 36,
                        carbsGrams = 0,
                        fatsGrams = 22,
                        fiberGrams = 0,
                        tags = listOf("Fish", "Omega-3"),
                        prepNote = "Bake at 200°C for 12–14 minutes.",
                        substitutions = listOf(
                            FoodSubstitution("sub-white-fish", "Grilled White Fish + Olive Oil", "190 g", "Lighter flavor", -45, 2),
                        ),
                    ),
                    FoodItem(
                        id = "fd-sweet-potato",
                        name = "Roasted Sweet Potato & Broccoli",
                        portion = "220 g + 150 g",
                        kcal = 250,
                        proteinGrams = 8,
                        carbsGrams = 51,
                        fatsGrams = 2,
                        fiberGrams = 8,
                        tags = listOf("Fiber"),
                        prepNote = "Mist lightly with olive oil and pepper.",
                        substitutions = emptyList(),
                    ),
                ),
            ),
        ),
    )
}
