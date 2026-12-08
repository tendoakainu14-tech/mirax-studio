package com.medad.writersstudio.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Interactive Profile Image Crop & Scale Studio (Avatar 1:1 Circle OR Cover Banner 16:7).
 * - Supports pinch-to-zoom, drag-to-pan, precision zoom slider, and quick scale presets.
 * - Renders pixel-accurate cropped JPEG ready for instant cloud upload.
 */
@Composable
fun ProfileImageCropDialog(
    sourceImagePath: String,
    isBanner: Boolean,
    onDismiss: () -> Unit,
    onCroppedReady: (String) -> Unit
) {
    val colors = MiraxTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(sourceImagePath) { mutableStateOf<Bitmap?>(null) }
    var loadError by remember(sourceImagePath) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    var zoom by remember(sourceImagePath) { mutableFloatStateOf(1f) }
    var offsetX by remember(sourceImagePath) { mutableFloatStateOf(0f) }
    var offsetY by remember(sourceImagePath) { mutableFloatStateOf(0f) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    val frameAspect = if (isBanner) 16f / 7f else 1f
    val targetW = if (isBanner) 1024 else 512
    val targetH = if (isBanner) 448 else 512

    LaunchedEffect(sourceImagePath) {
        val decoded = withContext(Dispatchers.IO) {
            runCatching { decodeSampledBitmap(sourceImagePath, maxDim = 1600) }.getOrNull()
        }
        if (decoded != null) {
            sourceBitmap = decoded
        } else {
            loadError = "تعذّر فتح الصورة للتعديل."
        }
    }

    fun clampOffsets(newZoom: Float, rawX: Float, rawY: Float): Pair<Float, Float> {
        val bmp = sourceBitmap ?: return 0f to 0f
        if (viewportSize.width <= 0 || viewportSize.height <= 0) return 0f to 0f
        val vpW = viewportSize.width.toFloat()
        val vpH = viewportSize.height.toFloat()
        val baseScale = max(vpW / bmp.width.coerceAtLeast(1), vpH / bmp.height.coerceAtLeast(1))
        val drawnW = bmp.width * baseScale * newZoom
        val drawnH = bmp.height * baseScale * newZoom
        val maxDx = ((drawnW - vpW) / 2f).coerceAtLeast(0f)
        val maxDy = ((drawnH - vpH) / 2f).coerceAtLeast(0f)
        return rawX.coerceIn(-maxDx, maxDx) to rawY.coerceIn(-maxDy, maxDy)
    }

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = colors.canvas,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBanner) "ضبط خلفية الملف الشخصي" else "ضبط مقاس الصورة الشخصية",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "اسحب الصورة للتحريك أو كبّرها للوصول للإطار المثالي",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                    }
                    IconButton(onClick = { if (!saving) onDismiss() }) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق", tint = colors.inkPrimary)
                    }
                }

                HorizontalDivider(color = colors.hairline)

                // Interactive Crop Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(frameAspect)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E0D0C))
                        .clipToBounds()
                        .onSizeChanged { viewportSize = it }
                        .pointerInput(sourceBitmap) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val nextZoom = (zoom * gestureZoom).coerceIn(1f, 3.5f)
                                val (cx, cy) = clampOffsets(nextZoom, offsetX + pan.x, offsetY + pan.y)
                                zoom = nextZoom
                                offsetX = cx
                                offsetY = cy
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = sourceBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "معاينة الصورة قبل القص",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = offsetX
                                    translationY = offsetY
                                }
                        )
                    } else if (loadError != null) {
                        Text(
                            text = loadError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.danger
                        )
                    } else {
                        CircularProgressIndicator(color = colors.ribbon)
                    }

                    // Crop Mask Overlay (Circle for Avatar, Rounded Frame for Banner)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val scrim = Color.Black.copy(alpha = 0.56f)
                        val guideColor = Color.White.copy(alpha = 0.92f)
                        if (!isBanner) {
                            val radius = (size.minDimension / 2f) * 0.92f
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val circlePath = Path().apply {
                                addOval(
                                    Rect(
                                        left = center.x - radius,
                                        top = center.y - radius,
                                        right = center.x + radius,
                                        bottom = center.y + radius
                                    )
                                )
                            }
                            clipPath(circlePath, clipOp = ClipOp.Difference) {
                                drawRect(color = scrim)
                            }
                            drawCircle(
                                color = guideColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        } else {
                            val pad = 8.dp.toPx()
                            val rectSize = Size(size.width - pad * 2, size.height - pad * 2)
                            val rectPath = Path().apply {
                                addRoundRect(
                                    androidx.compose.ui.geometry.RoundRect(
                                        left = pad,
                                        top = pad,
                                        right = pad + rectSize.width,
                                        bottom = pad + rectSize.height,
                                        cornerRadius = CornerRadius(12.dp.toPx())
                                    )
                                )
                            }
                            clipPath(rectPath, clipOp = ClipOp.Difference) {
                                drawRect(color = scrim)
                            }
                            drawRoundRect(
                                color = guideColor,
                                topLeft = Offset(pad, pad),
                                size = rectSize,
                                cornerRadius = CornerRadius(12.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                // Quick Scale Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "1x كامل" to 1f,
                        "1.5x متوازن" to 1.5f,
                        "2.2x مقرّب" to 2.2f
                    ).forEach { (label, presetZoom) ->
                        FilterChip(
                            selected = kotlin.math.abs(zoom - presetZoom) < 0.08f,
                            onClick = {
                                val (cx, cy) = clampOffsets(presetZoom, offsetX, offsetY)
                                zoom = presetZoom
                                offsetX = cx
                                offsetY = cy
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = editorialChipColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Precision Zoom Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = (zoom - 0.25f).coerceAtLeast(1f)
                            val (cx, cy) = clampOffsets(next, offsetX, offsetY)
                            zoom = next
                            offsetX = cx
                            offsetY = cy
                        }
                    ) {
                        Icon(Icons.Outlined.ZoomOut, contentDescription = "تصغير", tint = colors.inkSecondary)
                    }
                    Slider(
                        value = zoom,
                        onValueChange = { next ->
                            val (cx, cy) = clampOffsets(next, offsetX, offsetY)
                            zoom = next
                            offsetX = cx
                            offsetY = cy
                        },
                        valueRange = 1f..3.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.ribbon,
                            activeTrackColor = colors.ribbon,
                            inactiveTrackColor = colors.hairline
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val next = (zoom + 0.25f).coerceAtMost(3.5f)
                            val (cx, cy) = clampOffsets(next, offsetX, offsetY)
                            zoom = next
                            offsetX = cx
                            offsetY = cy
                        }
                    ) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = "تكبير", tint = colors.inkSecondary)
                    }
                }

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            zoom = 1f
                            offsetX = 0f
                            offsetY = 0f
                        },
                        enabled = !saving,
                        border = BorderStroke(1.dp, colors.hairline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Refresh, null, tint = colors.inkSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("إعادة ضبط", color = colors.inkSecondary)
                    }

                    Button(
                        onClick = {
                            val bmp = sourceBitmap ?: return@Button
                            scope.launch {
                                saving = true
                                val croppedPath = withContext(Dispatchers.IO) {
                                    renderCroppedBitmapToCache(
                                        cacheDir = context.cacheDir,
                                        source = bmp,
                                        viewportW = viewportSize.width.coerceAtLeast(1),
                                        viewportH = viewportSize.height.coerceAtLeast(1),
                                        zoom = zoom,
                                        offsetX = offsetX,
                                        offsetY = offsetY,
                                        targetW = targetW,
                                        targetH = targetH,
                                        prefix = if (isBanner) "cropped_banner" else "cropped_avatar"
                                    )
                                }
                                saving = false
                                if (croppedPath != null) {
                                    onCroppedReady(croppedPath)
                                } else {
                                    loadError = "تعذّر حفظ الصورة المقصوصة."
                                }
                            }
                        },
                        enabled = !saving && sourceBitmap != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.ribbon,
                            contentColor = colors.onRibbon
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(color = colors.onRibbon, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Outlined.Check, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("اعتماد وحفظ", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun decodeSampledBitmap(path: String, maxDim: Int): Bitmap? {
    val file = File(path)
    if (!file.exists()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
        sample *= 2
    }
    return BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })
}

private fun renderCroppedBitmapToCache(
    cacheDir: File,
    source: Bitmap,
    viewportW: Int,
    viewportH: Int,
    zoom: Float,
    offsetX: Float,
    offsetY: Float,
    targetW: Int,
    targetH: Int,
    prefix: String
): String? = runCatching {
    val vpW = viewportW.toFloat()
    val vpH = viewportH.toFloat()
    val baseScale = max(vpW / source.width.coerceAtLeast(1), vpH / source.height.coerceAtLeast(1))
    val totalScale = baseScale * zoom
    val drawnW = source.width * totalScale
    val drawnH = source.height * totalScale

    val imgLeftInVp = (vpW - drawnW) / 2f + offsetX
    val imgTopInVp = (vpH - drawnH) / 2f + offsetY

    val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val scaleToOutX = targetW / vpW
    val scaleToOutY = targetH / vpH

    val dstRect = RectF(
        imgLeftInVp * scaleToOutX,
        imgTopInVp * scaleToOutY,
        (imgLeftInVp + drawnW) * scaleToOutX,
        (imgTopInVp + drawnH) * scaleToOutY
    )
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(source, null, dstRect, paint)

    val outFile = File(cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(outFile).use { fos ->
        out.compress(Bitmap.CompressFormat.JPEG, 86, fos)
    }
    out.recycle()
    outFile.absolutePath
}.getOrNull()
