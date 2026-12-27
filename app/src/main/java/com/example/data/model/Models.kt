package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isTrashed: Boolean = false
)

@Entity(
    tableName = "documents",
    indices = [Index("folderId")]
)
data class DocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val folderId: String? = null,
    val title: String,
    val tag: String = "All docs",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isFavourite: Boolean = false,
    val isNew: Boolean = true,
    val isTrashed: Boolean = false,
    val note: String = "",
    val ocrText: String = "",
    val thumbnailPath: String = "",
    val pageCount: Int = 0,
    val sizeBytes: Long = 0L
)

@Entity(
    tableName = "pages",
    foreignKeys = [
        ForeignKey(
            entity = DocumentEntity::class,
            parentColumns = ["id"],
            childColumns = ["documentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("documentId")]
)
data class PageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val orderIndex: Int = 0,
    val originalImagePath: String,
    val renderedImagePath: String,
    val filterName: String = FilterPreset.ORIGINAL.name,
    val filterIntensity: Float = 1f,
    val rotationDegrees: Int = 0,
    val fineAngle: Float = 0f,
    val flipHorizontal: Boolean = false,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val exposure: Float = 0f,
    val ocrText: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "signatures")
data class SignatureEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val imagePath: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ViewMode(val label: String) {
    LIST("List"),
    GRID("Grid"),
    GRID_3X3("Grid 3x3")
}

enum class SortOption(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    SIZE_DESC("Largest first")
}

enum class ScanMode(val label: String) {
    PHOTO("Photo"),
    ID_CARD("ID Card"),
    DOCUMENT("Document"),
    BOOK("Book"),
    SIGNATURE("Signature"),
    QR_SCANNER("QR Scanner"),
    OCR_TEXT("OCR Text")
}

enum class FilterPreset(val label: String) {
    ORIGINAL("Original"),
    CARBON_BLACK("Carbon Black"),
    OCV_BLACK("OCVBlack"),
    GRAY("Gray"),
    COLOR_POP("Color Pop"),
    SOFT_TONE("Soft Tone"),
    OCV_COLOR("OCVColor"),
    SHARP_BLACK("Sharp Black"),
    BW("B&W")
}

enum class EditorTool(val label: String) {
    NONE("None"),
    CROP_ROTATE("Crop Rotate"),
    COLOR_FILTER("Color Filter"),
    ERASER("Eraser"),
    SIGNATURE("Signature"),
    WATERMARK("Watermark"),
    HIGHLIGHT("Highlight"),
    TEXT("Text"),
    DOODLE("Doodle"),
    COPY("Copy"),
    ADJUST("Adjust"),
    STICKER("Stickers"),
    SHAPE("Shapes"),
    OVERLAY("Overlay")
}

data class NormalizedPoint(val x: Float, val y: Float)

data class StrokeOverlay(
    val id: String = UUID.randomUUID().toString(),
    val points: List<NormalizedPoint>,
    val colorArgb: Int,
    val strokeWidth: Float,
    val isEraser: Boolean = false,
    val isHighlight: Boolean = false,
    val alpha: Float = 1f
)

data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "Double Tap to Edit",
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val colorArgb: Int = 0xFF111111.toInt(),
    val bgColorArgb: Int = 0x00000000,
    val fontFamily: String = "Sans",
    val align: Int = 1, // 0=left, 1=center, 2=right
    val opacity: Float = 1f,
    val hasShadow: Boolean = false,
    val letterSpacing: Float = 0f,
    val flipH: Boolean = false,
    val flipV: Boolean = false
)

data class ImageOverlay(
    val id: String = UUID.randomUUID().toString(),
    val imagePath: String,
    val x: Float = 0.5f,
    val y: Float = 0.65f,
    val scale: Float = 0.35f,
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val isSignature: Boolean = false
)

data class StickerOverlay(
    val id: String = UUID.randomUUID().toString(),
    val symbol: String,
    val x: Float = 0.5f,
    val y: Float = 0.4f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val tintArgb: Int? = null
)

data class ShapeOverlay(
    val id: String = UUID.randomUUID().toString(),
    val shapeType: String, // RECT, CIRCLE, LINE, ARROW, STAR
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val width: Float = 0.28f,
    val height: Float = 0.16f,
    val colorArgb: Int = 0xFFFFB300.toInt(),
    val strokeWidth: Float = 6f,
    val filled: Boolean = false
)

data class WatermarkConfig(
    val enabled: Boolean = false,
    val text: String = "CONFIDENTIAL",
    val colorArgb: Int = 0xFF2196F3.toInt(),
    val opacity: Float = 0.25f,
    val angle: Float = -30f,
    val fontSize: Float = 46f
)

data class EditorWorkingState(
    val filter: FilterPreset = FilterPreset.ORIGINAL,
    val filterIntensity: Float = 1f,
    val rotationDegrees: Int = 0,
    val fineAngle: Float = 0f,
    val flipH: Boolean = false,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val exposure: Float = 0f,
    val colorEffectTint: Int? = null,
    val colorEffectAlpha: Float = 0f,
    val strokes: List<StrokeOverlay> = emptyList(),
    val texts: List<TextOverlay> = emptyList(),
    val images: List<ImageOverlay> = emptyList(),
    val stickers: List<StickerOverlay> = emptyList(),
    val shapes: List<ShapeOverlay> = emptyList(),
    val watermark: WatermarkConfig = WatermarkConfig()
)

data class PdfSettings(
    val enableHeaderFooter: Boolean = false,
    val headerText: String = "Doc Scanner",
    val footerText: String = "",
    val enableMargin: Boolean = true,
    val marginLeft: Int = 24,
    val marginRight: Int = 24,
    val marginTop: Int = 24,
    val marginBottom: Int = 24,
    val showPageNumber: Boolean = true,
    val showOnFirstPage: Boolean = true,
    val numberingStyle: String = "1, 2, 3...",
    val pageNumberFormat: String = "Page {current_page} of {total_count}",
    val pageNumberTextSize: Int = 14,
    val pdfBackgroundColor: Int = 0xFFFFFFFF.toInt(),
    val pageSize: String = "A4"
)

data class AppSettings(
    val darkTheme: Boolean = true,
    val showFavourites: Boolean = true,
    val showQuickAccess: Boolean = true,
    val showTags: Boolean = true,
    val defaultTemplateName: String = "Scan_{date}",
    val scanQuality: Int = 88,
    val defaultFilter: FilterPreset = FilterPreset.ORIGINAL,
    val autoSaveToGallery: Boolean = false,
    val ocrLanguage: String = "English",
    val language: String = "English",
    val recentDocOnHome: Boolean = true,
    val enableSystemGallery: Boolean = true,
    val cameraAsHome: Boolean = false,
    val captureSound: Boolean = true,
    val focusSound: Boolean = false,
    val autoCrop: Boolean = true,
    val spiritLevel: Boolean = true,
    val volumeButtonsCapture: Boolean = false,
    val folderNavPath: Boolean = true,
    val viewMode: ViewMode = ViewMode.LIST,
    val sortOption: SortOption = SortOption.NEWEST,
    val exportFormat: String = "PDF",
    val pdfSettings: PdfSettings = PdfSettings(),
    val customTags: List<String> = listOf("All docs", "Business Card", "ID Card", "Academic")
)

data class DocExportOptions(
    val fileName: String,
    val format: String = "PDF", // PDF or JPG
    val passwordProtected: Boolean = false,
    val password: String = "",
    val searchableOcr: Boolean = true,
    val createLongImage: Boolean = false,
    val createZip: Boolean = false,
    val compressionQuality: Int = 82, // 20..100
    val highCompression: Boolean = false
)

data class IdPhotoSize(
    val label: String,
    val subtitle: String,
    val aspectRatio: Float
)

val DEFAULT_ID_PHOTO_SIZES = listOf(
    IdPhotoSize("2 x 2 in", "US Passport / Visa", 1f),
    IdPhotoSize("35 x 45 mm", "EU / India / UK Passport", 35f / 45f),
    IdPhotoSize("600 x 600 px", "Digital Square ID", 1f),
    IdPhotoSize("33 x 48 mm", "China Visa", 33f / 48f),
    IdPhotoSize("51 x 51 mm", "Standard Square", 1f),
    IdPhotoSize("25 x 35 mm", "Small ID Badge", 25f / 35f)
)
