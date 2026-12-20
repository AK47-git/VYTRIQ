package com.vytriq.fitness.data

/**
 * Domain models for VYTRIQ's first offline-first release.
 * User-entered wellness information is stored locally by default.
 */
enum class FitnessGoal { STRENGTH, ENDURANCE, GENERAL_FITNESS, WELLBEING }

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val instructions: String,
    val beginnerFriendly: Boolean = true
)

data class WorkoutPlan(
    val id: String,
    val title: String,
    val daysPerWeek: Int,
    val focus: String,
    val exercises: List<Exercise>
)

data class DailyWellness(
    val date: String,
    val waterMl: Int = 0,
    val movementMinutes: Int = 0,
    val sleepMinutes: Int = 0,
    val mood: String? = null
)

data class MealEntry(
    val id: String,
    val date: String,
    val mealSlot: String,
    val description: String,
    val notes: String = ""
)

data class WorkoutSession(
    val id: String,
    val date: String,
    val planTitle: String,
    val durationMinutes: Int,
    val completed: Boolean
)
