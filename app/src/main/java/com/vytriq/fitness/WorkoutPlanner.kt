package com.vytriq.fitness

// Workout questionnaire (15 questions) and the rule-based weekly planner.
// Plans are built on the device from the user's answers. They are not AI output.

enum class QKind { Choice, Multi, Number, Text, Search }

data class WorkoutQuestion(
    val id: String,
    val text: String,
    val kind: QKind,
    val options: List<String> = emptyList(),
    val optional: Boolean = false,
    val hint: String = "",
    val detailKey: String = "",            // answer key for an extra text field
    val detailTriggers: Set<String> = emptySet(), // choices that reveal the detail field
    val exclusive: String = ""             // multi-choice option that clears the others
)

val workoutQuestions: List<WorkoutQuestion> = listOf(
    WorkoutQuestion("q1", "How old are you?", QKind.Number, hint = "Pre-filled from your profile when available."),
    WorkoutQuestion("q2", "What is your gender?", QKind.Choice, listOf("Male", "Female", "Prefer not to say", "Other"), optional = true, hint = "Optional. Not used to change the exercises."),
    WorkoutQuestion("q3", "How would you describe your fitness experience?", QKind.Choice, listOf("Beginner", "Intermediate", "Advanced")),
    WorkoutQuestion("q4", "What is your primary fitness goal?", QKind.Choice, listOf("Build strength", "Improve endurance", "Improve flexibility", "Improve overall fitness", "Improve sports performance")),
    WorkoutQuestion("q5", "Which areas would you like to focus on?", QKind.Multi, listOf("Full body", "Chest", "Back", "Shoulders", "Arms", "Abs and core", "Legs", "Glutes", "Upper body", "Lower body"), hint = "Select all that apply."),
    WorkoutQuestion("q6", "How should your routine distribute attention?", QKind.Choice, listOf("Equal attention to all selected areas", "Extra attention to selected areas", "Let AI decide based on my answers"), hint = "\"Let AI decide\" uses VYTRIQ's rules on your answers. It is not a live AI model yet."),
    WorkoutQuestion("q7", "How many days per week can you exercise?", QKind.Choice, listOf("2–3 days", "4 days", "5 days", "6 days")),
    WorkoutQuestion("q8", "How long can you spend per workout?", QKind.Choice, listOf("20 minutes", "30 minutes", "45 minutes", "60 minutes", "90 minutes")),
    WorkoutQuestion("q9", "When do you prefer to work out?", QKind.Choice, listOf("Morning", "Afternoon", "Evening", "Night")),
    WorkoutQuestion("q10", "Where do you prefer to exercise?", QKind.Choice, listOf("Home", "Gym", "Outdoors", "Combination")),
    WorkoutQuestion("q11", "What equipment do you have access to?", QKind.Multi, listOf("No equipment", "Dumbbells", "Resistance bands", "Full gym equipment", "Other"), hint = "Select all that apply."),
    WorkoutQuestion("q12", "Do you have any injuries, physical limitations or medical restrictions?", QKind.Choice, listOf("Yes", "No", "Prefer not to say"), hint = "If yes, add details below. Lower-impact exercises will be chosen.", detailKey = "q12_detail", detailTriggers = setOf("Yes")),
    WorkoutQuestion("q13", "Are there any exercises you cannot comfortably perform?", QKind.Text, optional = true, hint = "Optional. For example: overhead presses."),
    WorkoutQuestion("q14", "What type of training do you enjoy?", QKind.Choice, listOf("Strength training", "Bodyweight training", "Cardio", "HIIT", "Mixed training", "Let AI decide"), hint = "\"Let AI decide\" uses VYTRIQ's rules on your answers. It is not a live AI model yet."),
    WorkoutQuestion("q15", "How would you like your routine to evolve?", QKind.Choice, listOf("Keep a consistent structure with gradual progression.", "Introduce new exercises periodically.", "Adapt based on my feedback and completed workouts."))
)

data class Exercise(
    val name: String,
    val area: String,
    val pool: String,
    val how: String,
    val alternative: String,
    val needs: String,      // none, bands, dumbbells, gym
    val lowImpact: Boolean
)

data class PlannedExercise(val exercise: Exercise, val sets: Int, val reps: String, val restSec: Int, val extraSet: Boolean)

