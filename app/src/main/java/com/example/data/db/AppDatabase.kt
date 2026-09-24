package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.HighlightEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteListEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [NoteEntity::class, NoteListEntity::class, HighlightEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN pageThemeId TEXT NOT NULL DEFAULT 'classic'")
                db.execSQL("ALTER TABLE notes ADD COLUMN stickersJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE notes ADD COLUMN pageAppearanceJson TEXT NOT NULL DEFAULT '{}'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN writingType TEXT NOT NULL DEFAULT 'NOTE'")
                db.execSQL("ALTER TABLE notes ADD COLUMN hasChapters INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN chaptersJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE notes ADD COLUMN writingMetadataJson TEXT NOT NULL DEFAULT '{}'")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "space_ocean_notes.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = getInstance(context).noteDao()
                            seedInitialData(dao)
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedInitialData(dao: NoteDao) {
            val storiesListId = dao.insertList(
                NoteListEntity(
                    id = 1L,
                    name = "Stories List",
                    iconName = "AutoStories",
                    colorHex = "#9D4EDD"
                )
            )
            val workListId = dao.insertList(
                NoteListEntity(
                    id = 2L,
                    name = "Work List",
                    iconName = "Work",
                    colorHex = "#4CC9F0"
                )
            )
            val ideasListId = dao.insertList(
                NoteListEntity(
                    id = 3L,
                    name = "Ideas List",
                    iconName = "Lightbulb",
                    colorHex = "#FFD166"
                )
            )
            val oceanListId = dao.insertList(
                NoteListEntity(
                    id = 4L,
                    name = "Ocean Musings",
                    iconName = "Waves",
                    colorHex = "#00F2FE"
                )
            )

            // Initial soothing note
            dao.insertNote(
                NoteEntity(
                    title = "The Deep Ocean of Stars",
                    content = """
                        Look up at the midnight celestial expanse and gaze down into the abyssal ocean trenches. They are twins: infinite, silent, and glowing with bioluminescent wonder.
                        
                        Here in this space notebook, time slows down. The weight of the hurried world dissolves into calming waves and starlight drones. 
                        
                        Whenever you need clarity, pause and listen to the ambient lo-fi tracks. Let the cosmic muse suggest your next line, or simply journal whatever whispers from the deep.
                        
                        "The cosmos is within us. We are made of star-stuff. We are a way for the cosmos to know itself." — Carl Sagan
                    """.trimIndent(),
                    listId = storiesListId,
                    mood = "Deep Calm"
                )
            )

            dao.insertNote(
                NoteEntity(
                    title = "Cosmic Vision & Ideas",
                    content = """
                        1. A journal that breathes with the user through gentle starlight animations.
                        2. Binaural theta waves paired with resonant ocean tides to induce calm focus.
                        3. A reader mode that paces words gently, letting the soul absorb each paragraph.
                        4. Secure private locks for dreams and midnight reflections.
                    """.trimIndent(),
                    listId = ideasListId,
                    mood = "Inspired"
                )
            )
        }
    }
}
