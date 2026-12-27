package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.OcrAndQrEngine
import com.example.core.PdfExporter
import com.example.data.model.DocumentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.PdfSettings
import com.example.data.model.SignatureEntity
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.components.PageCountBox
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import com.example.ui.theme.RedDanger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
private fun SimpleSubScreenScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = CrispWhite)
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = CrispWhite)
            }
            actions()
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun FavouritesScreen(
    docs: List<DocumentEntity>,
    onBack: () -> Unit,
    onOpenDoc: (String) -> Unit,
    onToggleFav: (String) -> Unit
) {
    SimpleSubScreenScaffold("Favourites", onBack) {
        if (docs.isEmpty()) {
            EmptyPlaceholder(Icons.Rounded.Star, "No favourite documents yet", "Tap the star icon on any scan to pin it here.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(docs, key = { it.id }) { doc ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DarkCard,
                        modifier = Modifier.fillMaxWidth().clickable { onOpenDoc(doc.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = File(doc.thumbnailPath),
                                contentDescription = doc.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(width = 48.dp, height = 60.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.title, color = CrispWhite, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                PageCountBox(doc.pageCount.coerceAtLeast(1))
                            }
                            IconButton(onClick = { onToggleFav(doc.id) }) {
                                Icon(Icons.Rounded.Star, "Unstar", tint = AmberPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageTagsScreen(
    tags: List<String>,
    onBack: () -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    SimpleSubScreenScaffold(
        title = "Manage Tags",
        onBack = onBack,
        actions = {
            IconButton(onClick = { showAdd = true }) {
                Icon(Icons.Rounded.Add, "Add tag", tint = AmberPrimary)
            }
        }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tags) { tag ->
                Surface(shape = RoundedCornerShape(12.dp), color = DarkCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Label, null, tint = if (tag == "All docs") AmberPrimary else BlueSecondary)
                            Text(tag, color = CrispWhite, fontWeight = FontWeight.Medium)
                        }
                        if (tag != "All docs") {
                            IconButton(onClick = { onRemoveTag(tag) }) {
                                Icon(Icons.Rounded.Delete, "Remove tag", tint = RedDanger)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showAdd) {
        TextInputDialog(
            title = "New Tag",
            initialValue = "",
            label = "Tag name",
            confirmText = "Add",
            onDismiss = { showAdd = false },
            onConfirm = {
                if (it.isNotBlank()) onAddTag(it)
                showAdd = false
            }
        )
    }
}

@Composable
fun TrashScreen(
    trashedDocs: List<DocumentEntity>,
    trashedFolders: List<FolderEntity>,
    onBack: () -> Unit,
    onRestoreDoc: (String) -> Unit,
    onDeleteDocForever: (String) -> Unit,
    onRestoreFolder: (String) -> Unit,
    onDeleteFolderForever: (String) -> Unit,
    onEmptyTrash: () -> Unit
) {
    SimpleSubScreenScaffold(
        title = "Trash",
        onBack = onBack,
        actions = {
            if (trashedDocs.isNotEmpty() || trashedFolders.isNotEmpty()) {
                IconButton(onClick = onEmptyTrash) {
                    Icon(Icons.Rounded.DeleteForever, "Empty trash", tint = RedDanger)
                }
            }
        }
    ) {
        if (trashedDocs.isEmpty() && trashedFolders.isEmpty()) {
            EmptyPlaceholder(Icons.Rounded.Delete, "Trash is empty", "Deleted files and folders appear here.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(trashedFolders, key = { it.id }) { folder ->
                    TrashRow(folder.name, "Folder", { onRestoreFolder(folder.id) }, { onDeleteFolderForever(folder.id) })
                }
                items(trashedDocs, key = { it.id }) { doc ->
                    TrashRow(doc.title, "${doc.pageCount.coerceAtLeast(1)} pages", { onRestoreDoc(doc.id) }, { onDeleteDocForever(doc.id) })
                }
            }
        }
    }
}

@Composable
private fun TrashRow(title: String, subtitle: String, onRestore: () -> Unit, onDelete: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = DarkCard) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = CrispWhite, fontWeight = FontWeight.Medium)
                Text(subtitle, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onRestore) {
                Icon(Icons.Rounded.RestoreFromTrash, "Restore", tint = Color(0xFF4CAF50))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteForever, "Delete forever", tint = RedDanger)
            }
        }
    }
}

@Composable
fun PdfToolsScreen(
    docs: List<DocumentEntity>,
    onBack: () -> Unit,
    onMergeDocs: (List<String>, String) -> Unit,
    onOpenCompress: (String) -> Unit,
    onImportImageToPdf: () -> Unit,
    onOpenPdfSettings: () -> Unit
) {
    var showMergeDialog by remember { mutableStateOf(false) }
    var showCompressPick by remember { mutableStateOf(false) }

    SimpleSubScreenScaffold("PDF Tools", onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PdfToolCard("Merge PDFs", "Combine multiple scanned documents into one PDF", Icons.Rounded.Merge, AmberPrimary) {
                showMergeDialog = true
            }
            PdfToolCard("Compress PDF", "Reduce PDF file size with live preview slider", Icons.Rounded.Compress, BlueSecondary) {
                showCompressPick = true
            }
            PdfToolCard("Image to PDF", "Import photos directly into a clean PDF document", Icons.Rounded.Image, Color(0xFF4CAF50)) {
                onImportImageToPdf()
            }
            PdfToolCard("PDF Settings & Watermark", "Margins, headers, footers, and page numbering", Icons.Rounded.Tune, Color(0xFFFF7043)) {
                onOpenPdfSettings()
            }
        }
    }

    if (showMergeDialog) {
        val chosen = remember { mutableStateListOf<String>() }
        BlueHeaderDialog("Select Docs to Merge", onDismiss = { showMergeDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                docs.forEach { d ->
                    val checked = chosen.contains(d.id)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (checked) chosen.remove(d.id) else chosen.add(d.id)
                        }
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { if (it) chosen.add(d.id) else chosen.remove(d.id) },
                            colors = CheckboxDefaults.colors(checkedColor = AmberPrimary, checkmarkColor = Color.Black)
                        )
                        Text(d.title, color = CrispWhite, maxLines = 1)
                    }
                }
                Button(
                    onClick = {
                        onMergeDocs(chosen.toList(), "Merged_Document")
                        showMergeDialog = false
                    },
                    enabled = chosen.size >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Merge (${chosen.size})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showCompressPick) {
        BlueHeaderDialog("Choose Document", onDismiss = { showCompressPick = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                docs.forEach { d ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkCardElevated,
                        modifier = Modifier.fillMaxWidth().clickable {
                            showCompressPick = false
                            onOpenCompress(d.id)
                        }
                    ) {
                        Text(d.title, color = CrispWhite, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfToolCard(title: String, desc: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkCard,
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(tint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = CrispWhite, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(desc, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun SavedSignaturesScreen(
    signatures: List<SignatureEntity>,
    onBack: () -> Unit,
    onSaveSignature: (String, Bitmap) -> Unit,
    onDeleteSignature: (String) -> Unit,
    onOpenScanner: () -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    SimpleSubScreenScaffold(
        title = "Signatures",
        onBack = onBack,
        actions = {
            IconButton(onClick = { showCreate = true }) {
                Icon(Icons.Rounded.Add, "Create signature", tint = AmberPrimary)
            }
        }
    ) {
        if (signatures.isEmpty()) {
            EmptyPlaceholder(Icons.Rounded.Draw, "No saved signatures", "Tap + to draw or type a signature.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(signatures, key = { it.id }) { sig ->
                    Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White,
                                modifier = Modifier.width(110.dp).height(56.dp)
                            ) {
                                AsyncImage(
                                    model = File(sig.imagePath),
                                    contentDescription = sig.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                            Text(sig.name, color = CrispWhite, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            IconButton(onClick = { onDeleteSignature(sig.id) }) {
                                Icon(Icons.Rounded.Delete, "Delete", tint = RedDanger)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showCreate) {
        SignatureBottomSheet(
            existingSignatures = signatures,
            onDismiss = { showCreate = false },
            onCaptureRequest = onOpenScanner,
            onSaveAndPlace = { name, bmp -> onSaveSignature(name, bmp) },
            onPlaceExisting = {},
            onDeleteExisting = onDeleteSignature
        )
    }
}

@Composable
fun QrGeneratorScreen(
    onBack: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("https://example.com") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(inputText) {
        qrBitmap = OcrAndQrEngine.generateQrBitmap(inputText.trim(), 512)
    }

    SimpleSubScreenScaffold("QR Generator", onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Enter text, URL, Wi-Fi or contact") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.size(250.dp)
            ) {
                val bmp = qrBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Generated QR code",
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.QrCode2, null, tint = Color.LightGray, modifier = Modifier.size(80.dp))
                    }
                }
            }
            Button(
                onClick = {
                    val bmp = qrBitmap ?: return@Button
                    scope.launch {
                        val file = withContext(Dispatchers.IO) {
                            val dir = File(context.filesDir, "exports").apply { mkdirs() }
                            val f = File(dir, "qr_${System.currentTimeMillis()}.png")
                            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                            f
                        }
                        PdfExporter.shareFile(context, file, "image/png")
                        onMessage("Sharing QR code")
                    }
                },
                enabled = qrBitmap != null,
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Share, null)
                Spacer(Modifier.width(8.dp))
                Text("Share QR Image", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QrScannerScreen(
    decodedResult: String?,
    onBack: () -> Unit,
    onOpenCameraQr: () -> Unit,
    onPickImageQr: () -> Unit,
    onClearResult: () -> Unit,
    onMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    SimpleSubScreenScaffold("QR Scanner", onBack) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.QrCodeScanner, null, tint = AmberPrimary, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text("Scan QR Codes Instantly", style = MaterialTheme.typography.titleLarge, color = CrispWhite)
            Spacer(Modifier.height(6.dp))
            Text("Capture with camera or decode from an existing image.", color = MutedGrey, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onOpenCameraQr,
                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Scan with Camera", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPickImageQr,
                border = BorderStroke(1.dp, BlueSecondary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Decode from Gallery", color = BlueSecondary, fontWeight = FontWeight.Bold)
            }
            if (decodedResult != null) {
                Spacer(Modifier.height(22.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkCard,
                    border = BorderStroke(1.dp, AmberPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Decoded Result", color = AmberPrimary, fontWeight = FontWeight.Bold)
                        Text(decodedResult, color = CrispWhite)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(decodedResult))
                                    onMessage("Copied QR content")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(onClick = onClearResult) {
                                Text("Clear", color = MutedGrey)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PdfSettingsScreen(
    pdfSettings: PdfSettings,
    onBack: () -> Unit,
    onOpenHeaderFooter: () -> Unit,
    onUpdate: ((PdfSettings) -> PdfSettings) -> Unit
) {
    SimpleSubScreenScaffold("PDF Settings", onBack) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Page Size", color = AmberPrimary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("A4", "Letter", "Legal").forEach { sz ->
                            val active = pdfSettings.pageSize == sz
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) BlueSecondary else DarkCardElevated,
                                modifier = Modifier.clickable { onUpdate { it.copy(pageSize = sz) } }
                            ) {
                                Text(sz, color = CrispWhite, modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
                            }
                        }
                    }
                    Text("PDF Background Color", color = AmberPrimary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(0xFFFFFFFF.toInt(), 0xFFFFF8E1.toInt(), 0xFFF5F5F5.toInt(), 0xFFE3F2FD.toInt()).forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(col))
                                    .clickable { onUpdate { it.copy(pdfBackgroundColor = col) } }
                            )
                        }
                    }
                }
            }
            PdfToolCard(
                "Header & Footer Setting",
                "Page margins (24pt), page numbers, format & text size",
                Icons.Rounded.PictureAsPdf,
                AmberPrimary,
                onOpenHeaderFooter
            )
        }
    }
}

@Composable
fun HelpFaqScreen(onBack: () -> Unit) {
    val faqs = listOf(
        "How do I scan a document?" to "Tap the amber Camera button on Home to scan live, or tap Gallery to import photos using the Android Photo Picker.",
        "How does perspective crop work?" to "After capturing or importing, drag the four blue corners to match the document edges, then tap Done to straighten it automatically.",
        "Are my documents uploaded anywhere?" to "No. All scans, edits, OCR text, and PDFs stay strictly on your device inside local private storage.",
        "How do I export a multi-page PDF?" to "Open any document, tap Save (amber icon), toggle PDF or JPG, optionally compress, and save to Internal Storage, Share, or Email."
    )
    SimpleSubScreenScaffold("Help & FAQ", onBack) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(faqs) { (q, a) ->
                Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(q, color = AmberPrimary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(a, color = CrispWhite, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPlaceholder(icon: ImageVector, title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
            Icon(icon, null, tint = MutedGrey, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, color = CrispWhite, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
        }
    }
}
