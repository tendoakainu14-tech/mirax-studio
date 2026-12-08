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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medad.writersstudio.data.CoverPreset
import java.io.File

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
    val baseTilt = if (is3D) -16f else 0f
    var userDragTilt by remember(is3D) { mutableFloatStateOf(0f) }
    val animatedYaw by animateFloatAsState(
        targetValue = (baseTilt + userDragTilt).coerceIn(-34f, 18f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "book3dYaw"
    )

    val outerModifier = if (is3D && interactive3D) {
        modifier.pointerInput(is3D) {
            detectHorizontalDragGestures(
                onDragEnd = { userDragTilt = 0f },
                onDragCancel = { userDragTilt = 0f },
                onHorizontalDrag = { _, dragAmount ->
                    userDragTilt = (userDragTilt + dragAmount * 0.18f).coerceIn(-18f, 32f)
                }
            )
        }
    } else {
        modifier
    }

    Box(
        modifier = outerModifier.aspectRatio(if (is3D) 0.74f else 0.68f),
        contentAlignment = Alignment.Center
    ) {
        if (is3D) {
            // Soft realistic floor contact shadow underneath the angled 3D hardcover
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.86f)
                    .height(10.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(99.dp)
                    )
            )
        }

        // Physical 3D Book Assembly (Page Block Edge + Back Board + Front Cover with Perspective)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (is3D) 3.dp else 0.dp,
                    bottom = if (is3D) 6.dp else 0.dp,
                    end = if (is3D) 4.dp else 0.dp
                )
        ) {
            if (is3D) {
                // Back hardcover board slightly peeking behind pages
                val backShape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 8.dp, bottomEnd = 8.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, top = 3.dp)
                        .clip(backShape)
                        .background(preset.bottomColor.copy(alpha = 0.92f))
                        .border(0.8.dp, preset.accentColor.copy(alpha = 0.25f), backShape)
                )

                // Visible stacked archival paper pages block on the fore-edge (left/end in RTL)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(0.95f)
                        .width(if (compact) 7.dp else 11.dp)
                        .padding(top = 2.dp, bottom = 2.dp)
                        .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFC9C0B0),
                                    Color(0xFFEDE7DA),
                                    Color(0xFFD6CEC0),
                                    Color(0xFFF3EEE3),
                                    Color(0xFFBDB4A4)
                                )
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 2.4.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            drawLine(
                                color = Color.Black.copy(alpha = 0.14f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 0.7f
                            )
                            x += step
                        }
                    }
                }
            }

            // Front Hardcover Plate (with real 3D perspective & directional sheen when is3D == true)
            FrontBookCoverSurface(
                title = title,
                subtitle = subtitle,
                author = author,
                genre = genre,
                coverImagePath = coverImagePath,
                preset = preset,
                compact = compact,
                is3D = is3D,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = if (is3D) (if (compact) 6.dp else 9.dp) else 0.dp)
                    .then(
                        if (is3D) {
                            Modifier
                                .graphicsLayer {
                                    rotationY = animatedYaw
                                    cameraDistance = 11f * density
                                    transformOrigin = TransformOrigin(0.08f, 0.5f)
                                }
                                .shadow(
                                    elevation = if (compact) 8.dp else 14.dp,
                                    shape = RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                                    ambientColor = Color.Black,
                                    spotColor = Color.Black
                                )
                        } else {
                            Modifier
                        }
                    )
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
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(
        topStart = 2.dp,
        bottomStart = 2.dp,
        topEnd = 8.dp,
        bottomEnd = 8.dp
    )
    val coverFile = coverImagePath?.let { File(it) }?.takeIf { it.exists() }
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
            .border(1.dp, preset.accentColor.copy(alpha = 0.28f), shape)
    ) {
        if (coverFile != null) {
            AsyncImage(
                model = coverFile,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            if (!compact) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 10.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = title.ifBlank { "رواية بدون عنوان" },
                        color = Color(0xFFF5F1EA),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (author.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = author,
                            color = Color(0xFFD6D1C7),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (compact) 10.dp else 18.dp,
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

        // Embossed spine hinge + subtle directional 3D studio light sheen
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(if (compact) 7.dp else 12.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.16f),
                            Color.Black.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    )
                )
        )

        if (is3D) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.16f)
                            )
                        )
                    )
            )
        }
    }
}
