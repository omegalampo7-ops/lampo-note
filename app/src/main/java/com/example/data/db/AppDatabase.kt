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
import com.example.data.model.TagEntity
import com.example.data.model.FocusSessionEntity
import com.example.data.model.AppSettingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NoteEntity::class,
        NoteListEntity::class,
        HighlightEntity::class,
        TagEntity::class,
        FocusSessionEntity::class,
        AppSettingEntity::class
    ],
    version = 6,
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

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN tagsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS tags (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        colorHex TEXT NOT NULL DEFAULT '#00F2FE',
                        iconName TEXT NOT NULL DEFAULT 'Tag',
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS focus_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        noteId INTEGER NOT NULL DEFAULT 0,
                        noteTitle TEXT NOT NULL DEFAULT '',
                        durationMinutes INTEGER NOT NULL DEFAULT 25,
                        mode TEXT NOT NULL DEFAULT 'WORK',
                        soundscapeTrack TEXT NOT NULL DEFAULT '',
                        wordsWritten INTEGER NOT NULL DEFAULT 0,
                        completedAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS app_settings (
                        `key` TEXT PRIMARY KEY NOT NULL,
                        `value` TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "space_ocean_notes.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .fallbackToDestructiveMigrationOnDowngrade()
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
            // Demo lists, tags and notes follow the device language, so an
            // Arabic-first install never shows English sample content.
            val isAr = java.util.Locale.getDefault().language == "ar"
            val storiesListId = dao.insertList(
                NoteListEntity(
                    id = 1L,
                    name = if (isAr) "قائمة القصص" else "Stories List",
                    iconName = "AutoStories",
                    colorHex = "#9D4EDD"
                )
            )
            val workListId = dao.insertList(
                NoteListEntity(
                    id = 2L,
                    name = if (isAr) "قائمة العمل" else "Work List",
                    iconName = "Work",
                    colorHex = "#4CC9F0"
                )
            )
            val ideasListId = dao.insertList(
                NoteListEntity(
                    id = 3L,
                    name = if (isAr) "قائمة الأفكار" else "Ideas List",
                    iconName = "Lightbulb",
                    colorHex = "#FFD166"
                )
            )
            val oceanListId = dao.insertList(
                NoteListEntity(
                    id = 4L,
                    name = if (isAr) "خواطر المحيط" else "Ocean Musings",
                    iconName = "Waves",
                    colorHex = "#00F2FE"
                )
            )

            // Seed initial categorization tags
            dao.insertTag(TagEntity(name = if (isAr) "إلهام" else "Inspiration", colorHex = "#9D4EDD", iconName = "AutoAwesome"))
            dao.insertTag(TagEntity(name = if (isAr) "مسودة" else "Draft", colorHex = "#FFD166", iconName = "Edit"))
            dao.insertTag(TagEntity(name = if (isAr) "المحيط العميق" else "Deep Ocean", colorHex = "#00F2FE", iconName = "Waves"))
            dao.insertTag(TagEntity(name = if (isAr) "كوني" else "Cosmic", colorHex = "#FF5E7E", iconName = "Star"))
            dao.insertTag(TagEntity(name = if (isAr) "أولوية" else "Priority", colorHex = "#4CC9F0", iconName = "Bookmark"))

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
                    mood = "Deep Calm",
                    tagsJson = if (isAr) """["المحيط العميق","كوني","إلهام"]""" else """["Deep Ocean","Cosmic","Inspiration"]"""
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
                    mood = "Inspired",
                    tagsJson = if (isAr) """["إلهام"]""" else """["Inspiration","Ideas"]"""
                )
            )

            dao.insertNote(
                NoteEntity(
                    title = "Companion Demo",
                    content = if (isAr) "المصباح على المكتب يومض حين يأتي المد. أحتفظ بقائمة أشياء أريد إنهاءها قبل الشتاء، والمصباح أولها." else "The lamp on the desk flickers when the tide comes in. I keep a list of things I want to finish before winter, and the lamp is the first of them.",
                    listId = ideasListId,
                    mood = "Focused",
                    tagsJson = """["Ideas"]"""
                )
            )

            dao.insertNote(
                NoteEntity(
                    title = "Video Demo",
                    content = if (isAr) "رجل يمشي ٣ خطوات ثم يقفز مرتين" else "The robot waves, then dances 3 times",
                    listId = ideasListId,
                    mood = "Inspired",
                    tagsJson = """["Video"]""",
                    stickersJson = """[{"id":"seed-teddy-1","stickerId":"cute_teddy","category":"Cute","xPercent":0.5,"yPercent":0.62,"scale":1.2,"rotation":0.0,"zIndex":0,"hasWhiteOutline":true,"outlineThickness":2.5,"hasShadow":true,"opacity":1.0}]"""
                )
            )
        }
    }
}
