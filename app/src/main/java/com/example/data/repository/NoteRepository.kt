package com.example.data.repository

import com.example.data.db.NoteDao
import com.example.data.model.HighlightEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteListEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    val allLists: Flow<List<NoteListEntity>> = noteDao.getAllLists()

    fun getNotesByList(listId: Long): Flow<List<NoteEntity>> = noteDao.getNotesByList(listId)

    fun observeNoteById(id: Long): Flow<NoteEntity?> = noteDao.observeNoteById(id)

    suspend fun getNoteById(id: Long): NoteEntity? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)
    }

    suspend fun insertOrUpdateNote(note: NoteEntity): Long = withContext(Dispatchers.IO) {
        if (note.id == 0L) {
            noteDao.insertNote(note)
        } else {
            noteDao.updateNote(note)
            note.id
        }
    }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteNoteById(noteId)
    }

    suspend fun insertOrUpdateList(list: NoteListEntity): Long = withContext(Dispatchers.IO) {
        if (list.id == 0L) {
            noteDao.insertList(list)
        } else {
            noteDao.updateList(list)
            list.id
        }
    }

    suspend fun deleteList(list: NoteListEntity) = withContext(Dispatchers.IO) {
        noteDao.deleteList(list)
    }

    fun getHighlightsForNote(noteId: Long): Flow<List<HighlightEntity>> =
        noteDao.getHighlightsForNote(noteId)

    suspend fun addHighlight(highlight: HighlightEntity): Long = withContext(Dispatchers.IO) {
        noteDao.insertHighlight(highlight)
    }

    suspend fun deleteHighlight(id: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteHighlightById(id)
    }

    suspend fun createWriting(
        type: com.example.data.model.WritingType,
        hasChapters: Boolean = false,
        title: String = "",
        initialListId: Long = 1L
    ): Long = withContext(Dispatchers.IO) {
        val initialChaptersJson = if (hasChapters) {
            com.example.data.model.BookChapter.serializeList(
                com.example.data.model.BookChapter.createInitialChapter()
            )
        } else {
            "[]"
        }
        val initialMetadata = com.example.data.model.WritingMetadata().toJson().toString()
        val defaultTitle = when {
            title.isNotBlank() -> title
            type == com.example.data.model.WritingType.STORY && hasChapters -> "Untitled Book"
            else -> "Untitled ${type.displayName}"
        }

        val note = NoteEntity(
            title = defaultTitle,
            content = "",
            listId = initialListId,
            pageThemeId = type.defaultPageThemeId,
            writingType = type.id,
            hasChapters = hasChapters,
            chaptersJson = initialChaptersJson,
            writingMetadataJson = initialMetadata
        )
        noteDao.insertNote(note)
    }

    // Export helpers
    fun exportNoteAsMarkdown(note: NoteEntity, listName: String = "General"): String {
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(note.updatedAt))
        return buildString {
            appendLine("# ${if (note.title.isBlank()) "Untitled Note" else note.title}")
            appendLine()
            appendLine("*List: $listName | Mood: ${note.mood} | Last updated: $dateStr*")
            appendLine()
            appendLine("---")
            appendLine()
            appendLine(note.content)
        }
    }

    suspend fun exportAllAsBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val notes = noteDao.getAllNotesSync()
        val lists = noteDao.getAllListsSync()
        val highlights = noteDao.getAllHighlightsSync()

        val listsArray = JSONArray()
        for (l in lists) {
            val obj = JSONObject()
            obj.put("id", l.id)
            obj.put("name", l.name)
            obj.put("iconName", l.iconName)
            obj.put("colorHex", l.colorHex)
            listsArray.put(obj)
        }
        root.put("lists", listsArray)

        val notesArray = JSONArray()
        for (n in notes) {
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("title", n.title)
            obj.put("content", n.content)
            obj.put("listId", n.listId)
            obj.put("isLocked", n.isLocked)
            obj.put("createdAt", n.createdAt)
            obj.put("updatedAt", n.updatedAt)
            obj.put("readingProgress", n.readingProgress.toDouble())
            obj.put("mood", n.mood)
            obj.put("pageThemeId", n.pageThemeId)
            obj.put("stickersJson", n.stickersJson)
            obj.put("pageAppearanceJson", n.pageAppearanceJson)
            notesArray.put(obj)
        }
        root.put("notes", notesArray)

        val highlightsArray = JSONArray()
        for (h in highlights) {
            val obj = JSONObject()
            obj.put("id", h.id)
            obj.put("noteId", h.noteId)
            obj.put("textSnippet", h.textSnippet)
            obj.put("annotationText", h.annotationText)
            obj.put("colorHex", h.colorHex)
            obj.put("startIndex", h.startIndex)
            obj.put("endIndex", h.endIndex)
            highlightsArray.put(obj)
        }
        root.put("highlights", highlightsArray)

        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)
            val listsArray = root.optJSONArray("lists")
            if (listsArray != null) {
                for (i in 0 until listsArray.length()) {
                    val obj = listsArray.getJSONObject(i)
                    noteDao.insertList(
                        NoteListEntity(
                            id = obj.optLong("id", 0L),
                            name = obj.getString("name"),
                            iconName = obj.optString("iconName", "Star"),
                            colorHex = obj.optString("colorHex", "#00F2FE")
                        )
                    )
                }
            }

            val notesArray = root.optJSONArray("notes")
            if (notesArray != null) {
                for (i in 0 until notesArray.length()) {
                    val obj = notesArray.getJSONObject(i)
                    noteDao.insertNote(
                        NoteEntity(
                            id = obj.optLong("id", 0L),
                            title = obj.optString("title", ""),
                            content = obj.optString("content", ""),
                            listId = obj.optLong("listId", 1L),
                            isLocked = obj.optBoolean("isLocked", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                            readingProgress = obj.optDouble("readingProgress", 0.0).toFloat(),
                            mood = obj.optString("mood", "Deep Calm"),
                            pageThemeId = obj.optString("pageThemeId", "classic"),
                            stickersJson = obj.optString("stickersJson", "[]"),
                            pageAppearanceJson = obj.optString("pageAppearanceJson", "{}")
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
