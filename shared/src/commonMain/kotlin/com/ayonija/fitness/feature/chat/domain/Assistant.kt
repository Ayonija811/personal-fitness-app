package com.ayonija.fitness.feature.chat.domain

import com.ayonija.fitness.feature.history.domain.HistoryView
import com.ayonija.fitness.feature.nutrition.domain.DiarySummary
import com.ayonija.fitness.feature.nutrition.domain.FoodCatalog
import com.ayonija.fitness.feature.nutrition.domain.NutritionTargets
import com.ayonija.fitness.feature.profile.domain.AllergyParser
import com.ayonija.fitness.feature.profile.domain.UserProfile
import com.ayonija.fitness.feature.progress.domain.WeightSummary
import com.ayonija.fitness.feature.settings.domain.UnitSystem
import com.ayonija.fitness.feature.settings.domain.Units
import com.ayonija.fitness.feature.workout.domain.WeekView
import kotlin.math.roundToInt

/** A snapshot of the user's own data. Every number the assistant says comes from here or from the food catalog. */
data class AssistantFacts(
    val profile: UserProfile? = null,
    val targets: NutritionTargets? = null,
    val diary: DiarySummary? = null,
    val waterMl: Int = 0,
    val waterGoalMl: Int = 2000,
    val week: WeekView? = null,
    val history: HistoryView? = null,
    val weight: WeightSummary? = null,
    val units: UnitSystem = UnitSystem.METRIC,
)

/**
 * Rule-based assistant. It understands a fixed set of questions (English and common Hinglish words) and answers
 * only from [AssistantFacts]. It never generates health advice: medical questions are redirected to a professional,
 * and anything it does not understand gets a list of what it can answer.
 */
object AssistantEngine {
    val SUGGESTIONS = listOf("Calories left", "Today's workout", "What should I eat?", "Water today")

    private val DAY_NAMES = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    private val MEDICAL = listOf(
        "pain", "injur", "hurt", "dard", "chest", "dizz", "faint", "pregnan", "diabet", "medicin", "dawai", "dawa", "tablet",
        "doctor", "disease", "bimari", "surgery", "operation", "blood pressure", "bp ", "thyroid", "pcos", "asthma", "heart",
        "cholesterol", "fracture", "sprain", "hernia", "eating disorder", "starv", "steroid", "supplement",
    )

    fun reply(question: String, facts: AssistantFacts): String {
        val q = " " + question.lowercase().replace(Regex("[^a-z0-9' ]"), " ").replace(Regex("\\s+"), " ").trim() + " "
        if (q.isBlank()) return help()
        fun has(vararg words: String) = words.any { q.contains(it) }
        fun word(vararg words: String) = words.any { q.contains(" $it ") }

        return when {
            MEDICAL.any { q.contains(it) } -> MEDICAL_REPLY
            word("hi", "hello", "hey", "namaste", "hii") -> "Hi! 👋 " + help()
            has("eat", "food", "khana", "khaun", "khau", "meal", "snack", "recipe", "diet") -> whatToEat(facts)
            has("calori", "kcal") -> calories(facts)
            has("protein") -> protein(facts)
            has("water", "paani", "pani", "hydrat") -> water(facts)
            has("streak", "attendance", "consisten") -> streak(facts)
            has("weight", "wazan", "kg", " lb") -> weight(facts)
            has("workout", "exercise", "gym", "training", "session", "plan") -> workout(q, facts)
            has("help", "what can you") -> help()
            else -> "I can't answer that one. 🙂 " + help()
        }
    }

    private fun help() =
        "I can tell you: calories or protein left today, what to eat, your water so far, today's or tomorrow's workout, your streak and your weight. For medical questions please ask a doctor."

    private const val MEDICAL_REPLY =
        "That is a health question, and I can't give safe advice on it. Please talk to a doctor or a qualified trainer. I can still help with your calories, water and workout plan."

    private const val NO_PROFILE = "I need your profile first. Open Profile > Edit Profile & Goals and fill it in, then ask me again."

    private fun calories(f: AssistantFacts): String {
        val targets = f.targets ?: return NO_PROFILE
        val eaten = f.diary?.totals?.kcal ?: 0.0
        val left = targets.kcal - eaten
        val base = "You've logged ${eaten.roundToInt()} of ${targets.kcal} kcal today."
        return when {
            eaten == 0.0 -> "$base Nothing logged yet, so you have all ${targets.kcal} kcal to go."
            left >= 0 -> "$base That leaves ${left.roundToInt()} kcal."
            else -> "$base That is ${(-left).roundToInt()} kcal over your target."
        }
    }