data class PlannedDay(
    val weekday: String,
    val isWorkout: Boolean,
    val title: String,
    val minutes: Int,
    val warmUp: List<String>,
    val exercises: List<PlannedExercise>,
    val cooldown: List<String>,
    val restNote: String
)

data class WeekPlan(val days: List<PlannedDay>, val summary: String, val progression: String, val notes: List<String>)

private val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

// Multi-joint exercises are placed first in each session, then single-joint and core work
// (ACSM 2009 sequencing guidance: large before small, multi-joint before single-joint).
private val compoundNames = setOf(
    "Push-ups", "Dumbbell bench press", "Table inverted rows", "Dumbbell rows", "Pike push-ups",
    "Dumbbell shoulder press", "Chair dips", "Bodyweight squats", "Goblet squats", "Reverse lunges",
    "Step-ups", "Dumbbell Romanian deadlifts", "Jump squats", "Burpees"
)

private val exerciseLibrary = listOf(
    Exercise("Push-ups", "Chest", "Upper body", "Hands under the shoulders, body in one straight line. Lower your chest toward the floor, then press back up.", "Incline push-ups with hands on a table", "none", true),
    Exercise("Dumbbell bench press", "Chest", "Upper body", "Lie on a bench and press the dumbbells up over your chest. Lower them slowly.", "Push-ups", "dumbbells", true),
    Exercise("Table inverted rows", "Back", "Upper body", "Grip a sturdy table edge, pull your chest toward it and keep your body straight.", "Towel rows against a door", "none", true),
    Exercise("Dumbbell rows", "Back", "Upper body", "Hinge forward with a flat back. Pull the dumbbell toward your hip and squeeze the shoulder blade.", "Table inverted rows", "dumbbells", true),
    Exercise("Band pull-aparts", "Back", "Upper body", "Hold the band at shoulder height and pull it apart, keeping your elbows soft.", "Reverse snow angels", "bands", true),
    Exercise("Pike push-ups", "Shoulders", "Upper body", "Hips high in a V shape. Lower the top of your head toward the floor, then press up.", "Arm raises", "none", true),
    Exercise("Dumbbell shoulder press", "Shoulders", "Upper body", "Press the dumbbells overhead from shoulder height. Keep your ribs down.", "Pike push-ups", "dumbbells", true),
    Exercise("Lateral raises", "Shoulders", "Upper body", "Raise your arms to shoulder height with a slight bend in the elbows.", "Arm circles", "dumbbells", true),
    Exercise("Dumbbell curls", "Arms", "Upper body", "Keep your elbows by your sides and curl the weights up with control.", "Band curls", "dumbbells", true),
    Exercise("Band curls", "Arms", "Upper body", "Stand on the band and curl the handles up slowly.", "Towel curls", "bands", true),
    Exercise("Chair dips", "Arms", "Upper body", "Hands on a sturdy chair edge. Lower your hips and press back up.", "Narrow push-ups", "none", true),
    Exercise("Bodyweight squats", "Legs", "Lower body", "Feet shoulder-width apart. Sit your hips back and down, then stand tall.", "Squats to a chair", "none", true),
    Exercise("Goblet squats", "Legs", "Lower body", "Hold a dumbbell at your chest and squat down between your knees.", "Bodyweight squats", "dumbbells", true),
    Exercise("Reverse lunges", "Legs", "Lower body", "Step back and lower the back knee toward the floor. Push through the front heel.", "Split squat hold", "none", true),
    Exercise("Step-ups", "Legs", "Lower body", "Step onto a sturdy step and drive through the top foot.", "Step-ups without weight", "none", true),
    Exercise("Glute bridges", "Glutes", "Lower body", "Lie on your back, drive your hips up and squeeze your glutes at the top.", "Single-leg glute bridge", "none", true),
    Exercise("Dumbbell Romanian deadlifts", "Glutes", "Lower body", "Hinge at the hips with soft knees and slide the weights down your legs.", "Single-leg glute bridge", "dumbbells", true),
    Exercise("Banded side steps", "Glutes", "Lower body", "Band above the knees. Step sideways and keep the tension.", "Side-lying leg raise", "bands", true),
    Exercise("Jump squats", "Legs", "Lower body", "Squat, then jump. Land softly with bent knees.", "Bodyweight squats", "none", false),
    Exercise("Dead bug", "Abs and core", "Core and conditioning", "Lie on your back. Slowly extend the opposite arm and leg and keep your lower back flat.", "Heel slides", "none", true),
    Exercise("Plank", "Abs and core", "Core and conditioning", "Forearms under the shoulders, body in a straight line. Breathe steadily.", "Knee plank", "none", true),
    Exercise("Bird dog", "Abs and core", "Core and conditioning", "On hands and knees, extend the opposite arm and leg and hold briefly.", "Single-arm reach", "none", true),
    Exercise("Side plank", "Abs and core", "Core and conditioning", "Lie on one side, lift your hips into a straight line and hold.", "Side plank on knees", "none", true),
    Exercise("Mountain climbers", "Abs and core", "Core and conditioning", "In plank position, drive one knee toward your chest, then switch, at a steady pace.", "Slow knee drives", "none", false),
    Exercise("Brisk marching", "Cardio", "Cardio", "March with high knees and arm swings to raise your heart rate.", "Easy walk", "none", true),
    Exercise("Step jacks", "Cardio", "Cardio", "Step one foot out at a time while the arms move overhead.", "Marching", "none", true),
    Exercise("Burpees", "HIIT", "HIIT", "Squat, jump back to a plank, return the feet, then jump up.", "Step-back burpees", "none", false),
    Exercise("High knees", "HIIT", "HIIT", "Run on the spot, bringing your knees up to hip height.", "Marching", "none", false),
    Exercise("Cat-cow", "Mobility", "Mobility", "On hands and knees, slowly alternate arching and rounding your back.", "Seated spinal rotation", "none", true),
    Exercise("Standing hamstring stretch", "Mobility", "Mobility", "Hinge forward with a flat back until you feel a stretch behind the thigh.", "Seated hamstring stretch", "none", true)
)

