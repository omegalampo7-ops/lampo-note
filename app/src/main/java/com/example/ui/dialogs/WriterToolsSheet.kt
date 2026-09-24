package com.example.ui.dialogs

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AmbientTrack
import com.example.audio.CosmicAudioEngine
import com.example.book.BookPageThemeData
import com.example.book.BookPageThemeId
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.book.StickerLibrary
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignRight
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import com.example.data.model.BookChapter
import com.example.data.model.WritingMetadata
import com.example.data.model.WritingType
import com.example.data.model.NoteListEntity
import com.example.ui.components.ListIconHelper
import com.example.ui.theme.LocalAppTheme
import java.util.UUID

enum class ToolsSection(val label: String) {
    CHAPTERS("Chapters"),
    THEME("Themes"),
    APPEARANCE("Paper & Font"),
    STICKERS("Stickers"),
    WRITING("Writing"),
    AI("AI Muse"),
    MUSIC("Atmosphere"),
    SECURITY("Details"),
    EXPORT("Export & Read")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriterToolsSheet(
    currentThemeId: String,
    onSelectTheme: (BookPageThemeId) -> Unit,
    customAppearance: PageCustomAppearance,
    onUpdateAppearance: (PageCustomAppearance) -> Unit,
    onAddSticker: (BookSticker) -> Unit,
    activeStickersCount: Int,
    onClearAllStickers: () -> Unit,
    // AI triggers
    onTriggerAiExpand: () -> Unit,
    onOpenCosmicMuse: () -> Unit,
    // Audio engine
    audioEngine: CosmicAudioEngine,
    // Details
    isLocked: Boolean,
    onToggleLock: () -> Unit,
    currentMood: String,
    onSelectMood: (String) -> Unit,
    allLists: List<NoteListEntity>,
    selectedListId: Long,
    onSelectList: (Long) -> Unit,
    // Chapters
    hasChapters: Boolean = false,
    chapters: List<BookChapter> = emptyList(),
    currentChapterIndex: Int = 0,
    onSelectChapter: (Int) -> Unit = {},
    onAddChapter: () -> Unit = {},
    onDeleteChapter: (String) -> Unit = {},
    onRenameChapter: (String, String) -> Unit = { _, _ -> },
    // Mode Adaptations
    writingType: WritingType = WritingType.NOTE,
    writingMetadata: WritingMetadata = WritingMetadata(),
    onUpdateMetadata: (WritingMetadata) -> Unit = {},
    // Reader & Export
    onOpenReader: () -> Unit,
    onShareText: () -> Unit,
    onShareImage: () -> Unit = {},
    onExportPdf: () -> Unit = {},
    onExportMarkdown: () -> Unit,
    // Dismiss
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val availableSections = remember(hasChapters) {
        if (hasChapters) {
            listOf(
                ToolsSection.CHAPTERS,
                ToolsSection.THEME,
                ToolsSection.APPEARANCE,
                ToolsSection.STICKERS,
                ToolsSection.WRITING,
                ToolsSection.AI,
                ToolsSection.MUSIC,
                ToolsSection.SECURITY,
                ToolsSection.EXPORT
            )
        } else {
            ToolsSection.entries.filter { it != ToolsSection.CHAPTERS }
        }
    }

    var currentSection by remember { mutableStateOf(if (hasChapters) ToolsSection.CHAPTERS else ToolsSection.THEME) }
    var selectedStickerCategory by remember { mutableStateOf(StickerLibrary.categories.first()) }
    var chapterToRename by remember { mutableStateOf<BookChapter?>(null) }
    var renameInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = appTheme.surfaceColor,
        tonalElevation = 6.dp,
        modifier = Modifier.testTag("writer_tools_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Writer Tools",
                        color = appTheme.textPrimaryColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close tools",
                        tint = appTheme.textMutedColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Category Navigation Tabs
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(availableSections) { sec ->
                    val isSelected = currentSection == sec
                    Surface(
                        onClick = { currentSection = sec },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) appTheme.primaryColor else appTheme.cardColor,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                        ),
                        modifier = Modifier.testTag("tab_tools_${sec.name.lowercase()}")
                    ) {
                        Text(
                            text = sec.label,
                            color = if (isSelected) (if (appTheme.isLight) Color.White else appTheme.backgroundColor) else appTheme.textPrimaryColor,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body content according to selected section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                when (currentSection) {
                    ToolsSection.CHAPTERS -> {
                        // Story Chapters Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Story Chapters",
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${chapters.size} chapters in this manuscript",
                                    color = appTheme.textMutedColor,
                                    fontSize = 12.sp
                                )
                            }

                            Surface(
                                onClick = {
                                    onAddChapter()
                                    Toast.makeText(context, "New chapter added", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.primaryColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.4f)),
                                modifier = Modifier.testTag("btn_add_chapter_tools")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Add Chapter",
                                        color = appTheme.primaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chapters.forEachIndexed { index, chapter ->
                                val isCurrent = index == currentChapterIndex
                                val chWords = if (chapter.content.isBlank()) 0 else chapter.content.trim().split(Regex("\\s+")).size

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectChapter(index)
                                            onDismiss()
                                        }
                                        .testTag("chapter_item_$index"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrent) appTheme.primaryColor.copy(alpha = 0.15f) else appTheme.cardColor
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrent) appTheme.primaryColor else appTheme.cardBorderColor
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Ch. ${chapter.number}: ${chapter.title}",
                                                    color = appTheme.textPrimaryColor,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                                )
                                                if (isCurrent) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = appTheme.primaryColor,
                                                    ) {
                                                        Text(
                                                            text = "Active",
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "$chWords words • ${if (chapter.isCompleted) "Completed" else "Draft"}",
                                                color = appTheme.textMutedColor,
                                                fontSize = 11.sp
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    chapterToRename = chapter
                                                    renameInput = chapter.title
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Rename chapter",
                                                    tint = appTheme.textMutedColor,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }

                                            if (chapters.size > 1) {
                                                IconButton(
                                                    onClick = {
                                                        onDeleteChapter(chapter.id)
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete chapter",
                                                        tint = Color(0xFFFF6B6B),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.THEME -> {
                        // 1. Page Themes Grid
                        Text(
                            text = "Book Page Theme",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Choose the texture, age, and style of your book's paper leaves",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val allThemes = BookPageThemeRegistry.allThemes
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            allThemes.chunked(2).forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowThemes.forEach { themeItem ->
                                        val isCurrent = currentThemeId.equals(themeItem.id.key, ignoreCase = true)
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onSelectTheme(themeItem.id) }
                                                .testTag("theme_card_${themeItem.id.key}"),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                                            border = BorderStroke(
                                                if (isCurrent) 2.dp else 1.dp,
                                                if (isCurrent) appTheme.primaryColor else appTheme.cardBorderColor
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Mini paper preview swatch
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            if (themeItem.paperGradientEnd != null) {
                                                                Brush.verticalGradient(
                                                                    listOf(themeItem.paperColor, themeItem.paperGradientEnd)
                                                                )
                                                            } else {
                                                                Brush.linearGradient(listOf(themeItem.paperColor, themeItem.paperColor))
                                                            }
                                                        )
                                                        .border(0.8.dp, themeItem.borderColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                                )

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = themeItem.name,
                                                        color = appTheme.textPrimaryColor,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = themeItem.description,
                                                        color = appTheme.textMutedColor,
                                                        fontSize = 10.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (isCurrent) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = appTheme.primaryColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (rowThemes.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.APPEARANCE -> {
                        // 2. Paper & Font Appearance
                        Text(
                            text = "Page Appearance & Typography",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Fine-tune margins, fonts, line height, and guidelines",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Font Type
                        Text(
                            text = "Font Family",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Serif", "Sans", "Cursive", "Monospace").forEach { fType ->
                                val isSelected = customAppearance.fontType == fType
                                Surface(
                                    onClick = { onUpdateAppearance(customAppearance.copy(fontType = fType)) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.2f) else appTheme.cardColor,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = fType,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Font Size Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Font Size", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Text("${customAppearance.fontSizeSp.toInt()} sp", color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.fontSizeSp,
                            onValueChange = { onUpdateAppearance(customAppearance.copy(fontSizeSp = it)) },
                            valueRange = 13f..24f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        // Line Spacing
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Line Spacing", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Text(String.format("%.1fx", customAppearance.lineSpacingMultiplier), color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.lineSpacingMultiplier,
                            onValueChange = { onUpdateAppearance(customAppearance.copy(lineSpacingMultiplier = it)) },
                            valueRange = 1.2f..2.2f,
                            steps = 10,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        // Page Margins
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Page Margin", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Text("${customAppearance.marginPaddingDp} dp", color = appTheme.primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = customAppearance.marginPaddingDp.toFloat(),
                            onValueChange = { onUpdateAppearance(customAppearance.copy(marginPaddingDp = it.toInt())) },
                            valueRange = 12f..36f,
                            steps = 6,
                            colors = SliderDefaults.colors(
                                thumbColor = appTheme.primaryColor,
                                activeTrackColor = appTheme.primaryColor,
                                inactiveTrackColor = appTheme.cardBorderColor
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggles: Ruled Lines, Page Borders, Page Number
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ruled Notebook Lines", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Switch(
                                checked = customAppearance.showRuledLines,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showRuledLines = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Decorative Page Border", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Switch(
                                checked = customAppearance.showBorders,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showBorders = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Show Page Number", color = appTheme.textPrimaryColor, fontSize = 13.sp)
                            Switch(
                                checked = customAppearance.showPageNumber,
                                onCheckedChange = { onUpdateAppearance(customAppearance.copy(showPageNumber = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = appTheme.primaryColor)
                            )
                        }
                    }

                    ToolsSection.STICKERS -> {
                        // 3. Stickers Picker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Book Stickers Library",
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Tap to place a sticker on your page ($activeStickersCount active)",
                                    color = appTheme.textMutedColor,
                                    fontSize = 12.sp
                                )
                            }

                            if (activeStickersCount > 0) {
                                Surface(
                                    onClick = onClearAllStickers,
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFF6B6B).copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "Clear All",
                                        color = Color(0xFFFF6B6B),
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Row
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(StickerLibrary.categories) { cat ->
                                val isSelected = selectedStickerCategory == cat
                                Surface(
                                    onClick = { selectedStickerCategory = cat },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.cardColor,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor
                                    )
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stickers Grid for chosen category
                        val categoryStickers = StickerLibrary.getByCategory(selectedStickerCategory)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categoryStickers.forEach { stickerDef ->
                                Surface(
                                    onClick = {
                                        val newSticker = BookSticker(
                                            id = UUID.randomUUID().toString(),
                                            stickerId = stickerDef.id,
                                            category = stickerDef.category,
                                            xPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                                            yPercent = (0.25f + (Math.random() * 0.5f)).toFloat(),
                                            scale = 1.0f,
                                            rotation = 0f
                                        )
                                        onAddSticker(newSticker)
                                        Toast.makeText(context, "Added ${stickerDef.name} to page", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = appTheme.cardColor,
                                    border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = stickerDef.glyph, fontSize = 26.sp)
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.WRITING -> {
                        // 4. Writing & Formatting
                        Text(
                            text = "Writing Assistant & Stats",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Formatting shortcuts and word counting",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Formatting Quick Keys",
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Icons.Default.FormatBold to "Bold",
                                        Icons.Default.FormatItalic to "Italic",
                                        Icons.Default.FormatQuote to "Quote",
                                        Icons.AutoMirrored.Filled.FormatListBulleted to "Bullet"
                                    ).forEach { (icon, label) ->
                                        Surface(
                                            onClick = {
                                                Toast.makeText(context, "$label shortcut ready", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = appTheme.surfaceColor,
                                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = appTheme.primaryColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(label, color = appTheme.textPrimaryColor, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.AI -> {
                        // 5. AI Muse
                        Text(
                            text = "Gemini AI & Cosmic Muse",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Smart story expander, finish assistance, and inspiration vault",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Option 1: AI Expand & Finish
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onTriggerAiExpand()
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.primaryColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "✨ Gemini: Finish & Expand Note",
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Analyze your writing and generate natural poetic or informative completions",
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Option 2: Cosmic Muse
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onOpenCosmicMuse()
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.secondaryColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(appTheme.secondaryColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = appTheme.secondaryColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cosmic Muse Starters & Words",
                                        color = appTheme.textPrimaryColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Overcome writer's block with poetic prompts, ocean musings, and evocative phrases",
                                        color = appTheme.textMutedColor,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    ToolsSection.MUSIC -> {
                        // 6. Ambient Atmosphere & Music
                        val isPlaying by audioEngine.isPlaying.collectAsState()
                        val currentTrack by audioEngine.currentTrack.collectAsState()
                        val volume by audioEngine.volume.collectAsState()
                        val boost by audioEngine.boostEnabled.collectAsState()

                        Text(
                            text = "Ambient Soundscapes",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Calming synthesized waves and cosmic drones for deep focus",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Master Player Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { audioEngine.togglePlayPause() },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(appTheme.primaryColor)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isPlaying) "Pause" else "Play",
                                                tint = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = currentTrack.title,
                                                color = appTheme.textPrimaryColor,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isPlaying) "Playing soothing synthesizer" else "Paused",
                                                color = if (isPlaying) appTheme.primaryColor else appTheme.textMutedColor,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    // Cosmic Bass Boost
                                    Surface(
                                        onClick = { audioEngine.toggleBoost() },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (boost) appTheme.accentColor.copy(alpha = 0.25f) else appTheme.surfaceColor,
                                        border = BorderStroke(1.dp, if (boost) appTheme.accentColor else appTheme.cardBorderColor)
                                    ) {
                                        Text(
                                            text = "Deep Boost",
                                            color = if (boost) appTheme.accentColor else appTheme.textMutedColor,
                                            fontSize = 11.sp,
                                            fontWeight = if (boost) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Volume Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = appTheme.textMutedColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Slider(
                                        value = volume,
                                        onValueChange = { audioEngine.setVolume(it) },
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = appTheme.primaryColor,
                                            activeTrackColor = appTheme.primaryColor,
                                            inactiveTrackColor = appTheme.cardBorderColor
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Track selection pills
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AmbientTrack.entries) { track ->
                                        val isTrackSelected = currentTrack == track
                                        Surface(
                                            onClick = { audioEngine.setTrack(track) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isTrackSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.surfaceColor,
                                            border = BorderStroke(1.dp, if (isTrackSelected) appTheme.primaryColor else appTheme.cardBorderColor)
                                        ) {
                                            Text(
                                                text = track.title,
                                                color = if (isTrackSelected) appTheme.primaryColor else appTheme.textPrimaryColor,
                                                fontSize = 11.sp,
                                                fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.SECURITY -> {
                        // 7. Security, Notebook & Mood
                        Text(
                            text = "Document Properties & Protection",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Assign notebooks, tags, and private locks",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Lock Toggle
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = appTheme.cardColor),
                            border = BorderStroke(1.dp, appTheme.cardBorderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = if (isLocked) appTheme.accentColor else appTheme.textMutedColor
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isLocked) "Private Vault Locked" else "Public Page",
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (isLocked) "Requires PIN to open" else "Unlocked",
                                            color = appTheme.textMutedColor,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Switch(
                                    checked = isLocked,
                                    onCheckedChange = { onToggleLock() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = appTheme.accentColor)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mood selection
                        Text("Mood Tag", color = appTheme.textPrimaryColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Deep Calm", "Inspired", "Cosmic Wonder", "Flow", "Night Zen").forEach { m ->
                                val isSelected = currentMood == m
                                Surface(
                                    onClick = { onSelectMood(m) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.2f) else appTheme.cardColor,
                                    border = BorderStroke(1.dp, if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = m,
                                        color = if (isSelected) appTheme.primaryColor else appTheme.textMutedColor,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Notebook / List Assignment
                        Text("Notebook Collection", color = appTheme.textPrimaryColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        LazyRow(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(allLists) { listEntity ->
                                val isSelected = listEntity.id == selectedListId
                                Surface(
                                    onClick = { onSelectList(listEntity.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) appTheme.primaryColor.copy(alpha = 0.25f) else appTheme.cardColor,
                                    border = BorderStroke(1.dp, if (isSelected) appTheme.primaryColor else appTheme.cardBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = ListIconHelper.getIcon(listEntity.iconName),
                                            contentDescription = null,
                                            tint = ListIconHelper.parseColor(listEntity.colorHex),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = listEntity.name,
                                            color = appTheme.textPrimaryColor,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ToolsSection.EXPORT -> {
                        // 8. Reader Mode & Export
                        Text(
                            text = "Reader Mode & Publishing",
                            color = appTheme.textPrimaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Read with voice narrator or export your work",
                            color = appTheme.textMutedColor,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Reader Mode Button
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenReader()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = appTheme.primaryColor)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open in Book Reader Mode",
                                color = if (appTheme.isLight) Color.White else appTheme.backgroundColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Share Text
                            Surface(
                                onClick = onShareText,
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        tint = appTheme.primaryColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share Text", color = appTheme.textPrimaryColor, fontSize = 12.sp)
                                }
                            }

                            // Share Image
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onShareImage()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = null,
                                        tint = appTheme.accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Page Image", color = appTheme.textPrimaryColor, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Export PDF
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onExportPdf()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = Color(0xFFFF6B6B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export PDF", color = appTheme.textPrimaryColor, fontSize = 12.sp)
                                }
                            }

                            // Export Markdown
                            Surface(
                                onClick = onExportMarkdown,
                                shape = RoundedCornerShape(10.dp),
                                color = appTheme.cardColor,
                                border = BorderStroke(1.dp, appTheme.cardBorderColor),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = null,
                                        tint = appTheme.secondaryColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Markdown", color = appTheme.textPrimaryColor, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename Chapter Dialog
    if (chapterToRename != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { chapterToRename = null },
            title = { Text("Rename Chapter", color = appTheme.textPrimaryColor) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("Chapter Title") },
                    singleLine = true
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    val ch = chapterToRename
                    if (ch != null && renameInput.isNotBlank()) {
                        onRenameChapter(ch.id, renameInput)
                    }
                    chapterToRename = null
                }) {
                    Text("Save", color = appTheme.primaryColor)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { chapterToRename = null }) {
                    Text("Cancel", color = appTheme.textMutedColor)
                }
            }
        )
    }
}
