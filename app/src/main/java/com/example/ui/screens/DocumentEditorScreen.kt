package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropRotate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.ShapeLine
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.ImageEngine
import com.example.data.model.EditorTool
import com.example.data.model.EditorWorkingState
import com.example.data.model.FilterPreset
import com.example.data.model.ImageOverlay
import com.example.data.model.NormalizedPoint
import com.example.data.model.PageEntity
import com.example.data.model.ScanMode
import com.example.data.model.ShapeOverlay
import com.example.data.model.SignatureEntity
import com.example.data.model.StickerOverlay
import com.example.data.model.StrokeOverlay
import com.example.data.model.TextOverlay
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.components.DarkColorPickerDialog
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

@Composable
fun DocumentEditorScreen(
    docId: String,
    page: PageEntity,
    signatures: List<SignatureEntity>,
    onBack: () -> Unit,
    onSave: (EditorWorkingState) -> Unit,
    onSaveSignature: (String, Bitmap) -> Unit,
    onDeleteSignature: (String) -> Unit,
    onOpenSignatureScanner: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var filterThumbs by remember { mutableStateOf<Map<FilterPreset, Bitmap>>(emptyMap()) }

    var state by remember(page.id) {
        mutableStateOf(
            EditorWorkingState(
                filter = runCatching { FilterPreset.valueOf(page.filterName) }.getOrDefault(FilterPreset.ORIGINAL),
                filterIntensity = page.filterIntensity,
                rotationDegrees = page.rotationDegrees,
                fineAngle = page.fineAngle,
                flipH = page.flipHorizontal,
                brightness = page.brightness,
                contrast = page.contrast,
                saturation = page.saturation,
                exposure = page.exposure
            )
        )
    }

    LaunchedEffect(page.originalImagePath) {
        val loaded = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(page.originalImagePath) }
        sourceBitmap = loaded
        if (loaded != null) {
            filterThumbs = withContext(Dispatchers.Default) {
                val mini = ImageEngine.renderThumbnail(page.originalImagePath, 110) ?: return@withContext emptyMap()
                FilterPreset.entries.associateWith { preset ->
                    ImageEngine.applyFilterPreview(mini, preset, 1f)
                }
            }
        }
    }

    var activeTool by remember { mutableStateOf(EditorTool.COLOR_FILTER) }
    var showMorePopup by remember { mutableStateOf(false) }
    var showSignatureSheet by remember { mutableStateOf(false) }
    var showColorPickerFor by remember { mutableStateOf<String?>(null) } // "brush", "text", "text_bg", "watermark"
    var editingTextId by remember { mutableStateOf<String?>(null) }
    var selectedTextId by remember { mutableStateOf<String?>(null) }

    // Brush / Eraser / Highlight state
    var brushColor by remember { mutableIntStateOf(0xFFFFB300.toInt()) }
    var brushSize by remember { mutableFloatStateOf(14f) }
    var eraserMode by remember { mutableStateOf(true) }
    var activeStrokePoints by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }

    // Adjust metric tab
    var adjustTab by remember { mutableIntStateOf(0) } // 0=Brightness, 1=Contrast, 2=Saturation, 3=Exposure

    // Overlay canvas measured size
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    // Insert picture picker
    val insertPictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val file = withContext(Dispatchers.IO) {
                    val out = File(context.cacheDir, "overlay_${System.currentTimeMillis()}.jpg")
                    context.contentResolver.openInputStream(uri)?.use { inp ->
                        FileOutputStream(out).use { inp.copyTo(it) }
                    }
                    out
                }
                state = state.copy(
                    images = state.images + ImageOverlay(imagePath = file.absolutePath, scale = 0.36f)
                )
                onMessage("Picture inserted — drag to position")
            }
        }
    }

    val composeColorMatrix = remember(
        state.filter, state.filterIntensity, state.brightness, state.contrast, state.saturation, state.exposure
    ) {
        val m = ImageEngine.buildColorMatrix(
            filter = state.filter,
            intensity = state.filterIntensity,
            brightness = state.brightness,
            contrast = state.contrast,
            saturation = state.saturation,
            exposure = state.exposure
        )
        ColorMatrix(m.array)
    }

    val drawingToolActive = activeTool == EditorTool.ERASER || activeTool == EditorTool.DOODLE || activeTool == EditorTool.HIGHLIGHT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CrispWhite)
            }
            Text(
                "Edit Document",
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            IconButton(
                onClick = { onSave(state) },
                modifier = Modifier.testTag("editor_confirm_save")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Save edits", tint = AmberPrimary, modifier = Modifier.size(28.dp))
            }
        }

        // Center Live Canvas Preview
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .onSizeChanged { canvasSize = it },
            contentAlignment = Alignment.Center
        ) {
            val bmp = sourceBitmap
            if (bmp != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = state.rotationDegrees.toFloat() + state.fineAngle
                            scaleX = if (state.flipH) -1f else 1f
                        }
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Editable page",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.colorMatrix(composeColorMatrix),
                        modifier = Modifier.fillMaxSize()
                    )

                    // Color Effect Tint Overlay
                    if (state.colorEffectTint != null && state.colorEffectAlpha > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(state.colorEffectTint!!).copy(alpha = state.colorEffectAlpha))
                        )
                    }

                    // Strokes Layer (Doodle / Eraser / Highlight) + Live Drawing Pointer Input
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (drawingToolActive) {
                                    Modifier.pointerInput(activeTool, brushColor, brushSize, eraserMode) {
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                                val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                                activeStrokePoints = listOf(NormalizedPoint(nx, ny))
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                                                val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                                                activeStrokePoints = activeStrokePoints + NormalizedPoint(nx, ny)
                                            },
                                            onDragEnd = {
                                                if (activeStrokePoints.size > 1) {
                                                    val isEraser = activeTool == EditorTool.ERASER && eraserMode
                                                    val isHighlight = activeTool == EditorTool.HIGHLIGHT
                                                    state = state.copy(
                                                        strokes = state.strokes + StrokeOverlay(
                                                            points = activeStrokePoints,
                                                            colorArgb = if (isHighlight) 0xFFFFEB3B.toInt() else brushColor,
                                                            strokeWidth = if (isHighlight) brushSize * 1.9f else brushSize,
                                                            isEraser = isEraser,
                                                            isHighlight = isHighlight,
                                                            alpha = if (isHighlight) 0.4f else 1f
                                                        )
                                                    )
                                                }
                                                activeStrokePoints = emptyList()
                                            }
                                        )
                                    }
                                } else Modifier
                            )
                    ) {
                        val w = size.width
                        val h = size.height
                        fun drawStroke(pts: List<NormalizedPoint>, color: Color, sw: Float, alpha: Float, isHl: Boolean) {
                            if (pts.size < 2) return
                            val path = Path().apply {
                                moveTo(pts[0].x * w, pts[0].y * h)
                                for (i in 1 until pts.size) lineTo(pts[i].x * w, pts[i].y * h)
                            }
                            drawPath(
                                path,
                                color = color.copy(alpha = alpha),
                                style = Stroke(
                                    width = sw * 1.5f,
                                    cap = if (isHl) StrokeCap.Square else StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                        state.strokes.forEach { st ->
                            drawStroke(
                                st.points,
                                if (st.isEraser) Color.White else Color(st.colorArgb),
                                st.strokeWidth,
                                st.alpha,
                                st.isHighlight
                            )
                        }
                        if (activeStrokePoints.size > 1) {
                            val isEraser = activeTool == EditorTool.ERASER && eraserMode
                            val isHl = activeTool == EditorTool.HIGHLIGHT
                            drawStroke(
                                activeStrokePoints,
                                if (isEraser) Color.White else if (isHl) Color.Yellow else Color(brushColor),
                                if (isHl) brushSize * 1.9f else brushSize,
                                if (isHl) 0.4f else 1f,
                                isHl
                            )
                        }

                        // Shapes
                        state.shapes.forEach { sh ->
                            val cx = sh.x * w
                            val cy = sh.y * h
                            val rw = sh.width * w / 2f
                            val rh = sh.height * h / 2f
                            val col = Color(sh.colorArgb)
                            when (sh.shapeType) {
                                "CIRCLE" -> drawOval(
                                    color = col,
                                    topLeft = Offset(cx - rw, cy - rh),
                                    size = androidx.compose.ui.geometry.Size(rw * 2f, rh * 2f),
                                    style = Stroke(width = sh.strokeWidth)
                                )
                                "LINE", "ARROW" -> {
                                    drawLine(col, Offset(cx - rw, cy), Offset(cx + rw, cy), strokeWidth = sh.strokeWidth)
                                    if (sh.shapeType == "ARROW") {
                                        drawLine(col, Offset(cx + rw, cy), Offset(cx + rw - 24f, cy - 18f), sh.strokeWidth)
                                        drawLine(col, Offset(cx + rw, cy), Offset(cx + rw - 24f, cy + 18f), sh.strokeWidth)
                                    }
                                }
                                else -> drawRect(
                                    color = col,
                                    topLeft = Offset(cx - rw, cy - rh),
                                    size = androidx.compose.ui.geometry.Size(rw * 2f, rh * 2f),
                                    style = Stroke(width = sh.strokeWidth)
                                )
                            }
                        }
                    }

                    // Watermark Live Preview
                    if (state.watermark.enabled && state.watermark.text.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = state.watermark.angle },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = state.watermark.text,
                                color = Color(state.watermark.colorArgb).copy(alpha = state.watermark.opacity),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Draggable Image & Signature Overlays
                    state.images.forEach { img ->
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (img.x * canvasSize.width - 70).roundToInt(),
                                        (img.y * canvasSize.height - 40).roundToInt()
                                    )
                                }
                                .size(width = (180 * img.scale / 0.35f).dp.coerceIn(72.dp, 220.dp), height = 84.dp)
                                .border(1.dp, AmberPrimary.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                .pointerInput(img.id, canvasSize) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        val nx = (img.x + drag.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        val ny = (img.y + drag.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        state = state.copy(
                                            images = state.images.map { if (it.id == img.id) it.copy(x = nx, y = ny) else it }
                                        )
                                    }
                                }
                        ) {
                            AsyncImage(
                                model = File(img.imagePath),
                                contentDescription = "Overlay",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Draggable Text Overlays with yellow corner handles
                    state.texts.forEach { t ->
                        val isSelected = selectedTextId == t.id
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (t.x * canvasSize.width - 80).roundToInt(),
                                        (t.y * canvasSize.height - 28).roundToInt()
                                    )
                                }
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) AmberPrimary else AmberPrimary.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .background(Color(t.bgColorArgb), RoundedCornerShape(4.dp))
                                .graphicsLayer {
                                    rotationZ = t.rotation
                                    alpha = t.opacity
                                    scaleX = if (t.flipH) -1f else 1f
                                    scaleY = if (t.flipV) -1f else 1f
                                }
                                .clickable {
                                    if (isSelected) editingTextId = t.id else selectedTextId = t.id
                                    activeTool = EditorTool.TEXT
                                }
                                .pointerInput(t.id, canvasSize) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        val nx = (t.x + drag.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        val ny = (t.y + drag.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        state = state.copy(
                                            texts = state.texts.map { if (it.id == t.id) it.copy(x = nx, y = ny) else it }
                                        )
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = t.text,
                                color = Color(t.colorArgb),
                                fontSize = (18f * t.scale).sp,
                                fontFamily = when (t.fontFamily) {
                                    "Serif" -> FontFamily.Serif
                                    "Mono" -> FontFamily.Monospace
                                    else -> FontFamily.SansSerif
                                },
                                fontWeight = if (t.fontFamily == "Bold") FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    // Draggable Stickers
                    state.stickers.forEach { st ->
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (st.x * canvasSize.width - 28).roundToInt(),
                                        (st.y * canvasSize.height - 28).roundToInt()
                                    )
                                }
                                .pointerInput(st.id, canvasSize) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        val nx = (st.x + drag.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        val ny = (st.y + drag.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                                        state = state.copy(
                                            stickers = state.stickers.map { if (it.id == st.id) it.copy(x = nx, y = ny) else it }
                                        )
                                    }
                                }
                        ) {
                            Text(st.symbol, fontSize = (36f * st.scale).sp)
                        }
                    }
                }
            }
        }

        // Active Tool Sub-Panel
        Surface(
            color = DarkSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (activeTool) {
                    EditorTool.CROP_ROTATE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Straighten Angle", style = MaterialTheme.typography.labelMedium, color = MutedGrey)
                            Text(
                                String.format("%.1f°", state.fineAngle),
                                fontFamily = JetBrainsMono,
                                color = AmberPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // Tick scale visual + -45°..+45° slider
                        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                            val ticks = 19
                            for (i in 0 until ticks) {
                                val x = size.width * i / (ticks - 1)
                                val center = i == ticks / 2
                                drawLine(
                                    if (center) AmberPrimary else MutedGrey.copy(alpha = 0.5f),
                                    Offset(x, if (center) 0f else 4f),
                                    Offset(x, size.height),
                                    if (center) 3f else 1.5f
                                )
                            }
                        }
                        Slider(
                            value = state.fineAngle,
                            onValueChange = { state = state.copy(fineAngle = it) },
                            valueRange = -45f..45f,
                            colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MiniSubAction("Flip H", Icons.Rounded.Flip) { state = state.copy(flipH = !state.flipH) }
                            MiniSubAction("Rotate L", Icons.Rounded.RotateLeft) {
                                state = state.copy(rotationDegrees = (state.rotationDegrees + 270) % 360)
                            }
                            MiniSubAction("Rotate R", Icons.Rounded.RotateRight) {
                                state = state.copy(rotationDegrees = (state.rotationDegrees + 90) % 360)
                            }
                            MiniSubAction("Reset", Icons.Rounded.AutoFixHigh) {
                                state = state.copy(fineAngle = 0f, rotationDegrees = 0, flipH = false)
                            }
                        }
                    }

                    EditorTool.COLOR_FILTER -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Intensity", color = MutedGrey, style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = state.filterIntensity,
                                onValueChange = { state = state.copy(filterIntensity = it) },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            Text("${(state.filterIntensity * 100).roundToInt()}%", fontFamily = JetBrainsMono, color = AmberPrimary, fontSize = 11.sp)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(FilterPreset.entries) { preset ->
                                val selected = state.filter == preset
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .testTag("filter_${preset.name.lowercase()}")
                                        .clickable { state = state.copy(filter = preset) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 58.dp, height = 68.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(if (selected) 2.dp else 1.dp, if (selected) AmberPrimary else DarkBorder, RoundedCornerShape(8.dp))
                                            .background(DarkCardElevated)
                                    ) {
                                        val tb = filterThumbs[preset]
                                        if (tb != null) {
                                            Image(
                                                bitmap = tb.asImageBitmap(),
                                                contentDescription = preset.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        preset.label,
                                        fontSize = 10.sp,
                                        color = if (selected) AmberPrimary else CrispWhite,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    EditorTool.ERASER, EditorTool.DOODLE, EditorTool.HIGHLIGHT -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (activeTool == EditorTool.ERASER) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (eraserMode) AmberPrimary else DarkCardElevated,
                                    modifier = Modifier.clickable { eraserMode = true }
                                ) {
                                    Text("Erase", color = if (eraserMode) Color.Black else CrispWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (!eraserMode) BlueSecondary else DarkCardElevated,
                                    modifier = Modifier.clickable { eraserMode = false }
                                ) {
                                    Text("Color Brush", color = CrispWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp)
                                }
                            } else {
                                Text(
                                    if (activeTool == EditorTool.HIGHLIGHT) "Drag to highlight" else "Draw freehand on page",
                                    color = MutedGrey,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(brushColor))
                                    .border(2.dp, CrispWhite, CircleShape)
                                    .clickable { showColorPickerFor = "brush" }
                            )
                            IconButton(onClick = {
                                if (state.strokes.isNotEmpty()) state = state.copy(strokes = state.strokes.dropLast(1))
                            }) {
                                Icon(Icons.Rounded.Delete, "Undo stroke", tint = MutedGrey)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Size", color = MutedGrey, style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = brushSize,
                                onValueChange = { brushSize = it },
                                valueRange = 4f..42f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            Text("${brushSize.roundToInt()}", fontFamily = JetBrainsMono, color = AmberPrimary, fontSize = 11.sp)
                        }
                    }

                    EditorTool.WATERMARK -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Watermark Overlay", color = CrispWhite, fontWeight = FontWeight.Medium)
                            Switch(
                                checked = state.watermark.enabled,
                                onCheckedChange = { state = state.copy(watermark = state.watermark.copy(enabled = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = AmberPrimary)
                            )
                        }
                        if (state.watermark.enabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = state.watermark.text,
                                    onValueChange = { state = state.copy(watermark = state.watermark.copy(text = it)) },
                                    singleLine = true,
                                    label = { Text("Watermark text") },
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(state.watermark.colorArgb))
                                        .border(2.dp, CrispWhite, CircleShape)
                                        .clickable { showColorPickerFor = "watermark" }
                                )
                            }
                            Slider(
                                value = state.watermark.opacity,
                                onValueChange = { state = state.copy(watermark = state.watermark.copy(opacity = it)) },
                                valueRange = 0.08f..0.75f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                            )
                        }
                    }

                    EditorTool.TEXT -> {
                        val activeText = state.texts.find { it.id == selectedTextId } ?: state.texts.lastOrNull()
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                MiniSubAction("Add New", Icons.Rounded.Add) {
                                    val newT = TextOverlay()
                                    state = state.copy(texts = state.texts + newT)
                                    selectedTextId = newT.id
                                }
                            }
                            if (activeText != null) {
                                item { MiniSubAction("Edit", Icons.Rounded.TextFields) { editingTextId = activeText.id } }
                                item {
                                    MiniSubAction("Font", Icons.Rounded.FormatColorText) {
                                        val next = when (activeText.fontFamily) {
                                            "Sans" -> "Serif"
                                            "Serif" -> "Mono"
                                            "Mono" -> "Bold"
                                            else -> "Sans"
                                        }
                                        state = state.copy(texts = state.texts.map { if (it.id == activeText.id) it.copy(fontFamily = next) else it })
                                        onMessage("Font: $next")
                                    }
                                }
                                item { MiniSubAction("Color", Icons.Rounded.Palette) { showColorPickerFor = "text" } }
                                item { MiniSubAction("BG", Icons.Rounded.FormatColorFill) { showColorPickerFor = "text_bg" } }
                                item {
                                    MiniSubAction("Align", Icons.Rounded.FormatAlignCenter) {
                                        val next = (activeText.align + 1) % 3
                                        state = state.copy(texts = state.texts.map { if (it.id == activeText.id) it.copy(align = next) else it })
                                    }
                                }
                                item {
                                    MiniSubAction("Flip H", Icons.Rounded.Flip) {
                                        state = state.copy(texts = state.texts.map { if (it.id == activeText.id) it.copy(flipH = !it.flipH) else it })
                                    }
                                }
                                item {
                                    MiniSubAction("Shadow", Icons.Rounded.Layers) {
                                        state = state.copy(texts = state.texts.map { if (it.id == activeText.id) it.copy(hasShadow = !it.hasShadow) else it })
                                    }
                                }
                                item {
                                    MiniSubAction("Delete", Icons.Rounded.Delete) {
                                        state = state.copy(texts = state.texts.filterNot { it.id == activeText.id })
                                        selectedTextId = null
                                    }
                                }
                            }
                        }
                        if (activeText != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Opacity", color = MutedGrey, style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = activeText.opacity,
                                    onValueChange = { op ->
                                        state = state.copy(texts = state.texts.map { if (it.id == activeText.id) it.copy(opacity = op) else it })
                                    },
                                    valueRange = 0.2f..1f,
                                    colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    EditorTool.ADJUST -> {
                        val tabs = listOf("Brightness", "Contrast", "Saturation", "Exposure")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(tabs.indices.toList()) { i ->
                                val active = adjustTab == i
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) AmberPrimary else DarkCardElevated,
                                    modifier = Modifier.clickable { adjustTab = i }
                                ) {
                                    Text(
                                        tabs[i],
                                        color = if (active) Color.Black else CrispWhite,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        when (adjustTab) {
                            0 -> Slider(
                                value = state.brightness,
                                onValueChange = { state = state.copy(brightness = it) },
                                valueRange = -0.6f..0.6f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                            )
                            1 -> Slider(
                                value = state.contrast,
                                onValueChange = { state = state.copy(contrast = it) },
                                valueRange = 0.5f..1.8f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                            )
                            2 -> Slider(
                                value = state.saturation,
                                onValueChange = { state = state.copy(saturation = it) },
                                valueRange = 0f..2f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                            )
                            3 -> Slider(
                                value = state.exposure,
                                onValueChange = { state = state.copy(exposure = it) },
                                valueRange = -0.6f..0.6f,
                                colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                            )
                        }
                    }

                    EditorTool.STICKER -> {
                        val stickers = listOf("✅", "⭐", "📌", "APPROVED", "PAID", "DRAFT", "URGENT", "💯", "🔒", "✍️")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(stickers) { sym ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DarkCardElevated,
                                    modifier = Modifier.clickable {
                                        state = state.copy(stickers = state.stickers + StickerOverlay(symbol = sym))
                                    }
                                ) {
                                    Text(
                                        sym,
                                        fontSize = if (sym.length > 2) 13.sp else 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    EditorTool.SHAPE -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf("RECT" to "Box", "CIRCLE" to "Circle", "LINE" to "Line", "ARROW" to "Arrow").forEach { (type, label) ->
                                MiniSubAction(label, Icons.Rounded.ShapeLine) {
                                    state = state.copy(shapes = state.shapes + ShapeOverlay(shapeType = type, colorArgb = brushColor))
                                }
                            }
                        }
                    }

                    EditorTool.OVERLAY -> {
                        val tints = listOf(
                            null to "None",
                            0xFFFFB300.toInt() to "Warm",
                            0xFF2196F3.toInt() to "Cool",
                            0xFF795548.toInt() to "Sepia",
                            0xFF4CAF50.toInt() to "Mint"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(tints) { (tint, label) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (tint != null) Color(tint).copy(alpha = 0.35f) else DarkCardElevated,
                                    border = BorderStroke(1.dp, if (state.colorEffectTint == tint) AmberPrimary else DarkBorder),
                                    modifier = Modifier.clickable {
                                        state = state.copy(colorEffectTint = tint, colorEffectAlpha = if (tint == null) 0f else 0.18f)
                                    }
                                ) {
                                    Text(label, color = CrispWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }

        // Bottom Scrollable Main Toolbar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .navigationBarsPadding()
        ) {
            val tools = listOf(
                Triple(EditorTool.CROP_ROTATE, "Crop Rotate", Icons.Rounded.CropRotate),
                Triple(EditorTool.COLOR_FILTER, "Color Filter", Icons.Rounded.Palette),
                Triple(EditorTool.ERASER, "Eraser", Icons.Rounded.Brush),
                Triple(EditorTool.SIGNATURE, "Signature", Icons.Rounded.Draw),
                Triple(EditorTool.WATERMARK, "Watermark", Icons.Rounded.WaterDrop),
                Triple(EditorTool.HIGHLIGHT, "Highlight", Icons.Rounded.BorderColor),
                Triple(EditorTool.TEXT, "Text", Icons.Rounded.TextFields),
                Triple(EditorTool.DOODLE, "Doodle", Icons.Rounded.Gesture),
                Triple(EditorTool.COPY, "Copy", Icons.Rounded.ContentCopy)
            )
            items(tools) { (tool, label, icon) ->
                val selected = activeTool == tool
                EditorToolbarItem(label, icon, selected) {
                    when (tool) {
                        EditorTool.SIGNATURE -> showSignatureSheet = true
                        EditorTool.TEXT -> {
                            activeTool = EditorTool.TEXT
                            if (state.texts.isEmpty()) {
                                val t = TextOverlay()
                                state = state.copy(texts = listOf(t))
                                selectedTextId = t.id
                            }
                        }
                        EditorTool.COPY -> {
                            val srcText = state.texts.find { it.id == selectedTextId } ?: state.texts.lastOrNull()
                            if (srcText != null) {
                                val dup = srcText.copy(id = java.util.UUID.randomUUID().toString(), x = (srcText.x + 0.08f).coerceAtMost(0.9f), y = (srcText.y + 0.08f).coerceAtMost(0.9f))
                                state = state.copy(texts = state.texts + dup)
                                selectedTextId = dup.id
                                onMessage("Duplicated text overlay")
                            } else {
                                onMessage("Select a text box or sticker to duplicate")
                            }
                        }
                        else -> activeTool = tool
                    }
                }
            }
            item {
                EditorToolbarItem("More", Icons.Rounded.MoreHoriz, showMorePopup) {
                    showMorePopup = true
                }
            }
        }
    }

    // More Popup Grid
    if (showMorePopup) {
        BlueHeaderDialog(title = "More Editing Tools", onDismiss = { showMorePopup = false }) {
            val moreItems = listOf(
                Triple("Adjust", Icons.Rounded.Tune, EditorTool.ADJUST),
                Triple("Picture", Icons.Rounded.Image, null),
                Triple("Shapes", Icons.Rounded.ShapeLine, EditorTool.SHAPE),
                Triple("Overlay", Icons.Rounded.Layers, EditorTool.OVERLAY),
                Triple("Color Effect", Icons.Rounded.Palette, EditorTool.OVERLAY),
                Triple("Stickers", Icons.Rounded.EmojiEmotions, EditorTool.STICKER)
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(180.dp)
            ) {
                items(moreItems) { (label, icon, tool) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkCardElevated,
                        modifier = Modifier.clickable {
                            showMorePopup = false
                            if (tool != null) activeTool = tool
                            else insertPictureLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Icon(icon, label, tint = AmberPrimary)
                            Spacer(Modifier.height(6.dp))
                            Text(label, color = CrispWhite, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // Signature Bottom Sheet
    if (showSignatureSheet) {
        SignatureBottomSheet(
            existingSignatures = signatures,
            onDismiss = { showSignatureSheet = false },
            onCaptureRequest = onOpenSignatureScanner,
            onSaveAndPlace = { name, bmp ->
                scope.launch {
                    val out = withContext(Dispatchers.IO) {
                        val f = File(context.cacheDir, "sig_place_${System.currentTimeMillis()}.png")
                        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        f
                    }
                    onSaveSignature(name, bmp)
                    state = state.copy(images = state.images + ImageOverlay(imagePath = out.absolutePath, scale = 0.36f, isSignature = true))
                }
            },
            onPlaceExisting = { sig ->
                state = state.copy(images = state.images + ImageOverlay(imagePath = sig.imagePath, scale = 0.36f, isSignature = true))
            },
            onDeleteExisting = onDeleteSignature
        )
    }

    // Color Picker Dialog
    showColorPickerFor?.let { target ->
        val initColor = when (target) {
            "text" -> state.texts.find { it.id == selectedTextId }?.colorArgb ?: AndroidColor.BLACK
            "text_bg" -> state.texts.find { it.id == selectedTextId }?.bgColorArgb ?: AndroidColor.YELLOW
            "watermark" -> state.watermark.colorArgb
            else -> brushColor
        }
        DarkColorPickerDialog(
            initialColor = initColor,
            onDismiss = { showColorPickerFor = null },
            onSelect = { col ->
                when (target) {
                    "brush" -> { brushColor = col; eraserMode = false }
                    "watermark" -> state = state.copy(watermark = state.watermark.copy(colorArgb = col))
                    "text" -> state = state.copy(texts = state.texts.map { if (it.id == selectedTextId) it.copy(colorArgb = col) else it })
                    "text_bg" -> state = state.copy(texts = state.texts.map { if (it.id == selectedTextId) it.copy(bgColorArgb = col) else it })
                }
                showColorPickerFor = null
            }
        )
    }

    // Edit Text Dialog
    editingTextId?.let { tid ->
        val current = state.texts.find { it.id == tid }
        if (current != null) {
            TextInputDialog(
                title = "Edit Text",
                initialValue = current.text,
                label = "Text",
                singleLine = false,
                onDismiss = { editingTextId = null },
                onConfirm = { newText ->
                    state = state.copy(texts = state.texts.map { if (it.id == tid) it.copy(text = newText.ifBlank { "Text" }) else it })
                    editingTextId = null
                }
            )
        }
    }
}

@Composable
private fun EditorToolbarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AmberPrimary.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) AmberPrimary else CrispWhite, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            fontSize = 11.sp,
            color = if (selected) AmberPrimary else MutedGrey,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun MiniSubAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = CrispWhite, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, color = MutedGrey)
    }
}
