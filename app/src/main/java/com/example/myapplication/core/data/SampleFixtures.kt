package com.example.myapplication.core.data

import com.example.myapplication.core.model.AdherencePoint
import com.example.myapplication.core.model.BodyMeasurement
import com.example.myapplication.core.model.DietDailySnapshot
import com.example.myapplication.core.model.DietPreference
import com.example.myapplication.core.model.DietTargets
import com.example.myapplication.core.model.Exercise
import com.example.myapplication.core.model.ExercisePhase
import com.example.myapplication.core.model.ExperienceLevel
import com.example.myapplication.core.model.FitnessGoal
import com.example.myapplication.core.model.FoodItem
import com.example.myapplication.core.model.FoodSubstitution
import com.example.myapplication.core.model.GymBranch
import com.example.myapplication.core.model.MealEntry
import com.example.myapplication.core.model.MealSlot
import com.example.myapplication.core.model.MemberProfile
import com.example.myapplication.core.model.MembershipStatus
import com.example.myapplication.core.model.PersonalRecord
import com.example.myapplication.core.model.ProgressPhoto
import com.example.myapplication.core.model.ProgressSnapshot
import com.example.myapplication.core.model.ScheduleDayStatus
import com.example.myapplication.core.model.Trainer
import com.example.myapplication.core.model.TrainerNote
import com.example.myapplication.core.model.TrainingProgramSummary
import com.example.myapplication.core.model.UnitSystem
import com.example.myapplication.core.model.WeightPoint
import com.example.myapplication.core.model.WorkoutArtKey
import com.example.myapplication.core.model.WorkoutCategory
import com.example.myapplication.core.model.WorkoutPlanItem
import com.example.myapplication.core.model.WorkoutSessionRecord

object SampleFixtures {

    val branches: List<GymBranch> = listOf(
        GymBranch(
            id = "br-indiranagar",
            gymName = "Kinetix Club",
            branchName = "Indiranagar Flagship",
            address = "100 Feet Road, Indiranagar, Bengaluru",
            distanceLabel = "1.2 km",
            openHours = "05:30 AM – 11:00 PM",
            amenities = listOf("Strength Lab", "Turf Zone", "Recovery Sauna", "InBody Scan"),
        ),
        GymBranch(
            id = "br-koramangala",
            gymName = "Kinetix Club",
            branchName = "Koramangala North",
            address = "80 Feet Road, 4th Block, Bengaluru",
            distanceLabel = "3.4 km",
            openHours = "06:00 AM – 10:30 PM",
            amenities = listOf("Olympic Platforms", "HIIT Studio", "Mobility Lounge"),
        ),
        GymBranch(
            id = "br-whitefield",
            gymName = "Kinetix Club",
            branchName = "Whitefield Tech Park",
            address = "EPIP Zone, Brookefield, Bengaluru",
            distanceLabel = "8.1 km",
            openHours = "05:30 AM – 11:00 PM",
            amenities = listOf("Cardio Deck", "Power Racks", "Fuel Bar", "Lockers"),
        ),
    )

    val trainers: List<Trainer> = listOf(
        Trainer(
            id = "tr-maya",
            name = "Coach Maya Nair",
            specialty = "Hypertrophy & Athletic Strength",
            experienceYears = 8,
            bio = "CSCS-certified coach focused on sustainable progressive overload, crisp movement mechanics, and realistic nutrition habits.",
            branchId = "br-indiranagar",
            rating = 4.9f,
            photoKey = "studio",
        ),
        Trainer(
            id = "tr-rohan",
            name = "Coach Rohan Kulkarni",
            specialty = "Metabolic Conditioning & HIIT",
            experienceYears = 6,
            bio = "Former track sprinter helping members build stamina, explosive power, and aerobic recovery.",
            branchId = "br-koramangala",
            rating = 4.8f,
            photoKey = "lower",
        ),
        Trainer(
            id = "tr-tara",
            name = "Coach Tara Verma",
            specialty = "Mobility, Core & Longevity",
            experienceYears = 7,
            bio = "Specializes in joint resilience, posture correction, and pain-free strength progressions.",
            branchId = "br-whitefield",
            rating = 4.9f,
            photoKey = "mobility",
        ),
    )

    val trainerNotes: List<TrainerNote> = listOf(
        TrainerNote(
            id = "note-1",
            trainerName = "Coach Maya Nair",
            timestampLabel = "Today · 07:45 AM",
            category = "Form & Tempo",
            message = "Slow down the lowering phase on Incline DB Press to 3 full seconds today. Keep shoulders packed back and drive smoothly.",
        ),
        TrainerNote(
            id = "note-2",
            trainerName = "Coach Maya Nair",
            timestampLabel = "Yesterday",
            category = "Nutrition Guidance",
            message = "Great protein consistency this week! Try adding 250 ml extra water before your afternoon session for better stamina.",
        ),
    )

