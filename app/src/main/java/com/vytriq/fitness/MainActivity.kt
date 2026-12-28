package com.vytriq.fitness

import android.content.Context
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import com.vytriq.fitness.reminders.ReminderScheduler
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.IsoFields
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.ContentScale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import android.provider.Settings
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.vytriq.fitness.auth.GoogleSignIn
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

// Brand colors (unchanged)
// VYTRIQ brand palette (dark / athletic / premium)
private val AppBg = Color(0xFF101318)        // primary background
private val CardBg = Color(0xFF1B2029)       // card background
private val ElevatedBg = Color(0xFF262D3A)   // raised surfaces (derived between card and text tones)
private val Primary = Color(0xFF3478F6)      // primary blue: buttons, active icons, highlights
private val Accent = Color(0xFF8B5CF6)       // violet accent: labels and secondary highlights
private val Success = Color(0xFF22C7A5)      // success / progress
private val TextMuted = Color(0xFF9AA3B2)    // muted text (derived)
private val TextPrimary = Color(0xFFF1F3F7)  // primary text

private data class Workout(val name: String, val detail: String, val minutes: Int, val level: String, val icon: ImageVector, val category: String = "Body")
private val overviewChips = listOf("All", "Cardio", "Strength", "Mobility", "Legs", "Body")
private val workoutLibrary = listOf(
    Workout("Full-body foundations", "Gentle strength • bodyweight", 20, "Beginner", Icons.Filled.FitnessCenter, "Strength"),
    Workout("Mobility flow", "Flexibility • recovery", 12, "Beginner", Icons.Filled.SelfImprovement, "Mobility"),
    Workout("Walk and move", "Easy cardio • outdoors", 20, "All levels", Icons.Filled.DirectionsWalk, "Cardio"),
    Workout("Core stability", "Balance • control", 15, "Beginner", Icons.Filled.Accessibility, "Body"),
    Workout("Dance break", "Fun cardio • no equipment", 15, "All levels", Icons.Filled.MusicNote, "Cardio"),
    Workout("Upper-body basics", "Strength • bodyweight", 18, "Beginner", Icons.Filled.FitnessCenter, "Strength"),
    Workout("Lower-body basics", "Strength • bodyweight", 18, "Beginner", Icons.Filled.DirectionsRun, "Legs"),
    Workout("Stretch and reset", "Mobility • relaxation", 10, "All levels", Icons.Filled.SelfImprovement, "Mobility"),
    Workout("Beginner circuit", "Whole body • low impact", 22, "Beginner", Icons.Filled.Repeat, "Body"),
    Workout("Active recovery", "Gentle movement • recovery", 15, "All levels", Icons.Filled.Spa, "Mobility"),
    Workout("Balance practice", "Coordination • stability", 12, "Beginner", Icons.Filled.Accessibility, "Body"),
    Workout("Cardio intervals", "Cardio • adaptable pace", 18, "Intermediate", Icons.Filled.Bolt, "Cardio")
)

private fun todayIndex(): Int = LocalDate.now().dayOfWeek.value - 1

private fun weekKey(): Int {
    val d = LocalDate.now()
    return d.get(IsoFields.WEEK_BASED_YEAR) * 100 + d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
}

private fun todayIso(): String = LocalDate.now().toString()
private fun yesterdayIso(): String = LocalDate.now().minusDays(1).toString()
private fun parseHm(s: String, fallback: String): LocalTime =
    runCatching { LocalTime.parse(s) }.getOrElse { LocalTime.parse(fallback) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VytriqTheme { VytriqApp() } }
    }
}

@Composable
private fun VytriqTheme(content: @Composable () -> Unit) {
    // Reduced motion: true when the system has animations turned off (Remove animations).
    val ctx = LocalContext.current
    val reduce = remember { Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    CompositionLocalProvider(LocalReduceMotion provides reduce) {
        MaterialTheme(colorScheme = darkColorScheme(
            primary = Primary, secondary = Accent, background = AppBg, surface = CardBg,
            onPrimary = TextPrimary, onBackground = TextPrimary, onSurface = TextPrimary
        ), content = content)
    }
}

private val LocalReduceMotion = compositionLocalOf { false }

// Neumorphic raised surface: layered soft shadow, a faint top highlight and a gentle gradient.
private fun Modifier.raisedSurface(shape: Shape): Modifier = this
    .shadow(elevation = 10.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
    .clip(shape)
    .background(Brush.verticalGradient(listOf(ElevatedBg, CardBg)))
    .border(1.dp, Color.White.copy(alpha = .06f), shape)

@Composable
private fun VytriqApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vytriq_local", Context.MODE_PRIVATE) }
    var stage by rememberSaveable { mutableIntStateOf(prefs.getInt("stage", 0).let { if (it == 2) 3 else it }) }
    var name by rememberSaveable { mutableStateOf(prefs.getString("name", "") ?: "") }
    var age by rememberSaveable { mutableStateOf(prefs.getString("age", "") ?: "") }
    var country by rememberSaveable { mutableStateOf(prefs.getString("country", "India") ?: "India") }
    var region by rememberSaveable { mutableStateOf(prefs.getString("region", "") ?: "") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var tourPage by rememberSaveable { mutableIntStateOf(0) }
    // In-app guided tour: index into tourStops, -1 when off or already completed.
    var tourStep by rememberSaveable { mutableIntStateOf(if (prefs.getBoolean("tour_done", false)) -1 else 0) }
    var goal by rememberSaveable { mutableStateOf("General fitness") }
    var experience by rememberSaveable { mutableStateOf("New to exercise") }
    var days by rememberSaveable { mutableStateOf("3 days") }
    var equipment by rememberSaveable { mutableStateOf("No equipment") }
    var planReady by rememberSaveable { mutableStateOf(false) }
    var activeWorkout by rememberSaveable { mutableStateOf("") }
    // Transient UI state (not persisted): Overview filter and the workout shown on the detail screen.
    var overviewFilter by remember { mutableStateOf("All") }
    var selectedWorkout by remember { mutableStateOf<Workout?>(null) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    var running by rememberSaveable { mutableStateOf(false) }
    var water by rememberSaveable { mutableIntStateOf(prefs.getInt("water", 0)) }
    var movement by rememberSaveable { mutableIntStateOf(prefs.getInt("movement", 0)) }
    // Completed Fuel meals (count of saved history entries). Updated by the Fuel tab.
    var fuelMealCount by rememberSaveable { mutableIntStateOf(prefs.getStringSet("fhist", emptySet())?.size ?: 0) }
    // Minutes of movement per day for the current week (Mon..Sun). Resets when a new week starts.
    val weekly = remember {
        mutableStateListOf<Int>().apply {
            val stored = if (prefs.getInt("week_key", 0) == weekKey())
                (prefs.getString("week_data", "") ?: "").split(",").mapNotNull { it.toIntOrNull() }
            else emptyList()
            repeat(7) { add(stored.getOrElse(it) { 0 }) }
        }
    }

    // Reminder times (HH:mm), custom workouts, last-session tracking and weekly check-in. All persisted.
    var workoutTime by rememberSaveable { mutableStateOf(prefs.getString("workout_time", "18:00") ?: "18:00") }
    var breakfastTime by rememberSaveable { mutableStateOf(prefs.getString("breakfast_time", "08:00") ?: "08:00") }
    var lunchTime by rememberSaveable { mutableStateOf(prefs.getString("lunch_time", "13:00") ?: "13:00") }
    var dinnerTime by rememberSaveable { mutableStateOf(prefs.getString("dinner_time", "19:30") ?: "19:30") }
    val customWorkouts = remember { mutableStateListOf<String>().apply {
        val old = prefs.getString("custom_workouts", "") ?: ""
        if (old.isNotBlank()) addAll(old.split("|").filter { it.isNotBlank() })
    } }
    var lastSessionName by rememberSaveable { mutableStateOf(prefs.getString("last_session_name", "") ?: "") }
    var lastSessionDate by rememberSaveable { mutableStateOf(prefs.getString("last_session_date", "") ?: "") }
    var lastSessionDone by rememberSaveable { mutableStateOf(prefs.getBoolean("last_session_done", true)) }
    var weeklyCheckinWeek by rememberSaveable { mutableIntStateOf(prefs.getInt("weekly_checkin_week", 0)) }
    var weeklyCheckinAnswer by rememberSaveable { mutableStateOf(prefs.getString("weekly_checkin_answer", "") ?: "") }

    var googleEmail by rememberSaveable { mutableStateOf(prefs.getString("google_email", "") ?: "") }
    var signingIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf("") }

    fun persist() {
        prefs.edit().putInt("stage", stage).putString("name", name).putString("age", age)
            .putString("country", country).putString("region", region)
            .putInt("water", water).putInt("movement", movement)
            .putInt("week_key", weekKey()).putString("week_data", weekly.joinToString(","))
            .putString("workout_time", workoutTime).putString("breakfast_time", breakfastTime)
            .putString("lunch_time", lunchTime).putString("dinner_time", dinnerTime)
            .putString("custom_workouts", customWorkouts.joinToString("|"))
            .putString("last_session_name", lastSessionName).putString("last_session_date", lastSessionDate)
            .putBoolean("last_session_done", lastSessionDone)
            .putInt("weekly_checkin_week", weeklyCheckinWeek).putString("weekly_checkin_answer", weeklyCheckinAnswer)
            .putString("google_email", googleEmail)
            .apply()
    }
    fun addMinutes(m: Int) {
        movement += m
        val i = todayIndex()
        weekly[i] = weekly[i] + m
        persist()
    }
    // Starts a session from Train, a custom workout or the detail screen. Never overwrites a running session.
    fun startSession(workout: String) {
        selectedWorkout = null
        tab = 1
        if (activeWorkout.isNotBlank()) return
        activeWorkout = workout; seconds = 0; running = true
        lastSessionName = workout; lastSessionDate = todayIso(); lastSessionDone = false
        persist()
    }
    val scope = rememberCoroutineScope()
    fun signInWithGoogle() {
        scope.launch {
            signingIn = true
            signInError = ""
            GoogleSignIn.signIn(context, context.getString(R.string.google_web_client_id))
                .onSuccess { account ->
                    googleEmail = account.email
                    if (name.isBlank()) name = account.name
                    persist()
                }
                .onFailure { e -> signInError = GoogleSignIn.describe(e) }
            signingIn = false
        }
    }
    LaunchedEffect(running, activeWorkout) {
        while (running && activeWorkout.isNotBlank()) { delay(1000); seconds++ }
    }
    // Reschedule reminders once onboarding is done and whenever a reminder time changes.
    LaunchedEffect(stage, workoutTime, breakfastTime, lunchTime, dinnerTime) {
        if (stage >= 3) {
            ReminderScheduler.scheduleDaily(context, 1, "workout", "Workout time", "Your VYTRIQ session is ready.", parseHm(workoutTime, "18:00"))
            ReminderScheduler.scheduleDaily(context, 2, "breakfast", "Breakfast", "Time for a balanced breakfast.", parseHm(breakfastTime, "08:00"))
            ReminderScheduler.scheduleDaily(context, 3, "lunch", "Lunch", "Time for a balanced lunch.", parseHm(lunchTime, "13:00"))
            ReminderScheduler.scheduleDaily(context, 4, "dinner", "Dinner", "Time for a balanced dinner.", parseHm(dinnerTime, "19:30"))
            ReminderScheduler.scheduleWeekly(context, 5, "weekly_review", "Weekly check-in", "Did you hit your targets this week?", DayOfWeek.SUNDAY, LocalTime.of(18, 0))
        }
    }

    if (stage == 0) {
        WelcomeScreen { stage = 1; persist() }
        return
    }
    if (stage == 1) {
        ProfileScreen(name, { name = it }, age, { age = it }, country, { country = it }, region, { region = it },
            googleEmail = googleEmail, signingIn = signingIn, signInError = signInError, onGoogleSignIn = { signInWithGoogle() }) {
            if (name.isNotBlank() && (age.toIntOrNull()?.let { it in 13..100 } == true) && country.isNotBlank()) {
                // Profile done: go straight into the app and start the in-app tour.
                stage = 3; tourStep = 0; tab = 0; prefs.edit().putBoolean("tour_done", false).apply(); persist()
            }
        }
        return
    }
    fun finishTour() { tourStep = -1; tab = 0; prefs.edit().putBoolean("tour_done", true).apply() }
    fun replayTour() { tourStep = 0; tab = 0; prefs.edit().putBoolean("tour_done", false).apply() }
    fun nextTour() {
        if (tourStep >= tourStops.lastIndex) finishTour() else { tourStep += 1; tab = tourStops[tourStep].tab }
    }

    Scaffold(containerColor = AppBg) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(AppBg).statusBarsPadding()) {
            BackHandler(enabled = selectedWorkout != null) { selectedWorkout = null }
            val detail = selectedWorkout
            if (detail != null) {
                WorkoutDetailScreen(
                    workout = detail,
                    onBack = { selectedWorkout = null },
                    onStart = { startSession(detail.name) },
                    breakfastTime = breakfastTime, lunchTime = lunchTime, dinnerTime = dinnerTime
                )
            } else {
                AnimatedContent(targetState = tab, modifier = Modifier.fillMaxSize(), transitionSpec = {
                    (fadeIn(tween(320)) + slideInHorizontally(tween(320)) { if (targetState > initialState) it / 6 else -it / 6 }) togetherWith fadeOut(tween(160))
                }, label = "tab") { current ->
                when (current) {
                    0 -> HomeScreen(
                        name = name, water = water, weekly = weekly,
                        overviewFilter = overviewFilter, onFilter = { overviewFilter = it },
                        workoutTime = workoutTime, breakfastTime = breakfastTime, lunchTime = lunchTime, dinnerTime = dinnerTime,
                        lastSessionName = lastSessionName, lastSessionDate = lastSessionDate, lastSessionDone = lastSessionDone,
                        weeklyCheckinWeek = weeklyCheckinWeek, weeklyCheckinAnswer = weeklyCheckinAnswer,
                        onWater = { water += 1; persist() }, onMove = { addMinutes(10) },
                        onTrain = { tab = 1 }, onProgress = { tab = 3 },
                        onResumeLast = {
                            if (activeWorkout.isBlank()) { activeWorkout = lastSessionName; seconds = 0; running = true }
                            tab = 1; persist()
                        },
                        onMarkDone = { lastSessionDone = true; persist() },
                        onCheckin = { answer -> weeklyCheckinWeek = weekKey(); weeklyCheckinAnswer = answer; persist() },
                        onOpenWorkout = { selectedWorkout = it },
                        onPlayCategory = { overviewFilter = it; tab = 1 }
                    )
                    1 -> TrainScreen(
                        age = age, goal = goal, experience = experience, days = days, equipment = equipment,
                        onGoal = { goal = it; planReady = false }, onExperience = { experience = it; planReady = false },
                        onDays = { days = it; planReady = false }, onEquipment = { equipment = it; planReady = false },
                        planReady = planReady, onCreate = { planReady = true },
                        active = activeWorkout, seconds = seconds, running = running,
                        filter = overviewFilter, onFilter = { overviewFilter = it },
                        onPause = { running = !running },
                        onFinish = {
                            running = false; addMinutes((seconds / 60).coerceAtLeast(1)); activeWorkout = ""; seconds = 0
                            lastSessionDone = true; persist()
                        },
                        onOpen = { selectedWorkout = it },
                        workoutTime = workoutTime, onWorkoutTime = { workoutTime = it; persist() },
                        customWorkouts = customWorkouts,
                        onAddCustom = { customWorkouts.add(it.replace("|", "/")); persist() },
                        onRemoveCustom = { customWorkouts.remove(it); persist() },
                        onStartSession = { startSession(it) }
                    )
                    2 -> FuelScreen(
                        age = age,
                        breakfastTime = breakfastTime, onBreakfast = { breakfastTime = it; persist() },
                        lunchTime = lunchTime, onLunch = { lunchTime = it; persist() },
                        dinnerTime = dinnerTime, onDinner = { dinnerTime = it; persist() },
                        mealCount = fuelMealCount, onMealCount = { fuelMealCount = it }
                    )
                    3 -> ProgressScreen(water, movement, fuelMealCount, weekly)
                    else -> ProfileSummary(name, age, country, region, googleEmail = googleEmail, onSignOut = { googleEmail = ""; persist() }, onRestart = { stage = 0; persist() }, onReplayTour = { replayTour() })
                }
                }
                // Floating pill nav sits over the content.
                Box(Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                    FloatingNav(tab) { tab = it }
                }
                AnimatedVisibility(
                    visible = tourStep in tourStops.indices,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(tween(320)), exit = fadeOut(tween(220))
                ) {
                    SpotlightTour(tourStep.coerceIn(0, tourStops.lastIndex), onNext = { nextTour() }, onSkip = { finishTour() })
                }
            }
        }
    }
}