    private fun protein(f: AssistantFacts): String {
        val targets = f.targets ?: return NO_PROFILE
        val eaten = f.diary?.totals?.proteinG ?: 0.0
        val left = targets.proteinG - eaten
        val base = "Protein today: ${eaten.roundToInt()} of ${targets.proteinG} g."
        return if (left > 0) "$base ${left.roundToInt()} g to go." else "$base You've reached your target. 💪"
    }

    private fun water(f: AssistantFacts): String {
        val left = f.waterGoalMl - f.waterMl
        val base = "Water today: ${f.waterMl} of ${f.waterGoalMl} ml."
        return if (left > 0) "$base $left ml to go." else "$base Goal reached. 💧"
    }

    private fun streak(f: AssistantFacts): String {
        val s = f.history?.stats ?: return NO_PROFILE
        return "Your streak is ${s.streakDays} day${if (s.streakDays == 1) "" else "s"}. This week: ${s.thisWeekDays} of ${s.weeklyTarget} workouts. This month: ${s.thisMonthDays} of ${s.monthTarget}."
    }

    private fun weight(f: AssistantFacts): String {
        val w = f.weight ?: return NO_PROFILE
        val base = "Current weight: ${Units.formatWeight(w.currentKg, f.units)}. Target: ${Units.formatWeight(w.targetKg, f.units)}."
        val change = w.changeKg?.let { " Change in the last month: ${if (it > 0) "+" else ""}${Units.formatNumber(Units.kgToDisplay(it, f.units))} ${Units.weightUnit(f.units)}." } ?: ""
        return base + change + if (w.loggedToday) "" else " You haven't weighed in today."
    }

    private fun workout(q: String, f: AssistantFacts): String {
        val week = f.week ?: return NO_PROFILE
        val wantsTomorrow = q.contains("tomorrow") || q.contains(" kal ")
        val wantsWeek = q.contains("week") || q.contains("plan")
        if (wantsWeek && !q.contains("today") && !wantsTomorrow) {
            val lines = week.week.days.joinToString("\n") { "${DAY_NAMES[it.dayIndex]}: ${describe(it.session?.type?.label, it.activity?.type?.label, it.isRest)}" }
            return "Your week:\n$lines"
        }
        val index = if (wantsTomorrow) week.todayIndex + 1 else week.todayIndex
        val label = if (wantsTomorrow) "Tomorrow" else "Today"
        if (index > 6) return "Tomorrow starts a new week, and its plan will show on Monday."
        val day = week.week.days.firstOrNull { it.dayIndex == index } ?: return "I couldn't find that day in your plan."
        val session = day.session
        return when {
            session != null -> "$label (${DAY_NAMES[index]}): ${session.type.label}, about ${session.estimatedMinutes} min.\n" +
                session.exercises.joinToString("\n") { "• ${it.exercise.name}: ${it.sets} × ${it.repsMin}-${it.repsMax}" }
            day.activity != null -> "$label: ${day.activity.type.label}, ${day.activity.minutes} min."
            else -> "$label is a rest day. 😌"
        }
    }

    private fun describe(session: String?, activity: String?, rest: Boolean) = when {
        session != null -> session
        activity != null -> activity
        rest -> "Rest"
        else -> "Rest"
    }

    private fun whatToEat(f: AssistantFacts): String {
        val profile = f.profile ?: return NO_PROFILE
        val targets = f.targets ?: return NO_PROFILE
        val eaten = f.diary?.totals
        val kcalLeft = targets.kcal - (eaten?.kcal ?: 0.0)
        val proteinLeft = targets.proteinG - (eaten?.proteinG ?: 0.0)
        if (kcalLeft < 100) return "You've almost used your ${targets.kcal} kcal for today, so I wouldn't add more food. Water or something light is fine."
        val parsed = AllergyParser.parse(profile.allergies)
        val picks = FoodCatalog.forDiet(profile.diet, parsed.recognised)
            .filter { it.kcal <= kcalLeft && it.kcal >= 40 }
            .sortedByDescending { if (proteinLeft > 10) it.proteinG / it.kcal else it.fibreG / it.kcal }
            .take(3)
        if (picks.isEmpty()) return "I couldn't find a food in my list that fits your ${kcalLeft.roundToInt()} kcal left."
        val lines = picks.joinToString("\n") { "• ${it.emoji} ${it.name} (${it.servingLabel}): ${it.kcal.roundToInt()} kcal, ${it.proteinG.roundToInt()} g protein" }
        val unknown = if (parsed.unrecognised.isEmpty()) "" else "\nI can't filter these allergies: ${parsed.unrecognised.joinToString()}. Please check labels yourself."
        return "You have ${kcalLeft.roundToInt()} kcal and ${maxOf(proteinLeft, 0.0).roundToInt()} g protein left. Ideas for ${profile.diet.label.lowercase()}:\n$lines\n(Values are approximate.)$unknown"
    }
}
