package com.vytriq.fitness

// Meal questionnaire (11 questions), recipe library and the rule-based meal planner.
// Plans are built on the device from the user's answers. They are not AI output.
// Recipes are written for 2 servings. Allergy and dislike filters match allergen tags plus
// text in recipe names and ingredients, so they are a safety aid, not a guarantee.

val countryOptions: List<String> = listOf(
    "Afghanistan", "Argentina", "Australia", "Austria", "Bangladesh", "Belgium", "Brazil", "Canada", "Chile", "China",
    "Colombia", "Denmark", "Egypt", "Ethiopia", "Finland", "France", "Germany", "Ghana", "Greece", "Hong Kong",
    "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel", "Italy", "Japan",
    "Jordan", "Kenya", "Malaysia", "Mexico", "Morocco", "Nepal", "Netherlands", "New Zealand", "Nigeria", "Norway",
    "Pakistan", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Saudi Arabia", "Singapore",
    "South Africa", "South Korea", "Spain", "Sri Lanka", "Sweden", "Switzerland", "Thailand", "Turkey", "Ukraine", "United Arab Emirates",
    "United Kingdom", "United States", "Vietnam"
)

val mealQuestions: List<WorkoutQuestion> = listOf(
    WorkoutQuestion("q1", "How old are you?", QKind.Number, hint = "Enter your age. Reuses your profile age when available."),
    WorkoutQuestion("q2", "Which country do you live in?", QKind.Search, countryOptions, hint = "Search and select a country. This helps identify locally available foods."),
    WorkoutQuestion("q3", "Which state or region are you from?", QKind.Choice, listOf("Tamil Nadu", "Kerala", "Karnataka", "Andhra Pradesh", "Telangana", "Other"), hint = "Choose Other to type your state or region.", detailKey = "q3_detail", detailTriggers = setOf("Other")),
    WorkoutQuestion("q4", "What would you like your meal plan to support?", QKind.Choice, listOf("General health", "Better energy and stamina", "Muscle development", "Sports performance", "Balanced eating habits")),
    WorkoutQuestion("q5", "What is your dietary preference?", QKind.Choice, listOf("Vegetarian", "Eggetarian", "Non-vegetarian", "Vegan", "No preference")),
    WorkoutQuestion("q6", "Which cuisine do you prefer?", QKind.Multi, listOf("South Indian", "North Indian", "Continental", "Mediterranean", "Asian", "Mixed"), hint = "Select all that apply."),
    WorkoutQuestion("q7", "Are there any foods you dislike or prefer to avoid?", QKind.Text, optional = true, hint = "Optional. For example: mushrooms."),
    WorkoutQuestion("q8", "Do you have any food allergies or dietary restrictions?", QKind.Multi, listOf("No known allergies", "Lactose intolerance", "Gluten-related restriction", "Nut allergy", "Other allergies", "Other dietary restrictions"), hint = "Allergies are important safety information. Select all that apply.", detailKey = "q8_detail", detailTriggers = setOf("Other allergies", "Other dietary restrictions"), exclusive = "No known allergies"),
    WorkoutQuestion("q9", "How many meals do you usually prefer in a day?", QKind.Choice, listOf("2 meals", "3 meals", "4 meals", "5 or more meals")),
    WorkoutQuestion("q10", "What is your usual meal schedule?", QKind.Choice, listOf("Breakfast, lunch and dinner", "Breakfast, lunch, snacks and dinner", "Irregular schedule", "Custom schedule")),
    WorkoutQuestion("q11", "What kind of meals work best for you?", QKind.Multi, listOf("Home-cooked meals", "Budget-friendly meals", "Quick-to-prepare meals", "More variety", "Easy-to-carry meals", "Combination"), hint = "Select all that apply.")
)

data class Recipe(
    val name: String,
    val cuisine: String,
    val diet: String,             // vegan, vegetarian, eggetarian, nonveg
    val meals: List<String>,      // Breakfast, Lunch, Snack, Dinner
    val allergens: Set<String>,   // dairy, gluten, nuts, eggs, soy, sesame
    val tags: Set<String>,        // budget, quick, carry, home, balanced, variety
    val minutes: Int,
    val ingredients: List<String>,
    val steps: List<String>,
    val subs: List<String>
)

