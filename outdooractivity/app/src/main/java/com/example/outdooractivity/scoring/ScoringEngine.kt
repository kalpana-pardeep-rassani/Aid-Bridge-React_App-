package com.example.outdooractivity.scoring

enum class Mood {
    RELAXED, ADVENTUROUS, ROMANTIC, ENERGETIC, CURIOUS
}

data class ActivityScore(
    val name: String,
    val score: Int,
    val reason: String
)

object ScoringEngine {
    fun scoreActivity(activity: String, temp: Float, condition: String, mood: Mood): Int {
        var score = 5 // Base score

        val isSunny = condition.contains("clear", ignoreCase = true) || condition.contains("sun", ignoreCase = true)
        val isRainy = condition.contains("rain", ignoreCase = true) || condition.contains("drizzle", ignoreCase = true)
        val isHot = temp > 30

        when (activity.lowercase()) {
            "hiking", "beach" -> {
                if (isSunny) score += 3
                if (isRainy) score -= 5
                if (mood == Mood.ADVENTUROUS) score += 3
            }
            "sightseeing" -> {
                if (isSunny) score += 2
                if (isRainy) score -= 3
                if (mood == Mood.ROMANTIC) score += 3
            }
            "cafe", "museum", "shopping" -> {
                if (isRainy) score += 3
                if (isHot) score += 2
                if (mood == Mood.RELAXED && activity == "cafe") score += 2
                if (mood == Mood.CURIOUS && activity == "museum") score += 3
            }
            "nightlife" -> {
                if (mood == Mood.ENERGETIC) score += 3
            }
        }

        return score.coerceIn(0, 10)
    }

    fun getRankedActivities(temp: Float, condition: String, mood: Mood): List<ActivityScore> {
        val activities = listOf("Hiking", "Beach", "Sightseeing", "Cafe", "Museum", "Shopping", "Nightlife")
        return activities.map { name ->
            ActivityScore(
                name = name,
                score = scoreActivity(name, temp, condition, mood),
                reason = "Based on $condition and your $mood mood"
            )
        }.sortedByDescending { it.score }
    }
}
