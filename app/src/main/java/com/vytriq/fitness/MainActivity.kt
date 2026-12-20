package com.vytriq.fitness

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Ink = Color(0xFF17191D)
private val Panel = Color(0xFF252930)
private val PanelRaised = Color(0xFF2D323B)
private val Coral = Color(0xFFFF795E)
private val Peach = Color(0xFFFFB18E)
private val Muted = Color(0xFF9BA2AD)
private val White = Color(0xFFF6F7F9)

private data class TabItem(val label: String, val icon: ImageVector)
private data class Workout(val title: String, val focus: String, val minutes: Int, val level: String)

private val tabs = listOf(
    TabItem("Today", Icons.Filled.Home),
    TabItem("Train", Icons.Filled.DirectionsRun),
    TabItem("Fuel", Icons.Filled.LocalDining),
    TabItem("Progress", Icons.Filled.ShowChart),
    TabItem("Coach", Icons.Filled.AutoAwesome)
)

private val workouts = listOf(
    Workout("Full-body foundations", "Strength • Full body", 25, "Beginner"),
    Workout("Core and stability", "Core • Control", 15, "Beginner"),
    Workout("Easy cardio", "Endurance • Low impact", 20, "All levels"),
    Workout("Mobility reset", "Mobility • Recovery", 12, "All levels"),
    Workout("Upper-body basics", "Strength • Upper body", 20, "Beginner"),
    Workout("Lower-body basics", "Strength • Lower body", 20, "Beginner")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VytriqTheme { VytriqApp() } }
    }
}

@Composable
private fun VytriqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Coral,
            secondary = Peach,
            background = Ink,
            surface = Panel,
            onPrimary = Ink,
            onBackground = White,
            onSurface = White
        ),
        content = content
    )
}

@Composable
private fun VytriqApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vytriq_local", Context.MODE_PRIVATE) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var water by rememberSaveable { mutableIntStateOf(prefs.getInt("water", 0)) }
    var movement by rememberSaveable { mutableIntStateOf(prefs.getInt("movement", 0)) }
    var sleep by rememberSaveable { mutableStateOf(prefs.getString("sleep", "") ?: "") }
    var activeWorkout by rememberSaveable { mutableStateOf("") }
    var elapsedSeconds by rememberSaveable { mutableIntStateOf(0) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }
    val mealEntries = remember { mutableStateListOf<String>().apply {
        val saved = prefs.getString("meals", "") ?: ""
        if (saved.isNotBlank()) addAll(saved.split("\n").filter { it.isNotBlank() })
    } }

    LaunchedEffect(timerRunning, activeWorkout) {
        while (timerRunning && activeWorkout.isNotBlank()) {
            delay(1000)
            elapsedSeconds += 1
        }
    }

    fun saveCounts() {
        prefs.edit().putInt("water", water).putInt("movement", movement)
            .putString("sleep", sleep).putString("meals", mealEntries.joinToString("\n")).apply()
    }

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = White) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Coral,
                            selectedTextColor = Coral,
                            indicatorColor = Coral.copy(alpha = 0.14f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Ink)) {
            when (selectedTab) {
                0 -> TodayScreen(
                    water = water,
                    movement = movement,
                    sleep = sleep,
                    onAddWater = { water += 1; saveCounts() },
                    onAddMovement = { movement += 5; saveCounts() },
                    onOpenTrain = { selectedTab = 1 }
                )
                1 -> TrainScreen(
                    activeWorkout = activeWorkout,
                    elapsedSeconds = elapsedSeconds,
                    timerRunning = timerRunning,
                    onStart = { workout ->
                        activeWorkout = workout.title
                        elapsedSeconds = 0
                        timerRunning = true
                    },
                    onToggleTimer = { timerRunning = !timerRunning },
                    onFinish = {
                        timerRunning = false
                        if (elapsedSeconds >= 60) movement += (elapsedSeconds / 60)
                        saveCounts()
                        activeWorkout = ""
                        elapsedSeconds = 0
                    }
                )
                2 -> FuelScreen(
                    entries = mealEntries,
                    onAddMeal = { meal ->
                        mealEntries.add(0, meal)
                        saveCounts()
                    },
                    onRemoveMeal = { meal ->
                        mealEntries.remove(meal)
                        saveCounts()
                    }
                )
                3 -> ProgressScreen(water, movement, sleep) { newSleep ->
                    sleep = newSleep
                    saveCounts()
                }
                else -> CoachScreen()
            }
        }
    }
}

