package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.HighlightEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE listId = :listId ORDER BY updatedAt DESC")
    fun getNotesByList(listId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeNoteById(id: Long): Flow<NoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // Lists
    @Query("SELECT * FROM note_lists ORDER BY createdAt ASC")
    fun getAllLists(): Flow<List<NoteListEntity>>

    @Query("SELECT * FROM note_lists WHERE id = :id LIMIT 1")
    suspend fun getListById(id: Long): NoteListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: NoteListEntity): Long

    @Update
    suspend fun updateList(list: NoteListEntity)

    @Delete
    suspend fun deleteList(list: NoteListEntity)

    // Highlights & Annotations
    @Query("SELECT * FROM highlights WHERE noteId = :noteId ORDER BY createdAt DESC")
    fun getHighlightsForNote(noteId: Long): Flow<List<HighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity): Long

    @Delete
    suspend fun deleteHighlight(highlight: HighlightEntity)

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: Long)

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun getNoteCount(): Int

    @Query("SELECT COUNT(*) FROM note_lists")
    suspend fun getListCount(): Int

    @Query("SELECT * FROM notes")
    suspend fun getAllNotesSync(): List<NoteEntity>

    @Query("SELECT * FROM note_lists")
    suspend fun getAllListsSync(): List<NoteListEntity>

    @Query("SELECT * FROM highlights")
    suspend fun getAllHighlightsSync(): List<HighlightEntity>
}
