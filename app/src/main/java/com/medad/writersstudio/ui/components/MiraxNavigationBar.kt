package com.medad.writersstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme

data class MiraxBottomNavItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val selected: Boolean = false,
    val isPrimaryAction: Boolean = false,
    val isLocked: Boolean = false,
    val badgeText: String? = null,
    val onClick: () -> Unit
)

/**
 * Unified Architectural Editorial Bottom Bar (Arabic Literary Press).
 * - Single Outlined icon family, always paired with crisp Arabic labels.
 * - Supports primary center action and locked "Coming Soon" teaser tabs with lock badge.
 * - Automatically enables smooth horizontal scroll with generous 64dp+ tab width when > 6 items.
 */
@Composable
fun MiraxBottomBar(
    items: List<MiraxBottomNavItem>,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    val isScrollable = items.size > 6
    val isDense = items.size == 6
    val capsuleWidth = if (isDense) 40.dp else 44.dp

    Surface(
        color = colors.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = colors.hairline, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isScrollable) Modifier.horizontalScroll(rememberScrollState())
                        else Modifier
                    )
                    .padding(horizontal = if (isScrollable) 8.dp else if (isDense) 4.dp else 6.dp, vertical = 6.dp),
                horizontalArrangement = if (isScrollable) Arrangement.spacedBy(4.dp) else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val labelStyle = if (isDense) {
                        MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp)
                    } else {
                        MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
                    }

                    Column(
                        modifier = Modifier
                            .then(
                                if (isScrollable) Modifier.widthIn(min = 64.dp)
                                else Modifier.weight(1f)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = colors.ribbon),
                                role = Role.Tab,
                                onClick = item.onClick
                            )
                            .semantics {
                                contentDescription = item.contentDescription
                                selected = item.selected
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (item.isPrimaryAction) {
                            Spacer(modifier = Modifier.height(2.5.dp))
                            Box(
                                modifier = Modifier
                                    .width(capsuleWidth)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.ribbon),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = colors.onRibbon,
                                    modifier = Modifier.size(MiraxIconSize.Md)
                                )
                            }
                            Text(
                                text = item.label,
                                style = labelStyle,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            // Top indicator bar OR compact "قريباً" micro-badge
                            if (item.badgeText != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.ribbonSoft)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = item.badgeText,
                                        color = colors.ribbon,
                                        fontSize = 8.5.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            if (item.selected) colors.ribbon else colors.surface
                                        )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(capsuleWidth)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (item.selected) colors.ribbon.copy(alpha = 0.14f)
                                        else colors.surface
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = when {
                                        item.selected -> colors.ribbon
                                        item.isLocked -> colors.inkSecondary.copy(alpha = 0.65f)
                                        else -> colors.inkSecondary
                                    },
                                    modifier = Modifier.size(if (isDense) 20.dp else MiraxIconSize.Md)
                                )
                                if (item.isLocked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(colors.surfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = colors.ribbon,
                                            modifier = Modifier.size(9.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = item.label,
                                style = labelStyle,
                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = when {
                                    item.selected -> colors.inkPrimary
                                    item.isLocked -> colors.inkSecondary.copy(alpha = 0.78f)
                                    else -> colors.inkSecondary
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
