package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.SignatureEntity
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.MutedGrey
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignatureBottomSheet(
    existingSignatures: List<SignatureEntity>,
    onDismiss: () -> Unit,
    onCaptureRequest: () -> Unit,
    onSaveAndPlace: (name: String, bitmap: Bitmap) -> Unit,
    onPlaceExisting: (SignatureEntity) -> Unit,
    onDeleteExisting: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(1) } // default to Create
    val tabs = listOf("Capture", "Create", "Text", "Existing")

    var strokeWidth by remember { mutableFloatStateOf(7f) }
    var inkColor by remember { mutableIntStateOf(AndroidColor.BLACK) }
    var typedSig by remember { mutableStateOf("A. Morgan") }
    var sigBoxSize by remember { mutableStateOf(IntSize(600, 260)) }
    val paths = remember { mutableStateListOf<List<Offset>>() }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        contentColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                "Add Signature",
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkCard,
                contentColor = AmberPrimary
            ) {
                tabs.forEachIndexed { i, title ->
                    Tab(
                        selected = selectedTab == i,
                        onClick = { selectedTab = i },
                        text = {
                            Text(
                                title,
                                color = if (selectedTab == i) AmberPrimary else MutedGrey,
                                fontWeight = if (selectedTab == i) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            when (selectedTab) {
                0 -> {
                    // Capture tab
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Draw, null, tint = BlueSecondary, modifier = Modifier.size(48.dp))
                        Text(
                            "Scan a handwritten signature on white paper",
                            color = MutedGrey,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                onDismiss()
                                onCaptureRequest()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black)
                        ) {
                            Text("Open Signature Scanner", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                1 -> {
                    // Create white drawing canvas box + blue CLEAR button + amber stroke-width slider
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, DarkBorder, RoundedCornerShape(12.dp))
                                .onSizeChanged { sigBoxSize = it }
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectDragGestures(
                                            onDragStart = { pt -> currentPath = listOf(pt) },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                currentPath = currentPath + change.position
                                            },
                                            onDragEnd = {
                                                if (currentPath.size > 1) paths.add(currentPath)
                                                currentPath = emptyList()
                                            }
                                        )
                                    }
                            ) {
                                fun drawPts(pts: List<Offset>) {
                                    if (pts.size < 2) return
                                    val p = Path().apply {
                                        moveTo(pts[0].x, pts[0].y)
                                        for (k in 1 until pts.size) lineTo(pts[k].x, pts[k].y)
                                    }
                                    drawPath(
                                        p,
                                        color = Color(inkColor),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                                paths.forEach { drawPts(it) }
                                drawPts(currentPath)
                            }

                            if (paths.isEmpty() && currentPath.isEmpty()) {
                                Text(
                                    "Sign here",
                                    color = Color(0xFFB0B0B0),
                                    fontStyle = FontStyle.Italic,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }

                            TextButton(
                                onClick = {
                                    paths.clear()
                                    currentPath = emptyList()
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                            ) {
                                Text("CLEAR", color = BlueSecondary, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Ink colors + stroke width slider
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(AndroidColor.BLACK, 0xFF1565C0.toInt(), 0xFFC62828.toInt()).forEach { col ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(col))
                                        .border(
                                            width = if (inkColor == col) 3.dp else 1.dp,
                                            color = if (inkColor == col) AmberPrimary else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { inkColor = col }
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Slider(
                                value = strokeWidth,
                                onValueChange = { strokeWidth = it },
                                valueRange = 3f..18f,
                                colors = SliderDefaults.colors(
                                    thumbColor = AmberPrimary,
                                    activeTrackColor = AmberPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                val bmp = renderPathsToTransparentBitmap(
                                    paths.toList(),
                                    sigBoxSize.width.coerceAtLeast(300),
                                    sigBoxSize.height.coerceAtLeast(150),
                                    inkColor,
                                    strokeWidth
                                )
                                onSaveAndPlace("Drawn Signature", bmp)
                                onDismiss()
                            },
                            enabled = paths.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Place Signature", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                2 -> {
                    // Text Signature tab
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = typedSig,
                            onValueChange = { typedSig = it },
                            label = { Text("Type your name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = typedSig.ifBlank { "Signature" },
                                    color = Color(inkColor),
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Button(
                            onClick = {
                                val bmp = renderTextSignatureBitmap(typedSig.ifBlank { "Signature" }, inkColor)
                                onSaveAndPlace(typedSig.ifBlank { "Text Signature" }, bmp)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save & Place", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                3 -> {
                    // Existing saved signatures
                    if (existingSignatures.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No saved signatures yet. Create one first!", color = MutedGrey)
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(existingSignatures, key = { it.id }) { sig ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier
                                        .width(150.dp)
                                        .height(92.dp)
                                        .clickable {
                                            onPlaceExisting(sig)
                                            onDismiss()
                                        }
                                ) {
                                    Box {
                                        AsyncImage(
                                            model = File(sig.imagePath),
                                            contentDescription = sig.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp)
                                        )
                                        IconButton(
                                            onClick = { onDeleteExisting(sig.id) },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Icon(Icons.Rounded.Delete, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun renderPathsToTransparentBitmap(
    paths: List<List<Offset>>,
    width: Int,
    height: Int,
    colorArgb: Int,
    strokeWidth: Float
): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorArgb
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        this.strokeWidth = strokeWidth * 1.4f
    }
    paths.forEach { pts ->
        if (pts.size < 2) return@forEach
        val p = AndroidPath().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        }
        c.drawPath(p, paint)
    }
    return bmp
}

private fun renderTextSignatureBitmap(text: String, colorArgb: Int): Bitmap {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorArgb
        textSize = 96f
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        textAlign = Paint.Align.CENTER
    }
    val w = (paint.measureText(text) + 80f).toInt().coerceAtLeast(320)
    val h = 180
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    c.drawText(text, w / 2f, h / 2f + 28f, paint)
    return bmp
}
