package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.DEFAULT_ID_PHOTO_SIZES
import com.example.data.model.ScanMode
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import java.nio.ByteBuffer

@Composable
fun CameraScannerScreen(
    initialMode: ScanMode,
    settings: AppSettings,
    onBack: () -> Unit,
    onCaptureBitmap: (Bitmap, ScanMode) -> Unit,
    onOpenGallery: (ScanMode) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var activeMode by remember { mutableStateOf(initialMode) }
    var flashOn by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(false) }
    var autoCapture by remember { mutableStateOf(true) }
    var showSettingsGrid by remember { mutableStateOf(false) }

    var showIdCardDialog by remember { mutableStateOf(initialMode == ScanMode.ID_CARD) }
    var showPhotoSizeDialog by remember { mutableStateOf(initialMode == ScanMode.PHOTO) }
    var showOcrDialog by remember { mutableStateOf(initialMode == ScanMode.OCR_TEXT) }
    var selectedIdPhotoSize by remember { mutableStateOf(DEFAULT_ID_PHOTO_SIZES.first().label) }
    var idCardSideMode by remember { mutableStateOf("Single side ID card") }
    var selectedOcrLang by remember { mutableStateOf(settings.ocrLanguage) }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(flashOn, cameraRef) {
        cameraRef?.cameraControl?.enableTorch(flashOn)
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { cameraRef?.cameraControl?.enableTorch(false) }
        }
    }

    fun playShutterTone() {
        if (settings.captureSound) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 75)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
            }
        }
    }

    fun captureNow() {
        val cap = imageCapture
        if (cap == null) {
            onOpenGallery(activeMode)
            return
        }
        playShutterTone()
        cap.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val bmp = imageProxyToBitmap(image)
                    image.close()
                    if (bmp != null) {
                        onCaptureBitmap(bmp, activeMode)
                    } else {
                        onMessage("Capture failed — try importing from gallery")
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onMessage("Camera capture unavailable. Use Gallery import.")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        // CameraX Preview or Permission/Fallback View
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        runCatching {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val capture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                            imageCapture = capture
                            cameraProvider.unbindAll()
                            cameraRef = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                capture
                            )
                        }.onFailure {
                            onMessage("Camera preview unavailable — tap Gallery to import")
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.CameraAlt, null, tint = AmberPrimary, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    "Camera access lets you scan documents live",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "You can also import images directly from your gallery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black)
                    ) {
                        Text("Allow Camera", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onOpenGallery(activeMode) },
                        border = BorderStroke(1.dp, BlueSecondary)
                    ) {
                        Text("Gallery", color = BlueSecondary)
                    }
                }
            }
        }

        // Grid Overlay & Mode Guides
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (showGrid) {
                val stroke = Color.White.copy(alpha = 0.35f)
                drawLine(stroke, Offset(w / 3f, 0f), Offset(w / 3f, h), 1.5f)
                drawLine(stroke, Offset(w * 2f / 3f, 0f), Offset(w * 2f / 3f, h), 1.5f)
                drawLine(stroke, Offset(0f, h / 3f), Offset(w, h / 3f), 1.5f)
                drawLine(stroke, Offset(0f, h * 2f / 3f), Offset(w, h * 2f / 3f), 1.5f)
            }

            // Book mode yellow dashed binding line
            if (activeMode == ScanMode.BOOK) {
                drawLine(
                    color = Color(0xFFFFC107),
                    start = Offset(0f, h * 0.5f),
                    end = Offset(w, h * 0.5f),
                    strokeWidth = 5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f)
                )
            }

            // QR scanner corner reticle
            if (activeMode == ScanMode.QR_SCANNER) {
                val boxSize = w * 0.62f
                val left = (w - boxSize) / 2f
                val top = (h - boxSize) / 2f
                val c = Color(0xFFFFB300)
                val len = 48f
                val sw = 8f
                drawLine(c, Offset(left, top), Offset(left + len, top), sw)
                drawLine(c, Offset(left, top), Offset(left, top + len), sw)
                drawLine(c, Offset(left + boxSize, top), Offset(left + boxSize - len, top), sw)
                drawLine(c, Offset(left + boxSize, top), Offset(left + boxSize, top + len), sw)
                drawLine(c, Offset(left, top + boxSize), Offset(left + len, top + boxSize), sw)
                drawLine(c, Offset(left, top + boxSize), Offset(left, top + boxSize - len), sw)
                drawLine(c, Offset(left + boxSize, top + boxSize), Offset(left + boxSize - len, top + boxSize), sw)
                drawLine(c, Offset(left + boxSize, top + boxSize), Offset(left + boxSize, top + boxSize - len), sw)
            }

            // Spirit level subtle center line
            if (settings.spiritLevel && activeMode != ScanMode.BOOK) {
                drawLine(
                    color = AmberPrimary.copy(alpha = 0.55f),
                    start = Offset(w * 0.35f, h * 0.5f),
                    end = Offset(w * 0.65f, h * 0.5f),
                    strokeWidth = 2.5f
                )
            }
        }

        // Book Mode Tip Banner
        if (activeMode == ScanMode.BOOK) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureBlack.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 110.dp)
            ) {
                Text(
                    text = "Hold the device horizontally and match the yellow line in book's binding line",
                    color = AmberPrimary,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Active mode indicator badge
        if (activeMode == ScanMode.ID_CARD || activeMode == ScanMode.PHOTO) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BlueSecondary.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp)
            ) {
                Text(
                    text = if (activeMode == ScanMode.ID_CARD) idCardSideMode else "ID Photo: $selectedIdPhotoSize",
                    color = CrispWhite,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureBlack.copy(alpha = 0.68f))
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("scanner_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = CrispWhite)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { flashOn = !flashOn }) {
                    Icon(
                        if (flashOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = stringResource(R.string.cd_toggle_flash),
                        tint = if (flashOn) AmberPrimary else CrispWhite
                    )
                }
                IconButton(onClick = { showGrid = !showGrid }) {
                    Icon(
                        Icons.Rounded.GridOn,
                        contentDescription = stringResource(R.string.cd_toggle_grid),
                        tint = if (showGrid) AmberPrimary else CrispWhite
                    )
                }
                IconButton(onClick = { onMessage("Batch mode: ${if (autoCapture) "ON" else "OFF"}") }) {
                    Icon(Icons.Rounded.WorkOutline, contentDescription = "Scanner tools", tint = CrispWhite)
                }
                IconButton(
                    onClick = { showSettingsGrid = !showSettingsGrid },
                    modifier = Modifier.testTag("scanner_settings_gear")
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = "Quick settings",
                        tint = if (showSettingsGrid) AmberPrimary else CrispWhite
                    )
                }
            }
        }

        // Quick Settings Overlay Grid
        AnimatedVisibility(
            visible = showSettingsGrid,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 58.dp, start = 12.dp, end = 12.dp)
        ) {
            val items = listOf(
                Triple("Capture Sound", Icons.Rounded.VolumeUp, settings.captureSound),
                Triple("Focus Sound", Icons.Rounded.VolumeUp, settings.focusSound),
                Triple("Auto Crop", Icons.Rounded.Crop, settings.autoCrop),
                Triple("Color Filter", Icons.Rounded.ColorLens, settings.defaultFilter.name != "ORIGINAL"),
                Triple("Rotation", Icons.Rounded.ScreenRotation, true),
                Triple("Spirit Level", Icons.Rounded.Straighten, settings.spiritLevel),
                Triple("Scan Quality", Icons.Rounded.HighQuality, settings.scanQuality >= 80)
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkCard.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(172.dp)
                ) {
                    items(items) { (label, icon, active) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    when (label) {
                                        "Capture Sound" -> onUpdateSettings { it.copy(captureSound = !it.captureSound) }
                                        "Focus Sound" -> onUpdateSettings { it.copy(focusSound = !it.focusSound) }
                                        "Auto Crop" -> onUpdateSettings { it.copy(autoCrop = !it.autoCrop) }
                                        "Spirit Level" -> onUpdateSettings { it.copy(spiritLevel = !it.spiritLevel) }
                                        "Scan Quality" -> {
                                            val next = if (settings.scanQuality >= 88) 70 else 92
                                            onUpdateSettings { it.copy(scanQuality = next) }
                                            onMessage("Scan quality: $next%")
                                        }
                                        else -> onMessage("$label updated")
                                    }
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            Icon(icon, contentDescription = label, tint = if (active) AmberPrimary else MutedGrey)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                label,
                                fontSize = 10.sp,
                                color = if (active) AmberPrimary else CrispWhite,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls + Mode Selector
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(PureBlack.copy(alpha = 0.85f))
                .navigationBarsPadding()
                .padding(top = 10.dp, bottom = 18.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ScanMode.entries) { mode ->
                    val isSelected = activeMode == mode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("scan_mode_${mode.name.lowercase()}")
                            .clickable {
                                activeMode = mode
                                when (mode) {
                                    ScanMode.ID_CARD -> showIdCardDialog = true
                                    ScanMode.PHOTO -> showPhotoSizeDialog = true
                                    ScanMode.OCR_TEXT -> showOcrDialog = true
                                    else -> Unit
                                }
                            }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = mode.label,
                            color = if (isSelected) AmberPrimary else MutedGrey,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isSelected) AmberPrimary else Color.Transparent)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // AUTO toggle on left
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (autoCapture) AmberPrimary.copy(alpha = 0.2f) else DarkCard,
                    border = BorderStroke(1.dp, if (autoCapture) AmberPrimary else DarkBorder),
                    modifier = Modifier.clickable { autoCapture = !autoCapture }
                ) {
                    Text(
                        text = if (autoCapture) "AUTO" else "MANUAL",
                        color = if (autoCapture) AmberPrimary else CrispWhite,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                // Large Circular Amber Shutter Button
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .border(4.dp, CrispWhite, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(AmberPrimary)
                        .testTag("camera_shutter_button")
                        .clickable { captureNow() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = stringResource(R.string.cd_capture_shutter),
                        tint = Color(0xFF141100),
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Gallery icon on right
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkCardElevated,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("scanner_gallery_button")
                        .clickable { onOpenGallery(activeMode) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.cd_gallery_import),
                            tint = CrispWhite
                        )
                    }
                }
            }
        }
    }

    // ID Card Popup (Blue Header)
    if (showIdCardDialog) {
        BlueHeaderDialog(title = "ID Card Mode", onDismiss = { showIdCardDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Single side ID card", "Two side ID card").forEach { option ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (idCardSideMode == option) BlueSecondary.copy(alpha = 0.22f) else DarkCardElevated,
                        border = BorderStroke(1.dp, if (idCardSideMode == option) BlueSecondary else DarkBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                idCardSideMode = option
                                showIdCardDialog = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Badge, null, tint = BlueSecondary)
                            Column {
                                Text(option, color = CrispWhite, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (option.startsWith("Single")) "Capture front side on clean card layout"
                                    else "Capture front & back merged onto one page",
                                    color = MutedGrey,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ID Photo Editor Size Popup
    if (showPhotoSizeDialog) {
        BlueHeaderDialog(title = "ID Photo Editor", onDismiss = { showPhotoSizeDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DEFAULT_ID_PHOTO_SIZES.forEach { sz ->
                    val selected = selectedIdPhotoSize == sz.label
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) AmberPrimary.copy(alpha = 0.16f) else DarkCardElevated,
                        border = BorderStroke(1.dp, if (selected) AmberPrimary else DarkBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIdPhotoSize = sz.label
                                showPhotoSizeDialog = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(sz.label, color = if (selected) AmberPrimary else CrispWhite, fontWeight = FontWeight.Bold)
                                Text(sz.subtitle, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Rounded.AutoAwesome, null, tint = if (selected) AmberPrimary else MutedGrey)
                        }
                    }
                }
            }
        }
    }

    // OCR Language Dialog
    if (showOcrDialog) {
        val langs = listOf("English", "Spanish", "French", "German", "Hindi", "Portuguese", "Italian")
        BlueHeaderDialog(title = "OCR Text Recognition", onDismiss = { showOcrDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Select document language for fast on-device text extraction:",
                    color = MutedGrey,
                    style = MaterialTheme.typography.bodySmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(langs) { lang ->
                        val active = selectedOcrLang == lang
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) BlueSecondary else DarkCardElevated,
                            modifier = Modifier.clickable { selectedOcrLang = lang }
                        ) {
                            Text(
                                lang,
                                color = CrispWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        onUpdateSettings { it.copy(ocrLanguage = selectedOcrLang) }
                        showOcrDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return runCatching {
        val buffer: ByteBuffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val rot = image.imageInfo.rotationDegrees
        if (rot != 0) {
            val m = Matrix().apply { postRotate(rot.toFloat()) }
            val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
            raw.recycle()
            rotated
        } else {
            raw
        }
    }.getOrNull()
}
