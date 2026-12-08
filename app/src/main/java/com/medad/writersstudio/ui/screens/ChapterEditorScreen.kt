package com.medad.writersstudio.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloseFullscreen
import androidx.compose.material.icons.outlined.FindReplace
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medad.writersstudio.data.CHAPTER_STATUSES
import com.medad.writersstudio.data.Chapter
import com.medad.writersstudio.data.EditorCanvasTheme
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.StudioSettings
import com.medad.writersstudio.data.countWords
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.components.editorialChipColors
import com.medad.writersstudio.ui.components.editorialTextFieldColors
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterEditorScreen(
    novel: Novel,
    chapter: Chapter,
    settings: StudioSettings,
    onUpdateSettings: ((StudioSettings) -> StudioSettings) -> Unit,
    onBack: () -> Unit,
    onSaveChapter: (title: String, summary: String, content: String, status: String) -> Unit
) {
    val appColors = MiraxTheme.colors
    val canvasTheme = remember(settings.editorThemeId) { EditorCanvasTheme.fromId(settings.editorThemeId) }

    var title by remember(chapter.id) { mutableStateOf(chapter.title) }
    var summary by remember(chapter.id) { mutableStateOf(chapter.summary) }
    var contentField by remember(chapter.id) {
        mutableStateOf(TextFieldValue(chapter.content, TextRange(chapter.content.length)))
    }
    var status by remember(chapter.id) { mutableStateOf(chapter.status) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val contentFocusRequester = remember { FocusRequester() }

    val undoStack = remember(chapter.id) { mutableStateListOf<String>() }
    val redoStack = remember(chapter.id) { mutableStateListOf<String>() }
    var lastRecordedText by remember(chapter.id) { mutableStateOf(chapter.content) }

    var focusMode by remember { mutableStateOf(false) }
    var showBibleSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showFindReplace by remember { mutableStateOf(false) }
    var showSprintBar by remember { mutableStateOf(false) }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var saveLabel by remember { mutableStateOf("محفوظ") }

    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }

    var sprintDurationSec by remember { mutableIntStateOf(25 * 60) }
    var sprintRemainingSec by remember { mutableIntStateOf(25 * 60) }
    var sprintRunning by remember { mutableStateOf(false) }
    var sprintStartWords by remember { mutableIntStateOf(countWords(chapter.content)) }

    LaunchedEffect(sprintRunning) {
        while (sprintRunning && sprintRemainingSec > 0) {
            delay(1000L)
            sprintRemainingSec--
        }
        if (sprintRemainingSec == 0) sprintRunning = false
    }

    LaunchedEffect(contentField.text) {
        val current = contentField.text
        if (current != lastRecordedText) {
            delay(800)
            if (current == contentField.text && current != lastRecordedText) {
                undoStack.add(lastRecordedText)
                if (undoStack.size > 40) undoStack.removeAt(0)
                redoStack.clear()
                lastRecordedText = current
            }
        }
    }

    LaunchedEffect(title, summary, contentField.text, status) {
        saveLabel = "جارٍ الحفظ..."
        delay(450)
        onSaveChapter(title, summary, contentField.text, status)
        saveLabel = "محفوظ تلقائياً"
    }

    val editorFontFamily = if (settings.editorUseSerif) FontFamily.Serif else FontFamily.SansSerif
    val wordCount = remember(contentField.text) { countWords(contentField.text) }
    val charCount = contentField.text.length
    val readingMins = remember(wordCount) { estimateReadingMinutes(wordCount) }
    val sessionWordGain = (wordCount - sprintStartWords).coerceAtLeast(0)

    fun insertAtCursor(snippet: String, cursorBackOffset: Int = 0) {
        val current = contentField
        val sel = current.selection
        val start = minOf(sel.start, sel.end).coerceIn(0, current.text.length)
        val end = maxOf(sel.start, sel.end).coerceIn(0, current.text.length)
        undoStack.add(current.text)
        redoStack.clear()
        val newText = current.text.substring(0, start) + snippet + current.text.substring(end)
        val newCursor = (start + snippet.length - cursorBackOffset).coerceIn(0, newText.length)
        contentField = TextFieldValue(newText, TextRange(newCursor))
        lastRecordedText = newText
        runCatching { contentFocusRequester.requestFocus() }
        scope.launch {
            delay(60)
            if (newCursor >= newText.length - snippet.length - 4) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
    }

    // Single clean IME-aware writing column — text is ALWAYS unobstructed above keyboard
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasTheme.canvasColor)
            .systemBarsPadding()
            .imePadding()
    ) {
        // 1. Quiet Editorial Top Toolbar (48dp touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    onSaveChapter(title, summary, contentField.text, status)
                    onBack()
                }) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "العودة للفصول",
                        tint = canvasTheme.textColor,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }

                if (!focusMode) {
                    IconButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                redoStack.add(contentField.text)
                                val prev = undoStack.removeAt(undoStack.lastIndex)
                                contentField = TextFieldValue(prev, TextRange(prev.length))
                                lastRecordedText = prev
                            }
                        },
                        enabled = undoStack.isNotEmpty()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = "تراجع",
                            tint = if (undoStack.isNotEmpty()) canvasTheme.textColor else canvasTheme.hairlineColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                undoStack.add(contentField.text)
                                val next = redoStack.removeAt(redoStack.lastIndex)
                                contentField = TextFieldValue(next, TextRange(next.length))
                                lastRecordedText = next
                            }
                        },
                        enabled = redoStack.isNotEmpty()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = "إعادة",
                            tint = if (redoStack.isNotEmpty()) canvasTheme.textColor else canvasTheme.hairlineColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!focusMode) {
                    Box {
                        TextButton(onClick = { statusMenuExpanded = true }) {
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelLarge,
                                color = appColors.ribbon
                            )
                        }
                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false },
                            containerColor = appColors.surfaceElevated
                        ) {
                            CHAPTER_STATUSES.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st, color = appColors.inkPrimary) },
                                    trailingIcon = {
                                        if (st == status) {
                                            Icon(Icons.Outlined.Check, null, tint = appColors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                                        }
                                    },
                                    onClick = {
                                        status = st
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = { showSprintBar = !showSprintBar }) {
                        Icon(
                            Icons.Outlined.Timer,
                            contentDescription = "مؤقت الكتابة",
                            tint = if (sprintRunning || showSprintBar) appColors.ribbon else canvasTheme.mutedColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    IconButton(onClick = { showFindReplace = !showFindReplace }) {
                        Icon(
                            Icons.Outlined.FindReplace,
                            contentDescription = "بحث واستبدال",
                            tint = if (showFindReplace) appColors.ribbon else canvasTheme.mutedColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    IconButton(onClick = { showAppearanceSheet = true }) {
                        Icon(
                            Icons.Outlined.FormatSize,
                            contentDescription = "إعدادات الخط والورق",
                            tint = canvasTheme.textColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    IconButton(onClick = { showBibleSheet = true }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = "مرجع الرواية",
                            tint = canvasTheme.textColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                }
                IconButton(onClick = { focusMode = !focusMode }) {
                    Icon(
                        imageVector = if (focusMode) Icons.Outlined.CloseFullscreen else Icons.Outlined.OpenInFull,
                        contentDescription = if (focusMode) "إنهاء وضع التركيز" else "وضع التركيز الكامل",
                        tint = if (focusMode) appColors.ribbon else canvasTheme.mutedColor,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }
            }
        }

        if (!focusMode) {
            HorizontalDivider(color = canvasTheme.hairlineColor)
        }

        // 2. Writing Sprint Bar
        AnimatedVisibility(visible = showSprintBar && !focusMode) {
            val mins = sprintRemainingSec / 60
            val secs = sprintRemainingSec % 60
            Surface(
                color = canvasTheme.surfaceColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "%02d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.titleLarge,
                                color = appColors.ribbon
                            )
                            Text(
                                text = "+$sessionWordGain كلمة في هذه الجلسة",
                                style = MaterialTheme.typography.labelMedium,
                                color = appColors.sage
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf(15, 25, 45).forEach { m ->
                                FilterChip(
                                    selected = sprintDurationSec == m * 60,
                                    onClick = {
                                        sprintRunning = false
                                        sprintDurationSec = m * 60
                                        sprintRemainingSec = m * 60
                                        sprintStartWords = wordCount
                                    },
                                    label = { Text("${m}د", style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = editorialChipColors()
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (!sprintRunning && sprintRemainingSec == sprintDurationSec) {
                                        sprintStartWords = wordCount
                                    }
                                    sprintRunning = !sprintRunning
                                }
                            ) {
                                Icon(
                                    imageVector = if (sprintRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (sprintRunning) "إيقاف المؤقت" else "بدء المؤقت",
                                    tint = appColors.ribbon,
                                    modifier = Modifier.size(MiraxIconSize.Md)
                                )
                            }
                            IconButton(
                                onClick = {
                                    sprintRunning = false
                                    sprintRemainingSec = sprintDurationSec
                                    sprintStartWords = wordCount
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Refresh,
                                    contentDescription = "إعادة ضبط المؤقت",
                                    tint = canvasTheme.mutedColor,
                                    modifier = Modifier.size(MiraxIconSize.Sm)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = canvasTheme.hairlineColor)
                }
            }
        }

        // 3. Find & Replace Bar
        AnimatedVisibility(visible = showFindReplace && !focusMode) {
            val matchCount = remember(contentField.text, findQuery) {
                if (findQuery.isBlank()) 0
                else Regex(Regex.escape(findQuery), RegexOption.IGNORE_CASE).findAll(contentField.text).count()
            }
            Surface(
                color = canvasTheme.surfaceColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = { findQuery = it },
                            placeholder = { Text("بحث في الفصل...", style = MaterialTheme.typography.bodyMedium) },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$matchCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (matchCount > 0) appColors.ribbon else canvasTheme.mutedColor
                        )
                        IconButton(onClick = { showFindReplace = false }) {
                            Icon(Icons.Outlined.Close, contentDescription = "إغلاق البحث", tint = canvasTheme.mutedColor, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = replaceQuery,
                            onValueChange = { replaceQuery = it },
                            placeholder = { Text("استبدال بـ...", style = MaterialTheme.typography.bodyMedium) },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (findQuery.isNotBlank() && matchCount > 0) {
                                    undoStack.add(contentField.text)
                                    redoStack.clear()
                                    val replaced = contentField.text.replace(findQuery, replaceQuery, ignoreCase = true)
                                    contentField = TextFieldValue(replaced, TextRange(replaced.length))
                                    lastRecordedText = replaced
                                }
                            },
                            enabled = findQuery.isNotBlank() && matchCount > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = appColors.ribbon, contentColor = appColors.onRibbon),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("استبدال الكل", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    HorizontalDivider(color = canvasTheme.hairlineColor)
                }
            }
        }

        // 4. Open Full-Bleed Literary Writing Sheet (Constrained readable measure on tablets!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    runCatching { contentFocusRequester.requestFocus() }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = TextStyle(
                        color = canvasTheme.titleColor,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 34.sp,
                        textDirection = TextDirection.Rtl,
                        textAlign = TextAlign.Start
                    ),
                    cursorBrush = SolidColor(appColors.ribbon),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text(
                                text = "عنوان الفصل",
                                color = canvasTheme.mutedColor.copy(alpha = 0.65f),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (!focusMode) {
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        textStyle = TextStyle(
                            color = canvasTheme.mutedColor,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Start
                        ),
                        cursorBrush = SolidColor(appColors.ribbon),
                        decorationBox = { inner ->
                            if (summary.isEmpty()) {
                                Text(
                                    text = "ملخص مختصر للمشهد (اختياري)...",
                                    color = canvasTheme.mutedColor.copy(alpha = 0.55f),
                                    fontSize = 14.sp
                                )
                            }
                            inner()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = canvasTheme.hairlineColor)
                Spacer(modifier = Modifier.height(18.dp))

                BasicTextField(
                    value = contentField,
                    onValueChange = { contentField = it },
                    textStyle = TextStyle(
                        color = canvasTheme.textColor,
                        fontFamily = editorFontFamily,
                        fontSize = settings.editorFontSizeSp.sp,
                        lineHeight = (settings.editorFontSizeSp * settings.editorLineHeightMultiplier).sp,
                        textDirection = TextDirection.Rtl,
                        textAlign = TextAlign.Start
                    ),
                    cursorBrush = SolidColor(appColors.ribbon),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 300.dp)
                        ) {
                            if (contentField.text.isEmpty()) {
                                Text(
                                    text = "ابدأ الكتابة هنا...",
                                    color = canvasTheme.mutedColor.copy(alpha = 0.6f),
                                    fontFamily = editorFontFamily,
                                    fontSize = settings.editorFontSizeSp.sp,
                                    lineHeight = (settings.editorFontSizeSp * settings.editorLineHeightMultiplier).sp
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(contentFocusRequester)
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // 5. Arabic Literary Quick-Insert Bar + Quiet Status Strip
        if (!focusMode) {
            HorizontalDivider(color = canvasTheme.hairlineColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(canvasTheme.surfaceColor)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialQuickKey("« »", canvasTheme) { insertAtCursor("«»", cursorBackOffset = 1) }
                EditorialQuickKey("— حوار", canvasTheme) {
                    val prefix = if (contentField.text.isEmpty() || contentField.text.endsWith("\n")) "— " else "\n— "
                    insertAtCursor(prefix)
                }
                EditorialQuickKey("…", canvasTheme) { insertAtCursor("…") }
                EditorialQuickKey("،", canvasTheme) { insertAtCursor("، ") }
                EditorialQuickKey("؛", canvasTheme) { insertAtCursor("؛ ") }
                EditorialQuickKey("* * * فاصل مشهد", canvasTheme) {
                    val prefix = if (contentField.text.isEmpty()) "*   *   *\n\n" else "\n\n*   *   *\n\n"
                    insertAtCursor(prefix)
                }
            }

            HorizontalDivider(color = canvasTheme.hairlineColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(canvasTheme.canvasColor)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "%,d كلمة  |  %,d حرف  |  $readingMins د قراءة".format(wordCount, charCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = canvasTheme.mutedColor
                )
                Text(
                    text = saveLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (saveLabel == "محفوظ تلقائياً" || saveLabel == "محفوظ") appColors.sage else canvasTheme.mutedColor
                )
            }
        }
    }

    // Typography & Paper Ambience Sheet
    if (showAppearanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            containerColor = appColors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("الورق والخط", style = MaterialTheme.typography.titleLarge, color = appColors.inkPrimary)
                HorizontalDivider(color = appColors.hairline)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خلفية ورقة الكتابة", style = MaterialTheme.typography.labelMedium, color = appColors.inkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditorCanvasTheme.entries.forEach { t ->
                            FilterChip(
                                selected = settings.editorThemeId == t.id,
                                onClick = { onUpdateSettings { it.copy(editorThemeId = t.id) } },
                                label = { Text(t.labelAr, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(8.dp),
                                colors = editorialChipColors()
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نمط الخط", style = MaterialTheme.typography.labelMedium, color = appColors.inkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.editorUseSerif,
                            onClick = { onUpdateSettings { it.copy(editorUseSerif = true) } },
                            label = { Text("أدبي مطبعي (Serif)", fontFamily = FontFamily.Serif) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                        FilterChip(
                            selected = !settings.editorUseSerif,
                            onClick = { onUpdateSettings { it.copy(editorUseSerif = false) } },
                            label = { Text("عصري واضح (Sans)", fontFamily = FontFamily.SansSerif) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("حجم الخط", style = MaterialTheme.typography.labelMedium, color = appColors.inkSecondary)
                        Text("${settings.editorFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelLarge, color = appColors.inkPrimary)
                    }
                    Slider(
                        value = settings.editorFontSizeSp,
                        onValueChange = { v -> onUpdateSettings { it.copy(editorFontSizeSp = v) } },
                        valueRange = 14f..26f,
                        colors = SliderDefaults.colors(thumbColor = appColors.ribbon, activeTrackColor = appColors.ribbon)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("تباعد الأسطر", style = MaterialTheme.typography.labelMedium, color = appColors.inkSecondary)
                        Text("%.2fx".format(settings.editorLineHeightMultiplier), style = MaterialTheme.typography.labelLarge, color = appColors.inkPrimary)
                    }
                    Slider(
                        value = settings.editorLineHeightMultiplier,
                        onValueChange = { v -> onUpdateSettings { it.copy(editorLineHeightMultiplier = v) } },
                        valueRange = 1.4f..2.2f,
                        colors = SliderDefaults.colors(thumbColor = appColors.ribbon, activeTrackColor = appColors.ribbon)
                    )
                }
            }
        }
    }

    // Story Bible Reference Sheet
    if (showBibleSheet) {
        var bibleTab by remember { mutableIntStateOf(0) }
        ModalBottomSheet(
            onDismissRequest = { showBibleSheet = false },
            containerColor = appColors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مرجع الرواية", style = MaterialTheme.typography.titleLarge, color = appColors.inkPrimary)
                    TextButton(onClick = { showBibleSheet = false }) {
                        Text("إغلاق", color = appColors.inkSecondary)
                    }
                }

                TabRow(
                    selectedTabIndex = bibleTab,
                    containerColor = appColors.surfaceElevated,
                    contentColor = appColors.inkPrimary,
                    divider = { HorizontalDivider(color = appColors.hairline) },
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[bibleTab]),
                            color = appColors.ribbon
                        )
                    }
                ) {
                    listOf("الشخصيات", "العالم", "الحبكة").forEachIndexed { idx, label ->
                        Tab(
                            selected = bibleTab == idx,
                            onClick = { bibleTab = idx },
                            text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            selectedContentColor = appColors.inkPrimary,
                            unselectedContentColor = appColors.inkSecondary
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (bibleTab) {
                        0 -> {
                            if (novel.characters.isEmpty()) {
                                item { Text("لا توجد شخصيات مضافة.", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary) }
                            } else {
                                items(novel.characters) { c ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${c.name} — ${c.role}", style = MaterialTheme.typography.titleMedium, color = appColors.inkPrimary)
                                        if (c.motivation.isNotBlank()) Text("الدافع: ${c.motivation}", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        if (c.relationships.isNotBlank()) Text("العلاقات: ${c.relationships}", style = MaterialTheme.typography.bodyMedium, color = appColors.cobalt)
                                        if (c.notes.isNotBlank()) Text(c.notes, style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        HorizontalDivider(color = appColors.hairline)
                                    }
                                }
                            }
                        }
                        1 -> {
                            if (novel.worldEntries.isEmpty()) {
                                item { Text("لا توجد مداخل لبناء العالم.", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary) }
                            } else {
                                items(novel.worldEntries) { e ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(e.category, style = MaterialTheme.typography.labelMedium, color = appColors.cobalt)
                                        Text(e.title, style = MaterialTheme.typography.titleMedium, color = appColors.inkPrimary)
                                        if (e.description.isNotBlank()) Text(e.description, style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        HorizontalDivider(color = appColors.hairline)
                                    }
                                }
                            }
                        }
                        else -> {
                            if (novel.plotNotes.isEmpty()) {
                                item { Text("لا توجد ملاحظات حبكة.", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary) }
                            } else {
                                items(novel.plotNotes) { n ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(n.arcStage, style = MaterialTheme.typography.labelMedium, color = appColors.ribbon)
                                        Text(n.title, style = MaterialTheme.typography.titleMedium, color = appColors.inkPrimary)
                                        if (n.details.isNotBlank()) Text(n.details, style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        HorizontalDivider(color = appColors.hairline)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialQuickKey(
    label: String,
    theme: EditorCanvasTheme,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = theme.canvasColor,
        border = BorderStroke(1.dp, theme.hairlineColor)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = theme.textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
