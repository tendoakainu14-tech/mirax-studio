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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.onFocusChanged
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
import com.medad.writersstudio.ui.components.editorialTextFieldColors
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
    var title by remember(chapter.id) { mutableStateOf(chapter.title) }
    var summary by remember(chapter.id) { mutableStateOf(chapter.summary) }
    var contentField by remember(chapter.id) {
        mutableStateOf(TextFieldValue(chapter.content, TextRange(chapter.content.length)))
    }
    var status by remember(chapter.id) { mutableStateOf(chapter.status) }
    var isBodyFocused by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val contentFocusRequester = remember { FocusRequester() }

    // Undo / Redo history
    val undoStack = remember(chapter.id) { mutableStateListOf<String>() }
    val redoStack = remember(chapter.id) { mutableStateListOf<String>() }
    var lastRecordedText by remember(chapter.id) { mutableStateOf(chapter.content) }

    // Panels & Modes
    var focusMode by remember { mutableStateOf(false) }
    var showBibleSheet by remember { mutableStateOf(false) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showFindReplace by remember { mutableStateOf(false) }
    var showSprintBar by remember { mutableStateOf(false) }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var saveLabel by remember { mutableStateOf("تم الحفظ ✓") }

    // Find & Replace state
    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }

    // Writing Sprint Timer state
    var sprintDurationSec by remember { mutableIntStateOf(25 * 60) }
    var sprintRemainingSec by remember { mutableIntStateOf(25 * 60) }
    var sprintRunning by remember { mutableStateOf(false) }
    var sprintStartWords by remember { mutableIntStateOf(countWords(chapter.content)) }

    LaunchedEffect(sprintRunning) {
        while (sprintRunning && sprintRemainingSec > 0) {
            delay(1000L)
            sprintRemainingSec--
        }
        if (sprintRemainingSec == 0) {
            sprintRunning = false
        }
    }

    // Record periodic undo snapshots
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

    // Debounced Auto-Save
    LaunchedEffect(title, summary, contentField.text, status) {
        saveLabel = "جارٍ الحفظ..."
        delay(450)
        onSaveChapter(title, summary, contentField.text, status)
        saveLabel = "تم الحفظ تلقائياً ✓"
    }

    val canvasTheme = remember(settings.editorThemeId) { EditorCanvasTheme.fromId(settings.editorThemeId) }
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

    // Single-source-of-truth IME & system bar layout: writing area ALWAYS fills visible space above keyboard!
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasTheme.canvasColor)
            .systemBarsPadding()
            .imePadding()
    ) {
        // 1. Pro Editor Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface.copy(alpha = 0.7f))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    onSaveChapter(title, summary, contentField.text, status)
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = InkWhite)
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
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "تراجع",
                            tint = if (undoStack.isNotEmpty()) InkWhite else EditorialBorder,
                            modifier = Modifier.size(20.dp)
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
                        enabled = redoStack.isNotEmpty(),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Redo,
                            contentDescription = "إعادة",
                            tint = if (redoStack.isNotEmpty()) InkWhite else EditorialBorder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (!focusMode) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = GoldContainer,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                        onClick = { statusMenuExpanded = true }
                    ) {
                        Text(
                            text = status,
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = statusMenuExpanded,
                        onDismissRequest = { statusMenuExpanded = false },
                        containerColor = StudioSurfaceHigh
                    ) {
                        CHAPTER_STATUSES.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st, color = InkWhite) },
                                trailingIcon = {
                                    if (st == status) Icon(Icons.Rounded.Check, null, tint = GoldAccent)
                                },
                                onClick = {
                                    status = st
                                    statusMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!focusMode) {
                    IconButton(onClick = { showSprintBar = !showSprintBar }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = "مؤقت الكتابة",
                            tint = if (sprintRunning || showSprintBar) GoldAccent else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { showFindReplace = !showFindReplace }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.FindReplace,
                            contentDescription = "بحث واستبدال",
                            tint = if (showFindReplace) GoldAccent else InkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { showAppearanceSheet = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.FormatSize, contentDescription = "المظهر والخط", tint = InkWhite, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { showBibleSheet = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.Book, contentDescription = "مرجع الرواية", tint = GoldAccent, modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = { focusMode = !focusMode }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (focusMode) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                        contentDescription = "وضع التركيز",
                        tint = if (focusMode) GoldAccent else InkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 2. Writing Sprint Timer Bar
        AnimatedVisibility(visible = showSprintBar && !focusMode) {
            val mins = sprintRemainingSec / 60
            val secs = sprintRemainingSec % 60
            Surface(
                color = StudioSurface,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "+$sessionWordGain كلمة في هذه الجلسة",
                            color = EmeraldOk,
                            fontSize = 11.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(15, 25, 45).forEach { m ->
                            FilterChip(
                                selected = sprintDurationSec == m * 60,
                                onClick = {
                                    sprintRunning = false
                                    sprintDurationSec = m * 60
                                    sprintRemainingSec = m * 60
                                    sprintStartWords = wordCount
                                },
                                label = { Text("${m}د", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = GoldAccent,
                                    containerColor = ObsidianBg,
                                    labelColor = InkMuted
                                )
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!sprintRunning && sprintRemainingSec == sprintDurationSec) {
                                    sprintStartWords = wordCount
                                }
                                sprintRunning = !sprintRunning
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (sprintRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل/إيقاف",
                                tint = GoldAccent
                            )
                        }
                        IconButton(
                            onClick = {
                                sprintRunning = false
                                sprintRemainingSec = sprintDurationSec
                                sprintStartWords = wordCount
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة ضبط", tint = InkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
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
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = { findQuery = it },
                            placeholder = { Text("بحث في الفصل...", fontSize = 12.sp) },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$matchCount نتيجة",
                            color = if (matchCount > 0) GoldAccent else InkMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = { showFindReplace = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, null, tint = InkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = replaceQuery,
                            onValueChange = { replaceQuery = it },
                            placeholder = { Text("استبدال بـ...", fontSize = 12.sp) },
                            singleLine = true,
                            colors = editorialTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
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
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("استبدال الكل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Main Writing Area — fills exact visible space above keyboard & never clips text!
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Chapter Title & Summary Header
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = TextStyle(
                    color = canvasTheme.titleColor,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 32.sp,
                    textDirection = TextDirection.Rtl,
                    textAlign = TextAlign.Start
                ),
                cursorBrush = SolidColor(GoldAccent),
                decorationBox = { inner ->
                    if (title.isEmpty()) {
                        Text(
                            "عنوان الفصل...",
                            color = InkMuted.copy(alpha = 0.55f),
                            fontFamily = FontFamily.Serif,
                            fontSize = 23.sp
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
                        color = InkMuted,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textDirection = TextDirection.Rtl,
                        textAlign = TextAlign.Start
                    ),
                    cursorBrush = SolidColor(GoldAccent),
                    decorationBox = { inner ->
                        if (summary.isEmpty()) {
                            Text(
                                "ملخص سريع لأحداث الفصل (اختياري)...",
                                color = InkMuted.copy(alpha = 0.45f),
                                fontSize = 13.sp
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Clearly framed, unmistakable high-contrast Writing Sheet
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioSurface.copy(alpha = 0.55f),
                border = BorderStroke(
                    width = if (isBodyFocused) 1.5.dp else 1.dp,
                    color = if (isBodyFocused) GoldAccent.copy(alpha = 0.65f) else EditorialBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 280.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        runCatching { contentFocusRequester.requestFocus() }
                    }
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    if (!focusMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نص الفصل",
                                color = if (isBodyFocused) GoldAccent else InkMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$wordCount كلمة",
                                color = InkMuted,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = EditorialBorder.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(12.dp))
                    }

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
                        cursorBrush = SolidColor(GoldAccent),
                        decorationBox = { inner ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 220.dp)
                            ) {
                                if (contentField.text.isEmpty()) {
                                    Text(
                                        text = "اضغط هنا لبدء كتابة الفصل...\nكل كلمة تُحفظ تلقائياً في ميراكس استوديو.",
                                        color = InkMuted.copy(alpha = 0.6f),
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
                            .onFocusChanged { isBodyFocused = it.isFocused }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // 5. Bottom Arabic Literary Quick-Insert Bar + Status Bar (sits cleanly right above keyboard)
        if (!focusMode) {
            Surface(
                color = StudioSurfaceHigh,
                border = BorderStroke(0.5.dp, EditorialBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickInsertChip("« »") { insertAtCursor("«»", cursorBackOffset = 1) }
                    QuickInsertChip("— حوار") {
                        val prefix = if (contentField.text.isEmpty() || contentField.text.endsWith("\n")) "— " else "\n— "
                        insertAtCursor(prefix)
                    }
                    QuickInsertChip("…") { insertAtCursor("…") }
                    QuickInsertChip("،") { insertAtCursor("، ") }
                    QuickInsertChip("؛") { insertAtCursor("؛ ") }
                    QuickInsertChip("✦ فاصل مشهد") {
                        val prefix = if (contentField.text.isEmpty()) "✦  ✦  ✦\n\n" else "\n\n✦  ✦  ✦\n\n"
                        insertAtCursor(prefix)
                    }
                }
            }

            Surface(
                color = StudioSurface,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("$wordCount كلمة", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("$charCount حرف", color = InkMuted, fontSize = 12.sp)
                        Text("$readingMins د قراءة", color = InkMuted, fontSize = 12.sp)
                    }
                    Text(
                        text = saveLabel,
                        color = if (saveLabel.contains("✓")) EmeraldOk else InkMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Editor Appearance & Typography Sheet
    if (showAppearanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            containerColor = StudioSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("إعدادات مظهر المحرر والخط", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 17.sp)

                Text("أجواء خلفية الكتابة", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorCanvasTheme.entries.forEach { t ->
                        FilterChip(
                            selected = settings.editorThemeId == t.id,
                            onClick = { onUpdateSettings { it.copy(editorThemeId = t.id) } },
                            label = { Text(t.labelAr, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                Text("نوع الخط", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.editorUseSerif,
                        onClick = { onUpdateSettings { it.copy(editorUseSerif = true) } },
                        label = { Text("أدبي كلاسيكي (Serif)", fontFamily = FontFamily.Serif, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldAccent,
                            containerColor = ObsidianBg,
                            labelColor = InkMuted
                        )
                    )
                    FilterChip(
                        selected = !settings.editorUseSerif,
                        onClick = { onUpdateSettings { it.copy(editorUseSerif = false) } },
                        label = { Text("عصري واضح (Sans)", fontFamily = FontFamily.SansSerif, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldAccent,
                            containerColor = ObsidianBg,
                            labelColor = InkMuted
                        )
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("حجم الخط", color = InkMuted, fontSize = 12.sp)
                        Text("${settings.editorFontSizeSp.toInt()} pt", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = settings.editorFontSizeSp,
                        onValueChange = { v -> onUpdateSettings { it.copy(editorFontSizeSp = v) } },
                        valueRange = 14f..26f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("تباعد الأسطر", color = InkMuted, fontSize = 12.sp)
                        Text("%.2fx".format(settings.editorLineHeightMultiplier), color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = settings.editorLineHeightMultiplier,
                        onValueChange = { v -> onUpdateSettings { it.copy(editorLineHeightMultiplier = v) } },
                        valueRange = 1.4f..2.2f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                }
            }
        }
    }

    // In-Editor Story Bible Reference Sheet
    if (showBibleSheet) {
        var bibleTab by remember { mutableIntStateOf(0) }
        ModalBottomSheet(
            onDismissRequest = { showBibleSheet = false },
            containerColor = StudioSurface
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("مرجع الرواية السريع", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    TextButton(onClick = { showBibleSheet = false }) {
                        Text("إغلاق", color = InkMuted)
                    }
                }

                TabRow(
                    selectedTabIndex = bibleTab,
                    containerColor = StudioSurface,
                    contentColor = GoldAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[bibleTab]),
                            color = GoldAccent
                        )
                    }
                ) {
                    listOf("الشخصيات", "العالم", "الحبكة").forEachIndexed { idx, label ->
                        Tab(
                            selected = bibleTab == idx,
                            onClick = { bibleTab = idx },
                            text = { Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                            selectedContentColor = GoldAccent,
                            unselectedContentColor = InkMuted
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (bibleTab) {
                        0 -> {
                            if (novel.characters.isEmpty()) {
                                item { Text("لا توجد شخصيات مضافة.", color = InkMuted, fontSize = 13.sp) }
                            } else {
                                items(novel.characters) { c ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ObsidianBg,
                                        border = BorderStroke(1.dp, EditorialBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("${c.name} (${c.role})", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            if (c.motivation.isNotBlank()) Text("الدافع: ${c.motivation}", color = InkWhite, fontSize = 12.sp)
                                            if (c.relationships.isNotBlank()) Text("العلاقات: ${c.relationships}", color = SkyInfo, fontSize = 12.sp)
                                            if (c.notes.isNotBlank()) Text(c.notes, color = InkMuted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            if (novel.worldEntries.isEmpty()) {
                                item { Text("لا توجد عناصر لبناء العالم.", color = InkMuted, fontSize = 13.sp) }
                            } else {
                                items(novel.worldEntries) { e ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ObsidianBg,
                                        border = BorderStroke(1.dp, EditorialBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(e.category, color = SkyInfo, fontSize = 11.sp)
                                            Text(e.title, color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            if (e.description.isNotBlank()) Text(e.description, color = InkMuted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            if (novel.plotNotes.isEmpty()) {
                                item { Text("لا توجد ملاحظات حبكة.", color = InkMuted, fontSize = 13.sp) }
                            } else {
                                items(novel.plotNotes) { n ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ObsidianBg,
                                        border = BorderStroke(1.dp, EditorialBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(n.arcStage, color = GoldAccent, fontSize = 11.sp)
                                            Text(n.title, color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            if (n.details.isNotBlank()) Text(n.details, color = InkMuted, fontSize = 12.sp)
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
}

@Composable
private fun QuickInsertChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = ObsidianBg,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            color = InkWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
