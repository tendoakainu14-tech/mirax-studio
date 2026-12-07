package com.medad.writersstudio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medad.writersstudio.data.Chapter
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.CharacterEditorDialog
import com.medad.writersstudio.ui.components.NovelAnalyticsSheet
import com.medad.writersstudio.ui.components.NovelEditorDialog
import com.medad.writersstudio.ui.components.PlotNoteDialog
import com.medad.writersstudio.ui.components.WorldEntryDialog
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.CrimsonAlert
import com.medad.writersstudio.ui.theme.EditorialBorder
import com.medad.writersstudio.ui.theme.EmeraldOk
import com.medad.writersstudio.ui.theme.GoldAccent
import com.medad.writersstudio.ui.theme.GoldContainer
import com.medad.writersstudio.ui.theme.InkMuted
import com.medad.writersstudio.ui.theme.InkWhite
import com.medad.writersstudio.ui.theme.ObsidianBg
import com.medad.writersstudio.ui.theme.SkyInfo
import com.medad.writersstudio.ui.theme.StudioSurface
import com.medad.writersstudio.ui.theme.StudioSurfaceHigh
import java.io.File

@Composable
fun NovelWorkspaceScreen(
    novel: Novel,
    onBack: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onAddChapter: (title: String, summary: String) -> Unit,
    onMoveChapter: (chapterId: String, moveUp: Boolean) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onImportCover: suspend (android.net.Uri) -> String?,
    onImportAvatar: suspend (android.net.Uri) -> String?,
    onUpdateNovel: (
        title: String,
        subtitle: String,
        author: String,
        genre: String,
        synopsis: String,
        status: String,
        targetWords: Int,
        coverImagePath: String?,
        coverPresetId: String
    ) -> Unit,
    onExportPdf: () -> Unit,
    onExportText: () -> Unit,
    onSaveCharacter: (
        existingId: String?,
        name: String,
        role: String,
        appearance: String,
        motivation: String,
        relationships: String,
        notes: String,
        avatarPath: String?
    ) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onSaveWorldEntry: (existingId: String?, title: String, category: String, description: String) -> Unit,
    onDeleteWorldEntry: (String) -> Unit,
    onSavePlotNote: (existingId: String?, title: String, stage: String, details: String, resolved: Boolean) -> Unit,
    onTogglePlotResolved: (String) -> Unit,
    onDeletePlotNote: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditNovelDialog by remember { mutableStateOf(false) }
    var showAnalyticsSheet by remember { mutableStateOf(false) }
    var exportMenuExpanded by remember { mutableStateOf(false) }

    var showAddChapterDialog by remember { mutableStateOf(false) }
    var newChapterTitle by remember { mutableStateOf("") }
    var newChapterSummary by remember { mutableStateOf("") }

    var showCharDialog by remember { mutableStateOf(false) }
    var editingChar by remember { mutableStateOf<CharacterCard?>(null) }

    var showWorldDialog by remember { mutableStateOf(false) }
    var editingWorld by remember { mutableStateOf<WorldEntry?>(null) }

    var showPlotDialog by remember { mutableStateOf(false) }
    var editingPlot by remember { mutableStateOf<PlotNote?>(null) }

    val tabs = listOf(
        "الفصول" to Icons.AutoMirrored.Rounded.MenuBook,
        "الشخصيات" to Icons.Rounded.People,
        "العالم" to Icons.Rounded.Public,
        "الحبكة" to Icons.Rounded.AccountTree
    )

    val fabLabel = when (selectedTab) {
        0 -> "فصل جديد"
        1 -> "شخصية جديدة"
        2 -> "عنصر عالم"
        else -> "ملاحظة حبكة"
    }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> {
                            newChapterTitle = "الفصل ${novel.chapters.size + 1}"
                            newChapterSummary = ""
                            showAddChapterDialog = true
                        }
                        1 -> {
                            editingChar = null
                            showCharDialog = true
                        }
                        2 -> {
                            editingWorld = null
                            showWorldDialog = true
                        }
                        else -> {
                            editingPlot = null
                            showPlotDialog = true
                        }
                    }
                },
                containerColor = GoldAccent,
                contentColor = ObsidianBg,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(fabLabel, fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Top Studio Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = InkWhite)
                }
                Text(
                    text = "استوديو الرواية",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showAnalyticsSheet = true }) {
                        Icon(Icons.Rounded.BarChart, contentDescription = "الإحصائيات", tint = SkyInfo)
                    }
                    Box {
                        IconButton(onClick = { exportMenuExpanded = true }) {
                            Icon(Icons.Rounded.Share, contentDescription = "تصدير", tint = InkWhite)
                        }
                        DropdownMenu(
                            expanded = exportMenuExpanded,
                            onDismissRequest = { exportMenuExpanded = false },
                            containerColor = StudioSurfaceHigh
                        ) {
                            DropdownMenuItem(
                                text = { Text("تصدير ككتاب PDF احترافي", color = InkWhite, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, null, tint = GoldAccent) },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير كمخطوطة نصية (TXT)", color = InkWhite) },
                                leadingIcon = { Icon(Icons.Rounded.Description, null, tint = SkyInfo) },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportText()
                                }
                            )
                        }
                    }
                    IconButton(onClick = { showEditNovelDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل الغلاف والبيانات", tint = GoldAccent)
                    }
                }
            }

            // Hero Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BookCoverArt(
                        title = novel.title,
                        subtitle = novel.subtitle,
                        author = novel.author,
                        genre = novel.genre,
                        coverImagePath = novel.coverImagePath,
                        coverPresetId = novel.coverPresetId,
                        compact = true,
                        modifier = Modifier
                            .width(76.dp)
                            .clickable { showEditNovelDialog = true }
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = novel.title,
                            color = InkWhite,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (novel.subtitle.isNotBlank()) {
                            Text(
                                text = novel.subtitle,
                                color = InkMuted,
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${novel.genre} • ${novel.status}",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (novel.synopsis.isNotBlank()) {
                            Text(
                                text = novel.synopsis,
                                color = InkMuted,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "%,d / %,d كلمة".format(novel.totalWordCount, novel.targetWordCount),
                                color = InkWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(novel.progressFraction * 100).toInt()}%",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { novel.progressFraction },
                            color = GoldAccent,
                            trackColor = ObsidianBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4-Tab Studio Bar
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ObsidianBg,
                contentColor = GoldAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = GoldAccent
                    )
                }
            ) {
                tabs.forEachIndexed { idx, (label, icon) ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        selectedContentColor = GoldAccent,
                        unselectedContentColor = InkMuted
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> ChaptersTabContent(
                    chapters = novel.chapters.sortedBy { it.orderIndex },
                    onOpenChapter = onOpenChapter,
                    onMoveChapter = onMoveChapter,
                    onDeleteChapter = onDeleteChapter
                )
                1 -> CharactersTabContent(
                    characters = novel.characters,
                    onEdit = {
                        editingChar = it
                        showCharDialog = true
                    },
                    onDelete = onDeleteCharacter
                )
                2 -> WorldTabContent(
                    entries = novel.worldEntries,
                    onEdit = {
                        editingWorld = it
                        showWorldDialog = true
                    },
                    onDelete = onDeleteWorldEntry
                )
                else -> PlotTabContent(
                    notes = novel.plotNotes,
                    onToggleResolved = onTogglePlotResolved,
                    onEdit = {
                        editingPlot = it
                        showPlotDialog = true
                    },
                    onDelete = onDeletePlotNote
                )
            }
        }
    }

    if (showAnalyticsSheet) {
        NovelAnalyticsSheet(novel = novel, onDismiss = { showAnalyticsSheet = false })
    }

    if (showEditNovelDialog) {
        NovelEditorDialog(
            existingNovel = novel,
            onImportCover = onImportCover,
            onDismiss = { showEditNovelDialog = false },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId ->
                onUpdateNovel(title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId)
                showEditNovelDialog = false
            }
        )
    }

    if (showAddChapterDialog) {
        AlertDialog(
            onDismissRequest = { showAddChapterDialog = false },
            containerColor = StudioSurface,
            title = { Text("إضافة فصل جديد", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newChapterTitle,
                        onValueChange = { newChapterTitle = it },
                        label = { Text("عنوان الفصل") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newChapterSummary,
                        onValueChange = { newChapterSummary = it },
                        label = { Text("ملخص سريع للمشهد (اختياري)") },
                        minLines = 2,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddChapter(newChapterTitle, newChapterSummary)
                    showAddChapterDialog = false
                }) { Text("إنشاء وبدء الكتابة", color = GoldAccent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("إلغاء", color = InkMuted) }
            }
        )
    }

    if (showCharDialog) {
        CharacterEditorDialog(
            existing = editingChar,
            onImportAvatar = onImportAvatar,
            onDismiss = { showCharDialog = false },
            onSave = { name, role, appearance, motivation, relationships, notes, avatarPath ->
                onSaveCharacter(editingChar?.id, name, role, appearance, motivation, relationships, notes, avatarPath)
                showCharDialog = false
            }
        )
    }

    if (showWorldDialog) {
        WorldEntryDialog(
            existing = editingWorld,
            onDismiss = { showWorldDialog = false },
            onSave = { title, category, description ->
                onSaveWorldEntry(editingWorld?.id, title, category, description)
                showWorldDialog = false
            }
        )
    }

    if (showPlotDialog) {
        PlotNoteDialog(
            existing = editingPlot,
            onDismiss = { showPlotDialog = false },
            onSave = { title, stage, details, resolved ->
                onSavePlotNote(editingPlot?.id, title, stage, details, resolved)
                showPlotDialog = false
            }
        )
    }
}

