package com.medad.writersstudio.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@Serializable
data class StudioSettings(
    val useDarkTheme: Boolean = true,
    val dailyWordGoal: Int = 1000,
    val editorThemeId: String = EditorCanvasTheme.CARBON_INK.id,
    val editorFontSizeSp: Float = 18f,
    val editorLineHeightMultiplier: Float = 1.75f,
    val editorUseSerif: Boolean = true,
    val editorJustifyText: Boolean = false,
    val lastBackupAt: Long = 0L,
    // Online Publishing (Supabase Free Server)
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val onlineAccessToken: String = "",
    val onlineUserId: String = "",
    val onlineUserEmail: String = "",
    val onlinePenName: String = "",
    val onlineRole: String = "user"
)

@Serializable
data class StudioDatabase(
    val novels: List<Novel> = emptyList(),
    val settings: StudioSettings = StudioSettings(),
    val dailyWordLog: Map<String, Int> = emptyMap()
)

@Serializable
data class Novel(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String = "",
    val author: String = "",
    val genre: String = "خيال علمي",
    val synopsis: String = "",
    val status: String = "قيد الكتابة",
    val targetWordCount: Int = 50000,
    val coverImagePath: String? = null,
    val coverPresetId: String = CoverPreset.MIDNIGHT_GOLD.id,
    val coverIs3D: Boolean = false,
    val publishedOnlineId: String? = null,
    val worldMapImagePath: String? = null,
    val worldMapPins: List<WorldMapPin> = emptyList(),
    val chapters: List<Chapter> = emptyList(),
    val characters: List<CharacterCard> = emptyList(),
    val characterChemistries: List<CharacterChemistry> = emptyList(),
    val worldEntries: List<WorldEntry> = emptyList(),
    val plotNotes: List<PlotNote> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalWordCount: Int
        get() = chapters.sumOf { countWords(it.content) }

    val progressFraction: Float
        get() = if (targetWordCount <= 0) 0f
        else (totalWordCount.toFloat() / targetWordCount.toFloat()).coerceIn(0f, 1f)

    val completedChaptersCount: Int
        get() = chapters.count { it.status == "مكتمل" }
}

@Serializable
data class CharacterChemistry(
    val id: String = UUID.randomUUID().toString(),
    val characterAId: String,
    val characterBId: String,
    val bondType: String = "انسجام وتناغم",
    val harmonyScore: Int = 85,
    val dynamicNote: String = ""
)

@Serializable
data class WorldMapPin(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val category: String = "أماكن ومواقع",
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.5f
)

@Serializable
data class Chapter(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val summary: String = "",
    val content: String = "",
    val status: String = "مسودة",
    val orderIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val wordCount: Int
        get() = countWords(content)
}

@Serializable
data class CharacterCard(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String = "بطل",
    val ageOrAppearance: String = "",
    val motivation: String = "",
    val relationships: String = "",
    val notes: String = "",
    val avatarPath: String? = null,
    // Magic & Power System Customization
    val magicSystem: String = "",
    val powerAffinity: String = "",
    val powerRank: String = "",
    val powerLevel: Int = 0,
    val signatureAbilities: String = "",
    val powerWeakness: String = ""
)

@Serializable
data class WorldEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "أماكن ومواقع",
    val description: String = "",
    val imagePath: String? = null
)

@Serializable
data class PlotNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val arcStage: String = "تصاعد الأحداث",
    val timelineLabel: String = "",
    val details: String = "",
    val imagePath: String? = null,
    val tensionLevel: Int = 3,
    val orderIndex: Int = 0,
    val isResolved: Boolean = false
)

enum class CoverPreset(
    val id: String,
    val labelAr: String,
    val topColor: Color,
    val bottomColor: Color,
    val accentColor: Color
) {
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        labelAr = "كتان فحمي",
        topColor = Color(0xFF1F1E1C),
        bottomColor = Color(0xFF121210),
        accentColor = Color(0xFFC94A38)
    ),
    CRIMSON_VELVET(
        id = "crimson_velvet",
        labelAr = "قرمزي بندقي",
        topColor = Color(0xFF5C211B),
        bottomColor = Color(0xFF2D100D),
        accentColor = Color(0xFFE8C8A0)
    ),
    EMERALD_NOIR(
        id = "emerald_noir",
        labelAr = "غلاف غابي",
        topColor = Color(0xFF1C352B),
        bottomColor = Color(0xFF0E1D17),
        accentColor = Color(0xFFD5C49E)
    ),
    ROYAL_PLUM(
        id = "royal_plum",
        labelAr = "برغندي كلاسيكي",
        topColor = Color(0xFF3E1F2E),
        bottomColor = Color(0xFF1C0E15),
        accentColor = Color(0xFFE2C7B0)
    ),
    DEEP_OCEAN(
        id = "deep_ocean",
        labelAr = "نيلي مطبعي",
        topColor = Color(0xFF1C2D42),
        bottomColor = Color(0xFF0E1722),
        accentColor = Color(0xFFD8C6A3)
    ),
    DESERT_AMBER(
        id = "desert_amber",
        labelAr = "جلد عتيق",
        topColor = Color(0xFF4A311E),
        bottomColor = Color(0xFF23160D),
        accentColor = Color(0xFFEAD2AA)
    ),
    OBSIDIAN_ONYX(
        id = "obsidian_onyx",
        labelAr = "ورق قطني",
        topColor = Color(0xFFEBE5DA),
        bottomColor = Color(0xFFDCD4C5),
        accentColor = Color(0xFFB53827)
    ),
    SAPPHIRE_NIGHT(
        id = "sapphire_night",
        labelAr = "حبر زيتي",
        topColor = Color(0xFF2E3325),
        bottomColor = Color(0xFF161912),
        accentColor = Color(0xFFDCC9A3)
    );

    val isLightCover: Boolean
        get() = this == OBSIDIAN_ONYX

    companion object {
        fun fromId(id: String): CoverPreset =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_GOLD
    }
}

