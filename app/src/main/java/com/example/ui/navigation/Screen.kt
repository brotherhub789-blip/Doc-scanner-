package com.example.ui.navigation

import com.example.data.model.ScanMode

sealed class Screen {
    data object Home : Screen()
    data class Scanner(val initialMode: ScanMode = ScanMode.DOCUMENT) : Screen()
    data class CropPerspective(
        val imagePath: String,
        val targetDocId: String? = null,
        val suggestedTag: String = "All docs",
        val scanMode: ScanMode = ScanMode.DOCUMENT
    ) : Screen()
    data class DocumentEditor(val docId: String, val pageIndex: Int = 0) : Screen()
    data class DocumentViewer(val docId: String, val initialPageIndex: Int = 0) : Screen()
    data class CompressScreen(val docId: String) : Screen()
    data class PrintPreview(val docId: String) : Screen()
    data object PdfSettingsScreen : Screen()
    data object HeaderFooterScreen : Screen()
    data object Settings : Screen()
    data object Favourites : Screen()
    data object ManageTags : Screen()
    data object Trash : Screen()
    data object PdfTools : Screen()
    data object SavedSignatures : Screen()
    data object QrScanner : Screen()
    data object QrGenerator : Screen()
    data object HelpFaq : Screen()
    data class FolderDetail(val folderId: String) : Screen()
}
