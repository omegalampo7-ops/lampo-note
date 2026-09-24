package com.example.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val flag: String, val isRtl: Boolean) {
    ENGLISH("en", "English", "English", "🇺🇸", false),
    ARABIC("ar", "Arabic", "العربية", "🇸🇦", true),
    SPANISH("es", "Spanish", "Español", "🇪🇸", false),
    FRENCH("fr", "French", "Français", "🇫🇷", false),
    GERMAN("de", "German", "Deutsch", "🇩🇪", false),
    JAPANESE("ja", "Japanese", "日本語", "🇯🇵", false)
}

object LocaleManager {
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private const val PREFS_NAME = "space_ocean_locale_prefs"
    private const val KEY_LANG = "preferred_language"

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_LANG, null)
        if (code != null) {
            val found = AppLanguage.values().firstOrNull { it.code == code }
            if (found != null) {
                _currentLanguage.value = found
            }
        }
    }

    fun setLanguage(language: AppLanguage, context: Context? = null) {
        _currentLanguage.value = language
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(KEY_LANG, language.code)
            ?.apply()
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

object AppStrings {

    fun appName(lang: AppLanguage) = "LAMPO Note"
    fun appSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "دفتر ملاحظات كوني وموسيقى الفضاء" else "Cosmic Space Notebook & Ambient Music"
    fun searchPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "ابحث في مذكراتك الفضائية..." else "Search your cosmic entries..."
    fun allNotes(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الكل" else "All"
    fun newList(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "قائمة جديدة" else "New List"
    fun noNotesYet(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لا توجد ملاحظات في هذا السديم بعد" else "No notes in this nebula yet"
    fun noNotesHint(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اضغط على زر + لكتابة أول أفكارك الفضائية" else "Tap + below to capture your first cosmic thoughts"

    // Settings
    fun settingsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الإعدادات والتخصيص" else "Preferences & Styling"
    fun languageSection(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لغة التطبيق الأساسية" else "App Language Selection"
    fun languageSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختر اللغة التي تريد بدء واستخدام التطبيق بها" else "Pick which language you want to write and interact with"
    fun highContrast(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "التباين العالي الليلي" else "High Contrast Night Mode"
    fun highContrastDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "زيادة الوضوح والراحة للعين مع خلفية مظلمة" else "Maximizes legibility with pure dark background"
    fun lowPower(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "وضع الأداء العالي للأجهزة" else "Older Device Performance Mode"
    fun lowPowerDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تقليل الرسوميات للأجهزة ذات الموارد المحدودة" else "Reduces canvas particles & background work for low-end hardware"
    fun vaultPin(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "رمز قفل الخزنة السري" else "Change Vault Security PIN"
    fun vaultPinDefault(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الرمز الافتراضي هو 1234" else "Default PIN is 1234"
    fun close(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إغلاق" else "Close"

    // Themes & Animations
    fun themesAndAnimationsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تخصيص السِمات والتحريك" else "Themes & Dynamic Animations"
    fun themesAndAnimationsDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختر ألوان التطبيق الكونية وأسلوب تحريك الخلفية الهادئة" else "Pick your favorite cosmic color theme and ambient background animation"
    fun themesTab(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الألوان والسِمات" else "Color Themes"
    fun animationsTab(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حركة الخلفية" else "Background Motion"

    // Card menu
    fun openInReader(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "فتح في وضع القراءة الهادئة" else "Open in Ambient Reader"
    fun lockNote(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "قفل برمز الأمان" else "Lock with PIN"
    fun unlockNote(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إلغاء قفل الملاحظة" else "Unlock Note"
    fun moveToList(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "نقل إلى قائمة أخرى" else "Move to another List"
    fun copyMarkdown(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "نسخ بتنسيق Markdown" else "Copy Markdown"
    fun deleteNote(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "حذف الملاحظة" else "Delete Note"
    fun lockedWithPin(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "•••••••• •••••••• (مقفلة برمز أمان)" else "•••••••• •••••••• (Locked with biometric security)"

    // Editor
    fun titlePlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "عنوان الملاحظة الفضائية..." else "Title your cosmic note..."
    fun contentPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اكتب أفكارك بحرية، تأملاتك، أو قصصك في هدوء تام..." else "Write freely into the calm deep abyss. Stories, reflections, ideas..."
    fun words(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC) "$count كلمة" else "$count words"
    fun inspireButton(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إلهام الأفكار والكلمات" else "Cosmic Muse & Words"
    fun readerMode(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "وضع القراءة" else "Reader Mode"
    fun moodLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الحالة الشعورية:" else "Vibe / Mood:"
    fun assignList(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعيين القائمة" else "Assign List"

    // Cosmic Muse
    fun museTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مُلهِم الأفكار وبنك الكلمات الفضائية" else "Cosmic Muse & Vocabulary Vault"
    fun museSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "كلمات كثيرة ملهمة، بدايات قصص ومقترحات متتالية" else "Abundant inspiring vocabulary, story starters & continuous ideas"
    fun inspiringWordsTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "كلمات ملهمة للكتابة (اضغط لإضافتها):" else "Inspiring Words & Celestial Vocabulary (tap to add):"
    fun useStarterSentence(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة جملة البداية للملاحظة" else "Use Starter Sentence"
    fun inspireFromWriting(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "توليد فقرة ملهمة غنية بالكلمات" else "Generate Rich Long Continuation"
    fun inspireNextLine(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اقتراح فقرة مليئة بالكلمات" else "Suggest Abundant Paragraph"
    fun appendToNote(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إضافة إلى الملاحظة (+ اقتراح آخر)" else "Append to Note & Next"
    fun nextSuggestion(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اقتراح فكرة أخرى" else "Suggest Another"
    fun appendedSuccess(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تمت الإضافة إلى الملاحظة بنجاح!" else "Appended to note!"

    // Gemini AI Suggestion Sheet
    fun aiSheetTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مساعد جمناي الذكي للنصوص" else "Gemini AI Text Assistant"
    fun aiSheetSubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إنهاء أو توسيع وإثراء محتوى ملاحظتك الحالية" else "Finish or expand upon your current note content"
    fun aiActionFinish(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إنهاء الملاحظة" else "Finish Note"
    fun aiActionExpand(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "توسيع وتفصيل" else "Expand Content"
    fun aiActionIdeas(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "أفكار مقبلة" else "Creative Ideas"
    fun aiActionCustom(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تعليمات مخصصة" else "Custom Prompt"
    fun aiToneLabel(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "أسلوب الصياغة والنبرة:" else "Writing Tone & Style:"
    fun aiGenerateBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "توليد الاقتراح بواسطة جمناي" else "Generate with Gemini AI"
    fun aiGenerating(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "جمناي يقوم بصياغة الاقتراح..." else "Gemini AI is crafting suggestions..."
    fun aiAppendBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "إلحاق بالملاحظة" else "Append to Note"
    fun aiReplaceBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "استبدال المحتوى" else "Replace Note"
    fun aiCopyBtn(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "نسخ النص" else "Copy Text"
    fun aiCopiedToast(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تم نسخ الاقتراح بنجاح" else "Suggestion copied to clipboard"
    fun aiCustomPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اكتب طلبك الخاص هنا (مثال: أضف خاتمة شعرية عن النجوم)..." else "Enter specific instruction (e.g., Elaborate on the silence of deep space)..."

    // Music Player Bar
    fun playingNow(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يعمل الآن • اضغط لاستعراض القوائم والموسيقى" else "Playing now • Tap to explore music lists"
    fun tapToPlay(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اضغط لاختيار واستعراض قوائم الموسيقى" else "Tap to choose & play music lists"
    fun ambientSoundscapes(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مكتبة الموسيقى الفضائية والهادئة" else "Cosmic & Ambient Music Library"
    fun ambientDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "قوائم منسقة: الفضاء، المحيط، لو فاي، التأمل والطبيعة" else "Organized playlists: Space & Cosmos, Deep Ocean, Lo-Fi, Focus & Nature"
    fun speakerBoost(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "مضخم صوت السماعة (+6dB)" else "Loud Speaker Boost (+6dB)"
    fun speakerBoostDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "يرفع الصوت ويجعله مسموعاً بوضوح على الهاتف" else "Boosts presence & warmth for quiet phone speakers"
    fun chooseLanguage(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لغة التطبيق" else "App Language"
    fun languagePickerTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختر لغة البدء والاستخدام" else "Select App Language"
    fun languagePickerDesc(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "اختر لغتك المفضلة من القائمة، وسيتغير التطبيق فوراً" else "Choose your preferred language from the list below"
    fun emptyTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "محيط هادئ من السكينة" else "A Peaceful Ocean of Quiet"
    fun emptySubtitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "لا توجد مذكرات في هذه القائمة. اضغط على '+' للبدء بالكتابة مع الموسيقى الهادئة." else "No entries found in this list. Tap the '+' button to begin writing with soothing background music."
    fun volumePercent(lang: AppLanguage, pct: Int) = if (lang == AppLanguage.ARABIC) "مستوى الصوت: $pct%" else "Ambience Volume: $pct%"
    fun spaceMusicCategory(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "موسيقى الفضاء والكون" else "Space & Cosmos Music"
    fun trackCount(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC) "$count مقطوعات" else "$count tracks"
    fun notesTab(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "الملاحظات والقوائم" else "Notes & Lists"
    fun musicPlaylistsTab(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "قوائم الموسيقى" else "Music Playlists"
    fun playListTitle(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تشغيل القائمة كاملة" else "Play Entire List"
    fun tracksInList(lang: AppLanguage, count: Int) = if (lang == AppLanguage.ARABIC) "$count مقطوعة موسيقية جاهزة" else "$count cosmic tracks ready"
    fun quickPlay(lang: AppLanguage) = if (lang == AppLanguage.ARABIC) "تشغيل سريع" else "Quick Play"
}

@Composable
fun ProvideAppLanguage(content: @Composable () -> Unit) {
    val currentLang by LocaleManager.currentLanguage.collectAsState()
    val layoutDir = if (currentLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides currentLang,
        LocalLayoutDirection provides layoutDir
    ) {
        content()
    }
}
