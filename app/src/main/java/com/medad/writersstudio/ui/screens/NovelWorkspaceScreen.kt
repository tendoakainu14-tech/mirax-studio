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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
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
    val colors = MiraxTheme.colors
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

    val tabLabels = listOf(
        "الفصول (${novel.chapters.size})",
        "الشخصيات",
        "العالم",
        "الحبكة"
    )

    val fabLabel = when (selectedTab) {
        0 -> "فصل جديد"
        1 -> "شخصية جديدة"
        2 -> "مدخل عالم"
        else -> "نقطة حبكة"
    }

    Scaffold(
        containerColor = colors.canvas,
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
                containerColor = colors.ribbon,
                contentColor = colors.onRibbon,
                shape = RoundedCornerShape(12.dp),
                icon = { Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Md)) },
                text = { Text(fabLabel, style = MaterialTheme.typography.labelLarge) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Minimal Editorial Top Bar (48dp touch targets throughout)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "العودة للمكتبة",
                        tint = colors.inkPrimary,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showAnalyticsSheet = true }) {
                        Icon(
                            Icons.Outlined.BarChart,
                            contentDescription = "إحصائيات الرواية",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    Box {
                        IconButton(onClick = { exportMenuExpanded = true }) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = "تصدير الرواية",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                        DropdownMenu(
                            expanded = exportMenuExpanded,
                            onDismissRequest = { exportMenuExpanded = false },
                            containerColor = colors.surfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("تصدير ككتاب PDF", color = colors.inkPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.PictureAsPdf, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                                },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير كمخطوطة نصية (TXT)", color = colors.inkPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Description, null, tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                                },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportText()
                                }
                            )
                        }
                    }
                    IconButton(onClick = { showEditNovelDialog = true }) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "تحرير بيانات الرواية والغلاف",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                }
            }

            // Unboxed Editorial Book Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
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
                        .width(74.dp)
                        .clickable { showEditNovelDialog = true }
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = novel.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (novel.subtitle.isNotBlank()) {
                        Text(
                            text = novel.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${novel.genre}  |  ${novel.status}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ribbon
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "%,d / %,d كلمة".format(novel.totalWordCount, novel.targetWordCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                        Text(
                            text = "${(novel.progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkPrimary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { novel.progressFraction },
                        color = colors.ribbon,
                        trackColor = colors.hairline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }
            }

            // Clean Text-Only Editorial Section Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.canvas,
                contentColor = colors.inkPrimary,
                divider = { HorizontalDivider(color = colors.hairline) },
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        height = 2.5.dp,
                        color = colors.ribbon
                    )
                }
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        selectedContentColor = colors.inkPrimary,
                        unselectedContentColor = colors.inkSecondary
                    )
                }
            }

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
            containerColor = colors.surfaceElevated,
            title = { Text("فصل جديد", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newChapterTitle,
                        onValueChange = { newChapterTitle = it },
                        label = { Text("عنوان الفصل") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newChapterSummary,
                        onValueChange = { newChapterSummary = it },
                        label = { Text("ملخص المشهد (اختياري)") },
                        minLines = 2,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddChapter(newChapterTitle, newChapterSummary)
                    showAddChapterDialog = false
                }) { Text("إنشاء والبدء بالكتابة", color = colors.ribbon) }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapterDialog = false }) { Text("إلغاء", color = colors.inkSecondary) }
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
    val colors = MiraxTheme.colors
    if (chapters.isEmpty()) {
        EmptyDeskMessage("لا توجد فصول بعد", "اضغط على «فصل جديد» لكتابة أول مشاهد الرواية.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(chapters, key = { _, ch -> ch.id }) { idx, chapter ->
            var menuExpanded by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChapter(chapter.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Clean literary chapter index numeral
                    Text(
                        text = "%02d".format(idx + 1),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        color = colors.inkSecondary,
                        modifier = Modifier.width(30.dp)
                    )

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (chapter.summary.isNotBlank()) {
                            Text(
                                text = chapter.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (chapter.status == "مكتمل") colors.sage else colors.ribbon)
                                )
                                Text(
                                    text = chapter.status,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (chapter.status == "مكتمل") colors.sage else colors.inkSecondary
                                )
                            }
                            Text(
                                text = "%,d كلمة".format(chapter.wordCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                            Text(
                                text = "${estimateReadingMinutes(chapter.wordCount)} د قراءة",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    // Single clean 48dp overflow menu (replaces crammed micro-buttons)
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                Icons.Outlined.MoreVert,
                                contentDescription = "خيارات الفصل",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = colors.surfaceElevated
                        ) {
                            if (idx > 0) {
                                DropdownMenuItem(
                                    text = { Text("تحريك للأعلى", color = colors.inkPrimary) },
                                    leadingIcon = { Icon(Icons.Outlined.KeyboardArrowUp, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                    onClick = {
                                        menuExpanded = false
                                        onMoveChapter(chapter.id, true)
                                    }
                                )
                            }
                            if (idx < chapters.lastIndex) {
                                DropdownMenuItem(
                                    text = { Text("تحريك للأسفل", color = colors.inkPrimary) },
                                    leadingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                    onClick = {
                                        menuExpanded = false
                                        onMoveChapter(chapter.id, false)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("حذف الفصل", color = colors.danger) },
                                leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteChapter(chapter.id)
                                }
                            )
                        }
                    }
                }
                HorizontalDivider(
                    color = colors.hairline,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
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
    val colors = MiraxTheme.colors
    if (characters.isEmpty()) {
        EmptyDeskMessage("ملف الشخصيات فارغ", "سجّل شخصيات روايتك ودوافعها وعلاقاتها لتعود إليها أثناء الكتابة.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(characters, key = { _, c -> c.id }) { _, character ->
            val avatarFile = character.avatarPath?.let { File(it) }?.takeIf { it.exists() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(character) }
            ) {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(1.dp, colors.hairline, CircleShape),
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
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FontFamily.Serif,
                                        color = colors.ribbon
                                    )
                                }
                            }
                            Column {
                                Text(character.name, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                                Text(character.role, style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                            }
                        }
                        IconButton(onClick = { onDelete(character.id) }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف الشخصية",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(MiraxIconSize.Sm)
                            )
                        }
                    }

                    if (character.ageOrAppearance.isNotBlank()) {
                        Text("المظهر: ${character.ageOrAppearance}", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                    if (character.motivation.isNotBlank()) {
                        Text("الدافع: ${character.motivation}", style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                    }
                    if (character.relationships.isNotBlank()) {
                        Text("العلاقات: ${character.relationships}", style = MaterialTheme.typography.bodyMedium, color = colors.cobalt)
                    }
                    if (character.notes.isNotBlank()) {
                        Text(character.notes, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                }
                HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(horizontal = 20.dp))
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
    val colors = MiraxTheme.colors
    if (entries.isEmpty()) {
        EmptyDeskMessage("موسوعة العالم فارغة", "وثّق المدن، التاريخ، الأنظمة، والفصائل في عالم روايتك.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(entries, key = { _, e -> e.id }) { _, entry ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(entry) }
            ) {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.category, style = MaterialTheme.typography.labelMedium, color = colors.cobalt)
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                        }
                        IconButton(onClick = { onDelete(entry.id) }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف المدخل",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(MiraxIconSize.Sm)
                            )
                        }
                    }
                    if (entry.description.isNotBlank()) {
                        Text(
                            entry.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
                HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(horizontal = 20.dp))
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
    val colors = MiraxTheme.colors
    if (notes.isEmpty()) {
        EmptyDeskMessage("خريطة الحبكة فارغة", "أضف نقاط التحول والذروة والأفكار السردية لتنظيم مسار القصة.")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(notes, key = { _, n -> n.id }) { _, note ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEdit(note) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    IconButton(onClick = { onToggleResolved(note.id) }) {
                        Icon(
                            imageVector = if (note.isResolved) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (note.isResolved) "تمت كتابة هذا الحدث" else "تحديد كمكتمل",
                            tint = if (note.isResolved) colors.sage else colors.ribbon,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(note.arcStage, style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (note.isResolved) colors.inkSecondary else colors.inkPrimary,
                            textDecoration = if (note.isResolved) TextDecoration.LineThrough else TextDecoration.None
                        )
                        if (note.details.isNotBlank()) {
                            Text(note.details, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                        }
                    }

                    IconButton(onClick = { onDelete(note.id) }) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف الملاحظة",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(MiraxIconSize.Sm)
                        )
                    }
                }
                HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Composable
private fun EmptyDeskMessage(title: String, subtitle: String) {
    val colors = MiraxTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(2.5.dp)
                .background(colors.ribbon)
        )
        Text(title, style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
    }
}