@Composable
private fun ChaptersTabContent(
    chapters: List<Chapter>,
    onOpenChapter: (String) -> Unit,
    onMoveChapter: (String, Boolean) -> Unit,
    onDeleteChapter: (String) -> Unit
) {
    if (chapters.isEmpty()) {
        EmptyStudioHint("لا توجد فصول بعد", "اضغط على «فصل جديد» لبدء كتابة الرواية.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(chapters, key = { _, ch -> ch.id }) { idx, chapter ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChapter(chapter.id) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GoldContainer)
                            .border(1.dp, GoldAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = chapter.title,
                            color = InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (chapter.summary.isNotBlank()) {
                            Text(
                                text = chapter.summary,
                                color = InkMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = chapter.status,
                                color = if (chapter.status == "مكتمل") EmeraldOk else GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("${chapter.wordCount} كلمة", color = InkMuted, fontSize = 11.sp)
                            Text("${estimateReadingMinutes(chapter.wordCount)} د قراءة", color = InkMuted, fontSize = 11.sp)
                        }
                    }

                    // Reorder Controls + Delete
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (chapters.size > 1) {
                            IconButton(
                                onClick = { onMoveChapter(chapter.id, true) },
                                enabled = idx > 0,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "تحريك للأعلى",
                                    tint = if (idx > 0) InkWhite else EditorialBorder,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveChapter(chapter.id, false) },
                                enabled = idx < chapters.lastIndex,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "تحريك للأسفل",
                                    tint = if (idx < chapters.lastIndex) InkWhite else EditorialBorder,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { onDeleteChapter(chapter.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف الفصل",
                            tint = InkMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CharactersTabContent(
    characters: List<CharacterCard>,
    onEdit: (CharacterCard) -> Unit,
    onDelete: (String) -> Unit
) {
    if (characters.isEmpty()) {
        EmptyStudioHint("لا توجد شخصيات مسجّلة", "أنشئ بطاقات لشخصيات روايتك مع صورها ودوافعها وعلاقاتها.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(characters, key = { _, c -> c.id }) { _, character ->
            val avatarFile = character.avatarPath?.let { File(it) }?.takeIf { it.exists() }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(character) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldContainer)
                                    .border(1.dp, GoldAccent.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarFile != null) {
                                    AsyncImage(
                                        model = avatarFile,
                                        contentDescription = character.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp)
                                    )
                                } else {
                                    Text(
                                        text = character.name.take(1),
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                }
                            }
                            Column {
                                Text(character.name, color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(character.role, color = GoldAccent, fontSize = 12.sp)
                            }
                        }
                        IconButton(onClick = { onDelete(character.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = InkMuted, modifier = Modifier.size(20.dp))
                        }
                    }

                    if (character.ageOrAppearance.isNotBlank()) {
                        Text("المظهر: ${character.ageOrAppearance}", color = InkMuted, fontSize = 12.sp)
                    }
                    if (character.motivation.isNotBlank()) {
                        Text("الدافع: ${character.motivation}", color = InkWhite.copy(alpha = 0.92f), fontSize = 13.sp)
                    }
                    if (character.relationships.isNotBlank()) {
                        Text("العلاقات: ${character.relationships}", color = SkyInfo, fontSize = 12.sp)
                    }
                    if (character.notes.isNotBlank()) {
                        Text(character.notes, color = InkMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldTabContent(
    entries: List<WorldEntry>,
    onEdit: (WorldEntry) -> Unit,
    onDelete: (String) -> Unit
) {
    if (entries.isEmpty()) {
        EmptyStudioHint("عالم روايتك لم يُبنَ بعد", "وثّق المدن، التاريخ، الأنظمة، والفصائل هنا.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(entries, key = { _, e -> e.id }) { _, entry ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(entry) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.category, color = SkyInfo, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.title, color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        IconButton(onClick = { onDelete(entry.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = InkMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                    if (entry.description.isNotBlank()) {
                        Text(entry.description, color = InkMuted, fontSize = 13.sp, lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlotTabContent(
    notes: List<PlotNote>,
    onToggleResolved: (String) -> Unit,
    onEdit: (PlotNote) -> Unit,
    onDelete: (String) -> Unit
) {
    if (notes.isEmpty()) {
        EmptyStudioHint("لا توجد ملاحظات حبكة بعد", "خطّط نقاط التحول والذروة والأفكار المفاجئة هنا.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(notes, key = { _, n -> n.id }) { _, note ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, if (note.isResolved) EmeraldOk.copy(alpha = 0.4f) else EditorialBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(note) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { onToggleResolved(note.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (note.isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "تبديل الحالة",
                            tint = if (note.isResolved) EmeraldOk else GoldAccent
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(note.arcStage, color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = note.title,
                            color = if (note.isResolved) InkMuted else InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textDecoration = if (note.isResolved) TextDecoration.LineThrough else TextDecoration.None
                        )
                        if (note.details.isNotBlank()) {
                            Text(note.details, color = InkMuted, fontSize = 13.sp, lineHeight = 20.sp)
                        }
                    }

                    IconButton(onClick = { onDelete(note.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = InkMuted, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStudioHint(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(title, color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = InkMuted, fontSize = 13.sp)
            }
        }
    }
}