// ---------- Shared building blocks ----------

@Composable
private fun BrandMark(size: Dp = 52.dp) {
    // The VYTRIQ logo (res/drawable-nodpi/ic_vytriq.png)
    Image(
        painter = painterResource(R.drawable.ic_vytriq),
        contentDescription = "VYTRIQ logo",
        modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3))
    )
}

@Composable
private fun IconTile(icon: ImageVector, size: Dp = 46.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(Primary.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(size * .5f))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = TextMuted, fontSize = 12.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ScreenHeader(kicker: String, title: String, subtitle: String) {
    Column {
        Text(kicker, color = Primary, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(title, color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

private val fieldShape = RoundedCornerShape(14.dp)

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Primary, focusedLabelColor = Primary, cursorColor = Primary,
    unfocusedBorderColor = TextMuted.copy(alpha = .5f), unfocusedLabelColor = TextMuted,
    focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRow(label: String, choices: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column {
        Text(label, color = TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEach { choice -> SelectChip(choice, selected == choice) { onSelect(choice) } }
        }
    }
}

@Composable
private fun Metric(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun FeatureTile(title: String, detail: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(CardBg).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, 42.dp); Spacer(Modifier.width(14.dp))
        Column { Text(title, color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp); Text(detail, color = TextPrimary, fontSize = 14.sp) }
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
                        .background(if (v > 0) Primary else ElevatedBg)
                )
                Spacer(Modifier.height(8.dp))
                Text(d, color = if (i == today) Primary else TextMuted, fontSize = 12.sp, fontWeight = if (i == today) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

private fun weeklyCaption(values: List<Int>): String {
    val total = values.sum()
    return if (total == 0) "No movement logged yet this week. Log a walk or finish a session and your bars will appear here."
    else "$total min of movement this week. Every bit counts."
}

// ---------- Shared new building blocks (dashboard, detail, nav) ----------

// Tappable time row: opens the Android time picker and returns "HH:mm".
@Composable
private fun TimePickerRow(label: String, time: String, onChange: (String) -> Unit) {
    val context = LocalContext.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ElevatedBg)
            .clickable {
                val t = parseHm(time, "00:00")
                TimePickerDialog(context, { _, h, m -> onChange("%02d:%02d".format(h, m)) }, t.hour, t.minute, true).show()
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Schedule, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(time, color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

// Placeholder "photo": dark vertical gradient with a large faint icon.
@Composable
private fun HeroArt(modifier: Modifier, icon: ImageVector, iconSize: Dp) {
    Box(modifier.background(Brush.verticalGradient(0f to CardBg, 1f to AppBg)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Primary.copy(alpha = .25f), modifier = Modifier.size(iconSize))
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    SelectChip(label, selected, onClick)
}

@Composable
private fun FilterRow(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        overviewChips.forEach { chip -> FilterPill(chip, chip == selected) { onSelect(chip) } }
    }
}

@Composable
private fun PhotoCard(modifier: Modifier, icon: ImageVector, kicker: String, title: String, onPlay: () -> Unit) {
    Box(
        modifier.height(150.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(0f to CardBg, 1f to ElevatedBg))
            .bouncy(onClick = onPlay)
    ) {
        Icon(icon, contentDescription = null, tint = Primary.copy(alpha = .3f), modifier = Modifier.align(Alignment.Center).size(52.dp))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text(kicker, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(12.dp).size(32.dp).clip(CircleShape).background(Primary),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.PlayArrow, contentDescription = "Play $title", tint = TextPrimary, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
private fun InfoPill(icon: ImageVector, text: String) {
    Row(
        Modifier.clip(RoundedCornerShape(20.dp)).background(ElevatedBg).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = TextPrimary, fontSize = 13.sp)
    }
}

// ---------- Motion, navigation & onboarding ----------

// Softly drifting colour glow: keeps backgrounds alive without distracting from content.
@Composable
private fun AnimatedBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "phase"
    )
    Canvas(modifier.fillMaxSize()) {
        drawRect(AppBg)
        val w = size.width
        val h = size.height
        drawRect(Brush.radialGradient(listOf(Primary.copy(alpha = .30f), Color.Transparent),
            center = Offset(w * (.15f + .25f * phase), h * .18f), radius = w * .8f))
        drawRect(Brush.radialGradient(listOf(Accent.copy(alpha = .26f), Color.Transparent),
            center = Offset(w * (.9f - .25f * phase), h * .78f), radius = w * .9f))
    }
}

// Springy press feedback: the element shrinks slightly while pressed, then bounces back.
@Composable
private fun Modifier.bouncy(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        if (pressed && enabled && !reduce) .95f else 1f,
        spring(dampingRatio = .55f, stiffness = Spring.StiffnessMedium),
        label = "bounce"
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, onClick = onClick)
}

// Staggered entrance: each block fades and rises in shortly after the previous one.
@Composable
private fun Reveal(index: Int, content: @Composable () -> Unit) {
    if (LocalReduceMotion.current) { content(); return }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(70L * index); shown = true }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(480)) + slideInVertically(tween(480, easing = FastOutSlowInEasing)) { it / 5 }
    ) { content() }
}

// Selectable chip with animated colour, a check mark and a spring press.
@Composable
private fun SelectChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Primary else ElevatedBg, tween(260), label = "chipBg")
    val borderColor by animateColorAsState(if (selected) Primary else TextMuted.copy(alpha = .4f), tween(260), label = "chipBorder")
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg).border(1.dp, borderColor, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .bouncy { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(visible = selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp).padding(end = 4.dp))
        }
        Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

// Onboarding hero: the VYTRIQ logo breathing gently on the brand gradient.
@Composable
private fun HeroLogo(modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "logo")
    val pulse by transition.animateFloat(
        initialValue = 1f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    Box(modifier.background(Brush.verticalGradient(0f to CardBg, 1f to AppBg)), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ic_vytriq),
            contentDescription = "VYTRIQ logo",
            modifier = Modifier.size(240.dp)
                .graphicsLayer { scaleX = pulse; scaleY = pulse; compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    // Radial mask: the logo's square backdrop fades into the screen gradient, so no seam shows.
                    drawContent()
                    drawRect(
                        Brush.radialGradient(0f to Color.Black, 0.9f to Color.Black, 1f to Color.Transparent, center = center, radius = size.minDimension / 2f),
                        blendMode = BlendMode.DstIn
                    )
                }
        )
    }
}

