package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DocumentEntity
import com.example.data.model.PageEntity
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.components.TextInputDialog
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import java.io.File

@Composable
fun DocumentViewerScreen(
    doc: DocumentEntity,
    pages: List<PageEntity>,
    initialPageIndex: Int,
    ocrResult: String?,
    ocrLoading: Boolean,
    onBack: () -> Unit,
    onEditPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onOpenPdf: () -> Unit,
    onShare: () -> Unit,
    onOpenSaveSheet: () -> Unit,
    onOpenPrint: () -> Unit,
    onRunOcr: (PageEntity) -> Unit,
    onClearOcr: () -> Unit,
    onRename: (String) -> Unit,
    onRotatePage: (PageEntity) -> Unit,
    onSaveNote: (String) -> Unit,
    onToggleFavourite: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    val clipboard = LocalClipboardManager.current
    val pagerState = rememberPagerState(
        initialPage = initialPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0)),
        pageCount = { pages.size.coerceAtLeast(1) }
    )
    val currentPage = pages.getOrNull(pagerState.currentPage)

    var showRenameDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("viewer_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CrispWhite)
            }
            Text(
                text = doc.title,
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onAddPage, modifier = Modifier.testTag("viewer_add_page")) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add page", tint = AmberPrimary)
            }
        }

        // Main Page Pager with floating indicator pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (pages.isNotEmpty()) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { idx ->
                    val page = pages[idx]
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AsyncImage(
                            model = File(page.renderedImagePath),
                            contentDescription = "Page ${idx + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Floating Page Indicator Pill (e.g., "1/1")
            Surface(
                shape = RoundedCornerShape(50),
                color = PureBlack.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "${(pagerState.currentPage + 1).coerceAtMost(pages.size.coerceAtLeast(1))}/${pages.size.coerceAtLeast(1)}",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrispWhite,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            if (ocrLoading) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkCard.copy(alpha = 0.94f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = AmberPrimary, modifier = Modifier.size(22.dp))
                        Text("Extracting text...", color = CrispWhite)
                    }
                }
            }
        }

        // Bottom Scrollable Action Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .navigationBarsPadding()
        ) {
            item {
                ViewerActionButton("Edit", Icons.Rounded.Edit, CrispWhite, "viewer_edit") {
                    onEditPage(pagerState.currentPage)
                }
            }
            item {
                ViewerActionButton("Open PDF", Icons.Rounded.PictureAsPdf, CrispWhite, "viewer_open_pdf", onOpenPdf)
            }
            item {
                ViewerActionButton("Share", Icons.Rounded.Share, CrispWhite, "viewer_share", onShare)
            }
            item {
                ViewerActionButton("Save", Icons.Rounded.Save, AmberPrimary, "viewer_save", onOpenSaveSheet)
            }
            item {
                ViewerActionButton("Print", Icons.Rounded.Print, CrispWhite, "viewer_print", onOpenPrint)
            }
            item {
                ViewerActionButton("Image to Text", Icons.Rounded.DocumentScanner, CrispWhite, "viewer_ocr") {
                    currentPage?.let(onRunOcr)
                }
            }
            item {
                ViewerActionButton("Rename", Icons.Rounded.DriveFileRenameOutline, CrispWhite, "viewer_rename") {
                    showRenameDialog = true
                }
            }
            item {
                ViewerActionButton("Rotate", Icons.Rounded.RotateRight, CrispWhite, "viewer_rotate") {
                    currentPage?.let(onRotatePage)
                }
            }
            item {
                ViewerActionButton("Note", Icons.AutoMirrored.Rounded.NoteAdd, CrispWhite, "viewer_note") {
                    showNoteDialog = true
                }
            }
            item {
                ViewerActionButton(
                    if (doc.isFavourite) "Starred" else "Favourite",
                    if (doc.isFavourite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    if (doc.isFavourite) AmberPrimary else CrispWhite,
                    "viewer_fav",
                    onToggleFavourite
                )
            }
        }
    }

    if (showRenameDialog) {
        TextInputDialog(
            title = "Rename Document",
            initialValue = doc.title,
            label = "Document name",
            onDismiss = { showRenameDialog = false },
            onConfirm = {
                if (it.isNotBlank()) onRename(it)
                showRenameDialog = false
            }
        )
    }

    if (showNoteDialog) {
        TextInputDialog(
            title = "Document Note",
            initialValue = doc.note,
            label = "Add note",
            singleLine = false,
            onDismiss = { showNoteDialog = false },
            onConfirm = {
                onSaveNote(it)
                showNoteDialog = false
            }
        )
    }

    ocrResult?.let { text ->
        BlueHeaderDialog(title = "Extracted OCR Text", onDismiss = onClearOcr) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PureBlack,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    Text(
                        text = text,
                        color = CrispWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(text))
                        onMessage("Copied OCR text to clipboard")
                        onClearOcr()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Copy Text", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ViewerActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            fontSize = 11.sp,
            color = if (tint == AmberPrimary) AmberPrimary else MutedGrey,
            fontWeight = if (tint == AmberPrimary) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
