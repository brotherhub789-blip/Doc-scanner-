package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppSettings
import com.example.data.model.FilterPreset
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.DarkDivider
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onOpenPdfSettings: () -> Unit,
    onResetSettings: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    var showTemplateDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showOcrLangDialog by remember { mutableStateOf(false) }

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
            Text("Settings", style = MaterialTheme.typography.titleLarge, color = CrispWhite)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // APP UI
            SettingsSection("APP UI") {
                SettingsToggleRow("Theme (Dark Mode)", "Pure black OLED dark interface", settings.darkTheme) { v ->
                    onUpdateSettings { it.copy(darkTheme = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Favourite Documents", "Highlight starred files in lists", settings.showFavourites) { v ->
                    onUpdateSettings { it.copy(showFavourites = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Quick Access", "Show recent thumbnails strip on Home", settings.showQuickAccess) { v ->
                    onUpdateSettings { it.copy(showQuickAccess = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Tags", "Show horizontal tag filter chips", settings.showTags) { v ->
                    onUpdateSettings { it.copy(showTags = v) }
                }
            }

            // PDF
            SettingsSection("PDF") {
                SettingsActionRow("PDF Settings", "Page size, margins, header & footer") {
                    onOpenPdfSettings()
                }
            }

            // DOCUMENT
            SettingsSection("DOCUMENT") {
                SettingsActionRow("Document Template Name", settings.defaultTemplateName) {
                    showTemplateDialog = true
                }
                SettingsDivider()
                SettingsActionRow("Scan Quality", "${settings.scanQuality}% JPEG quality") {
                    showQualityDialog = true
                }
                SettingsDivider()
                SettingsActionRow("Default Color Filter", settings.defaultFilter.label) {
                    showFilterDialog = true
                }
                SettingsDivider()
                SettingsToggleRow("Auto save into gallery", "Keep a copy when exporting", settings.autoSaveToGallery) { v ->
                    onUpdateSettings { it.copy(autoSaveToGallery = v) }
                }
            }

            // OCR
            SettingsSection("OCR") {
                SettingsActionRow("OCR Setting", "Recognition language: ${settings.ocrLanguage}") {
                    showOcrLangDialog = true
                }
            }

            // APP
            SettingsSection("APP") {
                SettingsActionRow("Language Settings", settings.language) {
                    onMessage("App language: ${settings.language}")
                }
                SettingsDivider()
                SettingsToggleRow("Recent Document on Home", "Pin latest scans at top", settings.recentDocOnHome) { v ->
                    onUpdateSettings { it.copy(recentDocOnHome = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Enable System Gallery", "Use Android Photo Picker", settings.enableSystemGallery) { v ->
                    onUpdateSettings { it.copy(enableSystemGallery = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Set camera as home", "Launch straight into scanner", settings.cameraAsHome) { v ->
                    onUpdateSettings { it.copy(cameraAsHome = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Capture sound", "Play shutter tone on scan", settings.captureSound) { v ->
                    onUpdateSettings { it.copy(captureSound = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Volume buttons to capture", "Use hardware keys as shutter", settings.volumeButtonsCapture) { v ->
                    onUpdateSettings { it.copy(volumeButtonsCapture = v) }
                }
                SettingsDivider()
                SettingsToggleRow("Folder Navigation Path", "Show Home / Folder breadcrumb", settings.folderNavPath) { v ->
                    onUpdateSettings { it.copy(folderNavPath = v) }
                }
                SettingsDivider()
                SettingsActionRow("Reset Setting", "Restore all defaults", titleColor = Color(0xFFEF5350)) {
                    onResetSettings()
                }
            }

            Text(
                text = "Version : 1.0.0",
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = MutedGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }

    if (showTemplateDialog) {
        TextInputDialog(
            title = "Document Template Name",
            initialValue = settings.defaultTemplateName,
            label = "Use {date} for timestamp",
            onDismiss = { showTemplateDialog = false },
            onConfirm = {
                onUpdateSettings { s -> s.copy(defaultTemplateName = it.ifBlank { "Scan_{date}" }) }
                showTemplateDialog = false
            }
        )
    }

    if (showQualityDialog) {
        var q by remember { mutableStateOf(settings.scanQuality.toFloat()) }
        BlueHeaderDialog(title = "Scan Quality", onDismiss = { showQualityDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${q.roundToInt()}% Quality", fontFamily = JetBrainsMono, color = AmberPrimary, fontWeight = FontWeight.Bold)
                Slider(
                    value = q,
                    onValueChange = { q = it },
                    valueRange = 40f..100f,
                    colors = SliderDefaults.colors(thumbColor = AmberPrimary, activeTrackColor = AmberPrimary)
                )
                androidx.compose.material3.Button(
                    onClick = {
                        onUpdateSettings { it.copy(scanQuality = q.roundToInt()) }
                        showQualityDialog = false
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showFilterDialog) {
        BlueHeaderDialog(title = "Default Color Filter", onDismiss = { showFilterDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterPreset.entries.forEach { preset ->
                    val active = settings.defaultFilter == preset
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) AmberPrimary.copy(alpha = 0.2f) else DarkCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings { it.copy(defaultFilter = preset) }
                                showFilterDialog = false
                            }
                    ) {
                        Text(
                            preset.label,
                            color = if (active) AmberPrimary else CrispWhite,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOcrLangDialog) {
        BlueHeaderDialog(title = "OCR Language", onDismiss = { showOcrLangDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("English", "Spanish", "French", "German", "Hindi", "Portuguese", "Italian").forEach { lang ->
                    val active = settings.ocrLanguage == lang
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) AmberPrimary.copy(alpha = 0.2f) else DarkCardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings { it.copy(ocrLanguage = lang) }
                                showOcrLangDialog = false
                            }
                    ) {
                        Text(
                            lang,
                            color = if (active) AmberPrimary else CrispWhite,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(header: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelMedium,
            color = AmberPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = DarkCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = CrispWhite, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
        }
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
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    titleColor: Color = CrispWhite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = MutedGrey, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = MutedGrey)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = DarkDivider, modifier = Modifier.padding(horizontal = 16.dp))
}
