package com.vytriq.fitness

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

private val Ink = Color(0xFF17191D)
private val Panel = Color(0xFF252930)
private val Raised = Color(0xFF303640)
private val Coral = Color(0xFFFF795E)
private val Peach = Color(0xFFFFB18E)
private val Muted = Color(0xFF9BA2AD)
private val White = Color(0xFFF6F7F9)

private data class Workout(val name: String, val detail: String, val minutes: Int, val level: String, val age: String = "All ages")
private val workoutLibrary = listOf(
    Workout("Full-body foundations", "Gentle strength • bodyweight", 20, "Beginner"),
    Workout("Mobility flow", "Flexibility • recovery", 12, "Beginner"),
    Workout("Walk and move", "Easy cardio • outdoors", 20, "All levels"),
    Workout("Core stability", "Balance • control", 15, "Beginner"),
    Workout("Dance break", "Fun cardio • no equipment", 15, "All levels"),
    Workout("Upper-body basics", "Strength • bodyweight", 18, "Beginner"),
    Workout("Lower-body basics", "Strength • bodyweight", 18, "Beginner"),
    Workout("Stretch and reset", "Mobility • relaxation", 10, "All levels"),
    Workout("Beginner circuit", "Whole body • low impact", 22, "Beginner"),
    Workout("Active recovery", "Gentle movement • recovery", 15, "All levels"),
    Workout("Balance practice", "Coordination • stability", 12, "Beginner"),
    Workout("Cardio intervals", "Cardio • adaptable pace", 18, "Intermediate")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VytriqTheme { VytriqApp() } }
    }
}

@Composable
private fun VytriqTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Coral, secondary = Peach, background = Ink, surface = Panel,
        onPrimary = Ink, onBackground = White, onSurface = White
    ), content = content)
}

