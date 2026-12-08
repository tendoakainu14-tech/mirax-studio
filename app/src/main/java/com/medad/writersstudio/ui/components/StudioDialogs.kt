package com.medad.writersstudio.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CHARACTER_ROLES
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.CoverPreset
import com.medad.writersstudio.data.MAGIC_POWER_SYSTEMS
import com.medad.writersstudio.data.NOVEL_GENRES
import com.medad.writersstudio.data.NOVEL_STATUSES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PLOT_STAGES
import com.medad.writersstudio.data.POWER_AFFINITIES
import com.medad.writersstudio.data.POWER_RANKS
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.WORLD_CATEGORIES
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.WorldMapPin
import com.medad.writersstudio.data.estimateBookPages
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@Composable
fun editorialTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MiraxTheme.colors.ribbon,
    unfocusedBorderColor = MiraxTheme.colors.hairline,
    focusedLabelColor = MiraxTheme.colors.ribbon,
    unfocusedLabelColor = MiraxTheme.colors.inkSecondary,
    cursorColor = MiraxTheme.colors.ribbon,
    focusedTextColor = MiraxTheme.colors.inkPrimary,
    unfocusedTextColor = MiraxTheme.colors.inkPrimary,
    focusedContainerColor = MiraxTheme.colors.canvas,
    unfocusedContainerColor = MiraxTheme.colors.canvas
)

