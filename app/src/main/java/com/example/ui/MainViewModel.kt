package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DocScannerApp
import com.example.core.ImageEngine
import com.example.core.OcrAndQrEngine
import com.example.core.PdfExporter
import com.example.data.model.AppSettings
import com.example.data.model.DocExportOptions
import com.example.data.model.DocumentEntity
import com.example.data.model.EditorWorkingState
import com.example.data.model.FilterPreset
import com.example.data.model.FolderEntity
import com.example.data.model.NormalizedPoint
import com.example.data.model.PageEntity
import com.example.data.model.PdfSettings
import com.example.data.model.ScanMode
import com.example.data.model.SignatureEntity
import com.example.data.model.SortOption
import com.example.data.model.ViewMode
import com.example.ui.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HomeFilterState(
    val activeTag: String = "All docs",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val quickAccessExpanded: Boolean = true,
    val selectionMode: Boolean = false,
    val selectedDocIds: Set<String> = emptySet()
)

data class ExportProgressState(
    val isExporting: Boolean = false,
    val lastExportedFile: File? = null,
    val lastMimeType: String = "application/pdf",
    val pendingSafMime: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DocScannerApp
    private val repo = app.container.repository
    private val settingsRepo = app.container.settingsRepository

    private val _backStack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
    val backStack: StateFlow<List<Screen>> = _backStack.asStateFlow()

    val currentScreen: StateFlow<Screen> = combine(_backStack) { it.first().last() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Screen.Home)

    private val _homeFilter = MutableStateFlow(HomeFilterState())
    val homeFilter: StateFlow<HomeFilterState> = _homeFilter.asStateFlow()

    private val _exportState = MutableStateFlow(ExportProgressState())
    val exportState: StateFlow<ExportProgressState> = _exportState.asStateFlow()

    private val _ocrResult = MutableStateFlow<String?>(null)
    val ocrResult: StateFlow<String?> = _ocrResult.asStateFlow()

    private val _ocrLoading = MutableStateFlow(false)
    val ocrLoading: StateFlow<Boolean> = _ocrLoading.asStateFlow()

    private val _qrDecodedResult = MutableStateFlow<String?>(null)
    val qrDecodedResult: StateFlow<String?> = _qrDecodedResult.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbar = _snackbar.asSharedFlow()

    // Reactive database streams
    val folders: StateFlow<List<FolderEntity>> = repo.activeFolders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedFolders: StateFlow<List<FolderEntity>> = repo.trashedFolders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<DocumentEntity>> = repo.activeDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedDocuments: StateFlow<List<DocumentEntity>> = repo.trashedDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favouriteDocuments: StateFlow<List<DocumentEntity>> = repo.favourites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val signatures: StateFlow<List<SignatureEntity>> = repo.signatures
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    // Active viewer/editor pages
    private val _activeDocPages = MutableStateFlow<List<PageEntity>>(emptyList())
    val activeDocPages: StateFlow<List<PageEntity>> = _activeDocPages.asStateFlow()

    private var currentDocIdForPages: String? = null

    fun observeDocumentPages(docId: String) {
        if (currentDocIdForPages == docId) return
        currentDocIdForPages = docId
        viewModelScope.launch {
            repo.observePages(docId).collect { list ->
                if (currentDocIdForPages == docId) _activeDocPages.value = list
            }
        }
    }

    suspend fun getPagesOnce(docId: String): List<PageEntity> = repo.getPages(docId)

    // Navigation
    fun navigate(screen: Screen) {
        _backStack.update { stack ->
            if (stack.lastOrNull() == screen) stack else stack + screen
        }
    }

    fun replaceTop(screen: Screen) {
        _backStack.update { stack ->
            if (stack.size <= 1) listOf(Screen.Home, screen) else stack.dropLast(1) + screen
        }
    }

    fun popBack(): Boolean {
        val stack = _backStack.value
        return if (stack.size > 1) {
            _backStack.value = stack.dropLast(1)
            true
        } else {
            false
        }
    }

    fun popToHome() {
        _backStack.value = listOf(Screen.Home)
    }

    fun toast(msg: String) {
        _snackbar.tryEmit(msg)
    }

    // Home filters & selection
    fun setTag(tag: String) = _homeFilter.update { it.copy(activeTag = tag) }
    fun setSearchActive(active: Boolean) = _homeFilter.update {
        it.copy(isSearchActive = active, searchQuery = if (!active) "" else it.searchQuery)
    }
    fun setSearchQuery(q: String) = _homeFilter.update { it.copy(searchQuery = q) }
    fun toggleQuickAccess() = _homeFilter.update { it.copy(quickAccessExpanded = !it.quickAccessExpanded) }

    fun setSelectionMode(enabled: Boolean) = _homeFilter.update {
        it.copy(selectionMode = enabled, selectedDocIds = if (!enabled) emptySet() else it.selectedDocIds)
    }

    fun toggleDocSelected(docId: String) = _homeFilter.update {
        val next = if (it.selectedDocIds.contains(docId)) it.selectedDocIds - docId else it.selectedDocIds + docId
        it.copy(selectedDocIds = next, selectionMode = next.isNotEmpty() || it.selectionMode)
    }

    fun trashSelectedDocs() {
        val ids = _homeFilter.value.selectedDocIds
        viewModelScope.launch {
            ids.forEach { repo.trashDocument(it) }
            setSelectionMode(false)
            toast("Moved ${ids.size} item(s) to Trash")
        }
    }

    fun mergeSelectedDocs() {
        val ids = _homeFilter.value.selectedDocIds.toList()
        if (ids.size < 2) {
            toast("Select at least 2 documents to merge")
            return
        }
        viewModelScope.launch {
            val title = "Merged_${SimpleDateFormat("MMMdd_HHmm", Locale.US).format(Date())}"
            val merged = repo.mergeDocuments(ids, title)
            setSelectionMode(false)
            if (merged != null) {
                toast("Merged into \"$title\"")
                navigate(Screen.DocumentViewer(merged.id))
            }
        }
    }

    // Folder & Document operations
    fun createFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.createFolder(name)
            toast("Created folder \"$name\"")
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repo.renameFolder(folderId, newName)
            toast("Folder renamed")
        }
    }

    fun trashFolder(folderId: String) = viewModelScope.launch {
        repo.trashFolder(folderId)
        toast("Folder moved to Trash")
    }

    fun restoreFolder(folderId: String) = viewModelScope.launch {
        repo.restoreFolder(folderId)
        toast("Folder restored")
    }

    fun deleteFolderPermanently(folderId: String) = viewModelScope.launch {
        repo.deleteFolderPermanently(folderId)
        toast("Folder deleted")
    }

    fun openDocument(docId: String) {
        viewModelScope.launch { repo.clearNewBadge(docId) }
        observeDocumentPages(docId)
        navigate(Screen.DocumentViewer(docId))
    }

    fun renameDocument(docId: String, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repo.renameDocument(docId, newTitle)
            toast("Renamed to \"$newTitle\"")
        }
    }

    fun updateNote(docId: String, note: String) = viewModelScope.launch {
        repo.updateDocumentNote(docId, note)
        toast("Note saved")
    }

    fun updateTag(docId: String, tag: String) = viewModelScope.launch {
        repo.updateDocumentTag(docId, tag)
        toast("Tag updated")
    }

    fun moveDocumentToFolder(docId: String, folderId: String?) = viewModelScope.launch {
        repo.moveDocumentToFolder(docId, folderId)
        toast("Moved document")
    }

    fun toggleFavourite(docId: String) = viewModelScope.launch {
        repo.toggleFavourite(docId)
    }

    fun trashDocument(docId: String) = viewModelScope.launch {
        repo.trashDocument(docId)
        toast("Moved to Trash")
    }

    fun restoreDocument(docId: String) = viewModelScope.launch {
        repo.restoreDocument(docId)
        toast("Document restored")
    }

    fun deleteDocumentPermanently(docId: String) = viewModelScope.launch {
        repo.deleteDocumentPermanently(docId)
        toast("Deleted permanently")
    }

    fun emptyTrash() = viewModelScope.launch {
        repo.emptyTrash()
        toast("Trash emptied")
    }

    // Tag management
    fun addCustomTag(tag: String) {
        val clean = tag.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            settingsRepo.update { s ->
                if (s.customTags.contains(clean)) s else s.copy(customTags = s.customTags + clean)
            }
            toast("Added tag \"$clean\"")
        }
    }

    fun removeCustomTag(tag: String) {
        if (tag == "All docs") return
        viewModelScope.launch {
            settingsRepo.update { s -> s.copy(customTags = s.customTags.filterNot { it == tag }) }
            if (_homeFilter.value.activeTag == tag) setTag("All docs")
            toast("Removed tag \"$tag\"")
        }
    }

    // Settings updates
    fun updateSettings(transform: (AppSettings) -> AppSettings) = viewModelScope.launch {
        settingsRepo.update(transform)
    }

    fun updatePdfSettings(transform: (PdfSettings) -> PdfSettings) = viewModelScope.launch {
        settingsRepo.update { it.copy(pdfSettings = transform(it.pdfSettings)) }
    }

    fun setViewMode(mode: ViewMode) = updateSettings { it.copy(viewMode = mode) }
    fun setSortOption(sort: SortOption) = updateSettings { it.copy(sortOption = sort) }

    fun resetSettings() = viewModelScope.launch {
        settingsRepo.resetAll()
        toast("Settings reset to defaults")
    }

    // Gallery / Camera capture import -> CropPerspective
    fun handleImportedUri(
        uri: Uri,
        targetDocId: String? = null,
        suggestedTag: String = "All docs",
        scanMode: ScanMode = ScanMode.DOCUMENT
    ) {
        viewModelScope.launch {
            val bmp = repo.decodeBitmapFromUri(uri)
            if (bmp == null) {
                toast("Could not load selected image")
                return@launch
            }
            val path = repo.saveTempBitmap(bmp, "import")
            bmp.recycle()
            if (scanMode == ScanMode.QR_SCANNER) {
                decodeQrFromPath(path)
                return@launch
            }
            navigate(Screen.CropPerspective(path, targetDocId, suggestedTag, scanMode))
        }
    }

    fun handleCapturedBitmap(
        bitmap: Bitmap,
        targetDocId: String? = null,
        suggestedTag: String = "All docs",
        scanMode: ScanMode = ScanMode.DOCUMENT
    ) {
        viewModelScope.launch {
            if (scanMode == ScanMode.QR_SCANNER) {
                val decoded = OcrAndQrEngine.decodeQrFromBitmap(bitmap)
                _qrDecodedResult.value = decoded ?: "No QR code detected in frame."
                navigate(Screen.QrScanner)
                return@launch
            }
            val path = repo.saveTempBitmap(bitmap, "cap")
            if (scanMode == ScanMode.OCR_TEXT) {
                val bmpCopy = BitmapFactory.decodeFile(path)
                if (bmpCopy != null) {
                    runOcrOnBitmap(bmpCopy)
                    bmpCopy.recycle()
                }
            }
            replaceTop(Screen.CropPerspective(path, targetDocId, suggestedTag, scanMode))
        }
    }

    // Confirm Crop & Perspective -> Save doc/page -> Editor
    fun confirmCrop(
        sourcePath: String,
        corners: List<NormalizedPoint>,
        rotationDegrees: Int,
        targetDocId: String?,
        suggestedTag: String,
        scanMode: ScanMode
    ) {
        viewModelScope.launch {
            val src = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(sourcePath) }
            if (src == null) {
                toast("Failed to read captured image")
                return@launch
            }
            val cropped = withContext(Dispatchers.Default) {
                ImageEngine.applyPerspectiveCrop(src, corners, rotationDegrees)
            }
            val q = settings.value.scanQuality
            if (targetDocId != null) {
                repo.addPageToDocument(targetDocId, cropped, q)
                val pages = repo.getPages(targetDocId)
                observeDocumentPages(targetDocId)
                src.recycle()
                cropped.recycle()
                replaceTop(Screen.DocumentEditor(targetDocId, (pages.size - 1).coerceAtLeast(0)))
            } else {
                val dateStr = SimpleDateFormat("MMMdd_HHmm", Locale.US).format(Date())
                val template = settings.value.defaultTemplateName.replace("{date}", dateStr)
                val tag = when (scanMode) {
                    ScanMode.ID_CARD -> "ID Card"
                    else -> suggestedTag
                }
                val (doc, _) = repo.createDocumentWithBitmap(template, null, tag, cropped, q)
                observeDocumentPages(doc.id)
                src.recycle()
                cropped.recycle()
                replaceTop(Screen.DocumentEditor(doc.id, 0))
            }
        }
    }

    // Save Editor changes onto real rendered bitmap
    fun saveEditorChanges(
        docId: String,
        page: PageEntity,
        state: EditorWorkingState,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val orig = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(page.originalImagePath) }
            if (orig == null) {
                toast("Could not load original page")
                return@launch
            }
            val baked = withContext(Dispatchers.Default) { ImageEngine.bakeEdits(orig, state) }
            repo.saveEditedPageBitmap(
                page = page,
                bitmap = baked,
                filterName = state.filter.name,
                filterIntensity = state.filterIntensity,
                rotationDegrees = state.rotationDegrees,
                fineAngle = state.fineAngle,
                flipH = state.flipH,
                brightness = state.brightness,
                contrast = state.contrast,
                saturation = state.saturation,
                exposure = state.exposure,
                quality = settings.value.scanQuality
            )
            orig.recycle()
            baked.recycle()
            toast("Changes saved")
            onComplete()
        }
    }

    fun rotatePageQuick(docId: String, page: PageEntity, degrees: Int = 90) {
        viewModelScope.launch {
            val src = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(page.renderedImagePath) } ?: return@launch
            val rotated = withContext(Dispatchers.Default) { ImageEngine.rotateBitmap(src, degrees.toFloat()) }
            repo.saveEditedPageBitmap(
                page = page,
                bitmap = rotated,
                filterName = page.filterName,
                filterIntensity = page.filterIntensity,
                rotationDegrees = (page.rotationDegrees + degrees) % 360,
                fineAngle = page.fineAngle,
                flipH = page.flipHorizontal,
                brightness = page.brightness,
                contrast = page.contrast,
                saturation = page.saturation,
                exposure = page.exposure,
                quality = settings.value.scanQuality
            )
            src.recycle()
            rotated.recycle()
            toast("Page rotated ${degrees}°")
        }
    }

    // Signatures
    fun saveSignature(name: String, bitmap: Bitmap) {
        viewModelScope.launch {
            repo.saveSignatureBitmap(name.ifBlank { "Signature" }, bitmap)
            toast("Signature saved")
        }
    }

    fun deleteSignature(id: String) = viewModelScope.launch {
        repo.deleteSignature(id)
        toast("Signature deleted")
    }

    // OCR
    fun runOcrForDocument(docId: String, page: PageEntity) {
        viewModelScope.launch {
            _ocrLoading.value = true
            val bmp = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(page.renderedImagePath) }
            val text = if (bmp != null) {
                val res = OcrAndQrEngine.extractText(bmp)
                bmp.recycle()
                res
            } else ""
            _ocrLoading.value = false
            val finalResult = text.ifBlank { "No text detected on this page." }
            _ocrResult.value = finalResult
            if (text.isNotBlank()) repo.updateDocumentOcr(docId, page.id, text)
        }
    }

    fun runOcrOnBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _ocrLoading.value = true
            val text = OcrAndQrEngine.extractText(bitmap)
            _ocrLoading.value = false
            _ocrResult.value = text.ifBlank { "No text detected." }
        }
    }

    fun clearOcrResult() {
        _ocrResult.value = null
    }

    // QR decode
    fun decodeQrFromPath(path: String) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(path) }
            val res = if (bmp != null) {
                val d = OcrAndQrEngine.decodeQrFromBitmap(bmp)
                bmp.recycle()
                d
            } else null
            _qrDecodedResult.value = res ?: "No QR code found in image."
        }
    }

    fun decodeQrFromUri(uri: Uri) {
        viewModelScope.launch {
            val bmp = repo.decodeBitmapFromUri(uri, 1024)
            val res = if (bmp != null) {
                val d = OcrAndQrEngine.decodeQrFromBitmap(bmp)
                bmp.recycle()
                d
            } else null
            _qrDecodedResult.value = res ?: "No QR code found in selected image."
        }
    }

    fun clearQrResult() {
        _qrDecodedResult.value = null
    }

    // Export, Share, Open, Email, Print
    fun exportDocument(
        doc: DocumentEntity,
        options: DocExportOptions,
        action: String // "share", "open", "email", "save_internal", "print"
    ) {
        viewModelScope.launch {
            _exportState.update { it.copy(isExporting = true) }
            val pages = repo.getPages(doc.id)
            if (pages.isEmpty()) {
                _exportState.update { it.copy(isExporting = false) }
                toast("Document has no pages")
                return@launch
            }
            val (file, mime) = when {
                options.createZip -> PdfExporter.generateZip(app, pages, options) to "application/zip"
                options.format.equals("JPG", ignoreCase = true) ->
                    PdfExporter.generateJpg(app, pages, options) to "image/jpeg"
                else -> PdfExporter.generatePdf(app, pages, options, settings.value.pdfSettings, doc.ocrText) to "application/pdf"
            }
            _exportState.update {
                it.copy(
                    isExporting = false,
                    lastExportedFile = file,
                    lastMimeType = mime,
                    pendingSafMime = if (action == "save_internal") mime else null
                )
            }
            when (action) {
                "share" -> PdfExporter.shareFile(app, file, mime)
                "open" -> PdfExporter.openFile(app, file, mime)
                "email" -> PdfExporter.sendEmail(app, file, doc.title, mime)
                "save_internal" -> toast("Choose folder to save ${file.name}")
                "print" -> Unit
            }
        }
    }

    fun printDocument(
        doc: DocumentEntity,
        copies: Int,
        isColor: Boolean,
        isLandscape: Boolean
    ) {
        viewModelScope.launch {
            val pages = repo.getPages(doc.id)
            if (pages.isEmpty()) return@launch
            val pdf = PdfExporter.generatePdf(
                app,
                pages,
                DocExportOptions(fileName = doc.title, format = "PDF"),
                settings.value.pdfSettings,
                doc.ocrText
            )
            PdfExporter.printDocument(app, doc.title, pdf, copies, isColor, isLandscape)
        }
    }

    fun finishSafSave(targetUri: Uri?) {
        val file = _exportState.value.lastExportedFile
        _exportState.update { it.copy(pendingSafMime = null) }
        if (targetUri == null || file == null) return
        viewModelScope.launch {
            val ok = PdfExporter.copyToUri(app, file, targetUri)
            toast(if (ok) "Saved ${file.name}" else "Failed to save file")
        }
    }

    fun mergeDocumentsByIds(ids: List<String>, title: String) {
        viewModelScope.launch {
            val merged = repo.mergeDocuments(ids, title)
            if (merged != null) {
                toast("Created merged document \"$title\"")
                navigate(Screen.DocumentViewer(merged.id))
            } else {
                toast("Could not merge documents")
            }
        }
    }

    fun extractPageAsNewDocument(sourceDoc: DocumentEntity, page: PageEntity) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(page.renderedImagePath) } ?: return@launch
            val (newDoc, _) = repo.createDocumentWithBitmap(
                title = "${sourceDoc.title}_p${page.orderIndex + 1}",
                folderId = sourceDoc.folderId,
                tag = sourceDoc.tag,
                bitmap = bmp
            )
            bmp.recycle()
            toast("Extracted page to \"${newDoc.title}\"")
        }
    }

    fun formatDate(ts: Long): String {
        return SimpleDateFormat("dd/MM/yyyy  HH:mm", Locale.US).format(Date(ts))
    }

    fun formatBytes(bytes: Long): String = ImageEngine.formatFileSize(bytes)

    suspend fun estimateSize(docId: String, quality: Int, highCompression: Boolean): Long =
        withContext(Dispatchers.IO) {
            val pages = repo.getPages(docId)
            ImageEngine.estimateCompressedBytes(pages.map { it.renderedImagePath }, quality, highCompression)
        }
}
