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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DocumentEntity
import com.example.data.model.PdfSettings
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
import java.io.File

@Composable
fun PrintPreviewScreen(
    doc: DocumentEntity,
    pdfSettings: PdfSettings,
    onBack: () -> Unit,
    onOpenHeaderFooter: () -> Unit,
    onOpenPdfSettings: () -> Unit,
    onPrint: (copies: Int, isColor: Boolean, isLandscape: Boolean) -> Unit
) {
    BackHandler { onBack() }

    var copies by remember { mutableIntStateOf(1) }
    var isColor by remember { mutableStateOf(true) }
    var isLandscape by remember { mutableStateOf(false) }

    val bwMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = CrispWhite)
                }
                Text("Print Preview", style = MaterialTheme.typography.titleMedium, color = CrispWhite)
            }
            IconButton(onClick = onOpenHeaderFooter) {
                Icon(Icons.Rounded.Tune, "PDF Header/Footer", tint = AmberPrimary)
            }
        }

        // Paper Preview
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(pdfSettings.pdfBackgroundColor),
                shadowElevation = 8.dp,
                modifier = if (isLandscape) Modifier.fillMaxWidth().height(240.dp) else Modifier.fillMaxWidth(0.76f).height(380.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (pdfSettings.enableMargin) 14.dp else 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (pdfSettings.enableHeaderFooter && pdfSettings.headerText.isNotBlank()) {
                        Text(pdfSettings.headerText, color = Color.DarkGray, style = MaterialTheme.typography.bodySmall)
                    }
                    AsyncImage(
                        model = File(doc.thumbnailPath),
                        contentDescription = doc.title,
                        contentScale = ContentScale.Fit,
                        colorFilter = if (isColor) null else ColorFilter.colorMatrix(bwMatrix),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    if (pdfSettings.enableHeaderFooter && pdfSettings.showPageNumber) {
                        Text(
                            pdfSettings.pageNumberFormat
                                .replace("{current_page}", "1")
                                .replace("{total_count}", doc.pageCount.coerceAtLeast(1).toString()),
                            color = Color.DarkGray,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Print Controls Card
        Surface(
            color = DarkCard,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Copies Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Copies", color = CrispWhite, fontWeight = FontWeight.Medium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DarkCardElevated,
                            border = BorderStroke(1.dp, DarkBorder)
                        ) {
                            IconButton(onClick = { copies = (copies - 1).coerceAtLeast(1) }) {
                                Icon(Icons.Rounded.Remove, "Decrease copies", tint = AmberPrimary)
                            }
                        }
                        Text(copies.toString(), fontFamily = JetBrainsMono, color = CrispWhite, style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DarkCardElevated,
                            border = BorderStroke(1.dp, DarkBorder)
                        ) {
                            IconButton(onClick = { copies = (copies + 1).coerceAtMost(99) }) {
                                Icon(Icons.Rounded.Add, "Increase copies", tint = AmberPrimary)
                            }
                        }
                    }
                }

                // Color / B&W toggle
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TogglePill("Color", isColor, Modifier.weight(1f)) { isColor = true }
                    TogglePill("B&W", !isColor, Modifier.weight(1f)) { isColor = false }
                }

                // Portrait / Landscape toggle
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TogglePill("Portrait", !isLandscape, Modifier.weight(1f)) { isLandscape = false }
                    TogglePill("Landscape", isLandscape, Modifier.weight(1f)) { isLandscape = true }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkCardElevated,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenPdfSettings)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                            Text("PDF Settings", color = BlueSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick = { onPrint(copies, isColor, isLandscape) },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f).height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Print, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("Print Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TogglePill(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) BlueSecondary else DarkCardElevated)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = CrispWhite, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}
