package com.medad.writersstudio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CHEMISTRY_BOND_TYPES
import com.medad.writersstudio.data.CharacterCard
import com.medad.writersstudio.data.CharacterChemistry
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import java.io.File
import kotlin.math.roundToInt

/**
 * Archival Character Dossier Folio Card (v3.2 — Arabic Literary Press).
 * Follows single Outlined iconography, 48dp touch targets, WCAG AA contrast,
 * dedicated Chemistry Link button, and integrated Magic & Power spec strip.
 */
@Composable
fun CharacterDossierCard(
    character: CharacterCard,
    linkedChemistries: List<Pair<CharacterChemistry, CharacterCard>>,
    onEdit: () -> Unit,
    onOpenChemistryLinker: () -> Unit,
    onEditChemistry: (CharacterChemistry) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val spineAccent = when (character.role) {
        "بطل" -> colors.ribbon
        "خصم" -> colors.danger
        "شخصية محورية" -> colors.cobalt
        else -> colors.hairline
    }

    val hasPowerSpec = character.magicSystem.isNotBlank() && character.magicSystem != "بدون سحر" ||
        character.signatureAbilities.isNotBlank() ||
        character.powerAffinity.isNotBlank() ||
        character.powerLevel > 0

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Architectural 3dp Role Spine Strip (always paired with explicit role text)
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(spineAccent)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Dossier Identity Header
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
                        DossierPortraitPlate(
                            name = character.name,
                            avatarPath = character.avatarPath,
                            sizeDp = 52
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = character.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(character.role)
                                    if (character.powerRank.isNotBlank()) {
                                        append("  |  ")
                                        append(character.powerRank)
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (character.role == "بطل") colors.ribbon else colors.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 48dp Action Pair: Chemistry Link Icon + Overflow Menu
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenChemistryLinker) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = "ربط كيميا الشخصية مع شخصية أخرى",
                                tint = if (linkedChemistries.isNotEmpty()) colors.ribbon else colors.inkSecondary,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "خيارات بطاقة الشخصية",
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(MiraxIconSize.Md)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = colors.surfaceElevated
                            ) {
                                DropdownMenuItem(
                                    text = { Text("تحرير ملف الشخصية والقدرات", color = colors.inkPrimary) },
                                    leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                    onClick = {
                                        menuExpanded = false
                                        onEdit()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("ربط كيميا مع شخصية أخرى", color = colors.inkPrimary) },
                                    leadingIcon = { Icon(Icons.Outlined.Link, null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenChemistryLinker()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("حذف الشخصية", color = colors.danger) },
                                    leadingIcon = { Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm)) },
                                    onClick = {
                                        menuExpanded = false
                                        onDelete()
                                    }
                                )
                            }
                        }
                    }
                }

                // 2. Magic & Power System Spec Strip (only shown if configured)
                if (hasPowerSpec) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.canvas)
                            .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Outlined.AutoFixHigh,
                                    contentDescription = null,
                                    tint = colors.cobalt,
                                    modifier = Modifier.size(MiraxIconSize.Sm)
                                )
                                Text(
                                    text = buildString {
                                        append(character.magicSystem.ifBlank { "قدرات خاصة" })
                                        if (character.powerAffinity.isNotBlank()) {
                                            append("  |  ")
                                            append(character.powerAffinity)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (character.powerLevel > 0) {
                                Text(
                                    text = "${character.powerLevel}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.cobalt
                                )
                            }
                        }

                        if (character.powerLevel > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(colors.hairline)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((character.powerLevel / 100f).coerceIn(0.05f, 1f))
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(colors.cobalt)
                                )
                            }
                        }

                        if (character.signatureAbilities.isNotBlank()) {
                            Text(
                                text = "القدرات: ${character.signatureAbilities}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary
                            )
                        }
                        if (character.powerWeakness.isNotBlank()) {
                            Text(
                                text = "الثمن أو نقطة الضعف: ${character.powerWeakness}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }

                // 3. Narrative Dossier Details
                Column(
                    modifier = Modifier.padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (character.ageOrAppearance.isNotBlank()) {
                        Text("المظهر: ${character.ageOrAppearance}", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                    if (character.motivation.isNotBlank()) {
                        Text("الدافع: ${character.motivation}", style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                    }
                    if (character.relationships.isNotBlank()) {
                        Text("ملاحظة العلاقات: ${character.relationships}", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                    if (character.notes.isNotBlank()) {
                        Text(character.notes, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                    }
                }

                // 4. Connected Character Chemistry Bonds
                if (linkedChemistries.isNotEmpty()) {
                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(end = 8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        linkedChemistries.forEach { (bond, partner) ->
                            Surface(
                                onClick = { onEditChemistry(bond) },
                                shape = RoundedCornerShape(8.dp),
                                color = colors.ribbonSoft,
                                border = BorderStroke(1.dp, colors.ribbon.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Link,
                                        contentDescription = null,
                                        tint = colors.ribbon,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${partner.name}  |  ${bond.bondType} ${bond.harmonyScore}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkPrimary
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

/**
 * Top Horizontal Strip of Paired Character Chemistry Bonds (Dual-Card Linked View).
 */
@Composable
fun ChemistryBondsOverviewStrip(
    chemistries: List<CharacterChemistry>,
    charactersById: Map<String, CharacterCard>,
    onEditBond: (CharacterChemistry) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    val validPairs = remember(chemistries, charactersById) {
        chemistries.mapNotNull { bond ->
            val a = charactersById[bond.characterAId]
            val b = charactersById[bond.characterBId]
            if (a != null && b != null) Triple(bond, a, b) else null
        }
    }
    if (validPairs.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("كيميا الشخصيات", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            Text("${validPairs.size} روابط", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            validPairs.forEach { (bond, charA, charB) ->
                Surface(
                    onClick = { onEditBond(bond) },
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.width(236.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Linked Dual-Portrait Bridge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DossierPortraitPlate(name = charA.name, avatarPath = charA.avatarPath, sizeDp = 40)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(modifier = Modifier.weight(1f).height(1.5.dp).background(colors.ribbon.copy(alpha = 0.5f)))
                                    Icon(
                                        Icons.Outlined.Link,
                                        contentDescription = null,
                                        tint = colors.ribbon,
                                        modifier = Modifier.padding(horizontal = 4.dp).size(16.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f).height(1.5.dp).background(colors.ribbon.copy(alpha = 0.5f)))
                                }
                                Text(
                                    text = "${bond.harmonyScore}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (bond.harmonyScore >= 75) colors.sage else colors.ribbon
                                )
                            }

                            DossierPortraitPlate(name = charB.name, avatarPath = charB.avatarPath, sizeDp = 40)
                        }

                        Text(
                            text = "${charA.name}  +  ${charB.name}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bond.bondType,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.ribbon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (bond.dynamicNote.isNotBlank()) {
                            Text(
                                text = bond.dynamicNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Dual-Card Chemistry Linker Dialog — opened by tapping the Chemistry icon on any character card.
 */
@Composable
fun CharacterChemistryLinkerDialog(
    sourceCharacter: CharacterCard,
    allCharacters: List<CharacterCard>,
    existingBond: CharacterChemistry? = null,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        characterAId: String,
        characterBId: String,
        bondType: String,
        harmonyScore: Int,
        dynamicNote: String
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val colors = MiraxTheme.colors
    val candidates = remember(allCharacters, sourceCharacter.id) {
        allCharacters.filter { it.id != sourceCharacter.id }
    }
    val initialPartnerId = remember(existingBond, candidates) {
        if (existingBond != null) {
            if (existingBond.characterAId == sourceCharacter.id) existingBond.characterBId else existingBond.characterAId
        } else {
            candidates.firstOrNull()?.id
        }
    }

    var selectedPartnerId by remember { mutableStateOf(initialPartnerId) }
    var bondType by remember { mutableStateOf(existingBond?.bondType ?: CHEMISTRY_BOND_TYPES.first()) }
    var harmonySlider by remember { mutableFloatStateOf((existingBond?.harmonyScore ?: 85).toFloat()) }
    var dynamicNote by remember { mutableStateOf(existingBond?.dynamicNote ?: "") }

    val selectedPartner = candidates.firstOrNull { it.id == selectedPartnerId }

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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ربط كيميا الشخصيات", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkSecondary)
                    }
                }

                HorizontalDivider(color = colors.hairline)

                if (candidates.isEmpty()) {
                    Text(
                        text = "أضف شخصية ثانية إلى الرواية أولاً لتتمكن من ربط كيميا التواصل والانسجام بين بطاقتين.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSecondary
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("حسناً")
                    }
                    return@Column
                }

                // Dual-Card Live Visual Link Preview
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DossierPortraitPlate(name = sourceCharacter.name, avatarPath = sourceCharacter.avatarPath, sizeDp = 50)
                            Text(
                                text = sourceCharacter.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(sourceCharacter.role, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(88.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.weight(1f).height(2.dp).background(colors.ribbon))
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(colors.ribbonSoft)
                                        .border(1.dp, colors.ribbon, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Link, contentDescription = null, tint = colors.ribbon, modifier = Modifier.size(16.dp))
                                }
                                Box(modifier = Modifier.weight(1f).height(2.dp).background(colors.ribbon))
                            }
                            Text(
                                text = "${harmonySlider.roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (harmonySlider >= 75f) colors.sage else colors.ribbon
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DossierPortraitPlate(
                                name = selectedPartner?.name ?: "؟",
                                avatarPath = selectedPartner?.avatarPath,
                                sizeDp = 50
                            )
                            Text(
                                text = selectedPartner?.name ?: "اختر شخصية",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(selectedPartner?.role ?: "", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        }
                    }
                }

                // Choose Partner Card
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("اختر البطاقة الثانية للربط", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        candidates.forEach { candidate ->
                            FilterChip(
                                selected = selectedPartnerId == candidate.id,
                                onClick = { selectedPartnerId = candidate.id },
                                label = { Text(candidate.name, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(8.dp),
                                colors = editorialChipColors()
                            )
                        }
                    }
                }

                // Bond Type
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("طبيعة الكيميا والانسجام", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CHEMISTRY_BOND_TYPES.forEach { type ->
                            FilterChip(
                                selected = bondType == type,
                                onClick = { bondType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(8.dp),
                                colors = editorialChipColors()
                            )
                        }
                    }
                }

                // Harmony Score Slider
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("قوة التناغم والكيميا", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        Text("${harmonySlider.roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = colors.ribbon)
                    }
                    Slider(
                        value = harmonySlider,
                        onValueChange = { harmonySlider = it },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(thumbColor = colors.ribbon, activeTrackColor = colors.ribbon)
                    )
                }

                OutlinedTextField(
                    value = dynamicNote,
                    onValueChange = { dynamicNote = it },
                    label = { Text("كيف يتفاعلان معاً؟ (حوارات، أسرار، نقاط تكامل...)") },
                    minLines = 3,
                    colors = editorialTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (existingBond != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(existingBond.id) },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, null, tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إلغاء ربط الكيميا", color = colors.danger, style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.hairline),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("إلغاء", color = colors.inkSecondary) }
                    Button(
                        onClick = {
                            val partnerId = selectedPartnerId ?: return@Button
                            onSave(
                                existingBond?.id,
                                sourceCharacter.id,
                                partnerId,
                                bondType,
                                harmonySlider.roundToInt(),
                                dynamicNote
                            )
                        },
                        enabled = selectedPartnerId != null,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f).height(48.dp)
                    ) { Text("ربط البطاقتين", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
fun DossierPortraitPlate(
    name: String,
    avatarPath: String?,
    sizeDp: Int
) {
    val colors = MiraxTheme.colors
    val avatarFile = avatarPath?.let { File(it) }?.takeIf { it.exists() }
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(colors.canvas)
            .border(1.dp, colors.hairline, shape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarFile != null) {
            AsyncImage(
                model = avatarFile,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(sizeDp.dp)
            )
        } else if (name.isNotBlank()) {
            Text(
                text = name.take(1),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
                color = colors.ribbon
            )
        } else {
            Icon(
                Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = colors.inkSecondary,
                modifier = Modifier.size(MiraxIconSize.Md)
            )
        }
    }
}