data class PlannedMeal(val slot: String, val recipe: Recipe?, val note: String)
data class MealDay(val label: String, val meals: List<PlannedMeal>)
data class MealPlan(val days: List<MealDay>, val summary: String, val goalNote: String, val regional: List<String>, val safety: List<String>, val groceries: List<String>)

val fuelCategories: List<String> = listOf(
    "South Indian", "North Indian", "Continental", "Mediterranean", "Asian",
    "Vegetarian", "Vegan", "Eggetarian", "Non-vegetarian",
    "Balanced", "Quick", "Budget"
)

fun dietLabel(diet: String): String = when (diet) {
    "vegan" -> "Vegan"
    "vegetarian" -> "Vegetarian"
    "eggetarian" -> "Eggetarian"
    else -> "Non-vegetarian"
}

private val dietRank = mapOf("vegan" to 0, "vegetarian" to 1, "eggetarian" to 2, "nonveg" to 3)

private val southStates = setOf("Tamil Nadu", "Kerala", "Karnataka", "Andhra Pradesh", "Telangana")

private val recipes: List<Recipe> = listOf(
    Recipe("Idli with sambar", "South Indian", "vegan", listOf("Breakfast"), emptySet(), setOf("budget", "home", "balanced"), 45,
        listOf("1 cup idli rice", "1/2 cup whole urad dal", "1/2 tsp fenugreek seeds", "Salt", "1/2 cup toor dal", "1 small onion", "1 tomato", "1 tbsp sambar powder", "Small piece of tamarind", "Mustard seeds, curry leaves and 1 tsp oil"),
        listOf("Soak the rice for 4 hours and the urad dal with the fenugreek for 4 hours. Grind each to a smooth batter, mix, add salt and ferment overnight.", "Grease idli moulds and steam for about 10 minutes until a toothpick comes out clean.", "Cook the toor dal until soft. Simmer the onion, tomato, tamarind water and sambar powder, add the dal, then temper with mustard seeds and curry leaves."),
        listOf("Ready-made idli batter also works. Check the label for dairy or gluten additives.", "Rice and lentils only, so this is dairy-free and gluten-free as written.")),
    Recipe("Plain dosa with coconut chutney", "South Indian", "vegan", listOf("Breakfast", "Dinner"), emptySet(), setOf("budget", "home"), 40,
        listOf("1 cup dosa rice", "1/3 cup urad dal", "Salt", "Oil for the pan", "1/2 cup grated coconut", "1 green chilli", "Small piece of ginger", "Mustard seeds and curry leaves for tempering"),
        listOf("Soak the rice and urad dal separately for 4 hours. Grind to a batter, add salt and ferment for 8 hours.", "Spread a ladle of batter thinly on a hot pan, drizzle a little oil and cook until crisp at the edges.", "Blend coconut, chilli, ginger and salt with a little water. Temper with mustard seeds and curry leaves."),
        listOf("Coconut is sometimes listed as a tree nut. If you have a nut allergy, check with a professional first.", "Gluten-free as written.")),
    Recipe("Vegetable upma", "South Indian", "vegan", listOf("Breakfast"), setOf("gluten", "nuts"), setOf("quick", "budget", "home"), 25,
        listOf("1 cup coarse rava (semolina)", "1 onion", "1 carrot, diced", "1/2 cup peas", "1 green chilli", "1 tsp mustard seeds", "8 curry leaves", "10 cashews (optional)", "2 cups water", "1 tbsp oil", "Salt"),
        listOf("Dry-roast the rava in a pan for 3 minutes until fragrant, then set aside.", "Heat the oil, add mustard seeds, curry leaves, cashews and chilli. Add the onion, carrot and peas and cook for 3 minutes.", "Add water and salt, bring to a boil, stir in the rava, cover for 3 minutes and fluff with a fork."),
        listOf("Gluten-free: use rice rava or make poha instead.", "Nut-free: leave out the cashews.")),
    Recipe("Poha with peanuts", "North Indian", "vegan", listOf("Breakfast", "Snack"), setOf("nuts"), setOf("quick", "budget"), 20,
        listOf("1.5 cups thick poha (flattened rice)", "1 onion", "1 small potato, diced (optional)", "2 tbsp peanuts", "1 green chilli", "1/2 tsp turmeric", "1 tsp mustard seeds", "Curry leaves", "1 tbsp oil", "Lemon and coriander to finish", "Salt"),
        listOf("Rinse the poha briefly in a sieve, drain well and rest for 5 minutes.", "Temper the mustard seeds, peanuts and curry leaves in oil. Cook the onion and potato until soft, then add the turmeric.", "Add the poha and salt and stir gently for 3 minutes. Finish with lemon and coriander."),
        listOf("No peanuts: use roasted chana or sunflower seeds.", "Naturally gluten-free as written.")),
    Recipe("Oats porridge with banana", "Continental", "vegetarian", listOf("Breakfast"), setOf("dairy", "gluten", "nuts"), setOf("quick", "balanced", "home"), 10,
        listOf("1/2 cup rolled oats", "1 cup milk", "1 banana, sliced", "1 tbsp chopped nuts (optional)", "Pinch of cinnamon"),
        listOf("Simmer the oats in the milk for 5 minutes, stirring.", "Top with the banana, nuts if using, and a pinch of cinnamon."),
        listOf("Lactose: use oat, soy or almond milk and check the label.", "Gluten: use certified gluten-free oats.", "Nut-free: leave out the nuts.")),
    Recipe("Masala omelette with toast", "North Indian", "eggetarian", listOf("Breakfast"), setOf("eggs", "gluten"), setOf("quick", "balanced"), 12,
        listOf("2 eggs", "1 small onion, finely chopped", "1 tomato, finely chopped", "1 green chilli, chopped", "Coriander", "1/4 tsp turmeric", "Salt", "1 tsp oil", "2 slices whole-wheat bread"),
        listOf("Whisk the eggs with the vegetables, spices and salt.", "Cook in hot oil on medium heat and fold once set.", "Serve with the toast."),
        listOf("Egg-free: use a chickpea flour batter instead.", "Gluten-free: use gluten-free bread.")),
    Recipe("Avocado toast with boiled egg", "Continental", "eggetarian", listOf("Breakfast"), setOf("eggs", "gluten"), setOf("quick", "balanced"), 10,
        listOf("2 slices whole-wheat bread", "1/2 avocado", "1 egg, boiled", "Lemon juice", "Chilli flakes", "Salt"),
        listOf("Toast the bread.", "Mash the avocado with lemon juice and salt. Spread on the toast.", "Top with sliced egg and chilli flakes."),
        listOf("Gluten-free: use gluten-free bread.", "Egg-free: top with chickpeas instead.")),
    Recipe("Greek yogurt bowl with fruit", "Mediterranean", "vegetarian", listOf("Breakfast", "Snack"), setOf("dairy"), setOf("quick", "balanced"), 5,
        listOf("1 cup plain yogurt", "1 banana or a handful of berries", "1 tsp honey (optional)", "1 tbsp oats (optional)"),
        listOf("Spoon the yogurt into a bowl.", "Top with fruit, honey and oats if using."),
        listOf("Dairy-free: use plant-based yogurt and check the label.")),
    Recipe("Paneer bhurji with roti", "North Indian", "vegetarian", listOf("Breakfast", "Lunch", "Dinner"), setOf("dairy", "gluten"), setOf("balanced", "variety"), 25,
        listOf("150 g paneer, crumbled", "1 onion", "1 tomato", "1 green chilli", "1/2 tsp cumin seeds", "1/2 tsp turmeric", "1 tsp garam masala", "1 tbsp oil", "Coriander", "4 whole-wheat rotis"),
        listOf("Heat the oil and fry the cumin, onion and chilli until golden.", "Add the tomato, turmeric and salt and cook down.", "Add the paneer and garam masala and stir for 3 minutes. Serve with the rotis."),
        listOf("Dairy-free: use crumbled firm tofu with a pinch of black salt.", "Gluten-free: serve with rice.")),
    Recipe("Chole with rice", "North Indian", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("balanced", "budget", "home"), 60,
        listOf("1 cup dried chickpeas, soaked overnight (or 2 cans, drained)", "1 onion", "2 tomatoes", "1 tbsp ginger-garlic paste", "1 tbsp chole masala", "1/2 tsp turmeric", "1 tbsp oil", "1 cup rice", "Salt"),
        listOf("Cook the chickpeas with salt until soft, or simmer until tender.", "Fry the onion until golden, then add the ginger-garlic paste, tomatoes and spices.", "Add the chickpeas and some cooking water. Simmer for 15 minutes and serve with steamed rice."),
        listOf("Less oil: the flavour comes mostly from the spices.")),
    Recipe("Rajma with rice", "North Indian", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("balanced", "budget", "home"), 70,
        listOf("1 cup dried kidney beans, soaked overnight", "1 onion", "2 tomatoes", "1 tbsp ginger-garlic paste", "1 tsp cumin seeds", "1 tsp rajma masala", "1/2 tsp turmeric", "1 tbsp oil", "1 cup rice", "Salt"),
        listOf("Cook the beans until soft.", "Fry the cumin and onion, add the ginger-garlic paste, tomatoes and spices.", "Add the beans and simmer for 20 minutes. Serve with rice."),
        listOf("Quicker: use canned kidney beans, drained and rinsed.")),
    Recipe("Dal with rice", "South Indian", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("budget", "home", "balanced"), 35,
        listOf("1/2 cup toor dal", "1 tomato", "1/2 tsp turmeric", "1 cup rice", "1 tsp mustard seeds", "1 dried red chilli", "1 garlic clove, sliced", "Curry leaves", "1 tbsp oil", "Salt"),
        listOf("Pressure-cook the dal with turmeric and tomato until soft. Mash and simmer with salt.", "Heat the oil and temper with mustard seeds, chilli, garlic and curry leaves. Pour over the dal.", "Serve with rice."),
        listOf("More protein: add a handful of cooked moong dal.")),
    Recipe("Lemon rice", "South Indian", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("quick", "budget", "carry"), 20,
        listOf("2 cups cooked rice, cooled", "1 lemon, juiced", "1 tsp mustard seeds", "1 tsp chana dal", "1 green chilli", "8 curry leaves", "1/4 tsp turmeric", "1 tbsp oil", "Salt"),
        listOf("Heat the oil and temper the mustard seeds, chana dal, chilli and curry leaves until the dal turns golden.", "Add the turmeric, then the rice, salt and lemon juice. Stir well and serve."),
        listOf("Add roasted peanuts only if you do not have a nut allergy.")),
    Recipe("Vegetable pulao", "North Indian", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("home", "balanced", "variety"), 35,
        listOf("1 cup basmati rice, rinsed", "1/2 cup peas", "1 carrot, diced", "1/2 cup green beans, chopped", "1 onion", "1 tsp cumin seeds", "2 cloves", "1 cinnamon stick", "1 bay leaf", "1 tbsp oil", "2 cups water", "Salt"),
        listOf("Heat the oil and fry the whole spices and cumin.", "Cook the onion until golden, then add the vegetables for 3 minutes.", "Add the rice and stir for 2 minutes. Add water and salt, cover and cook on low for 15 minutes."),
        listOf("More protein: add chickpeas.")),
    Recipe("Chicken curry with rice", "South Indian", "nonveg", listOf("Lunch", "Dinner"), emptySet(), setOf("balanced", "home"), 45,
        listOf("300 g chicken pieces, skinless", "1 onion", "2 tomatoes", "1 tbsp ginger-garlic paste", "2 tsp curry powder or chicken masala", "1/2 tsp turmeric", "1 tbsp oil", "8 curry leaves", "1 cup rice", "Salt"),
        listOf("Heat the oil and fry the curry leaves and onion until golden.", "Add the ginger-garlic paste, tomatoes and spices.", "Add the chicken, cover and cook for 20 minutes. Serve with rice."),
        listOf("Vegetarian: use paneer or chickpeas instead.")),
    Recipe("Kerala fish curry with rice", "South Indian", "nonveg", listOf("Lunch", "Dinner"), emptySet(), setOf("balanced"), 35,
        listOf("300 g firm white fish, cut into pieces", "1/2 cup grated coconut", "1 tsp chilli powder", "1/2 tsp turmeric", "1 tsp coriander powder", "Small piece of tamarind or 2 kokum", "1 onion", "1 tsp mustard seeds", "Curry leaves", "1 tbsp coconut oil or oil", "1 cup rice", "Salt"),
        listOf("Grind the coconut with the chilli, coriander and turmeric to a paste.", "Simmer tamarind water with salt, then add the paste and the onion.", "Add the fish and cook gently for 8 minutes. Temper mustard seeds and curry leaves in oil and pour on top. Serve with rice."),
        listOf("Coconut-free: use a tomato base instead.")),
    Recipe("Egg curry with chapati", "North Indian", "eggetarian", listOf("Lunch", "Dinner"), setOf("eggs", "gluten"), setOf("balanced"), 30,
        listOf("4 eggs, hard-boiled", "1 onion", "2 tomatoes", "1 tbsp ginger-garlic paste", "1 tsp garam masala", "1/2 tsp chilli powder", "1/2 tsp turmeric", "1 tbsp oil", "4 whole-wheat chapatis"),
        listOf("Boil and halve the eggs.", "Fry the onion, add the ginger-garlic paste and tomatoes, then the spices and a little water.", "Add the eggs and simmer for 5 minutes. Serve with chapati."),
        listOf("Egg-free: use chickpea curry instead.", "Gluten-free: serve with rice.")),
    Recipe("Chicken and vegetable stir-fry with rice", "Asian", "nonveg", listOf("Lunch", "Dinner"), setOf("soy", "gluten"), setOf("quick", "balanced"), 25,
        listOf("250 g chicken breast, sliced", "1 bell pepper", "1 carrot, thinly sliced", "1 cup broccoli florets", "2 garlic cloves", "1 tsp grated ginger", "1 tbsp soy sauce", "1 tsp oil", "1 cup cooked rice"),
        listOf("Stir-fry the chicken in hot oil until cooked through. Remove.", "Stir-fry the garlic, ginger and vegetables for 3 to 4 minutes.", "Return the chicken, add the soy sauce and serve over rice."),
        listOf("Gluten-free: use tamari.", "Soy-free: use coconut aminos.")),
    Recipe("Tofu vegetable stir-fry with rice", "Asian", "vegan", listOf("Lunch", "Dinner"), setOf("soy", "gluten"), setOf("quick", "balanced", "variety"), 25,
        listOf("200 g firm tofu, cubed and pressed", "1 bell pepper", "1 carrot", "1 cup broccoli", "2 garlic cloves", "1 tsp grated ginger", "1 tbsp soy sauce", "1 tsp oil", "1 cup cooked rice"),
        listOf("Pan-fry the tofu until golden. Remove.", "Stir-fry the vegetables, garlic and ginger.", "Return the tofu, add the soy sauce and serve with rice."),
        listOf("Gluten-free: use tamari.")),
    Recipe("Egg fried rice", "Asian", "eggetarian", listOf("Lunch", "Dinner"), setOf("eggs", "soy", "gluten"), setOf("quick", "budget"), 20,
        listOf("2 cups cooked rice (day-old is best)", "2 eggs", "1 carrot, diced", "1/2 cup peas", "2 spring onions", "1 garlic clove", "1 tbsp soy sauce", "1 tsp oil"),
        listOf("Scramble the eggs and set aside.", "Stir-fry the garlic, carrot and peas for 2 minutes. Add the rice and stir-fry on high heat.", "Add the soy sauce, the eggs and the spring onions. Serve hot."),
        listOf("Gluten-free: use tamari.")),
    Recipe("Hummus with pita and cucumber", "Mediterranean", "vegan", listOf("Lunch", "Snack"), setOf("sesame", "gluten"), setOf("quick", "balanced", "carry"), 15,
        listOf("1 can chickpeas, drained (keep 2 tbsp liquid)", "2 tbsp tahini", "1 lemon, juiced", "1 garlic clove", "2 tbsp olive oil", "Salt", "1 whole-wheat pita", "1 cucumber, sliced", "1 tomato, diced"),
        listOf("Blend the chickpeas, tahini, lemon, garlic and reserved liquid until smooth. Season with salt.", "Serve with the pita, cucumber and tomato."),
        listOf("Sesame-free: use sunflower seed butter instead of tahini and check the label.", "Gluten-free: serve with cucumber sticks.")),
    Recipe("Chickpea and cucumber salad", "Mediterranean", "vegan", listOf("Lunch", "Snack"), emptySet(), setOf("quick", "budget", "carry", "balanced"), 10,
        listOf("1 can chickpeas, drained", "1 cucumber, diced", "1 tomato, diced", "1/4 red onion, finely sliced", "Parsley", "1 tbsp olive oil", "1 lemon, juiced", "Salt and pepper"),
        listOf("Combine all the vegetables and the chickpeas.", "Dress with olive oil, lemon, salt and pepper, and toss."),
        listOf("Add crumbled feta for a dairy version (not vegan).")),
    Recipe("Red lentil soup", "Mediterranean", "vegan", listOf("Lunch", "Dinner"), emptySet(), setOf("budget", "home", "balanced"), 30,
        listOf("1/2 cup red lentils, rinsed", "1 carrot", "1 onion", "1 garlic clove", "1 tsp cumin", "1 tbsp olive oil", "3 cups water or vegetable stock", "Juice of 1/2 lemon", "Salt"),
        listOf("Sauté the onion, carrot, garlic and cumin in the oil for 5 minutes.", "Add the lentils and water and simmer for 20 minutes until soft. Blend if you like.", "Stir in the lemon juice and salt."),
        listOf("Gluten-free: use a stock labelled gluten-free.")),
    Recipe("Grilled chicken salad", "Continental", "nonveg", listOf("Lunch", "Dinner"), emptySet(), setOf("balanced", "quick", "carry"), 25,
        listOf("200 g chicken breast", "2 cups mixed salad leaves", "1 cucumber", "1 tomato", "1/2 avocado (optional)", "1 tbsp olive oil", "1 lemon, juiced", "Salt and pepper"),
        listOf("Season and grill the chicken for about 6 minutes each side until cooked through. Rest, then slice.", "Toss the leaves and vegetables with the oil, lemon, salt and pepper.", "Top with the chicken."),
        listOf("Vegetarian: use chickpeas or tofu instead.")),
    Recipe("Roasted chana", "North Indian", "vegan", listOf("Snack"), emptySet(), setOf("budget", "carry", "quick"), 10,
        listOf("1 cup cooked chickpeas, drained and dried well", "1/2 tsp chaat masala", "Pinch of salt", "1 tsp oil (optional)"),
        listOf("Pat the chickpeas very dry.", "Roast in a dry pan or at 200 C for 20 to 25 minutes until crisp.", "Toss with the chaat masala and salt while warm."),
        listOf("Use canned chickpeas, drained and dried thoroughly.")),
    Recipe("Sprouts chaat", "North Indian", "vegan", listOf("Snack", "Lunch"), emptySet(), setOf("budget", "quick"), 10,
        listOf("1 cup mixed sprouts", "1 small onion", "1 tomato", "1 cucumber", "Chaat masala", "Lemon", "Coriander"),
        listOf("Chop the onion, tomato and cucumber finely.", "Mix with the sprouts, chaat masala, lemon and coriander."),
        listOf("Use boiled chickpeas instead of sprouts.")),
    Recipe("Banana with peanut butter", "Continental", "vegan", listOf("Snack", "Breakfast"), setOf("nuts"), setOf("quick", "carry", "budget"), 3,
        listOf("1 banana", "1 tbsp peanut butter, no added sugar"),
        listOf("Slice the banana and serve with the peanut butter."),
        listOf("Nut-free: use sunflower seed butter and check the label.")),
    Recipe("Boiled eggs with fruit", "Continental", "eggetarian", listOf("Snack"), setOf("eggs"), setOf("quick", "carry", "balanced"), 12,
        listOf("2 eggs", "1 apple or orange", "Pinch of salt and pepper"),
        listOf("Boil the eggs for 9 minutes, cool in cold water and peel.", "Serve with the fruit."),
        listOf("Vegetarian: use roasted chana instead."))
)

