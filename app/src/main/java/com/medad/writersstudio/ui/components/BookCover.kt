package com.medad.writersstudio.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CoverPreset
import java.io.File

/**
 * Hardcover Book Cover Renderer (Flat Editorial & Precision 3D Hardcover — v3.4).
 * - Layout-direction aware (Arabic RTL spine on right, stacked page block on left).
 * - Coherent unified 3D assembly (spine, cover board, recessed page stack & back board never detach).
 * - Displays user-uploaded cover artwork clean and unobstructed without redundant text stamping.
 */
@Composable
fun BookCoverArt(
    title: String,
    author: String,
    genre: String,
    coverImagePath: String?,
    coverPresetId: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    compact: Boolean = false,
    is3D: Boolean = false,
    interactive3D: Boolean = false
) {
    val preset = CoverPreset.fromId(coverPresetId)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    // Subtle heroic resting yaw toward the spine (positive in RTL so right spine anchors and left pages angle slightly forward)
    val restingYaw = if (!is3D) 0f else if (isRtl) 9f else -9f
    var userDragYaw by remember(is3D) { mutableFloatStateOf(0f) }
    val animatedYaw by animateFloatAsState(
        targetValue = (restingYaw + userDragYaw).coerceIn(-22f, 22f),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 340f),
        label = "book3dUnifiedYaw"
    )

    val outerModifier = if (is3D && interactive3D) {
        modifier.pointerInput(is3D) {
            detectHorizontalDragGestures(
                onDragEnd = { userDragYaw = 0f },
                onDragCancel = { userDragYaw = 0f },
                onHorizontalDrag = { _, dragAmount ->
                    userDragYaw = (userDragYaw + dragAmount * 0.14f).coerceIn(-16f, 16f)
                }
            )
        }
    } else {
        modifier
    }

    Box(
        modifier = outerModifier.aspectRatio(if (is3D) 0.72f else 0.68f),
        contentAlignment = Alignment.Center
    ) {
        if (!is3D) {
            FrontBookCoverSurface(
                title = title,
                subtitle = subtitle,
                author = author,
                genre = genre,
                coverImagePath = coverImagePath,
                preset = preset,
                compact = compact,
                is3D = false,
                sheenShift = 0f,
                modifier = Modifier.fillMaxSize()
            )
            return@Box
        }

        // Soft directional grounding shadow underneath the 3D hardcover
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.92f)
                .height(if (compact) 7.dp else 11.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.42f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(99.dp)
                )
        )

        val pageBlockDepth = if (compact) 6.dp else 10.dp
        val backBoardPeek = if (compact) 2.5.dp else 3.5.dp
        val totalForeEdge = pageBlockDepth + backBoardPeek
        val pageInsetY = if (compact) 2.5.dp else 4.dp

        // Unified 3D Book Assembly: rotates coherently as ONE solid physical object
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (compact) 2.dp else 4.dp,
                    bottom = if (compact) 5.dp else 8.dp,
                    start = if (compact) 2.dp else 4.dp,
                    end = if (compact) 2.dp else 4.dp
                )
                .graphicsLayer {
                    rotationY = animatedYaw
                    cameraDistance = 16f * density
                    transformOrigin = TransformOrigin(if (isRtl) 0.85f else 0.15f, 0.5f)
                }
        ) {
            // Layer 1: Precision-drawn Back Hardcover Board + Recessed Cream Archival Page Stack
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val forePx = totalForeEdge.toPx()
                val pagePx = pageBlockDepth.toPx()
                val peekPx = backBoardPeek.toPx()
                val insetYPx = pageInsetY.toPx()
                val rOuter = (if (compact) 4.dp else 7.dp).toPx()
                val rSpine = (if (compact) 2.dp else 3.dp).toPx()

                // 1a. Back Hardcover Board (peeks neatly behind the fore-edge & slightly below)
                val backLeft = if (isRtl) 0f else peekPx
                val backWidth = w - peekPx
                val backTop = insetYPx * 0.55f
                val backHeight = h - insetYPx * 0.35f
                drawRoundRect(
                    color = preset.bottomColor,
                    topLeft = Offset(backLeft, backTop),
                    size = Size(backWidth, backHeight),
                    cornerRadius = CornerRadius(rOuter, rOuter)
                )
                drawRoundRect(
                    color = preset.accentColor.copy(alpha = 0.24f),
                    topLeft = Offset(backLeft, backTop),
                    size = Size(backWidth, backHeight),
                    cornerRadius = CornerRadius(rOuter, rOuter),
                    style = Stroke(width = 0.8.dp.toPx())
                )

                // 1b. Recessed Archival Paper Page Stack (strictly tucked inside top/bottom hardcover overhangs)
                val pageLeft = if (isRtl) peekPx else (w - forePx)
                val pageWidth = pagePx + 2.dp.toPx()
                val pageTop = insetYPx
                val pageHeight = (h - insetYPx * 2f).coerceAtLeast(1f)

                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = if (isRtl) {
                            listOf(
                                Color(0xFFB8AF9F),
                                Color(0xFFE7E0D2),
                                Color(0xFFD5CCB9),
                                Color(0xFFF3EEE3),
                                Color(0xFFC5BCB0)
                            )
                        } else {
                            listOf(
                                Color(0xFFC5BCB0),
                                Color(0xFFF3EEE3),
                                Color(0xFFD5CCB9),
                                Color(0xFFE7E0D2),
                                Color(0xFFB8AF9F)
                            )
                        },
                        startX = pageLeft,
                        endX = pageLeft + pageWidth
                    ),
                    topLeft = Offset(pageLeft, pageTop),
                    size = Size(pageWidth, pageHeight),
                    cornerRadius = CornerRadius(rSpine, rSpine)
                )

                // Fine stacked paper leaf striations
                val step = (if (compact) 1.8.dp else 2.2.dp).toPx()
                var x = pageLeft + step
                while (x < pageLeft + pageWidth - step * 0.5f) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.14f),
                        start = Offset(x, pageTop + 1f),
                        end = Offset(x, pageTop + pageHeight - 1f),
                        strokeWidth = 0.65f
                    )
                    x += step
                }

                // Subtle top & bottom inner cover shadow cast onto the paper edge
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.26f), Color.Transparent),
                        startY = pageTop,
                        endY = pageTop + 5.dp.toPx()
                    ),
                    topLeft = Offset(pageLeft, pageTop),
                    size = Size(pageWidth, 5.dp.toPx())
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)),
                        startY = pageTop + pageHeight - 5.dp.toPx(),
                        endY = pageTop + pageHeight
                    ),
                    topLeft = Offset(pageLeft, pageTop + pageHeight - 5.dp.toPx()),
                    size = Size(pageWidth, 5.dp.toPx())
                )
            }

            // Layer 2: Front Hardcover Board Plate (flush on spine edge, leaves fore-edge pages cleanly revealed)
            val sheenShift = ((animatedYaw - restingYaw) / 16f).coerceIn(-1f, 1f)
            FrontBookCoverSurface(
                title = title,
                subtitle = subtitle,
                author = author,
                genre = genre,
                coverImagePath = coverImagePath,
                preset = preset,
                compact = compact,
                is3D = true,
                sheenShift = sheenShift,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = totalForeEdge)
            )
        }
    }
}

