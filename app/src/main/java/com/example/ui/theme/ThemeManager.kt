package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppTheme(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val surfaceColor: Color,
    val cardColor: Color,
    val cardBorderColor: Color,
    val backgroundColor: Color,
    val accentColor: Color,
    val textPrimaryColor: Color,
    val textMutedColor: Color,
    val isLight: Boolean = false
) {
    COSMIC_OCEAN(
        id = "cosmic_ocean",
        titleEn = "Deep Space Ocean",
        titleAr = "محيط الفضاء العميق",
        primaryColor = BioluminescentCyan,
        secondaryColor = NebulaViolet,
        surfaceColor = OceanTrenchSurface,
        cardColor = CosmicCardSurface,
        cardBorderColor = CosmicCardBorder,
        backgroundColor = DeepAbyssDark,
        accentColor = SolarGold,
        textPrimaryColor = StarWhite,
        textMutedColor = StardustMuted,
        isLight = false
    ),
    CUTE_PASTEL_PINK(
        id = "cute_pastel_pink",
        titleEn = "Kawaii Pastel Pink",
        titleAr = "زهري كاواي لطيف",
        primaryColor = Color(0xFFFF5277),
        secondaryColor = Color(0xFFFFB6C1),
        surfaceColor = Color(0xFFFFF0F5),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFFD1DC),
        backgroundColor = Color(0xFFFFF5F8),
        accentColor = Color(0xFFFF2E63),
        textPrimaryColor = Color(0xFF4A1938),
        textMutedColor = Color(0xFF996185),
        isLight = true
    ),
    SAKURA_BLOSSOM(
        id = "sakura_blossom",
        titleEn = "Sakura Cherry Blossom",
        titleAr = "أزهار كرز الساكورا",
        primaryColor = Color(0xFFFF70A6),
        secondaryColor = Color(0xFFFFD1DC),
        surfaceColor = Color(0xFF2E1528),
        cardColor = Color(0xFF3F1D37),
        cardBorderColor = Color(0xFF753465),
        backgroundColor = Color(0xFF1D0B19),
        accentColor = Color(0xFFFF9EBB),
        textPrimaryColor = Color(0xFFFFF0F6),
        textMutedColor = Color(0xFFD8A4C4),
        isLight = false
    ),
    LAVENDER_FAIRY(
        id = "lavender_fairy",
        titleEn = "Lavender Fairy Dream",
        titleAr = "حلم حورية اللافندر",
        primaryColor = Color(0xFF8E24AA),
        secondaryColor = Color(0xFFCE93D8),
        surfaceColor = Color(0xFFF6F0FA),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFE1BEE7),
        backgroundColor = Color(0xFFFAF7FC),
        accentColor = Color(0xFFAB47BC),
        textPrimaryColor = Color(0xFF3E1949),
        textMutedColor = Color(0xFF896794),
        isLight = true
    ),
    COQUETTE_PEACH(
        id = "coquette_peach",
        titleEn = "Coquette Ribbon & Peach",
        titleAr = "فيونكة وخوخي بناتي",
        primaryColor = Color(0xFFFF6F61),
        secondaryColor = Color(0xFFFFCCBC),
        surfaceColor = Color(0xFFFFF8F5),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFFE0D6),
        backgroundColor = Color(0xFFFFF2EC),
        accentColor = Color(0xFFFF5252),
        textPrimaryColor = Color(0xFF4E2C22),
        textMutedColor = Color(0xFF94685A),
        isLight = true
    ),
    PRINCESS_ROSE(
        id = "princess_rose",
        titleEn = "Velvet Princess Rose",
        titleAr = "أميرة الورد المخملي",
        primaryColor = Color(0xFFE91E63),
        secondaryColor = Color(0xFFFF80AB),
        surfaceColor = Color(0xFF280E20),
        cardColor = Color(0xFF3B1530),
        cardBorderColor = Color(0xFF6E2458),
        backgroundColor = Color(0xFF190614),
        accentColor = Color(0xFFFF4081),
        textPrimaryColor = Color(0xFFFFF0F5),
        textMutedColor = Color(0xFFC992B7),
        isLight = false
    ),
    CUTE_CANDY_MINT(
        id = "cute_candy_mint",
        titleEn = "Sweet Candy & Pastels",
        titleAr = "حلوى ونعناع باستيل",
        primaryColor = Color(0xFF00B4D8),
        secondaryColor = Color(0xFFFF99C8),
        surfaceColor = Color(0xFFF2FBF9),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFBCE7DF),
        backgroundColor = Color(0xFFF7FCFC),
        accentColor = Color(0xFFFF6584),
        textPrimaryColor = Color(0xFF1D3557),
        textMutedColor = Color(0xFF5A7F8C),
        isLight = true
    ),
    OBSIDIAN_VOID(
        id = "obsidian_void",
        titleEn = "Obsidian Starlight",
        titleAr = "سواد الفضاء والنجوم",
        primaryColor = Color(0xFFE2E8F0),
        secondaryColor = Color(0xFF94A3B8),
        surfaceColor = Color(0xFF0F172A),
        cardColor = Color(0xFF1E293B),
        cardBorderColor = Color(0xFF334155),
        backgroundColor = Color(0xFF020617),
        accentColor = Color(0xFF38BDF8),
        textPrimaryColor = Color(0xFFF8FAFC),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false
    ),
    SOLAR_NEBULA(
        id = "solar_nebula",
        titleEn = "Solar Gold & Amber",
        titleAr = "الشمس والكهرمان الكوني",
        primaryColor = SolarGold,
        secondaryColor = DeepCoral,
        surfaceColor = Color(0xFF23160B),
        cardColor = Color(0xFF382312),
        cardBorderColor = Color(0xFF54341B),
        backgroundColor = Color(0xFF0F0A04),
        accentColor = Color(0xFFFFB703),
        textPrimaryColor = Color(0xFFFFFBEB),
        textMutedColor = Color(0xFFD4A373),
        isLight = false
    ),
    EMERALD_ABYSS(
        id = "emerald_abyss",
        titleEn = "Emerald Abyssal Trench",
        titleAr = "الزمرد وأعماق المحيط",
        primaryColor = OceanTeal,
        secondaryColor = Color(0xFF2DD4BF),
        surfaceColor = Color(0xFF062822),
        cardColor = Color(0xFF0D3F37),
        cardBorderColor = Color(0xFF185A4F),
        backgroundColor = Color(0xFF02120F),
        accentColor = Color(0xFF5EEAD4),
        textPrimaryColor = Color(0xFFF0FDF4),
        textMutedColor = Color(0xFF86EFAC),
        isLight = false
    ),
    NEON_CYBER(
        id = "neon_cyber",
        titleEn = "Cyberpunk Horizon",
        titleAr = "النيون والسايبر الكوني",
        primaryColor = Color(0xFFFF007F),
        secondaryColor = Color(0xFF00F2FE),
        surfaceColor = Color(0xFF1F0C2C),
        cardColor = Color(0xFF331448),
        cardBorderColor = Color(0xFF561A75),
        backgroundColor = Color(0xFF0D0314),
        accentColor = Color(0xFFE040FB),
        textPrimaryColor = Color(0xFFFFFFFF),
        textMutedColor = Color(0xFFD1A3E6),
        isLight = false
    ),
    BLACK_AND_WHITE(
        id = "black_and_white",
        titleEn = "Black & White Noir",
        titleAr = "أبيض وأسود نوار",
        primaryColor = Color(0xFFFFFFFF),
        secondaryColor = Color(0xFFCCCCCC),
        surfaceColor = Color(0xFF141414),
        cardColor = Color(0xFF222222),
        cardBorderColor = Color(0xFF3A3A3A),
        backgroundColor = Color(0xFF000000),
        accentColor = Color(0xFFE0E0E0),
        textPrimaryColor = Color(0xFFFFFFFF),
        textMutedColor = Color(0xFFAAAAAA),
        isLight = false
    ),
    CLASSIC(
        id = "classic",
        titleEn = "Classic Parchment",
        titleAr = "كلاسيكي ورق وأصالة",
        primaryColor = Color(0xFFB57C48),
        secondaryColor = Color(0xFF8B6B4D),
        surfaceColor = Color(0xFFF7F3E9),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFE6DBC9),
        backgroundColor = Color(0xFFFAF6EE),
        accentColor = Color(0xFF9C6634),
        textPrimaryColor = Color(0xFF38291A),
        textMutedColor = Color(0xFF7A6856),
        isLight = true
    ),
    OLD_VINTAGE(
        id = "old_vintage",
        titleEn = "Old Vintage Sepia",
        titleAr = "عتيق قديم وسيبيا",
        primaryColor = Color(0xFFC7925B),
        secondaryColor = Color(0xFF8B5E34),
        surfaceColor = Color(0xFF241A14),
        cardColor = Color(0xFF35271E),
        cardBorderColor = Color(0xFF4D382C),
        backgroundColor = Color(0xFF17100C),
        accentColor = Color(0xFFE6BA82),
        textPrimaryColor = Color(0xFFFAF0E6),
        textMutedColor = Color(0xFFC4A895),
        isLight = false
    ),
    WARRIOR(
        id = "warrior",
        titleEn = "Warrior Crimson Blade",
        titleAr = "المحارب والدروع القرمزية",
        primaryColor = Color(0xFFE63946),
        secondaryColor = Color(0xFFFFB703),
        surfaceColor = Color(0xFF240E11),
        cardColor = Color(0xFF381418),
        cardBorderColor = Color(0xFF541E24),
        backgroundColor = Color(0xFF140507),
        accentColor = Color(0xFFFF4D6D),
        textPrimaryColor = Color(0xFFFFF0F2),
        textMutedColor = Color(0xFFD69A9E),
        isLight = false
    ),
    RAP_STREET(
        id = "rap_street",
        titleEn = "Rap & Street Heat",
        titleAr = "هيب هوب وراب الشارع",
        primaryColor = Color(0xFF39FF14),
        secondaryColor = Color(0xFFFFE600),
        surfaceColor = Color(0xFF141913),
        cardColor = Color(0xFF1E281C),
        cardBorderColor = Color(0xFF2E3D2A),
        backgroundColor = Color(0xFF0A0E0A),
        accentColor = Color(0xFFFF0055),
        textPrimaryColor = Color(0xFFF2FFF0),
        textMutedColor = Color(0xFFA6C9A2),
        isLight = false
    ),
    DEATH_METAL(
        id = "death_metal",
        titleEn = "Death Abyss & Skull",
        titleAr = "ديث ميتال والظلام الدامس",
        primaryColor = Color(0xFF8A0303),
        secondaryColor = Color(0xFF660000),
        surfaceColor = Color(0xFF110808),
        cardColor = Color(0xFF1E0E0E),
        cardBorderColor = Color(0xFF381414),
        backgroundColor = Color(0xFF070202),
        accentColor = Color(0xFFB30000),
        textPrimaryColor = Color(0xFFFFEAEA),
        textMutedColor = Color(0xFFB88282),
        isLight = false
    )
}