    val defaultMember: MemberProfile = MemberProfile(
        id = "mem-101",
        memberCode = "KX-4821",
        fullName = "Aarav Mehta",
        email = "aarav.mehta@example.com",
        phone = "9876543210",
        age = 27,
        heightCm = 178,
        weightKg = 74.6f,
        unitSystem = UnitSystem.METRIC,
        fitnessGoal = FitnessGoal.BUILD_MUSCLE,
        experienceLevel = ExperienceLevel.INTERMEDIATE,
        dietPreferences = setOf(DietPreference.HIGH_PROTEIN),
        allergies = listOf("Peanuts"),
        branch = branches.first(),
        membershipPlanName = "Kinetix Pro · Annual",
        membershipStatus = MembershipStatus.ACTIVE,
        membershipRenewalDate = "18 Aug 2027",
        daysRemaining = 235,
        assignedTrainer = trainers.first(),
        weeklyWorkoutTarget = 5,
        weeklyMinutesTarget = 180,
        onboardingCompleted = false,
    )

    val workouts: List<WorkoutPlanItem> = WorkoutFixtures.plans

    val workoutHistory: List<WorkoutSessionRecord> = listOf(
        WorkoutSessionRecord(
            id = "hist-1",
            workoutId = "wk-mobility-flow",
            workoutTitle = "Core & Mobility Reset",
            completedDateLabel = "Yesterday · 07:10 AM",
            durationMinutes = 29,
            caloriesBurned = 192,
            totalSetsCompleted = 6,
            totalVolumeKg = 0,
            category = WorkoutCategory.MOBILITY,
        ),
        WorkoutSessionRecord(
            id = "hist-2",
            workoutId = "wk-upper-power",
            workoutTitle = "Upper Body Power",
            completedDateLabel = "Thu · 06:40 PM",
            durationMinutes = 50,
            caloriesBurned = 428,
            totalSetsCompleted = 14,
            totalVolumeKg = 4680,
            category = WorkoutCategory.STRENGTH,
        ),
        WorkoutSessionRecord(
            id = "hist-3",
            workoutId = "wk-metcon-hiit",
            workoutTitle = "Neon Turf MetCon",
            completedDateLabel = "Tue · 07:05 AM",
            durationMinutes = 34,
            caloriesBurned = 472,
            totalSetsCompleted = 8,
            totalVolumeKg = 1200,
            category = WorkoutCategory.HIIT,
        ),
    )