@Composable
private fun TodayScreen(
    water: Int,
    movement: Int,
    sleep: String,
    onAddWater: () -> Unit,
    onAddMovement: () -> Unit,
    onOpenTrain: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("VYTRIQ", color = Coral, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Build your momentum.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(44.dp).clip(CircleShape).background(PanelRaised), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ShowChart, contentDescription = "Progress", tint = Peach)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(20.dp)) {
                    Text("YOUR DAY, YOUR PACE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Start with one good decision.", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("Choose movement that feels right today. Rest is part of progress too.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onOpenTrain, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Explore workouts", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text("TODAY AT A GLANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("WATER", water.toString(), "glasses", Modifier.weight(1f))
                MetricCard("MOVEMENT", movement.toString(), "minutes", Modifier.weight(1f))
                MetricCard("SLEEP", if (sleep.isBlank()) "—" else sleep, "hours", Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = PanelRaised)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Peach)
                        Spacer(Modifier.width(8.dp))
                        Text("Quick check-in", color = White, fontWeight = FontWeight.Bold)
                    }
                    Text("Keep your habits simple and flexible.", color = Muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onAddWater, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) {
                            Text("+ Water")
                        }
                        Button(onClick = onAddMovement, colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)) {
                            Text("+ 5 min movement")
                        }
                    }
                }
            }
        }
        item { Text("TRAIN  •  FUEL  •  TRACK  •  IMPROVE", color = Muted, fontSize = 10.sp, letterSpacing = 1.1.sp) }
    }
}

@Composable
private fun MetricCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(12.dp)) {
            Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Spacer(Modifier.height(10.dp))
            Text(value, color = White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun TrainScreen(
    activeWorkout: String,
    elapsedSeconds: Int,
    timerRunning: Boolean,
    onStart: (Workout) -> Unit,
    onToggleTimer: () -> Unit,
    onFinish: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 24.dp)) {
        Text("TRAIN", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(6.dp))
        Text("Find your session.", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Beginner-friendly options. Adapt or stop whenever you need.", color = Muted, fontSize = 13.sp)
        if (activeWorkout.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("NOW PLAYING", color = Coral, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text(activeWorkout, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(formatTime(elapsedSeconds), color = Peach, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onToggleTimer, colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) {
                            Icon(if (timerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                            Text(if (timerRunning) "Pause" else "Resume")
                        }
                        TextButton(onClick = onFinish) { Text("Finish session", color = White) }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)) {
            items(workouts) { workout ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { if (activeWorkout.isBlank()) onStart(workout) },
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Coral.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.DirectionsRun, contentDescription = null, tint = Coral)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(workout.title, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(workout.focus, color = Muted, fontSize = 11.sp)
                            Text("${workout.minutes} min • ${workout.level}", color = Peach, fontSize = 11.sp)
                        }
                        Text(if (activeWorkout == workout.title) "ACTIVE" else "START", color = Coral, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FuelScreen(entries: List<String>, onAddMeal: (String) -> Unit, onRemoveMeal: (String) -> Unit) {
    var meal by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("FUEL", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(6.dp))
        Text("Nourish your day.", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Log meals as a simple reflection—not a score. No foods are off-limits here.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = meal,
            onValueChange = { meal = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("What did you have?") },
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { if (meal.isNotBlank()) { onAddMeal(meal.trim()); meal = "" } },
            enabled = meal.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)
        ) { Text("Add meal") }
        Spacer(Modifier.height(18.dp))
        Text("YOUR FOOD LOG", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        Spacer(Modifier.height(8.dp))
        if (entries.isEmpty()) {
            Text("Your entries will appear here. Start whenever you're ready.", color = Muted, fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries) { entry ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Panel).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(entry, color = White, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        TextButton(onClick = { onRemoveMeal(entry) }) { Text("Remove", color = Muted) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(water: Int, movement: Int, sleep: String, onSaveSleep: (String) -> Unit) {
    var sleepInput by rememberSaveable(sleep) { mutableStateOf(sleep) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("PROGRESS", color = Coral, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Spacer(Modifier.height(6.dp))
        Text("Notice your consistency.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Your check-ins are stored on this device.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        MetricCard("WATER CHECK-INS", water.toString(), "glasses logged", Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        MetricCard("MOVEMENT", movement.toString(), "minutes logged", Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Text("SLEEP CHECK-IN", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        OutlinedTextField(
            value = sleepInput,
            onValueChange = { sleepInput = it.filter { char -> char.isDigit() || char == '.' }.take(4) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Hours slept (e.g. 8)") },
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onSaveSleep(sleepInput) }, enabled = sleepInput.isBlank() || (sleepInput.toFloatOrNull() != null && sleepInput.toFloat() in 0f..24f), colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Ink)) {
            Text("Save check-in")
        }
        Spacer(Modifier.height(12.dp))
        Text("Rest and recovery matter as much as activity. These numbers are personal notes, not targets.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun CoachScreen() {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(Panel), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Coral, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Your coach is warming up.", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("AI coaching will connect when the secure Gemini service is ready. Until then, keep it simple: choose a manageable session, eat regularly, hydrate, and make room for rest.", color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
        Spacer(Modifier.height(14.dp))
        Text("Build steady habits—not pressure.", color = Peach, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
