package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoteEntity
import com.example.ui.LocalAppLanguage
import com.example.ui.strings
import com.example.ui.theme.LocalAppTheme
import java.util.Calendar

private data class PulseStats(
    val totalWords: Int,
    val streakDays: Int,
    val last7: List<Int>
)

private fun dayKey(millis: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis / 86_400_000L
}

private fun computePulse(notes: List<NoteEntity>): PulseStats {
    var words = 0
    val activeDays = HashSet<Long>()
    val perDay = HashMap<Long, Int>()
    for (n in notes) {
        val text = n.content.trim()
        if (text.isNotEmpty()) words += text.split(Regex("\\s+")).size
        val d = dayKey(n.updatedAt)
        activeDays.add(d)
        perDay[d] = (perDay[d] ?: 0) + 1
    }
    val today = dayKey(System.currentTimeMillis())
    var cursor = if (activeDays.contains(today)) today else today - 1
    var streak = 0
    while (activeDays.contains(cursor)) {
        streak++
        cursor--
    }
    val last7 = (6 downTo 0).map { perDay[today - it] ?: 0 }
    return PulseStats(words, streak, last7)
}

@Composable
fun WritingPulseCard(notes: List<NoteEntity>, modifier: Modifier = Modifier) {
    val theme = LocalAppTheme.current
    val s = LocalAppLanguage.current.strings()
    val stats = remember(notes) { computePulse(notes) }
    val maxBar = (stats.last7.maxOrNull() ?: 0).coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardColor),
        border = BorderStroke(1.dp, theme.cardBorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = s.pulseTitle(),
                color = theme.textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PulseStat(stats.streakDays.toString(), s.pulseStreak())
                PulseStat(stats.totalWords.toString(), s.pulseWords())
                PulseStat(notes.size.toString(), s.pulseNotes())
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    stats.last7.forEachIndexed { index, count ->
                        val fraction = if (count == 0) 0.12f else 0.25f + 0.75f * (count.toFloat() / maxBar)
                        Box(
                            modifier = Modifier
                                .width(7.dp)
                                .height((34f * fraction).dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (count == 0) theme.cardBorderColor
                                    else if (index == 6) theme.primaryColor
                                    else theme.primaryColor.copy(alpha = 0.55f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PulseStat(value: String, label: String) {
    val theme = LocalAppTheme.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            color = theme.primaryColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = theme.textMutedColor,
            fontSize = 10.sp
        )
    }
}
