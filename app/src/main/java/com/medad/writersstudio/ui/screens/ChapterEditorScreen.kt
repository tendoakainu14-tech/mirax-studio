package com.medad.writersstudio.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FindReplace
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Visibility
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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
    var readingPreviewMode by remember { mutableStateOf(false) }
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
    val proseAlignment = if (settings.editorJustifyText) TextAlign.Justify else TextAlign.Start
    val wordCount = remember(contentField.text) { countWords(contentField.text) }
    val charCount = contentField.text.length
    val readingMins = remember(wordCount) { estimateReadingMinutes(wordCount) }
    val sessionWordGain = (wordCount - sprintStartWords).coerceAtLeast(0)
    val chapterOrdinal = remember(novel.chapters, chapter.id) {
        val idx = novel.chapters.sortedBy { it.orderIndex }.indexOfFirst { it.id == chapter.id }
        if (idx >= 0) "الفصل ${idx + 1}" else ""
    }

    fun insertAtCursor(snippet: String, cursorBackOffset: Int = 0) {
        if (readingPreviewMode) readingPreviewMode = false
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasTheme.canvasColor)
            .systemBarsPadding()
            .imePadding()
    ) {
        // 1. Quiet Integrated Top Toolbar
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

                if (!focusMode && !readingPreviewMode) {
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
                            Text(status, style = MaterialTheme.typography.labelLarge, color = appColors.ribbon)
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
                                        if (st == status) Icon(Icons.Outlined.Check, null, tint = appColors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                                    },
                                    onClick = {
                                        status = st
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Toggle Printed Book-Page Reading Preview vs Writing Mode
                    IconButton(onClick = { readingPreviewMode = !readingPreviewMode }) {
                        Icon(
                            imageVector = if (readingPreviewMode) Icons.Outlined.Edit else Icons.Outlined.Visibility,
                            contentDescription = if (readingPreviewMode) "العودة للكتابة" else "معاينة كصفحة كتاب",
                            tint = if (readingPreviewMode) appColors.ribbon else canvasTheme.mutedColor,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }

                    if (!readingPreviewMode) {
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
                    }

                    IconButton(onClick = { showAppearanceSheet = true }) {
                        Icon(Icons.Outlined.FormatSize, contentDescription = "إعدادات الخط والورق", tint = canvasTheme.textColor, modifier = Modifier.size(MiraxIconSize.Md))
                    }
                    IconButton(onClick = { showBibleSheet = true }) {
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "مرجع الرواية", tint = canvasTheme.textColor, modifier = Modifier.size(MiraxIconSize.Md))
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
            HorizontalDivider(thickness = 0.5.dp, color = canvasTheme.hairlineColor)
        }

        // 2. Writing Sprint Timer Bar
        AnimatedVisibility(visible = showSprintBar && !focusMode && !readingPreviewMode) {
            val mins = sprintRemainingSec / 60
            val secs = sprintRemainingSec % 60
            Column(modifier = Modifier.fillMaxWidth().background(canvasTheme.surfaceColor)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("%02d:%02d".format(mins, secs), style = MaterialTheme.typography.titleLarge, color = appColors.ribbon)
                        Text("+$sessionWordGain كلمة في الجلسة", style = MaterialTheme.typography.labelMedium, color = appColors.sage)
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
                        IconButton(onClick = {
                            if (!sprintRunning && sprintRemainingSec == sprintDurationSec) sprintStartWords = wordCount
                            sprintRunning = !sprintRunning
                        }) {
                            Icon(if (sprintRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = "تشغيل/إيقاف", tint = appColors.ribbon)
                        }
                        IconButton(onClick = {
                            sprintRunning = false
                            sprintRemainingSec = sprintDurationSec
                            sprintStartWords = wordCount
                        }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "إعادة ضبط", tint = canvasTheme.mutedColor, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = canvasTheme.hairlineColor)
            }
        }

        // 3. Find & Replace Bar
        AnimatedVisibility(visible = showFindReplace && !focusMode && !readingPreviewMode) {
            val matchCount = remember(contentField.text, findQuery) {
                if (findQuery.isBlank()) 0
                else Regex(Regex.escape(findQuery), RegexOption.IGNORE_CASE).findAll(contentField.text).count()
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(canvasTheme.surfaceColor)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                    Text("$matchCount", style = MaterialTheme.typography.labelLarge, color = if (matchCount > 0) appColors.ribbon else canvasTheme.mutedColor)
                    IconButton(onClick = { showFindReplace = false }) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = canvasTheme.mutedColor, modifier = Modifier.size(MiraxIconSize.Sm))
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
                HorizontalDivider(thickness = 0.5.dp, color = canvasTheme.hairlineColor)
            }
        }

        // 4. Open Literary Page — Writing Mode OR Printed Book-Page Reading Preview
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!readingPreviewMode) {
                        runCatching { contentFocusRequester.requestFocus() }
                    }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                if (chapterOrdinal.isNotEmpty() && !focusMode) {
                    Text(
                        text = chapterOrdinal,
                        style = MaterialTheme.typography.labelMedium,
                        color = appColors.ribbon
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (readingPreviewMode) {
                    // Book-Page Editorial Reading Preview
                    Text(
                        text = title.ifBlank { "فصل بدون عنوان" },
                        color = canvasTheme.titleColor,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(44.dp)
                            .height(2.dp)
                            .background(appColors.ribbon)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    val paragraphs = contentField.text.split("\n")
                    paragraphs.forEach { rawLine ->
                        val trimmed = rawLine.trim()
                        when {
                            trimmed.isEmpty() -> Spacer(modifier = Modifier.height(10.dp))
                            trimmed == "*   *   *" || trimmed == "* * *" || trimmed == "***" -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.width(36.dp).height(1.dp).background(canvasTheme.hairlineColor))
                                    Text(
                                        text = "   *   *   *   ",
                                        color = appColors.ribbon,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 16.sp
                                    )
                                    Box(modifier = Modifier.width(36.dp).height(1.dp).background(canvasTheme.hairlineColor))
                                }
                            }
                            trimmed.startsWith("## ") -> {
                                Text(
                                    text = trimmed.removePrefix("## ").trim(),
                                    color = canvasTheme.titleColor,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (settings.editorFontSizeSp + 2f).sp,
                                    lineHeight = (settings.editorFontSizeSp * 1.6f).sp,
                                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                                )
                            }
                            trimmed.startsWith("—") -> {
                                Text(
                                    text = trimmed,
                                    color = canvasTheme.textColor,
                                    fontFamily = editorFontFamily,
                                    fontSize = settings.editorFontSizeSp.sp,
                                    lineHeight = (settings.editorFontSizeSp * settings.editorLineHeightMultiplier).sp,
                                    textAlign = proseAlignment,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, bottom = 8.dp)
                                )
                            }
                            else -> {
                                Text(
                                    text = trimmed,
                                    color = canvasTheme.textColor,
                                    fontFamily = editorFontFamily,
                                    fontSize = settings.editorFontSizeSp.sp,
                                    lineHeight = (settings.editorFontSizeSp * settings.editorLineHeightMultiplier).sp,
                                    textAlign = proseAlignment,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Active Pro Writing Mode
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
                                    color = canvasTheme.mutedColor.copy(alpha = 0.6f),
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
                                fontStyle = FontStyle.Italic,
                                lineHeight = 20.sp,
                                textDirection = TextDirection.Rtl,
                                textAlign = TextAlign.Start
                            ),
                            cursorBrush = SolidColor(appColors.ribbon),
                            decorationBox = { inner ->
                                if (summary.isEmpty()) {
                                    Text(
                                        text = "ملخص مختصر للمشهد (اختياري)...",
                                        color = canvasTheme.mutedColor.copy(alpha = 0.5f),
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(thickness = 0.8.dp, color = canvasTheme.hairlineColor)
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
                            textAlign = proseAlignment
                        ),
                        cursorBrush = SolidColor(appColors.ribbon),
                        decorationBox = { inner ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 320.dp)
                            ) {
                                if (contentField.text.isEmpty()) {
                                    Text(
                                        text = "ابدأ الكتابة هنا...",
                                        color = canvasTheme.mutedColor.copy(alpha = 0.55f),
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
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }

        // 5. Seamless Integrated Editorial Accessory Bar (blends invisibly with paper — zero boxy chips!)
        if (!focusMode) {
            if (!readingPreviewMode) {
                HorizontalDivider(thickness = 0.5.dp, color = canvasTheme.hairlineColor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(canvasTheme.canvasColor)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeamlessWritingAction("« »", canvasTheme) { insertAtCursor("«»", cursorBackOffset = 1) }
                    SeamlessWritingAction("— حوار", canvasTheme) {
                        val prefix = if (contentField.text.isEmpty() || contentField.text.endsWith("\n")) "— " else "\n— "
                        insertAtCursor(prefix)
                    }
                    SeamlessDivider(canvasTheme)
                    SeamlessWritingAction("،", canvasTheme) { insertAtCursor("، ") }
                    SeamlessWritingAction("؛", canvasTheme) { insertAtCursor("؛ ") }
                    SeamlessWritingAction("…", canvasTheme) { insertAtCursor("…") }
                    SeamlessDivider(canvasTheme)
                    SeamlessWritingAction("عنوان مشهد", canvasTheme) {
                        val prefix = if (contentField.text.isEmpty()) "## " else "\n\n## "
                        insertAtCursor(prefix)
                    }
                    SeamlessWritingAction("فاصل مشهد", canvasTheme, accent = appColors.ribbon) {
                        val prefix = if (contentField.text.isEmpty()) "*   *   *\n\n" else "\n\n*   *   *\n\n"
                        insertAtCursor(prefix)
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = canvasTheme.hairlineColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(canvasTheme.canvasColor)
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "%,d كلمة  |  %,d حرف  |  $readingMins د قراءة".format(wordCount, charCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = canvasTheme.mutedColor
                )
                Text(
                    text = if (readingPreviewMode) "معاينة الكتاب" else saveLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (readingPreviewMode) appColors.ribbon else if (saveLabel.contains("محفوظ")) appColors.sage else canvasTheme.mutedColor
                )
            }
        }
    }

    // Typography, Alignment & Paper Ambience Sheet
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("محاذاة الفقرات", style = MaterialTheme.typography.labelMedium, color = appColors.inkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !settings.editorJustifyText,
                            onClick = { onUpdateSettings { it.copy(editorJustifyText = false) } },
                            label = { Text("محاذاة لليمين", style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                        FilterChip(
                            selected = settings.editorJustifyText,
                            onClick = { onUpdateSettings { it.copy(editorJustifyText = true) } },
                            label = { Text("ضبط نص كتابي (Justify)", style = MaterialTheme.typography.labelMedium) },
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
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مرجع الرواية", style = MaterialTheme.typography.titleLarge, color = appColors.inkPrimary)
                    TextButton(onClick = { showBibleSheet = false }) { Text("إغلاق", color = appColors.inkSecondary) }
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
                    modifier = Modifier.fillMaxWidth().height(320.dp).padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (bibleTab) {
                        0 -> {
                            if (novel.characters.isEmpty()) {
                                item { Text("لا توجد شخصيات مضافة.", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary) }
                            } else {
                                items(novel.characters) { c ->
                                    val partners = novel.characterChemistries.mapNotNull { bond ->
                                        val pid = when {
                                            bond.characterAId == c.id -> bond.characterBId
                                            bond.characterBId == c.id -> bond.characterAId
                                            else -> null
                                        }
                                        val p = pid?.let { id -> novel.characters.firstOrNull { it.id == id } }
                                        if (p != null) "${p.name} (${bond.bondType} ${bond.harmonyScore}%)" else null
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${c.name} — ${c.role}", style = MaterialTheme.typography.titleMedium, color = appColors.inkPrimary)
                                        if (c.magicSystem.isNotBlank()) {
                                            Text(
                                                text = "القوة: ${c.magicSystem}" +
                                                    (if (c.powerAffinity.isNotBlank()) " (${c.powerAffinity})" else "") +
                                                    (if (c.powerLevel > 0) " • ${c.powerLevel}%" else ""),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = appColors.cobalt
                                            )
                                        }
                                        if (c.signatureAbilities.isNotBlank()) Text("القدرات: ${c.signatureAbilities}", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        if (c.motivation.isNotBlank()) Text("الدافع: ${c.motivation}", style = MaterialTheme.typography.bodyMedium, color = appColors.inkSecondary)
                                        if (partners.isNotEmpty()) Text("الكيميا: ${partners.joinToString(" ، ")}", style = MaterialTheme.typography.labelMedium, color = appColors.ribbon)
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
                                items(novel.plotNotes.sortedBy { it.orderIndex }) { n ->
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

/**
 * Seamless borderless editorial typography action key — zero visual clutter, 44dp+ touch height.
 */
@Composable
private fun SeamlessWritingAction(
    label: String,
    theme: EditorCanvasTheme,
    accent: androidx.compose.ui.graphics.Color? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = accent ?: theme.textColor
        )
    }
}

@Composable
private fun SeamlessDivider(theme: EditorCanvasTheme) {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .width(1.dp)
            .height(16.dp)
            .background(theme.hairlineColor)
    )
}
