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
import com.medad.writersstudio.ui.theme.InkWhite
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
    val shape = RoundedCornerShape(
        topStart = 12.dp,
        bottomStart = 12.dp,
        topEnd = 4.dp,
        bottomEnd = 4.dp
    )
    val coverFile = coverImagePath?.let { File(it) }?.takeIf { it.exists() }

    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(preset.topColor, preset.bottomColor)
                )
            )
            .border(1.dp, preset.accentColor.copy(alpha = 0.42f), shape)
    ) {
        if (coverFile != null) {
            AsyncImage(
                model = coverFile,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Cinematic dark editorial vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            )
            if (!compact) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title.ifBlank { "رواية بدون عنوان" },
                        color = InkWhite,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = preset.accentColor,
                            fontSize = 10.sp,
                            fontStyle = FontStyle.Italic,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (author.isNotBlank()) {
                        Text(
                            text = author,
                            color = InkWhite.copy(alpha = 0.82f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            // Luxury Metallic-Foil Editorial Typography Cover
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                preset.accentColor.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(if (compact) 6.dp else 11.dp)
                    .border(
                        width = 1.dp,
                        color = preset.accentColor.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(if (compact) 5.dp else 9.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!compact) {
                        Text(
                            text = "✦  $genre  ✦",
                            color = preset.accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(if (compact) 16.dp else 30.dp)
                                .height(1.5.dp)
                                .background(preset.accentColor)
                        )
                        Spacer(modifier = Modifier.height(if (compact) 5.dp else 9.dp))
                        Text(
                            text = title.ifBlank { "رواية جديدة" },
                            color = InkWhite,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 16.sp,
                            lineHeight = if (compact) 15.sp else 22.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        if (!compact && subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = subtitle,
                                color = preset.accentColor.copy(alpha = 0.9f),
                                fontSize = 10.sp,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(if (compact) 5.dp else 9.dp))
                        Box(
                            modifier = Modifier
                                .width(if (compact) 16.dp else 30.dp)
                                .height(1.5.dp)
                                .background(preset.accentColor.copy(alpha = 0.7f))
                        )
                    }

                    if (!compact) {
                        Text(
                            text = author.ifBlank { "ميراكس استوديو" },
                            color = InkWhite.copy(alpha = 0.76f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        // Embossed book spine shadow + sheen on RTL spine edge
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(8.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.16f),
                            Color.Black.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
