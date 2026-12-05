package com.example.media

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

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

/**
 * Draws the figure that performs a [SceneBeat]. Everything is vector strokes in the app's own
 * palette, so the scene matches the space/ocean look instead of importing artwork.
 */
object StorySceneFigure {

    private const val CYAN = "#22D3EE"
    private const val GOLD = "#F5C86B"

    fun draw(canvas: Canvas, beat: SceneBeat, phase: Float, width: Float, height: Float) {
        val p = phase.coerceIn(0f, 1f)
        val groundY = height * 0.845f
        val unit = height * 0.30f
        val cx: Float
        val lean: Float
        val bob: Float

        when (beat.action) {
            SceneAction.WALK -> {
                cx = width * (0.20f + 0.60f * p)
                lean = 0f
                bob = -abs(sin(p * beat.steps * Math.PI)).toFloat() * unit * 0.02f
            }
            SceneAction.RUN -> {
                cx = width * (0.18f + 0.64f * p)
                lean = unit * 0.06f
                bob = -abs(sin(p * beat.steps * Math.PI)).toFloat() * unit * 0.05f
            }
            SceneAction.DANCE -> {
                cx = width * 0.5f
                lean = 0f
                bob = -abs(sin(p * beat.steps * Math.PI)).toFloat() * unit * 0.08f
            }
            SceneAction.WAVE -> {
                cx = width * 0.5f
                lean = 0f
                bob = -abs(sin(p * beat.steps * Math.PI)).toFloat() * unit * 0.01f
            }
            SceneAction.JUMP -> {
                cx = width * 0.5f
                lean = 0f
                bob = -sin(p * Math.PI).toFloat() * unit * 0.42f
            }
        }

        drawGround(canvas, groundY, width, cx, unit)

        val hipY = groundY + bob
        val shoulderY = hipY - unit * 0.44f
        val headR = unit * 0.095f
        val headY = shoulderY - headR * 1.35f

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = unit * 0.032f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = Color.parseColor(CYAN)
        }
        val glow = Paint(stroke).apply {
            color = Color.argb(90, 34, 211, 238)
            strokeWidth = unit * 0.075f
            maskFilter = BlurMaskFilter(unit * 0.05f, BlurMaskFilter.Blur.NORMAL)
        }

        val limbs = ArrayList<Path>()

        // Legs
        val swing = sin(p * beat.steps * Math.PI * 2f).toFloat()
        val legAmp = when (beat.action) {
            SceneAction.RUN -> 0.42f
            SceneAction.WALK -> 0.30f
            SceneAction.JUMP -> 0.10f
            else -> 0.12f
        }
        val legSpread = unit * 0.16f
        for (side in intArrayOf(-1, 1)) {
            val a = swing * legAmp * side
            val path = Path()
            path.moveTo(cx, hipY)
            path.lineTo(cx + sin(a) * unit * 0.22f * side + legSpread * side * 0.4f, hipY + unit * 0.24f)
            path.lineTo(
                cx + sin(a) * unit * 0.44f * side + legSpread * side,
                hipY + unit * 0.44f * cos(a * 0.5f)
            )
            limbs.add(path)
        }

        // Torso
        val torso = Path().apply {
            moveTo(cx, hipY)
            lineTo(cx + lean, shoulderY)
        }
        limbs.add(torso)

        // Arms
        val waveSwing = sin(p * beat.steps * Math.PI * 2f).toFloat()
        for (side in intArrayOf(-1, 1)) {
            val path = Path()
            val shoulderX = cx + lean
            path.moveTo(shoulderX, shoulderY + unit * 0.03f)
            when (beat.action) {
                SceneAction.WAVE -> {
                    if (side > 0) {
                        val a = -0.9f + waveSwing * 0.5f
                        path.lineTo(shoulderX + unit * 0.16f, shoulderY - unit * 0.06f)
                        path.lineTo(
                            shoulderX + unit * (0.18f + 0.10f * cos(a)),
                            shoulderY - unit * (0.10f + 0.20f * sin(a))
                        )
                    } else {
                        path.lineTo(shoulderX - unit * 0.12f, shoulderY + unit * 0.20f)
                    }
                }
                SceneAction.DANCE -> {
                    val a = (if (side > 0) 1f else -1f) * (0.9f + waveSwing * 0.45f)
                    path.lineTo(shoulderX + unit * 0.10f * side, shoulderY - unit * 0.10f)
                    path.lineTo(
                        shoulderX + unit * (0.10f + 0.14f * cos(a)) * side,
                        shoulderY - unit * (0.14f + 0.20f * abs(sin(a)))
                    )
                }
                SceneAction.JUMP -> {
                    path.lineTo(shoulderX + unit * 0.20f * side, shoulderY - unit * 0.12f)
                }
                else -> {
                    val a = -swing * 0.42f * side
                    path.lineTo(shoulderX + unit * 0.08f * side, shoulderY + unit * 0.18f)
                    path.lineTo(
                        shoulderX + sin(a) * unit * 0.16f * side + unit * 0.06f * side,
                        shoulderY + unit * 0.34f
                    )
                }
            }
            limbs.add(path)
        }

        for (path in limbs) canvas.drawPath(path, glow)
        for (path in limbs) canvas.drawPath(path, stroke)

        // Head with a soft rim of light
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#0B1B33")
        }
        val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = unit * 0.028f
            color = Color.parseColor(GOLD)
        }
        canvas.drawCircle(cx + lean, headY, headR, headPaint)
        canvas.drawCircle(cx + lean, headY, headR, rim)
        val eye = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(CYAN) }
        canvas.drawCircle(cx + lean + headR * 0.32f, headY - headR * 0.12f, headR * 0.16f, eye)
    }

    private fun drawGround(canvas: Canvas, groundY: Float, width: Float, cx: Float, unit: Float) {
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(120, 34, 211, 238)
            strokeWidth = 2.5f
        }
        canvas.drawLine(width * 0.08f, groundY, width * 0.92f, groundY, line)
        val reflection = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, groundY, unit * 0.55f,
                intArrayOf(Color.argb(70, 34, 211, 238), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, groundY, unit * 0.55f, reflection)
    }
}
