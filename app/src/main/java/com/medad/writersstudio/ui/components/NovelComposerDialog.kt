package com.medad.writersstudio.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CoverPreset
import com.medad.writersstudio.data.NOVEL_GENRES
import com.medad.writersstudio.data.NOVEL_STATUSES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.countWords
import com.medad.writersstudio.data.estimateBookPages
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch
import java.io.File

private val COMPOSER_STEPS = listOf("الهوية", "الغلاف", "الخطة")

private val WORD_TARGET_PRESETS = listOf(
    20000 to "قصة طويلة",
    40000 to "نوفيلا",
    80000 to "رواية كاملة",
    150000 to "ملحمة"
)

/**
 * Manuscript Composer (v3.5 — Arabic Literary Press).
 * A three-step book-making flow instead of a stacked form:
 *  1. Identity  — type directly on a printed title page.
 *  2. Cover     — pick from a shelf of real miniature covers or upload artwork, flat or 3D.
 *  3. Plan      — a library catalog card, genre, status, word target and back-cover blurb.
 * Same public signature as before, so every call site keeps working.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovelEditorDialog(
    existingNovel: Novel? = null,
    onImportCover: suspend (android.net.Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val colors = MiraxTheme.colors
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isEditing = existingNovel != null

    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf(existingNovel?.title ?: "") }
    var subtitle by remember { mutableStateOf(existingNovel?.subtitle ?: "") }
    var author by remember { mutableStateOf(existingNovel?.author ?: "") }
    var genre by remember { mutableStateOf(existingNovel?.genre ?: NOVEL_GENRES.first()) }
    var synopsis by remember { mutableStateOf(existingNovel?.synopsis ?: "") }
    var status by remember { mutableStateOf(existingNovel?.status ?: NOVEL_STATUSES.first()) }
    var targetWordsText by remember { mutableStateOf((existingNovel?.targetWordCount ?: 50000).toString()) }
    var coverImagePath by remember { mutableStateOf(existingNovel?.coverImagePath) }
    var coverPresetId by remember { mutableStateOf(existingNovel?.coverPresetId ?: CoverPreset.MIDNIGHT_GOLD.id) }
    var coverIs3D by remember { mutableStateOf(existingNovel?.coverIs3D ?: false) }

    val canProceed = title.isNotBlank()
    val isLastStep = step == COMPOSER_STEPS.lastIndex

    val scope = rememberCoroutineScope()
    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportCover(uri)
                if (savedPath != null) coverImagePath = savedPath
            }
        }
    }

    fun submit() {
        if (!canProceed) return
        onSave(
            title.trim(),
            subtitle.trim(),
            author.trim(),
            genre,
            synopsis.trim(),
            status,
            targetWordsText.toIntOrNull()?.takeIf { it > 0 } ?: 50000,
            coverImagePath,
            coverPresetId,
            coverIs3D
        )
    }

    Dialog(
        onDismissRequest = { if (step > 0) step-- else onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.canvas
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                // ── Top bar ──────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "إغلاق دون حفظ",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEditing) "تحرير المخطوطة" else "مخطوطة جديدة",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "الخطوة ${step + 1} من ${COMPOSER_STEPS.size}  ·  ${COMPOSER_STEPS[step]}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                    }
                    if (isEditing) {
                        TextButton(
                            onClick = { submit() },
                            enabled = canProceed,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                "حفظ",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (canProceed) colors.ribbon else colors.inkSecondary
                            )
                        }
                    }
                }

                // ── Step rail ────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    COMPOSER_STEPS.forEachIndexed { index, label ->
                        val reached = index <= step
                        val reachable = index == 0 || canProceed
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = reachable, role = Role.Tab) { step = index }
                                .semantics { selected = index == step }
                                .heightIn(min = 48.dp)
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (index == step) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (reached) colors.inkPrimary else colors.inkSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (reached) colors.ribbon else colors.hairline)
                            )
                        }
                    }
                }

                // ── Step content ─────────────────────────────────────────
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val forward = targetState > initialState
                        val dir = if (isRtl) -1 else 1
                        (slideInHorizontally(tween(220)) { w -> (if (forward) w else -w) * dir / 8 } +
                            fadeIn(tween(220))) togetherWith fadeOut(tween(120))
                    },
                    label = "composerStep",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { current ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (current) {
                            0 -> IdentityStep(
                                title = title,
                                onTitle = { title = it },
                                subtitle = subtitle,
                                onSubtitle = { subtitle = it },
                                author = author,
                                onAuthor = { author = it }
                            )

                            1 -> CoverStep(
                                title = title,
                                subtitle = subtitle,
                                author = author,
                                genre = genre,
                                coverImagePath = coverImagePath,
                                coverPresetId = coverPresetId,
                                coverIs3D = coverIs3D,
                                onPickImage = { coverPicker.launch("image/*") },
                                onRemoveImage = { coverImagePath = null },
                                onSelectPreset = {
                                    coverImagePath = null
                                    coverPresetId = it
                                },
                                onToggle3D = { coverIs3D = it }
                            )

                            else -> PlanStep(
                                title = title,
                                subtitle = subtitle,
                                author = author,
                                genre = genre,
                                onGenre = { genre = it },
                                status = status,
                                onStatus = { status = it },
                                targetWordsText = targetWordsText,
                                onTargetWords = { targetWordsText = it.filter { ch -> ch.isDigit() }.take(7) },
                                synopsis = synopsis,
                                onSynopsis = { synopsis = it },
                                coverImagePath = coverImagePath,
                                coverPresetId = coverPresetId,
                                coverIs3D = coverIs3D
                            )
                        }
                    }
                }

                // ── Action bar ───────────────────────────────────────────
                Surface(
                    color = colors.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = colors.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                    OutlinedButton(
                        onClick = { if (step > 0) step-- else onDismiss() },
                        border = BorderStroke(1.dp, colors.hairline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        if (step > 0) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = null,
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(MiraxIconSize.Sm)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (step > 0) "السابق" else "إلغاء",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary
                        )
                    }
                    Button(
                        onClick = { if (isLastStep) submit() else step++ },
                        enabled = canProceed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.ribbon,
                            contentColor = colors.onRibbon,
                            disabledContainerColor = colors.hairline,
                            disabledContentColor = colors.inkSecondary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                    ) {
                        Text(
                            text = when {
                                !isLastStep -> "التالي: ${COMPOSER_STEPS[step + 1]}"
                                isEditing -> "حفظ التعديلات"
                                else -> "إنشاء الرواية"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastStep) Icons.Outlined.Check else Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(MiraxIconSize.Sm)
                        )
                    }
                }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════
// Step 1 — Title page
// ═══════════════════════════════════════════════════════════════════════

@Composable
private fun IdentityStep(
    title: String,
    onTitle: (String) -> Unit,
    subtitle: String,
    onSubtitle: (String) -> Unit,
    author: String,
    onAuthor: (String) -> Unit
) {
    val colors = MiraxTheme.colors

    Text(
        text = "اكتب على صفحة العنوان مباشرةً كما ستظهر في الكتاب المطبوع.",
        style = MaterialTheme.typography.bodyMedium,
        color = colors.inkSecondary
    )

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "صفحة العنوان",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )

            TitlePageField(
                value = title,
                onValueChange = onTitle,
                placeholder = "عنوان الرواية",
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                accessibleLabel = "عنوان الرواية",
                singleLine = false
            )

            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(2.dp)
                    .background(colors.ribbon)
            )

            TitlePageField(
                value = subtitle,
                onValueChange = onSubtitle,
                placeholder = "عنوان فرعي أو اسم السلسلة",
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                accessibleLabel = "العنوان الفرعي (اختياري)"
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "بقلم",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
            TitlePageField(
                value = author,
                onValueChange = onAuthor,
                placeholder = "اسم المؤلف",
                textStyle = MaterialTheme.typography.titleMedium,
                accessibleLabel = "اسم المؤلف",
                imeAction = ImeAction.Done
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "ميراكس استوديو",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
        }
    }

    if (title.isBlank()) {
        Text(
            text = "العنوان هو الحقل الوحيد المطلوب للمتابعة، وكل ما عداه يمكن تعديله لاحقاً.",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary
        )
    }
}

@Composable
private fun TitlePageField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    accessibleLabel: String,
    singleLine: Boolean = true,
    imeAction: ImeAction = ImeAction.Next
) {
    val colors = MiraxTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val style = textStyle.copy(color = colors.inkPrimary, textAlign = TextAlign.Center)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = style,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        cursorBrush = SolidColor(colors.ribbon),
        interactionSource = interaction,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = accessibleLabel },
        decorationBox = { inner ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = style.copy(color = colors.inkSecondary.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    inner()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (focused) 1.5.dp else 1.dp)
                        .background(if (focused) colors.ribbon else colors.hairline)
                )
            }
        }
    )
}

// ═══════════════════════════════════════════════════════════════════════
// Step 2 — Cover shelf
// ═══════════════════════════════════════════════════════════════════════

@Composable
private fun CoverStep(
    title: String,
    subtitle: String,
    author: String,
    genre: String,
    coverImagePath: String?,
    coverPresetId: String,
    coverIs3D: Boolean,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggle3D: (Boolean) -> Unit
) {
    val colors = MiraxTheme.colors
    val customFile = remember(coverImagePath) { coverImagePath?.let { File(it) }?.takeIf { it.exists() } }

    // Live hero preview
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BookCoverArt(
            title = title,
            subtitle = subtitle,
            author = author,
            genre = genre,
            coverImagePath = coverImagePath,
            coverPresetId = coverPresetId,
            is3D = coverIs3D,
            interactive3D = true,
            modifier = Modifier.width(if (coverIs3D) 168.dp else 156.dp)
        )
        Text(
            text = if (coverIs3D) "اسحب الكتاب أفقياً لتدويره" else "معاينة الغلاف كما سيظهر على الرف",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary
        )
    }

    ComposerSegmented(
        options = listOf("غلاف مسطّح", "مجلّد ثلاثي الأبعاد"),
        selectedIndex = if (coverIs3D) 1 else 0,
        onSelect = { onToggle3D(it == 1) },
        accessibleGroupLabel = "شكل الغلاف"
    )

    ComposerSectionLabel(
        title = "رف الأغلفة",
        hint = "ارفع غلافك الخاص أو اختر أحد أغلفة المطبعة."
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Custom artwork slot (always first on the shelf)
        CoverShelfSlot(
            label = if (customFile != null) "غلافك" else "رفع صورة",
            selected = customFile != null,
            accessibleLabel = if (customFile != null) "غلافك المخصص، اضغط للتغيير" else "رفع صورة غلاف من المعرض",
            onClick = onPickImage
        ) {
            if (customFile != null) {
                AsyncImage(
                    model = customFile,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surface),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = colors.ribbon,
                        modifier = Modifier.size(MiraxIconSize.Md)
                    )
                }
            }
        }

        CoverPreset.entries.forEach { preset ->
            CoverShelfSlot(
                label = preset.labelAr,
                selected = customFile == null && coverPresetId == preset.id,
                accessibleLabel = "غلاف ${preset.labelAr}",
                onClick = { onSelectPreset(preset.id) }
            ) {
                BookCoverArt(
                    title = title.ifBlank { "عنوان" },
                    author = author,
                    genre = genre,
                    coverImagePath = null,
                    coverPresetId = preset.id,
                    compact = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (customFile != null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onPickImage,
                border = BorderStroke(1.dp, colors.ribbon),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تغيير الصورة", style = MaterialTheme.typography.labelLarge, color = colors.ribbon)
            }
            OutlinedButton(
                onClick = onRemoveImage,
                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إزالة", style = MaterialTheme.typography.labelLarge, color = colors.danger)
            }
        }
    }
}

@Composable
private fun CoverShelfSlot(
    label: String,
    selected: Boolean,
    accessibleLabel: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = MiraxTheme.colors
    Column(
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                contentDescription = accessibleLabel
            }
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) colors.ribbon else colors.hairline,
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(3.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            content()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.ribbon else colors.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════
// Step 3 — Catalog card & writing plan
// ═══════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanStep(
    title: String,
    subtitle: String,
    author: String,
    genre: String,
    onGenre: (String) -> Unit,
    status: String,
    onStatus: (String) -> Unit,
    targetWordsText: String,
    onTargetWords: (String) -> Unit,
    synopsis: String,
    onSynopsis: (String) -> Unit,
    coverImagePath: String?,
    coverPresetId: String,
    coverIs3D: Boolean
) {
    val colors = MiraxTheme.colors
    val targetWords = targetWordsText.toIntOrNull() ?: 0
    val synopsisWords = remember(synopsis) { countWords(synopsis) }

    // Library catalog card — the manuscript summarised as it will sit in the library
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverArt(
                title = title,
                subtitle = subtitle,
                author = author,
                genre = genre,
                coverImagePath = coverImagePath,
                coverPresetId = coverPresetId,
                compact = true,
                is3D = coverIs3D,
                modifier = Modifier.width(60.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text("بطاقة الفهرسة", style = MaterialTheme.typography.labelMedium, color = colors.ribbon)
                Text(
                    text = title.ifBlank { "بدون عنوان" },
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    color = colors.inkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (author.isNotBlank()) {
                    Text("بقلم $author", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary, maxLines = 1)
                }
                Text(
                    text = "$genre  ·  $status",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    ComposerSectionLabel(title = "التصنيف الأدبي")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        NOVEL_GENRES.forEach { g ->
            FilterChip(
                selected = genre == g,
                onClick = { onGenre(g) },
                label = { Text(g, style = MaterialTheme.typography.labelLarge) },
                shape = RoundedCornerShape(8.dp),
                colors = editorialChipColors(),
                modifier = Modifier.heightIn(min = 40.dp)
            )
        }
    }

    ComposerSectionLabel(title = "حالة المخطوطة")
    ComposerSegmented(
        options = NOVEL_STATUSES,
        selectedIndex = NOVEL_STATUSES.indexOf(status).coerceAtLeast(0),
        onSelect = { onStatus(NOVEL_STATUSES[it]) },
        accessibleGroupLabel = "حالة المخطوطة"
    )

    // Word target with derived print metrics
    ComposerSectionLabel(title = "هدف الكلمات")
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "%,d".format(targetWords),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Serif,
                    color = colors.inkPrimary
                )
                Text(
                    text = "كلمة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            if (targetWords > 0) {
                val hours = (estimateReadingMinutes(targetWords) / 60).coerceAtLeast(1)
                Text(
                    text = "نحو ${estimateBookPages(targetWords)} صفحة مطبوعة  ·  قرابة $hours ساعة قراءة",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WORD_TARGET_PRESETS.forEach { (words, name) ->
                    FilterChip(
                        selected = targetWords == words,
                        onClick = { onTargetWords(words.toString()) },
                        label = {
                            Text(
                                "$name · ${words / 1000} ألف",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = editorialChipColors(),
                        modifier = Modifier.heightIn(min = 40.dp)
                    )
                }
            }
            OutlinedTextField(
                value = targetWordsText,
                onValueChange = onTargetWords,
                label = { Text("رقم مخصّص") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                colors = editorialTextFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    ComposerSectionLabel(
        title = "نص الغلاف الخلفي",
        hint = "النبذة التي تُغري القارئ بفتح الكتاب."
    )
    OutlinedTextField(
        value = synopsis,
        onValueChange = onSynopsis,
        placeholder = { Text("في مدينةٍ لا تنام، تكتشف…", color = colors.inkSecondary.copy(alpha = 0.6f)) },
        minLines = 4,
        maxLines = 8,
        supportingText = {
            Text(
                text = if (synopsisWords == 0) "اختياري" else "$synopsisWords كلمة",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
        },
        colors = editorialTextFieldColors(),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

// ═══════════════════════════════════════════════════════════════════════
// Shared composer primitives
// ═══════════════════════════════════════════════════════════════════════

@Composable
private fun ComposerSectionLabel(title: String, hint: String? = null) {
    val colors = MiraxTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        }
    }
}

@Composable
private fun ComposerSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    accessibleGroupLabel: String
) {
    val colors = MiraxTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
            .padding(3.dp)
            .semantics { contentDescription = accessibleGroupLabel },
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) colors.ribbonSoft else colors.surface)
                    .clickable { onSelect(index) }
                    .semantics {
                        role = Role.RadioButton
                        selected = isSelected
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) colors.ribbon else colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}
