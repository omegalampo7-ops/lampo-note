package com.example.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.monetization.findActivity
import com.example.ui.i18n.AppStringsAr
import com.example.ui.i18n.AppStringsDe
import com.example.ui.i18n.AppStringsDefinition
import com.example.ui.i18n.AppStringsEn
import com.example.ui.i18n.AppStringsEs
import com.example.ui.i18n.AppStringsFr
import com.example.ui.i18n.AppStringsJa
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val flag: String, val isRtl: Boolean) {
    ENGLISH("en", "English", "English", "🇺🇸", false),
    ARABIC("ar", "Arabic", "العربية", "🇸🇦", true),
    JAPANESE("ja", "Japanese", "日本語", "🇯🇵", false),
    GERMAN("de", "German", "Deutsch", "🇩🇪", false),
    SPANISH("es", "Spanish", "Español", "🇪🇸", false),
    FRENCH("fr", "French", "Français", "🇫🇷", false);

    fun toJavaLocale(): Locale = when (this) {
        ENGLISH -> Locale.ENGLISH
        JAPANESE -> Locale.JAPANESE
        GERMAN -> Locale.GERMAN
        FRENCH -> Locale.FRENCH
        else -> Locale.forLanguageTag(code)
    }
}

fun AppLanguage.strings(): AppStringsDefinition = when (this) {
    AppLanguage.ENGLISH -> AppStringsEn
    AppLanguage.ARABIC -> AppStringsAr
    AppLanguage.JAPANESE -> AppStringsJa
    AppLanguage.GERMAN -> AppStringsDe
    AppLanguage.SPANISH -> AppStringsEs
    AppLanguage.FRENCH -> AppStringsFr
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
                applyLocale(context, found)
            }
        }
    }

    fun setLanguage(language: AppLanguage, context: Context? = null) {
        _currentLanguage.value = language
        if (context != null) {
            applyLocale(context, language)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANG, language.code)
                .apply()
        }
    }

    fun applyLocale(context: Context, language: AppLanguage) {
        try {
            val locale = language.toJavaLocale()
            Locale.setDefault(locale)
            val res = context.resources
            val config = android.content.res.Configuration(res.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            @Suppress("DEPRECATION")
            res.updateConfiguration(config, res.displayMetrics)
        } catch (_: Exception) {}
    }

    /**
     * Locale-aware number formatter
     */
    fun formatNumber(number: Number, language: AppLanguage = _currentLanguage.value): String {
        return NumberFormat.getInstance(language.toJavaLocale()).format(number)
    }

    /**
     * Locale-aware date formatter
     */
    fun formatDate(date: Date, language: AppLanguage = _currentLanguage.value): String {
        return DateFormat.getDateInstance(DateFormat.MEDIUM, language.toJavaLocale()).format(date)
    }

    /**
     * Locale-aware date and time formatter
     */
    fun formatDateTime(date: Date, language: AppLanguage = _currentLanguage.value): String {
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, language.toJavaLocale()).format(date)
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

object AppStrings {
    fun appName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appName()
    fun appSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appSubtitle()
    fun searchPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().searchPlaceholder()
    fun allNotes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().allNotes()
    fun newList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().newList()
    fun noNotesYet(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noNotesYet()
    fun noNotesHint(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().noNotesHint()

    // Settings
    fun settingsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsTitle()
    fun languageSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languageSection()
    fun languageSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languageSubtitle()
    fun highContrast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().highContrast()
    fun highContrastDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().highContrastDesc()
    fun lowPower(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lowPower()
    fun lowPowerDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lowPowerDesc()
    fun vaultPin(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().vaultPin()
    fun vaultPinDefault(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().vaultPinDefault()
    fun close(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().close()

    // Themes & Animations
    fun themesAndAnimationsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesAndAnimationsTitle()
    fun themesAndAnimationsDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesAndAnimationsDesc()
    fun themesTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().themesTab()
    fun animationsTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().animationsTab()

    // Card menu & Actions
    fun openInReader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().openInReader()
    fun lockNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lockNote()
    fun unlockNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().unlockNote()
    fun moveToList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moveToList()
    fun copyMarkdown(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().copyMarkdown()
    fun deleteNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().deleteNote()
    fun lockedWithPin(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lockedWithPin()

    // Editor
    fun titlePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().titlePlaceholder()
    fun contentPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().contentPlaceholder()
    fun words(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().words(count)
    fun inspireButton(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireButton()
    fun readerMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().readerMode()
    fun moodLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().moodLabel()
    fun assignList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().assignList()

    // Cosmic Muse
    fun museTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().museTitle()
    fun museSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().museSubtitle()
    fun inspiringWordsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspiringWordsTitle()
    fun useStarterSentence(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().useStarterSentence()
    fun inspireFromWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireFromWriting()
    fun inspireNextLine(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inspireNextLine()
    fun appendToNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appendToNote()
    fun nextSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().nextSuggestion()
    fun appendedSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().appendedSuccess()

    // Gemini AI Suggestion Sheet
    fun aiSheetTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSheetTitle()
    fun aiSheetSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiSheetSubtitle()
    fun aiActionFinish(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionFinish()
    fun aiActionExpand(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionExpand()
    fun aiActionIdeas(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionIdeas()
    fun aiActionCustom(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiActionCustom()
    fun aiToneLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiToneLabel()
    fun aiGenerateBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiGenerateBtn()
    fun aiGenerating(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiGenerating()
    fun aiAppendBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAppendBtn()
    fun aiReplaceBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiReplaceBtn()
    fun aiCopyBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCopyBtn()
    fun aiCopiedToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCopiedToast()
    fun aiCustomPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCustomPlaceholder()

    // Music Player Bar
    fun playingNow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playingNow()
    fun tapToPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().tapToPlay()
    fun ambientSoundscapes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSoundscapes()
    fun ambientDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientDesc()
    fun speakerBoost(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().speakerBoost()
    fun speakerBoostDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().speakerBoostDesc()
    fun chooseLanguage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chooseLanguage()
    fun languagePickerTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languagePickerTitle()
    fun languagePickerDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().languagePickerDesc()
    fun emptyTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().emptyTitle()
    fun emptySubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().emptySubtitle()
    fun volumePercent(lang: AppLanguage = LocaleManager.currentLanguage.value, pct: Int) = lang.strings().volumePercent(pct)
    fun spaceMusicCategory(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().spaceMusicCategory()
    fun trackCount(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().trackCount(count)
    fun notesTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().notesTab()
    fun musicPlaylistsTab(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicPlaylistsTab()
    fun playListTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playListTitle()
    fun tracksInList(lang: AppLanguage = LocaleManager.currentLanguage.value, count: Int) = lang.strings().tracksInList(count)
    fun quickPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().quickPlay()

    // Monetization & Access
    fun monetizationTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationTitle()
    fun monetizationSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationSubtitle()
    fun adFreeStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adFreeStatus()
    fun permanentAdFreeActive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().permanentAdFreeActive()
    fun adFreeActiveUntil(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String) = lang.strings().adFreeActiveUntil(time)
    fun standardFreeMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().standardFreeMode()
    fun aiAccessStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessStatus()
    fun aiAccessActiveUntil(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String, remaining: Int, limit: Int) = lang.strings().aiAccessActiveUntil(time, remaining, limit)
    fun aiAccessInactive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessInactive()
    fun removeAdsHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().removeAdsHeader()
    fun watchOneAd24h(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchOneAd24h()
    fun watchOneAdDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchOneAdDesc()
    fun watchAdBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().watchAdBtn()
    fun buyPermanentHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().buyPermanentHeader()
    fun buyPermanentDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().buyPermanentDesc()
    fun buyPermanentBtn(lang: AppLanguage = LocaleManager.currentLanguage.value, price: String) = lang.strings().buyPermanentBtn(price)
    fun aiAccessHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiAccessHeader()
    fun aiAccessExplanation(lang: AppLanguage = LocaleManager.currentLanguage.value, limit: Int) = lang.strings().aiAccessExplanation(limit)
    fun hubTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().hubTitle()
    fun activePassesHeader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().activePassesHeader()
    fun standardFree(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().standardFree()
    fun timeLeft(lang: AppLanguage = LocaleManager.currentLanguage.value, time: String) = lang.strings().timeLeft(time)
    fun aiCoWriter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiCoWriter()
    fun inactive(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().inactive()
    fun aiLeftToday(lang: AppLanguage = LocaleManager.currentLanguage.value, remaining: Int, limit: Int) = lang.strings().aiLeftToday(remaining, limit)
    fun adNoContext(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNoContext()
    fun adDismissedEarly(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adDismissedEarly()
    fun rewardedFailed(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().rewardedFailed()
    fun playVersionOnly(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playVersionOnly()
    fun bannersDisabledForever(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().bannersDisabledForever()
    fun adStep(lang: AppLanguage = LocaleManager.currentLanguage.value, index: Int, done: Boolean) = lang.strings().adStep(index, done)
    fun aiDailyLimitInfo(lang: AppLanguage = LocaleManager.currentLanguage.value, limit: Int) = lang.strings().aiDailyLimitInfo(limit)
    fun loadingRewarded(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().loadingRewarded()
    fun adNotFinished(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adNotFinished()
    fun ruledLines(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ruledLines()
    fun pageBorder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pageBorder()
    fun showPageNumber(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().showPageNumber()
    fun cosmicInspiration(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cosmicInspiration()
    fun translationTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translationTitle()
    fun writerToolsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writerToolsTitle()
    fun closeToolsCd(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().closeToolsCd()
    fun offlineTranslatorTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineTranslatorTitle()
    fun offlineTranslatorSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().offlineTranslatorSubtitle()
    fun aiAdProgress(lang: AppLanguage = LocaleManager.currentLanguage.value, completed: Int, required: Int) = lang.strings().aiAdProgress(completed, required)
    fun watchAiAdBtn(lang: AppLanguage = LocaleManager.currentLanguage.value, step: Int, total: Int) = lang.strings().watchAiAdBtn(step, total)
    fun aiUnlockedToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().aiUnlockedToast()
    fun adsDisabledToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adsDisabledToast()
    fun adUnavailableToast(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().adUnavailableToast()
    fun dailyAiLimitReached(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().dailyAiLimitReached()
    fun unlockAiFor24h(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().unlockAiFor24h()
    fun maybeLater(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().maybeLater()

    // Common Buttons & Dialog Actions
    fun save(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().save()
    fun cancel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cancel()
    fun done(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().done()
    fun edit(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().edit()
    fun back(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().back()
    fun delete(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().delete()
    fun share(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().share()
    fun copied(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().copied()
    fun confirm(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().confirm()
    fun retry(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().retry()
    fun ok(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ok()
    fun remove(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().remove()

    // List Creation Dialog
    fun createListTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().createListTitle()
    fun listNamePlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().listNamePlaceholder()
    fun chooseIcon(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().chooseIcon()

    // Backup & Export Dialog
    fun backupTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupTitle()
    fun backupSubtitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupSubtitle()
    fun exportAllJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().exportAllJson()
    fun importJsonPlaceholder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().importJsonPlaceholder()
    fun restoreBackupBtn(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().restoreBackupBtn()
    fun backupExportSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupExportSuccess()
    fun backupRestoreSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().backupRestoreSuccess()

    // Writer Tools
    fun fontSizeLabel(lang: AppLanguage = LocaleManager.currentLanguage.value, sp: Int) = lang.strings().fontSizeLabel(sp)
    fun lineSpacingLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().lineSpacingLabel()
    fun writerToolsTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().writerToolsTitle()
    fun paperTextureLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().paperTextureLabel()

    // Voice & Pronunciation
    fun pronunciationRuleTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pronunciationRuleTitle()
    fun wordToReplaceLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordToReplaceLabel()
    fun pronounceAsLabel(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().pronounceAsLabel()
    fun previewVoice(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().previewVoice()

    // Notifications
    fun musicChannelName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicChannelName()
    fun musicChannelDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().musicChannelDesc()
    fun playbackChannelName(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playbackChannelName()
    fun playbackChannelDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().playbackChannelDesc()
    fun nowPlayingTitle(lang: AppLanguage = LocaleManager.currentLanguage.value, category: String) = lang.strings().nowPlayingTitle(category)
    fun ambientSynthesizer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().ambientSynthesizer()
    fun actionPlay(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPlay()
    fun actionPause(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPause()
    fun actionNext(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionNext()
    fun actionPrevious(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionPrevious()
    fun actionStop(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().actionStop()
    fun statusPlaying(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().statusPlaying()
    fun statusPaused(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().statusPaused()

    // Google Play Billing
    fun billingPurchasing(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasing()
    fun billingPurchasedSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasedSuccess()
    fun billingPurchaseCancelled(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchaseCancelled()
    fun billingPurchasePending(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingPurchasePending()
    fun billingRestoreSuccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingRestoreSuccess()
    fun billingRestoreNoneFound(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingRestoreNoneFound()
    fun billingError(lang: AppLanguage = LocaleManager.currentLanguage.value, error: String) = lang.strings().billingError(error)
    fun billingNotAvailable(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().billingNotAvailable()

    // Privacy Policy & Terms
    fun privacyPolicyTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyPolicyTitle()
    fun termsOfServiceTitle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsOfServiceTitle()
    fun privacyIntro(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyIntro()
    fun privacyDataCollected(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyDataCollected()
    fun privacyAdMobSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyAdMobSection()
    fun privacyBillingSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyBillingSection()
    fun privacyGeminiAiSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyGeminiAiSection()
    fun privacyLocalStorageSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyLocalStorageSection()
    fun privacyRetentionSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyRetentionSection()
    fun privacyRightsSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyRightsSection()
    fun privacyChildrenSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyChildrenSection()
    fun privacyContactSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyContactSection()
    fun privacyLastUpdated(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().privacyLastUpdated()
    fun termsUsage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsUsage()
    fun termsAiDisclaimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsAiDisclaimer()
    fun termsPurchases(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsPurchases()
    fun termsRefunds(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsRefunds()
    fun termsLiability(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsLiability()
    fun termsContact(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().termsContact()
    fun viewPrivacyPolicy(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().viewPrivacyPolicy()
    fun viewTermsOfService(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().viewTermsOfService()
    fun consentPrivacyOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().consentPrivacyOptions()

    // Content Descriptions
    fun cdSelected(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSelected()

    // Accessibility labels: every contentDescription the screens use goes
    // through these, so a screen reader speaks the app's language.
    fun cdActiveTrack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdActiveTrack()
    fun cdAllNotes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAllNotes()
    fun cdAmbientMusicStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAmbientMusicStatus()
    fun cdAnnotations(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAnnotations()
    fun cdBiometricVerify(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdBiometricVerify()
    fun cdClose(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdClose()
    fun cdCloseTools(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCloseTools()
    fun cdCopySuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCopySuggestion()
    fun cdCosmicMuse(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCosmicMuse()
    fun cdCreateList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateList()
    fun cdCreateNewList(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateNewList()
    fun cdCreateNewWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateNewWriting()
    fun cdCreateWriting(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCreateWriting()
    fun cdDeleteChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteChapter()
    fun cdDeleteDigit(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteDigit()
    fun cdDeleteHighlight(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteHighlight()
    fun cdDeleteSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteSticker()
    fun cdDoneEditingSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDoneEditingSticker()
    fun cdDuplicateSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDuplicateSticker()
    fun cdEnlargeSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdEnlargeSticker()
    fun cdExitReader(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdExitReader()
    fun cdExportJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdExportJson()
    fun cdGeminiAi(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdGeminiAi()
    fun cdImportJson(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdImportJson()
    fun cdLanguage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLanguage()
    fun cdLocked(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLocked()
    fun cdLockedEntry(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdLockedEntry()
    fun cdManageFolders(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdManageFolders()
    fun cdNewSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNewSuggestion()
    fun cdNextChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextChapter()
    fun cdNextSegment(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextSegment()
    fun cdNextTrack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNextTrack()
    fun cdOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdOptions()
    fun cdPlayPause(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPlayPause()
    fun cdPlaying(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPlaying()
    fun cdPomodoro(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPomodoro()
    fun cdPremium(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPremium()
    fun cdPremiumAccess(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPremiumAccess()
    fun cdPreviousChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviousChapter()
    fun cdPreviousSegment(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviousSegment()
    fun cdQuote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdQuote()
    fun cdReadAloud(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReadAloud()
    fun cdReadMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReadMode()
    fun cdRegenerateSuggestion(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRegenerateSuggestion()
    fun cdRenameChapter(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRenameChapter()
    fun cdRepeatMode(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRepeatMode()
    fun cdRotateSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRotateSticker()
    fun cdSaveAndGoBack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSaveAndGoBack()
    fun cdSearch(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSearch()
    fun cdSettingsAccessibility(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSettingsAccessibility()
    fun cdShrinkSticker(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdShrinkSticker()
    fun cdShuffle(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdShuffle()
    fun cdSpeakerBoost(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSpeakerBoost()
    fun cdStop(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdStop()
    fun cdStopReading(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdStopReading()
    fun cdSuggestAnother(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSuggestAnother()
    fun cdSync(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSync()
    fun cdSyncBackup(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSyncBackup()
    fun cdThemes(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdThemes()
    fun cdThemesAndAnimations(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdThemesAndAnimations()
    fun cdTranslator(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdTranslator()
    fun cdVaultSecurity(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdVaultSecurity()
    fun cdVolume(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdVolume()
    fun cdToggleTimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdToggleTimer()
    fun cdResetTimer(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdResetTimer()
    fun cdSkipStage(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSkipStage()
    fun cdToggleAudio(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdToggleAudio()
    fun cdReset(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdReset()
    fun cdRemoveTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRemoveTag()
    fun cdDeleteTagFromDatabase(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteTagFromDatabase()
    fun cdSwapLanguages(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSwapLanguages()
    fun cdClear(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdClear()
    fun cdPaste(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPaste()
    fun cdPronounce(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPronounce()
    fun cdCopyTranslation(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdCopyTranslation()
    fun cdEditFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdEditFolder()
    fun cdDeleteFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdDeleteFolder()
    fun cdChangeFolder(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdChangeFolder()
    fun cdAddTag(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAddTag()
    fun cdWriterTools(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdWriterTools()
    fun cdPreviewVoice(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdPreviewVoice()
    fun cdRemoveRule(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdRemoveRule()
    fun cdSyncStatus(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSyncStatus()
    fun cdOfflineReady(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdOfflineReady()
    fun cdBack(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdBack()
    fun cdChapters(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdChapters()
    fun cdNoChapters(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdNoChapters()
    fun cdMoreOptions(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdMoreOptions()
    fun cdAddNote(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdAddNote()
    fun cdSettings(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().cdSettings()
    fun settingsBasicSection(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsBasicSection()
    fun settingsBasicSectionDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsBasicSectionDesc()
    fun settingsVibesRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().settingsVibesRow()
    fun monetizationRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().monetizationRowDesc()
    fun translatorRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translatorRow()
    fun translatorRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().translatorRowDesc()
    fun wordSuggestionsRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordSuggestionsRow()
    fun wordSuggestionsRowDesc(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().wordSuggestionsRowDesc()
    fun localStorageRow(lang: AppLanguage = LocaleManager.currentLanguage.value) = lang.strings().localStorageRow()
    fun localStorageStats(lang: AppLanguage = LocaleManager.currentLanguage.value, notes: Int, lists: Int, tags: Int, sessions: Int) = lang.strings().localStorageStats(notes, lists, tags, sessions)
}

@Composable
fun ProvideAppLanguage(content: @Composable () -> Unit) {
    val currentLang by LocaleManager.currentLanguage.collectAsState()
    val baseContext = androidx.compose.ui.platform.LocalContext.current
    val layoutDir = if (currentLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val localizedContext = androidx.compose.runtime.remember(baseContext, currentLang) {
        try {
            val locale = currentLang.toJavaLocale()
            Locale.setDefault(locale)
            val config = android.content.res.Configuration(baseContext.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            baseContext.createConfigurationContext(config)
        } catch (_: Exception) {
            baseContext
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLang,
        LocalLayoutDirection provides layoutDir,
        com.example.monetization.LocalAppActivity provides baseContext.findActivity(),
        androidx.compose.ui.platform.LocalContext provides localizedContext
    ) {
        content()
    }
}
