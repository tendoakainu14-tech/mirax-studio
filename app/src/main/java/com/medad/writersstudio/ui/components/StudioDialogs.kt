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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CHARACTER_ROLES
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.CoverPreset
import com.medad.writersstudio.data.NOVEL_GENRES
import com.medad.writersstudio.data.NOVEL_STATUSES
import com.medad.writersstudio.data.Novel
import com.medad.writersstudio.data.PLOT_STAGES
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.WORLD_CATEGORIES
import com.medad.writersstudio.data.WorldEntry
import com.medad.writersstudio.data.estimateBookPages
import com.medad.writersstudio.data.estimateReadingMinutes
import com.medad.writersstudio.ui.theme.CrimsonAlert
import com.medad.writersstudio.ui.theme.EditorialBorder
import com.medad.writersstudio.ui.theme.EmeraldOk
import com.medad.writersstudio.ui.theme.GoldAccent
import com.medad.writersstudio.ui.theme.GoldContainer
import com.medad.writersstudio.ui.theme.GoldDeep
import com.medad.writersstudio.ui.theme.InkMuted
import com.medad.writersstudio.ui.theme.InkWhite
import com.medad.writersstudio.ui.theme.ObsidianBg
import com.medad.writersstudio.ui.theme.SkyInfo
import com.medad.writersstudio.ui.theme.StudioSurface
import com.medad.writersstudio.ui.theme.VioletAccent
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun editorialTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldAccent,
    unfocusedBorderColor = EditorialBorder,
    focusedLabelColor = GoldAccent,
    unfocusedLabelColor = InkMuted,
    cursorColor = GoldAccent,
    focusedTextColor = InkWhite,
    unfocusedTextColor = InkWhite,
    focusedContainerColor = ObsidianBg,
    unfocusedContainerColor = ObsidianBg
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
        coverPresetId: String
    ) -> Unit
) {
    var title by remember { mutableStateOf(existingNovel?.title ?: "") }
    var subtitle by remember { mutableStateOf(existingNovel?.subtitle ?: "") }
    var author by remember { mutableStateOf(existingNovel?.author ?: "") }
    var genre by remember { mutableStateOf(existingNovel?.genre ?: NOVEL_GENRES.first()) }
    var synopsis by remember { mutableStateOf(existingNovel?.synopsis ?: "") }
    var status by remember { mutableStateOf(existingNovel?.status ?: NOVEL_STATUSES.first()) }
    var targetWordsText by remember { mutableStateOf((existingNovel?.targetWordCount ?: 50000).toString()) }
    var coverImagePath by remember { mutableStateOf(existingNovel?.coverImagePath) }
    var coverPresetId by remember { mutableStateOf(existingNovel?.coverPresetId ?: CoverPreset.MIDNIGHT_GOLD.id) }

    val scope = rememberCoroutineScope()
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = onImportCover(uri)
                if (savedPath != null) {
                    coverImagePath = savedPath
                }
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
            shape = RoundedCornerShape(24.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder)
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
                        text = if (existingNovel == null) "إنشاء رواية جديدة" else "تعديل الرواية والغلاف",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = InkMuted)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live 3D Hardcover Studio Preview + Photo Picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianBg)
                        .border(1.dp, EditorialBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BookCoverArt(
                        title = title,
                        subtitle = subtitle,
                        author = author,
                        genre = genre,
                        coverImagePath = coverImagePath,
                        coverPresetId = coverPresetId,
                        modifier = Modifier.width(96.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "استوديو الغلاف",
                            color = InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldContainer,
                                contentColor = GoldAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("صورة من المعرض", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }

                        if (coverImagePath != null) {
                            TextButton(
                                onClick = { coverImagePath = null },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("العودة لقوالب الأغلفة", color = CrimsonAlert, fontSize = 12.sp)
                            }
                        }

                        // 8 Luxury Editorial Presets
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            CoverPreset.entries.forEach { preset ->
                                val selected = coverImagePath == null && coverPresetId == preset.id
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(preset.topColor, preset.accentColor)))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) GoldAccent else EditorialBorder,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            coverImagePath = null
                                            coverPresetId = preset.id
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, preset.labelAr, tint = InkWhite, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الرواية *") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("عنوان فرعي أو سلسلة (اختياري)") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("اسم الكاتب") },
                        singleLine = true,
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetWordsText,
                        onValueChange = { targetWordsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("هدف الكلمات") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = editorialTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(120.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("التصنيف الأدبي", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NOVEL_GENRES.forEach { g ->
                        FilterChip(
                            selected = genre == g,
                            onClick = { genre = g },
                            label = { Text(g, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("حالة المشروع", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NOVEL_STATUSES.forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("نبذة عن الرواية (الملخص)") },
                    minLines = 3,
                    maxLines = 5,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إلغاء", color = InkMuted)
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
                                    coverPresetId
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = if (existingNovel == null) "إنشاء الرواية" else "حفظ التعديلات",
                            fontWeight = FontWeight.Bold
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
        avatarPath: String?
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var role by remember { mutableStateOf(existing?.role ?: CHARACTER_ROLES.first()) }
    var appearance by remember { mutableStateOf(existing?.ageOrAppearance ?: "") }
    var motivation by remember { mutableStateOf(existing?.motivation ?: "") }
    var relationships by remember { mutableStateOf(existing?.relationships ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var avatarPath by remember { mutableStateOf(existing?.avatarPath) }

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

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (existing == null) "بطاقة شخصية جديدة" else "تعديل بطاقة الشخصية",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Character Avatar Picker Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val avatarFile = avatarPath?.let { File(it) }?.takeIf { it.exists() }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(GoldContainer)
                            .border(1.5.dp, GoldAccent.copy(alpha = 0.6f), CircleShape)
                            .clickable {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarFile != null) {
                            AsyncImage(
                                model = avatarFile,
                                contentDescription = name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(58.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Person, null, tint = GoldAccent, modifier = Modifier.size(28.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        TextButton(
                            onClick = {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (avatarPath == null) "إضافة صورة للشخصية" else "تغيير الصورة",
                                color = GoldAccent,
                                fontSize = 13.sp
                            )
                        }
                        if (avatarPath != null) {
                            TextButton(onClick = { avatarPath = null }) {
                                Text("إزالة الصورة", color = CrimsonAlert, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الشخصية *") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("الدور في الرواية", color = InkMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CHARACTER_ROLES.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = appearance,
                    onValueChange = { appearance = it },
                    label = { Text("العمر والمظهر الخارجي") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it },
                    label = { Text("الدافع والهدف الرئيسي") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = relationships,
                    onValueChange = { relationships = it },
                    label = { Text("العلاقات مع الشخصيات الأخرى") },
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("صفات وملاحظات نفسية") },
                    minLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("إلغاء", color = InkMuted) }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, role, appearance, motivation, relationships, notes, avatarPath)
                            }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("حفظ", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun WorldEntryDialog(
    existing: WorldEntry? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, description: String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: WORLD_CATEGORIES.first()) }
    var description by remember { mutableStateOf(existing?.description ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (existing == null) "عنصر جديد في بناء العالم" else "تعديل عنصر العالم",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("العنوان (مدينة، نظام سحر، فصيل...) *") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("التصنيف", color = InkMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WORLD_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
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
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("إلغاء", color = InkMuted) }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, category, description) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("حفظ", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun PlotNoteDialog(
    existing: PlotNote? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, stage: String, details: String, isResolved: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var stage by remember { mutableStateOf(existing?.arcStage ?: PLOT_STAGES.first()) }
    var details by remember { mutableStateOf(existing?.details ?: "") }
    val isResolved = existing?.isResolved ?: false

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (existing == null) "ملاحظة حبكة جديدة" else "تعديل ملاحظة الحبكة",
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الحدث أو التحول *") },
                    singleLine = true,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("المرحلة الدرامية", color = InkMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PLOT_STAGES.forEach { st ->
                        FilterChip(
                            selected = stage == st,
                            onClick = { stage = st },
                            label = { Text(st, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("تفاصيل المشهد أو الفكرة") },
                    minLines = 4,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("إلغاء", color = InkMuted) }
                    Button(
                        onClick = { if (title.isNotBlank()) onSave(title, stage, details, isResolved) },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("حفظ", fontWeight = FontWeight.Bold) }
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
    var goalText by remember { mutableStateOf(currentGoal.toString()) }
    val presets = listOf(500, 1000, 1500, 2000, 3000)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, EditorialBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("الهدف اليومي للكتابة", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("حدد عدد الكلمات التي تطمح لكتابتها يومياً للحفاظ على وتيرة إنجازك.", color = InkMuted, fontSize = 13.sp)

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { p ->
                        FilterChip(
                            selected = goalText == p.toString(),
                            onClick = { goalText = p.toString() },
                            label = { Text("%,d كلمة".format(p), fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = GoldAccent,
                                containerColor = ObsidianBg,
                                labelColor = InkMuted
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter { c -> c.isDigit() } },
                    label = { Text("هدف مخصّص (عدد الكلمات)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EditorialBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("إلغاء", color = InkMuted) }
                    Button(
                        onClick = {
                            val parsed = (goalText.toIntOrNull() ?: currentGoal).coerceIn(100, 50000)
                            onSave(parsed)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("حفظ الهدف", fontWeight = FontWeight.Bold) }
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
    val sortedChapters = remember(novel.chapters) { novel.chapters.sortedBy { it.orderIndex } }
    val totalWords = novel.totalWordCount
    val avgPerChapter = if (sortedChapters.isEmpty()) 0 else totalWords / sortedChapters.size
    val pages = estimateBookPages(totalWords)
    val readMins = estimateReadingMinutes(totalWords)
    val maxChapterWords = (sortedChapters.maxOfOrNull { it.wordCount } ?: 1).coerceAtLeast(1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.BarChart, null, tint = GoldAccent)
                Text("تحليلات وإحصائيات الرواية", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            // 2x2 Metrics Grid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsMetricBox(
                    value = "%,d".format(totalWords),
                    label = "إجمالي الكلمات",
                    accent = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsMetricBox(
                    value = "~$pages صفحة",
                    label = "حجم الكتاب المطبوع",
                    accent = SkyInfo,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsMetricBox(
                    value = "$readMins دقيقة",
                    label = "زمن القراءة المقدّر",
                    accent = VioletAccent,
                    modifier = Modifier.weight(1f)
                )
                AnalyticsMetricBox(
                    value = "${novel.completedChaptersCount}/${sortedChapters.size}",
                    label = "فصول مكتملة",
                    accent = EmeraldOk,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianBg,
                border = BorderStroke(1.dp, EditorialBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("توزيع الكلمات على الفصول", color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("المتوسط: %,d كلمة".format(avgPerChapter), color = InkMuted, fontSize = 12.sp)
                    }

                    if (sortedChapters.isEmpty()) {
                        Text("أضف فصولاً لعرض مخطط الإيقاع.", color = InkMuted, fontSize = 13.sp)
                    } else {
                        sortedChapters.forEachIndexed { idx, ch ->
                            val frac = (ch.wordCount.toFloat() / maxChapterWords.toFloat()).coerceIn(0.04f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${ch.title}",
                                        color = InkWhite,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("%,d".format(ch.wordCount), color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(StudioSurface)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(Brush.horizontalGradient(listOf(GoldDeep, GoldAccent)))
                                    )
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
private fun AnalyticsMetricBox(
    value: String,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianBg,
        border = BorderStroke(1.dp, EditorialBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = InkMuted, fontSize = 12.sp)
        }
    }
}
