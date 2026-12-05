package com.example.media


/**
 * A written action that the story video can animate, e.g. "the robot waves, then dances 3 times".
 *
 * The renderer used to move text around and nothing else, so a story that says a man walks three
 * steps produced a video of words scrolling. This turns the verbs in the text into an actual drawn
 * figure that performs them: the story keeps its text, and the scene underneath acts it out.
 */
enum class SceneAction { WALK, RUN, DANCE, WAVE, JUMP }

data class SceneBeat(val action: SceneAction, val steps: Int)

object StorySceneParser {

    private class Keyword(val action: SceneAction, val words: List<String>)

    // Longest forms first so "يمشي" is matched before the bare "مشي" inside it.
    private val keywords = listOf(
        Keyword(SceneAction.WAVE, listOf("يلوّح", "يلوح", "لوّح", "تلوّح", "تلويح", "تلوح", "waving", "waves", "wave")),
        Keyword(SceneAction.DANCE, listOf("يرقص", "ترقص", "رقص", "dancing", "dances", "dance")),
        Keyword(SceneAction.RUN, listOf("يجري", "تجري", "جرى", "جري", "running", "runs", "run")),
        Keyword(SceneAction.JUMP, listOf("يقفز", "تقفز", "قفز", "jumping", "jumps", "jump")),
        Keyword(SceneAction.WALK, listOf("يمشي", "تمشي", "ماشي", "يسير", "خطوات", "walking", "walks", "walk", "steps"))
    )

    private val arabicNumberWords = mapOf(
        "مرة" to 1, "مرتين" to 2, "ثلاث" to 3, "ثلاثة" to 3, "أربع" to 4, "أربعة" to 4,
        "خمس" to 5, "خمسة" to 5, "ست" to 6, "ستة" to 6, "سبع" to 7, "سبعة" to 7,
        "ثمان" to 8, "ثمانية" to 8, "تسع" to 9, "تسعة" to 9, "عشر" to 10, "عشرة" to 10
    )

    private val englishNumberWords = mapOf(
        "twice" to 2, "once" to 1, "three" to 3, "four" to 4, "five" to 5,
        "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9, "ten" to 10
    )

    /** Every action named in the text, in the order it is written. Empty when nothing is described. */
    fun parse(text: String): List<SceneBeat> {
        if (text.isBlank()) return emptyList()
        val lower = text.lowercase()
        val found = ArrayList<Triple<Int, Int, SceneAction>>() // start, end, action
        for (keyword in keywords) {
            for (word in keyword.words) {
                var from = 0
                while (true) {
                    val at = lower.indexOf(word, from)
                    if (at < 0) break
                    found.add(Triple(at, at + word.length, keyword.action))
                    from = at + word.length
                }
            }
        }
        if (found.isEmpty()) return emptyList()
        found.sortBy { it.first }
        // Drop matches that sit inside a longer match already taken (e.g. "مشي" inside "يمشي").
        val chosen = ArrayList<Triple<Int, Int, SceneAction>>()
        for (candidate in found) {
            val overlaps = chosen.any { candidate.first < it.second && candidate.second > it.first }
            if (!overlaps) chosen.add(candidate)
        }
        return chosen.map { SceneBeat(it.third, stepsNear(lower, it.second)) }
    }

    /** How many times the action is repeated, read just after the verb. Three when the text is silent. */
    private fun stepsNear(text: String, after: Int): Int {
        val window = text.substring(after, (after + 34).coerceAtMost(text.length))
        for (ch in window) {
            val digit = when (ch) {
                in '٠'..'٩' -> ch - '٠'
                in '۰'..'۹' -> ch - '۰'
                in '0'..'9' -> ch - '0'
                else -> -1
            }
            if (digit in 1..10) return digit
        }
        for ((word, count) in arabicNumberWords) {
            if (window.contains(word)) return count
        }
        for ((word, count) in englishNumberWords) {
            if (window.contains(word)) return count
        }
        return 3
    }
}

