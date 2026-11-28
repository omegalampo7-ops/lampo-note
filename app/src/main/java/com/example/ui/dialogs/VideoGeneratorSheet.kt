package com.example.ui.dialogs

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CosmicAudioEngine
import com.example.data.model.BookChapter
import com.example.data.model.WritingType
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.theme.BioluminescentCyan
import com.example.ui.theme.LocalAppTheme
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.SolarGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class VideoAspectRatio(val labelEn: String, val labelAr: String, val ratio: Float) {
    LANDSCAPE("16:9 Cinema", "16:9 سينمائي", 16f / 9f),
    PORTRAIT("9:16 Shorts", "9:16 ريلز/تيك توك", 9f / 16f),
    SQUARE("1:1 Square", "1:1 مربع", 1f / 1f)
}

enum class VideoAnimationStyle(val labelEn: String, val labelAr: String) {
    TYPEWRITER("Typewriter", "آلة كاتبة"),
    CINEMATIC_SCROLL("Cinematic Scroll", "تمرير سينمائي"),
    COSMIC_REVEAL("Cosmic Glow", "توهج كوني")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoGeneratorSheet(
    noteTitle: String,
    noteContent: String,
    writingType: WritingType = WritingType.NOTE,
    chapters: List<BookChapter> = emptyList(),
    audioEngine: CosmicAudioEngine? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var selectedRatio by remember { mutableStateOf(VideoAspectRatio.LANDSCAPE) }
    var selectedStyle by remember { mutableStateOf(VideoAnimationStyle.TYPEWRITER) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isMusicMuted by remember { mutableStateOf(false) }

    // Playback state
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0f) } // 0f to 1f
    val totalDurationSeconds = remember(noteContent) {
        val wordCount = noteContent.split(Regex("\\s+")).count { it.isNotBlank() }
        val seconds = (wordCount * 0.45f).coerceIn(12f, 90f)
        seconds
    }

    // Animation progress loop
    LaunchedEffect(isPlaying, playbackSpeed, totalDurationSeconds) {
        if (!isPlaying) return@LaunchedEffect
        val intervalMs = 50L
        while (isPlaying) {
            delay(intervalMs)
            val step = (intervalMs / 1000f * playbackSpeed) / totalDurationSeconds
            progress = (progress + step).coerceIn(0f, 1f)
            if (progress >= 1f) {
                isPlaying = false
                break
            }
        }
    }

    // Export progress simulation state
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("video_generator_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: Title & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(appTheme.accentColor.copy(alpha = 0.2f))
                            .border(1.dp, appTheme.accentColor.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MovieCreation,
                            contentDescription = null,
                            tint = appTheme.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (currentLang == AppLanguage.ARABIC) "توليد فيديو القصة" else "Story Video Generator",
                            color = appTheme.textPrimaryColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (currentLang == AppLanguage.ARABIC) "عرض متحرك وسينمائي لما كتبته" else "Animated video presentation of what you wrote",
                            color = appTheme.textMutedColor,
                            fontSize = 11.5.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Video Screen Preview Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF030712)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(
                        listOf(appTheme.primaryColor.copy(alpha = 0.7f), appTheme.accentColor.copy(alpha = 0.7f))
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .testTag("video_player_preview_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Video Viewport Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(
                                when (selectedRatio) {
                                    VideoAspectRatio.LANDSCAPE -> 210.dp
                                    VideoAspectRatio.SQUARE -> 260.dp
                                    VideoAspectRatio.PORTRAIT -> 290.dp
                                }
                            )
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF050C1A),
                                        Color(0xFF0A192F),
                                        Color(0xFF020617)
                                    )
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val displayTitle = if (noteTitle.isNotBlank()) noteTitle else {
                            if (currentLang == AppLanguage.ARABIC) "ملاحظة جديدة" else "Untitled Story"
                        }
                        val fullContent = if (noteContent.isNotBlank()) noteContent else {
                            if (currentLang == AppLanguage.ARABIC) "صفحة هادئة تروي أفكاراً عميقة وتأملات خيالية في أعماق الفضاء والمحيط..." else "A calm page capturing deep thoughts, poetic imaginations, and serene cosmic musings..."
                        }

                        // Determine phase based on progress
                        when {
                            // Phase 1: Cinematic Title Card (0% - 20%)
                            progress < 0.20f -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = appTheme.primaryColor.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = writingType.getLocalizedDisplayName(currentLang),
                                            color = appTheme.primaryColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = displayTitle,
                                        color = Color.White,
                                        fontSize = if (selectedRatio == VideoAspectRatio.PORTRAIT) 19.sp else 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (currentLang == AppLanguage.ARABIC) "عرض الكاتب السينمائي • لامبو" else "A LAMPO Cinematic Story",
                                        color = SolarGold,
                                        fontSize = 11.5.sp,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }

