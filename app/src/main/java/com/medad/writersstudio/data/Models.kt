package com.medad.writersstudio.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@Serializable
data class StudioSettings(
    val dailyWordGoal: Int = 1000,
    val editorThemeId: String = EditorCanvasTheme.OBSIDIAN.id,
    val editorFontSizeSp: Float = 18f,
    val editorLineHeightMultiplier: Float = 1.75f,
    val editorUseSerif: Boolean = true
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
    val chapters: List<Chapter> = emptyList(),
    val characters: List<CharacterCard> = emptyList(),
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
    val avatarPath: String? = null
)

@Serializable
data class WorldEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "أماكن ومواقع",
    val description: String = ""
)

@Serializable
data class PlotNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val arcStage: String = "تصاعد الأحداث",
    val details: String = "",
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
        labelAr = "ذهب منتصف الليل",
        topColor = Color(0xFF181F34),
        bottomColor = Color(0xFF090C14),
        accentColor = Color(0xFFE5B869)
    ),
    CRIMSON_VELVET(
        id = "crimson_velvet",
        labelAr = "مخمل قرمزي",
        topColor = Color(0xFF431624),
        bottomColor = Color(0xFF14070C),
        accentColor = Color(0xFFF4A89A)
    ),
    EMERALD_NOIR(
        id = "emerald_noir",
        labelAr = "زمرد داكن",
        topColor = Color(0xFF0F2D2A),
        bottomColor = Color(0xFF061110),
        accentColor = Color(0xFF6EE7B7)
    ),
    ROYAL_PLUM(
        id = "royal_plum",
        labelAr = "بنفسجي ملكي",
        topColor = Color(0xFF2B1940),
        bottomColor = Color(0xFF0D0817),
        accentColor = Color(0xFFD8B4FE)
    ),
    DEEP_OCEAN(
        id = "deep_ocean",
        labelAr = "أعماق المحيط",
        topColor = Color(0xFF102744),
        bottomColor = Color(0xFF060E1A),
        accentColor = Color(0xFF7DD3FC)
    ),
    DESERT_AMBER(
        id = "desert_amber",
        labelAr = "كهرمان الصحراء",
        topColor = Color(0xFF3E2613),
        bottomColor = Color(0xFF140C06),
        accentColor = Color(0xFFFBBF24)
    ),
    OBSIDIAN_ONYX(
        id = "obsidian_onyx",
        labelAr = "عقيق أسود",
        topColor = Color(0xFF20222A),
        bottomColor = Color(0xFF090A0D),
        accentColor = Color(0xFFD4D4D8)
    ),
    SAPPHIRE_NIGHT(
        id = "sapphire_night",
        labelAr = "ياقوت ليلي",
        topColor = Color(0xFF162047),
        bottomColor = Color(0xFF080C1F),
        accentColor = Color(0xFF93C5FD)
    );

    companion object {
        fun fromId(id: String): CoverPreset =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_GOLD
    }
}

enum class EditorCanvasTheme(
    val id: String,
    val labelAr: String,
    val canvasColor: Color,
    val textColor: Color,
    val titleColor: Color
) {
    OBSIDIAN(
        id = "obsidian",
        labelAr = "سينمائي داكن",
        canvasColor = Color(0xFF090B10),
        textColor = Color(0xFFF5F1EA),
        titleColor = Color(0xFFE5B869)
    ),
    MIDNIGHT_INK(
        id = "midnight_ink",
        labelAr = "حبر الليل",
        canvasColor = Color(0xFF0D1422),
        textColor = Color(0xFFE6EEF9),
        titleColor = Color(0xFF7DD3FC)
    ),
    WARM_SEPIA_NIGHT(
        id = "warm_sepia_night",
        labelAr = "ورقي ليلي دافئ",
        canvasColor = Color(0xFF19140F),
        textColor = Color(0xFFF2E6D3),
        titleColor = Color(0xFFF0C27B)
    );

    companion object {
        fun fromId(id: String): EditorCanvasTheme =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN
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
