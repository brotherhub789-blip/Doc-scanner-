package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ImageEngine
import com.example.data.model.NormalizedPoint
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.PureBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.hypot
import kotlin.math.min

@Composable
fun CropPerspectiveScreen(
    imagePath: String,
    autoCrop: Boolean,
    onCancel: () -> Unit,
    onConfirm: (corners: List<NormalizedPoint>, rotationDegrees: Int) -> Unit
) {
    BackHandler { onCancel() }

    var rotation by remember { mutableIntStateOf(0) }
    var rawBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(imagePath) {
        rawBitmap = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(imagePath) }
    }

    val displayBitmap = remember(rawBitmap, rotation) {
        rawBitmap?.let { if (rotation % 360 == 0) it else ImageEngine.rotateBitmap(it, rotation.toFloat()) }
    }

    // Draggable 4 normalized corners: TL, TR, BR, BL
    val corners = remember {
        if (autoCrop) {
            mutableStateListOf(
                NormalizedPoint(0.08f, 0.08f),
                NormalizedPoint(0.92f, 0.08f),
                NormalizedPoint(0.92f, 0.92f),
                NormalizedPoint(0.08f, 0.92f)
            )
        } else {
            mutableStateListOf(
                NormalizedPoint(0.0f, 0.0f),
                NormalizedPoint(1.0f, 0.0f),
                NormalizedPoint(1.0f, 1.0f),
                NormalizedPoint(0.0f, 1.0f)
            )
        }
    }

    var isFullCrop by remember { mutableStateOf(!autoCrop) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var activeCornerIdx by remember { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Crop & Perspective",
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            Text(
                "Drag blue corners",
                style = MaterialTheme.typography.bodySmall,
                color = BlueSecondary
            )
        }

        // Interactive Crop Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp)
                .onSizeChanged { boxSize = it },
            contentAlignment = Alignment.Center
        ) {
            val bmp = displayBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Document to crop",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Calculate actual drawn image bounds inside Fit box
            fun imageRect(): Pair<Offset, Size> {
                val bw = (displayBitmap?.width ?: 1).toFloat()
                val bh = (displayBitmap?.height ?: 1).toFloat()
                val cw = boxSize.width.toFloat().coerceAtLeast(1f)
                val ch = boxSize.height.toFloat().coerceAtLeast(1f)
                val scale = min(cw / bw, ch / bh)
                val dw = bw * scale
                val dh = bh * scale
                return Offset((cw - dw) / 2f, (ch - dh) / 2f) to Size(dw, dh)
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(displayBitmap, boxSize) {
                        detectDragGestures(
                            onDragStart = { start ->
                                val (origin, sz) = imageRect()
                                var best = -1
                                var bestDist = 96f
                                corners.forEachIndexed { idx, pt ->
                                    val px = origin.x + pt.x * sz.width
                                    val py = origin.y + pt.y * sz.height
                                    val d = hypot(start.x - px, start.y - py)
                                    if (d < bestDist) {
                                        bestDist = d
                                        best = idx
                                    }
                                }
                                activeCornerIdx = best
                            },
                            onDragEnd = { activeCornerIdx = -1 },
                            onDragCancel = { activeCornerIdx = -1 },
                            onDrag = { change, _ ->
                                if (activeCornerIdx in 0..3) {
                                    change.consume()
                                    val (origin, sz) = imageRect()
                                    val nx = ((change.position.x - origin.x) / sz.width).coerceIn(0f, 1f)
                                    val ny = ((change.position.y - origin.y) / sz.height).coerceIn(0f, 1f)
                                    corners[activeCornerIdx] = NormalizedPoint(nx, ny)
                                    isFullCrop = false
                                }
                            }
                        )
                    }
            ) {
                val (origin, sz) = imageRect()
                val pts = corners.map { Offset(origin.x + it.x * sz.width, origin.y + it.y * sz.height) }
                if (pts.size == 4) {
                    val path = Path().apply {
                        moveTo(pts[0].x, pts[0].y)
                        lineTo(pts[1].x, pts[1].y)
                        lineTo(pts[2].x, pts[2].y)
                        lineTo(pts[3].x, pts[3].y)
                        close()
                    }
                    // Subtle blue tinted frame interior
                    drawPath(path, color = BlueSecondary.copy(alpha = 0.14f))
                    // Blue border lines
                    drawPath(path, color = BlueSecondary, style = Stroke(width = 5f))

                    // Midpoint edge dots
                    for (i in 0..3) {
                        val a = pts[i]
                        val b = pts[(i + 1) % 4]
                        drawCircle(BlueSecondary, radius = 8f, center = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f))
                    }

                    // Draggable corner handles
                    pts.forEachIndexed { idx, p ->
                        val active = idx == activeCornerIdx
                        drawCircle(
                            color = if (active) AmberPrimary else BlueSecondary,
                            radius = if (active) 24f else 18f,
                            center = p
                        )
                        drawCircle(Color.White, radius = 7f, center = p)
                    }
                }
            }
        }

        // Bottom Bar: Cancel (X), Full/Auto Crop, Rotate L, Rotate R, Confirm (✓)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CropActionButton("Cancel", Icons.Rounded.Close, CrispWhite, "crop_cancel") { onCancel() }
            CropActionButton(
                if (isFullCrop) "Auto Crop" else "Full",
                Icons.Rounded.CropFree,
                if (isFullCrop) AmberPrimary else BlueSecondary,
                "crop_toggle_full"
            ) {
                isFullCrop = !isFullCrop
                if (isFullCrop) {
                    corners[0] = NormalizedPoint(0f, 0f)
                    corners[1] = NormalizedPoint(1f, 0f)
                    corners[2] = NormalizedPoint(1f, 1f)
                    corners[3] = NormalizedPoint(0f, 1f)
                } else {
                    corners[0] = NormalizedPoint(0.08f, 0.08f)
                    corners[1] = NormalizedPoint(0.92f, 0.08f)
                    corners[2] = NormalizedPoint(0.92f, 0.92f)
                    corners[3] = NormalizedPoint(0.08f, 0.92f)
                }
            }
            CropActionButton("Rotate L", Icons.Rounded.RotateLeft, CrispWhite, "crop_rotate_left") {
                rotation = (rotation + 270) % 360
            }
            CropActionButton("Rotate R", Icons.Rounded.RotateRight, CrispWhite, "crop_rotate_right") {
                rotation = (rotation + 90) % 360
            }
            CropActionButton("Done", Icons.Rounded.Check, AmberPrimary, "crop_confirm") {
                onConfirm(corners.toList(), rotation)
            }
        }
    }
}

@Composable
private fun CropActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
