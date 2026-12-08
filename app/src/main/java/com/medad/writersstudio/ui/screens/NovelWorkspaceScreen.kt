package com.medad.writersstudio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timeline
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.medad.writersstudio.data.Chapter
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.CharacterChemistry
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.WorldMapPin
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.CharacterChemistryLinkerDialog
import com.medad.writersstudio.ui.components.CharacterDossierCard
import com.medad.writersstudio.ui.components.CharacterEditorDialog
import com.medad.writersstudio.ui.components.ChemistryBondsOverviewStrip
import com.medad.writersstudio.ui.components.FullScreenWorldMapDialog
import com.medad.writersstudio.ui.components.InteractivePlotArcCanvas
import com.medad.writersstudio.ui.components.InteractiveWorldMapCard
import com.medad.writersstudio.ui.components.MiraxBottomBar
import com.medad.writersstudio.ui.components.MiraxBottomNavItem
import com.medad.writersstudio.ui.components.NovelAnalyticsSheet
import com.medad.writersstudio.ui.components.NovelEditorDialog
import com.medad.writersstudio.ui.components.PlotNoteDialog
import com.medad.writersstudio.ui.components.WorldEntryDialog
import com.medad.writersstudio.ui.components.WorldMapPinDialog
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun NovelWorkspaceScreen(
    novel: Novel,
    onBack: () -> Unit,
    onOpenChapter: (String) -> Unit,
    onAddChapter: (title: String, summary: String) -> Unit,
    onMoveChapter: (chapterId: String, moveUp: Boolean) -> Unit,
    onDeleteChapter: (String) -> Unit,
    onImportMedia: suspend (android.net.Uri, String) -> String?,
    onUpdateNovel: (
        title: String,
        subtitle: String,
        author: String,
        genre: String,
        synopsis: String,
        status: String,
        targetWords: Int,
        coverImagePath: String?,
        coverPresetId: String,
        coverIs3D: Boolean
    ) -> Unit,
    onSetWorldMapPath: (String?) -> Unit,
    onSaveWorldMapPin: (existingId: String?, title: String, note: String, category: String, xFraction: Float, yFraction: Float) -> Unit,
    onDeleteWorldMapPin: (String) -> Unit,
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
        avatarPath: String?,
        magicSystem: String,
        powerAffinity: String,
        powerRank: String,
        powerLevel: Int,
        signatureAbilities: String,
        powerWeakness: String
    ) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onSaveChemistry: (
        existingId: String?,
        charAId: String,
        charBId: String,
        bondType: String,
        harmonyScore: Int,
        dynamicNote: String
    ) -> Unit,
    onDeleteChemistry: (String) -> Unit,
    onSaveWorldEntry: (existingId: String?, title: String, category: String, description: String, imagePath: String?) -> Unit,
    onDeleteWorldEntry: (String) -> Unit,
    onSavePlotNote: (
        existingId: String?,
        title: String,
        stage: String,
        timelineLabel: String,
        details: String,
        imagePath: String?,
        tensionLevel: Int,
        resolved: Boolean
    ) -> Unit,
    onMovePlotNote: (noteId: String, moveUp: Boolean) -> Unit,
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

    var chemistrySourceChar by remember { mutableStateOf<CharacterCard?>(null) }
    var editingChemistry by remember { mutableStateOf<CharacterChemistry?>(null) }

    var showWorldDialog by remember { mutableStateOf(false) }
    var editingWorld by remember { mutableStateOf<WorldEntry?>(null) }

    var showFullMapDialog by remember { mutableStateOf(false) }
    var pendingPinCoords by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var editingPin by remember { mutableStateOf<WorldMapPin?>(null) }

    var showPlotDialog by remember { mutableStateOf(false) }
    var editingPlot by remember { mutableStateOf<PlotNote?>(null) }

    val fabLabel = when (selectedTab) {
        0 -> "فصل جديد"
        1 -> "شخصية جديدة"
        2 -> "مدخل عالم"
        else -> "حدث جديد"
    }

    Scaffold(
        containerColor = colors.canvas,
        bottomBar = {
            MiraxBottomBar(
                items = listOf(
                    MiraxBottomNavItem(
                        label = "الفصول",
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = "قسم الفصول",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    ),
                    MiraxBottomNavItem(
                        label = "الشخصيات",
                        icon = Icons.Outlined.Groups,
                        contentDescription = "قسم الشخصيات والكيميا",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    ),
                    MiraxBottomNavItem(
                        label = "العالم",
                        icon = Icons.Outlined.Public,
                        contentDescription = "قسم العالم والخريطة",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    ),
                    MiraxBottomNavItem(
                        label = "الحبكة",
                        icon = Icons.Outlined.Timeline,
                        contentDescription = "قسم الحبكة والخط الزمني",
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 }
                    )
                )
            )
        },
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
            // Editorial Top Bar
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
                        Icon(Icons.Outlined.BarChart, contentDescription = "إحصائيات الرواية", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                    }
                    Box {
                        IconButton(onClick = { exportMenuExpanded = true }) {
                            Icon(Icons.Outlined.Share, contentDescription = "تصدير الرواية", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                        }
                        DropdownMenu(
                            expanded = exportMenuExpanded,
                            onDismissRequest = { exportMenuExpanded = false },
                            containerColor = colors.surfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("تصدير ككتاب PDF", color = colors.inkPrimary) },
                                leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير كمخطوطة نصية (TXT)", color = colors.inkPrimary) },
                                leadingIcon = { Icon(Icons.Outlined.Description, null, tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                onClick = {
                                    exportMenuExpanded = false
                                    onExportText()
                                }
                            )
                        }
                    }
                    IconButton(onClick = { showEditNovelDialog = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "تحرير بيانات الرواية والغلاف", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                    }
                }
            }

            // Editorial Book Header (supports interactive 3D hardcover!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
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
                    is3D = novel.coverIs3D,
                    interactive3D = novel.coverIs3D,
                    modifier = Modifier
                        .width(if (novel.coverIs3D) 82.dp else 74.dp)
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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

            HorizontalDivider(color = colors.hairline)

            when (selectedTab) {
                0 -> ChaptersTabContent(
                    chapters = novel.chapters.sortedBy { it.orderIndex },
                    onOpenChapter = onOpenChapter,
                    onMoveChapter = onMoveChapter,
                    onDeleteChapter = onDeleteChapter
                )
                1 -> CharactersTabContent(
                    characters = novel.characters,
                    chemistries = novel.characterChemistries,
                    onEdit = {
                        editingChar = it
                        showCharDialog = true
                    },
                    onOpenChemistryLinker = { char ->
                        editingChemistry = null
                        chemistrySourceChar = char
                    },
                    onEditChemistry = { bond ->
                        editingChemistry = bond
                        chemistrySourceChar = novel.characters.firstOrNull { it.id == bond.characterAId }
                            ?: novel.characters.firstOrNull { it.id == bond.characterBId }
                    },
                    onDelete = onDeleteCharacter
                )
                2 -> WorldTabContent(
                    mapImagePath = novel.worldMapImagePath,
                    mapPins = novel.worldMapPins,
                    entries = novel.worldEntries,
                    onImportMap = { uri -> onImportMedia(uri, "worldmap") },
                    onSetMapPath = onSetWorldMapPath,
                    onAddPinAt = { x, y ->
                        editingPin = null
                        pendingPinCoords = x to y
                    },
                    onEditPin = { pin ->
                        pendingPinCoords = pin.xFraction to pin.yFraction
                        editingPin = pin
                    },
                    onDeletePin = onDeleteWorldMapPin,
                    onOpenFullMap = { showFullMapDialog = true },
                    onEditEntry = {
                        editingWorld = it
                        showWorldDialog = true
                    },
                    onDeleteEntry = onDeleteWorldEntry
                )
                else -> PlotTimelineTabContent(
                    notes = novel.plotNotes.sortedBy { it.orderIndex },
                    onToggleResolved = onTogglePlotResolved,
                    onMoveNote = onMovePlotNote,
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
            onImportCover = { uri -> onImportMedia(uri, "cover") },
            onDismiss = { showEditNovelDialog = false },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, is3D ->
                onUpdateNovel(title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, is3D)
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
            onImportAvatar = { uri -> onImportMedia(uri, "avatar") },
            onDismiss = { showCharDialog = false },
            onSave = { name, role, appearance, motivation, relationships, notes, avatarPath, magicSystem, powerAffinity, powerRank, powerLevel, signatureAbilities, powerWeakness ->
                onSaveCharacter(
                    editingChar?.id,
                    name,
                    role,
                    appearance,
                    motivation,
                    relationships,
                    notes,
                    avatarPath,
                    magicSystem,
                    powerAffinity,
                    powerRank,
                    powerLevel,
                    signatureAbilities,
                    powerWeakness
                )
                showCharDialog = false
            }
        )
    }

    chemistrySourceChar?.let { source ->
        CharacterChemistryLinkerDialog(
            sourceCharacter = source,
            allCharacters = novel.characters,
            existingBond = editingChemistry,
            onDismiss = {
                chemistrySourceChar = null
                editingChemistry = null
            },
            onSave = { existingId, charAId, charBId, bondType, harmonyScore, dynamicNote ->
                onSaveChemistry(existingId, charAId, charBId, bondType, harmonyScore, dynamicNote)
                chemistrySourceChar = null
                editingChemistry = null
            },
            onDelete = if (editingChemistry != null) { bondId ->
                onDeleteChemistry(bondId)
                chemistrySourceChar = null
                editingChemistry = null
            } else null
        )
    }

    if (showWorldDialog) {
        WorldEntryDialog(
            existing = editingWorld,
            onImportImage = { uri -> onImportMedia(uri, "world") },
            onDismiss = { showWorldDialog = false },
            onSave = { title, category, description, imagePath ->
                onSaveWorldEntry(editingWorld?.id, title, category, description, imagePath)
                showWorldDialog = false
            }
        )
    }

    if (showFullMapDialog) {
        FullScreenWorldMapDialog(
            mapImagePath = novel.worldMapImagePath,
            pins = novel.worldMapPins,
            onImportMap = { uri -> onImportMedia(uri, "worldmap") },
            onSetMapPath = onSetWorldMapPath,
            onAddPinAt = { x, y ->
                editingPin = null
                pendingPinCoords = x to y
            },
            onEditPin = { pin ->
                pendingPinCoords = pin.xFraction to pin.yFraction
                editingPin = pin
            },
            onDeletePin = onDeleteWorldMapPin,
            onDismiss = { showFullMapDialog = false }
        )
    }

    pendingPinCoords?.let { (px, py) ->
        WorldMapPinDialog(
            existing = editingPin,
            onDismiss = {
                pendingPinCoords = null
                editingPin = null
            },
            onSave = { title, note, category ->
                onSaveWorldMapPin(editingPin?.id, title, note, category, px, py)
                pendingPinCoords = null
                editingPin = null
            }
        )
    }

    if (showPlotDialog) {
        PlotNoteDialog(
            existing = editingPlot,
            onImportImage = { uri -> onImportMedia(uri, "plot") },
            onDismiss = { showPlotDialog = false },
            onSave = { title, stage, timelineLabel, details, imagePath, tension, resolved ->
                onSavePlotNote(editingPlot?.id, title, stage, timelineLabel, details, imagePath, tension, resolved)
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
                            Text("%,d كلمة".format(chapter.wordCount), style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                            Text("${estimateReadingMinutes(chapter.wordCount)} د قراءة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        }
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "خيارات الفصل", tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Md))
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
                HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Composable
private fun CharactersTabContent(
    characters: List<CharacterCard>,
    chemistries: List<CharacterChemistry>,
    onEdit: (CharacterCard) -> Unit,
    onOpenChemistryLinker: (CharacterCard) -> Unit,
    onEditChemistry: (CharacterChemistry) -> Unit,
    onDelete: (String) -> Unit
) {
    if (characters.isEmpty()) {
        EmptyDeskMessage(
            "ملف الشخصيات فارغ",
            "سجّل شخصيات روايتك، خصّص نظام القوة والسحر، واربط كيميا الانسجام بينها بضغطة واحدة."
        )
        return
    }
    val charactersById = remember(characters) { characters.associateBy { it.id } }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (chemistries.isNotEmpty()) {
            item(key = "chemistry_overview_strip") {
                ChemistryBondsOverviewStrip(
                    chemistries = chemistries,
                    charactersById = charactersById,
                    onEditBond = onEditChemistry,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        itemsIndexed(characters, key = { _, c -> c.id }) { _, character ->
            val linkedChemistries = remember(chemistries, charactersById, character.id) {
                chemistries.mapNotNull { bond ->
                    when (character.id) {
                        bond.characterAId -> charactersById[bond.characterBId]?.let { bond to it }
                        bond.characterBId -> charactersById[bond.characterAId]?.let { bond to it }
                        else -> null
                    }
                }
            }

            CharacterDossierCard(
                character = character,
                linkedChemistries = linkedChemistries,
                onEdit = { onEdit(character) },
                onOpenChemistryLinker = { onOpenChemistryLinker(character) },
                onEditChemistry = onEditChemistry,
                onDelete = { onDelete(character.id) }
            )
        }
    }
}

@Composable
private fun WorldTabContent(
    mapImagePath: String?,
    mapPins: List<WorldMapPin>,
    entries: List<WorldEntry>,
    onImportMap: suspend (android.net.Uri) -> String?,
    onSetMapPath: (String?) -> Unit,
    onAddPinAt: (Float, Float) -> Unit,
    onEditPin: (WorldMapPin) -> Unit,
    onDeletePin: (String) -> Unit,
    onOpenFullMap: () -> Unit,
    onEditEntry: (WorldEntry) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    val colors = MiraxTheme.colors
    LazyColumn(
        contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Interactive World Map Studio Card
        item {
            InteractiveWorldMapCard(
                mapImagePath = mapImagePath,
                pins = mapPins,
                onImportMap = onImportMap,
                onSetMapPath = onSetMapPath,
                onAddPinAt = onAddPinAt,
                onEditPin = onEditPin,
                onDeletePin = onDeletePin,
                onOpenFullScreen = onOpenFullMap,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("موسوعة العالم", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Text("${entries.size} مداخل", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
            }
            HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(horizontal = 20.dp))
        }

        if (entries.isEmpty()) {
            item {
                EmptyDeskMessage("لم تُضف مداخل بعد", "اضغط على «مدخل عالم» لتوثيق المدن والتاريخ والأنظمة مع صورها.")
            }
        } else {
            itemsIndexed(entries, key = { _, e -> e.id }) { _, entry ->
                val imgFile = entry.imagePath?.let { File(it) }?.takeIf { it.exists() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditEntry(entry) }
                ) {
                    Column(
                        modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف المدخل", tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                            }
                        }
                        if (imgFile != null) {
                            AsyncImage(
                                model = imgFile,
                                contentDescription = entry.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 12.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                            )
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
}

@Composable
private fun PlotTimelineTabContent(
    notes: List<PlotNote>,
    onToggleResolved: (String) -> Unit,
    onMoveNote: (String, Boolean) -> Unit,
    onEdit: (PlotNote) -> Unit,
    onDelete: (String) -> Unit
) {
    val colors = MiraxTheme.colors
    if (notes.isEmpty()) {
        EmptyDeskMessage(
            "خط الحبكة الزمني فارغ",
            "أضف أحداث الرواية مع صورها ومستوى التوتر لبناء خط حبكة تفاعلي يربط مسار القصة."
        )
        return
    }

    var selectedPlotId by remember(notes) { mutableStateOf(notes.firstOrNull()?.id) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = 14.dp, bottom = 96.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Interactive Story Arc & Tension Line
        item {
            InteractivePlotArcCanvas(
                notes = notes,
                selectedNoteId = selectedPlotId,
                onSelectNote = { note ->
                    selectedPlotId = note.id
                    val idx = notes.indexOfFirst { it.id == note.id }
                    if (idx >= 0) {
                        scope.launch {
                            listState.animateScrollToItem(idx + 1)
                        }
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 2. Connected Visual Event Timeline with Node Dots & Event Photos
        itemsIndexed(notes, key = { _, n -> n.id }) { idx, note ->
            val isSelected = note.id == selectedPlotId
            val isLast = idx == notes.lastIndex
            val imgFile = note.imagePath?.let { File(it) }?.takeIf { it.exists() }
            var menuExpanded by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 16.dp)
            ) {
                // Vertical Editorial Spine Line + Interactive Node Marker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(16.dp)
                            .background(if (idx == 0) colors.canvas else colors.hairline)
                    )
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 16.dp else 12.dp)
                            .clip(CircleShape)
                            .background(if (note.isResolved) colors.sage else colors.ribbon)
                            .border(2.dp, colors.canvas, CircleShape)
                            .clickable { onToggleResolved(note.id) }
                    )
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .weight(1f)
                                .background(colors.hairline)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                // Event Card attached to the Timeline Node
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) colors.surface else colors.canvas,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colors.ribbon.copy(alpha = 0.7f) else colors.hairline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp, bottom = 14.dp)
                        .clickable {
                            selectedPlotId = note.id
                            onEdit(note)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = buildString {
                                        append(note.arcStage)
                                        if (note.timelineLabel.isNotBlank()) {
                                            append("  |  ")
                                            append(note.timelineLabel)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (note.isResolved) colors.sage else colors.ribbon
                                )
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (note.isResolved) colors.inkSecondary else colors.inkPrimary,
                                    textDecoration = if (note.isResolved) TextDecoration.LineThrough else TextDecoration.None
                                )
                            }

                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Outlined.MoreVert, contentDescription = "خيارات الحدث", tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Sm))
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    containerColor = colors.surfaceElevated
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(if (note.isResolved) "تحديد كقيد الكتابة" else "تحديد كمكتمل", color = colors.inkPrimary) },
                                        leadingIcon = {
                                            Icon(
                                                if (note.isResolved) Icons.Outlined.RadioButtonUnchecked else Icons.Outlined.CheckCircle,
                                                null,
                                                tint = colors.sage,
                                                modifier = Modifier.size(MiraxIconSize.Sm)
                                            )
                                        },
                                        onClick = {
                                            menuExpanded = false
                                            onToggleResolved(note.id)
                                        }
                                    )
                                    if (idx > 0) {
                                        DropdownMenuItem(
                                            text = { Text("تقديم على الخط", color = colors.inkPrimary) },
                                            leadingIcon = { Icon(Icons.Outlined.KeyboardArrowUp, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                            onClick = {
                                                menuExpanded = false
                                                onMoveNote(note.id, true)
                                            }
                                        )
                                    }
                                    if (idx < notes.lastIndex) {
                                        DropdownMenuItem(
                                            text = { Text("تأخير على الخط", color = colors.inkPrimary) },
                                            leadingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                            onClick = {
                                                menuExpanded = false
                                                onMoveNote(note.id, false)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("حذف الحدث", color = colors.danger) },
                                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                        onClick = {
                                            menuExpanded = false
                                            onDelete(note.id)
                                        }
                                    )
                                }
                            }
                        }

                        // Event Visual Image / Moodboard Photo
                        if (imgFile != null) {
                            AsyncImage(
                                model = imgFile,
                                contentDescription = note.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
                            )
                        }

                        if (note.details.isNotBlank()) {
                            Text(
                                text = note.details,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                        }

                        // Tension Level Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("التوتر:", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                            for (bar in 1..5) {
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (bar <= note.tensionLevel) colors.ribbon else colors.hairline)
                                )
                            }
                        }
                    }
                }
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
            .padding(horizontal = 24.dp, vertical = 32.dp),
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
