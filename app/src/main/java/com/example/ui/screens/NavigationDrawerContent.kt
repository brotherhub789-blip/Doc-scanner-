package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.Screen
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkDivider
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.GreenActivatedBg
import com.example.ui.theme.GreenActivatedBright
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.RedDanger
import com.example.ui.theme.TealAccent

@Composable
fun DocScannerDrawerContent(
    onNavigate: (Screen) -> Unit,
    onCloseDrawer: () -> Unit,
    onMessage: (String) -> Unit
) {
    var moreExpanded by remember { mutableStateOf(false) }

    ModalDrawerSheet(
        drawerContainerColor = DarkSurface,
        drawerContentColor = CrispWhite,
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Account / Local Storage Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onCloseDrawer()
                        onMessage("All documents are stored locally & offline on your device")
                    }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DarkCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = BlueSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Local Vault Active",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = "Private on-device storage",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                }
            }

            // Green Banner: "Full Version Activated!"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = GreenActivatedBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = GreenActivatedBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Full Version Activated!",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF81C784),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Unlimited scans, OCR & PDF tools",
                            fontSize = 11.sp,
                            color = Color(0xFFA5D6A7)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            DrawerRow("Favourite", Icons.Rounded.Star, AmberPrimary, "drawer_fav") {
                onCloseDrawer(); onNavigate(Screen.Favourites)
            }
            DrawerRow("Manage tags", Icons.Rounded.Label, CyanAccent, "drawer_tags") {
                onCloseDrawer(); onNavigate(Screen.ManageTags)
            }
            DrawerRow("Trash", Icons.Rounded.Delete, RedDanger, "drawer_trash") {
                onCloseDrawer(); onNavigate(Screen.Trash)
            }

            HorizontalDivider(color = DarkDivider, modifier = Modifier.padding(vertical = 8.dp))

            DrawerRow("PDF Tools", Icons.Rounded.PictureAsPdf, OrangeAccent, "drawer_pdf_tools") {
                onCloseDrawer(); onNavigate(Screen.PdfTools)
            }
            DrawerRow("Signature", Icons.Rounded.Draw, PurpleAccent, "drawer_signatures") {
                onCloseDrawer(); onNavigate(Screen.SavedSignatures)
            }
            DrawerRow("QR Scanner", Icons.Rounded.QrCodeScanner, TealAccent, "drawer_qr_scan") {
                onCloseDrawer(); onNavigate(Screen.QrScanner)
            }
            DrawerRow("QR Generator", Icons.Rounded.QrCode2, BlueSecondary, "drawer_qr_gen") {
                onCloseDrawer(); onNavigate(Screen.QrGenerator)
            }

            HorizontalDivider(color = DarkDivider, modifier = Modifier.padding(vertical = 8.dp))

            DrawerRow("Settings", Icons.Rounded.Settings, Color(0xFF78909C), "drawer_settings") {
                onCloseDrawer(); onNavigate(Screen.Settings)
            }
            DrawerRow("Help and FAQ", Icons.Rounded.HelpOutline, IndigoAccent, "drawer_help") {
                onCloseDrawer(); onNavigate(Screen.HelpFaq)
            }
            DrawerRow("Support Development", Icons.Rounded.Favorite, PinkAccent, "drawer_support") {
                onCloseDrawer(); onMessage("Thanks for using Doc Scanner!")
            }

            // Collapsible More Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { moreExpanded = !moreExpanded }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "More",
                    style = MaterialTheme.typography.titleSmall,
                    color = MutedGrey
                )
                Icon(
                    imageVector = if (moreExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "Expand More",
                    tint = MutedGrey
                )
            }
            AnimatedVisibility(visible = moreExpanded) {
                Column {
                    DrawerRow("PDF Settings", Icons.Rounded.AutoAwesome, AmberPrimary, "drawer_pdf_settings") {
                        onCloseDrawer(); onNavigate(Screen.PdfSettingsScreen)
                    }
                    DrawerRow("Backup Guide", Icons.Rounded.Backup, TealAccent, "drawer_backup") {
                        onCloseDrawer(); onMessage("Export documents via Save & Compress to back them up")
                    }
                    DrawerRow("Share App", Icons.Rounded.Share, BlueSecondary, "drawer_share") {
                        onCloseDrawer(); onMessage("Share APK via your file manager")
                    }
                    DrawerRow("About Doc Scanner", Icons.Rounded.Info, MutedGrey, "drawer_about") {
                        onCloseDrawer(); onMessage("Doc Scanner v1.0.0 — Offline PDF & OCR Studio")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerRow(
    title: String,
    icon: ImageVector,
    badgeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = CrispWhite,
            fontWeight = FontWeight.Medium
        )
    }
}
