package com.wordlock.parental.util

import kotlin.math.max
import kotlin.math.min

object SpeechMatcher {

    data class MatchResult(
        val matched: Boolean,
        val scorePercent: Int,
        val bestTranscript: String
    )

    fun normalize(text: String): String {
        return text.lowercase()
            .replace(Regex("[^a-z\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m

        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[m][n]
    }

    fun similarityPercent(spoken: String, target: String): Int {
        val s = normalize(spoken)
        val t = normalize(target)
        if (s.isEmpty() || t.isEmpty()) return 0
        if (s == t) return 100

        val candidates = listOf(s) + s.split(" ")
        var best = 0
        for (candidate in candidates) {
            val maxLen = max(candidate.length, t.length)
            if (maxLen == 0) continue
            val dist = levenshtein(candidate, t)
            val score = (((maxLen - dist).toFloat() / maxLen) * 100f).toInt()
            if (score > best) best = score
        }
        return best
    }

    fun evaluate(alternatives: List<String>, targetWord: String): MatchResult {
        var bestScore = 0
        var bestTranscript = alternatives.firstOrNull().orEmpty()
        for (alt in alternatives) {
            val score = similarityPercent(alt, targetWord)
            if (score > bestScore) {
                bestScore = score
                bestTranscript = alt
            }
        }
        return MatchResult(
            matched = bestScore >= 80,
            scorePercent = bestScore,
            bestTranscript = bestTranscript
        )
    }
}
