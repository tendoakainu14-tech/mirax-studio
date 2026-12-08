package com.medad.writersstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme

data class MiraxBottomNavItem(
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
    val selected: Boolean = false,
    val isPrimaryAction: Boolean = false,
    val onClick: () -> Unit
)

/**
 * Unified Architectural Editorial Bottom Bar (Arabic Literary Press).
 * - Single Outlined icon family, always paired with crisp Arabic labels.
 * - >= 48dp touch targets, dual visual state cues (indicator bar + capsule + label weight).
 * - Respects system navigation insets gracefully while staying flush when nav bar is auto-hidden.
 */
@Composable
fun MiraxBottomBar(
    items: List<MiraxBottomNavItem>,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors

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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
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
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (item.isPrimaryAction) {
                            Spacer(modifier = Modifier.height(2.5.dp))
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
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
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            // Top Bookbinder's Carmine indicator bar for selected state
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (item.selected) colors.ribbon else colors.surface
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(32.dp)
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
                                    tint = if (item.selected) colors.ribbon else colors.inkSecondary,
                                    modifier = Modifier.size(MiraxIconSize.Md)
                                )
                            }

                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (item.selected) colors.inkPrimary else colors.inkSecondary,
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
