package com.medad.writersstudio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medad.writersstudio.data.NOVEL_STATUSES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.data.computeWritingStreak
import com.medad.writersstudio.data.todayDateKey
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.DailyGoalDialog
import com.medad.writersstudio.ui.components.NovelEditorDialog
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.CrimsonAlert
import com.medad.writersstudio.ui.theme.EditorialBorder
import com.medad.writersstudio.ui.theme.EmeraldOk
import com.medad.writersstudio.ui.theme.GoldAccent
import com.medad.writersstudio.ui.theme.GoldContainer
import com.medad.writersstudio.ui.theme.GoldDeep
import com.medad.writersstudio.ui.theme.GoldLight
import com.medad.writersstudio.ui.theme.InkMuted
import com.medad.writersstudio.ui.theme.InkWhite
import com.medad.writersstudio.ui.theme.ObsidianBg
import com.medad.writersstudio.ui.theme.StudioSurface
import com.medad.writersstudio.ui.theme.StudioSurfaceHigh

@Composable
fun LibraryScreen(
    db: StudioDatabase,
    onOpenNovel: (String) -> Unit,
    onImportCover: suspend (android.net.Uri) -> String?,
    onSaveNovel: (
        existingId: String?,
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
    onDeleteNovel: (String) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onExportBackup: () -> Unit
) {
    val novels = db.novels
    val dailyGoal = db.settings.dailyWordGoal.coerceAtLeast(100)
    val todayWords = db.dailyWordLog[todayDateKey()] ?: 0
    val dailyProgress = (todayWords.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    val streakDays = remember(db.dailyWordLog) { computeWritingStreak(db.dailyWordLog) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("الكل") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDailyGoalDialog by remember { mutableStateOf(false) }
    var editingNovel by remember { mutableStateOf<Novel?>(null) }
    var deletingNovel by remember { mutableStateOf<Novel?>(null) }

    val filteredNovels = remember(novels, searchQuery, selectedStatus) {
        novels.filter { novel ->
            val matchesStatus = selectedStatus == "الكل" || novel.status == selectedStatus
            val matchesQuery = searchQuery.isBlank() ||
                novel.title.contains(searchQuery, ignoreCase = true) ||
                novel.genre.contains(searchQuery, ignoreCase = true) ||
                novel.author.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    val totalWords = remember(novels) { novels.sumOf { it.totalWordCount } }
    val totalChapters = remember(novels) { novels.sumOf { it.chapters.size } }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = GoldAccent,
                contentColor = ObsidianBg,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("رواية جديدة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF141825), ObsidianBg, ObsidianBg)
                    )
                )
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 14.dp,
                    bottom = padding.calculateBottomPadding() + 92.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Luxury Mirax Studio Editorial Header
                item(span = { GridItemSpan(2) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ميراكس استوديو",
                                    color = GoldLight,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 27.sp
                                )
                                Text(
                                    text = "استوديو كتابة الروايات المحترف",
                                    color = InkMuted,
                                    fontSize = 13.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onExportBackup,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(StudioSurface)
                                        .border(1.dp, EditorialBorder, CircleShape)
                                ) {
                                    Icon(
                                        Icons.Rounded.Backup,
                                        contentDescription = "نسخ احتياطي",
                                        tint = InkWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showDailyGoalDialog = true },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GoldContainer)
                                        .border(1.dp, GoldAccent.copy(alpha = 0.45f), CircleShape)
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = "تعديل الهدف اليومي",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Daily Goal Ring + Studio Productivity Dashboard Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StudioSurface,
                            border = BorderStroke(1.dp, EditorialBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDailyGoalDialog = true }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(GoldContainer.copy(alpha = 0.36f), StudioSurface)
                                        )
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Daily Progress Circular Ring
                                    Box(
                                        modifier = Modifier.size(66.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(66.dp)) {
                                            drawArc(
                                                color = EditorialBorder,
                                                startAngle = -90f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawArc(
                                                brush = Brush.sweepGradient(listOf(GoldDeep, GoldLight, GoldAccent)),
                                                startAngle = -90f,
                                                sweepAngle = 360f * dailyProgress,
                                                useCenter = false,
                                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                        Text(
                                            text = "${(dailyProgress * 100).toInt()}%",
                                            color = if (dailyProgress >= 1f) EmeraldOk else GoldLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("الهدف اليومي", color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = ObsidianBg,
                                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.LocalFireDepartment,
                                                        null,
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        "$streakDays أيام",
                                                        color = GoldLight,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "%,d / %,d كلمة اليوم".format(todayWords, dailyGoal),
                                            color = GoldAccent,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "اضغط لتخصيص هدف الكتابة اليومي",
                                            color = InkMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                // Summary Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianBg.copy(alpha = 0.65f))
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    StudioStatPill(value = novels.size.toString(), label = "الروايات")
                                    StudioStatPill(value = totalChapters.toString(), label = "الفصول")
                                    StudioStatPill(value = "%,d".format(totalWords), label = "إجمالي الكلمات")
                                }
                            }
                        }

                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ابحث في رواياتك أو التصنيفات...", color = InkMuted, fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "مسح", tint = InkMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Status Filters
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("الكل") + NOVEL_STATUSES).forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    label = { Text(status, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldContainer,
                                        selectedLabelColor = GoldAccent,
                                        containerColor = StudioSurface,
                                        labelColor = InkMuted
                                    )
                                )
                            }
                        }
                    }
                }

                if (filteredNovels.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = StudioSurface,
                            border = BorderStroke(1.dp, EditorialBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(GoldContainer)
                                        .border(1.dp, GoldAccent.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = if (novels.isEmpty()) "مكتبتك بانتظار روايتك الأولى" else "لا توجد روايات مطابقة للبحث",
                                    color = InkWhite,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "صمّم غلافاً احترافياً، ابنِ شخصياتك وعالمك، وابدأ رحلة التأليف في بيئة كتابة هادئة.",
                                    color = InkMuted,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                                if (novels.isEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { showCreateDialog = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GoldAccent,
                                            contentColor = ObsidianBg
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ابدأ روايتك الأولى", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredNovels, key = { it.id }) { novel ->
                        NovelBookshelfCard(
                            novel = novel,
                            onClick = { onOpenNovel(novel.id) },
                            onEdit = { editingNovel = novel },
                            onDelete = { deletingNovel = novel }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        NovelEditorDialog(
            existingNovel = null,
            onImportCover = onImportCover,
            onDismiss = { showCreateDialog = false },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId ->
                onSaveNovel(null, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId)
                showCreateDialog = false
            }
        )
    }

    editingNovel?.let { novel ->
        NovelEditorDialog(
            existingNovel = novel,
            onImportCover = onImportCover,
            onDismiss = { editingNovel = null },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId ->
                onSaveNovel(novel.id, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId)
                editingNovel = null
            }
        )
    }

    if (showDailyGoalDialog) {
        DailyGoalDialog(
            currentGoal = dailyGoal,
            onDismiss = { showDailyGoalDialog = false },
            onSave = { newGoal ->
                onUpdateDailyGoal(newGoal)
                showDailyGoalDialog = false
            }
        )
    }

    deletingNovel?.let { novel ->
        AlertDialog(
            onDismissRequest = { deletingNovel = null },
            containerColor = StudioSurface,
            title = { Text("حذف الرواية؟", color = InkWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "سيتم حذف «${novel.title}» وجميع فصولها وشخصياتها نهائياً.",
                    color = InkMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteNovel(novel.id)
                    deletingNovel = null
                }) { Text("حذف", color = CrimsonAlert, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deletingNovel = null }) { Text("إلغاء", color = InkMuted) }
            }
        )
    }
}

@Composable
private fun StudioStatPill(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(text = label, color = InkMuted, fontSize = 11.sp)
    }
}

@Composable
private fun NovelBookshelfCard(
    novel: Novel,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, EditorialBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                BookCoverArt(
                    title = novel.title,
                    subtitle = novel.subtitle,
                    author = novel.author,
                    genre = novel.genre,
                    coverImagePath = novel.coverImagePath,
                    coverPresetId = novel.coverPresetId,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.74f))
                    ) {
                        Icon(
                            Icons.Rounded.MoreVert,
                            contentDescription = "خيارات",
                            tint = InkWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = StudioSurfaceHigh
                    ) {
                        DropdownMenuItem(
                            text = { Text("تعديل الغلاف والبيانات", color = InkWhite) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, null, tint = GoldAccent) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("حذف الرواية", color = CrimsonAlert) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = CrimsonAlert) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = novel.title,
                color = InkWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "${novel.chapters.size} فصول", color = InkMuted, fontSize = 11.sp)
                Text(text = "%,d كلمة".format(novel.totalWordCount), color = GoldAccent, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { novel.progressFraction },
                color = GoldAccent,
                trackColor = ObsidianBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
        }
    }
}