@Composable
fun editorialChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MiraxTheme.colors.ribbonSoft,
    selectedLabelColor = MiraxTheme.colors.ribbon,
    containerColor = MiraxTheme.colors.canvas,
    labelColor = MiraxTheme.colors.inkSecondary
)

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

    val scope = rememberCoroutineScope()
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportCover(uri)
                if (savedPath != null) coverImagePath = savedPath
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingNovel == null) "مخطوطة جديدة" else "تحرير بيانات الرواية والغلاف",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary, modifier = Modifier.size(MiraxIconSize.Md))
                    }
                }

                HorizontalDivider(color = colors.hairline)
                Spacer(modifier = Modifier.height(16.dp))

                // Cover Studio Preview (supports live interactive 3D drag tilt!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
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
                            modifier = Modifier.width(104.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("استوديو الغلاف", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = BorderStroke(1.dp, colors.hairline),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("صورة من المعرض", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                            }

                            if (coverImagePath != null) {
                                TextButton(
                                    onClick = { coverImagePath = null },
                                    modifier = Modifier.align(Alignment.Start)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استخدام غلاف مطبعي", style = MaterialTheme.typography.labelMedium, color = colors.danger)
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                CoverPreset.entries.forEach { preset ->
                                    val selected = coverImagePath == null && coverPresetId == preset.id
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(preset.topColor, preset.bottomColor)))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) colors.ribbon else colors.hairline,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                coverImagePath = null
                                                coverPresetId = preset.id
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Outlined.Check,
                                                contentDescription = preset.labelAr,
                                                tint = if (preset.isLightCover) Color(0xFF171614) else Color(0xFFF5F1EA),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.hairline)

                    // 3D Hardcover Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("غلاف ثلاثي الأبعاد (3D)", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                            Text(
                                text = if (coverIs3D) "اسحب الغلاف أفقياً لمعاينة المنظور ثلاثي الأبعاد" else "عرض الكتاب بتجسيم ثلاثي الأبعاد وحواف أوراق",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                        Switch(
                            checked = coverIs3D,
                            onCheckedChange = { coverIs3D = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onRibbon,
                                checkedTrackColor = colors.ribbon
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الرواية") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("عنوان فرعي أو اسم السلسلة (اختياري)") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("اسم المؤلف") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetWordsText,
                        onValueChange = { targetWordsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("هدف الكلمات") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.width(124.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("التصنيف الأدبي", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NOVEL_GENRES.forEach { g ->
                        FilterChip(
                            selected = genre == g,
                            onClick = { genre = g },
                            label = { Text(g, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("حالة المخطوطة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NOVEL_STATUSES.forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("نبذة عن الرواية") },
                    minLines = 3,
                    maxLines = 5,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("إلغاء", style = MaterialTheme.typography.labelLarge, color = colors.inkSecondary)
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    title,
                                    subtitle,
                                    author,
                                    genre,
                                    synopsis,
                                    status,
                                    targetWordsText.toIntOrNull() ?: 50000,
                                    coverImagePath,
                                    coverPresetId,
                                    coverIs3D
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.ribbon,
                            contentColor = colors.onRibbon
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.3f).height(48.dp)
                    ) {
                        Text(
                            text = if (existingNovel == null) "إنشاء الرواية" else "حفظ التعديلات",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterEditorDialog(
    existing: CharacterCard? = null,
    onImportAvatar: suspend (android.net.Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val colors = MiraxTheme.colors
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var role by remember { mutableStateOf(existing?.role ?: CHARACTER_ROLES.first()) }
    var appearance by remember { mutableStateOf(existing?.ageOrAppearance ?: "") }
    var motivation by remember { mutableStateOf(existing?.motivation ?: "") }
    var relationships by remember { mutableStateOf(existing?.relationships ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var avatarPath by remember { mutableStateOf(existing?.avatarPath) }

    // Magic & Power System State
    val initialSystem = existing?.magicSystem?.takeIf { it.isNotBlank() } ?: MAGIC_POWER_SYSTEMS.first()
    val isPredefined = MAGIC_POWER_SYSTEMS.contains(initialSystem)
    var selectedMagicOption by remember {
        mutableStateOf(if (isPredefined) initialSystem else "نظام مخصّص")
    }
    var customMagicSystem by remember {
        mutableStateOf(if (isPredefined) "" else initialSystem)
    }
    var powerAffinity by remember { mutableStateOf(existing?.powerAffinity ?: "") }
    var powerRank by remember { mutableStateOf(existing?.powerRank ?: "") }
    var powerLevel by remember { mutableFloatStateOf((existing?.powerLevel ?: 0).toFloat()) }
    var signatureAbilities by remember { mutableStateOf(existing?.signatureAbilities ?: "") }
    var powerWeakness by remember { mutableStateOf(existing?.powerWeakness ?: "") }

    val scope = rememberCoroutineScope()
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onImportAvatar(uri)
                if (saved != null) avatarPath = saved
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existing == null) "ملف شخصية جديدة" else "تحرير ملف الشخصية",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary)
                    }
                }
                HorizontalDivider(color = colors.hairline)
                Spacer(modifier = Modifier.height(14.dp))

                // Dossier Portrait Picker
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.clickable {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        DossierPortraitPlate(name = name, avatarPath = avatarPath, sizeDp = 60)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        TextButton(
                            onClick = {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (avatarPath == null) "اختيار صورة للشخصية" else "تغيير الصورة",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.ribbon
                            )
                        }
                        if (avatarPath != null) {
                            TextButton(onClick = { avatarPath = null }) {
                                Text("إزالة الصورة", style = MaterialTheme.typography.labelMedium, color = colors.danger)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الشخصية") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("الدور الدرامي", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CHARACTER_ROLES.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = appearance,
                    onValueChange = { appearance = it },
                    label = { Text("العمر والمظهر الخارجي") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it },
                    label = { Text("الدافع والهدف الرئيسي") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.hairline)
                Spacer(modifier = Modifier.height(14.dp))

                // === Magic & Power System Section ===
                Text("نظام القوة والسحر (Power System)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "اختر نظام السحر أو الطاقة الذي تعتمد عليه الشخصية (بما فيها المانا والأنظمة الشهيرة).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MAGIC_POWER_SYSTEMS.forEach { sys ->
                        FilterChip(
                            selected = selectedMagicOption == sys,
                            onClick = {
                                selectedMagicOption = sys
                                if (sys != "بدون سحر" && powerLevel == 0f) {
                                    powerLevel = 60f
                                }
                            },
                            label = { Text(sys, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                if (selectedMagicOption == "نظام مخصّص") {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customMagicSystem,
                        onValueChange = { customMagicSystem = it },
                        label = { Text("اسم نظام السحر أو القوة المخصّص") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (selectedMagicOption != "بدون سحر") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("العنصر أو الانتماء (Affinity)", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        POWER_AFFINITIES.forEach { aff ->
                            FilterChip(
                                selected = powerAffinity == aff,
                                onClick = { powerAffinity = if (powerAffinity == aff) "" else aff },
                                label = { Text(aff, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(8.dp),
                                colors = editorialChipColors()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = powerAffinity,
                        onValueChange = { powerAffinity = it },
                        label = { Text("أو اكتب انتماءً / عنصراً مخصّصاً") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("الرتبة أو المستوى", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        POWER_RANKS.forEach { rk ->
                            FilterChip(
                                selected = powerRank == rk,
                                onClick = { powerRank = if (powerRank == rk) "" else rk },
                                label = { Text(rk, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(8.dp),
                                colors = editorialChipColors()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("مقياس القوة / التحكم", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        Text("${powerLevel.roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = colors.cobalt)
                    }
                    Slider(
                        value = powerLevel,
                        onValueChange = { powerLevel = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = colors.cobalt, activeTrackColor = colors.cobalt)
                    )

                    OutlinedTextField(
                        value = signatureAbilities,
                        onValueChange = { signatureAbilities = it },
                        label = { Text("التعاويذ والقدرات المميّزة") },
                        minLines = 2,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = powerWeakness,
                        onValueChange = { powerWeakness = it },
                        label = { Text("ثمن القوة أو نقطة الضعف") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.hairline)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = relationships,
                    onValueChange = { relationships = it },
                    label = { Text("ملاحظات عامة عن العلاقات") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("سمات وملاحظات نفسية") },
                    minLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val resolvedMagic = when (selectedMagicOption) {
                                    "بدون سحر" -> ""
                                    "نظام مخصّص" -> customMagicSystem.trim()
                                    else -> selectedMagicOption
                                }
                                onSave(
                                    name,
                                    role,
                                    appearance,
                                    motivation,
                                    relationships,
                                    notes,
                                    avatarPath,
                                    resolvedMagic,
                                    if (resolvedMagic.isEmpty()) "" else powerAffinity,
                                    if (resolvedMagic.isEmpty()) "" else powerRank,
                                    if (resolvedMagic.isEmpty()) 0 else powerLevel.roundToInt(),
                                    if (resolvedMagic.isEmpty()) "" else signatureAbilities,
                                    if (resolvedMagic.isEmpty()) "" else powerWeakness
                                )
                            }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f).height(48.dp)
                    ) { Text("حفظ ملف الشخصية", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun WorldEntryDialog(
    existing: WorldEntry? = null,
    onImportImage: suspend (android.net.Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, description: String, imagePath: String?) -> Unit
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: WORLD_CATEGORIES.first()) }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var imagePath by remember { mutableStateOf(existing?.imagePath) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportImage(uri)
                if (path != null) imagePath = path
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (existing == null) "مدخل جديد لبناء العالم" else "تحرير مدخل العالم",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Optional Visual Reference Image
                val imgFile = remember(imagePath) { imagePath?.let { File(it) }?.takeIf { it.exists() } }
                if (imgFile != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                                .clickable { imagePicker.launch("image/*") }
                        ) {
                            AsyncImage(
                                model = imgFile,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { imagePicker.launch("image/*") },
                                border = BorderStroke(1.dp, colors.ribbon),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تغيير الصورة", style = MaterialTheme.typography.labelLarge, color = colors.ribbon)
                            }
                            OutlinedButton(
                                onClick = { imagePath = null },
                                border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إزالة", style = MaterialTheme.typography.labelLarge, color = colors.danger)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    OutlinedButton(
                        onClick = { imagePicker.launch("image/*") },
                        border = BorderStroke(1.dp, colors.hairline),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إرفاق صورة للمكان أو العنصر (اختياري)", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("العنوان (مدينة، نظام، فصيل...)") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("التصنيف", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WORLD_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("التفاصيل والقواعد") },
                    minLines = 4,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, category, description, imagePath) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("حفظ", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun WorldMapPinDialog(
    existing: WorldMapPin? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, category: String) -> Unit
) {
    val colors = MiraxTheme.colors
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: WORLD_CATEGORIES.first()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existing == null) "إضافة موقع على الخريطة" else "تعديل الموقع",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الموقع (قلعة، ميناء، مملكة...)") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("التصنيف", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WORLD_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("وصف مختصر للموقع") },
                    minLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, note, category) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("تثبيت الموقع", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun PlotNoteDialog(
    existing: PlotNote? = null,
    onImportImage: suspend (android.net.Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        stage: String,
        timelineLabel: String,
        details: String,
        imagePath: String?,
        tensionLevel: Int,
        isResolved: Boolean
    ) -> Unit
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var stage by remember { mutableStateOf(existing?.arcStage ?: PLOT_STAGES.first()) }
    var timelineLabel by remember { mutableStateOf(existing?.timelineLabel ?: "") }
    var details by remember { mutableStateOf(existing?.details ?: "") }
    var imagePath by remember { mutableStateOf(existing?.imagePath) }
    var tensionLevel by remember { mutableIntStateOf(existing?.tensionLevel ?: 3) }
    val isResolved = existing?.isResolved ?: false

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportImage(uri)
                if (path != null) imagePath = path
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (existing == null) "حدث جديد على خط الحبكة" else "تحرير الحدث",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Optional Event Photo / Moodboard Scene Image
                val imgFile = imagePath?.let { File(it) }?.takeIf { it.exists() }
                if (imgFile != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, colors.hairline, RoundedCornerShape(10.dp))
                    ) {
                        AsyncImage(
                            model = imgFile,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth()
                        )
                        IconButton(
                            onClick = { imagePath = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(colors.canvas.copy(alpha = 0.8f))
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "إزالة الصورة", tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        border = BorderStroke(1.dp, colors.hairline),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة صورة مرجعية للحدث (اختياري)", style = MaterialTheme.typography.labelLarge, color = colors.inkPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الحدث أو التحول") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = timelineLabel,
                    onValueChange = { timelineLabel = it },
                    label = { Text("الزمن أو الفصل (مثلاً: الفصل 3 — شتاء 1924)") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("المرحلة الدرامية", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PLOT_STAGES.forEach { st ->
                        FilterChip(
                            selected = stage == st,
                            onClick = { stage = st },
                            label = { Text(st, style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("مستوى التوتر الدرامي على الخط (1 هادئ — 5 ذروة)", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { lvl ->
                        FilterChip(
                            selected = tensionLevel == lvl,
                            onClick = { tensionLevel = lvl },
                            label = { Text("$lvl", style = MaterialTheme.typography.labelLarge) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("تفاصيل المشهد والنتائج") },
                    minLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, stage, timelineLabel, details, imagePath, tensionLevel, isResolved)
                            }
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("حفظ", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun DailyGoalDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val colors = MiraxTheme.colors
    var goalText by remember { mutableStateOf(currentGoal.toString()) }
    val presets = listOf(500, 1000, 1500, 2000, 3000)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("الهدف اليومي للكتابة", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                Text("حدّد عدد الكلمات التي تستهدف كتابتها يومياً.", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { p ->
                        FilterChip(
                            selected = goalText == p.toString(),
                            onClick = { goalText = p.toString() },
                            label = { Text("%,d".format(p), style = MaterialTheme.typography.labelMedium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = editorialChipColors()
                        )
                    }
                }

                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { c -> c.isDigit() } },
                    label = { Text("عدد كلمات مخصّص") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            val parsed = (goalText.toIntOrNull() ?: currentGoal).coerceIn(100, 50000)
                            onSave(parsed)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("حفظ الهدف", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovelAnalyticsSheet(
    novel: Novel,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    val sortedChapters = remember(novel.chapters) { novel.chapters.sortedBy { it.orderIndex } }
    val totalWords = novel.totalWordCount
    val avgPerChapter = if (sortedChapters.isEmpty()) 0 else totalWords / sortedChapters.size
    val pages = estimateBookPages(totalWords)
    val readMins = estimateReadingMinutes(totalWords)
    val maxChapterWords = (sortedChapters.maxOfOrNull { it.wordCount } ?: 1).coerceAtLeast(1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.BarChart, contentDescription = null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Md))
                Text("إحصائيات المخطوطة", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
            }

            HorizontalDivider(color = colors.hairline)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AnalyticsMetricBox("%,d".format(totalWords), "إجمالي الكلمات", colors.inkPrimary, Modifier.weight(1f))
                AnalyticsMetricBox("$pages صفحة", "تقدير الصفحات المطبوعة", colors.cobalt, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AnalyticsMetricBox("$readMins دقيقة", "زمن القراءة", colors.inkPrimary, Modifier.weight(1f))
                AnalyticsMetricBox("${novel.completedChaptersCount} من ${sortedChapters.size}", "الفصول المكتملة", colors.sage, Modifier.weight(1f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("إيقاع الكلمات عبر الفصول", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text("المتوسط: %,d".format(avgPerChapter), style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                }

                if (sortedChapters.isEmpty()) {
                    Text("أضف فصولاً لعرض التوزيع.", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                } else {
                    sortedChapters.forEachIndexed { idx, ch ->
                        val frac = (ch.wordCount.toFloat() / maxChapterWords.toFloat()).coerceIn(0.04f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${idx + 1}. ${ch.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("%,d كلمة".format(ch.wordCount), style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.surface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.ribbon)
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
private fun AnalyticsMetricBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        }
    }
}