enum class BgAnimationMode(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionAr: String
) {
    COSMIC_ORBIT(
        id = "cosmic_orbit",
        titleEn = "Cosmic Orbit & Particles",
        titleAr = "مدارات الفضاء والجزيئات",
        descriptionEn = "Twinkling stars, nebulae motes & undulating ocean waves",
        descriptionAr = "نجوم متحركة، سديم نابض وأمواج مائية متهادية"
    ),
    OCEAN_WAVES(
        id = "ocean_waves",
        titleEn = "Deep Ocean Currents",
        titleAr = "تيارات أمواج المحيط",
        descriptionEn = "Rhythmic fluid wave undulations and deep bioluminescent glows",
        descriptionAr = "تموجات مائية هادئة مع تدفقات نورانية عميقة"
    ),
    STARLIGHT_DRIFT(
        id = "starlight_drift",
        titleEn = "Starlight Drift",
        titleAr = "انجراف ضوء النجوم",
        descriptionEn = "Slow serene floating stellar dust without fast motion",
        descriptionAr = "حركة غبار النجوم البطيئة والناعمة لراحة العين"
    ),
    PULSING_AURORA(
        id = "pulsing_aurora",
        titleEn = "Breathing Celestial Aurora",
        titleAr = "الشفق الكوني الهادئ",
        descriptionEn = "Gentle meditative chromatic color breathing",
        descriptionAr = "تدرج لوني ناعم يتنفس بهدوء مع التأمل"
    ),
    STATIC_ZEN(
        id = "static_zen",
        titleEn = "Still Zen (Battery Saver)",
        titleAr = "السكون الخالص (توفير البطارية)",
        descriptionEn = "Stationary smooth gradient canvas for minimum CPU & pure minimalism",
        descriptionAr = "خلفية متدرجة ثابتة بدون حركة لحفظ الطاقة والهدوء التام"
    )
}