// Bottom pill navigation: the active tab lifts, takes the tinted pill and animates its colours.
@Composable
private fun FloatingNav(tab: Int, onTab: (Int) -> Unit) {
    val labels = listOf("Home", "Train", "Fuel", "Progress", "Profile")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.FitnessCenter, Icons.Filled.Restaurant, Icons.Filled.ShowChart, Icons.Filled.Person)
    Row(
        Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(28.dp)).background(CardBg).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { i, label ->
            val active = tab == i
            val tint by animateColorAsState(if (active) Primary else TextMuted, tween(300), label = "navTint$i")
            val pill by animateColorAsState(if (active) Primary.copy(alpha = .18f) else Color.Transparent, tween(300), label = "navPill$i")
            val lift by animateDpAsState(if (active) (-3).dp else 0.dp, label = "navLift$i")
            Column(
                Modifier.weight(1f).fillMaxHeight().tourTarget("tab$i").offset(y = lift).bouncy { onTab(i) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(Modifier.width(44.dp).height(30.dp).clip(RoundedCornerShape(12.dp)).background(pill), contentAlignment = Alignment.Center) {
                    Icon(icons[i], contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
                }
                Text(label, color = tint, fontSize = 11.sp, maxLines = 1, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

// ---------- In-app guided tour (spotlight + coach) ----------

private data class TourStop(val tab: Int, val title: String, val detail: String)

// Steps follow the tabs that exist in the app. Each one spotlights its tab in the bottom bar.
private val tourStops = listOf(
    TourStop(0, "Your home base", "Start each day here. Water, movement and today's plan are one tap away. Let's build momentum together."),
    TourStop(1, "Your daily workout plan", "Your routine adapts to your goal, schedule and equipment. Pick a session from the library and let's get moving!"),
    TourStop(2, "Quick meal logging", "Log what you eat in seconds and keep your meal times on track. Small, steady choices add up fast."),
    TourStop(3, "Progress that motivates", "See your weekly effort build up. Show up again tomorrow and keep the momentum alive!"),
    TourStop(4, "Your profile", "Update your details any time, and replay this tour whenever you like. You've got this!")
)

// Bounds of each registered tour target, in window coordinates.
private val tourBounds = mutableStateMapOf<String, Rect>()

private fun Modifier.tourTarget(key: String): Modifier =
    this.onGloballyPositioned { tourBounds[key] = it.boundsInRoot() }

// Coach image (athletic trainer). Faces left or right depending on which tab is spotlighted.
@Composable
private fun CoachFigure(angleDeg: Float, cheer: Boolean, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "coachInf")
    val bobY by inf.animateFloat(0f, -6f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bobY")
    val facing by animateFloatAsState(if (cos(Math.toRadians(angleDeg.toDouble())) < 0.0) -1f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow), label = "coachFacing")
    Image(
        painter = painterResource(R.drawable.coach_man),
        contentDescription = "Fitness coach",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(120.dp, 170.dp).graphicsLayer {
            translationY = bobY.dp.toPx()
            scaleX = facing
            compositingStrategy = CompositingStrategy.Offscreen
        }.drawWithContent {
            drawContent()
            drawRect(
                Brush.radialGradient(0f to Color.Black, 0.85f to Color.Black, 1f to Color.Transparent, center = center, radius = size.maxDimension / 2f),
                blendMode = BlendMode.DstIn
            )
        }
    )
}

@Composable
private fun TourCard(step: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    val stop = tourStops[step]
    val last = step == tourStops.lastIndex
    Card(colors = CardDefaults.cardColors(containerColor = ElevatedBg), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${step + 1} of ${tourStops.size}", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(tourStops.size) { i ->
                        val w by animateDpAsState(if (i == step) 18.dp else 6.dp, label = "tourDot$i")
                        Box(Modifier.width(w).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i == step) Primary else TextMuted.copy(alpha = .4f)))
                    }
                }
            }
            Text(stop.title, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(stop.detail, color = TextPrimary.copy(alpha = .8f), fontSize = 14.sp, lineHeight = 20.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onSkip) { Text("Skip tour", color = TextMuted, fontSize = 13.sp) }
                Spacer(Modifier.weight(1f))
                Button(onClick = onNext, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) {
                    Text(if (last) "Got it!" else "Next", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SpotlightTour(step: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    val stop = tourStops[step]
    val last = step == tourStops.lastIndex
    var origin by remember { mutableStateOf(Offset.Zero) }
    var coachRoot by remember { mutableStateOf(Offset(60f, 500f)) }

    val hole = tourBounds["tab${stop.tab}"]
    val target = if (hole == null) Rect.Zero else Rect(hole.left - origin.x, hole.top - origin.y, hole.right - origin.x, hole.bottom - origin.y)
    val springSpec = spring<Float>(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)
    val l by animateFloatAsState(target.left, springSpec, label = "spotL")
    val t by animateFloatAsState(target.top, springSpec, label = "spotT")
    val r by animateFloatAsState(target.right, springSpec, label = "spotR")
    val b by animateFloatAsState(target.bottom, springSpec, label = "spotB")

    val dx = target.center.x - (coachRoot.x - origin.x)
    val dy = target.center.y - (coachRoot.y - origin.y)
    val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

    val inf = rememberInfiniteTransition(label = "spotInf")
    val glow by inf.animateFloat(0.45f, 1f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")

    Box(
        Modifier.fillMaxSize()
            .onGloballyPositioned { origin = it.boundsInRoot().topLeft }
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                // rgba(0,0,0,0.75) dim, with a glowing cut-out around the spotlighted tab.
                drawRect(Color(0f, 0f, 0f, 0.75f))
                val w = r - l
                val h = b - t
                if (w > 0f && h > 0f) {
                    val cr = CornerRadius(22.dp.toPx())
                    drawRoundRect(Color.Transparent, Offset(l, t), Size(w, h), cr, blendMode = BlendMode.Clear)
                    drawRoundRect(Primary.copy(alpha = 0.12f * glow), Offset(l - 6.dp.toPx(), t - 6.dp.toPx()), Size(w + 12.dp.toPx(), h + 12.dp.toPx()), CornerRadius(28.dp.toPx()), style = Stroke(10.dp.toPx()))
                    drawRoundRect(Primary.copy(alpha = 0.35f * glow), Offset(l - 2.dp.toPx(), t - 2.dp.toPx()), Size(w + 4.dp.toPx(), h + 4.dp.toPx()), CornerRadius(24.dp.toPx()), style = Stroke(3.dp.toPx()))
                    drawRoundRect(Primary.copy(alpha = glow), Offset(l, t), Size(w, h), cr, style = Stroke(2.dp.toPx()))
                }
                drawContent()
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
    ) {
        Column(
            Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                CoachFigure(
                    angleDeg = angle, cheer = last,
                    modifier = Modifier.onGloballyPositioned { coachRoot = it.boundsInRoot().center }
                )
                Spacer(Modifier.width(6.dp))
                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))) togetherWith
                            (fadeOut(tween(140)) + scaleOut(targetScale = 1.04f, animationSpec = tween(140)))
                    },
                    label = "tourCard"
                ) { s -> TourCard(s, onNext, onSkip) }
            }
        }
    }
}

// ---------- Onboarding ----------

@Composable
private fun WelcomeScreen(onContinue: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val maxDrag = with(LocalDensity.current) { 220.dp.toPx() }
    val dragX = remember { Animatable(0f) }
    val progress = (dragX.value / maxDrag).coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize().background(AppBg)) {
        AnimatedBackdrop()
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            HeroLogo(Modifier.fillMaxWidth().weight(0.4f))
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                Reveal(0) {
                    Text(
                        "AI-Driven Fitness, Tailored for Just You",
                        color = TextPrimary, fontSize = 38.sp, fontWeight = FontWeight.Black,
                        lineHeight = 42.sp, letterSpacing = (-0.5).sp
                    )
                }
                Spacer(Modifier.height(14.dp))
                Reveal(1) {
                    Text(
                        "Our app offers personalized workout plans, tailored nutrition advice, and real-time progress tracking.",
                        color = TextPrimary.copy(alpha = .7f), fontSize = 15.sp, lineHeight = 22.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
                Reveal(2) {
                    Text(
                        "Please read and accept the Terms of Use and Privacy Notice. VYTRIQ is a wellbeing companion, not medical advice. Share only information you are comfortable providing. If you are under 18, involve a parent or guardian in health decisions.",
                        color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Reveal(3) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = accepted,
                            onCheckedChange = { accepted = it },
                            colors = CheckboxDefaults.colors(checkedColor = Primary, checkmarkColor = TextPrimary)
                        )
                        Text("I agree to Terms & Privacy Notice", color = TextPrimary, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            // Swipe the knob to the right to continue (once terms are accepted), or tap the check.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp).height(68.dp)
                    .clip(RoundedCornerShape(24.dp)).background(CardBg).padding(horizontal = 8.dp)
                    .pointerInput(accepted) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (accepted && dragX.value >= maxDrag * .7f) onContinue()
                                    dragX.animateTo(0f, spring(dampingRatio = .7f))
                                }
                            },
                            onDragCancel = { scope.launch { dragX.animateTo(0f) } },
                            onHorizontalDrag = { change, amount ->
                                change.consume()
                                if (accepted) scope.launch { dragX.snapTo((dragX.value + amount).coerceIn(0f, maxDrag)) }
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.offset { IntOffset(dragX.value.roundToInt(), 0) }.size(52.dp)
                        .clip(RoundedCornerShape(16.dp)).background(if (accepted) Primary else ElevatedBg),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = TextPrimary) }
                Text(
                    "Swipe to Explore", color = TextPrimary.copy(alpha = 1f - progress), fontSize = 14.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(ElevatedBg)
                        .bouncy(enabled = accepted) { onContinue() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Check, contentDescription = "Continue", tint = if (accepted) TextPrimary else TextMuted) }
            }
        }
    }
}

