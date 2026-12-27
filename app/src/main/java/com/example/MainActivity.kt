package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.DocExportOptions
import com.example.data.model.DocumentEntity
import com.example.data.model.ScanMode
import com.example.ui.MainViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.CameraScannerScreen
import com.example.ui.screens.CompressScreen
import com.example.ui.screens.CropPerspectiveScreen
import com.example.ui.screens.DocumentEditorScreen
import com.example.ui.screens.DocumentViewerScreen
import com.example.ui.screens.FavouritesScreen
import com.example.ui.screens.HeaderFooterSettingsScreen
import com.example.ui.screens.HelpFaqScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManageTagsScreen
import com.example.ui.screens.PdfSettingsScreen
import com.example.ui.screens.PdfToolsScreen
import com.example.ui.screens.PrintPreviewScreen
import com.example.ui.screens.QrGeneratorScreen
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.SaveCompressBottomSheet
import com.example.ui.screens.SavedSignaturesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.DocScannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DocScannerRoot()
        }
    }
}

@Composable
fun DocScannerRoot(vm: MainViewModel = viewModel()) {
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val folders by vm.folders.collectAsStateWithLifecycle()
    val trashedFolders by vm.trashedFolders.collectAsStateWithLifecycle()
    val documents by vm.documents.collectAsStateWithLifecycle()
    val trashedDocuments by vm.trashedDocuments.collectAsStateWithLifecycle()
    val favourites by vm.favouriteDocuments.collectAsStateWithLifecycle()
    val signatures by vm.signatures.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val homeFilter by vm.homeFilter.collectAsStateWithLifecycle()
    val activePages by vm.activeDocPages.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()
    val ocrResult by vm.ocrResult.collectAsStateWithLifecycle()
    val ocrLoading by vm.ocrLoading.collectAsStateWithLifecycle()
    val qrResult by vm.qrDecodedResult.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var saveSheetDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    // Pending import context for zero-permission Photo Picker
    var pendingImportDocId by remember { mutableStateOf<String?>(null) }
    var pendingImportMode by remember { mutableStateOf(ScanMode.DOCUMENT) }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (pendingImportMode == ScanMode.QR_SCANNER) {
                vm.decodeQrFromUri(uri)
            } else {
                vm.handleImportedUri(
                    uri = uri,
                    targetDocId = pendingImportDocId,
                    suggestedTag = homeFilter.activeTag,
                    scanMode = pendingImportMode
                )
            }
        }
        pendingImportDocId = null
        pendingImportMode = ScanMode.DOCUMENT
    }

    // Zero-permission SAF CreateDocument launcher for exporting PDF / JPG / ZIP
    val safPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> vm.finishSafSave(uri) }

    val safJpgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/jpeg")
    ) { uri -> vm.finishSafSave(uri) }

    val safZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> vm.finishSafSave(uri) }

    LaunchedEffect(exportState.pendingSafMime, exportState.lastExportedFile) {
        val file = exportState.lastExportedFile ?: return@LaunchedEffect
        when (exportState.pendingSafMime) {
            "application/pdf" -> safPdfLauncher.launch(file.name)
            "image/jpeg" -> safJpgLauncher.launch(file.name)
            "application/zip" -> safZipLauncher.launch(file.name)
        }
    }

    LaunchedEffect(Unit) {
        vm.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun launchGallery(mode: ScanMode, targetDocId: String? = null) {
        pendingImportMode = mode
        pendingImportDocId = targetDocId
        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    DocScannerTheme(darkTheme = settings.darkTheme) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (val screen = currentScreen) {
                    is Screen.Home -> {
                        HomeScreen(
                            folders = folders,
                            documents = documents,
                            settings = settings,
                            filterState = homeFilter,
                            folderIdScope = null,
                            formatDate = vm::formatDate,
                            formatBytes = vm::formatBytes,
                            onNavigate = vm::navigate,
                            onBack = { vm.popBack() },
                            onOpenDocument = vm::openDocument,
                            onOpenScanner = { mode -> vm.navigate(Screen.Scanner(mode)) },
                            onImportGallery = { mode -> launchGallery(mode) },
                            onSetTag = vm::setTag,
                            onSetSearchActive = vm::setSearchActive,
                            onSetSearchQuery = vm::setSearchQuery,
                            onToggleQuickAccess = vm::toggleQuickAccess,
                            onSetViewMode = vm::setViewMode,
                            onSetSortOption = vm::setSortOption,
                            onToggleExportFormat = {
                                val next = if (settings.exportFormat == "PDF") "JPG" else "PDF"
                                vm.updateSettings { it.copy(exportFormat = next) }
                                vm.toast("Default format set to $next")
                            },
                            onSetSelectionMode = vm::setSelectionMode,
                            onToggleDocSelected = vm::toggleDocSelected,
                            onMergeSelected = vm::mergeSelectedDocs,
                            onTrashSelected = vm::trashSelectedDocs,
                            onCreateFolder = vm::createFolder,
                            onRenameFolder = vm::renameFolder,
                            onTrashFolder = vm::trashFolder,
                            onRenameDoc = vm::renameDocument,
                            onToggleFavDoc = vm::toggleFavourite,
                            onTrashDoc = vm::trashDocument,
                            onOpenSaveSheet = { doc -> saveSheetDoc = doc },
                            onMessage = vm::toast
                        )
                    }

                    is Screen.FolderDetail -> {
                        HomeScreen(
                            folders = folders,
                            documents = documents,
                            settings = settings,
                            filterState = homeFilter,
                            folderIdScope = screen.folderId,
                            formatDate = vm::formatDate,
                            formatBytes = vm::formatBytes,
                            onNavigate = vm::navigate,
                            onBack = { vm.popBack() },
                            onOpenDocument = vm::openDocument,
                            onOpenScanner = { mode -> vm.navigate(Screen.Scanner(mode)) },
                            onImportGallery = { mode -> launchGallery(mode) },
                            onSetTag = vm::setTag,
                            onSetSearchActive = vm::setSearchActive,
                            onSetSearchQuery = vm::setSearchQuery,
                            onToggleQuickAccess = vm::toggleQuickAccess,
                            onSetViewMode = vm::setViewMode,
                            onSetSortOption = vm::setSortOption,
                            onToggleExportFormat = {
                                val next = if (settings.exportFormat == "PDF") "JPG" else "PDF"
                                vm.updateSettings { it.copy(exportFormat = next) }
                            },
                            onSetSelectionMode = vm::setSelectionMode,
                            onToggleDocSelected = vm::toggleDocSelected,
                            onMergeSelected = vm::mergeSelectedDocs,
                            onTrashSelected = vm::trashSelectedDocs,
                            onCreateFolder = vm::createFolder,
                            onRenameFolder = vm::renameFolder,
                            onTrashFolder = vm::trashFolder,
                            onRenameDoc = vm::renameDocument,
                            onToggleFavDoc = vm::toggleFavourite,
                            onTrashDoc = vm::trashDocument,
                            onOpenSaveSheet = { doc -> saveSheetDoc = doc },
                            onMessage = vm::toast
                        )
                    }

                    is Screen.Scanner -> {
                        CameraScannerScreen(
                            initialMode = screen.initialMode,
                            settings = settings,
                            onBack = { vm.popBack() },
                            onCaptureBitmap = { bmp, mode ->
                                vm.handleCapturedBitmap(bmp, null, homeFilter.activeTag, mode)
                            },
                            onOpenGallery = { mode -> launchGallery(mode) },
                            onUpdateSettings = vm::updateSettings,
                            onMessage = vm::toast
                        )
                    }

                    is Screen.CropPerspective -> {
                        CropPerspectiveScreen(
                            imagePath = screen.imagePath,
                            autoCrop = settings.autoCrop,
                            onCancel = { vm.popBack() },
                            onConfirm = { corners, rot ->
                                vm.confirmCrop(
                                    sourcePath = screen.imagePath,
                                    corners = corners,
                                    rotationDegrees = rot,
                                    targetDocId = screen.targetDocId,
                                    suggestedTag = screen.suggestedTag,
                                    scanMode = screen.scanMode
                                )
                            }
                        )
                    }

                    is Screen.DocumentEditor -> {
                        LaunchedEffect(screen.docId) { vm.observeDocumentPages(screen.docId) }
                        val page = activePages.getOrNull(screen.pageIndex) ?: activePages.firstOrNull()
                        if (page != null) {
                            DocumentEditorScreen(
                                docId = screen.docId,
                                page = page,
                                signatures = signatures,
                                onBack = { vm.popBack() },
                                onSave = { state ->
                                    vm.saveEditorChanges(screen.docId, page, state) {
                                        vm.replaceTop(Screen.DocumentViewer(screen.docId, screen.pageIndex))
                                    }
                                },
                                onSaveSignature = vm::saveSignature,
                                onDeleteSignature = vm::deleteSignature,
                                onOpenSignatureScanner = { vm.navigate(Screen.Scanner(ScanMode.SIGNATURE)) },
                                onMessage = vm::toast
                            )
                        }
                    }

                    is Screen.DocumentViewer -> {
                        LaunchedEffect(screen.docId) { vm.observeDocumentPages(screen.docId) }
                        val doc = documents.find { it.id == screen.docId }
                        if (doc != null) {
                            DocumentViewerScreen(
                                doc = doc,
                                pages = activePages,
                                initialPageIndex = screen.initialPageIndex,
                                ocrResult = ocrResult,
                                ocrLoading = ocrLoading,
                                onBack = { vm.popToHome() },
                                onEditPage = { idx -> vm.navigate(Screen.DocumentEditor(doc.id, idx)) },
                                onAddPage = { launchGallery(ScanMode.DOCUMENT, doc.id) },
                                onOpenPdf = {
                                    vm.exportDocument(doc, DocExportOptions(doc.title, "PDF"), "open")
                                },
                                onShare = {
                                    vm.exportDocument(doc, DocExportOptions(doc.title, settings.exportFormat), "share")
                                },
                                onOpenSaveSheet = { saveSheetDoc = doc },
                                onOpenPrint = { vm.navigate(Screen.PrintPreview(doc.id)) },
                                onRunOcr = { page -> vm.runOcrForDocument(doc.id, page) },
                                onClearOcr = vm::clearOcrResult,
                                onRename = { name -> vm.renameDocument(doc.id, name) },
                                onRotatePage = { page -> vm.rotatePageQuick(doc.id, page, 90) },
                                onSaveNote = { note -> vm.updateNote(doc.id, note) },
                                onToggleFavourite = { vm.toggleFavourite(doc.id) },
                                onMessage = vm::toast
                            )
                        } else {
                            LaunchedEffect(Unit) { vm.popToHome() }
                        }
                    }

                    is Screen.CompressScreen -> {
                        val doc = documents.find { it.id == screen.docId }
                        if (doc != null) {
                            CompressScreen(
                                doc = doc,
                                estimateBytes = { q, high -> vm.estimateSize(doc.id, q, high) },
                                onBack = { vm.popBack() },
                                onExport = { opts, action -> vm.exportDocument(doc, opts, action) },
                                onOpenEditor = { vm.navigate(Screen.DocumentEditor(doc.id, 0)) }
                            )
                        } else {
                            LaunchedEffect(Unit) { vm.popBack() }
                        }
                    }

                    is Screen.PrintPreview -> {
                        val doc = documents.find { it.id == screen.docId }
                        if (doc != null) {
                            PrintPreviewScreen(
                                doc = doc,
                                pdfSettings = settings.pdfSettings,
                                onBack = { vm.popBack() },
                                onOpenHeaderFooter = { vm.navigate(Screen.HeaderFooterScreen) },
                                onOpenPdfSettings = { vm.navigate(Screen.PdfSettingsScreen) },
                                onPrint = { copies, color, land -> vm.printDocument(doc, copies, color, land) }
                            )
                        } else {
                            LaunchedEffect(Unit) { vm.popBack() }
                        }
                    }

                    is Screen.PdfSettingsScreen -> {
                        PdfSettingsScreen(
                            pdfSettings = settings.pdfSettings,
                            onBack = { vm.popBack() },
                            onOpenHeaderFooter = { vm.navigate(Screen.HeaderFooterScreen) },
                            onUpdate = vm::updatePdfSettings
                        )
                    }

                    is Screen.HeaderFooterScreen -> {
                        HeaderFooterSettingsScreen(
                            pdfSettings = settings.pdfSettings,
                            onBack = { vm.popBack() },
                            onUpdate = vm::updatePdfSettings
                        )
                    }

                    is Screen.Settings -> {
                        SettingsScreen(
                            settings = settings,
                            onBack = { vm.popBack() },
                            onUpdateSettings = vm::updateSettings,
                            onOpenPdfSettings = { vm.navigate(Screen.PdfSettingsScreen) },
                            onResetSettings = vm::resetSettings,
                            onMessage = vm::toast
                        )
                    }

                    is Screen.Favourites -> {
                        FavouritesScreen(
                            docs = favourites,
                            onBack = { vm.popBack() },
                            onOpenDoc = vm::openDocument,
                            onToggleFav = vm::toggleFavourite
                        )
                    }

                    is Screen.ManageTags -> {
                        ManageTagsScreen(
                            tags = settings.customTags,
                            onBack = { vm.popBack() },
                            onAddTag = vm::addCustomTag,
                            onRemoveTag = vm::removeCustomTag
                        )
                    }

                    is Screen.Trash -> {
                        TrashScreen(
                            trashedDocs = trashedDocuments,
                            trashedFolders = trashedFolders,
                            onBack = { vm.popBack() },
                            onRestoreDoc = vm::restoreDocument,
                            onDeleteDocForever = vm::deleteDocumentPermanently,
                            onRestoreFolder = vm::restoreFolder,
                            onDeleteFolderForever = vm::deleteFolderPermanently,
                            onEmptyTrash = vm::emptyTrash
                        )
                    }

                    is Screen.PdfTools -> {
                        PdfToolsScreen(
                            docs = documents,
                            onBack = { vm.popBack() },
                            onMergeDocs = vm::mergeDocumentsByIds,
                            onOpenCompress = { id -> vm.navigate(Screen.CompressScreen(id)) },
                            onImportImageToPdf = { launchGallery(ScanMode.DOCUMENT) },
                            onOpenPdfSettings = { vm.navigate(Screen.PdfSettingsScreen) }
                        )
                    }

                    is Screen.SavedSignatures -> {
                        SavedSignaturesScreen(
                            signatures = signatures,
                            onBack = { vm.popBack() },
                            onSaveSignature = vm::saveSignature,
                            onDeleteSignature = vm::deleteSignature,
                            onOpenScanner = { vm.navigate(Screen.Scanner(ScanMode.SIGNATURE)) }
                        )
                    }

                    is Screen.QrScanner -> {
                        QrScannerScreen(
                            decodedResult = qrResult,
                            onBack = { vm.popBack() },
                            onOpenCameraQr = { vm.navigate(Screen.Scanner(ScanMode.QR_SCANNER)) },
                            onPickImageQr = { launchGallery(ScanMode.QR_SCANNER) },
                            onClearResult = vm::clearQrResult,
                            onMessage = vm::toast
                        )
                    }

                    is Screen.QrGenerator -> {
                        QrGeneratorScreen(
                            onBack = { vm.popBack() },
                            onMessage = vm::toast
                        )
                    }

                    is Screen.HelpFaq -> {
                        HelpFaqScreen(onBack = { vm.popBack() })
                    }
                }
            }
        }

        // Global Save & Compress Bottom Sheet
        saveSheetDoc?.let { doc ->
            SaveCompressBottomSheet(
                doc = doc,
                initialFormat = settings.exportFormat,
                onDismiss = { saveSheetDoc = null },
                onOpenCompressScreen = { vm.navigate(Screen.CompressScreen(doc.id)) },
                onExportAction = { opts, action ->
                    vm.exportDocument(doc, opts, action)
                }
            )
        }
    }
}
