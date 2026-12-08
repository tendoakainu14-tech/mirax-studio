package com.medad.writersstudio.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.medad.writersstudio.data.PlotNote
import com.medad.writersstudio.data.WorldMapPin
import com.medad.writersstudio.ui.theme.MiraxIconSize
import com.medad.writersstudio.ui.theme.MiraxTheme
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Interactive Story Tension Curve & Horizontal Timeline Rail for the Plot Tab.
 * Tapping any node on the curve selects & jumps to that event in the timeline below.
 */
@Composable
fun InteractivePlotArcCanvas(
    notes: List<PlotNote>,
    selectedNoteId: String?,
    onSelectNote: (PlotNote) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    if (notes.isEmpty()) return

    val selected = notes.firstOrNull { it.id == selectedNoteId } ?: notes.first()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خط الحبكة وتصاعد التوتر",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "${notes.size} محطات",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }

            // Interactive Bezier Arc & Node Rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.canvas)
                    .border(1.dp, colors.hairline, RoundedCornerShape(8.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(notes) {
                            detectTapGestures { tapOffset ->
                                val padX = 28.dp.toPx()
                                val padY = 22.dp.toPx()
                                val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                                val usableH = (size.height - padY * 2).coerceAtLeast(1f)
                                var bestNote: PlotNote? = null
                                var bestDist = Float.MAX_VALUE
                                notes.forEachIndexed { idx, note ->
                                    val t = if (notes.size == 1) 0.5f else idx.toFloat() / (notes.size - 1).toFloat()
                                    // RTL flow: start from right edge toward left
                                    val x = size.width - padX - (t * usableW)
                                    val normY = 1f - ((note.tensionLevel.coerceIn(1, 5) - 1) / 4f)
                                    val y = padY + (normY * usableH)
                                    val d = hypot(tapOffset.x - x, tapOffset.y - y)
                                    if (d < bestDist && d <= 44.dp.toPx()) {
                                        bestDist = d
                                        bestNote = note
                                    }
                                }
                                bestNote?.let(onSelectNote)
                            }
                        }
                ) {
                    val padX = 28.dp.toPx()
                    val padY = 22.dp.toPx()
                    val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                    val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                    // Subtle horizontal tension reference lines
                    for (step in 0..2) {
                        val y = padY + (step / 2f) * usableH
                        drawLine(
                            color = colors.hairline,
                            start = Offset(padX, y),
                            end = Offset(size.width - padX, y),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )
                    }

                    val points = notes.mapIndexed { idx, note ->
                        val t = if (notes.size == 1) 0.5f else idx.toFloat() / (notes.size - 1).toFloat()
                        val x = size.width - padX - (t * usableW)
                        val normY = 1f - ((note.tensionLevel.coerceIn(1, 5) - 1) / 4f)
                        val y = padY + (normY * usableH)
                        Offset(x, y)
                    }

                    // Smooth cubic curve connecting story beats
                    if (points.size >= 2) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 0 until points.lastIndex) {
                                val p0 = points[i]
                                val p1 = points[i + 1]
                                val midX = (p0.x + p1.x) / 2f
                                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = colors.ribbon.copy(alpha = 0.82f),
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Draw interactive event nodes
                    points.forEachIndexed { idx, pt ->
                        val note = notes[idx]
                        val isSelected = note.id == selected.id
                        val nodeColor = if (note.isResolved) colors.sage else colors.ribbon

                        if (isSelected) {
                            drawCircle(
                                color = nodeColor.copy(alpha = 0.22f),
                                radius = 14.dp.toPx(),
                                center = pt
                            )
                        }
                        drawCircle(
                            color = colors.canvas,
                            radius = (if (isSelected) 7.5 else 6.0).dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = nodeColor,
                            radius = (if (isSelected) 5.5 else 4.2).dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            // Active Beat Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildString {
                            append(selected.arcStage)
                            if (selected.timelineLabel.isNotBlank()) {
                                append("  |  ")
                                append(selected.timelineLabel)
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ribbon
                    )
                    Text(
                        text = selected.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "التوتر ${selected.tensionLevel}/5",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

/**
 * Interactive World Map Card shown at the top of the Worldbuilding tab.
 * Lets authors upload a map, drop pins directly, inspect locations, or open full-screen map mode.
 */
@Composable
fun InteractiveWorldMapCard(
    mapImagePath: String?,
    pins: List<WorldMapPin>,
    onImportMap: suspend (android.net.Uri) -> String?,
    onSetMapPath: (String?) -> Unit,
    onAddPinAt: (xFraction: Float, yFraction: Float) -> Unit,
    onEditPin: (WorldMapPin) -> Unit,
    onDeletePin: (String) -> Unit,
    onOpenFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var placePinMode by remember { mutableStateOf(false) }
    var selectedPinId by remember { mutableStateOf<String?>(null) }

    val mapPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportMap(uri)
                if (path != null) onSetMapPath(path)
            }
        }
    }

    val selectedPin = remember(pins, selectedPinId) { pins.firstOrNull { it.id == selectedPinId } }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.hairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Map, contentDescription = null, tint = colors.ribbon, modifier = Modifier.size(MiraxIconSize.Md))
                    Column {
                        Text("خريطة العالم التفاعلية", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                        Text("${pins.size} مواقع محدّدة", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                    }
                }
                Row {
                    IconButton(onClick = { mapPicker.launch("image/*") }) {
                        Icon(
                            Icons.Outlined.AddPhotoAlternate,
                            contentDescription = if (mapImagePath == null) "رفع صورة خريطة العالم" else "تغيير صورة خريطة العالم",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                    IconButton(onClick = onOpenFullScreen) {
                        Icon(
                            Icons.Outlined.Fullscreen,
                            contentDescription = "عرض الخريطة بملء الشاشة",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(MiraxIconSize.Md)
                        )
                    }
                }
            }

            // Interactive Map Canvas
            WorldMapViewport(
                mapImagePath = mapImagePath,
                pins = pins,
                selectedPinId = selectedPinId,
                placePinMode = placePinMode,
                allowZoom = false,
                onTapEmpty = { x, y ->
                    if (placePinMode) {
                        placePinMode = false
                        onAddPinAt(x, y)
                    } else {
                        selectedPinId = null
                    }
                },
                onSelectPin = { pin -> selectedPinId = pin.id },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )

            // Action Row 1: Place Pin Mode
            OutlinedButton(
                onClick = { placePinMode = !placePinMode },
                border = BorderStroke(1.dp, if (placePinMode) colors.ribbon else colors.hairline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (placePinMode) colors.ribbonSoft else Color.Transparent,
                    contentColor = if (placePinMode) colors.ribbon else colors.inkPrimary
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                Icon(Icons.Outlined.AddLocationAlt, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Sm))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (placePinMode) "اضغط على الخريطة لوضع الدبوس" else "إضافة موقع على الخريطة",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Action Row 2: Upload / Change / Remove Map Image (Always clearly visible!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mapImagePath == null) {
                    Button(
                        onClick = { mapPicker.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.ribbon, contentColor = colors.onRibbon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("رفع صورة الخريطة", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    OutlinedButton(
                        onClick = { mapPicker.launch("image/*") },
                        border = BorderStroke(1.dp, colors.ribbon),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.ribbon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تغيير صورة الخريطة", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { onSetMapPath(null) },
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "إزالة صورة الخريطة", modifier = Modifier.size(MiraxIconSize.Sm))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إزالة", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Selected Pin Inspector
            if (selectedPin != null) {
                HorizontalDivider(color = colors.hairline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(selectedPin.category, style = MaterialTheme.typography.labelMedium, color = colors.cobalt)
                        Text(selectedPin.title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                        if (selectedPin.note.isNotBlank()) {
                            Text(selectedPin.note, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                        }
                    }
                    Row {
                        IconButton(onClick = { onEditPin(selectedPin) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "تعديل الموقع", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                        IconButton(onClick = {
                            onDeletePin(selectedPin.id)
                            selectedPinId = null
                        }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف الموقع", tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Sm))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenWorldMapDialog(
    mapImagePath: String?,
    pins: List<WorldMapPin>,
    onImportMap: suspend (android.net.Uri) -> String?,
    onSetMapPath: (String?) -> Unit,
    onAddPinAt: (Float, Float) -> Unit,
    onEditPin: (WorldMapPin) -> Unit,
    onDeletePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MiraxTheme.colors
    val scope = rememberCoroutineScope()
    var placePinMode by remember { mutableStateOf(false) }
    var selectedPinId by remember { mutableStateOf<String?>(null) }
    val selectedPin = remember(pins, selectedPinId) { pins.firstOrNull { it.id == selectedPinId } }

    val mapPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportMap(uri)
                if (path != null) onSetMapPath(path)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.canvas
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق الخريطة", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                    }
                    Text("خريطة العالم", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                    Row {
                        IconButton(onClick = { mapPicker.launch("image/*") }) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "تغيير صورة الخريطة", tint = colors.inkPrimary, modifier = Modifier.size(MiraxIconSize.Md))
                        }
                        if (mapImagePath != null) {
                            IconButton(onClick = { onSetMapPath(null) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "إزالة صورة الخريطة", tint = colors.danger, modifier = Modifier.size(MiraxIconSize.Md))
                            }
                        }
                        IconButton(onClick = { placePinMode = !placePinMode }) {
                            Icon(
                                Icons.Outlined.AddLocationAlt,
                                contentDescription = "وضع إضافة دبوس",
                                tint = if (placePinMode) colors.ribbon else colors.inkPrimary,
                                modifier = Modifier.size(MiraxIconSize.Md)
                            )
                        }
                    }
                }

                if (placePinMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.ribbonSoft)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "اضغط في أي مكان على الخريطة لإضافة موقع جديد",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ribbon
                        )
                    }
                }

                WorldMapViewport(
                    mapImagePath = mapImagePath,
                    pins = pins,
                    selectedPinId = selectedPinId,
                    placePinMode = placePinMode,
                    allowZoom = true,
                    onTapEmpty = { x, y ->
                        if (placePinMode) {
                            placePinMode = false
                            onAddPinAt(x, y)
                        } else {
                            selectedPinId = null
                        }
                    },
                    onSelectPin = { selectedPinId = it.id },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(12.dp)
                )

                if (selectedPin != null) {
                    HorizontalDivider(color = colors.hairline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(selectedPin.category, style = MaterialTheme.typography.labelMedium, color = colors.cobalt)
                            Text(selectedPin.title, style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                            if (selectedPin.note.isNotBlank()) {
                                Text(selectedPin.note, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditPin(selectedPin) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "تعديل", tint = colors.inkPrimary)
                            }
                            IconButton(onClick = {
                                onDeletePin(selectedPin.id)
                                selectedPinId = null
                            }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف", tint = colors.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldMapViewport(
    mapImagePath: String?,
    pins: List<WorldMapPin>,
    selectedPinId: String?,
    placePinMode: Boolean,
    allowZoom: Boolean,
    onTapEmpty: (xFraction: Float, yFraction: Float) -> Unit,
    onSelectPin: (WorldMapPin) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiraxTheme.colors
    val mapFile = remember(mapImagePath) { mapImagePath?.let { File(it) }?.takeIf { it.exists() } }
    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    LaunchedEffect(mapImagePath) {
        scale = 1f
        panX = 0f
        panY = 0f
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.canvas)
            .border(1.dp, if (placePinMode) colors.ribbon else colors.hairline, RoundedCornerShape(10.dp))
    ) {
        val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (allowZoom) {
                        Modifier.pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                                scale = newScale
                                if (newScale <= 1.02f) {
                                    panX = 0f
                                    panY = 0f
                                } else {
                                    val maxOffsetX = (boxW * (newScale - 1f)) / 2f
                                    val maxOffsetY = (boxH * (newScale - 1f)) / 2f
                                    panX = (panX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                                    panY = (panY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                                }
                            }
                        }
                    } else Modifier
                )
                .pointerInput(placePinMode, scale, panX, panY) {
                    detectTapGestures { offset ->
                        // Convert visual tap coordinates back to normalized map space
                        val unscaledX = ((offset.x - boxW / 2f - panX) / scale) + boxW / 2f
                        val unscaledY = ((offset.y - boxH / 2f - panY) / scale) + boxH / 2f
                        val fx = (unscaledX / boxW).coerceIn(0.03f, 0.97f)
                        val fy = (unscaledY / boxH).coerceIn(0.03f, 0.97f)
                        onTapEmpty(fx, fy)
                    }
                }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = panX
                    translationY = panY
                }
        ) {
            if (mapFile != null) {
                key(mapImagePath) {
                    AsyncImage(
                        model = mapFile,
                        contentDescription = "خريطة العالم",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                // Authentic Cartographic Coordinate Grid Canvas (works immediately even before uploading a map!)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 32.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(colors.hairline.copy(alpha = 0.7f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(colors.hairline.copy(alpha = 0.7f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                    // Subtle compass rose lines in center
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = 24.dp.toPx()
                    drawCircle(colors.hairline, radius = r, center = Offset(cx, cy), style = Stroke(1.2f))
                    drawLine(colors.hairline, Offset(cx - r * 1.3f, cy), Offset(cx + r * 1.3f, cy), strokeWidth = 1.2f)
                    drawLine(colors.hairline, Offset(cx, cy - r * 1.3f), Offset(cx, cy + r * 1.3f), strokeWidth = 1.2f)
                }

                if (pins.isEmpty()) {
                    Text(
                        text = "ارفع خريطة لعالمك أو ضع دبابيس المواقع مباشرة هنا",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                    )
                }
            }

            // Render Location Pins
            val pinHalfPx = with(density) { 14.dp.toPx() }
            pins.forEachIndexed { idx, pin ->
                val isSelected = pin.id == selectedPinId
                val px = (pin.xFraction * boxW - pinHalfPx).roundToInt()
                val py = (pin.yFraction * boxH - pinHalfPx).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(px, py) }
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.inkPrimary else colors.ribbon)
                        .border(2.dp, colors.canvas, CircleShape)
                        .clickable { onSelectPin(pin) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) colors.canvas else colors.onRibbon
                    )
                }
            }
        }

        if (allowZoom && scale > 1.05f) {
            IconButton(
                onClick = {
                    scale = 1f
                    panX = 0f
                    panY = 0f
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated.copy(alpha = 0.9f))
            ) {
                Icon(Icons.Outlined.RestartAlt, contentDescription = "إعادة ضبط التكبير", tint = colors.inkPrimary)
            }
        }
    }
}