// Dishes for the Explore screen, by category label.
fun recipesForCategory(label: String): List<Recipe> = recipes.filter { r ->
    when (label) {
        "Vegetarian" -> (dietRank[r.diet] ?: 3) <= 1
        "Vegan" -> r.diet == "vegan"
        "Eggetarian" -> (dietRank[r.diet] ?: 3) <= 2
        "Non-vegetarian" -> r.diet == "nonveg"
        "Balanced" -> "balanced" in r.tags
        "Quick" -> "quick" in r.tags
        "Budget" -> "budget" in r.tags
        else -> r.cuisine == label
    }
}

fun allergenLine(r: Recipe): String =
    if (r.allergens.isEmpty()) "No listed allergens. Check labels anyway." else "Contains: " + r.allergens.sorted().joinToString(", ")

private fun mealSlots(count: String, schedule: String): List<String> {
    val base = when (count) {
        "2 meals" -> listOf("Lunch", "Dinner")
        "4 meals" -> listOf("Breakfast", "Lunch", "Snack", "Dinner")
        "5 or more meals" -> listOf("Breakfast", "Lunch", "Snack", "Dinner", "Snack")
        else -> listOf("Breakfast", "Lunch", "Dinner")
    }
    return if (schedule.contains("snacks") && "Snack" !in base) base.toMutableList().apply { add(size - 1, "Snack") } else base
}

