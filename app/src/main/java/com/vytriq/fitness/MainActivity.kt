package com.vytriq.fitness

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.IsoFields

// Brand colors (unchanged)
private val Ink = Color(0xFF17191D)
private val Panel = Color(0xFF252930)
private val Raised = Color(0xFF303640)
private val Coral = Color(0xFFFF795E)
private val Peach = Color(0xFFFFB18E)
private val Muted = Color(0xFF9BA2AD)
private val White = Color(0xFFF6F7F9)

private data class Workout(val name: String, val detail: String, val minutes: Int, val level: String, val icon: ImageVector)
private val workoutLibrary = listOf(
    Workout("Full-body foundations", "Gentle strength • bodyweight", 20, "Beginner", Icons.Filled.FitnessCenter),
    Workout("Mobility flow", "Flexibility • recovery", 12, "Beginner", Icons.Filled.SelfImprovement),
    Workout("Walk and move", "Easy cardio • outdoors", 20, "All levels", Icons.Filled.DirectionsWalk),
    Workout("Core stability", "Balance • control", 15, "Beginner", Icons.Filled.Accessibility),
    Workout("Dance break", "Fun cardio • no equipment", 15, "All levels", Icons.Filled.MusicNote),
    Workout("Upper-body basics", "Strength • bodyweight", 18, "Beginner", Icons.Filled.FitnessCenter),
    Workout("Lower-body basics", "Strength • bodyweight", 18, "Beginner", Icons.Filled.DirectionsRun),
    Workout("Stretch and reset", "Mobility • relaxation", 10, "All levels", Icons.Filled.SelfImprovement),
    Workout("Beginner circuit", "Whole body • low impact", 22, "Beginner", Icons.Filled.Repeat),
    Workout("Active recovery", "Gentle movement • recovery", 15, "All levels", Icons.Filled.Spa),
    Workout("Balance practice", "Coordination • stability", 12, "Beginner", Icons.Filled.Accessibility),
    Workout("Cardio intervals", "Cardio • adaptable pace", 18, "Intermediate", Icons.Filled.Bolt)
)

private fun todayIndex(): Int = LocalDate.now().dayOfWeek.value - 1

private fun weekKey(): Int {
    val d = LocalDate.now()
    return d.get(IsoFields.WEEK_BASED_YEAR) * 100 + d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
}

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
    var dietary by rememberSaveable { mutableStateOf(prefs.getString("dietary", "No preference") ?: "No preference") }
    var allergies by rememberSaveable { mutableStateOf(prefs.getString("allergies", "") ?: "") }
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
    // Minutes of movement per day for the current week (Mon..Sun). Resets when a new week starts.
    val weekly = remember {
        mutableStateListOf<Int>().apply {
            val stored = if (prefs.getInt("week_key", 0) == weekKey())
                (prefs.getString("week_data", "") ?: "").split(",").mapNotNull { it.toIntOrNull() }
            else emptyList()
            repeat(7) { add(stored.getOrElse(it) { 0 }) }
        }
    }

    fun persist() {
        prefs.edit().putInt("stage", stage).putString("name", name).putString("age", age)
            .putString("country", country).putString("region", region)
            .putString("dietary", dietary).putString("allergies", allergies)
            .putInt("water", water).putInt("movement", movement)
            .putInt("week_key", weekKey()).putString("week_data", weekly.joinToString(","))
            .putString("meals", meals.joinToString("\n")).apply()
    }
    fun addMinutes(m: Int) {
        movement += m
        val i = todayIndex()
        weekly[i] = weekly[i] + m
        persist()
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
                        label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Coral, selectedTextColor = Coral,
                            indicatorColor = Coral.copy(alpha = .15f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Ink).statusBarsPadding()) {
            when (tab) {
                0 -> HomeScreen(name, water, movement, meals.size, weekly,
                    onWater = { water += 1; persist() }, onMove = { addMinutes(10) },
                    onTrain = { tab = 1 }, onFuel = { tab = 2 }, onProgress = { tab = 3 })
                1 -> TrainScreen(age, goal, experience, days, equipment,
                    onGoal = { goal = it; planReady = false }, onExperience = { experience = it; planReady = false },
                    onDays = { days = it; planReady = false }, onEquipment = { equipment = it; planReady = false },
                    planReady = planReady, onCreate = { planReady = true },
                    active = activeWorkout, seconds = seconds, running = running,
                    onStart = { activeWorkout = it; seconds = 0; running = true },
                    onPause = { running = !running },
                    onFinish = { running = false; addMinutes((seconds / 60).coerceAtLeast(1)); activeWorkout = ""; seconds = 0 })
                2 -> FuelScreen(country, { country = it }, region, { region = it }, dietary, { dietary = it },
                    allergies, { allergies = it }, customDiet, { customDiet = it; persist() }, meals,
                    onAdd = { meals.add(0, it); persist() }, onRemove = { meals.remove(it); persist() })
                3 -> ProgressScreen(water, movement, meals.size, weekly)
                else -> ProfileSummary(name, age, country, region, onRestart = { stage = 0; persist() })
            }
        }
    }
}

