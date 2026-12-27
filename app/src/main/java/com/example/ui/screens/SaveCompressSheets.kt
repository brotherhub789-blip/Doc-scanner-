package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.ImageEngine
import com.example.data.model.DocExportOptions
import com.example.data.model.DocumentEntity
import com.example.data.model.PdfSettings
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.DarkDivider
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveCompressBottomSheet(
    doc: DocumentEntity,
    initialFormat: String,
    onDismiss: () -> Unit,
    onOpenCompressScreen: () -> Unit,
    onExportAction: (DocExportOptions, String) -> Unit
) {
    var fileName by remember(doc.id) { mutableStateOf(doc.title) }
    var format by remember { mutableStateOf(initialFormat) }
    var passwordProtected by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var searchableOcr by remember { mutableStateOf(true) }
    var createLongImage by remember { mutableStateOf(false) }
    var createZip by remember { mutableStateOf(false) }

    fun currentOptions() = DocExportOptions(
        fileName = fileName.ifBlank { doc.title },
        format = format,
        passwordProtected = passwordProtected,
        password = password,
        searchableOcr = searchableOcr,
        createLongImage = createLongImage,
        createZip = createZip
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkCard,
        contentColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header showing thumbnail, editable filename, count & size
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = File(doc.thumbnailPath),
                    contentDescription = doc.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 48.dp, height = 60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkCardElevated)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = fileName,
                        onValueChange = { fileName = it },
                        singleLine = true,
                        label = { Text("File name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${doc.pageCount.coerceAtLeast(1)} Files  |  ${ImageEngine.formatFileSize(doc.sizeBytes)}",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = MutedGrey
                    )
                }
            }

            // Format toggle buttons: PDF | JPG (blue active highlight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkCardElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("PDF", "JPG").forEach { fmt ->
                    val active = format == fmt
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BlueSecondary else Color.Transparent)
                            .clickable { format = fmt }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fmt, color = CrispWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Option Toggles
            SheetSwitchRow("Enable Password Protection", passwordProtected) { passwordProtected = it }
            if (passwordProtected) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Set PDF password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            SheetSwitchRow("Searchable PDF with OCR Text", searchableOcr) { searchableOcr = it }
            SheetSwitchRow("Create Long Image", createLongImage) { createLongImage = it }
            SheetSwitchRow("Create ZIP File", createZip) { createZip = it }

            // File size text + blue "Compress Now" link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Estimated Size: ${ImageEngine.formatFileSize(doc.sizeBytes)}",
                    color = MutedGrey,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Compress Now",
                    color = BlueSecondary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            onDismiss()
                            onOpenCompressScreen()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            HorizontalDivider(color = DarkDivider)

            Text("Save File to", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                SaveTargetCircle("Internal\nStorage", Icons.Rounded.PhoneAndroid, AmberPrimary) {
                    onExportAction(currentOptions(), "save_internal")
                    onDismiss()
                }
                SaveTargetCircle("Open\nWith", Icons.Rounded.Folder, BlueSecondary) {
                    onExportAction(currentOptions(), "open")
                    onDismiss()
                }
                SaveTargetCircle("Share\nFile", Icons.Rounded.Share, Color(0xFF4CAF50)) {
                    onExportAction(currentOptions(), "share")
                    onDismiss()
                }
                SaveTargetCircle("Send to\nEmail", Icons.Rounded.Email, Color(0xFFFF7043)) {
                    onExportAction(currentOptions(), "email")
                    onDismiss()
                }
            }
        }
    }
}

@Composable
private fun SheetSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = CrispWhite, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = AmberPrimary
            )
        )
    }
}

@Composable
private fun SaveTargetCircle(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 11.sp, color = CrispWhite, lineHeight = 14.sp)
    }
}

@Composable
fun CompressScreen(
    doc: DocumentEntity,
    estimateBytes: suspend (quality: Int, highCompression: Boolean) -> Long,
    onBack: () -> Unit,
    onExport: (DocExportOptions, String) -> Unit,
    onOpenEditor: () -> Unit
) {
    BackHandler { onBack() }

    var highCompression by remember { mutableStateOf(false) }
    var quality by remember { mutableFloatStateOf(78f) }
    var estimatedSize by remember { mutableStateOf(doc.sizeBytes) }

    LaunchedEffect(quality, highCompression) {
        estimatedSize = estimateBytes(quality.roundToInt(), highCompression)
    }

    val opts = DocExportOptions(
        fileName = "${doc.title}_compressed",
        format = "PDF",
        compressionQuality = quality.roundToInt(),
        highCompression = highCompression
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = CrispWhite)
            }
            Text("Compress PDF", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .weight(1f)
            ) {
                AsyncImage(
                    model = File(doc.thumbnailPath),
                    contentDescription = doc.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Live estimated size readout card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkCard,
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("High Compression", color = CrispWhite, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = highCompression,
                            onCheckedChange = { highCompression = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = AmberPrimary)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Estimated File Size", color = MutedGrey, style = MaterialTheme.typography.bodySmall)
                        Text(
                            ImageEngine.formatFileSize(estimatedSize),
                            fontFamily = JetBrainsMono,
                            color = AmberPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = quality,
                        onValueChange = { quality = it },
                        valueRange = 20f..100f,
                        colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Low", fontSize = 11.sp, color = MutedGrey)
                        Text("Good", fontSize = 11.sp, color = AmberPrimary)
                        Text("High", fontSize = 11.sp, color = MutedGrey)
                    }
                }
            }
        }

        // Bottom Bar: Save as, Open with, Compress, Watermark, Size
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CompressBarItem("Save as", Icons.Rounded.SaveAs) { onExport(opts, "save_internal") }
            CompressBarItem("Open with", Icons.Rounded.OpenInNew) { onExport(opts, "open") }
            CompressBarItem("Compress", Icons.Rounded.Compress, AmberPrimary) { onExport(opts, "share") }
            CompressBarItem("Watermark", Icons.Rounded.WaterDrop) { onOpenEditor() }
            CompressBarItem("Size", Icons.Rounded.PhotoSizeSelectLarge) { highCompression = !highCompression }
        }
    }
}

