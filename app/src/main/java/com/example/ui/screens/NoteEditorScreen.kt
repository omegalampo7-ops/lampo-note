package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.GeminiWritingAssistant
import com.example.audio.CosmicAudioEngine
import com.example.book.BookPageThemeData
import com.example.book.BookPageThemeRegistry
import com.example.book.BookSticker
import com.example.book.PageCustomAppearance
import com.example.data.model.BookChapter
import com.example.data.model.NoteEntity
import com.example.data.model.WritingMetadata
import com.example.data.model.WritingType
import com.example.data.repository.NoteRepository
import com.example.security.SecurityManager
import com.example.ui.AppStrings
import com.example.ui.LocalAppLanguage
import com.example.ui.components.BookPageSurface
import com.example.ui.components.DeepSpaceOceanBackground
import com.example.ui.dialogs.AiNoteSuggestionBottomSheet
import com.example.ui.dialogs.CosmicMuseSheet
import com.example.ui.dialogs.SecurityVaultDialog
import com.example.ui.dialogs.WriterToolsSheet
import com.example.ui.export.ShareExportHelper
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: Long,
    initialListId: Long = 1L,
    repository: NoteRepository,
    audioEngine: CosmicAudioEngine,
    writingAssistant: GeminiWritingAssistant,
    securityManager: SecurityManager,
    onNavigateToReader: (Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLang = LocalAppLanguage.current
    val appTheme = LocalAppTheme.current

    val allLists by repository.allLists.collectAsState(initial = emptyList())

    // Note state
    var currentNoteId by remember { mutableLongStateOf(noteId) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var selectedListId by remember { mutableLongStateOf(initialListId) }
    var isLocked by remember { mutableStateOf(false) }
    var noteMood by remember { mutableStateOf("Deep Calm") }

    // Writing Types & Chapters State
    var writingType by remember { mutableStateOf(WritingType.NOTE) }
    var hasChapters by remember { mutableStateOf(false) }
    var chapters by remember { mutableStateOf<List<BookChapter>>(emptyList()) }
    var currentChapterIndex by remember { mutableIntStateOf(0) }
    var writingMetadata by remember { mutableStateOf(WritingMetadata()) }

    // Poetry & Mode custom formatting states
    var poetryAlignment by remember { mutableStateOf(TextAlign.Start) }
    var showAddSpeakerDialog by remember { mutableStateOf(false) }
    var newSpeakerInput by remember { mutableStateOf("") }

    // Book Page Theme & Appearance state
    var pageThemeId by remember { mutableStateOf("classic") }
    var pageAppearance by remember { mutableStateOf(PageCustomAppearance()) }
    var stickers by remember { mutableStateOf<List<BookSticker>>(emptyList()) }
    var selectedStickerId by remember { mutableStateOf<String?>(null) }

    // Tools Bottom Sheet & Dialog States
    var showToolsSheet by remember { mutableStateOf(false) }
    var showAiSuggestionSheet by remember { mutableStateOf(false) }
    var showMuseSheet by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    // Active Book Theme Data
    val currentBookTheme: BookPageThemeData = remember(pageThemeId) {
        BookPageThemeRegistry.getTheme(pageThemeId)
    }

    // Resolve Font
    val resolvedFontFamily = remember(pageAppearance.fontType, currentBookTheme.fontFamily) {
        when (pageAppearance.fontType) {
            "Serif" -> FontFamily.Serif
            "Sans" -> FontFamily.SansSerif
            "Monospace" -> FontFamily.Monospace
            "Cursive" -> FontFamily.Cursive
            else -> currentBookTheme.fontFamily
        }
    }

    // Load initial note data
    LaunchedEffect(noteId) {
        if (noteId > 0L) {
            val existing = repository.getNoteById(noteId)
            if (existing != null) {
                noteTitle = existing.title
                noteContent = existing.content
                selectedListId = existing.listId
                isLocked = existing.isLocked
                noteMood = existing.mood
                pageThemeId = existing.pageThemeId
                stickers = BookSticker.parseList(existing.stickersJson)
                pageAppearance = PageCustomAppearance.fromJson(existing.pageAppearanceJson)
                
                val loadedType = WritingType.fromId(existing.writingType)
                writingType = loadedType
                hasChapters = existing.hasChapters
                val loadedChapters = BookChapter.parseList(existing.chaptersJson)
                chapters = if (hasChapters && loadedChapters.isEmpty()) {
                    listOf(BookChapter(number = 1, title = "Chapter 1", content = existing.content))
                } else {
                    loadedChapters
                }
                writingMetadata = WritingMetadata.fromJson(existing.writingMetadataJson)
            }
        }
    }

    // Auto save note
    fun saveNote(
        titleToSave: String = noteTitle,
        contentToSave: String = noteContent,
        themeToSave: String = pageThemeId,
        stickersToSave: List<BookSticker> = stickers,
        appearanceToSave: PageCustomAppearance = pageAppearance,
        lockedToSave: Boolean = isLocked,
        listToSave: Long = selectedListId,
        moodToSave: String = noteMood,
        typeToSave: WritingType = writingType,
        hasChaptersToSave: Boolean = hasChapters,
        chaptersToSave: List<BookChapter> = chapters,
        metadataToSave: WritingMetadata = writingMetadata
    ) {
        if (titleToSave.isNotBlank() || contentToSave.isNotBlank() || stickersToSave.isNotEmpty() || chaptersToSave.isNotEmpty()) {
            scope.launch {
                val savedId = repository.insertOrUpdateNote(
                    NoteEntity(
                        id = currentNoteId,
                        title = titleToSave,
                        content = contentToSave,
                        listId = listToSave,
                        isLocked = lockedToSave,
                        updatedAt = System.currentTimeMillis(),
                        mood = moodToSave,
                        pageThemeId = themeToSave,
                        stickersJson = BookSticker.serializeList(stickersToSave),
                        pageAppearanceJson = appearanceToSave.toJson(),
                        writingType = typeToSave.id,
                        hasChapters = hasChaptersToSave,
                        chaptersJson = BookChapter.serializeList(chaptersToSave),
                        writingMetadataJson = metadataToSave.toJson().toString()
                    )
                )
                currentNoteId = savedId
            }
        }
    }

    // Active Chapter
    val activeChapter: BookChapter? = remember(hasChapters, chapters, currentChapterIndex) {
        if (hasChapters && chapters.isNotEmpty()) {
            chapters.getOrNull(currentChapterIndex) ?: chapters.first()
        } else {
            null
        }
    }

    val currentContentToDisplay = if (hasChapters && activeChapter != null) {
        activeChapter.content
    } else {
        noteContent
    }

    // Finish Current Chapter and Start Next
    fun finishCurrentChapter() {
        if (!hasChapters || chapters.isEmpty()) return
        val currentNumber = activeChapter?.number ?: (currentChapterIndex + 1)
        val updated = chapters.mapIndexed { idx, ch ->
            if (idx == currentChapterIndex) ch.copy(isCompleted = true) else ch
        }.toMutableList()

        val nextNumber = updated.size + 1
        val nextChapter = BookChapter(
            id = UUID.randomUUID().toString(),
            number = nextNumber,
            title = "Chapter $nextNumber",
            content = "",
            isCompleted = false
        )
        updated.add(nextChapter)
        chapters = updated
        currentChapterIndex = updated.lastIndex

        val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
        noteContent = aggregated
        saveNote(contentToSave = aggregated, chaptersToSave = updated)
        Toast.makeText(context, "Chapter $currentNumber finished! Chapter $nextNumber started.", Toast.LENGTH_SHORT).show()
    }

    val wordCount = remember(currentContentToDisplay, hasChapters, chapters) {
        val textToCount = if (hasChapters) {
            chapters.joinToString(" ") { it.content }
        } else {
            noteContent
        }
        if (textToCount.isBlank()) 0 else textToCount.trim().split(Regex("\\s+")).size
    }

    val currentList = allLists.find { it.id == selectedListId } ?: allLists.firstOrNull()

    DeepSpaceOceanBackground(lowPowerMode = false) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // Calm, uncluttered top bar with direct Reader access and Tools
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            saveNote()
                            onBack()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("btn_editor_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Save and go back",
                            tint = appTheme.textPrimaryColor
                        )
                    }

                    // Mode & Word count indicator
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = appTheme.surfaceColor.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, appTheme.cardBorderColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (hasChapters && activeChapter != null) {
                                    "Ch. ${activeChapter.number}/${chapters.size}"
                                } else {
                                    writingType.displayName
                                },
                                color = appTheme.primaryColor,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = " • $wordCount words",
                                color = appTheme.textMutedColor,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // PRIMARY READER MODE BUTTON (Direct, Outside Tools Menu)
                        Surface(
                            onClick = {
                                saveNote()
                                if (currentNoteId > 0L) {
                                    onNavigateToReader(currentNoteId)
                                } else {
                                    scope.launch {
                                        val savedId = repository.insertOrUpdateNote(
                                            NoteEntity(
                                                title = noteTitle,
                                                content = noteContent,
                                                listId = selectedListId,
                                                isLocked = isLocked,
                                                mood = noteMood,
                                                pageThemeId = pageThemeId,
                                                stickersJson = BookSticker.serializeList(stickers),
                                                pageAppearanceJson = pageAppearance.toJson(),
                                                writingType = writingType.id,
                                                hasChapters = hasChapters,
                                                chaptersJson = BookChapter.serializeList(chapters),
                                                writingMetadataJson = writingMetadata.toJson().toString()
                                            )
                                        )
                                        currentNoteId = savedId
                                        onNavigateToReader(savedId)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = appTheme.primaryColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, appTheme.primaryColor.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("btn_writer_reader")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = "Read mode",
                                    tint = appTheme.primaryColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Read",
                                    color = appTheme.primaryColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tools studio action button
                        Surface(
                            onClick = { showToolsSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = appTheme.cardColor,
                            border = BorderStroke(1.dp, appTheme.cardBorderColor),
                            modifier = Modifier.testTag("btn_writer_tools")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Writer Studio Tools",
                                    tint = appTheme.textPrimaryColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Tools",
                                    color = appTheme.textPrimaryColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            // MAIN IMMERSIVE WRITING AREA: THE BOOK PAGE
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                BookPageSurface(
                    theme = currentBookTheme,
                    customAppearance = pageAppearance,
                    stickers = stickers,
                    selectedStickerId = selectedStickerId,
                    onSelectSticker = { selectedStickerId = it },
                    onUpdateSticker = { updated ->
                        stickers = stickers.map { if (it.id == updated.id) updated else it }
                        saveNote(stickersToSave = stickers)
                    },
                    onDeleteSticker = { stickerId ->
                        stickers = stickers.filterNot { it.id == stickerId }
                        selectedStickerId = null
                        saveNote(stickersToSave = stickers)
                    },
                    onDuplicateSticker = { duplicated ->
                        stickers = stickers + duplicated
                        selectedStickerId = duplicated.id
                        saveNote(stickersToSave = stickers)
                    },
                    isEditable = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // 1. Title at the top of the page
                        BasicTextField(
                            value = noteTitle,
                            onValueChange = {
                                noteTitle = it
                                saveNote(titleToSave = it)
                            },
                            textStyle = TextStyle(
                                color = currentBookTheme.titleColor,
                                fontSize = (pageAppearance.fontSizeSp + 6).sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = resolvedFontFamily,
                                letterSpacing = 0.4.sp
                            ),
                            cursorBrush = SolidColor(currentBookTheme.accentColor),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (noteTitle.isEmpty()) {
                                        Text(
                                            text = when (writingType) {
                                                WritingType.STORY -> "Story Title..."
                                                WritingType.POETRY -> "Poem Title..."
                                                WritingType.CONVERSATION -> "Conversation Title..."
                                                WritingType.SCRIPT -> "Scene or Screenplay Title..."
                                                WritingType.PLANNING -> "Project / Goal Plan..."
                                                WritingType.IDEAS -> "Creative Idea..."
                                                WritingType.DIARY -> "Journal Entry..."
                                                else -> AppStrings.titlePlaceholder(currentLang)
                                            },
                                            color = currentBookTheme.textColor.copy(alpha = 0.35f),
                                            fontSize = (pageAppearance.fontSizeSp + 6).sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = resolvedFontFamily
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_note_title")
                        )

                        // 2. Mode-Specific Header Ribbons
                        when (writingType) {
                            WritingType.POETRY -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Alignment selectors for poem
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(
                                            Icons.AutoMirrored.Filled.FormatAlignLeft to TextAlign.Start,
                                            Icons.Default.FormatAlignCenter to TextAlign.Center,
                                            Icons.AutoMirrored.Filled.FormatAlignRight to TextAlign.End
                                        ).forEach { (icon, align) ->
                                            val isSel = poetryAlignment == align
                                            Surface(
                                                onClick = { poetryAlignment = align },
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isSel) currentBookTheme.accentColor.copy(alpha = 0.25f) else Color.Transparent,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = null,
                                                        tint = if (isSel) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Poetic Stanzas Preserved",
                                        color = currentBookTheme.textColor.copy(alpha = 0.5f),
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }

                            WritingType.CONVERSATION -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item {
                                        Surface(
                                            onClick = { showAddSpeakerDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                            border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f)),
                                            modifier = Modifier.testTag("btn_add_speaker")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = currentBookTheme.accentColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "Speaker",
                                                    color = currentBookTheme.accentColor,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    items(writingMetadata.conversationSpeakers) { speaker ->
                                        Surface(
                                            onClick = {
                                                val prefix = if (noteContent.isEmpty() || noteContent.endsWith("\n")) "" else "\n"
                                                noteContent += "$prefix$speaker: "
                                                saveNote(contentToSave = noteContent)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = currentBookTheme.paperColor.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, currentBookTheme.textColor.copy(alpha = 0.2f)),
                                            modifier = Modifier.testTag("btn_speaker_$speaker")
                                        ) {
                                            Text(
                                                text = speaker,
                                                color = currentBookTheme.textColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            WritingType.SCRIPT -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("INT.", "EXT.", "CHARACTER", "ACTION", "TRANSITION").forEach { tag ->
                                        item {
                                            Surface(
                                                onClick = {
                                                    val addition = when (tag) {
                                                        "INT." -> "\nINT. SCENE - DAY\n"
                                                        "EXT." -> "\nEXT. LOCATION - NIGHT\n"
                                                        "CHARACTER" -> "\n\n        CHARACTER NAME\n"
                                                        "ACTION" -> "\nAction line describes the atmosphere.\n"
                                                        "TRANSITION" -> "\n\nCUT TO:\n"
                                                        else -> ""
                                                    }
                                                    noteContent += addition
                                                    saveNote(contentToSave = noteContent)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = currentBookTheme.accentColor.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.3f))
                                            ) {
                                                Text(
                                                    text = tag,
                                                    color = currentBookTheme.accentColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            WritingType.PLANNING -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    onClick = {
                                        val prefix = if (noteContent.isEmpty() || noteContent.endsWith("\n")) "" else "\n"
                                        noteContent += "$prefix[ ] "
                                        saveNote(contentToSave = noteContent)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Checklist Item", color = currentBookTheme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            WritingType.IDEAS -> {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Creative Spark", color = currentBookTheme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Surface(
                                        onClick = {
                                            writingType = WritingType.STORY
                                            hasChapters = true
                                            chapters = listOf(BookChapter(number = 1, title = "Chapter 1", content = noteContent))
                                            saveNote(typeToSave = WritingType.STORY, hasChaptersToSave = true, chaptersToSave = chapters)
                                            Toast.makeText(context, "Converted idea into a multi-chapter Story!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f))
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null, tint = currentBookTheme.accentColor, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Convert to Story", color = currentBookTheme.accentColor, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            WritingType.DIARY -> {
                                Spacer(modifier = Modifier.height(6.dp))
                                val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
                                Text(
                                    text = dateFormat.format(Date()),
                                    color = currentBookTheme.textColor.copy(alpha = 0.55f),
                                    fontSize = 11.5.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }

                            else -> { /* Note, no special ribbon */ }
                        }

                        // 3. Chapter Ribbon for Story Mode with Chapters
                        if (hasChapters && activeChapter != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = currentBookTheme.paperColor.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Previous Chapter button
                                    IconButton(
                                        onClick = {
                                            if (currentChapterIndex > 0) {
                                                currentChapterIndex--
                                            }
                                        },
                                        enabled = currentChapterIndex > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronLeft,
                                            contentDescription = "Previous chapter",
                                            tint = if (currentChapterIndex > 0) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.2f)
                                        )
                                    }

                                    // Chapter title & info
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "Chapter ${activeChapter.number}: ${activeChapter.title}",
                                            color = currentBookTheme.titleColor,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${activeChapter.content.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size} words • ${if (activeChapter.isCompleted) "Completed" else "Writing"}",
                                            color = currentBookTheme.textColor.copy(alpha = 0.55f),
                                            fontSize = 10.sp
                                        )
                                    }

                                    // Next Chapter button
                                    IconButton(
                                        onClick = {
                                            if (currentChapterIndex < chapters.lastIndex) {
                                                currentChapterIndex++
                                            }
                                        },
                                        enabled = currentChapterIndex < chapters.lastIndex,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Next chapter",
                                            tint = if (currentChapterIndex < chapters.lastIndex) currentBookTheme.accentColor else currentBookTheme.textColor.copy(alpha = 0.2f)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 4. Book content directly underneath
                        BasicTextField(
                            value = currentContentToDisplay,
                            onValueChange = { newContent ->
                                if (hasChapters && activeChapter != null) {
                                    val updatedList = chapters.mapIndexed { idx, ch ->
                                        if (idx == currentChapterIndex) ch.copy(content = newContent) else ch
                                    }
                                    chapters = updatedList
                                    val aggregated = updatedList.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                                    noteContent = aggregated
                                    saveNote(contentToSave = aggregated, chaptersToSave = updatedList)
                                } else {
                                    noteContent = newContent
                                    saveNote(contentToSave = newContent)
                                }
                            },
                            textStyle = TextStyle(
                                color = currentBookTheme.textColor,
                                fontSize = pageAppearance.fontSizeSp.sp,
                                lineHeight = (pageAppearance.fontSizeSp * pageAppearance.lineSpacingMultiplier).sp,
                                fontFamily = resolvedFontFamily,
                                letterSpacing = 0.2.sp,
                                textAlign = if (writingType == WritingType.POETRY) poetryAlignment else TextAlign.Start
                            ),
                            cursorBrush = SolidColor(currentBookTheme.accentColor),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 360.dp)
                                ) {
                                    if (currentContentToDisplay.isEmpty()) {
                                        Text(
                                            text = when (writingType) {
                                                WritingType.STORY -> "Begin chapter one... Describe the world, the characters, or the inciting moment."
                                                WritingType.POETRY -> "Line one...\nLine two...\n\nStanza two..."
                                                WritingType.CONVERSATION -> "Tap a speaker above to begin dialogue."
                                                WritingType.SCRIPT -> "Describe the scene setting and characters."
                                                WritingType.PLANNING -> "Outline goals, milestones, and actionable tasks."
                                                WritingType.IDEAS -> "Capture the thoughts, inspiration, or key points."
                                                WritingType.DIARY -> "Write today's thoughts, emotions, and memories..."
                                                else -> AppStrings.contentPlaceholder(currentLang)
                                            },
                                            color = currentBookTheme.textColor.copy(alpha = 0.35f),
                                            fontSize = pageAppearance.fontSizeSp.sp,
                                            lineHeight = (pageAppearance.fontSizeSp * pageAppearance.lineSpacingMultiplier).sp,
                                            fontFamily = resolvedFontFamily,
                                            textAlign = if (writingType == WritingType.POETRY) poetryAlignment else TextAlign.Start
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 400.dp)
                                .testTag("input_note_content")
                        )

                        // 5. Story Finish Chapter Action Card
                        if (hasChapters && activeChapter != null) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Surface(
                                onClick = { finishCurrentChapter() },
                                shape = RoundedCornerShape(12.dp),
                                color = currentBookTheme.accentColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, currentBookTheme.accentColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_finish_chapter")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = currentBookTheme.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Finish Chapter ${activeChapter.number} & Begin Next",
                                        color = currentBookTheme.accentColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
            }
        }
    }

    // 1. Comprehensive Writer Tools Sheet (Theme, Paper, Stickers, Chapters, AI, Atmosphere, Details, Export)
    if (showToolsSheet) {
        WriterToolsSheet(
            currentThemeId = pageThemeId,
            onSelectTheme = { chosenThemeId ->
                pageThemeId = chosenThemeId.key
                saveNote(themeToSave = chosenThemeId.key)
            },
            customAppearance = pageAppearance,
            onUpdateAppearance = { updatedAppearance ->
                pageAppearance = updatedAppearance
                saveNote(appearanceToSave = updatedAppearance)
            },
            onAddSticker = { newSticker ->
                stickers = stickers + newSticker
                selectedStickerId = newSticker.id
                saveNote(stickersToSave = stickers)
            },
            activeStickersCount = stickers.size,
            onClearAllStickers = {
                stickers = emptyList()
                selectedStickerId = null
                saveNote(stickersToSave = emptyList())
                Toast.makeText(context, "Cleared stickers from page", Toast.LENGTH_SHORT).show()
            },
            onTriggerAiExpand = {
                showAiSuggestionSheet = true
            },
            onOpenCosmicMuse = {
                showMuseSheet = true
            },
            audioEngine = audioEngine,
            isLocked = isLocked,
            onToggleLock = {
                if (isLocked) {
                    isLocked = false
                    saveNote(lockedToSave = false)
                    Toast.makeText(context, "Note unlocked", Toast.LENGTH_SHORT).show()
                } else {
                    showSecurityDialog = true
                }
            },
            currentMood = noteMood,
            onSelectMood = { newMood ->
                noteMood = newMood
                saveNote(moodToSave = newMood)
            },
            allLists = allLists,
            selectedListId = selectedListId,
            onSelectList = { newListId ->
                selectedListId = newListId
                saveNote(listToSave = newListId)
            },
            // Chapters
            hasChapters = hasChapters,
            chapters = chapters,
            currentChapterIndex = currentChapterIndex,
            onSelectChapter = { idx ->
                currentChapterIndex = idx
            },
            onAddChapter = {
                val nextNum = chapters.size + 1
                val newCh = BookChapter(
                    number = nextNum,
                    title = "Chapter $nextNum",
                    content = "",
                    isCompleted = false
                )
                chapters = chapters + newCh
                currentChapterIndex = chapters.lastIndex
                val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                noteContent = aggregated
                saveNote(contentToSave = aggregated, chaptersToSave = chapters)
            },
            onDeleteChapter = { delId ->
                if (chapters.size > 1) {
                    chapters = chapters.filterNot { it.id == delId }
                    currentChapterIndex = currentChapterIndex.coerceIn(0, chapters.lastIndex)
                    val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = chapters)
                }
            },
            onRenameChapter = { renameId, newTitle ->
                chapters = chapters.map { if (it.id == renameId) it.copy(title = newTitle) else it }
                val aggregated = chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                noteContent = aggregated
                saveNote(contentToSave = aggregated, chaptersToSave = chapters)
            },
            // Mode Adaptations
            writingType = writingType,
            writingMetadata = writingMetadata,
            onUpdateMetadata = { updatedMeta ->
                writingMetadata = updatedMeta
                saveNote(metadataToSave = updatedMeta)
            },
            // Reader & Export
            onOpenReader = {
                saveNote()
                if (currentNoteId > 0L) {
                    onNavigateToReader(currentNoteId)
                } else {
                    scope.launch {
                        val savedId = repository.insertOrUpdateNote(
                            NoteEntity(
                                title = noteTitle,
                                content = noteContent,
                                listId = selectedListId,
                                isLocked = isLocked,
                                mood = noteMood,
                                pageThemeId = pageThemeId,
                                stickersJson = BookSticker.serializeList(stickers),
                                pageAppearanceJson = pageAppearance.toJson(),
                                writingType = writingType.id,
                                hasChapters = hasChapters,
                                chaptersJson = BookChapter.serializeList(chapters),
                                writingMetadataJson = writingMetadata.toJson().toString()
                            )
                        )
                        currentNoteId = savedId
                        onNavigateToReader(savedId)
                    }
                }
            },
            onShareText = {
                ShareExportHelper.shareText(
                    context = context,
                    title = noteTitle,
                    text = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent
                )
            },
            onShareImage = {
                ShareExportHelper.shareAsImage(
                    context = context,
                    title = noteTitle,
                    subtitleOrChapter = if (hasChapters && activeChapter != null) "Chapter ${activeChapter.number}: ${activeChapter.title}" else "",
                    content = if (hasChapters && activeChapter != null) activeChapter.content else noteContent,
                    theme = currentBookTheme,
                    stickers = stickers,
                    writingType = writingType
                )
            },
            onExportPdf = {
                ShareExportHelper.exportAsPdf(
                    context = context,
                    title = noteTitle,
                    content = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent,
                    chapters = chapters,
                    writingType = writingType
                )
            },
            onExportMarkdown = {
                val markdown = repository.exportNoteAsMarkdown(
                    NoteEntity(
                        id = currentNoteId,
                        title = noteTitle,
                        content = if (hasChapters) chapters.joinToString("\n\n") { "## ${it.title}\n${it.content}" } else noteContent,
                        listId = selectedListId,
                        mood = noteMood,
                        pageThemeId = pageThemeId,
                        stickersJson = BookSticker.serializeList(stickers),
                        pageAppearanceJson = pageAppearance.toJson(),
                        writingType = writingType.id,
                        hasChapters = hasChapters,
                        chaptersJson = BookChapter.serializeList(chapters),
                        writingMetadataJson = writingMetadata.toJson().toString()
                    ),
                    currentList?.name ?: "Book"
                )
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Markdown Book Note", markdown))
                Toast.makeText(context, "Markdown copied to clipboard!", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showToolsSheet = false }
        )
    }

    // 2. Cosmic Muse Writing Suggestions Sheet (adapted to Writing Type!)
    if (showMuseSheet) {
        CosmicMuseSheet(
            assistant = writingAssistant,
            currentNoteTitle = noteTitle,
            currentNoteContent = currentContentToDisplay,
            onDismiss = { showMuseSheet = false },
            onInsertText = { text ->
                if (hasChapters && activeChapter != null) {
                    val newChText = activeChapter.content + text
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = newChText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    noteContent += text
                    saveNote(contentToSave = noteContent)
                }
            }
        )
    }

    // 3. Gemini AI Suggestion Generator Bottom Sheet (Finish or Expand Note)
    if (showAiSuggestionSheet) {
        AiNoteSuggestionBottomSheet(
            assistant = writingAssistant,
            currentNoteTitle = noteTitle,
            currentNoteContent = currentContentToDisplay,
            onAppendText = { textToAppend ->
                if (hasChapters && activeChapter != null) {
                    val updatedText = if (activeChapter.content.isBlank()) textToAppend else activeChapter.content.trimEnd() + "\n\n" + textToAppend
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = updatedText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    noteContent = if (noteContent.isBlank()) {
                        textToAppend
                    } else {
                        noteContent.trimEnd() + "\n\n" + textToAppend
                    }
                    saveNote(contentToSave = noteContent)
                }
            },
            onReplaceText = { newText ->
                if (hasChapters && activeChapter != null) {
                    val updated = chapters.mapIndexed { idx, ch ->
                        if (idx == currentChapterIndex) ch.copy(content = newText) else ch
                    }
                    chapters = updated
                    val aggregated = updated.joinToString("\n\n") { "## ${it.title}\n${it.content}" }
                    noteContent = aggregated
                    saveNote(contentToSave = aggregated, chaptersToSave = updated)
                } else {
                    noteContent = newText
                    saveNote(contentToSave = noteContent)
                }
            },
            onDismiss = { showAiSuggestionSheet = false }
        )
    }

    // 4. Security Lock Dialog
    if (showSecurityDialog) {
        SecurityVaultDialog(
            securityManager = securityManager,
            isSettingNewPin = false,
            onDismiss = { showSecurityDialog = false },
            onSuccess = {
                isLocked = true
                saveNote(lockedToSave = true)
                showSecurityDialog = false
                Toast.makeText(context, "Note secured in private vault", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 5. Add Conversation Speaker Dialog
    if (showAddSpeakerDialog) {
        AlertDialog(
            onDismissRequest = { showAddSpeakerDialog = false },
            title = { Text("Add Speaker", color = appTheme.textPrimaryColor) },
            text = {
                OutlinedTextField(
                    value = newSpeakerInput,
                    onValueChange = { newSpeakerInput = it },
                    label = { Text("Speaker Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newSpeakerInput.isNotBlank()) {
                        val trimmed = newSpeakerInput.trim()
                        if (!writingMetadata.conversationSpeakers.contains(trimmed)) {
                            val updatedMeta = writingMetadata.copy(conversationSpeakers = writingMetadata.conversationSpeakers + trimmed)
                            writingMetadata = updatedMeta
                            saveNote(metadataToSave = updatedMeta)
                        }
                    }
                    newSpeakerInput = ""
                    showAddSpeakerDialog = false
                }) {
                    Text("Add", color = appTheme.primaryColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSpeakerDialog = false }) {
                    Text("Cancel", color = appTheme.textMutedColor)
                }
            }
        )
    }
}