private fun minutesFor(sets: Int, restSec: Int): Double = sets * (40 + restSec) / 60.0

// Builds a 7-day plan from the saved answers. Deterministic: the same answers give the same plan.
fun buildWeekPlan(a: Map<String, String>): WeekPlan {
    val age = a["q1"]?.toIntOrNull() ?: 18
    // Under 18 (16–17): youth template from NSCA 2009 / AAP 2020: 1–3 sets, 6–15 controlled reps,
    // 1–3 min rest, 2–3 nonconsecutive sessions, no 1RM tests or failure targets.
    val isMinor = age < 18
    val level = a["q3"].orEmpty().ifBlank { "Beginner" }
    val goal = a["q4"].orEmpty().ifBlank { "Improve overall fitness" }
    val areas = a["q5"].orEmpty().split("|").filter { it.isNotBlank() }.ifEmpty { listOf("Full body") }
    val extraAttention = a["q6"].orEmpty().startsWith("Extra")
    val minutes = a["q8"].orEmpty().filter { it.isDigit() }.toIntOrNull() ?: 30
    val equipment = a["q11"].orEmpty().split("|").filter { it.isNotBlank() }
    val hasDumbbells = "Dumbbells" in equipment || "Full gym equipment" in equipment
    val hasBands = "Resistance bands" in equipment
    val hasGym = "Full gym equipment" in equipment
    val style = a["q14"].orEmpty()
    val limited = a["q12"] == "Yes"
    val avoidWords = a["q13"].orEmpty().lowercase().split(' ', ',', '.', ';', '/').filter { it.length > 3 }

    fun available(e: Exercise): Boolean {
        if (limited && !e.lowImpact) return false
        val lower = e.name.lowercase()
        if (avoidWords.any { lower.contains(it) }) return false
        return when (e.needs) {
            "none" -> true
            "bands" -> hasBands
            "dumbbells" -> hasDumbbells && !style.startsWith("Bodyweight")
            "gym" -> hasGym
            else -> false
        }
    }

    // Sets, reps and rest follow the ACSM 2009 resistance-training position stand:
    // novices 1–3 sets at 8–12 reps; intermediate and advanced trainees use a wider range
    // with more sets. Endurance work uses lighter loads and short rests (<90 s).
    val sets = if (isMinor) 2 else when (level) { "Advanced" -> 4; "Intermediate" -> 3; else -> 2 }
    val reps = if (isMinor && goal != "Improve flexibility") "10–15 controlled" else when (goal) {
        "Build strength" -> if (level == "Beginner") "8–10" else "4–6"
        "Improve endurance" -> "15–20"
        "Improve sports performance" -> if (level == "Beginner") "8–10" else "5–8"
        "Improve flexibility" -> "10–12 controlled"
        else -> "8–12"
    }
    // Rest: 1–2 min for novices; 2–3 min for heavy multi-joint work (ACSM 2009); under 90 s for endurance.
    val rest = if (isMinor && goal != "Improve flexibility") 90 else when (goal) {
        "Build strength" -> if (level == "Beginner") 90 else 180
        "Improve sports performance" -> if (level == "Beginner") 90 else 120
        "Improve endurance" -> 60
        "Improve flexibility" -> 60
        else -> 90
    }
    // Frequency: ACSM 2009 suggests 2–3 days a week for novices, 3–4 for intermediate, 4–5 for advanced.
    val requestedSessions = when (a["q7"]) { "4 days" -> 4; "5 days" -> 5; "6 days" -> 6; else -> 3 }
    val maxSessions = if (isMinor) 3 else when (level) { "Advanced" -> 5; "Intermediate" -> 4; else -> 3 }
    val sessionCount = minOf(requestedSessions, maxSessions)
    val capNote = if (sessionCount < requestedSessions && isMinor)
        "You asked for $requestedSessions strength sessions a week. For ages 16–17, youth guidance (NSCA 2009; AAP 2020) suggests 2–3 nonconsecutive sessions, so this plan uses $sessionCount. Use the extra days for walking, play or sport."
    else if (sessionCount < requestedSessions)
        "You asked for $requestedSessions strength sessions a week. For $level training, ACSM 2009 suggests up to $maxSessions, so this plan uses $sessionCount. Use the extra days for walking or easy movement."
    else ""
    val pattern = when (sessionCount) {
        4 -> listOf("Upper body", "Lower body", "Upper body", "Lower body")
        5 -> listOf("Upper body", "Lower body", "Core and conditioning", "Upper body", "Lower body")
        6 -> listOf("Upper body", "Lower body", "Core and conditioning", "Upper body", "Lower body", "Full body")
        else -> listOf("Full body A", "Full body B", "Full body C")
    }
    // Spread the sessions across the week with recovery days in between.
    val slots = pattern.indices.map { (it * 7) / pattern.size }
    val budget = minutes - 10.0

    fun ordered(pool: String, strengthPref: Boolean): List<Exercise> =
        exerciseLibrary.filter { it.pool == pool && available(it) }.sortedBy { e ->
            val priority = if (e.area in areas || "Full body" in areas) 0 else 1
            (priority * 2) + (if (strengthPref && e.needs == "none") 1 else 0)
        }

    fun workoutDay(title: String, weekday: String): PlannedDay {
        val types = if (title.startsWith("Full body")) listOf("Upper body", "Lower body", "Core and conditioning") else listOf(title)
        val strengthPref = style.startsWith("Strength")
        val queues = types.map { ordered(it, strengthPref).toMutableList() }
        val picked = mutableListOf<PlannedExercise>()
        var remaining = budget
        var turn = 0
        while (queues.any { it.isNotEmpty() }) {
            val queue = queues[turn % queues.size]
            turn++
            if (queue.isEmpty()) continue
            val e = queue.removeAt(0)
            val extra = extraAttention && e.area in areas
            val s = sets + (if (extra) 1 else 0)
            val cost = minutesFor(s, rest)
            if (picked.size >= 2 && cost > remaining) break
            picked.add(PlannedExercise(e, s, reps, rest, extra))
            remaining -= cost
            if (remaining <= 0.0) break
        }
        // Compound (multi-joint) exercises first, then single-joint and core.
        picked.sortBy { if (it.exercise.name in compoundNames) 0 else 1 }
        val finisherPool = when {
            style.startsWith("Cardio") -> "Cardio"
            style == "HIIT" -> "HIIT"
            else -> ""
        }
        if (finisherPool.isNotEmpty()) {
            exerciseLibrary.firstOrNull { it.pool == finisherPool && available(it) }?.let {
                picked.add(PlannedExercise(it, 1, "3 min", 30, false))
            }
        }
        // Flexibility goal: timed stretch holds. ACSM 2011: hold 10–30 s, repeat 2–4 times, 2–3 days a week.
        if (goal == "Improve flexibility") {
            exerciseLibrary.firstOrNull { it.name == "Standing hamstring stretch" }?.let {
                picked.add(PlannedExercise(it, 2, "30-second hold", 15, false))
            }
        }
        val total = picked.sumOf { minutesFor(it.sets, it.restSec) }
        val warmUp = listOf(
            "5 min easy marching or stepping on the spot",
            "Arm circles and hip circles, one minute each",
            if (goal == "Improve flexibility") "Slow hamstring and hip stretches, two minutes" else "One light round of the first exercise"
        )
        val cooldown = listOf(
            "5 min easy walk",
            "Gentle stretches for the muscles you trained: hold 10–30 seconds, repeat 2–4 times (ACSM 2011)"
        )
        return PlannedDay(weekday, true, title, (total + 10.0).toInt(), warmUp, picked, cooldown, "")
    }

    // Aerobic component: every recovery day is a 30-minute brisk walk (or moderate cycling/swimming).
    val walkMinutes = 30
    fun restDay(weekday: String) = PlannedDay(
        weekday, false, "Recovery", walkMinutes, emptyList(), emptyList(), emptyList(),
        "Recovery day: a $walkMinutes-minute brisk walk at a pace where you can talk but not sing (moderate aerobic activity). Then 2–3 rounds of cat-cow and a 30-second standing hamstring stretch."
    )

    val days = weekdays.mapIndexed { i, wd ->
        val slot = slots.indexOf(i)
        if (slot >= 0) workoutDay(pattern[slot], wd) else restDay(wd)
    }
    val aerobicMinutes = days.count { !it.isWorkout } * walkMinutes
    val strengthDays = days.count { it.isWorkout }

    // Double progression within the rep range. The 2–10% load step is from ACSM 2009.
    val progression = when {
        isMinor ->
            "Only increase the load when every set is completed with clean technique and two or more reps to spare. Use small steps of about 5–10%. Do not test a maximum, and do not train to failure."
        a["q15"]?.startsWith("Introduce") == true ->
            "Every 3 weeks, swap one exercise in each session for a new one from the same area."
        a["q15"]?.startsWith("Adapt") == true ->
            "After each session, note what felt too hard or too easy. Rebuild the plan from your answers to adjust sets and reps."
        else ->
            "Work within the rep range shown. When every set reaches the top of the range with good form, increase the load by about 2–10% (ACSM 2009), then start again at the bottom of the range. If you cannot add load yet, add one rep per session."
    }

    val notes = buildList {
        if (capNote.isNotEmpty()) add(capNote)
        if (isMinor) {
            add("You are under 18. Ask a parent or guardian to help plan your training, and have a qualified adult supervise your first sessions and any gym machine or band anchor. No one-rep-max tests or maximal lifts are included.")
            add("Youth target (WHO 2020, ages 5–17): an average of at least 60 minutes a day of moderate-to-vigorous activity, with muscle- and bone-strengthening on at least 3 days a week. Walking and play count toward it.")
            add("This plan schedules $aerobicMinutes minutes of walking a week. The youth target is 420 minutes a week, so " +
                if (aerobicMinutes >= 420) "the walks alone meet it." else "add active play, sport or active travel on the other days to reach it.")
        }
        if (!isMinor) add("WHO 2020 weekly target: 150–300 minutes of moderate aerobic activity, plus muscle-strengthening on 2 or more days. This plan schedules $aerobicMinutes minutes of brisk walking and $strengthDays strength sessions a week. " +
            if (aerobicMinutes >= 150) "The aerobic total meets the 150-minute minimum." else "That is below 150 minutes, so add walks on your workout days or extend the walks to reach it.")
        add("Based on: ACSM position stand on resistance training (2009), ACSM guidance on flexibility (2011), and WHO 2020 physical activity guidelines.")
        add("Stop if you feel sharp pain, dizziness or chest tightness.")
        if (limited) add("Lower-impact exercises were chosen because you told us about an injury or limitation.")
        if (a["q13"].orEmpty().isNotBlank()) add("Exercises that match your note were left out.")
        add("If you have a medical condition, check with a qualified professional before you start.")
    }

    return WeekPlan(
        days = days,
        summary = "${pattern.size} workouts a week • about $minutes min • $level • $goal",
        progression = progression,
        notes = notes
    )
}