@Composable
private fun CompressBarItem(
    label: String,
    icon: ImageVector,
    tint: Color = CrispWhite,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = if (tint == AmberPrimary) AmberPrimary else MutedGrey)
    }
}

@Composable
fun HeaderFooterSettingsScreen(
    pdfSettings: PdfSettings,
    onBack: () -> Unit,
    onUpdate: ((PdfSettings) -> PdfSettings) -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = CrispWhite)
            }
            Text("Header & Footer Setting", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetSwitchRow("Enable Header and Footer", pdfSettings.enableHeaderFooter) { v ->
                        onUpdate { it.copy(enableHeaderFooter = v) }
                    }
                    OutlinedTextField(
                        value = pdfSettings.headerText,
                        onValueChange = { v -> onUpdate { it.copy(headerText = v) } },
                        label = { Text("Header text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pdfSettings.footerText,
                        onValueChange = { v -> onUpdate { it.copy(footerText = v) } },
                        label = { Text("Footer text (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetSwitchRow("PDF Margin", pdfSettings.enableMargin) { v ->
                        onUpdate { it.copy(enableMargin = v) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MarginValueBox("Left", pdfSettings.marginLeft, Modifier.weight(1f)) { n ->
                            onUpdate { it.copy(marginLeft = n) }
                        }
                        MarginValueBox("Right", pdfSettings.marginRight, Modifier.weight(1f)) { n ->
                            onUpdate { it.copy(marginRight = n) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MarginValueBox("Top", pdfSettings.marginTop, Modifier.weight(1f)) { n ->
                            onUpdate { it.copy(marginTop = n) }
                        }
                        MarginValueBox("Bottom", pdfSettings.marginBottom, Modifier.weight(1f)) { n ->
                            onUpdate { it.copy(marginBottom = n) }
                        }
                    }
                }
            }

            Surface(shape = RoundedCornerShape(14.dp), color = DarkCard) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetSwitchRow("Show Page Number", pdfSettings.showPageNumber) { v ->
                        onUpdate { it.copy(showPageNumber = v) }
                    }
                    SheetSwitchRow("Show On First Page", pdfSettings.showOnFirstPage) { v ->
                        onUpdate { it.copy(showOnFirstPage = v) }
                    }
                    Text("Numbering Style", color = MutedGrey, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1, 2, 3...", "i, ii, iii...", "I, II, III...").forEach { style ->
                            val active = pdfSettings.numberingStyle == style
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) BlueSecondary else DarkCardElevated,
                                modifier = Modifier.clickable { onUpdate { it.copy(numberingStyle = style) } }
                            ) {
                                Text(style, color = CrispWhite, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = pdfSettings.pageNumberFormat,
                        onValueChange = { v -> onUpdate { it.copy(pageNumberFormat = v) } },
                        label = { Text("Page Number Format") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Page Number Text Size", color = CrispWhite)
                        Text("${pdfSettings.pageNumberTextSize} pt", fontFamily = JetBrainsMono, color = AmberPrimary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = pdfSettings.pageNumberTextSize.toFloat(),
                        onValueChange = { v -> onUpdate { it.copy(pageNumberTextSize = v.roundToInt()) } },
                        valueRange = 8f..24f,
                        colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                    )
                }
            }
        }
    }
}

@Composable
private fun MarginValueBox(label: String, value: Int, modifier: Modifier, onChange: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DarkCardElevated,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = MutedGrey, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("-", color = AmberPrimary, fontSize = 18.sp, modifier = Modifier.clickable { onChange((value - 4).coerceAtLeast(0)) }.padding(horizontal = 4.dp))
                Text(value.toString(), fontFamily = JetBrainsMono, color = CrispWhite, fontSize = 13.sp)
                Text("+", color = AmberPrimary, fontSize = 18.sp, modifier = Modifier.clickable { onChange((value + 4).coerceAtMost(72)) }.padding(horizontal = 4.dp))
            }
        }
    }
}