enum class EditorCanvasTheme(
    val id: String,
    val labelAr: String,
    val canvasColor: Color,
    val surfaceColor: Color,
    val hairlineColor: Color,
    val textColor: Color,
    val mutedColor: Color,
    val titleColor: Color
) {
    CARBON_INK(
        id = "carbon_ink",
        labelAr = "حبر فحمي",
        canvasColor = Color(0xFF111110),
        surfaceColor = Color(0xFF191917),
        hairlineColor = Color(0xFF2F2E2A),
        textColor = Color(0xFFF2EFE9),
        mutedColor = Color(0xFFA8A49B),
        titleColor = Color(0xFFF2EFE9)
    ),
    ARCHIVAL_PAPER(
        id = "archival_paper",
        labelAr = "ورق طباعة",
        canvasColor = Color(0xFFFAF8F4),
        surfaceColor = Color(0xFFF2EFE9),
        hairlineColor = Color(0xFFE2DDD3),
        textColor = Color(0xFF171614),
        mutedColor = Color(0xFF5A564E),
        titleColor = Color(0xFF171614)
    ),
    NIGHT_SEPIA(
        id = "night_sepia",
        labelAr = "ليلي دافئ",
        canvasColor = Color(0xFF1B1611),
        surfaceColor = Color(0xFF241D17),
        hairlineColor = Color(0xFF3A3026),
        textColor = Color(0xFFF0E5D5),
        mutedColor = Color(0xFFB2A391),
        titleColor = Color(0xFFF0E5D5)
    );

    companion object {
        fun fromId(id: String): EditorCanvasTheme =
            entries.firstOrNull { it.id == id } ?: CARBON_INK
    }
}

val NOVEL_GENRES = listOf(
    "خيال علمي",
    "فانتازيا",
    "غموض وإثارة",
    "دراما نفسية",
    "تاريخي",
    "رومانسي",
    "رعب",
    "أدب واقعي"
)

val NOVEL_STATUSES = listOf("قيد الكتابة", "مسودة أولى", "مراجعة", "مكتملة")
val CHAPTER_STATUSES = listOf("مسودة", "مراجعة", "مكتمل")
val CHARACTER_ROLES = listOf("بطل", "خصم", "شخصية محورية", "مساعد", "ثانوي")
val WORLD_CATEGORIES = listOf("أماكن ومواقع", "تاريخ وأساطير", "سحر وتقنية", "فصائل ومنظمات", "قواعد العالم")
val PLOT_STAGES = listOf("البداية", "نقطة التحول", "تصاعد الأحداث", "الذروة", "النهاية", "فكرة عابرة")

// Famous Magic & Power Systems
val MAGIC_POWER_SYSTEMS = listOf(
    "بدون سحر",
    "المانا (Mana)",
    "الأثير (Aether)",
    "التشي / الكي (Qi / Ki)",
    "الأورا / الهالة (Aura / Nen)",
    "التشاكرا (Chakra)",
    "سحر العناصر",
    "سحر الرونيات والنقوش",
    "الخيمياء (Alchemy)",
    "الاستدعاء والتعاقد",
    "سحر الأرواح والدم",
    "سحر الظلال والنور",
    "القوى الذهنية (Psionics)",
    "التقنية السحرية (Magitech)",
    "نظام مخصّص"
)

val POWER_AFFINITIES = listOf(
    "نار", "ماء", "ريح", "أرض", "برق", "جليد", "ظلال", "نور", "زمن", "فراغ", "شفاء", "جسدي"
)

val POWER_RANKS = listOf(
    "مبتدئ", "متمرّس", "نخبة", "أستاذ", "أرشيميج", "أسطوري"
)

val CHEMISTRY_BOND_TYPES = listOf(
    "انسجام وتناغم",
    "شراكة قتالية",
    "صداقة وثيقة",
    "علاقة عاطفية",
    "أستاذ وتلميذ",
    "روابط عائلية",
    "خصومة متوترة",
    "تحالف هش"
)

fun countWords(text: String): Int {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
}

fun estimateReadingMinutes(wordCount: Int): Int {
    if (wordCount <= 0) return 0
    return ((wordCount + 199) / 200).coerceAtLeast(1)
}

fun estimateBookPages(wordCount: Int): Int {
    if (wordCount <= 0) return 0
    return ((wordCount + 249) / 250).coerceAtLeast(1)
}

fun todayDateKey(): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return fmt.format(Calendar.getInstance().time)
}

fun computeWritingStreak(dailyWordLog: Map<String, Int>): Int {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    var streak = 0
    if ((dailyWordLog[fmt.format(cal.time)] ?: 0) <= 0) {
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    while ((dailyWordLog[fmt.format(cal.time)] ?: 0) > 0) {
        streak++
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
}