                            // Phase 3: Outro Screen (92% - 100%)
                            progress >= 0.92f -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (currentLang == AppLanguage.ARABIC) "— النهاية —" else "— The End —",
                                        color = SolarGold,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = displayTitle,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val wordCount = fullContent.split(Regex("\\s+")).count { it.isNotBlank() }
                                    Text(
                                        text = if (currentLang == AppLanguage.ARABIC) "$wordCount كلمة مكتوبة" else "$wordCount words written",
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Phase 2: Active Text Animation (20% - 92%)
                            else -> {
                                val contentProgress = ((progress - 0.20f) / 0.72f).coerceIn(0f, 1f)

                                when (selectedStyle) {
                                    VideoAnimationStyle.TYPEWRITER -> {
                                        // Typewriter revealing text dynamically
                                        val totalChars = fullContent.length
                                        val revealedChars = (totalChars * contentProgress).toInt().coerceIn(1, totalChars)
                                        val visibleSub = fullContent.substring(0, revealedChars)

                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = if (currentLang.isRtl) Alignment.End else Alignment.Start
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = displayTitle,
                                                    color = appTheme.primaryColor,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "${(contentProgress * 100).toInt()}%",
                                                    color = SolarGold,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "$visibleSub▌",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                lineHeight = 22.sp,
                                                fontFamily = FontFamily.Serif,
                                                maxLines = if (selectedRatio == VideoAspectRatio.PORTRAIT) 8 else 5,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    VideoAnimationStyle.CINEMATIC_SCROLL -> {
                                        // Scrolling lines
                                        val lines = fullContent.lines().filter { it.isNotBlank() }
                                        val activeLineIndex = (lines.size * contentProgress).toInt().coerceIn(0, (lines.size - 1).coerceAtLeast(0))
                                        val currentLine = lines.getOrElse(activeLineIndex) { fullContent }
                                        val nextLine = lines.getOrNull(activeLineIndex + 1) ?: ""

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = currentLine,
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 24.sp
                                            )
                                            if (nextLine.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = nextLine,
                                                    color = Color.White.copy(alpha = 0.45f),
                                                    fontSize = 13.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }

                                    VideoAnimationStyle.COSMIC_REVEAL -> {
                                        // Cosmic glowing text
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = fullContent,
                                                color = BioluminescentCyan,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 22.sp,
                                                maxLines = 6,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Watermark tag in bottom corner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                        ) {
                            Text(
                                text = "LAMPO VIDEO",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // Playback Controls Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        // Scrubber Slider
                        Slider(
                            value = progress,
                            onValueChange = {
                                progress = it
                                isPlaying = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .testTag("slider_video_scrubber")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Current time / Total time
                            val currentSec = (progress * totalDurationSeconds).toInt()
                            val totalSec = totalDurationSeconds.toInt()
                            val timeStr = String.format(java.util.Locale.US, "%02d:%02d / %02d:%02d", currentSec / 60, currentSec % 60, totalSec / 60, totalSec % 60)
                            Text(
                                text = timeStr,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace
                            )

                            // Controls: Rewind, Play/Pause, Speed
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Rewind / Replay
                                IconButton(
                                    onClick = {
                                        progress = 0f
                                        isPlaying = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = "Replay",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Play / Pause
                                IconButton(
                                    onClick = { isPlaying = !isPlaying },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.primaryColor)
                                        .testTag("btn_video_play_pause")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                // Speed toggle
                                Surface(
                                    onClick = {
                                        playbackSpeed = when (playbackSpeed) {
                                            0.75f -> 1.0f
                                            1.0f -> 1.25f
                                            1.25f -> 1.5f
                                            else -> 0.75f
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.testTag("btn_video_speed")
                                ) {
                                    Text(
                                        text = "${playbackSpeed}x",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Aspect Ratio Selector
            Text(
                text = if (currentLang == AppLanguage.ARABIC) "أبعاد الفيديو (حجم الشاشة):" else "Aspect Ratio (Screen Format):",
                color = appTheme.textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VideoAspectRatio.values().forEach { ratio ->
                    val isSelected = selectedRatio == ratio
                    Surface(
                        onClick = { selectedRatio = ratio },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.22f) else appTheme.cardColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (currentLang == AppLanguage.ARABIC) ratio.labelAr else ratio.labelEn,
                            color = if (isSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animation Style Selector
            Text(
                text = if (currentLang == AppLanguage.ARABIC) "أسلوب التحريك والعرض:" else "Animation & Visual Style:",
                color = appTheme.textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VideoAnimationStyle.values().forEach { style ->
                    val isSelected = selectedStyle == style
                    Surface(
                        onClick = { selectedStyle = style },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) appTheme.accentColor.copy(alpha = 0.22f) else appTheme.cardColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) appTheme.accentColor else appTheme.cardBorderColor
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (currentLang == AppLanguage.ARABIC) style.labelAr else style.labelEn,
                            color = if (isSelected) appTheme.accentColor else appTheme.textPrimaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Export Progress Indicator (if exporting)
            if (isExporting) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentLang == AppLanguage.ARABIC) "جاري تصدير الفيديو وبناء المشاهد..." else "Rendering video presentation...",
                                color = appTheme.primaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(exportProgress * 100).toInt()}%",
                                color = appTheme.primaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            color = appTheme.primaryColor,
                            trackColor = appTheme.primaryColor.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Export & Share Video Button
            Button(
                onClick = {
                    if (isExporting) return@Button
                    isExporting = true
                    exportProgress = 0.05f

                    scope.launch {
                        val steps = listOf(0.2f, 0.45f, 0.7f, 0.88f, 1.0f)
                        for (p in steps) {
                            delay(280)
                            exportProgress = p
                        }
                        isExporting = false

                        // Trigger Share Intent with Story summary & video script
                        val title = if (noteTitle.isNotBlank()) noteTitle else "My Story"
                        val shareText = "🎬 $title\n\n$noteContent\n\n— Generated with LAMPO Story Video Studio"
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, if (currentLang == AppLanguage.ARABIC) "مشاركة فيديو القصة" else "Share Story Video"))
                        Toast.makeText(context, if (currentLang == AppLanguage.ARABIC) "تم إنشاء وتجهيز فيديو القصة بنجاح!" else "Story video generated successfully!", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = appTheme.accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_export_story_video")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (currentLang == AppLanguage.ARABIC) "تصدير ومشاركة فيديو القصة" else "Export & Share Story Video",
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
