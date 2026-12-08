package com.medad.writersstudio.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medad.writersstudio.data.BackupSummary
import com.medad.writersstudio.data.NOVEL_STATUSES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.StudioDatabase
import com.medad.writersstudio.data.computeWritingStreak
import com.medad.writersstudio.data.todayDateKey
import com.medad.writersstudio.ui.components.BackupRestoreDialog
import com.medad.writersstudio.ui.components.BookCoverArt
import com.medad.writersstudio.ui.components.DailyGoalDialog
import com.medad.writersstudio.ui.components.MiraxBottomBar
import com.medad.writersstudio.ui.components.MiraxBottomNavItem
import com.medad.writersstudio.ui.components.NovelEditorDialog
import com.medad.writersstudio.ui.components.editorialChipColors
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
    db: StudioDatabase,
    onOpenNovel: (String) -> Unit,
    onResumeChapter: (novelId: String, chapterId: String) -> Unit,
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
        coverPresetId: String,
        coverIs3D: Boolean
    ) -> Unit,
    onDeleteNovel: (String) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onToggleTheme: () -> Unit,
    onSaveBackupToUri: (android.net.Uri, (Result<BackupSummary>) -> Unit) -> Unit,
    onDirectUploadToDrive: () -> Unit,
    onRestoreBackupFromUri: (android.net.Uri, (Result<BackupSummary>) -> Unit) -> Unit,
    onOpenOnlinePublishing: () -> Unit,
    onOpenOnlineProfile: () -> Unit
) {
    val colors = MiraxTheme.colors
    val novels = db.novels
    val dailyGoal = db.settings.dailyWordGoal.coerceAtLeast(100)
    val todayWords = db.dailyWordLog[todayDateKey()] ?: 0
    val dailyProgress = (todayWords.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    val streakDays = remember(db.dailyWordLog) { computeWritingStreak(db.dailyWordLog) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("الكل") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDailyGoalDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showAnimeMangaDialog by remember { mutableStateOf(false) }
    var showStoreDialog by remember { mutableStateOf(false) }
    var editingNovel by remember { mutableStateOf<Novel?>(null) }
    var deletingNovel by remember { mutableStateOf<Novel?>(null) }
    val context = LocalContext.current

    val latestNovel = remember(novels) { novels.maxByOrNull { it.updatedAt } }
    val latestChapter = remember(latestNovel) {
        latestNovel?.chapters?.maxByOrNull { it.updatedAt }
    }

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
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = colors.canvas,
        bottomBar = {
            MiraxBottomBar(
                items = listOf(
                    MiraxBottomNavItem(
                        label = "المكتبة",
                        icon = Icons.Outlined.AutoStories,
                        contentDescription = "العودة لأعلى المكتبة",
                        selected = true,
                        onClick = {
                            if (searchQuery.isNotEmpty() || selectedStatus != "الكل") {
                                searchQuery = ""
                                selectedStatus = "الكل"
                            }
                            scope.launch { gridState.animateScrollToItem(0) }
                        }
                    ),
                    MiraxBottomNavItem(
                        label = "رواية",
                        icon = Icons.Outlined.Add,
                        contentDescription = "إنشاء رواية جديدة",
                        isPrimaryAction = true,
                        onClick = { showCreateDialog = true }
                    ),
                    MiraxBottomNavItem(
                        label = "أونلاين",
                        icon = Icons.Outlined.Public,
                        contentDescription = "النشر الأونلاين ومكتبة القرّاء",
                        onClick = onOpenOnlinePublishing
                    ),
                    MiraxBottomNavItem(
                        label = "ملفي",
                        icon = Icons.Outlined.PersonOutline,
                        contentDescription = "الملف الشخصي والرتب والنقاط",
                        onClick = onOpenOnlineProfile
                    ),
                    MiraxBottomNavItem(
                        label = "المتجر",
                        icon = Icons.Outlined.Storefront,
                        contentDescription = "متجر ميراكس — مغلق، قريباً",
                        isLocked = true,
                        badgeText = "قريباً",
                        onClick = { showStoreDialog = true }
                    ),
                    MiraxBottomNavItem(
                        label = "أنميشن",
                        icon = Icons.Outlined.MovieCreation,
                        contentDescription = "الأنميشن والمانجا — مغلق، قريباً",
                        isLocked = true,
                        badgeText = "قريباً",
                        onClick = { showAnimeMangaDialog = true }
                    ),
                    MiraxBottomNavItem(
                        label = "احتياطي",
                        icon = Icons.Outlined.CloudUpload,
                        contentDescription = "النسخ الاحتياطي و Google Drive",
                        onClick = { showBackupDialog = true }
                    ),
                    MiraxBottomNavItem(
                        label = if (colors.isDark) "فاتح" else "داكن",
                        icon = if (colors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (colors.isDark) "التبديل إلى الوضع الفاتح" else "التبديل إلى الوضع الداكن",
                        onClick = onToggleTheme
                    )
                )
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. Clean Editorial Masthead + Facebook Community Shortcut (strictly below status bar)
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Bookbinder's Carmine Ribbon signature bar
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(26.dp)
                                        .background(colors.ribbon, RoundedCornerShape(2.dp))
                                )
                                Text(
                                    text = "ميراكس استوديو",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = colors.inkPrimary
                                )
                            }
                            Text(
                                text = "مكتب تأليف الروايات",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }

                        FacebookCommunityIconButton(
                            onClick = {
                                runCatching {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://www.facebook.com/groups/918194596679289")
                                    )
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }

                    HorizontalDivider(color = colors.hairline)

                    // 2. Compact Daily Writing Pace Strip (Replaces bloated dashboard card)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showDailyGoalDialog = true }
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "اليوم: %,d / %,d كلمة".format(todayWords, dailyGoal),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Whatshot,
                                        contentDescription = null,
                                        tint = if (streakDays > 0) colors.ribbon else colors.inkSecondary,
                                        modifier = Modifier.size(MiraxIconSize.Sm)
                                    )
                                    Text(
                                        text = "$streakDays أيام",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary
                                    )
                                }
                                Text(
                                    text = "الإجمالي %,d".format(totalWords),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.inkSecondary
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { dailyProgress },
                            color = if (dailyProgress >= 1f) colors.sage else colors.ribbon,
                            trackColor = colors.hairline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }

                    // 3. Workflow-First "Continue Writing" Resume Desk (only when a manuscript exists)
                    if (latestNovel != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverArt(
                                    title = latestNovel.title,
                                    subtitle = latestNovel.subtitle,
                                    author = latestNovel.author,
                                    genre = latestNovel.genre,
                                    coverImagePath = latestNovel.coverImagePath,
                                    coverPresetId = latestNovel.coverPresetId,
                                    compact = true,
                                    is3D = latestNovel.coverIs3D,
                                    modifier = Modifier
                                        .width(if (latestNovel.coverIs3D) 72.dp else 64.dp)
                                        .clickable { onOpenNovel(latestNovel.id) }
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "آخر مخطوطة قيد العمل",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.ribbon
                                    )
                                    Text(
                                        text = latestNovel.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (latestChapter != null) {
                                        Text(
                                            text = latestChapter.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            if (latestChapter != null) {
                                                onResumeChapter(latestNovel.id, latestChapter.id)
                                            } else {
                                                onOpenNovel(latestNovel.id)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.ribbon,
                                            contentColor = colors.onRibbon
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                                    ) {
                                        Text("أكمل الكتابة", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    // 4. Search & Filters (only clutter-free when novels exist)
                    if (novels.isNotEmpty()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "ابحث بعنوان الرواية أو التصنيف...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(MiraxIconSize.Md)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Outlined.Close,
                                            contentDescription = "مسح البحث",
                                            tint = colors.inkSecondary,
                                            modifier = Modifier.size(MiraxIconSize.Sm)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (listOf("الكل") + NOVEL_STATUSES).forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    label = { Text(status, style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = editorialChipColors()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المكتبة",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "${filteredNovels.size} روايات",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }
            }

            if (filteredNovels.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    // Unboxed Literary Desk Empty State — invitation to act
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(3.dp)
                                .background(colors.ribbon)
                        )
                        Text(
                            text = if (novels.isEmpty()) "ابدأ مخطوطتك الأولى" else "لا توجد نتائج مطابقة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = if (novels.isEmpty()) {
                                "اختر عنوان الرواية، صمّم غلافها، ونظّم فصولك وشخصياتك وعالمك القصصي في مكان واحد هادئ."
                            } else {
                                "جرّب تعديل كلمة البحث أو اختيار تصنيف حالة آخر."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.inkSecondary
                        )
                        if (novels.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.ribbon,
                                    contentColor = colors.onRibbon
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Md))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("إنشاء أول رواية", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                items(filteredNovels, key = { it.id }) { novel ->
                    EditorialBookGridItem(
                        novel = novel,
                        onClick = { onOpenNovel(novel.id) },
                        onEdit = { editingNovel = novel },
                        onDelete = { deletingNovel = novel }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        NovelEditorDialog(
            existingNovel = null,
            onImportCover = onImportCover,
            onDismiss = { showCreateDialog = false },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D ->
                onSaveNovel(null, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D)
                showCreateDialog = false
            }
        )
    }

    editingNovel?.let { novel ->
        NovelEditorDialog(
            existingNovel = novel,
            onImportCover = onImportCover,
            onDismiss = { editingNovel = null },
            onSave = { title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D ->
                onSaveNovel(novel.id, title, subtitle, author, genre, synopsis, status, targetWords, coverPath, presetId, coverIs3D)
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

    if (showBackupDialog) {
        BackupRestoreDialog(
            db = db,
            onSaveToGoogleDriveUri = onSaveBackupToUri,
            onDirectUploadToGoogleDrive = onDirectUploadToDrive,
            onRestoreFromUri = onRestoreBackupFromUri,
            onDismiss = { showBackupDialog = false }
        )
    }

    if (showAnimeMangaDialog) {
        AlertDialog(
            onDismissRequest = { showAnimeMangaDialog = false },
            containerColor = colors.surfaceElevated,
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.ribbonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.ribbon,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }
            },
            title = {
                Text(
                    text = "استوديو الأنميشن والمانجا — قريباً",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
            },
            text = {
                Text(
                    text = "هذا القسم مغلق حالياً وقيد التطوير. سيتيح لك قريباً تخطيط لوحات المانجا (Storyboard)، تقسيم الصفحات، وبناء مشاهد الأنميشن المرتبطة برواياتك مباشرة داخل ميراكس استوديو.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAnimeMangaDialog = false }) {
                    Text("حسناً", color = colors.ribbon)
                }
            }
        )
    }

    if (showStoreDialog) {
        AlertDialog(
            onDismissRequest = { showStoreDialog = false },
            containerColor = colors.surfaceElevated,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Storefront,
                    contentDescription = null,
                    tint = colors.ribbon,
                    modifier = Modifier.size(MiraxIconSize.Lg)
                )
            },
            title = {
                Text(
                    text = "متجر ميراكس — قريباً",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
            },
            text = {
                Text(
                    text = "متجر ميراكس استوديو قيد التجهيز حالياً، وسيتيح قريباً استبدال نقاطك بخلفيات حصرية وإطارات للصور الشخصية وشارات أدبية مميزة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showStoreDialog = false }) {
                    Text("حسناً", color = colors.ribbon)
                }
            }
        )
    }

    deletingNovel?.let { novel ->
        AlertDialog(
            onDismissRequest = { deletingNovel = null },
            containerColor = colors.surfaceElevated,
            title = { Text("حذف الرواية؟", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary) },
            text = {
                Text(
                    "سيتم حذف «${novel.title}» وجميع فصولها وشخصياتها بشكل نهائي.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteNovel(novel.id)
                    deletingNovel = null
                }) { Text("حذف نهائي", color = colors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { deletingNovel = null }) { Text("إلغاء", color = colors.inkSecondary) }
            }
        )
    }
}

/**
 * Crisp geometric Facebook community icon button (48dp accessible touch target).
 * Uses an authentic vector 'f' glyph inside Facebook's signature #1877F2 circle.
 */
@Composable
private fun FacebookCommunityIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = "مجموعة ميراكس استوديو على فيسبوك" }
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFF1877F2)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(34.dp)) {
                val w = size.width
                val h = size.height
                val fPath = Path().apply {
                    // Authentic Facebook 'f' silhouette scaled cleanly to 34dp circle
                    moveTo(w * 0.56f, h * 0.96f)
                    lineTo(w * 0.56f, h * 0.58f)
                    lineTo(w * 0.69f, h * 0.58f)
                    lineTo(w * 0.71f, h * 0.44f)
                    lineTo(w * 0.56f, h * 0.44f)
                    lineTo(w * 0.56f, h * 0.36f)
                    cubicTo(
                        w * 0.56f, h * 0.30f,
                        w * 0.58f, h * 0.27f,
                        w * 0.65f, h * 0.27f
                    )
                    lineTo(w * 0.72f, h * 0.27f)
                    lineTo(w * 0.72f, h * 0.14f)
                    cubicTo(
                        w * 0.70f, h * 0.14f,
                        w * 0.65f, h * 0.13f,
                        w * 0.59f, h * 0.13f
                    )
                    cubicTo(
                        w * 0.47f, h * 0.13f,
                        w * 0.40f, h * 0.21f,
                        w * 0.40f, h * 0.34f
                    )
                    lineTo(w * 0.40f, h * 0.44f)
                    lineTo(w * 0.28f, h * 0.44f)
                    lineTo(w * 0.28f, h * 0.58f)
                    lineTo(w * 0.40f, h * 0.58f)
                    lineTo(w * 0.40f, h * 0.96f)
                    close()
                }
                drawPath(path = fPath, color = Color.White)
            }
        }
    }
}

@Composable
private fun EditorialBookGridItem(
    novel: Novel,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MiraxTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Unobstructed, clean hardcover book art (flat OR 3D hardcover!)
        BookCoverArt(
            title = novel.title,
            subtitle = novel.subtitle,
            author = novel.author,
            genre = novel.genre,
            coverImagePath = novel.coverImagePath,
            coverPresetId = novel.coverPresetId,
            is3D = novel.coverIs3D,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = novel.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${novel.chapters.size} فصول  |  %,d كلمة".format(novel.totalWordCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = "خيارات الرواية",
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(MiraxIconSize.Sm)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surfaceElevated
                ) {
                    DropdownMenuItem(
                        text = { Text("تحرير الغلاف والبيانات", color = colors.inkPrimary) },
                        leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("حذف الرواية", color = colors.danger) },
                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm)) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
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
