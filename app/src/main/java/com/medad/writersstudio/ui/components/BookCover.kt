package com.medad.writersstudio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    compact: Boolean = false
) {
    val preset = CoverPreset.fromId(coverPresetId)
    // Authentic hardcover proportions & crisp bookbinding corners (RTL spine on right/start)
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
            .aspectRatio(0.68f)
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
            // Fine Arabic Letterpress Clothbound Edition Cover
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
                        fontSize = if (compact) 12.sp else 17.sp,
                        lineHeight = if (compact) 16.sp else 23.sp,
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

        // Authentic embossed cloth spine groove on start edge (RTL right edge)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(if (compact) 6.dp else 10.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.22f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