object ThemeManager {
    private const val PREFS_NAME = "lampo_theme_prefs"
    private const val KEY_THEME = "app_theme"
    private const val KEY_ANIM = "bg_animation"

    private val _currentTheme = MutableStateFlow(AppTheme.COSMIC_OCEAN)
    val currentTheme: StateFlow<AppTheme> = _currentTheme.asStateFlow()

    private val _currentAnimation = MutableStateFlow(BgAnimationMode.COSMIC_ORBIT)
    val currentAnimation: StateFlow<BgAnimationMode> = _currentAnimation.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themeId = prefs.getString(KEY_THEME, null)
        val animId = prefs.getString(KEY_ANIM, null)

        themeId?.let { id ->
            AppTheme.values().find { it.id == id }?.let { _currentTheme.value = it }
        }
        animId?.let { id ->
            BgAnimationMode.values().find { it.id == id }?.let { _currentAnimation.value = it }
        }
    }

    fun setTheme(theme: AppTheme, context: Context? = null) {
        _currentTheme.value = theme
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putString(KEY_THEME, theme.id)?.apply()
    }

    fun setAnimation(anim: BgAnimationMode, context: Context? = null) {
        _currentAnimation.value = anim
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()?.putString(KEY_ANIM, anim.id)?.apply()
    }
}