// Words of 3+ letters from free text. Short words are dropped to avoid false matches.
private fun wordsOf(text: String): List<String> =
    text.lowercase().split(' ', ',', '.', ';', '/', '\n', '(', ')').map { it.trim() }.filter { it.length >= 3 }

// Builds a 7-day plan from the saved answers. Deterministic: the same answers give the same plan.
// Rule-based, not AI. Cuisine is preferred; if no dish matches it, the other filters still apply.
fun buildMealPlan(a: Map<String, String>): MealPlan {
    val dietChoice = a["q5"].orEmpty()
    val userRank = when (dietChoice) { "Vegan" -> 0; "Vegetarian" -> 1; "Eggetarian" -> 2; else -> 3 }
    val cuisines = a["q6"].orEmpty().split("|").filter { it.isNotBlank() && it != "Mixed" }.toSet()
    val allergies = a["q8"].orEmpty().split("|").filter { it.isNotBlank() }.toSet()
    val blockedAllergens = buildSet {
        if ("Lactose intolerance" in allergies) add("dairy")
        if ("Gluten-related restriction" in allergies) add("gluten")
        if ("Nut allergy" in allergies) add("nuts")
    }
    val avoidWords = (wordsOf(a["q8_detail"].orEmpty()) + wordsOf(a["q7"].orEmpty())).toSet()
    val slots = mealSlots(a["q9"].orEmpty(), a["q10"].orEmpty())
    val prefTags = a["q11"].orEmpty().split("|").mapNotNull {
        when (it) {
            "Budget-friendly meals" -> "budget"
            "Quick-to-prepare meals" -> "quick"
            "Easy-to-carry meals" -> "carry"
            "Home-cooked meals" -> "home"
            "More variety" -> "variety"
            else -> null
        }
    }
    val country = a["q2"].orEmpty()
    val region = a["q3"].orEmpty().let { if (it == "Other") a["q3_detail"].orEmpty().ifBlank { "Other" } else it }
    val isSouth = a["q3"].orEmpty() in southStates

    fun allowed(r: Recipe, slot: String, useCuisine: Boolean): Boolean {
        if (slot !in r.meals) return false
        if ((dietRank[r.diet] ?: 3) > userRank) return false
        if (useCuisine && cuisines.isNotEmpty() && r.cuisine !in cuisines) return false
        if (r.allergens.any { it in blockedAllergens }) return false
        val text = (r.name + " " + r.ingredients.joinToString(" ")).lowercase()
        if (avoidWords.any { text.contains(it) }) return false
        return true
    }
    fun score(r: Recipe): Int =
        prefTags.count { it in r.tags } * 2 + (if (r.cuisine == "South Indian" && isSouth) 1 else 0)

    val days = (0 until 7).map { d ->
        val meals = slots.mapIndexed { s, slot ->
            val pool = recipes.filter { allowed(it, slot, true) }.ifEmpty { recipes.filter { allowed(it, slot, false) } }
            val candidates = pool.sortedByDescending { score(it) }
            if (candidates.isEmpty()) {
                PlannedMeal(slot, null, "No dish matches every filter yet. Try adding a cuisine or relaxing a dislike.")
            } else {
                PlannedMeal(slot, candidates[(d + s) % candidates.size], "")
            }
        }
        MealDay("Day ${d + 1}", meals)
    }

    val cuisineLabel = if (cuisines.isEmpty()) "All cuisines" else cuisines.joinToString(", ")
    val goal = a["q4"].orEmpty()
    val isMinor = (a["q1"]?.toIntOrNull() ?: 18) < 18
    val goalNote = when (goal) {
        "Better energy and stamina" -> "Pair rice, oats or millet with protein and vegetables at each main meal."
        "Muscle development" -> "Include a protein food at each main meal: dal, paneer, eggs, chicken, fish, tofu or chickpeas."
        "Sports performance" -> "Have a carb-and-protein snack within a couple of hours after training."
        "Balanced eating habits" -> "Aim for half your plate as vegetables, a quarter protein and a quarter whole grains."
        else -> "Mix vegetables, fruit, whole grains and protein across the day."
    }
    val regional = when {
        isSouth -> listOf(
            "Breakfast: idli, dosa, pongal or upma with sambar or chutney.",
            "Lunch: rice with dal or sambar, rasam and a vegetable poriyal or kootu.",
            "Snacks: sundal, roasted groundnuts or chana, fresh fruit, or buttermilk."
        )
        country == "India" -> listOf(
            "Breakfast: poha, upma, dhokla or a vegetable paratha with curd.",
            "Lunch and dinner: roti or millets with dal or beans and seasonal vegetables.",
            "Snacks: roasted chana, sprouts, fruit or a glass of milk or buttermilk."
        )
        else -> listOf(
            "Choose familiar grains, pulses or beans, vegetables, fruit and a protein food that is grown or sold near you.",
            "Ask a local grocer for seasonal produce; it is usually the most affordable and fresh option."
        )
    }
    val safety = buildList {
        if (allergies.isNotEmpty() && "No known allergies" !in allergies) {
            add("Allergy filters are applied. Always read labels: ingredients change and cross-contact can happen.")
        }
        if (avoidWords.isNotEmpty()) {
            add("Your typed foods and details are matched only against dish names and ingredients. VYTRIQ cannot guarantee they are removed. Check each recipe yourself.")
        }
        add("These are meal ideas, not a calorie target or a weight-loss plan. Eat until you are satisfied.")
        if (isMinor) add("You are under 18: these ideas do not set calorie or weight-loss targets. Growing bodies need enough food, so do not skip meals. Involve a parent or guardian in food choices, and see a doctor or dietitian if you have concerns about eating, weight or your health.")
        add("Not medical advice. For allergies or a medical condition, speak to a qualified professional.")
    }

    return MealPlan(
        days = days,
        summary = "7-day plan • ${slots.size} meals a day • $cuisineLabel • ${dietChoice.ifBlank { "No preference" }}" + if (region.isNotBlank()) " • $region" else "",
        goalNote = goalNote,
        regional = regional,
        safety = safety,
        groceries = days.flatMap { it.meals }.mapNotNull { it.recipe }.distinctBy { it.name }.flatMap { it.ingredients }.distinct().sorted()
    )
}