// "Continue with Google" card: shows the signed-in account, or the sign-in button.
@Composable
private fun GoogleSignInCard(googleEmail: String, signingIn: Boolean, error: String, onSignIn: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp)) {
            if (googleEmail.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Success)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Signed in with Google", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(googleEmail, color = TextMuted, fontSize = 13.sp)
                    }
                }
            } else {
                Text("Sign in with Google", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Use your Gmail account to fill in your profile. It stays on this device.",
                    color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onSignIn,
                    enabled = !signingIn,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TextPrimary, contentColor = AppBg,
                        disabledContainerColor = ElevatedBg, disabledContentColor = TextMuted
                    )
                ) {
                    if (signingIn) CircularProgressIndicator(Modifier.size(20.dp), color = Primary, strokeWidth = 2.dp)
                    else Text("Continue with Google", fontWeight = FontWeight.Bold)
                }
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Accent, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(name: String, onName: (String) -> Unit, age: String, onAge: (String) -> Unit, country: String, onCountry: (String) -> Unit, region: String, onRegion: (String) -> Unit, googleEmail: String, signingIn: Boolean, signInError: String, onGoogleSignIn: () -> Unit, onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(AppBg)) {
        AnimatedBackdrop()
        Column(
            Modifier.fillMaxSize().systemBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Reveal(0) { BrandMark(64.dp) }
            Spacer(Modifier.height(18.dp))
            Reveal(1) {
                Column {
                    Text("Your account", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Let's set up your VYTRIQ profile.", color = TextMuted, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
            Reveal(3) {
                OutlinedTextField(value = name, onValueChange = onName, label = { Text("What should we call you?") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
            }
            Spacer(Modifier.height(10.dp))
            Reveal(4) {
                OutlinedTextField(value = age, onValueChange = { onAge(it.filter(Char::isDigit).take(3)) }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
            }
            Spacer(Modifier.height(10.dp))
            Reveal(5) {
                OutlinedTextField(value = country, onValueChange = onCountry, label = { Text("Country") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
            }
            Spacer(Modifier.height(10.dp))
            Reveal(6) {
                OutlinedTextField(value = region, onValueChange = onRegion, label = { Text("State / region (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = fieldShape, colors = fieldColors())
            }
            Spacer(Modifier.height(20.dp))
            Reveal(7) {
                Button(
                    onClick = onContinue,
                    enabled = name.isNotBlank() && (age.toIntOrNull() ?: 0) in 13..100 && country.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary, disabledContainerColor = CardBg, disabledContentColor = TextMuted)
                ) { Text("Create my profile →", fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TourScreen(page: Int, onNext: () -> Unit, onBack: () -> Unit, onDone: () -> Unit) {
    val titles = listOf("Your home, at a glance", "Train your way", "Fuel with familiar foods", "Progress without pressure")
    val descriptions = listOf("Your name, weekly activity graph and simple daily check-ins live here.", "Build a routine from your experience, schedule and available equipment—or pick a session.", "Choose your country, regional staples, food preferences and allergies for relevant meal ideas.", "Track consistency over time. Your progress is information, not a judgement.")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.FitnessCenter, Icons.Filled.Restaurant, Icons.Filled.ShowChart)
    val p = page.coerceIn(0, 3)
    val swipeThreshold = with(LocalDensity.current) { 60.dp.toPx() }
    var swipe by remember { mutableStateOf(0f) }
    Box(Modifier.fillMaxSize().background(AppBg).systemBarsPadding()) {
        AnimatedBackdrop()
        Column(
            Modifier.fillMaxSize().padding(26.dp)
                .pointerInput(p) {
                    detectHorizontalDragGestures(
                        onDragStart = { swipe = 0f },
                        onDragEnd = {
                            if (swipe < -swipeThreshold && p < 3) onNext()
                            else if (swipe > swipeThreshold && p > 0) onBack()
                        },
                        onHorizontalDrag = { _, amount -> swipe += amount }
                    )
                },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("QUICK TOUR  •  ${p + 1}/4", color = Primary, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { i ->
                    val dotWidth by animateDpAsState(if (i == p) 26.dp else 8.dp, label = "dot$i")
                    Box(Modifier.width(dotWidth).height(8.dp).clip(RoundedCornerShape(4.dp)).background(if (i == p) Primary else ElevatedBg))
                }
            }
            Spacer(Modifier.height(26.dp))
            AnimatedContent(
                targetState = p,
                transitionSpec = {
                    (fadeIn(tween(350)) + slideInHorizontally(tween(350)) { if (targetState > initialState) it / 4 else -it / 4 }) togetherWith fadeOut(tween(180))
                },
                label = "tour"
            ) { current ->
                val transition = rememberInfiniteTransition(label = "tourIcon")
                val pulse by transition.animateFloat(
                    initialValue = 1f, targetValue = 1.08f,
                    animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "tourPulse"
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(128.dp).clip(RoundedCornerShape(36.dp))
                            .background(Brush.linearGradient(listOf(CardBg, ElevatedBg)))
                            .border(1.dp, Primary.copy(alpha = .35f), RoundedCornerShape(36.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icons[current], contentDescription = null, tint = Primary,
                            modifier = Modifier.size(56.dp).graphicsLayer { scaleX = pulse; scaleY = pulse })
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(titles[current], color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(descriptions[current], color = TextMuted, fontSize = 15.sp, lineHeight = 23.sp)
                }
            }
            Spacer(Modifier.height(26.dp))
            Button(
                onClick = { if (p < 3) onNext() else onDone() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)
            ) { Text(if (p < 3) "Next feature →" else "Let's start →", fontWeight = FontWeight.Bold) }
            TextButton(onClick = onDone) { Text("Skip tour", color = TextMuted) }
        }
    }
}

// ---------- Home ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    name: String, water: Int, weekly: List<Int>,
    overviewFilter: String, onFilter: (String) -> Unit,
    workoutTime: String, breakfastTime: String, lunchTime: String, dinnerTime: String,
    lastSessionName: String, lastSessionDate: String, lastSessionDone: Boolean,
    weeklyCheckinWeek: Int, weeklyCheckinAnswer: String,
    onWater: () -> Unit, onMove: () -> Unit,
    onTrain: () -> Unit, onProgress: () -> Unit,
    onResumeLast: () -> Unit, onMarkDone: () -> Unit, onCheckin: (String) -> Unit,
    onOpenWorkout: (Workout) -> Unit, onPlayCategory: (String) -> Unit
) {
    var showReminders by remember { mutableStateOf(false) }
    val animMovement by animateIntAsState(weekly.sum(), label = "movement")
    val animWater by animateIntAsState(water, label = "water")
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
    val matching = workoutLibrary.filter { overviewFilter == "All" || it.category == overviewFilter }
    val isSunday = LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY
    val highlight = if (weekly.all { it == 0 }) todayIndex() else weekly.indexOf(weekly.maxOrNull() ?: 0)
    val maxV = (weekly.maxOrNull() ?: 0).coerceAtLeast(30).toFloat()
    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val today = todayIndex()

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 4a. Header row
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(Primary), contentAlignment = Alignment.Center) {
                    Text(name.trim().firstOrNull()?.uppercase() ?: "V", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("$greeting \uD83D\uDC4B", color = TextMuted, fontSize = 13.sp)
                    Text(name.ifBlank { "there" }, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { showReminders = true }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.NotificationsNone, contentDescription = "Your reminders", tint = TextPrimary)
                }
            }
        }
        // Resume card (highest priority after header): unfinished session from today or yesterday.
        val showResume = !lastSessionDone && lastSessionName.isNotBlank() &&
            (lastSessionDate == todayIso() || lastSessionDate == yesterdayIso())
        if (showResume) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        SectionLabel("RESUME YOUR WORKOUT")
                        Spacer(Modifier.height(8.dp))
                        Text("You didn't finish \"$lastSessionName\" yet.", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Pick it up where you left off, or log it as done.", color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onResumeLast, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) {
                            Text("Resume $lastSessionName →", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onMarkDone, modifier = Modifier.align(Alignment.End)) { Text("Mark as done", color = TextMuted) }
                    }
                }
            }
        }
        // 4b. Overview heading + 4c. filter chips
        item { Text("Overview", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        item { FilterRow(overviewFilter, onFilter) }
        // 4d. Stats card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("TOTAL MOVEMENT", color = TextMuted, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("$animMovement", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text(" min", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text("WATER CHECK-INS", color = TextMuted, fontSize = 11.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                            Text("$animWater", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth().height(120.dp), verticalAlignment = Alignment.Bottom) {
                        dayLabels.forEachIndexed { i, d ->
                            val v = weekly.getOrElse(i) { 0 }
                            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Box(
                                    Modifier.width(22.dp).height(maxOf(6f, 96f * v / maxV).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (i == highlight) Primary else Primary.copy(alpha = .35f))
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(d, color = if (i == today) Primary else TextMuted, fontSize = 12.sp,
                                    fontWeight = if (i == today) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedIconButton(onClick = onWater, modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = Primary)) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = "Water +1", modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        OutlinedIconButton(onClick = onMove, modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = Primary)) {
                            Icon(Icons.Filled.DirectionsWalk, contentDescription = "Move +10 min", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        // Sunday end-of-week check-in
        if (isSunday) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("SUNDAY CHECK-IN", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(8.dp))
                        if (weeklyCheckinWeek == weekKey()) {
                            Text(
                                if (weeklyCheckinAnswer == "yes") "You said you hit your targets this week. Nice work."
                                else "You said you didn't quite hit them. That's information, not a failure — let's adjust.",
                                color = if (weeklyCheckinAnswer == "yes") Success else TextPrimary, fontSize = 16.sp, lineHeight = 22.sp
                            )
                        } else {
                            Text("Did you hit what you were aiming for this week?", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { onCheckin("yes") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) {
                                    Text("Yes, I did", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = { onCheckin("no") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                                    Text("Not quite", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
        // 4e. Activity Summary
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Activity Summary", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("See All", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onTrain))
            }
        }
        // 4f. Two photo cards
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PhotoCard(Modifier.weight(1f), Icons.Filled.FavoriteBorder, "Heart Beats", "Strength") { onPlayCategory("Strength") }
                PhotoCard(Modifier.weight(1f), Icons.Filled.LocalFireDepartment, "Burnt Calories", "Bootcamp") { onPlayCategory("Cardio") }
            }
        }
        // Workouts matching the current Overview filter (tap opens the detail screen)
        item { Text("Matching workouts", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        items(matching.take(3)) { w ->
            Card(Modifier.fillMaxWidth().bouncy { onOpenWorkout(w) }, colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(w.icon, 48.dp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(w.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${w.minutes} min • ${w.level}", color = Accent, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Open ${w.name}", tint = Primary, modifier = Modifier.size(34.dp))
                }
            }
        }
    }

    if (showReminders) {
        ModalBottomSheet(onDismissRequest = { showReminders = false }, containerColor = CardBg, contentColor = TextPrimary) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Your reminders", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                listOf("Workout" to workoutTime, "Breakfast" to breakfastTime, "Lunch" to lunchTime, "Dinner" to dinnerTime).forEach { (label, time) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ElevatedBg).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(label, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text(time, color = Accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ---------- Workout detail ----------

@Composable
private fun WorkoutDetailScreen(workout: Workout, onBack: () -> Unit, onStart: () -> Unit, breakfastTime: String, lunchTime: String, dinnerTime: String) {
    val daily = workoutLibrary.take(3)
    val windows = listOf("Morning", "Evening", "Night")
    Column(Modifier.fillMaxSize().background(AppBg).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(320.dp)) {
            HeroArt(Modifier.fillMaxSize(), workout.icon, 140.dp)
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 16.dp).size(44.dp)) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = .4f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(20.dp))
                }
            }
            IconButton(onClick = { }, modifier = Modifier.align(Alignment.TopEnd).padding(end = 16.dp, top = 16.dp).size(44.dp)) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = .4f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = TextPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                workout.name, color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, maxLines = 2,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
            )
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoPill(Icons.Filled.Schedule, "${workout.minutes} min")
                InfoPill(Icons.Filled.LocalFireDepartment, "~${workout.minutes * 8} Cal")
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Daily Workouts", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("See All", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                daily.forEachIndexed { i, w ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(ElevatedBg).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(w.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(ElevatedBg).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text("${w.minutes} min", color = TextPrimary, fontSize = 12.sp)
                                }
                                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(ElevatedBg).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text(windows[i % windows.size], color = Accent, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)).background(CardBg), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = "Open ${w.name}", tint = Primary, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
            Text("Nutrition Plans", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Breakfast" to breakfastTime, "Lunch" to lunchTime, "Dinner" to dinnerTime).forEach { (label, time) ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ElevatedBg).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(label, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text(time, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)
            ) { Text("Start ${workout.name} →", fontWeight = FontWeight.Bold) }
        }
    }
}

// ---------- Train ----------

@Composable
private fun CustomWorkoutBuilder(customWorkouts: List<String>, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    var newName by rememberSaveable { mutableStateOf("") }
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("CREATE YOUR OWN WORKOUT", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
            OutlinedTextField(
                value = newName, onValueChange = { newName = it.take(40) }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Workout name") }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors()
            )
            Button(
                onClick = { onAdd(newName.trim()); newName = "" },
                enabled = newName.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary, disabledContainerColor = ElevatedBg, disabledContentColor = TextMuted)
            ) { Text("Add", fontWeight = FontWeight.Bold) }
            customWorkouts.forEach { c ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ElevatedBg)
                        .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(c, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onRemove(c) }) { Icon(Icons.Filled.Close, contentDescription = "Remove $c", tint = TextMuted) }
                }
            }
        }
    }
}


@Composable
private fun TrainScreen(age: String, goal: String, experience: String, days: String, equipment: String, onGoal: (String) -> Unit, onExperience: (String) -> Unit, onDays: (String) -> Unit, onEquipment: (String) -> Unit, planReady: Boolean, onCreate: () -> Unit, active: String, seconds: Int, running: Boolean, filter: String, onFilter: (String) -> Unit, onPause: () -> Unit, onFinish: () -> Unit, onOpen: (Workout) -> Unit, workoutTime: String, onWorkoutTime: (String) -> Unit, customWorkouts: List<String>, onAddCustom: (String) -> Unit, onRemoveCustom: (String) -> Unit, onStartSession: (String) -> Unit) {
    val sessions = workoutLibrary
        .filter { (age.toIntOrNull() ?: 18) >= 13 || it.level != "Intermediate" }
        .filter { filter == "All" || it.category == filter }
    val listState = rememberLazyListState()
    // Workout flow. Drafts are stored under "wq_", the saved plan's answers under "wp_".
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("vytriq_local", Context.MODE_PRIVATE) }
    var workoutMode by remember { mutableIntStateOf(0) } // 0 hub, 1 questions, 2 building, 3 plan
    var wAnswers by remember { mutableStateOf(loadWorkoutMap(prefs, "wq_").ifEmpty { loadWorkoutMap(prefs, "wp_") }) }
    var wPlanAnswers by remember { mutableStateOf(loadWorkoutMap(prefs, "wp_")) }
    var wHasPlan by remember { mutableStateOf(prefs.getBoolean("wplan", false)) }
    var wDone by remember { mutableStateOf(prefs.getStringSet("wdone", emptySet())?.toSet() ?: emptySet()) }
    var wHistory by remember { mutableStateOf(prefs.getStringSet("whist", emptySet())?.toSet() ?: emptySet()) }
    val weekPlan = remember(wPlanAnswers) { buildWeekPlan(wPlanAnswers) }
    val scope = rememberCoroutineScope()
    if (workoutMode == 1) {
        WorkoutQuestionnaire(
            answers = wAnswers, prefill = age,
            onAnswer = { k, v -> wAnswers = wAnswers + (k to v); saveWorkoutMap(prefs, "wq_", wAnswers) },
            onExit = { workoutMode = 0 },
            onDone = { workoutMode = 2 }
        )
        return
    }
    if (workoutMode == 2) {
        WorkoutGenerating {
            wPlanAnswers = wAnswers
            saveWorkoutMap(prefs, "wp_", wAnswers)
            prefs.edit().putBoolean("wplan", true).putStringSet("wdone", emptySet()).apply()
            wDone = emptySet()
            wHasPlan = true
            workoutMode = 3
        }
        return
    }
    if (workoutMode == 3) {
        WorkoutPlanView(
            plan = weekPlan, done = wDone, history = wHistory,
            workoutTime = workoutTime, onWorkoutTime = onWorkoutTime,
            onToggle = { key ->
                wDone = if (key in wDone) wDone - key else wDone + key
                prefs.edit().putStringSet("wdone", wDone).apply()
            },
            onComplete = { dayIndex ->
                val d = weekPlan.days[dayIndex]
                wHistory = wHistory + "${todayIso()}|${d.weekday}|${d.title}"
                prefs.edit().putStringSet("whist", wHistory).apply()
            },
            onBack = { workoutMode = 0 }
        )
        return
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), state = listState, contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 0: hero. Its button opens the questionnaire.
        item {
            ExploreHero(
                kicker = "TRAIN", title = "Your training.", accent = "Your rules.",
                body = "Choose a style to explore, or build a routine around your goal, schedule and equipment.",
                cta = "Build your personalised routine",
                onCta = { workoutMode = 1 }
            )
        }
        // 1-2: explore tiles. Each tile filters the session list below (index 9).
        item { SectionHead("Explore workouts", "Find your training style.", "View all") { onFilter("All"); scope.launch { listState.animateScrollToItem(9) } } }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExploreTile("Strength", "Build muscle and get stronger", Icons.Filled.FitnessCenter, Modifier.weight(1f), photo = R.drawable.train_strength) { onFilter("Strength"); scope.launch { listState.animateScrollToItem(9) } }
                    ExploreTile("Bodyweight", "Train anywhere", Icons.Filled.Accessibility, Modifier.weight(1f), photo = R.drawable.train_bodyweight) { onFilter("Body"); scope.launch { listState.animateScrollToItem(9) } }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExploreTile("Cardio", "Boost stamina", Icons.Filled.DirectionsRun, Modifier.weight(1f), photo = R.drawable.train_cardio) { onFilter("Cardio"); scope.launch { listState.animateScrollToItem(9) } }
                    ExploreTile("Legs", "Strong lower body", Icons.Filled.DirectionsWalk, Modifier.weight(1f), photo = R.drawable.train_legs) { onFilter("Legs"); scope.launch { listState.animateScrollToItem(9) } }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExploreTile("Mobility", "Relax and recharge", Icons.Filled.SelfImprovement, Modifier.weight(1f), photo = R.drawable.train_mobility) { onFilter("Mobility"); scope.launch { listState.animateScrollToItem(9) } }
                    ExploreTile("All sessions", "See the full library", Icons.Filled.Repeat, Modifier.weight(1f), photo = R.drawable.train_fullbody) { onFilter("All"); scope.launch { listState.animateScrollToItem(9) } }
                }
            }
        }
        // 3-4: featured plan.
        item { SectionHead("Popular plans", "Ready to follow, for every level.") }
        item {
            ProgrammeCard(
                title = "Full-body foundations",
                detail = "A gentle start to build strength with your own bodyweight.",
                meta = "20 min • Beginner",
                photo = R.drawable.train_fullbody,
                onOpen = { onOpen(workoutLibrary.first()) }
            )
        }
        // 5-6: your routine. Opens the questionnaire, or shows the saved plan.
        item { SectionHead("Your routine", "Built from your answers and saved on this device.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (wHasPlan) {
                        Text("ACTIVE PLAN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                        Text(weekPlan.summary, color = TextPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                        Text("Completed sessions: ${wHistory.size}", color = TextMuted, fontSize = 13.sp)
                        Button(onClick = { workoutMode = 3 }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) { Text("View my plan", fontWeight = FontWeight.Bold) }
                        TextButton(onClick = { workoutMode = 1 }) { Text("Change my answers", color = Accent) }
                    } else {
                        Text("Answer 15 quick questions, one at a time. Your routine is built from your answers.", color = TextPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                        Button(onClick = { workoutMode = 1 }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) { Text("Build my routine", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            if (active.isNotBlank()) Card(colors = CardDefaults.cardColors(containerColor = ElevatedBg), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SESSION IN PROGRESS", color = Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(active, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("%02d:%02d".format(seconds / 60, seconds % 60), color = Accent, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onPause, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) { Text(if (running) "Pause" else "Resume", fontWeight = FontWeight.Bold) }
                        OutlinedButton(onClick = onFinish, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(48.dp)) { Text("Finish", color = TextPrimary) }
                    }
                }
            }
        }
        item { CustomWorkoutBuilder(customWorkouts, onAddCustom, onRemoveCustom) }
        item { SectionLabel("EXPLORE SESSIONS") }   // index 9
        item { FilterRow(filter, onFilter) }
        items(customWorkouts) { c ->
            Card(Modifier.fillMaxWidth().bouncy { onStartSession(c) }, colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Filled.Star, 48.dp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Your custom session", color = TextMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(2.dp))
                        Text("Tap to start", color = Accent, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Start $c", tint = Primary, modifier = Modifier.size(34.dp))
                }
            }
        }
        if (sessions.isEmpty()) item { Text("No sessions match this filter yet. Choose All to see everything.", color = TextMuted, fontSize = 13.sp) }
        items(sessions) { w ->
            Card(Modifier.fillMaxWidth().bouncy { onOpen(w) }, colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(w.icon, 48.dp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(w.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(w.detail, color = TextMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(2.dp))
                        Text("${w.minutes} min • ${w.level}", color = Accent, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Open ${w.name}", tint = Primary, modifier = Modifier.size(34.dp))
                }
            }
        }
        item { Text("Move at a comfortable pace. Stop if you feel pain, dizziness or unwell. If you have a health concern, ask a qualified professional before starting.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

// ---------- Workout flow: questionnaire, building, plan ----------

// Saved maps are stored with a prefix in the same local preferences file.
private fun loadWorkoutMap(prefs: android.content.SharedPreferences, prefix: String): Map<String, String> =
    prefs.all.filterKeys { it.startsWith(prefix) }
        .mapKeys { it.key.removePrefix(prefix) }
        .mapValues { it.value?.toString().orEmpty() }

private fun saveWorkoutMap(prefs: android.content.SharedPreferences, prefix: String, values: Map<String, String>) {
    val editor = prefs.edit()
    prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
    values.forEach { (k, v) -> editor.putString(prefix + k, v) }
    editor.apply()
}

// One question at a time. Choices advance on tap; the rest use Next. Back returns to the previous question.
// Used by the workout and meal questionnaires.
@Composable
private fun WorkoutQuestionnaire(answers: Map<String, String>, prefill: String, questions: List<WorkoutQuestion> = workoutQuestions, finalLabel: String = "Build my routine", onAnswer: (String, String) -> Unit, onExit: () -> Unit, onDone: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    val total = questions.size
    val progress by animateFloatAsState((index + 1f) / total, tween(400), label = "wqProgress")
    val next: () -> Unit = { if (index < total - 1) index++ else onDone() }
    BackHandler { if (index > 0) index-- else onExit() }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (index > 0) index-- else onExit() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Spacer(Modifier.weight(1f))
            Text("${index + 1} of $total", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = Primary,
            trackColor = CardBg
        )
        Spacer(Modifier.height(18.dp))
        AnimatedContent(
            targetState = index,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(260)) + slideInHorizontally(tween(320)) { if (targetState > initialState) it / 5 else -it / 5 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(260)) { if (targetState > initialState) -it / 5 else it / 5 })
            },
            label = "wqPage"
        ) { i ->
            QuestionPage(questions[i], answers, prefill, onAnswer, next, isLast = i == total - 1, finalLabel = finalLabel)
        }
    }
}

@Composable
private fun QuestionPage(q: WorkoutQuestion, answers: Map<String, String>, prefill: String, onAnswer: (String, String) -> Unit, next: () -> Unit, isLast: Boolean, finalLabel: String) {
    val scope = rememberCoroutineScope()
    val current = answers[q.id].orEmpty()
    val picks = current.split("|").filter { it.isNotBlank() }.toSet()
    // A detail field appears when a trigger choice is picked. Those choices do not auto-advance.
    val expands = q.detailKey.isNotBlank() && when (q.kind) {
        QKind.Choice -> current in q.detailTriggers
        QKind.Multi -> picks.any { it in q.detailTriggers }
        else -> false
    }
    val showNext = q.kind == QKind.Number || q.kind == QKind.Text || q.kind == QKind.Multi || q.kind == QKind.Search || expands
    val query = answers[q.id + "_search"].orEmpty()
    val matches = q.options.filter { query.isBlank() || it.contains(query, ignoreCase = true) }.take(6)
    val canNext = when (q.kind) {
        QKind.Number -> current.toIntOrNull()?.let { it in 13..100 } == true
        QKind.Multi -> picks.isNotEmpty()
        QKind.Text -> true
        QKind.Choice -> current.isNotBlank()
        QKind.Search -> current.isNotBlank()
    }
    LaunchedEffect(q.id) {
        if (q.kind == QKind.Number && current.isBlank() && prefill.isNotBlank()) onAnswer(q.id, prefill)
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(q.text, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Black, lineHeight = 32.sp)
        if (q.hint.isNotBlank()) Text(q.hint, color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(6.dp))
        when (q.kind) {
            QKind.Number -> FilledField(current, { onAnswer(q.id, it.filter(Char::isDigit).take(3)) }, "Your age")
            QKind.Text -> FilledField(current, { onAnswer(q.id, it) }, "Type here (optional)")
            QKind.Search -> {
                FilledField(query, { onAnswer(q.id + "_search", it) }, "Search")
                matches.forEach { opt ->
                    OptionCard(opt, selected = current == opt) {
                        onAnswer(q.id, opt)
                        scope.launch { delay(230); next() }
                    }
                }
                if (matches.isEmpty()) Text("No match yet. Try another spelling.", color = TextMuted, fontSize = 13.sp)
            }
            QKind.Choice -> q.options.forEach { opt ->
                OptionCard(opt, selected = current == opt) {
                    onAnswer(q.id, opt)
                    if (opt !in q.detailTriggers) scope.launch { delay(230); next() }
                }
            }
            QKind.Multi -> q.options.forEach { opt ->
                OptionCard(opt, selected = opt in picks) {
                    val updated = when {
                        opt in picks -> picks - opt
                        q.exclusive.isNotBlank() && opt == q.exclusive -> setOf(opt)
                        else -> (picks - q.exclusive) + opt
                    }
                    onAnswer(q.id, updated.joinToString("|"))
                }
            }
        }
        if (expands) {
            FilledField(answers[q.detailKey].orEmpty(), { onAnswer(q.detailKey, it) }, "Describe it (optional)")
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (q.optional && current.isBlank()) TextButton(onClick = next) { Text("Skip", color = TextMuted) }
            Spacer(Modifier.weight(1f))
            if (showNext) {
                Button(
                    onClick = next, enabled = canNext,
                    shape = RoundedCornerShape(16.dp), modifier = Modifier.height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary, disabledContainerColor = CardBg, disabledContentColor = TextMuted)
                ) { Text(if (isLast) finalLabel else "Next", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun OptionCard(label: String, selected: Boolean, onClick: () -> Unit) {
    val border by animateColorAsState(if (selected) Accent else CardBg, tween(220), label = "optBorder")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(if (selected) ElevatedBg else CardBg)
            .border(2.dp, border, RoundedCornerShape(18.dp))
            .bouncy(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 16.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Accent)
    }
}

// Shown while the plan is built from the answers. Uses the same pulse for every build.
@Composable
private fun WorkoutGenerating(title: String = "Building your routine", body: String = "Balancing your days, rest and recovery from your answers.", onReady: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "generating")
    val pulse by inf.animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    LaunchedEffect(Unit) { delay(1800); onReady() }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(
            Modifier.size(132.dp).graphicsLayer { scaleX = pulse; scaleY = pulse }
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Accent.copy(alpha = .6f), Primary.copy(alpha = .2f), Color.Transparent))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(body, color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun WorkoutPlanView(plan: WeekPlan, done: Set<String>, history: Set<String>, workoutTime: String, onWorkoutTime: (String) -> Unit, onToggle: (String) -> Unit, onComplete: (Int) -> Unit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var dayIndex by remember { mutableIntStateOf(plan.days.indexOfFirst { it.isWorkout }.coerceAtLeast(0)) }
    var confirm by remember { mutableStateOf(false) }
    val day = plan.days[dayIndex]
    val allDone = day.isWorkout && day.exercises.indices.all { "$dayIndex:$it" in done }
    val completedToday = day.isWorkout && history.any { it.startsWith("${todayIso()}|${day.weekday}|") }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Train", tint = TextPrimary) }
                Column {
                    Text("YOUR ROUTINE", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                    Text(plan.summary, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PROGRESSION", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                    Text(plan.progression, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                    plan.notes.forEach { Text("• $it", color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                plan.days.forEachIndexed { i, d ->
                    DayChip(d.weekday, d.isWorkout, i == dayIndex, Modifier.weight(1f)) { dayIndex = i }
                }
            }
        }
        item { TimePickerRow("Remind me at", workoutTime, onWorkoutTime) }
        if (!day.isWorkout) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = ElevatedBg), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("RECOVERY", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                        Text(day.restNote, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                }
            }
        } else {
            item { key(dayIndex) { RestTimer(day.exercises.firstOrNull()?.restSec ?: 60) } }
            item { SectionHead(day.title, "About ${day.minutes} min • ${day.exercises.size} exercises") }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("WARM-UP", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                        day.warmUp.forEach { Text("• $it", color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp) }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    day.exercises.forEachIndexed { i, pe ->
                        ExerciseCard(pe, done = "$dayIndex:$i" in done) { onToggle("$dayIndex:$i") }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("COOL-DOWN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                        day.cooldown.forEach { Text("• $it", color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp) }
                    }
                }
            }
            item {
                Button(
                    onClick = { confirm = true },
                    enabled = allDone && !completedToday,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary, disabledContainerColor = CardBg, disabledContentColor = TextMuted)
                ) {
                    Text(
                        when {
                            completedToday -> "Completed today"
                            allDone -> "Complete session"
                            else -> "Tick every exercise to finish"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Text("Move at a comfortable pace. Stop if you feel pain, dizziness or unwell. If you have a health concern, ask a qualified professional before starting.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Mark this session complete?") },
            text = { Text("It will be added to your completed sessions.") },
            confirmButton = { TextButton(onClick = { confirm = false; onComplete(dayIndex) }) { Text("Complete", color = Primary, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Not yet", color = TextMuted) } }
        )
    }
}

// Rest countdown between sets. The ring animates as time runs down; the phone buzzes when rest ends.
@Composable
private fun RestTimer(plannedSeconds: Int) {
    val haptic = LocalHapticFeedback.current
    var total by remember { mutableIntStateOf(plannedSeconds.coerceAtLeast(10)) }
    var left by remember { mutableIntStateOf(total) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && left > 0) {
            delay(1000)
            if (running) left -= 1
        }
        if (running && left <= 0) {
            running = false
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    val progress by animateFloatAsState(if (total == 0) 0f else left / total.toFloat(), tween(900, easing = LinearEasing), label = "restProgress")
    val presets = listOf(30, 60, 90).toMutableList().apply { if (plannedSeconds !in this) add(plannedSeconds) }.distinct()
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("REST TIMER", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
            Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), color = Primary, trackColor = ElevatedBg, strokeWidth = 10.dp)
                Text("%d:%02d".format(left / 60, left % 60), color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { sec ->
                    SelectChip(if (sec % 60 == 0) "${sec / 60} min" else "${sec}s", selected = total == sec) {
                        total = sec; left = sec; running = false
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { if (left == 0) left = total; running = !running },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)
                ) {
                    Text(
                        when {
                            running -> "Pause"
                            left == 0 -> "Start again"
                            left < total -> "Resume"
                            else -> "Start rest"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = { running = false; left = total }) { Text("Reset", color = TextMuted) }
            }
        }
    }
}

@Composable
private fun DayChip(label: String, workout: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Primary else CardBg, tween(260), label = "dayBg")
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(bg).bouncy(onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = if (selected) TextPrimary else TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Box(Modifier.padding(top = 6.dp).size(6.dp).clip(CircleShape).background(if (workout) Success else Color.Transparent))
    }
}

// Instructor demo: cross-fades between the start pose (ex_<name>_a) and the end pose (ex_<name>_b).
// Images are looked up by name at runtime, so exercises without images show nothing and the app still builds.
// With reduced motion on, only the start pose is shown.
@Composable
private fun InstructorDemo(exerciseName: String) {
    val ctx = LocalContext.current
    val slug = exerciseName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    val startId = remember(slug) { ctx.resources.getIdentifier("ex_${slug}_a", "drawable", ctx.packageName) }
    val endId = remember(slug) { ctx.resources.getIdentifier("ex_${slug}_b", "drawable", ctx.packageName) }
    val reduce = LocalReduceMotion.current
    val loop = rememberInfiniteTransition(label = "demoLoop")
    val phase by loop.animateFloat(
        0f, 1f,
        infiniteRepeatable(keyframes<Float> { durationMillis = 2400; 0f at 0; 0f at 600; 1f at 1300; 1f at 1800; 0f at 2400 }, RepeatMode.Restart),
        label = "demoPhase"
    )
    if (startId == 0) return
    Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(AppBg)) {
        Image(
            painter = painterResource(startId), contentDescription = "Instructor demonstrating $exerciseName",
            contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()
        )
        if (endId != 0 && !reduce) {
            Image(
                painter = painterResource(endId), contentDescription = null,
                contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize(), alpha = phase
            )
        }
    }
}

@Composable
private fun ExerciseCard(pe: PlannedExercise, done: Boolean, onToggle: () -> Unit) {
    val edge by animateColorAsState(if (done) Success else CardBg, tween(300), label = "exerciseEdge")
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.5.dp, edge, RoundedCornerShape(18.dp))
            .bouncy(onClick = onToggle)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        InstructorDemo(pe.exercise.name)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(pe.exercise.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${pe.sets} × ${pe.reps} • rest ${pe.restSec}s" + if (pe.extraSet) " • extra set" else "", color = Accent, fontSize = 13.sp)
            }
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(if (done) Success else ElevatedBg),
                contentAlignment = Alignment.Center
            ) {
                if (done) Icon(Icons.Filled.Check, contentDescription = "Done", tint = AppBg, modifier = Modifier.size(18.dp))
            }
        }
        Text(pe.exercise.how, color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp)
        Text("Alternative: ${pe.exercise.alternative}", color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

// ---------- Fuel: questionnaire, rule-based meal plan, completion ----------

private fun loadFuelSet(prefs: android.content.SharedPreferences, key: String): Set<String> =
    prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

// Fuel tab. Modes: 0 hub, 1 questionnaire, 2 building, 3 plan, 4 category, 5 recipe.
// Plans, progress and history are saved on this device. Plans are rule-based, not AI.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FuelScreen(age: String, breakfastTime: String, onBreakfast: (String) -> Unit, lunchTime: String, onLunch: (String) -> Unit, dinnerTime: String, onDinner: (String) -> Unit, mealCount: Int, onMealCount: (Int) -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("vytriq_local", Context.MODE_PRIVATE) }
    var mode by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf("") }
    var recipe by remember { mutableStateOf<Recipe?>(null) }
    var recipeReturn by remember { mutableIntStateOf(4) }
    var fAnswers by remember { mutableStateOf(loadWorkoutMap(prefs, "fq_").ifEmpty { loadWorkoutMap(prefs, "fp_") }) }
    var fPlanAnswers by remember { mutableStateOf(loadWorkoutMap(prefs, "fp_")) }
    var fHasPlan by remember { mutableStateOf(prefs.getBoolean("fplan", false)) }
    var fDayIndex by remember { mutableIntStateOf(0) }
    var fDone by remember { mutableStateOf(loadFuelSet(prefs, "fdone")) }
    var fSkip by remember { mutableStateOf(loadFuelSet(prefs, "fskip")) }
    var fHistory by remember { mutableStateOf(loadFuelSet(prefs, "fhist")) }
    val mealPlan = remember(fPlanAnswers) { buildMealPlan(fPlanAnswers) }
    LaunchedEffect(fHistory.size) { onMealCount(fHistory.size) }
    BackHandler(enabled = mode == 3 || mode == 4 || mode == 5) {
        mode = if (mode == 5) recipeReturn else 0
    }

    fun persistFuel() {
        prefs.edit().putStringSet("fdone", fDone).putStringSet("fskip", fSkip).putStringSet("fhist", fHistory).apply()
    }
    // History keeps one entry per meal per day. Undoing today's mark removes today's entry only.
    fun removeTodayEntry(key: String) {
        val prefix = "${todayIso()}|$key|"
        fHistory = fHistory.filterNot { it.startsWith(prefix) }.toSet()
    }
    fun markEaten(key: String, name: String) {
        if (key in fDone) {
            fDone = fDone - key
            removeTodayEntry(key)
        } else {
            fDone = fDone + key
            fSkip = fSkip - key
            removeTodayEntry(key)
            fHistory = fHistory + "${todayIso()}|$key|$name"
        }
        persistFuel()
    }
    // Skipping is never a failure. It only changes the meal's status.
    fun markSkipped(key: String) {
        if (key in fSkip) {
            fSkip = fSkip - key
        } else {
            if (key in fDone) { fDone = fDone - key; removeTodayEntry(key) }
            fSkip = fSkip + key
        }
        persistFuel()
    }
    fun openPlan() {
        fDayIndex = mealPlan.days.indices.firstOrNull { d -> mealPlan.days[d].meals.indices.any { i -> "$d:$i" !in fDone && "$d:$i" !in fSkip } } ?: 0
        mode = 3
    }

    if (mode == 1) {
        WorkoutQuestionnaire(
            answers = fAnswers, prefill = age, questions = mealQuestions, finalLabel = "Build my meal plan",
            onAnswer = { k, v -> fAnswers = fAnswers + (k to v); saveWorkoutMap(prefs, "fq_", fAnswers) },
            onExit = { mode = if (fHasPlan) 3 else 0 },
            onDone = { mode = 2 }
        )
        return
    }
    if (mode == 2) {
        WorkoutGenerating(title = "Building your meal plan", body = "Balancing meals, recipes and your preferences. Rule-based, not AI.") {
            fPlanAnswers = fAnswers
            saveWorkoutMap(prefs, "fp_", fAnswers)
            fDone = emptySet()
            fSkip = emptySet()
            fHasPlan = true
            prefs.edit().putBoolean("fplan", true).apply()
            persistFuel()
            fDayIndex = 0
            mode = 3
        }
        return
    }
    if (mode == 3) {
        FuelPlanView(
            plan = mealPlan, dayIndex = fDayIndex, onDay = { fDayIndex = it },
            done = fDone, skipped = fSkip,
            onEatMeal = { key, name -> markEaten(key, name) },
            onSkipMeal = { key -> markSkipped(key) },
            onOpen = { recipe = it; recipeReturn = 3; mode = 5 },
            onReplace = { mode = 1 },
            onBack = { mode = 0 },
            breakfastTime = breakfastTime, onBreakfast = onBreakfast,
            lunchTime = lunchTime, onLunch = onLunch,
            dinnerTime = dinnerTime, onDinner = onDinner
        )
        return
    }
    if (mode == 4) {
        FuelCategoryView(category = category, recipes = recipesForCategory(category), onBack = { mode = 0 }, onOpen = { recipe = it; recipeReturn = 4; mode = 5 })
        return
    }
    val openRecipe = recipe
    if (mode == 5 && openRecipe != null) {
        RecipeDetailView(openRecipe, onBack = { mode = recipeReturn })
        return
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            ExploreHero(
                kicker = "FUEL", title = "Balanced food,", accent = "made personal.",
                body = "Answer 11 quick questions to get a 7-day meal plan with recipes, a grocery list and regional options.",
                cta = "Build Your Personalised Meal Plan",
                onCta = { mode = 1 }
            )
        }
        if (fHasPlan) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("YOUR SAVED PLAN", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                        Text(mealPlan.summary, color = TextPrimary, fontSize = 15.sp, lineHeight = 21.sp)
                        Text("Meals logged: ${fHistory.size}", color = TextMuted, fontSize = 13.sp)
                        Button(onClick = { openPlan() }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) { Text("View my plan", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item { SectionHead("Explore Meal Plans", "Browse dishes by cuisine, diet and time.") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                fuelCategories.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { label ->
                            ExploreTile(label, "${recipesForCategory(label).size} dishes", fuelCategoryIcon(label), Modifier.weight(1f), photo = fuelCategoryPhoto(label)) { category = label; mode = 4 }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Text("Balanced meal ideas, not a calorie target or weight-loss plan. Recipes are rule-based examples, not AI-generated. Check every label for allergens.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private fun fuelCategoryPhoto(label: String): Int = when (label) {
    "South Indian" -> R.drawable.fuel_south_indian
    "North Indian" -> R.drawable.fuel_north_indian
    "Continental" -> R.drawable.fuel_continental
    "Mediterranean" -> R.drawable.fuel_mediterranean
    "Asian" -> R.drawable.fuel_asian
    "Vegetarian" -> R.drawable.fuel_vegetarian
    "Vegan" -> R.drawable.fuel_vegan
    "Eggetarian" -> R.drawable.fuel_eggetarian
    "Non-vegetarian" -> R.drawable.fuel_non_vegetarian
    "Balanced" -> R.drawable.fuel_balanced
    "Quick" -> R.drawable.fuel_quick
    else -> R.drawable.fuel_budget
}

private fun fuelCategoryIcon(label: String): ImageVector = when (label) {
    "South Indian" -> Icons.Filled.Restaurant
    "North Indian" -> Icons.Filled.LocalFireDepartment
    "Continental" -> Icons.Filled.Star
    "Mediterranean" -> Icons.Filled.Spa
    "Asian" -> Icons.Filled.Repeat
    "Vegetarian", "Vegan" -> Icons.Filled.Spa
    "Eggetarian" -> Icons.Filled.Star
    "Non-vegetarian" -> Icons.Filled.FitnessCenter
    "Balanced" -> Icons.Filled.SelfImprovement
    "Quick" -> Icons.Filled.Bolt
    else -> Icons.Filled.Star
}

@Composable
private fun FuelCategoryView(category: String, recipes: List<Recipe>, onBack: () -> Unit, onOpen: (Recipe) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Image(
                painter = painterResource(fuelCategoryPhoto(category)), contentDescription = category,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(22.dp))
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Fuel", tint = TextPrimary) }
                Column {
                    Text("EXPLORE MEAL PLANS", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                    Text(category, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        if (recipes.isEmpty()) item { Text("No dishes in this category yet.", color = TextMuted, fontSize = 13.sp) }
        items(recipes) { r -> RecipeCard(r) { onOpen(r) } }
        item { Text("Recipes are for 2 servings. Check every label for allergens and ingredient changes.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun RecipeCard(r: Recipe, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().raisedSurface(RoundedCornerShape(18.dp)).bouncy(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(r.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("${r.minutes} min • ${dietLabel(r.diet)} • ${r.cuisine}", color = Accent, fontSize = 13.sp)
            Text(allergenLine(r), color = TextMuted, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ArrowForward, contentDescription = "Open ${r.name}", tint = Primary)
    }
}

@Composable
private fun RecipeDetailView(r: Recipe, onBack: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary) }
                Column(Modifier.weight(1f)) {
                    Text("RECIPE • FOR 2 SERVINGS", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                    Text(r.name, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black, lineHeight = 28.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill(Icons.Filled.Schedule, "${r.minutes} min")
                InfoPill(Icons.Filled.Restaurant, dietLabel(r.diet))
            }
        }
        item { DetailSection("INGREDIENTS", r.ingredients) }
        item { DetailSection("PREPARATION", r.steps, numbered = true) }
        item { DetailSection("SUBSTITUTIONS", r.subs) }
        item { DetailSection("ALLERGENS & SAFETY", listOf(allergenLine(r), "Ingredients vary by brand. Read labels, and speak to a professional about any allergy.")) }
        item { Text("Rule-based recipe, not AI. Not medical advice.", color = TextMuted, fontSize = 12.sp) }
    }
}

@Composable
private fun DetailSection(title: String, lines: List<String>, numbered: Boolean = false) {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
            lines.forEachIndexed { i, line ->
                Text(if (numbered) "${i + 1}. $line" else "• $line", color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun FuelPlanView(
    plan: MealPlan, dayIndex: Int, onDay: (Int) -> Unit,
    done: Set<String>, skipped: Set<String>,
    onEatMeal: (String, String) -> Unit, onSkipMeal: (String) -> Unit,
    onOpen: (Recipe) -> Unit, onReplace: () -> Unit, onBack: () -> Unit,
    breakfastTime: String, onBreakfast: (String) -> Unit, lunchTime: String, onLunch: (String) -> Unit,
    dinnerTime: String, onDinner: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val haptic = LocalHapticFeedback.current
    val day = plan.days[dayIndex]
    val total = day.meals.size
    val eaten = day.meals.indices.count { "$dayIndex:$it" in done }
    val skippedCount = day.meals.indices.count { "$dayIndex:$it" in skipped }
    val progress by animateFloatAsState(if (total == 0) 0f else eaten.toFloat() / total, tween(450), label = "dayProgress")
    var showGroceries by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Fuel", tint = TextPrimary) }
                Column(Modifier.weight(1f)) {
                    Text("YOUR MEAL PLAN • RULE-BASED", color = Accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                    Text(plan.summary, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("BALANCED GOAL", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                    Text(plan.goalNote, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                plan.days.forEachIndexed { i, d ->
                    DayChip("D${i + 1}", workout = d.meals.indices.all { "$i:$it" in done }, selected = i == dayIndex, modifier = Modifier.weight(1f)) { onDay(i) }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = ElevatedBg), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("DAY ${dayIndex + 1}", color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text("$eaten of $total eaten", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = Success, trackColor = CardBg
                    )
                    Text(if (skippedCount > 0) "$skippedCount skipped. That's fine. Plans adapt to your day." else "Mark meals as you eat them. Skipping is always fine.", color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                day.meals.forEachIndexed { i, pm ->
                    val key = "$dayIndex:$i"
                    MealCard(
                        slot = pm.slot, recipe = pm.recipe, note = pm.note,
                        eaten = key in done, skipped = key in skipped,
                        onOpen = { pm.recipe?.let { onOpen(it) } },
                        onEat = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            pm.recipe?.let { onEatMeal(key, it.name) }
                        },
                        onSkip = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipMeal(key)
                        }
                    )
                }
            }
        }
        item { DetailSection("LOCAL & REGIONAL OPTIONS", plan.regional) }
        item { DetailSection("SAFETY & NOTES", plan.safety) }
        item {
            OutlinedButton(onClick = { showGroceries = !showGroceries }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text(if (showGroceries) "Hide grocery list" else "Show grocery list (${plan.groceries.size} items)", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
        item {
            AnimatedVisibility(visible = showGroceries, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                DetailSection("GROCERY LIST • THIS WEEK", plan.groceries)
            }
        }
        item { MealTimesCard(breakfastTime, onBreakfast, lunchTime, onLunch, dinnerTime, onDinner) }
        item {
            OutlinedButton(onClick = onReplace, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Build a new plan (replaces this one)", color = Accent, fontWeight = FontWeight.Bold)
            }
        }
        item { Text("Your completed meal history is kept when you build a new plan. Skipped meals are never counted as failures.", color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun MealCard(slot: String, recipe: Recipe?, note: String, eaten: Boolean, skipped: Boolean, onOpen: () -> Unit, onEat: () -> Unit, onSkip: () -> Unit) {
    val edge by animateColorAsState(if (eaten) Success else CardBg, tween(300), label = "mealEdge")
    Column(
        Modifier.fillMaxWidth().raisedSurface(RoundedCornerShape(18.dp))
            .border(1.5.dp, edge, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(slot.uppercase(), color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
        if (recipe == null) {
            Text(note, color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
        } else {
            Column(Modifier.fillMaxWidth().bouncy(onClick = onOpen), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(recipe.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${recipe.minutes} min • ${dietLabel(recipe.diet)} • ${recipe.cuisine} • tap for recipe", color = Accent, fontSize = 12.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onEat, enabled = recipe != null,
                modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (eaten) Success else Primary, contentColor = if (eaten) AppBg else TextPrimary, disabledContainerColor = CardBg, disabledContentColor = TextMuted)
            ) { Text(if (eaten) "Eaten • undo" else "Mark eaten", fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = onSkip, enabled = recipe != null, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(14.dp)) {
                Text(if (skipped) "Skipped • undo" else "Skip", color = TextPrimary)
            }
        }
    }
}

// Hero banner used at the top of Train and Fuel.
@Composable
private fun ExploreHero(kicker: String, title: String, accent: String, body: String, cta: String, onCta: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Accent.copy(alpha = .45f), Primary.copy(alpha = .22f), CardBg)))
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(kicker, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(title, color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Black, lineHeight = 34.sp)
            Text(accent, color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Black, lineHeight = 34.sp)
            Text(body, color = TextPrimary.copy(alpha = .8f), fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(4.dp))
            Button(onClick = onCta, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(cta, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Title row for a section, with an optional text action on the right.
@Composable
private fun SectionHead(title: String, subtitle: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextMuted, fontSize = 13.sp)
        }
        if (action != null) TextButton(onClick = onAction) { Text("$action →", color = Accent, fontWeight = FontWeight.Bold) }
    }
}

// Square-ish tappable tile with an icon, title and one line of detail.
@Composable
private fun ExploreTile(title: String, detail: String, icon: ImageVector, modifier: Modifier, photo: Int? = null, onClick: () -> Unit) {
    if (photo != null) {
        Box(modifier.height(170.dp).raisedSurface(RoundedCornerShape(22.dp)).bouncy(onClick = onClick)) {
            Image(painter = painterResource(photo), contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, AppBg.copy(alpha = .92f)))))
            Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp)
                Text(detail, color = TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        return
    }
    Column(
        modifier.height(150.dp).raisedSurface(RoundedCornerShape(20.dp))
            .bouncy(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(Primary.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(22.dp))
        }
        Column {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 19.sp)
            Text(detail, color = TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ProgrammeCard(title: String, detail: String, meta: String, photo: Int? = null, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth().raisedSurface(RoundedCornerShape(20.dp))) {
        if (photo != null) {
            Image(painter = painterResource(photo), contentDescription = title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(150.dp))
        }
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (photo == null) {
                IconTile(Icons.Filled.DirectionsRun, 52.dp)
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(detail, color = TextMuted, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(meta, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = onOpen, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = TextPrimary)) {
                Text("Start", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilledField(value: String, onValue: (String) -> Unit, label: String) {
    TextField(
        value = value, onValueChange = onValue, modifier = Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardBg, unfocusedContainerColor = CardBg, disabledContainerColor = CardBg,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, disabledIndicatorColor = Color.Transparent,
            cursorColor = Primary, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
            focusedLabelColor = Accent, unfocusedLabelColor = TextMuted
        )
    )
}

@Composable
private fun MealTimesCard(breakfastTime: String, onBreakfast: (String) -> Unit, lunchTime: String, onLunch: (String) -> Unit, dinnerTime: String, onDinner: (String) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("MEAL TIMES & REMINDERS", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
            Text("Pick when you eat. We'll nudge you at those times so your routine holds.", color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp)
            TimePickerRow("Breakfast", breakfastTime, onBreakfast)
            TimePickerRow("Lunch", lunchTime, onLunch)
            TimePickerRow("Dinner", dinnerTime, onDinner)
        }
    }
}

// ---------- Progress & Profile ----------

@Composable
private fun ProgressScreen(water: Int, movement: Int, mealCount: Int, weekly: List<Int>) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)) {
        item { ScreenHeader("PROGRESS", "Look how far you've come.", "Your check-ins are a record, not a rating.") }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("WEEKLY ACTIVITY", color = Accent, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(14.dp))
                    WeeklyChart(weekly)
                    Spacer(Modifier.height(12.dp))
                    Text(weeklyCaption(weekly), color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp)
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
        item { Text("Keep noticing your habits. Rest, enjoyable movement and regular meals all belong in a balanced routine.", color = TextMuted, fontSize = 14.sp, lineHeight = 21.sp) }
    }
}

@Composable
private fun ProfileSummary(name: String, age: String, country: String, region: String, googleEmail: String, onSignOut: () -> Unit, onRestart: () -> Unit, onReplayTour: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 110.dp)) {
        Reveal(0) {
            Column {
                BrandMark(64.dp); Spacer(Modifier.height(18.dp))
                Text("Your profile", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(name, color = Accent, fontSize = 20.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Reveal(1) {
            Card(colors = CardDefaults.cardColors(containerColor = CardBg), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileRow("AGE", "$age years")
                    ProfileRow("COUNTRY", country)
                    if (region.isNotBlank()) ProfileRow("REGION", region)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Spacer(Modifier.height(16.dp))
        Reveal(3) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ElevatedBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = Accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text("Your profile is currently stored only on this device. Cloud account sync will need secure sign-in and backend setup.", color = TextMuted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onReplayTour) { Text("Replay app tour", color = Accent) }
        TextButton(onClick = onRestart) { Text("Restart onboarding", color = Primary) }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.width(90.dp))
        Text(value, color = TextPrimary, fontSize = 15.sp)
    }
}