@Composable
private fun FrontBookCoverSurface(
    title: String,
    subtitle: String,
    author: String,
    genre: String,
    coverImagePath: String?,
    preset: CoverPreset,
    compact: Boolean,
    is3D: Boolean,
    sheenShift: Float,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(
        topStart = if (compact) 2.dp else 3.dp,
        bottomStart = if (compact) 2.dp else 3.dp,
        topEnd = if (compact) 5.dp else 8.dp,
        bottomEnd = if (compact) 5.dp else 8.dp
    )
    val coverFile = remember(coverImagePath) {
        coverImagePath?.let { File(it) }?.takeIf { it.exists() }
    }
    val primaryInk = if (preset.isLightCover) Color(0xFF171614) else Color(0xFFF5F1EA)
    val secondaryInk = if (preset.isLightCover) Color(0xFF5A564E) else Color(0xFFC9C4BA)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(preset.topColor, preset.bottomColor)
                )
            )
            .border(
                width = 0.9.dp,
                color = if (coverFile != null) Color.White.copy(alpha = 0.14f) else preset.accentColor.copy(alpha = 0.28f),
                shape = shape
            )
    ) {
        if (coverFile != null) {
            // Render user's custom cover artwork clean, vibrant, and completely unobstructed
            key(coverImagePath) {
                AsyncImage(
                    model = coverFile,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Editorial Typographic Hardcover when no custom image is set
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (compact) 11.dp else 18.dp,
                        end = if (compact) 8.dp else 14.dp,
                        top = if (compact) 10.dp else 16.dp,
                        bottom = if (compact) 10.dp else 16.dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                if (!compact) {
                    Column {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(2.5.dp)
                                .background(preset.accentColor)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = genre,
                            color = secondaryInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(2.dp)
                            .background(preset.accentColor)
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = title.ifBlank { "رواية جديدة" },
                        color = primaryInk,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 16.sp,
                        lineHeight = if (compact) 16.sp else 22.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start
                    )
                    if (!compact && subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            color = secondaryInk,
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!compact) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(preset.accentColor.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = author.ifBlank { "ميراكس استوديو" },
                            color = secondaryInk,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }

        // Physical embossed bookbinding spine hinge crease (on start edge = right in Arabic RTL)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(if (compact) 7.dp else 12.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.44f),
                            Color.White.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Crisp fore-edge bevel highlight + studio directional gloss when 3D is enabled
        if (is3D) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(2.dp)
                    .background(Color.White.copy(alpha = 0.22f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = (0.14f + sheenShift * 0.06f).coerceIn(0.04f, 0.22f)),
                                0.42f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.18f)
                            )
                        )
                    )
            )
        }
    }
}