// ---------- Shared building blocks ----------

@Composable
private fun BrandMark(size: Dp = 52.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(Coral.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
        Text("V", color = Coral, fontSize = (size.value * .62f).sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun IconTile(icon: ImageVector, size: Dp = 46.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(Coral.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Coral, modifier = Modifier.size(size * .5f))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Muted, fontSize = 12.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ScreenHeader(kicker: String, title: String, subtitle: String) {
    Column {
        Text(kicker, color = Coral, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Coral, focusedLabelColor = Coral, cursorColor = Coral,
    unfocusedBorderColor = Muted.copy(alpha = .5f), unfocusedLabelColor = Muted,
    focusedTextColor = White, unfocusedTextColor = White
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRow(label: String, choices: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        // FlowRow wraps chips onto new lines instead of squeezing them
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            choices.forEach { choice ->
                FilterChip(
                    selected = selected == choice,
                    onClick = { onSelect(choice) },
                    label = { Text(choice, fontSize = 13.sp, maxLines = 1) },
                    leadingIcon = if (selected == choice) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = White,
                        selectedContainerColor = Coral, selectedLabelColor = Ink, selectedLeadingIconColor = Ink
                    )
                )
            }
        }
    }
}

@Composable
private fun Metric(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun QuickLink(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Coral); Spacer(Modifier.width(12.dp)); Text(title, color = White, fontSize = 15.sp, modifier = Modifier.weight(1f)); Icon(Icons.Filled.ChevronRight, null, tint = Muted)
    }
}

@Composable
private fun FeatureTile(title: String, detail: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, 42.dp); Spacer(Modifier.width(14.dp))
        Column { Text(title, color = Peach, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp); Text(detail, color = White, fontSize = 14.sp) }
    }
}

// Bar chart of movement minutes for Mon..Sun, today highlighted. Real data, not placeholders.
@Composable
private fun WeeklyChart(values: List<Int>) {
    val today = todayIndex()
    val maxV = (values.maxOrNull() ?: 0).coerceAtLeast(30).toFloat()
    Row(Modifier.fillMaxWidth().height(132.dp), verticalAlignment = Alignment.Bottom) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, d ->
            val v = values.getOrElse(i) { 0 }
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(
                    Modifier.width(20.dp).height(maxOf(6f, 96f * v / maxV).dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (v > 0) Coral else Raised)
                )
                Spacer(Modifier.height(8.dp))
                Text(d, color = if (i == today) Coral else Muted, fontSize = 12.sp, fontWeight = if (i == today) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

private fun weeklyCaption(values: List<Int>): String {
    val total = values.sum()
    return if (total == 0) "No movement logged yet this week. Log a walk or finish a session and your bars will appear here."
    else "$total min of movement this week. Every bit counts."
}

// ---------- Onboarding ----------

@Composable
private fun WelcomeScreen(onContinue: () -> Unit) {
    var accepted by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Ink).systemBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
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
            Text("Before you begin", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Text(
                "Please read and accept the Terms of Use and Privacy Notice. VYTRIQ is a wellbeing companion, not medical advice. Share only information you are comfortable providing. If you are under 18, involve a parent or guardian in health decisions.",
                color = Muted, fontSize = 13.sp, lineHeight = 19.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = Coral, checkmarkColor = Ink)
                )
                Text("I agree to the Terms and Privacy Notice", color = White, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = onContinue,
            enabled = accepted,
            shape = RoundedCornerShape(16.dp),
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
    val fieldShape = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxSize().background(Ink).systemBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        BrandMark()
        Spacer(Modifier.height(18.dp))
        Text("Your account", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Let's set up your VYTRIQ profile.", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Sign in with Google", color = White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Google account sign-in is being connected to VYTRIQ's secure backend. Until the Google OAuth client is configured, this build keeps your profile on this device.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("What should we call you?") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = age, onValueChange = { onAge(it.filter(Char::isDigit).take(3)) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = country, onValueChange = onCountry, label = { Text("Country") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = region, onValueChange = onRegion, label = { Text("State / region (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onContinue,
            enabled = name.isNotBlank() && age.toIntOrNull() in 13..100 && country.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink, disabledContainerColor = Panel, disabledContentColor = Muted)
        ) { Text("Create my profile →", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun TourScreen(page: Int, onNext: () -> Unit, onDone: () -> Unit) {
    val titles = listOf("Your home, at a glance", "Train your way", "Fuel with familiar foods", "Progress without pressure")
    val descriptions = listOf("Your name, weekly activity graph and simple daily check-ins live here.", "Build a routine from your experience, schedule and available equipment—or pick a session.", "Choose your country, regional staples, food preferences and allergies for relevant meal ideas.", "Track consistency over time. Your progress is information, not a judgement.")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.FitnessCenter, Icons.Filled.Restaurant, Icons.Filled.ShowChart)
    Column(Modifier.fillMaxSize().background(Ink).systemBarsPadding().padding(26.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("QUICK TOUR  •  ${page + 1}/4", color = Coral, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i ->
                Box(Modifier.width(if (i == page) 24.dp else 8.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(if (i == page) Coral else Raised))
            }
        }
        Spacer(Modifier.height(26.dp))
        Box(Modifier.size(116.dp).clip(RoundedCornerShape(32.dp)).background(Panel), contentAlignment = Alignment.Center) { Icon(icons[page.coerceIn(0, 3)], null, tint = Peach, modifier = Modifier.size(54.dp)) }
        Spacer(Modifier.height(24.dp))
        Text(titles[page.coerceIn(0, 3)], color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(descriptions[page.coerceIn(0, 3)], color = Muted, fontSize = 15.sp, lineHeight = 23.sp)
        Spacer(Modifier.height(26.dp))
        Button(onClick = { if (page < 3) onNext() else onDone() }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text(if (page < 3) "Next feature →" else "Let's start →", fontWeight = FontWeight.Bold) }
        TextButton(onClick = onDone) { Text("Skip tour", color = Muted) }
    }
}

// ---------- Home ----------

@Composable
private fun HomeScreen(name: String, water: Int, movement: Int, mealCount: Int, weekly: List<Int>, onWater: () -> Unit, onMove: () -> Unit, onTrain: () -> Unit, onFuel: () -> Unit, onProgress: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VYTRIQ", color = Coral, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("Hello, ${name.ifBlank { "there" }}.", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Shall we start?", color = Peach, fontSize = 16.sp)
                }
                BrandMark(54.dp)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp)) {
                    SectionLabel("YOUR WEEKLY MOMENTUM")
                    Spacer(Modifier.height(14.dp))
                    WeeklyChart(weekly)
                    Spacer(Modifier.height(12.dp))
                    Text(weeklyCaption(weekly), color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("WATER", water.toString(), "check-ins", Modifier.weight(1f))
                Metric("MOVEMENT", movement.toString(), "minutes", Modifier.weight(1f))
                Metric("MEALS", mealCount.toString(), "journaled", Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp)) {
                    SectionLabel("QUICK CHECK-IN")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onWater, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Filled.WaterDrop, null, tint = Coral, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Water +1", color = White, fontSize = 14.sp, maxLines = 1)
                        }
                        OutlinedButton(onClick = onMove, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                            Icon(Icons.Filled.DirectionsWalk, null, tint = Coral, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Move +10 min", color = White, fontSize = 14.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel("YOUR NEXT STEP")
                Card(colors = CardDefaults.cardColors(containerColor = Raised), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Choose what feels right today.", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("A short walk, a workout, a meal or a rest day—all can be part of a healthy routine.", color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onTrain, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Explore training", fontSize = 14.sp, maxLines = 1, fontWeight = FontWeight.Bold) }
                            OutlinedButton(onClick = onFuel, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) { Text("Food ideas", color = White, fontSize = 14.sp, maxLines = 1) }
                        }
                    }
                }
            }
        }
        item { QuickLink("See your progress", Icons.Filled.ShowChart, onProgress) }
    }
}

// ---------- Train ----------

@Composable
private fun TrainScreen(age: String, goal: String, experience: String, days: String, equipment: String, onGoal: (String) -> Unit, onExperience: (String) -> Unit, onDays: (String) -> Unit, onEquipment: (String) -> Unit, planReady: Boolean, onCreate: () -> Unit, active: String, seconds: Int, running: Boolean, onStart: (String) -> Unit, onPause: () -> Unit, onFinish: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ScreenHeader("TRAIN", "Find your rhythm.", "Choose a comfortable starting point.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("PERSONALISED ROUTINE", color = Peach, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                    ChoiceRow("Goal", listOf("General fitness", "Strength", "Endurance", "Mobility"), goal, onGoal)
                    ChoiceRow("Experience", listOf("New to exercise", "Some experience", "Experienced"), experience, onExperience)
                    ChoiceRow("Schedule", listOf("2 days", "3 days", "4 days", "5 days"), days, onDays)
                    ChoiceRow("Equipment", listOf("No equipment", "Home basics", "Gym access"), equipment, onEquipment)
                    Button(onClick = onCreate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Build my routine", fontWeight = FontWeight.Bold) }
                    if (planReady) {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Raised).padding(14.dp)) {
                            Text("YOUR STARTER PLAN", color = Peach, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("$days • $goal • $experience • $equipment", color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text("Start with the beginner-friendly sessions below and adjust to how you feel.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                }
            }
        }
        if (active.isNotBlank()) item {
            Card(colors = CardDefaults.cardColors(containerColor = Raised), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SESSION IN PROGRESS", color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(active, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("%02d:%02d".format(seconds / 60, seconds % 60), color = Peach, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onPause, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text(if (running) "Pause" else "Resume", fontWeight = FontWeight.Bold) }
                        OutlinedButton(onClick = onFinish, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) { Text("Finish", color = White) }
                    }
                }
            }
        }
        item { SectionLabel("EXPLORE SESSIONS") }
        items(workoutLibrary.filter { (age.toIntOrNull() ?: 18) >= 13 || it.level != "Intermediate" }) { w ->
            Card(Modifier.fillMaxWidth().clickable { if (active.isBlank()) onStart(w.name) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(w.icon, 48.dp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(w.name, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(w.detail, color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(2.dp))
                        Text("${w.minutes} min • ${w.level}", color = Peach, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Start ${w.name}", tint = Coral, modifier = Modifier.size(34.dp))
                }
            }
        }
        item { Text("Move at a comfortable pace. Stop if you feel pain, dizziness or unwell. If you have a health concern, ask a qualified professional before starting.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

// ---------- Fuel ----------

@Composable
private fun FuelScreen(country: String, onCountry: (String) -> Unit, region: String, onRegion: (String) -> Unit, dietary: String, onDietary: (String) -> Unit, allergies: String, onAllergies: (String) -> Unit, custom: Boolean, onCustom: (Boolean) -> Unit, meals: List<String>, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    var meal by rememberSaveable { mutableStateOf("") }
    val fieldShape = RoundedCornerShape(14.dp)
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ScreenHeader("FUEL", "Food that feels familiar.", "Balanced ideas shaped around your culture and preferences—not calorie counting.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("PERSONALISE FOOD IDEAS", color = Peach, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                    OutlinedTextField(value = country, onValueChange = onCountry, modifier = Modifier.fillMaxWidth(), label = { Text("Country") }, singleLine = true, shape = fieldShape, colors = fieldColors())
                    OutlinedTextField(value = region, onValueChange = onRegion, modifier = Modifier.fillMaxWidth(), label = { Text("State / region / cuisine") }, singleLine = true, shape = fieldShape, colors = fieldColors())
                    ChoiceRow("Food preference", listOf("No preference", "Vegetarian", "Vegan", "Eggetarian", "Non-vegetarian"), dietary, onDietary)
                    OutlinedTextField(value = allergies, onValueChange = onAllergies, modifier = Modifier.fillMaxWidth(), label = { Text("Allergies or foods to avoid") }, shape = fieldShape, colors = fieldColors())
                    Button(onClick = { onCustom(true) }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) { Text("Save my food preferences", fontWeight = FontWeight.Bold) }
                    if (custom) {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Raised).padding(14.dp)) {
                            Text("LOCAL FOOD INSPIRATION", color = Peach, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(localFoodIdeas(country, region), color = White, fontSize = 14.sp, lineHeight = 21.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Ideas are examples, not a prescribed meal plan. Check ingredient labels and avoid anything you are allergic to.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
        item { SectionLabel("MEAL JOURNAL") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = meal, onValueChange = { meal = it }, modifier = Modifier.fillMaxWidth(), label = { Text("What did you enjoy eating?") }, shape = fieldShape, colors = fieldColors())
                Button(
                    onClick = { if (meal.isNotBlank()) { onAdd(meal.trim()); meal = "" } },
                    enabled = meal.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink, disabledContainerColor = Panel, disabledContentColor = Muted)
                ) { Text("Add to food journal", fontWeight = FontWeight.Bold) }
            }
        }
        if (meals.isEmpty()) item { Text("Nothing logged yet. Add something you enjoyed eating today.", color = Muted, fontSize = 13.sp) }
        items(meals) { entry ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(entry, color = White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { onRemove(entry) }) { Icon(Icons.Filled.Close, contentDescription = "Remove $entry", tint = Muted) }
            }
        }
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

// ---------- Progress & Profile ----------

@Composable
private fun ProgressScreen(water: Int, movement: Int, mealCount: Int, weekly: List<Int>) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)) {
        item { ScreenHeader("PROGRESS", "Look how far you've come.", "Your check-ins are a record, not a rating.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("WEEKLY ACTIVITY", color = Peach, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(14.dp))
                    WeeklyChart(weekly)
                    Spacer(Modifier.height(12.dp))
                    Text(weeklyCaption(weekly), color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric("MOVEMENT", movement.toString(), "minutes", Modifier.weight(1f))
                Metric("WATER", water.toString(), "check-ins", Modifier.weight(1f))
                Metric("MEALS", mealCount.toString(), "journaled", Modifier.weight(1f))
            }
        }
        item { Text("Keep noticing your habits. Rest, enjoyable movement and regular meals all belong in a balanced routine.", color = Muted, fontSize = 14.sp, lineHeight = 21.sp) }
    }
}

@Composable
private fun ProfileSummary(name: String, age: String, country: String, region: String, onRestart: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Spacer(Modifier.height(16.dp))
        BrandMark(64.dp); Spacer(Modifier.height(18.dp))
        Text("Your profile", color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(name, color = Peach, fontSize = 20.sp)
        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileRow("AGE", "$age years")
                ProfileRow("COUNTRY", country)
                if (region.isNotBlank()) ProfileRow("REGION", region)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Raised).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = Peach, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text("Your profile is currently stored only on this device. Cloud account sync will need secure sign-in and backend setup.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onRestart) { Text("Restart onboarding", color = Coral) }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.width(90.dp))
        Text(value, color = White, fontSize = 15.sp)
    }
}