    val dietSnapshot: DietDailySnapshot = DietDailySnapshot(
        targets = DietTargets(
            caloriesKcal = 2450,
            proteinGrams = 155,
            carbsGrams = 265,
            fatsGrams = 72,
            waterGlasses = 10,
            assignedByTrainer = "Coach Maya Nair",
            updatedLabel = "Updated 2 days ago",
            trainerGuidance = "Focus on hitting at least 30g of protein per main meal and steady hydration before evening training.",
        ),
        waterLoggedGlasses = 6,
        meals = listOf(
            MealEntry(
                id = "meal-1",
                slot = MealSlot.BREAKFAST,
                timeLabel = "08:00 AM",
                title = "Protein Berry Oats Bowl",
                summary = "Rolled oats, whey isolate, blueberries & chia seeds",
                trainerNote = "Ideal slow-release carbs to fuel morning sessions.",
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
                        tags = listOf("Complex Carb", "Fiber"),
                        prepNote = "Simmer 4 minutes or prep overnight in the fridge.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-quinoa",
                                name = "Warm Quinoa Flakes",
                                portion = "65 g dry",
                                note = "Gluten-free alternative with similar texture",
                                kcalDelta = -10,
                                proteinDelta = 2,
                            ),
                            FoodSubstitution(
                                id = "sub-toast",
                                name = "Sourdough Toast (2 slices)",
                                portion = "85 g",
                                note = "Quick prep option on busy mornings",
                                kcalDelta = -40,
                                proteinDelta = -4,
                            ),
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
                        tags = listOf("High Protein"),
                        prepNote = "Stir in after cooling oats slightly so it blends smoothly.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-greek",
                                name = "Low-Fat Greek Yogurt",
                                portion = "200 g",
                                note = "Whole-food dairy protein swap",
                                kcalDelta = 15,
                                proteinDelta = -7,
                            ),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-2",
                slot = MealSlot.LUNCH,
                timeLabel = "01:15 PM",
                title = "Chargrilled Chicken & Rice Bowl",
                summary = "Herb chicken breast, jasmine rice, cucumber slaw",
                trainerNote = "Season lightly with lemon and olive oil. Swap rice for millet if you prefer higher fiber.",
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
                        tags = listOf("Lean Protein"),
                        prepNote = "Rest 3 minutes before slicing to keep it juicy.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-paneer",
                                name = "Low-Fat Paneer Tikka",
                                portion = "180 g",
                                note = "Vegetarian protein swap",
                                kcalDelta = 65,
                                proteinDelta = -14,
                            ),
                            FoodSubstitution(
                                id = "sub-tofu",
                                name = "Extra-Firm Spiced Tofu",
                                portion = "220 g",
                                note = "Plant-based high-protein swap",
                                kcalDelta = -20,
                                proteinDelta = -22,
                            ),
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
                        tags = listOf("Energy", "Micronutrients"),
                        prepNote = "Toss cucumber & bell pepper slaw with lime juice.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-brown-rice",
                                name = "Brown Rice Pilaf",
                                portion = "210 g cooked",
                                note = "Higher fiber, slower digestion",
                                kcalDelta = -15,
                                proteinDelta = 1,
                            ),
                        ),
                    ),
                ),
            ),
            MealEntry(
                id = "meal-3",
                slot = MealSlot.PRE_WORKOUT,
                timeLabel = "05:00 PM",
                title = "Banana Espresso Energy Snack",
                summary = "Ripe banana, rice cake & light honey drizzle",
                trainerNote = "Have this 45–60 min prior to Upper Body Power for steady pump.",
                isLogged = false,
                foods = listOf(
                    FoodItem(
                        id = "fd-banana",
                        name = "Ripe Banana & Rice Cake",
                        portion = "1 large + 2 cakes",
                        kcal = 215,
                        proteinGrams = 4,
                        carbsGrams = 49,
                        fatsGrams = 1,
                        fiberGrams = 3,
                        tags = listOf("Quick Carb", "Pre-Workout"),
                        prepNote = "Pair with black coffee or water.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-dates",
                                name = "Medjool Dates (3)",
                                portion = "70 g",
                                note = "Compact portable carbohydrate swap",
                                kcalDelta = -15,
                                proteinDelta = -2,
                            ),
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
                trainerNote = "Supports overnight recovery and healthy lipid intake.",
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
                        tags = listOf("Omega-3", "High Protein"),
                        prepNote = "Bake at 200°C for 12–14 minutes.",
                        substitutions = listOf(
                            FoodSubstitution(
                                id = "sub-white-fish",
                                name = "Grilled White Fish + Olive Oil",
                                portion = "190 g + 1 tbsp",
                                note = "Lighter flavor profile",
                                kcalDelta = -45,
                                proteinDelta = 2,
                            ),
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
                        tags = listOf("Fiber", "Recovery"),
                        prepNote = "Lightly mist with olive oil spray and black pepper.",
                        substitutions = emptyList(),
                    ),
                ),
            ),
        ),
    )

    val progressSnapshot: ProgressSnapshot = ProgressSnapshot(
        currentWeightKg = 74.6f,
        startWeightKg = 78.2f,
        targetWeightKg = 72.5f,
        weightHistory = listOf(
            WeightPoint("w1", "W1", 78.2f),
            WeightPoint("w2", "W2", 77.6f),
            WeightPoint("w3", "W3", 77.1f),
            WeightPoint("w4", "W4", 76.4f),
            WeightPoint("w5", "W5", 75.8f),
            WeightPoint("w6", "W6", 75.3f),
            WeightPoint("w7", "W7", 74.9f),
            WeightPoint("w8", "W8", 74.6f),
        ),
        measurements = listOf(
            BodyMeasurement("m-chest", "Chest", 102.4f, 100.8f, "2 days ago"),
            BodyMeasurement("m-waist", "Waist", 81.2f, 84.5f, "2 days ago"),
            BodyMeasurement("m-arms", "Arms (flexed)", 37.8f, 36.9f, "2 days ago"),
            BodyMeasurement("m-thigh", "Thigh", 58.1f, 57.6f, "2 days ago"),
        ),
        weeklyAdherence = listOf(
            AdherencePoint("a1", "M", 50, 92, true),
            AdherencePoint("a2", "T", 34, 88, true),
            AdherencePoint("a3", "W", 0, 81, false),
            AdherencePoint("a4", "T", 52, 95, true),
            AdherencePoint("a5", "F", 29, 86, true),
            AdherencePoint("a6", "S", 40, 78, true),
            AdherencePoint("a7", "S", 0, 70, false),
        ),
        photos = listOf(
            ProgressPhoto("p1", "Dec 24 · Week 8", "Front Pose", "Lighting: studio neutral · Private", true),
            ProgressPhoto("p2", "Dec 10 · Week 6", "Side Profile", "Morning check-in · Private", true),
            ProgressPhoto("p3", "Nov 12 · Week 2", "Front Pose", "Baseline check-in · Private", true),
        ),
        currentStreakDays = 6,
        longestStreakDays = 19,
        monthlySessions = 17,
        dietAdherenceAvgPercent = 87,
    )
}