@Composable
private fun VytriqApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vytriq_local", Context.MODE_PRIVATE) }
    var stage by rememberSaveable { mutableIntStateOf(prefs.getInt("stage", 0)) }
    var name by rememberSaveable { mutableStateOf(prefs.getString("name", "") ?: "") }
    var age by rememberSaveable { mutableStateOf(prefs.getString("age", "") ?: "") }
    var country by rememberSaveable { mutableStateOf(prefs.getString("country", "India") ?: "India") }
    var region by rememberSaveable { mutableStateOf(prefs.getString("region", "") ?: "") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var tourPage by rememberSaveable { mutableIntStateOf(0) }
    var goal by rememberSaveable { mutableStateOf("General fitness") }
    var experience by rememberSaveable { mutableStateOf("New to exercise") }
    var days by rememberSaveable { mutableStateOf("3 days") }
    var equipment by rememberSaveable { mutableStateOf("No equipment") }
    var dietary by rememberSaveable { mutableStateOf("No preference") }
    var allergies by rememberSaveable { mutableStateOf("") }
    var customWorkout by rememberSaveable { mutableStateOf(false) }
    var customDiet by rememberSaveable { mutableStateOf(false) }
    var planReady by rememberSaveable { mutableStateOf(false) }
    var activeWorkout by rememberSaveable { mutableStateOf("") }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(false) }
    var water by rememberSaveable { mutableIntStateOf(prefs.getInt("water", 0)) }
    var movement by rememberSaveable { mutableIntStateOf(prefs.getInt("movement", 0)) }
    val meals = remember { mutableStateListOf<String>().apply {
        val old = prefs.getString("meals", "") ?: ""
        if (old.isNotBlank()) addAll(old.split("\n").filter { it.isNotBlank() })
    } }

    fun persist() {
        prefs.edit().putInt("stage", stage).putString("name", name).putString("age", age)
            .putString("country", country).putString("region", region)
            .putInt("water", water).putInt("movement", movement)
            .putString("meals", meals.joinToString("\n")).apply()
    }
    LaunchedEffect(running, activeWorkout) {
        while (running && activeWorkout.isNotBlank()) { delay(1000); seconds++ }
    }

    if (stage == 0) {
        WelcomeScreen { stage = 1; persist() }
        return
    }
    if (stage == 1) {
        ProfileScreen(name, { name = it }, age, { age = it }, country, { country = it }, region, { region = it }) {
            if (name.isNotBlank() && (age.toIntOrNull()?.let { it in 13..100 } == true) && country.isNotBlank()) {
                stage = 2; persist()
            }
        }
        return
    }
    if (stage == 2) {
        TourScreen(tourPage, { tourPage++ }) {
            stage = 3; persist()
        }
        return
    }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = White) {
                val labels = listOf("Home", "Train", "Fuel", "Progress", "Profile")
                val icons = listOf(Icons.Filled.Home, Icons.Filled.FitnessCenter, Icons.Filled.Restaurant, Icons.Filled.ShowChart, Icons.Filled.Person)
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Icon(icons[i], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Coral, selectedTextColor = Coral,
                            indicatorColor = Coral.copy(alpha = .15f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Ink)) {
            when (tab) {
                0 -> HomeScreen(name, age, water, movement, onTrain = { tab = 1 }, onFuel = { tab = 2 }, onProgress = { tab = 3 })
                1 -> TrainScreen(age, customWorkout, goal, experience, days, equipment,
                    onCustom = { customWorkout = true; planReady = false },
                    onGoal = { goal = it }, onExperience = { experience = it }, onDays = { days = it }, onEquipment = { equipment = it },
                    planReady = planReady, onCreate = { planReady = true },
                    active = activeWorkout, seconds = seconds, running = running,
                    onStart = { activeWorkout = it; seconds = 0; running = true },
                    onPause = { running = !running },
                    onFinish = { running = false; movement += (seconds / 60).coerceAtLeast(1); activeWorkout = ""; seconds = 0; persist() })
                2 -> FuelScreen(country, { country = it }, region, { region = it }, dietary, { dietary = it },
                    allergies, { allergies = it }, customDiet, { customDiet = it }, meals,
                    onAdd = { meals.add(0, it); persist() }, onRemove = { meals.remove(it); persist() })
                3 -> ProgressScreen(water, movement, meals.size)
                else -> ProfileSummary(name, age, country, region, onRestart = { stage = 0; persist() })
            }
        }
    }
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp = 52.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(Coral.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
        Text("V", color = Coral, fontSize = (size.value * .62f).sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun WelcomeScreen(onContinue: () -> Unit) {
    var accepted by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Ink).padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            BrandMark(84.dp)
            Spacer(Modifier.height(14.dp))
            Text("VYTRIQ", color = White, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
            Text("Build your momentum.", color = Peach, fontSize = 17.sp)
            Spacer(Modifier.height(24.dp))
            FeatureTile("TRAIN", "Movement that matches your age and experience", Icons.Filled.FitnessCenter)
            FeatureTile("FUEL", "Enjoy balanced meals inspired by your food culture", Icons.Filled.Restaurant)
            FeatureTile("TRACK", "See your habits and progress over time", Icons.Filled.ShowChart)
            Spacer(Modifier.height(18.dp))
            Text("Before you begin", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "Please read and accept the Terms of Use and Privacy Notice. VYTRIQ is a wellbeing companion, not medical advice. Share only information you are comfortable providing. If you are under 18, involve a parent or guardian in health decisions.",
                color = Muted, fontSize = 12.sp, lineHeight = 18.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = Coral)
                )
                Text("I agree to the Terms and Privacy Notice", color = White, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = onContinue,
            enabled = accepted,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Coral,
                contentColor = Ink,
                disabledContainerColor = Panel,
                disabledContentColor = Muted
            )
        ) {
            Text(if (accepted) "Accept & continue →" else "Accept the terms to continue", fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
private fun ProfileScreen(name: String, onName: (String) -> Unit, age: String, onAge: (String) -> Unit, country: String, onCountry: (String) -> Unit, region: String, onRegion: (String) -> Unit, onContinue: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Ink).padding(24.dp), verticalArrangement = Arrangement.Center) {
        BrandMark()
        Spacer(Modifier.height(18.dp))
        Text("Your account", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Let's set up your VYTRIQ profile.", color = Muted)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(16.dp)) {
                Text("Sign in with Google", color = White, fontWeight = FontWeight.Bold)
                Text("Google account sign-in is being connected to VYTRIQ's secure backend. Until the Google OAuth client is configured, this build keeps your profile on this device.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("What should we call you?") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = age, onValueChange = { onAge(it.filter(Char::isDigit).take(3)) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = country, onValueChange = onCountry, label = { Text("Country") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = region, onValueChange = onRegion, label = { Text("State / region (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(18.dp))
        Button(onClick = onContinue, enabled = name.isNotBlank() && age.toIntOrNull() in 13..100 && country.isNotBlank(), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Create my profile →") }
    }
}

@Composable
private fun TourScreen(page: Int, onNext: () -> Unit, onDone: () -> Unit) {
    val titles = listOf("Your home, at a glance", "Train your way", "Fuel with familiar foods", "Progress without pressure")
    val descriptions = listOf("Your name, weekly activity graph and simple daily check-ins live here.", "Build a routine from your experience, schedule and available equipment—or pick a session.", "Choose your country, regional staples, food preferences and allergies for relevant meal ideas.", "Track consistency over time. Your progress is information, not a judgement.")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.FitnessCenter, Icons.Filled.Restaurant, Icons.Filled.ShowChart)
    Column(Modifier.fillMaxSize().background(Ink).padding(26.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("QUICK TOUR  •  ${page + 1}/4", color = Coral, fontSize = 11.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(26.dp))
        Box(Modifier.size(116.dp).clip(RoundedCornerShape(32.dp)).background(Panel), contentAlignment = Alignment.Center) { Icon(icons[page.coerceIn(0, 3)], null, tint = Peach, modifier = Modifier.size(54.dp)) }
        Spacer(Modifier.height(24.dp))
        Text(titles[page.coerceIn(0, 3)], color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(descriptions[page.coerceIn(0, 3)], color = Muted, fontSize = 15.sp, lineHeight = 23.sp)
        Spacer(Modifier.height(26.dp))
        Button(onClick = { if (page < 3) onNext() else onDone() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text(if (page < 3) "Next feature →" else "Let's start →") }
        TextButton(onClick = onDone) { Text("Skip tour", color = Muted) }
    }
}

@Composable
private fun HomeScreen(name: String, age: String, water: Int, movement: Int, onTrain: () -> Unit, onFuel: () -> Unit, onProgress: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VYTRIQ", color = Coral, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Hello, ${name.ifBlank { "there" }}.", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Shall we start?", color = Peach, fontSize = 15.sp)
                }
                BrandMark(54.dp)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("YOUR WEEKLY MOMENTUM", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    WeeklyChart()
                    Text("Every small step counts. Your chart grows as you log movement.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("WATER", water.toString(), "check-ins", Modifier.weight(1f))
                Metric("MOVEMENT", movement.toString(), "minutes", Modifier.weight(1f))
                Metric("AGE", age, "years", Modifier.weight(1f))
            }
        }
        item {
            Text("YOUR NEXT STEP", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
            Card(colors = CardDefaults.cardColors(containerColor = Raised), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Choose what feels right today.", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("A short walk, a workout, a meal or a rest day—all can be part of a healthy routine.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onTrain, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Explore training") }
                        OutlinedButton(onClick = onFuel) { Text("Food ideas", color = White) }
                    }
                }
            }
        }
        item { QuickLink("See your progress", Icons.Filled.ShowChart, onProgress) }
    }
}

@Composable
private fun WeeklyChart() {
    val values = listOf(.25f, .42f, .34f, .62f, .48f, .72f, .58f)
    Canvas(Modifier.fillMaxWidth().height(118.dp)) {
        val gap = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val p = Offset(i * gap, size.height - v * size.height)
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            drawCircle(Coral, radius = 4.dp.toPx(), center = p)
        }
        drawPath(path, Coral, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        for (i in 0..6) drawLine(Panel, Offset(i * gap, 0f), Offset(i * gap, size.height), 1.dp.toPx())
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, color = Muted, fontSize = 10.sp) }
    }
}

@Composable
private fun TrainScreen(age: String, custom: Boolean, goal: String, experience: String, days: String, equipment: String, onCustom: () -> Unit, onGoal: (String) -> Unit, onExperience: (String) -> Unit, onDays: (String) -> Unit, onEquipment: (String) -> Unit, planReady: Boolean, onCreate: () -> Unit, active: String, seconds: Int, running: Boolean, onStart: (String) -> Unit, onPause: () -> Unit, onFinish: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("TRAIN", color = Coral, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("Find your rhythm.", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold); Text("Age profile: $age years • Choose a comfortable starting point.", color = Muted, fontSize = 12.sp) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("PERSONALISED ROUTINE", color = Peach, fontWeight = FontWeight.Bold)
                    ChoiceRow("Goal", listOf("General fitness", "Strength", "Endurance", "Mobility"), goal, onGoal)
                    ChoiceRow("Experience", listOf("New to exercise", "Some experience", "Experienced"), experience, onExperience)
                    ChoiceRow("Schedule", listOf("2 days", "3 days", "4 days", "5 days"), days, onDays)
                    ChoiceRow("Equipment", listOf("No equipment", "Home basics", "Gym access"), equipment, onEquipment)
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Build my routine") }
                    if (planReady) Text("Your starter plan: $days • $goal • $experience • $equipment. Start with the beginner-friendly sessions below and adjust to how you feel.", color = Peach, fontSize = 12.sp)
                }
            }
        }
        if (active.isNotBlank()) item {
            Card(colors = CardDefaults.cardColors(containerColor = Raised)) {
                Column(Modifier.padding(16.dp)) {
                    Text("SESSION IN PROGRESS", color = Coral, fontWeight = FontWeight.Bold)
                    Text(active, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("%02d:%02d".format(seconds / 60, seconds % 60), color = Peach, fontSize = 30.sp)
                    Row {
                        Button(onClick = onPause, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text(if (running) "Pause" else "Resume") }
                        TextButton(onClick = onFinish) { Text("Finish", color = White) }
                    }
                }
            }
        }
        item { Text("EXPLORE SESSIONS", color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
        items(workoutLibrary.filter { (age.toIntOrNull() ?: 18) >= 13 || it.level != "Intermediate" }) { w ->
            Card(Modifier.fillMaxWidth().clickable { if (active.isBlank()) onStart(w.name) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(42.dp); Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(w.name, color = White, fontWeight = FontWeight.Bold); Text(w.detail, color = Muted, fontSize = 11.sp); Text("${w.minutes} min • ${w.level}", color = Peach, fontSize = 11.sp) }
                    Icon(Icons.Filled.PlayCircle, null, tint = Coral)
                }
            }
        }
        item { Text("Move at a comfortable pace. Stop if you feel pain, dizziness or unwell. If you have a health concern, ask a qualified professional before starting.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun FuelScreen(country: String, onCountry: (String) -> Unit, region: String, onRegion: (String) -> Unit, dietary: String, onDietary: (String) -> Unit, allergies: String, onAllergies: (String) -> Unit, custom: Boolean, onCustom: (Boolean) -> Unit, meals: List<String>, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    var meal by rememberSaveable { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("FUEL", color = Coral, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("Food that feels familiar.", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold); Text("Balanced ideas shaped around your culture and preferences—not calorie counting.", color = Muted, fontSize = 12.sp) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("PERSONALISE FOOD IDEAS", color = Peach, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = country, onValueChange = onCountry, modifier = Modifier.fillMaxWidth(), label = { Text("Country") }, singleLine = true)
                    OutlinedTextField(value = region, onValueChange = onRegion, modifier = Modifier.fillMaxWidth(), label = { Text("State / region / cuisine") }, singleLine = true)
                    ChoiceRow("Food preference", listOf("No preference", "Vegetarian", "Vegan", "Eggetarian", "Non-vegetarian"), dietary, onDietary)
                    OutlinedTextField(value = allergies, onValueChange = onAllergies, modifier = Modifier.fillMaxWidth(), label = { Text("Allergies or foods to avoid") })
                    Button(onClick = { onCustom(true) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Save my food preferences") }
                    if (custom) {
                        Text("Local food inspiration", color = Peach, fontWeight = FontWeight.Bold)
                        Text(localFoodIdeas(country, region), color = White, fontSize = 13.sp, lineHeight = 19.sp)
                        Text("Ideas are examples, not a prescribed meal plan. Check ingredient labels and avoid anything you are allergic to.", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        item { Text("MEAL JOURNAL", color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
        item {
            OutlinedTextField(value = meal, onValueChange = { meal = it }, modifier = Modifier.fillMaxWidth(), label = { Text("What did you enjoy eating?") })
            Button(onClick = { if (meal.isNotBlank()) { onAdd(meal.trim()); meal = "" } }, enabled = meal.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Add to food journal") }
        }
        items(meals) { entry -> Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Text(entry, color = White, modifier = Modifier.weight(1f)); TextButton(onClick = { onRemove(entry) }) { Text("Remove", color = Muted) } } }
    }
}

private fun localFoodIdeas(country: String, region: String): String {
    val c = country.lowercase()
    return when {
        c.contains("india") && (region.lowercase().contains("tamil") || region.lowercase().contains("coimbatore")) ->
            "Tamil Nadu ideas: idli or dosa with sambar; rice with dal/kootu and vegetables; curd rice with vegetables; sundal, fruit, groundnuts, milk or curd as snack options. Include a variety of pulses, vegetables, greens, fruits, dairy or suitable alternatives."
        c.contains("india") -> "Indian food ideas: rice, roti or millets with dal/beans, seasonal vegetables, leafy greens, fruit, curd or milk, nuts and seeds. Regional dishes can fit too—variety across food groups matters."
        c.contains("japan") -> "Japanese food ideas: rice, miso soup, tofu or beans, fish or egg if preferred, seasonal vegetables, seaweed and fruit. Choose a varied mix of familiar local dishes."
        c.contains("united states") || c.contains("usa") -> "Local-style ideas: oats, whole-grain breads, beans, eggs or tofu, seasonal vegetables and fruit, yogurt or fortified alternatives, nuts and seeds."
        c.contains("mexico") -> "Mexican food ideas: corn tortillas, beans, rice, vegetables, fruit, avocado, eggs or other preferred protein foods, and yoghurt or suitable alternatives."
        else -> "Tell us more about your region and everyday staple foods. Start with familiar grains or starchy staples, pulses/beans or other protein foods, vegetables, fruit, and dairy or suitable alternatives."
    }
}

@Composable
private fun ProgressScreen(water: Int, movement: Int, mealCount: Int) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)) {
        item { Text("PROGRESS", color = Coral, fontWeight = FontWeight.Bold, letterSpacing = 2.sp); Text("Look how far you've come.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Your check-ins are a record, not a rating.", color = Muted, fontSize = 12.sp) }
        item { Card(colors = CardDefaults.cardColors(containerColor = Panel)) { Column(Modifier.padding(16.dp)) { Text("WEEKLY ACTIVITY", color = Peach, fontWeight = FontWeight.Bold); WeeklyChart() } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) { Metric("MOVEMENT", movement.toString(), "minutes", Modifier.weight(1f)); Metric("WATER", water.toString(), "check-ins", Modifier.weight(1f)); Metric("MEALS", mealCount.toString(), "journal entries", Modifier.weight(1f)) } }
        item { Text("Keep noticing your habits. Rest, enjoyable movement and regular meals all belong in a balanced routine.", color = Muted, fontSize = 13.sp, lineHeight = 20.sp) }
    }
}

@Composable
private fun ProfileSummary(name: String, age: String, country: String, region: String, onRestart: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        BrandMark(64.dp); Spacer(Modifier.height(18.dp))
        Text("Your profile", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(name, color = Peach, fontSize = 20.sp)
        Text("Age: $age • $country ${if (region.isNotBlank()) "• $region" else ""}", color = Muted)
        Spacer(Modifier.height(18.dp))
        Text("Your profile is currently stored only on this device. Cloud account sync will need secure sign-in and backend setup.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        TextButton(onClick = onRestart) { Text("Restart onboarding", color = Coral) }
    }
}

@Composable
private fun FeatureTile(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Coral); Spacer(Modifier.width(12.dp))
        Column { Text(title, color = Peach, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text(detail, color = White, fontSize = 12.sp) }
    }
}

@Composable
private fun ChoiceRow(label: String, choices: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            choices.forEach { choice ->
                FilterChip(selected = selected == choice, onClick = { onSelect(choice) }, label = { Text(choice, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Coral, selectedLabelColor = Ink))
            }
        }
    }
}

@Composable
private fun Metric(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(12.dp)) { Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(7.dp)); Text(value, color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(unit, color = Muted, fontSize = 9.sp) }
    }
}

@Composable
private fun QuickLink(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Coral); Spacer(Modifier.width(10.dp)); Text(title, color = White, modifier = Modifier.weight(1f)); Icon(Icons.Filled.ChevronRight, null, tint = Muted)
    }
}
